package com.ruoyi.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepairOrderUpdateDTO {

    /** 工单ID */
    private Long id;

    /** 区域ID */
    @NotNull(message = "请选择所属区域")
    private Long areaId;

    /** 联系电话 */
    @NotBlank(message = "请填写联系人电话")
    private String contactPhone;

    /** 描述 */
    @Size(max = 2000, message = "故障描述不能超过2000字")
    private String description;

    /** 故障类型 */
    @NotBlank(message = "请选择故障类型")
    private String faultType;

    /** 楼层编号 */
    @NotNull(message = "请选择所属楼层")
    private Long floorNo;

    /** 详细位置 */
    @NotBlank(message = "请填写详细位置")
    private String locationDetail;

    /** 报修物品名称 */
    @NotBlank(message = "请填写报修对象")
    @Size(max = 100, message = "报修对象不能超过100字")
    private String reportedItemName;
}
