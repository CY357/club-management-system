package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.club.signup.common.BusinessException;
import com.club.signup.common.ConfigGroup;
import com.club.signup.common.ResultCode;
import com.club.signup.config.ConfigCache;
import com.club.signup.config.ConfigMetadata;
import com.club.signup.dto.ConfigUpdateDTO;
import com.club.signup.entity.SysConfig;
import com.club.signup.entity.SysConfigLog;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.SysConfigLogMapper;
import com.club.signup.mapper.SysConfigMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.SysConfigService;
import com.club.signup.vo.ConfigGroupVO;
import com.club.signup.vo.ConfigItemVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统配置业务实现
 * <p>
 * 关键流程说明：
 * <ol>
 *   <li><b>读取</b>：业务侧通过 ConfigUtils → 本类 getAllValues() → ConfigCache.getAll()，
 *       只有缓存未命中时才查库；</li>
 *   <li><b>修改</b>：逐项校验（类型 / 范围 / 选项）→ 仅更新发生变化的项 →
 *       写 sys_config_log（操作人、修改项、前后值、IP）→ 清空缓存；</li>
 *   <li><b>刷新</b>：refreshCache() 直接清空缓存，下次读取自动回源，无需重启服务。</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl implements SysConfigService {

    private final SysConfigMapper sysConfigMapper;
    private final SysConfigLogMapper sysConfigLogMapper;
    private final ConfigCache configCache;

    @Override
    public List<ConfigGroupVO> listGroups() {
        List<SysConfig> all = sysConfigMapper.selectList(
                new LambdaQueryWrapper<SysConfig>().orderByAsc(SysConfig::getId));

        Map<String, List<SysConfig>> grouped = all.stream()
                .collect(Collectors.groupingBy(SysConfig::getConfigGroup,
                        LinkedHashMap::new, Collectors.toList()));

        List<ConfigGroupVO> groups = new ArrayList<>(ConfigGroup.ordered().size());
        for (ConfigGroup group : ConfigGroup.ordered()) {
            groups.add(buildGroup(group.getCode(), group.getLabel(),
                    grouped.getOrDefault(group.getCode(), Collections.emptyList())));
        }

        // 兜底：数据库中存在、但枚举未登记的扩展分组，追加在末尾（新增配置分组无需改代码）
        grouped.forEach((code, items) -> {
            if (ConfigGroup.of(code) == null) {
                groups.add(buildGroup(code, code, items));
            }
        });
        return groups;
    }

    @Override
    public ConfigGroupVO getGroup(String groupCode) {
        ConfigGroup group = requireGroup(groupCode);
        List<SysConfig> items = sysConfigMapper.selectList(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigGroup, group.getCode())
                .orderByAsc(SysConfig::getId));
        return buildGroup(group.getCode(), group.getLabel(), items);
    }

    @Override
    public ConfigItemVO getItem(String key) {
        SysConfig config = sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
        if (config == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "配置项不存在：" + key);
        }
        return ConfigItemVO.of(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateGroup(String groupCode, ConfigUpdateDTO dto) {
        ConfigGroup group = requireGroup(groupCode);

        // 一次性取出该组所有配置，避免逐项查询
        List<SysConfig> configs = sysConfigMapper.selectList(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigGroup, group.getCode()));
        Map<String, SysConfig> byKey = configs.stream()
                .collect(Collectors.toMap(SysConfig::getConfigKey, config -> config));

        SysUser operator = currentOperatorOrNull();
        String ip = resolveIp();
        int changed = 0;

        for (ConfigUpdateDTO.Item item : dto.getItems()) {
            String key = item.getConfigKey() == null ? null : item.getConfigKey().trim();
            SysConfig config = byKey.get(key);
            if (config == null) {
                // 越组提交同样拦截，防止绕过分组权限修改其他分组配置
                throw new BusinessException(ResultCode.PARAM_ERROR,
                        "配置项不存在或不属于该分组：" + key);
            }

            String newValue = normalize(item.getConfigValue());
            validate(key, newValue);

            String oldValue = config.getConfigValue();
            if (Objects.equals(oldValue, newValue)) {
                // 值未变化：不更新、不记日志，避免产生噪音审计记录
                continue;
            }

            config.setConfigValue(newValue);
            sysConfigMapper.updateById(config);
            writeChangeLog(config, oldValue, newValue, operator, ip);
            changed++;
        }

        // 只要执行过保存就清一次缓存，保证其他请求立刻读到新值
        configCache.evictAll();
        log.info("[系统配置] 管理员 {} 保存分组 {}，实际变更 {} 项，IP={}",
                operator == null ? "unknown" : operator.getUsername(), group.getCode(), changed, ip);
        return changed;
    }

    @Override
    public void refreshCache() {
        configCache.evictAll();
        // 立即回源一次，让下一个请求直接命中新缓存，同时验证数据库可读
        int size = configCache.getAll().size();
        log.info("[系统配置] 手动刷新缓存完成，共 {} 项配置", size);
    }

    @Override
    public Map<String, String> getAllValues() {
        return configCache.getAll();
    }

    @Override
    public String getValue(String key, String defaultValue) {
        String value = configCache.getAll().get(key);
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    // ==================== 内部方法 ====================

    private ConfigGroupVO buildGroup(String code, String label, List<SysConfig> items) {
        ConfigGroupVO vo = new ConfigGroupVO();
        vo.setGroupCode(code);
        vo.setGroupName(label);
        vo.setItems(items.stream().map(ConfigItemVO::of).collect(Collectors.toList()));
        return vo;
    }

    private ConfigGroup requireGroup(String groupCode) {
        ConfigGroup group = ConfigGroup.of(groupCode);
        if (group == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "配置分组不存在：" + groupCode);
        }
        return group;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * 参数合法性校验：数值范围、开关取值、下拉选项、列表格式、文本长度
     */
    private void validate(String key, String value) {
        ConfigMetadata.ConfigItem meta = ConfigMetadata.get(key);
        if (meta == null) {
            // 未登记的扩展配置项：只做长度保护
            if (value.length() > 500) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "配置值长度不能超过 500：" + key);
            }
            return;
        }

        switch (meta.getType()) {
            case NUMBER: {
                if (!StringUtils.hasText(value)) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "配置项不能为空：" + key);
                }
                int number;
                try {
                    number = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "配置项必须为整数：" + key);
                }
                Integer min = meta.getMin();
                Integer max = meta.getMax();
                if (min != null && number < min) {
                    throw new BusinessException(ResultCode.PARAM_ERROR,
                            String.format("配置项 %s 不能小于 %d", key, min));
                }
                if (max != null && number > max) {
                    throw new BusinessException(ResultCode.PARAM_ERROR,
                            String.format("配置项 %s 不能大于 %d", key, max));
                }
                break;
            }
            case SWITCH: {
                if (!"0".equals(value) && !"1".equals(value)) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "开关类型配置只能是 0 或 1：" + key);
                }
                break;
            }
            case SELECT: {
                if (meta.getOptions() == null || !meta.getOptions().contains(value)) {
                    throw new BusinessException(ResultCode.PARAM_ERROR,
                            "配置项取值不在可选范围内：" + key + "，可选值 " + meta.getOptions());
                }
                break;
            }
            case LIST: {
                if (!StringUtils.hasText(value)) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "配置项不能为空：" + key);
                }
                boolean invalid = Arrays.stream(value.split(","))
                        .map(String::trim)
                        .anyMatch(part -> !part.matches("[A-Za-z0-9._-]{1,20}"));
                if (invalid) {
                    throw new BusinessException(ResultCode.PARAM_ERROR,
                            "列表配置项只能包含英文、数字与 . _ - 字符：" + key);
                }
                break;
            }
            case TEXT:
            default: {
                if (!StringUtils.hasText(value)) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "配置项不能为空：" + key);
                }
                if (value.length() > 500) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "配置值长度不能超过 500：" + key);
                }
                break;
            }
        }
    }

    /**
     * 写入配置变更日志：操作人、修改项、修改前后值、IP
     */
    private void writeChangeLog(SysConfig config, String oldValue, String newValue,
                                SysUser operator, String ip) {
        SysConfigLog changeLog = new SysConfigLog();
        changeLog.setConfigKey(config.getConfigKey());
        changeLog.setConfigName(config.getConfigName());
        changeLog.setOldValue(oldValue);
        changeLog.setNewValue(newValue);
        changeLog.setOperatorId(operator == null ? null : operator.getId());
        changeLog.setOperatorName(operator == null ? "unknown" : operator.getRealName());
        changeLog.setIp(ip);
        sysConfigLogMapper.insert(changeLog);
        log.info("[配置变更] {} : {} -> {}（操作人 {}，IP {}）",
                config.getConfigKey(), oldValue, newValue, changeLog.getOperatorName(), ip);
    }

    private SysUser currentOperatorOrNull() {
        try {
            return SecurityUtils.getUser();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析真实来源 IP：优先取反向代理头，最后回落到 remoteAddr
     */
    private String resolveIp() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}
