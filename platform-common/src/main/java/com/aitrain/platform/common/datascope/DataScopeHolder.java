package com.aitrain.platform.common.datascope;

/**
 * 数据权限 ThreadLocal 持有器。
 */
public final class DataScopeHolder {

    private static final ThreadLocal<DataScopeContext> CONTEXT = new ThreadLocal<>();

    private DataScopeHolder() {
    }

    public static void set(DataScopeContext context) {
        CONTEXT.set(context);
    }

    public static DataScopeContext get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
