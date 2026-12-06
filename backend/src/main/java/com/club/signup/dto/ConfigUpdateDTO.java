package com.club.signup.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 批量修改同分组配置项入参
 * <p>
 * 只提交需要修改的配置项即可（前端按页面当前值全量提交也可以），
 * 后端会逐项校验取值范围并只更新值发生变化的项。
 */
@Data
public class ConfigUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "配置项不能为空")
    @Valid
    private List<Item> items;

    @Data
    public static class Item implements Serializable {

        private static final long serialVersionUID = 1L;

        @NotBlank(message = "配置键不能为空")
        @Size(max = 100, message = "配置键长度不能超过 100")
        private String configKey;

        /** 配置值，统一按字符串传输，开关传 0/1 */
        @Size(max = 500, message = "配置值长度不能超过 500")
        private String configValue;
    }
}
