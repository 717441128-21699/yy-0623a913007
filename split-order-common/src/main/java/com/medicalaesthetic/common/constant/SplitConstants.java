package com.medicalaesthetic.common.constant;

public class SplitConstants {

    private SplitConstants() {}

    public static final String TRACE_ID = "traceId";

    public static final String LOCK_PREFIX = "split:lock:";

    public static final String LOCK_ORDER_PREFIX = "split:lock:order:";

    public static final String LOCK_RULE_PREFIX = "split:lock:rule:";

    public static final String LOCK_CUSTOMER_PREFIX = "split:lock:customer:";

    public static final String CACHE_RULE_PREFIX = "split:cache:rule:";

    public static final String CACHE_CUSTOMER_OWNERSHIP_PREFIX = "split:cache:ownership:";

    public static final String CACHE_CONSULTANT_PREFIX = "split:cache:consultant:";

    public static final long DEFAULT_LOCK_WAIT_TIME = 3;

    public static final long DEFAULT_LOCK_LEASE_TIME = 30;

    public static final int DEFAULT_RULE_CALC_PRECISION = 4;

    public static final int MAX_MANUAL_RETRY_COUNT = 3;

    public static final String ABNORMAL_SEPARATOR = ";";

    public static final String RULE_CODE_SEPARATOR = ",";

    public static final String STORE_SEPARATOR = ",";

    public static final String ITEM_TYPE_SEPARATOR = ",";
}
