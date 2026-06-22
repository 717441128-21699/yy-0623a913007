package com.medicalaesthetic.common.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class NoGenerator {

    private static final AtomicInteger SPLIT_SEQ = new AtomicInteger(0);
    private static final AtomicInteger AUDIT_SEQ = new AtomicInteger(0);
    private static final AtomicInteger APPEAL_SEQ = new AtomicInteger(0);
    private static final AtomicInteger BATCH_SEQ = new AtomicInteger(0);
    private static final AtomicInteger LOG_SEQ = new AtomicInteger(0);
    private static final AtomicInteger FINANCE_SEQ = new AtomicInteger(0);

    private static final String SPLIT_PREFIX = "SP";
    private static final String AUDIT_PREFIX = "AU";
    private static final String APPEAL_PREFIX = "AP";
    private static final String BATCH_PREFIX = "BA";
    private static final String LOG_PREFIX = "LG";
    private static final String FINANCE_PREFIX = "FI";

    private static String getDateStr() {
        return DateUtil.format(new Date(), "yyyyMMddHHmmss");
    }

    private static int getSeq(AtomicInteger counter, int max) {
        int seq = counter.incrementAndGet();
        if (seq > max) {
            counter.set(1);
            seq = 1;
        }
        return seq;
    }

    public static String genSplitNo() {
        String dateStr = getDateStr();
        int seq = getSeq(SPLIT_SEQ, 9999);
        return SPLIT_PREFIX + dateStr + StrUtil.padPre(String.valueOf(seq), 4, '0');
    }

    public static String genAuditNo() {
        String dateStr = getDateStr();
        int seq = getSeq(AUDIT_SEQ, 9999);
        return AUDIT_PREFIX + dateStr + StrUtil.padPre(String.valueOf(seq), 4, '0');
    }

    public static String genAppealNo() {
        String dateStr = getDateStr();
        int seq = getSeq(APPEAL_SEQ, 9999);
        return APPEAL_PREFIX + dateStr + StrUtil.padPre(String.valueOf(seq), 4, '0');
    }

    public static String genBatchNo() {
        String dateStr = getDateStr();
        int seq = getSeq(BATCH_SEQ, 9999);
        return BATCH_PREFIX + dateStr + StrUtil.padPre(String.valueOf(seq), 4, '0');
    }

    public static String genLogNo() {
        String dateStr = getDateStr();
        int seq = getSeq(LOG_SEQ, 9999);
        return LOG_PREFIX + dateStr + StrUtil.padPre(String.valueOf(seq), 4, '0');
    }

    public static String genFinanceNo() {
        String dateStr = getDateStr();
        int seq = getSeq(FINANCE_SEQ, 9999);
        return FINANCE_PREFIX + dateStr + StrUtil.padPre(String.valueOf(seq), 4, '0');
    }

    public static String genTraceId() {
        return "T" + System.currentTimeMillis() + StrUtil.padPre(String.valueOf((int)(Math.random()*10000)), 4, '0');
    }
}
