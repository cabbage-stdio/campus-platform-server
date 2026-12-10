package com.ruoyi.campus.mapper;


import com.ruoyi.campus.vo.StatusCountVO;
import com.ruoyi.campus.vo.TrendCountVO;

import java.time.LocalDate;
import java.util.List;

public interface StatisticsMapper {
    /**
     * 按时间统计工单总数
     * @param startDate
     * @param endDate
     * @param dateFormat
     * @return
     */
    List<TrendCountVO> selectOrderTrend(LocalDate startDate, LocalDate endDate, String dateFormat);

    /**
     * 统计工单总数
     * @param startDate
     * @param endDate
     * @return
     */
    Long selectOrderCount(LocalDate startDate, LocalDate endDate);

    /**
     * 按状态统计工单总数
     * @param startDate
     * @param endDate
     * @return
     */
    List<StatusCountVO> selectOrderStatusCount(LocalDate startDate, LocalDate endDate);

    /**
     * 统计预约总数
     * @param startDate
     * @param endDate
     * @return
     */
    Long selectBookingCount(LocalDate startDate, LocalDate endDate);

    /**
     * 统计取消的预约总数
     * @param startDate
     * @param endDate
     * @return
     */
    Long selectCancelledBookingCount(LocalDate startDate, LocalDate endDate);

    /**
     * 统计预约商品总数
     * @param startDate
     * @param endDate
     * @return
     */
    Long selectBookingItemCount(LocalDate startDate, LocalDate endDate);

    /**
     * 统计时段当前的状态分布
     * @param startDate
     * @param endDate
     * @return
     */
    List<StatusCountVO> selectBookingItemStatusCount(LocalDate startDate, LocalDate endDate);

    /**
     * 按时间统计预约总数
     * @param startDate
     * @param endDate
     * @param dateFormat
     * @return
     */
    List<TrendCountVO> selectBookingTrend(LocalDate startDate, LocalDate endDate, String dateFormat);
}
