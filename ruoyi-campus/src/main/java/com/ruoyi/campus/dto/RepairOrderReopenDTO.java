package com.ruoyi.campus.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RepairOrderReopenDTO {

    @NotBlank(message = "原因不能为空")
    @Size(max = 500, message = "原因不能超过500个字符")
    private String reason;

    @Valid
    @Size(max = 5, message = "最多上传5张照片")
    private List<RepairOrderAttachmentDTO> attachments;
}
