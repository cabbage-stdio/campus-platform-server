package com.ruoyi.web.controller.campus;

import com.ruoyi.campus.dto.StatisticsQueryDTO;
import com.ruoyi.campus.service.IStatisticsService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/campus/statistics")
public class StatisticsController extends BaseController {

    @Autowired
    private IStatisticsService statisticsService;

    @PreAuthorize("@ss.hasPermi('campus:statistics:query')")
    @GetMapping("/orders")
    public AjaxResult getOrderStatistics(StatisticsQueryDTO statisticsQueryDTO) {
        return success(statisticsService.getOrderStatistics(statisticsQueryDTO));
    }

    @PreAuthorize("@ss.hasPermi('campus:statistics:query')")
    @GetMapping("/bookings")
    public AjaxResult getBookingStatistics(StatisticsQueryDTO statisticsQueryDTO) {
        return success(statisticsService.getBookingStatistics(statisticsQueryDTO));
    }



}
