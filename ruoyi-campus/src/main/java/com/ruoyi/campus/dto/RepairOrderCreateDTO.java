package com.ruoyi.campus.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RepairOrderCreateDTO {
    @NotBlank(message = "请填写报修对象")
    @Size(max = 100, message = "报修对象不能超过100字")
    private String reportedItemName;

    @NotBlank(message = "请选择故障类型")
    private String faultType;

    @NotNull(message = "请选择所属区域")
    private Long areaId;

    @NotNull(message = "请选择所属楼层")
    private Long floorNo;

    @NotBlank(message = "请填写详细位置")
    private String locationDetail;

    @NotBlank(message = "请填写联系人电话")
    private String contactPhone;

    @NotBlank(message = "请填写故障描述")
    @Size(max = 2000, message = "故障描述不能超过2000字")
    private String description;

    @Valid
    @Size(max = 5, message = "最多上传5张照片")
    private List<RepairOrderAttachmentDTO> attachments;
}
