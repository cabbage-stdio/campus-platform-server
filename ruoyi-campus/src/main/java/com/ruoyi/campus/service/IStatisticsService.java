package com.ruoyi.campus.service;


import com.ruoyi.campus.dto.StatisticsQueryDTO;
import com.ruoyi.campus.vo.BookingStatisticsVO;
import com.ruoyi.campus.vo.OrderStatisticsVO;

public interface IStatisticsService {

    OrderStatisticsVO getOrderStatistics(StatisticsQueryDTO statisticsQueryDTO);

    BookingStatisticsVO getBookingStatistics(StatisticsQueryDTO statisticsQueryDTO);
}
