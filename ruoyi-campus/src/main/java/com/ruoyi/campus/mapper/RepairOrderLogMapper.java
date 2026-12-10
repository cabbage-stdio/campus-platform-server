package com.ruoyi.campus.mapper;

import java.util.List;
import com.ruoyi.campus.domain.RepairOrderLog;

/**
 * 报修工单流转记录Mapper接口
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
public interface RepairOrderLogMapper 
{
    /**
     * 查询报修工单流转记录
     * 
     * @param id 报修工单流转记录主键
     * @return 报修工单流转记录
     */
    public RepairOrderLog selectRepairOrderLogById(Long id);

    /**
     * 查询报修工单流转记录列表
     * 
     * @param repairOrderLog 报修工单流转记录
     * @return 报修工单流转记录集合
     */
    public List<RepairOrderLog> selectRepairOrderLogList(RepairOrderLog repairOrderLog);

    /**
     * 根据工单ID查询报修工单流转记录列表
     *
     * @param orderId 工单ID
     * @return 报修工单流转记录集合
     */
    public List<RepairOrderLog> selectRepairOrderLogListByOrderId(Long orderId);

    /**
     * 新增报修工单流转记录
     * 
     * @param repairOrderLog 报修工单流转记录
     * @return 结果
     */
    public int insertRepairOrderLog(RepairOrderLog repairOrderLog);

    /**
     * 修改报修工单流转记录
     * 
     * @param repairOrderLog 报修工单流转记录
     * @return 结果
     */
    public int updateRepairOrderLog(RepairOrderLog repairOrderLog);

    /**
     * 删除报修工单流转记录
     * 
     * @param id 报修工单流转记录主键
     * @return 结果
     */
    public int deleteRepairOrderLogById(Long id);

    /**
     * 批量删除报修工单流转记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRepairOrderLogByIds(Long[] ids);

    /**
     * 查询工单最近一次指定类型的操作日志。
     */
    RepairOrderLog selectLatestLog(Long orderId, String actionType);
}
