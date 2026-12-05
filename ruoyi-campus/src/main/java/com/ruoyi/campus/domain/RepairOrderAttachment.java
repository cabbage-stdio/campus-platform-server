package com.ruoyi.campus.domain;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报修工单附件对象 repair_order_attachment
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
@Data
@Builder
public class RepairOrderAttachment extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 附件ID */
    private Long id;

    /** 工单ID */
    @Excel(name = "工单ID")
    private Long orderId;

    /** 所属流转记录ID */
    private Long logId;

    /** 附件用途：0报修图片 1维修结果图片 2未修好反馈图片 */
    @Excel(name = "附件用途：0报修图片 1维修结果图片 2未修好反馈图片")
    private String attachmentType;

    /** 原始文件名 */
    @Excel(name = "原始文件名")
    private String fileName;

    /** 文件访问路径或存储地址 */
    @Excel(name = "文件访问路径或存储地址")
    private String fileUrl;

    /** 文件大小，单位字节 */
    @Excel(name = "文件大小，单位字节")
    private Long fileSize;

    /** 文件类型，如image/jpeg */
    @Excel(name = "文件类型，如image/jpeg")
    private String mimeType;

    /** 上传人ID */
    @Excel(name = "上传人ID")
    private Long uploaderId;

    /** 显示顺序 */
    @Excel(name = "显示顺序")
    private Integer sortOrder;

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("orderId", getOrderId())
            .append("logId", getLogId())
            .append("attachmentType", getAttachmentType())
            .append("fileName", getFileName())
            .append("fileUrl", getFileUrl())
            .append("fileSize", getFileSize())
            .append("mimeType", getMimeType())
            .append("uploaderId", getUploaderId())
            .append("sortOrder", getSortOrder())
            .append("createTime", getCreateTime())
            .toString();
    }
}
