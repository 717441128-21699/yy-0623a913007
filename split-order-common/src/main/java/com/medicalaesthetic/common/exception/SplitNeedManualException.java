package com.medicalaesthetic.common.exception;

public class SplitNeedManualException extends BusinessException {

    private static final long serialVersionUID = 1L;

    private final String abnormalCodes;
    private final String abnormalReasons;

    public SplitNeedManualException(String message, String abnormalCodes, String abnormalReasons) {
        super(2403, message);
        this.abnormalCodes = abnormalCodes;
        this.abnormalReasons = abnormalReasons;
    }

    public SplitNeedManualException(String abnormalCodes, String abnormalReasons) {
        super(2403, "需要人工处理");
        this.abnormalCodes = abnormalCodes;
        this.abnormalReasons = abnormalReasons;
    }

    public String getAbnormalCodes() {
        return abnormalCodes;
    }

    public String getAbnormalReasons() {
        return abnormalReasons;
    }
}
