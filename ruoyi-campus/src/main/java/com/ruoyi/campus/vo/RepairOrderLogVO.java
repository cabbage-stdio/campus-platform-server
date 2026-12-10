package com.ruoyi.campus.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class RepairOrderLogVO {
    /** 记录ID */
    private Long id;

    private String actionType;

    /** 操作人姓名快照 */
    private String operatorName;

    /** 操作内容快照 */
    private String content;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
