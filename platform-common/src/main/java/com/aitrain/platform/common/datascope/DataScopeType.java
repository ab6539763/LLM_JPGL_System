package com.aitrain.platform.common.datascope;

/**
 * 数据权限范围类型。
 */
public enum DataScopeType {

    /** 全部数据 */
    ALL,
    /** 本校区 */
    CAMPUS,
    /** 本部门及子部门 */
    DEPT,
    /** 仅本人 */
    SELF,
    /** 自定义 */
    CUSTOM
}
