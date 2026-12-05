package com.ruoyi.campus.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RepairOrderCompeleteDTO {

    @NotBlank(message = "维修结果不能为空")
    @Size(max = 2000, message = "不能超过2000个字符")
    private String repairResult;

    @Valid
    @Size(max = 5, message = "最多上传5张照片")
    private List<RepairOrderAttachmentDTO> attachments;
}
