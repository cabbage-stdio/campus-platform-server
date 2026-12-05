package com.ruoyi.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepairOrderAttachmentDTO {
    /** 附件用途：0报修图片 1维修结果图片 2未修好反馈图片 */
    private String attachmentType;

    /** 原始文件名 */
    @NotBlank(message = "文件名不能为空")
    @Size(max = 255, message = "文件名不能超过255个字符")
    private String fileName;

    /** 文件访问路径或存储地址 */
    private String fileUrl;

    /** 文件大小，单位字节 */
    private Long fileSize;

    /** 文件类型，如image/jpeg */
    private String mimeType;

    /** 显示顺序 */
    private Integer sortOrder;
}
