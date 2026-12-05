package com.ruoyi.campus.service.impl;

import com.ruoyi.campus.domain.SeatBookingItem;
import com.ruoyi.campus.mapper.SeatBookingItemMapper;
import com.ruoyi.campus.mapper.SeatSlotOccupancyMapper;
import com.ruoyi.common.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatBookingExpireService {

    private final SeatBookingItemMapper seatBookingItemMapper;

    private final SeatSlotOccupancyMapper seatSlotOccupancyMapper;

    @Transactional
    public int processDueItems(){
        Date now= DateUtils.getNowDate();

        int processed=0;

        List<SeatBookingItem> seatBookingItems = seatBookingItemMapper.selectDueItems(now);

        for (SeatBookingItem seatBookingItem : seatBookingItems) {
            int row = seatBookingItemMapper.timeoutIfDue(seatBookingItem.getId(), now);
            if(row==0)
                row=seatBookingItemMapper.finishIfDue(seatBookingItem.getId(), now);

            if(row==0)
                continue;

            seatSlotOccupancyMapper.deleteByBookingItemId(seatBookingItem.getId(), seatBookingItem.getBookingId());
            processed++;
        }
        return processed;
    }


}
