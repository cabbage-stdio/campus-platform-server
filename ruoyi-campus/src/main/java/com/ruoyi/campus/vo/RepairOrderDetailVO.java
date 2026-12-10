package com.ruoyi.campus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.campus.domain.RepairOrder;
import com.ruoyi.campus.domain.RepairOrderLog;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class RepairOrderDetailVO extends RepairOrder {

    /** 报修人姓名 */
    private String reporterName;

    /** 报修图片 */
    private List<String> reportImages;

    /** 区域名称 */
    private String areaName;

    /** 被指派人姓名 */
    private String assigneeName;

    /** 维修图片 */
    private List<String> repairImages;

    /** 报修人电话 */
    private String phoneNumber;

    /** 当前是否正在返修 */
    private Boolean reworkPending;

    /** 最近一次未修好反馈原因 */
    private String feedbackReason;

    /** 最近一次未修好反馈时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date feedbackTime;

    /** 最近一次未修好反馈的图片地址 */
    private List<String> feedbackImages;

    /** 日志列表 */
    private List<RepairOrderLogVO> logs;
}
