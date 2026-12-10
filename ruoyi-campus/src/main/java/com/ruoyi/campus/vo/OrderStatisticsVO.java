package com.ruoyi.campus.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatisticsVO {

    /** 实际采用的查询范围 */
    private LocalDate startDate;
    private LocalDate endDate;

    /** 实际采用的粒度：DAY、MONTH、YEAR */
    private String granularity;

    /** 区间内创建的工单总数 */
    private Long totalOrders;

    /** 这些工单当前的状态分布 */
    private List<StatusCountVO> statusCounts;

    /** 按日、月或年汇总的创建数量 */
    private List<TrendCountVO> trendCounts;
}
