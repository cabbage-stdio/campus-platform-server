package com.ruoyi.campus.mapper;

import java.util.List;
import com.ruoyi.campus.domain.RepairOrderAttachment;

/**
 * 报修工单附件Mapper接口
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
public interface RepairOrderAttachmentMapper 
{
    /**
     * 查询报修工单附件
     * 
     * @param id 报修工单附件主键
     * @return 报修工单附件
     */
    public RepairOrderAttachment selectRepairOrderAttachmentById(Long id);

    /**
     * 查询报修工单附件列表
     * 
     * @param repairOrderAttachment 报修工单附件
     * @return 报修工单附件集合
     */
    public List<RepairOrderAttachment> selectRepairOrderAttachmentList(RepairOrderAttachment repairOrderAttachment);

    /**
     * 新增报修工单附件
     * 
     * @param repairOrderAttachment 报修工单附件
     * @return 结果
     */
    public int insertRepairOrderAttachment(RepairOrderAttachment repairOrderAttachment);

    /**
     * 修改报修工单附件
     * 
     * @param repairOrderAttachment 报修工单附件
     * @return 结果
     */
    public int updateRepairOrderAttachment(RepairOrderAttachment repairOrderAttachment);

    /**
     * 删除报修工单附件
     * 
     * @param id 报修工单附件主键
     * @return 结果
     */
    public int deleteRepairOrderAttachmentById(Long id);

    /**
     * 批量删除报修工单附件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRepairOrderAttachmentByIds(Long[] ids);

    /**
     * 根据工单ID查询附件列表
     * @param orderId
     * @return
     */
    List<RepairOrderAttachment> selectRepairOrderAttachmentByOrderId(Long orderId);
}
