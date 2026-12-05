package com.ruoyi.campus.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报修工单对象 repair_order
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepairOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 工单ID */
    private Long id;

    /** 工单编号 */
    @Excel(name = "工单编号")
    private String orderNo;

    /** 报修人ID */
    @Excel(name = "报修人ID")
    private Long reporterId;

    /** 本次报修联系电话 */
    private String contactPhone;

    /** 报修对象名称 */
    @Excel(name = "报修对象名称")
    private String reportedItemName;

    /** 故障分类，使用字典 */
    @Excel(name = "故障分类，使用字典")
    private String faultType;

    /** 所属区域ID */
    @Excel(name = "所属区域ID")
    private Long areaId;

    /** 楼层，室外可为空 */
    private Long floorNo;

    /** 具体位置 */
    @Excel(name = "具体位置")
    private String locationDetail;

    /** 故障描述 */
    private String description;

    /** 关联设备ID，可为空 */
    private Long deviceId;

    /** 状态：0待派单 1待接单 2处理中 3待确认 4已完成 5已取消 6已驳回 */
    @Excel(name = "状态：0待派单 1待接单 2处理中 3待确认 4已完成 5已取消 6已驳回")
    private String status;

    /** 当前维修人员ID */
    @Excel(name = "当前维修人员ID")
    private Long assigneeId;

    /** 最近一次派单人ID */
    private Long dispatcherId;

    /** 最近一次派单时间 */
    private Date dispatchTime;

    /** 当前维修人员接单时间 */
    private Date acceptTime;

    /** 最近一次维修结果 */
    private String repairResult;

    /** 最近一次提交维修结果时间 */
    private Date repairFinishTime;

    /** 确认完成时间 */
    private Date completedTime;

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("orderNo", getOrderNo())
            .append("reporterId", getReporterId())
            .append("contactPhone", getContactPhone())
            .append("reportedItemName", getReportedItemName())
            .append("faultType", getFaultType())
            .append("areaId", getAreaId())
            .append("floorNo", getFloorNo())
            .append("locationDetail", getLocationDetail())
            .append("description", getDescription())
            .append("deviceId", getDeviceId())
            .append("status", getStatus())
            .append("assigneeId", getAssigneeId())
            .append("dispatcherId", getDispatcherId())
            .append("dispatchTime", getDispatchTime())
            .append("acceptTime", getAcceptTime())
            .append("repairResult", getRepairResult())
            .append("repairFinishTime", getRepairFinishTime())
            .append("completedTime", getCompletedTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
