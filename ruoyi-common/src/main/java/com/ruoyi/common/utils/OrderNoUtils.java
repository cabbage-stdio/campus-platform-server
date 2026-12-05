package com.ruoyi.common.utils;

import com.ruoyi.common.utils.uuid.UUID;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class OrderNoUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoUtils() {
    }

    /**
     * 生成维修订单号
     * @param key 传入两位key，如：MX
     * @return
     */
    public static String generateRepairOrderNo(String key) {
        String time= LocalDateTime.now(ZoneId.of("Asia/Shanghai")).format(FORMATTER);

        String random= UUID.randomUUID().toString().replace("-", "").substring(0,16);

        return key + time + random;
    }

}
