package com.club.signup.service;

import com.club.signup.dto.ConfigUpdateDTO;
import com.club.signup.vo.ConfigGroupVO;
import com.club.signup.vo.ConfigItemVO;

import java.util.List;
import java.util.Map;

/**
 * 系统配置业务接口
 */
public interface SysConfigService {

    /**
     * 全部分组（含配置项与元数据），页面初始化时一次拉取
     */
    List<ConfigGroupVO> listGroups();

    /**
     * 指定分组
     *
     * @param groupCode system / signup / security / upload
     */
    ConfigGroupVO getGroup(String groupCode);

    /**
     * 按 key 查询单个配置项
     */
    ConfigItemVO getItem(String key);

    /**
     * 批量修改同分组配置项
     * <p>
     * 逐项做类型 / 范围校验，只更新值发生变化的项，并写入配置变更日志；
     * 任一配置项不合法整组回滚。
     *
     * @return 实际更新的配置项数量
     */
    int updateGroup(String groupCode, ConfigUpdateDTO dto);

    /**
     * 手动刷新内存缓存（无需重启服务）
     */
    void refreshCache();

    /**
     * 供 ConfigUtils 使用：读取全量配置（走缓存）
     */
    Map<String, String> getAllValues();

    /**
     * 供 ConfigUtils 使用：读取单个配置值
     *
     * @param key          配置键
     * @param defaultValue 配置缺失时返回的默认值
     */
    String getValue(String key, String defaultValue);
}
