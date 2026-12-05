package com.ruoyi.campus.domain;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报修工单流转记录对象 repair_order_log
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
@Data
@Builder
public class RepairOrderLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long id;

    /** 工单ID */
    @Excel(name = "工单ID")
    private Long orderId;

    /** 操作类型：SUBMIT提交 DISPATCH派单 ACCEPT接单 REASSIGN改派 RETURN退回 REPAIR维修完成 CONFIRM确认 REOPEN未修好 CANCEL取消 REJECT驳回 */
    @Excel(name = "操作类型：SUBMIT提交 DISPATCH派单 ACCEPT接单 REASSIGN改派 RETURN退回 REPAIR维修完成 CONFIRM确认 REOPEN未修好 CANCEL取消 REJECT驳回")
    private String actionType;

    /** 操作人ID */
    @Excel(name = "操作人ID")
    private Long operatorId;

    /** 操作人姓名快照 */
    @Excel(name = "操作人姓名快照")
    private String operatorName;

    /** 操作前状态，首次提交为空 */
    @Excel(name = "操作前状态，首次提交为空")
    private String beforeStatus;

    /** 操作后状态 */
    @Excel(name = "操作后状态")
    private String afterStatus;

    /** 操作前维修人员ID */
    @Excel(name = "操作前维修人员ID")
    private Long beforeAssigneeId;

    /** 操作后维修人员ID */
    @Excel(name = "操作后维修人员ID")
    private Long afterAssigneeId;

    /** 操作说明、处理结果或原因 */
    @Excel(name = "操作说明、处理结果或原因")
    private String content;

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("orderId", getOrderId())
            .append("actionType", getActionType())
            .append("operatorId", getOperatorId())
            .append("operatorName", getOperatorName())
            .append("beforeStatus", getBeforeStatus())
            .append("afterStatus", getAfterStatus())
            .append("beforeAssigneeId", getBeforeAssigneeId())
            .append("afterAssigneeId", getAfterAssigneeId())
            .append("content", getContent())
            .append("createTime", getCreateTime())
            .toString();
    }
}
