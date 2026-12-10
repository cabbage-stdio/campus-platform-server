package com.ruoyi.campus.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingStatisticsVO {

    private LocalDate startDate;
    private LocalDate endDate;

    private String granularity;

    /** 区间内创建的预约主单数 */
    private Long totalBookingCount;

    /** 上述预约中，目前已取消的主单数 */
    private Long cancelledBookingCount;

    /** 上述预约包含的时段总数 */
    private Long totalItemCount;

    /** 时段当前的状态分布 */
    private List<StatusCountVO> itemStatusCounts;

    /** 按日、月或年汇总的预约主单创建数量 */
    private List<TrendCountVO> trendCounts;
}
