package com.ruoyi.campus.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class RepairOrderDispatchDTO {
    @NotNull(message = "请选择维修人员")
    @Positive(message = "维修人员ID必须大于0")
    private Long assigneeId;
}
