package com.ruoyi.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepairOrderRejectDTO {

    @NotBlank(message = "请填写驳回理由")
    @Size(max = 500, message = "驳回理由不能超过500个字符")
    private String reason;
}
