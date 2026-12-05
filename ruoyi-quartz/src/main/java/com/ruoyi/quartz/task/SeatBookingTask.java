package com.ruoyi.quartz.task;

import com.ruoyi.campus.service.impl.SeatBookingExpireService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("seatBookingTask")
@RequiredArgsConstructor
public class SeatBookingTask {
    private final SeatBookingExpireService seatBookingExpireService;

    public void execute() {
        int count = seatBookingExpireService.processDueItems();

        if(count > 0)
            log.info("自动结束预约时段，本次处理 {} 条", count);
    }
}
