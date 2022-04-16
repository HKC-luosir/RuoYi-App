package com.ruoyi.framework.aspectj.lang.enums;

/**
 * 日志类型枚举
 * @author democxy
 * @version 2022/4/16 11:17
 */
public enum LogModuleEnum {

    BACK_MANAGER("back_manager", "后台管理"),

    PC_WEB("pc_web", "PC网站"),

    APP_WEB("app_web", "APP应用"),

    ;

    private String moduleType;

    private String moduleName;

    LogModuleEnum(String moduleType, String moduleName) {
        this.moduleType = moduleType;
        this.moduleName = moduleName;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
}
