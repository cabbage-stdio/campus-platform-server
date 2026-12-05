package com.ruoyi.web.controller.campus;

import java.util.List;

import com.ruoyi.campus.dto.*;
import com.ruoyi.campus.vo.RepairOrderDetailVO;
import com.ruoyi.common.utils.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.campus.domain.RepairOrder;
import com.ruoyi.campus.service.IRepairOrderService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 报修工单Controller
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
@RestController
@RequestMapping("/campus/order")
public class RepairOrderController extends BaseController
{
    @Autowired
    private IRepairOrderService repairOrderService;

    /**
     * 查询报修工单列表
     */
    @PreAuthorize("@ss.hasPermi('campus:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(RepairOrder repairOrder)
    {
        startPage();
        List<RepairOrderDetailVO> list = repairOrderService.selectRepairOrderList(repairOrder);
        return getDataTable(list);
    }

    /**
     * 获取报修工单详细信息
     */
    @PreAuthorize("@ss.hasAnyPermi('campus:order:query,campus:order:my:query,campus:order:technician:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(repairOrderService.selectRepairOrderById(id));
    }

    /**
     * 获取维修员名单
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:query')")
    @GetMapping("/technicians")
    public AjaxResult getRepairTechnician()
    {
        return success(repairOrderService.getRepairTechnician());
    }

    /**
     * 派单
     * @param id
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:edit')")
    @Log(title = "派单", businessType = BusinessType.OTHER)
    @PutMapping("/{id}/dispatch")
    public AjaxResult dispatchOrder(@PathVariable Long id, @Valid @RequestBody RepairOrderDispatchDTO repairOrderDispatchDTO){
        if (repairOrderService.dispatchOrder(id, repairOrderDispatchDTO.getAssigneeId()) == 0) {
            return error("派单失败");
        }
        return success("派单成功");
    }

    /**
     * 修改派单信息
     * @param id
     * @param repairOrderDispatchDTO
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:edit')")
    @Log(title = "修改派单信息", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/reassign")
    public AjaxResult reassign(@PathVariable Long id,@Valid @RequestBody RepairOrderDispatchDTO repairOrderDispatchDTO){
        return toAjax(repairOrderService.reassignOrder(id, repairOrderDispatchDTO.getAssigneeId()));
    }

    /**
     * 驳回
     * @param id
     * @param repairOrderRejectDTO
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:edit')")
    @Log(title = "驳回", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/reject")
    public AjaxResult rejectOrder(@PathVariable Long id, @Valid @RequestBody RepairOrderRejectDTO repairOrderRejectDTO){
        return toAjax(repairOrderService.rejectOrder(id, repairOrderRejectDTO.getReason()));
    }

    /**
     * 新增报修工单
     */
    @PreAuthorize("@ss.hasPermi('campus:order:add')")
    @Log(title = "报修工单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Valid @RequestBody RepairOrderCreateDTO repairOrderCreateDTO)
    {
        return toAjax(repairOrderService.insertRepairOrder(repairOrderCreateDTO));
    }

    /**
     * 修改报修工单
     */
    @PreAuthorize("@ss.hasAnyPermi('campus:order:edit,campus:order:my:edit')")
    @Log(title = "报修工单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody RepairOrderUpdateDTO repairOrderUpdateDTO)
    {
        return toAjax(repairOrderService.updateRepairOrder(repairOrderUpdateDTO));
    }

    /**
     * 获取当前用户报修工单列表
     */
    @PreAuthorize("@ss.hasPermi('campus:order:my:query')")
    @Log(title = "获取当前用户报修工单列表", businessType = BusinessType.OTHER)
    @GetMapping("/my/list")
    public TableDataInfo myList(RepairOrder repairOrder) {
        repairOrder.setReporterId(SecurityUtils.getUserId());
        startPage();
        List<RepairOrderDetailVO> list = repairOrderService.selectRepairOrderList(repairOrder);
        return getDataTable(list);
    }

    /**
     * 取消报修工单
     * @param id
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:my:cancel')")
    @Log(title = "取消报修工单", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/cancel")
    public AjaxResult cancel(@PathVariable Long id){
        return toAjax(repairOrderService.cancelOrder(id));
    }

    /**
     * 未修好
     * @param id
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:my:reopen')")
    @Log(title = "未修好", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/reopen")
    public AjaxResult reopen(@PathVariable Long id, @Valid @RequestBody RepairOrderReopenDTO repairOrderReopenDTO){
        return toAjax(repairOrderService.reopenOrder(id,repairOrderReopenDTO));
    }

    /**
     * 确认修好
     * @param id
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:my:confirm')")
    @Log(title = "确认修好", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/confirm")
    public AjaxResult confirm(@PathVariable Long id){
        return toAjax(repairOrderService.confirmOrder(id));
    }

    /**
     * 导出报修工单列表
     */
    @PreAuthorize("@ss.hasPermi('campus:order:export')")
    @Log(title = "报修工单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RepairOrder repairOrder) {
        List<RepairOrderDetailVO> list = repairOrderService.selectRepairOrderList(repairOrder);
        ExcelUtil<RepairOrderDetailVO> util = new ExcelUtil<RepairOrderDetailVO>(RepairOrderDetailVO.class);
        util.exportExcel(response, list, "报修工单数据");
    }

    /**
     * 获取当前用户的报修工单列表
     * @param repairOrder
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:technician:list')")
    @GetMapping("/technician/list")
    @Log(title = "获取报修工单列表", businessType = BusinessType.OTHER)
    public TableDataInfo getTechnicianOrderList(RepairOrder repairOrder) {
        repairOrder.setAssigneeId(SecurityUtils.getUserId());
        startPage();
        List<RepairOrderDetailVO> list = repairOrderService.selectRepairOrderList(repairOrder);
        return getDataTable(list);
    }

    /**
     * 接单
     * @param id
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:technician:accept')")
    @PutMapping("/{id}/accept")
    @Log(title = "接单", businessType = BusinessType.UPDATE)
    public AjaxResult accept(@PathVariable Long id){
        return success(repairOrderService.acceptOrder(id));
    }

    /**
     * 完成维修
     * @param id
     * @return
     */
    @PreAuthorize("@ss.hasPermi('campus:order:technician:repair')")
    @PutMapping("/{id}/repair")
    @Log(title = "完成维修", businessType = BusinessType.UPDATE)
    public AjaxResult complete(@PathVariable Long id, @Valid @RequestBody RepairOrderCompeleteDTO repairOrderCompeleteDTO){
        return success(repairOrderService.completeOrder(id, repairOrderCompeleteDTO));
    }

}
