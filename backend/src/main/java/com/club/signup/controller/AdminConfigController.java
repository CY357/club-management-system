package com.club.signup.controller;

import com.club.signup.common.Result;
import com.club.signup.dto.ConfigUpdateDTO;
import com.club.signup.service.SysConfigService;
import com.club.signup.vo.ConfigGroupVO;
import com.club.signup.vo.ConfigItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理员端：系统配置（仅 ADMIN）
 * <p>
 * GET  /api/admin/configs/groups                 全部分组（一次拉取，含配置项与控件元数据）
 * GET  /api/admin/configs/groups/{group}        指定分组
 * GET  /api/admin/configs/key/{configKey}       按 key 查询单个配置
 * PUT  /api/admin/configs/groups/{group}        批量修改同分组配置项
 * POST /api/admin/configs/refresh               手动刷新内存缓存（无需重启）
 * <p>
 * 权限：SecurityConfig 中 /api/admin/** 已要求 ADMIN，
 * 这里再加方法级 @PreAuthorize("hasRole('ADMIN')") 双保险，
 * 即使后续 URL 规则调整也不会因漏配而放开。
 */
@RestController
@RequestMapping("/api/admin/configs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminConfigController {

    private final SysConfigService sysConfigService;

    /**
     * 全部分组（页面初始化调用，4 个 tab 的数据一次拿到）
     */
    @GetMapping("/groups")
    public Result<List<ConfigGroupVO>> groups() {
        return Result.success(sysConfigService.listGroups());
    }

    /**
     * 指定分组
     *
     * @param group system / signup / security / upload
     */
    @GetMapping("/groups/{group}")
    public Result<ConfigGroupVO> group(@PathVariable String group) {
        return Result.success(sysConfigService.getGroup(group));
    }

    /**
     * 按 key 查询单个配置
     * <p>
     * 使用 /key/{configKey} 而不是 /{configKey}，避免配置键中的点号被当作文件后缀截断。
     */
    @GetMapping("/key/{configKey}")
    public Result<ConfigItemVO> item(@PathVariable String configKey) {
        return Result.success(sysConfigService.getItem(configKey));
    }

    /**
     * 批量修改同分组配置项，保存后自动刷新缓存
     *
     * @return 实际变更的配置项数量
     */
    @PutMapping("/groups/{group}")
    public Result<Integer> update(@PathVariable String group,
                                  @Valid @RequestBody ConfigUpdateDTO dto) {
        int changed = sysConfigService.updateGroup(group, dto);
        return Result.success("配置已保存", changed);
    }

    /**
     * 手动刷新缓存：配置文件被外部直接修改时，调用此接口同步内存缓存
     */
    @PostMapping("/refresh")
    public Result<Void> refresh() {
        sysConfigService.refreshCache();
        return Result.success("配置缓存已刷新", null);
    }
}
