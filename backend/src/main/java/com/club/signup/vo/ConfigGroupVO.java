package com.club.signup.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 配置分组出参：一个 el-tab 对应一个分组
 */
@Data
public class ConfigGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分组编码：system / signup / security / upload */
    private String groupCode;

    /** 分组名称：基础系统参数 / 报名业务规则 / 安全策略 / 文件上传配置 */
    private String groupName;

    private List<ConfigItemVO> items = new ArrayList<>();
}
