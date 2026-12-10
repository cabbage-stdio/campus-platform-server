package com.ruoyi.campus.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TrendCountVO {

    /** DAY：2026-12-08；MONTH：2026-12；YEAR：2026 */
    private String period;

    private Long count;
}
