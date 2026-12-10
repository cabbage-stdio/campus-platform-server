package com.ruoyi.campus.service.impl;

import com.ruoyi.campus.dto.StatisticsQueryDTO;
import com.ruoyi.campus.mapper.StatisticsMapper;
import com.ruoyi.campus.service.IStatisticsService;
import com.ruoyi.campus.vo.BookingStatisticsVO;
import com.ruoyi.campus.vo.OrderStatisticsVO;
import com.ruoyi.campus.vo.StatusCountVO;
import com.ruoyi.campus.vo.TrendCountVO;
import com.ruoyi.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;


@Service
@Slf4j
public class StatisticsServiceImpl implements IStatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;

    @Override
    public OrderStatisticsVO getOrderStatistics(StatisticsQueryDTO statisticsQueryDTO) {
        String granularity = resolveGranularity(statisticsQueryDTO);
        LocalDate startDate = statisticsQueryDTO.getStartDate();
        LocalDate endDate = statisticsQueryDTO.getEndDate();
        String dateFormat = switch (granularity) {
            case "DAY" -> "%Y-%m-%d";
            case "MONTH" -> "%Y-%m";
            default -> "%Y";
        };

        //统计总数
        Long totalOrders = statisticsMapper.selectOrderCount(startDate, endDate);
        //按时间统计总数
        List<TrendCountVO> trendCounts = statisticsMapper.selectOrderTrend(startDate, endDate, dateFormat);
        //按照状态统计总数
        List<StatusCountVO> statusCounts = statisticsMapper.selectOrderStatusCount(startDate, endDate);


        return new OrderStatisticsVO(
                startDate, endDate, granularity, totalOrders, statusCounts, trendCounts
        );
    }

    @Override
    public BookingStatisticsVO getBookingStatistics(StatisticsQueryDTO statisticsQueryDTO) {
        String granularity = resolveGranularity(statisticsQueryDTO);
        LocalDate startDate = statisticsQueryDTO.getStartDate();
        LocalDate endDate = statisticsQueryDTO.getEndDate();
        String dateFormat = switch (granularity) {
            case "DAY" -> "%Y-%m-%d";
            case "MONTH" -> "%Y-%m";
            default -> "%Y";
        };

        Long totalBookingCount = statisticsMapper.selectBookingCount(startDate, endDate);
        Long cancelledBookingCount = statisticsMapper.selectCancelledBookingCount(startDate, endDate);
        Long totalItemCount = statisticsMapper.selectBookingItemCount(startDate, endDate);

        List<StatusCountVO> itemStatusCounts = statisticsMapper.selectBookingItemStatusCount(startDate, endDate);
        List<TrendCountVO> trendCounts = statisticsMapper.selectBookingTrend(startDate, endDate, dateFormat);
        return new BookingStatisticsVO(
                startDate, endDate, granularity, totalBookingCount, cancelledBookingCount, totalItemCount, itemStatusCounts, trendCounts
        );
    }

    private String resolveGranularity(StatisticsQueryDTO query) {
        if (query == null)
            throw new ServiceException("统计参数不能为空");
        LocalDate startDate = query.getStartDate();
        LocalDate endDate = query.getEndDate();
        if (startDate == null || endDate == null)
            throw new ServiceException("统计时间不能为空");
        if (startDate.isAfter(endDate))
            throw new ServiceException("开始日期不能晚于结束日期");
        String granularity = query.getGranularity();
        if (granularity == null || granularity.isBlank() || "AUTO".equals(granularity))
            granularity = "DAY";
        if (!"DAY".equals(granularity) && !"MONTH".equals(granularity) && !"YEAR".equals(granularity))
            throw new ServiceException("无效的粒度参数");
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        long months = ChronoUnit.MONTHS.between(YearMonth.from(startDate), YearMonth.from(endDate)) + 1;
        if ("DAY".equals(granularity) && days > 60)
            granularity = "MONTH";
        if ("MONTH".equals(granularity) && months > 36)
            granularity = "YEAR";
        return granularity;
    }
}
