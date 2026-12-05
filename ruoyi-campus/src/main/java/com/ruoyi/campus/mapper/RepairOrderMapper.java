package com.ruoyi.campus.mapper;

import java.util.List;
import com.ruoyi.campus.domain.RepairOrder;
import com.ruoyi.campus.vo.RepairOrderDetailVO;
import com.ruoyi.campus.vo.RepairTechnicianVO;
import org.apache.ibatis.annotations.Param;

/**
 * 报修工单Mapper接口
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
public interface RepairOrderMapper 
{
    /**
     * 查询报修工单
     * 
     * @param id 报修工单主键
     * @return 报修工单
     */
    public RepairOrderDetailVO selectRepairOrderDetailById(Long id);

    /**
     * 查询报修工单列表
     * 
     * @param repairOrder 报修工单
     * @return 报修工单集合
     */
    public List<RepairOrderDetailVO> selectRepairOrderList(RepairOrder repairOrder);

    /**
     * 新增报修工单
     * 
     * @param repairOrder 报修工单
     * @return 结果
     */
    public int insertRepairOrder(RepairOrder repairOrder);

    /**
     * 修改报修工单
     * 
     * @param repairOrder 报修工单
     * @return 结果
     */
    public int updateRepairOrder(RepairOrder repairOrder);

    /**
     * 删除报修工单
     * 
     * @param id 报修工单主键
     * @return 结果
     */
    public int deleteRepairOrderById(Long id);

    /**
     * 批量删除报修工单
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRepairOrderByIds(Long[] ids);

    /**
     * 查询报修工单列表
     * @return
     */
    public List<RepairTechnicianVO> getRepairTechnician(Long id);

    /**
     * 统计指定用户是否为启用状态的维修人员
     *
     * @param userId 用户ID
     * @param roleId 维修人员角色ID
     * @return 匹配数量，大于 0 表示存在
     */
    int countRepairTechnician( Long userId, Long roleId);

    /**
     * 分派报修工单
     * @param repairOrder
     * @return
     */
    int dispatchRepairOrder(RepairOrder repairOrder);


    /**
     * 重新分配报修工单
     * @param repairOrder
     * @return
     */
    int reassignOrder(@Param("order") RepairOrder repairOrder, @Param("beforeStatus") String beforeStatus, @Param("beforeAssigneeId") Long beforeAssigneeId);

    /**
     * 拒绝报修工单
     * @param repairOrder
     * @return
     */
    int rejectOrder(RepairOrder repairOrder);

    /**
     * 反馈未修好
     * @param newOrder
     */
    int reopenOrder(RepairOrder newOrder);

    /**
     * 确认修好
     * @param newOrder
     * @return
     */
    int confirmOrder(RepairOrder newOrder);

    /**
     * 接单
     * @param newOrder
     * @return
     */
    int acceptOrder(RepairOrder newOrder);

    /**
     * 完成报修工单
     * @param newOrder
     * @return
     */
    int completeOrder(RepairOrder newOrder);
}
