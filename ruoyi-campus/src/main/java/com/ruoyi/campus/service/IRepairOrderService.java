package com.ruoyi.campus.service;

import java.util.List;
import com.ruoyi.campus.domain.RepairOrder;
import com.ruoyi.campus.dto.*;
import com.ruoyi.campus.vo.RepairOrderDetailVO;
import com.ruoyi.campus.vo.RepairTechnicianVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * 报修工单Service接口
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
public interface IRepairOrderService 
{
    /**
     * 查询报修工单
     * 
     * @param id 报修工单主键
     * @return 报修工单
     */
    public RepairOrderDetailVO selectRepairOrderById(Long id);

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
     * @param repairOrderCreateDTO 报修工单
     * @return 结果
     */
    public int insertRepairOrder(RepairOrderCreateDTO repairOrderCreateDTO);

    /**
     * 修改报修工单
     * 
     * @param repairOrderUpdateDTO 报修工单
     * @return 结果
     */
    public int updateRepairOrder(RepairOrderUpdateDTO repairOrderUpdateDTO);

    /**
     * 批量删除报修工单
     * 
     * @param ids 需要删除的报修工单主键集合
     * @return 结果
     */
    public int deleteRepairOrderByIds(Long[] ids);

    /**
     * 删除报修工单信息
     * 
     * @param id 报修工单主键
     * @return 结果
     */
    public int deleteRepairOrderById(Long id);

    /**
     * 获取维修员名单
     * @return
     */
    public List<RepairTechnicianVO> getRepairTechnician();


    /**
     * 分派工单
     * @param id
     * @param assigneeId
     */
    int dispatchOrder(Long id, Long assigneeId);

    /**
     * 重新分配工单
     * @param orderId
     * @param assigneeId
     * @return
     */
    int reassignOrder(Long orderId, Long assigneeId);

    /**
     * 驳回工单
     * @param orderId
     * @param reason
     * @return
     */
    int rejectOrder(Long orderId, @NotNull(message = "拒绝原因不能为空") String reason);

    /**
     * 取消工单
     * @param orderId
     * @return
     */
    int cancelOrder(Long orderId);

    /**
     * 未修好
     * @param id
     * @param repairOrderReopenDTO
     * @return
     */
    int reopenOrder(Long id, @Valid RepairOrderReopenDTO repairOrderReopenDTO);

    /**
     * 确认工单
     * @param id
     * @return
     */
    int confirmOrder(Long id);

    /**
     * 接单
     * @param id
     * @return
     */
    int acceptOrder(Long id);

    /**
     * 完成工单
     * @param id
     * @param repairOrderCompeleteDTO
     * @return
     */
    int completeOrder(Long id, @Valid RepairOrderCompeleteDTO repairOrderCompeleteDTO);
}
