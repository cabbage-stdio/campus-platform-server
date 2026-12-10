package com.ruoyi.campus.service.impl;

import java.util.*;
import java.util.concurrent.TimeUnit;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.campus.domain.RepairOrderAttachment;
import com.ruoyi.campus.domain.RepairOrderLog;
import com.ruoyi.campus.dto.*;
import com.ruoyi.campus.mapper.RepairOrderAttachmentMapper;
import com.ruoyi.campus.mapper.RepairOrderLogMapper;
import com.ruoyi.campus.vo.RepairOrderDetailVO;
import com.ruoyi.campus.vo.RepairOrderLogVO;
import com.ruoyi.campus.vo.RepairTechnicianVO;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.OrderNoUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.ruoyi.campus.mapper.RepairOrderMapper;
import com.ruoyi.campus.domain.RepairOrder;
import com.ruoyi.campus.service.IRepairOrderService;
import com.ruoyi.common.constant.UserConstants;
import org.springframework.transaction.annotation.Transactional;

/**
 * 报修工单Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-11-20
 */
@Service
public class RepairOrderServiceImpl implements IRepairOrderService

{
    @Autowired
    private RepairOrderMapper repairOrderMapper;

    @Autowired
    private RepairOrderLogMapper repairOrderLogMapper;

    @Autowired
    private RepairOrderAttachmentMapper repairOrderAttachmentMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${aliyun.oss.public-url}")
    private String ossPublicUrl;

    /**
     * 查询报修工单详情
     * 
     * @param id 报修工单主键
     * @return 报修工单
     */
    @Override
    public RepairOrderDetailVO selectRepairOrderById(Long id)
    {
        Long userId = SecurityUtils.getUserId();

        RepairOrderDetailVO repairOrderDetailVO = getOrderOrThrow(id);

        // 管理员可查看全部工单，报修人和维修人员只能查看与本人相关的工单。
        boolean canManage = SecurityUtils.hasPermi("campus:order:query");
        // 报修人可以查看自己的工单
        boolean isReporter = SecurityUtils.hasPermi("campus:order:my:query") && Objects.equals(userId, repairOrderDetailVO.getReporterId());
        // 维修人员可以查看自己负责的工单
        boolean isAssignedTechnician = SecurityUtils.hasPermi("campus:order:technician:query")
                && Objects.equals(userId, repairOrderDetailVO.getAssigneeId());
        if (!canManage && !isReporter && !isAssignedTechnician) {
            throw new ServiceException("无权限查看");
        }

        Long orderId = repairOrderDetailVO.getId();
        List<RepairOrderAttachment> attachments = repairOrderAttachmentMapper.selectRepairOrderAttachmentByOrderId(orderId);
        // 获取最近一次的反馈日志
        RepairOrderLog feedbackLog = repairOrderLogMapper.selectLatestLog(orderId, "REOPEN");
        // 获取最近一次的维修日志
        RepairOrderLog repairLog = repairOrderLogMapper.selectLatestLog(orderId, "REPAIR");
        // 获取最近一次的反馈日志
        if (feedbackLog != null){
            repairOrderDetailVO.setFeedbackReason(feedbackLog.getContent());
            repairOrderDetailVO.setFeedbackTime(feedbackLog.getCreateTime());
        }

        // 初始化图片列表
        List<String> reportImages = new ArrayList<>();
        List<String> repairImages = new ArrayList<>();
        List<String> feedbackImages = new ArrayList<>();

        // 遍历附件列表，将附件分类
        for (RepairOrderAttachment attachment : attachments) {
            // 获取附件的URL
            String key = attachment.getFileUrl();
            if(key==null || key.trim().isEmpty())
                continue;
            // 构建图片的URL
            String url = ossPublicUrl + "/" + attachment.getFileUrl();
            // 获取附件的类型
            String type = attachment.getAttachmentType();

            if ("0".equals(type)) {
                // 原始报修照片
                reportImages.add(url);
            } else if ("1".equals(type) && repairLog != null && Objects.equals(attachment.getLogId(), repairLog.getId())) {
                // 只展示最近一次维修提交的照片
                repairImages.add(url);
            } else if ("2".equals(type) && feedbackLog != null && Objects.equals(attachment.getLogId(), feedbackLog.getId())) {
                // 只展示最近一次反馈的照片
                feedbackImages.add(url);
            }
        }
        // 设置图片列表到工单详情VO
        repairOrderDetailVO.setReportImages(reportImages);
        repairOrderDetailVO.setRepairImages(repairImages);
        repairOrderDetailVO.setFeedbackImages(feedbackImages);

        List<RepairOrderLog> logs = repairOrderLogMapper.selectRepairOrderLogListByOrderId(orderId);
        List<RepairOrderLogVO> logVO = logs.stream().map(log -> {
            RepairOrderLogVO vo = new RepairOrderLogVO();
            BeanUtils.copyProperties(log, vo);
            return vo;
        }).toList();
        repairOrderDetailVO.setLogs(logVO);

        return repairOrderDetailVO;
    }

    /**
     * 查询报修工单列表
     * 
     * @param repairOrder 报修工单
     * @return 报修工单
     */
    @Override
    public List<RepairOrderDetailVO> selectRepairOrderList(RepairOrder repairOrder)
    {
        return repairOrderMapper.selectRepairOrderList(repairOrder);
    }

    /**
     * 新增报修工单
     * 
     * @param repairOrderCreateDTO 报修工单
     * @return 结果
     */
    @Override
    @Transactional
    public int insertRepairOrder(RepairOrderCreateDTO repairOrderCreateDTO)
    {
        // 获取图片信息列表
        List<RepairOrderAttachmentDTO> attachments = repairOrderCreateDTO.getAttachments();

        // 图片已通过上传接口上传，这里接收的是文件信息。
        checkAttachments(attachments);

        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrder repairOrder = new RepairOrder();
        BeanUtils.copyProperties(repairOrderCreateDTO, repairOrder);
        // 生成工单表信息
        repairOrder.setOrderNo(OrderNoUtils.generateRepairOrderNo("RO"));
        repairOrder.setReporterId(userId);
        repairOrder.setStatus("0");
        repairOrder.setCreateTime(now);
        repairOrder.setCreateBy(username);
        repairOrder.setUpdateBy(username);
        repairOrder.setUpdateTime(now);
        int row = repairOrderMapper.insertRepairOrder(repairOrder);
        //插入失败，抛出异常
        if (row != 1)
            throw new ServiceException("工单添加失败");

        //生成工单日志
        RepairOrderLog repairOrderLog = saveOrderLog(repairOrder, "提交工单", "SUBMIT", null, "0", null, now);

        //插入图片信息
        saveAttachments(attachments, repairOrder, repairOrderLog, "0", now, userId);

        return row;
    }

    /**
     * 修改报修工单
     * 
     * @param repairOrderUpdateDTO 报修工单
     * @return 结果
     */
    @Override
    @Transactional
    public int updateRepairOrder(RepairOrderUpdateDTO repairOrderUpdateDTO)
    {
        RepairOrder repairOrder = new RepairOrder();
        BeanUtils.copyProperties(repairOrderUpdateDTO, repairOrder);
        Long id = repairOrder.getId();
        // 根据id查询旧工单
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(id);
        checkReporter(oldOrder, userId);

        // 检查工单状态是否允许修改
        String status = oldOrder.getStatus();
        if (!"0".equals(status) && !"1".equals(status)) {
            throw new ServiceException("工单已处理，无法修改");
        }
        repairOrder.setReporterId(oldOrder.getReporterId());
        repairOrder.setUpdateBy(username);
        repairOrder.setUpdateTime(now);

        int row = repairOrderMapper.updateRepairOrder(repairOrder);
        if (row != 1) {
            throw new ServiceException("工单状态已变化，请刷新后重试");
        }
        return row;
    }

    /**
     * 批量删除报修工单
     * 
     * @param ids 需要删除的报修工单主键
     * @return 结果
     */
    @Override
    public int deleteRepairOrderByIds(Long[] ids)
    {
        return repairOrderMapper.deleteRepairOrderByIds(ids);
    }

    /**
     * 删除报修工单信息
     * 
     * @param id 报修工单主键
     * @return 结果
     */
    @Override
    public int deleteRepairOrderById(Long id)
    {
        return repairOrderMapper.deleteRepairOrderById(id);
    }

    /**
     * 获取维修技术人员信息
     *
     * @return 报修工单
     */
    @Override
    public List<RepairTechnicianVO> getRepairTechnician() {
        // 设置缓存键
        String key = CacheConstants.REPAIR_TECHNICIAN_KEY + "list:" + UserConstants.REPAIRTECHNICIAN_ID;
        // 从缓存中获取维修技术人员信息
        String json = stringRedisTemplate.opsForValue().get(key);
        // 缓存中存在维修技术人员信息，直接返回
        if (json!=null)
            return JSON.parseArray(json, RepairTechnicianVO.class);
        // 缓存中不存在维修技术人员信息，从数据库中获取
        List<RepairTechnicianVO> repairTechnician = repairOrderMapper.getRepairTechnician(UserConstants.REPAIRTECHNICIAN_ID);
        // 将维修技术人员信息存入缓存
        if (repairTechnician!=null)
            stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(repairTechnician), 5, TimeUnit.MINUTES);
        // 返回维修技术人员信息
        return repairTechnician;
    }

    /**
     * 分派订单
     * @param orderId 订单ID
     * @param assigneeId 指派人ID
     * @return 结果
     */
    @Override
    @Transactional
    public int dispatchOrder(Long orderId, Long assigneeId) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(orderId);
        if (!"0".equals(oldOrder.getStatus())) {
            throw new ServiceException("只有待派单状态的工单才能派单");
        }

        if (assigneeId==null)
            throw new RuntimeException("指派人不能为空");


        // 检查指派人是否存在
        int count=repairOrderMapper.countRepairTechnician(assigneeId, UserConstants.REPAIRTECHNICIAN_ID);
        // 指派人不存在, 抛出异常
        if(count==0)
            throw new RuntimeException("指派人不存在");

        // 创建新的状态信息
        RepairOrder repairOrder = RepairOrder.builder()
                .id(orderId)
                .assigneeId(assigneeId)
                .dispatcherId(userId)
                .dispatchTime(now)
                .build();
        repairOrder.setUpdateTime(now);
        repairOrder.setUpdateBy(username);
        // 更新订单状态
        int row = repairOrderMapper.dispatchRepairOrder(repairOrder);

        if (row != 1) {
            throw new ServiceException("工单状态已变化，请刷新后重试");
        }

        // 创建订单操作日志
        saveOrderLog(oldOrder, "指派人：" + assigneeId, "DISPATCH", "0", "1", assigneeId,now);

        return row;
    }

    /**
     * 重新指派订单
     * @param orderId
     * @param assigneeId
     * @return
     */
    @Override
    @Transactional
    public int reassignOrder(Long orderId, Long assigneeId) {
        // 数据校验
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(orderId);

        if (assigneeId==null)
            throw new RuntimeException("指派人不能为空");


        if(!"1".equals(oldOrder.getStatus()) && !"2".equals(oldOrder.getStatus()))
            throw new ServiceException("只有待接单和处理中状态的工单才能重新指派");

        // 检查指派人是否存在
        int count=repairOrderMapper.countRepairTechnician(assigneeId, UserConstants.REPAIRTECHNICIAN_ID);
        // 指派人不存在, 抛出异常
        if(count==0)
            throw new RuntimeException("指派人不存在");

        if(assigneeId.equals(oldOrder.getAssigneeId()))
            throw new RuntimeException("请选择其他维修人员");

        // 创建新的状态信息
        RepairOrder repairOrder = RepairOrder.builder()
                .id(orderId)
                .assigneeId(assigneeId)
                .dispatcherId(SecurityUtils.getUserId())
                .dispatchTime(now)
                .build();
        repairOrder.setUpdateTime(now);
        repairOrder.setUpdateBy(username);
        // 更新订单状态
        int row = repairOrderMapper.reassignOrder(repairOrder,oldOrder.getStatus(),oldOrder.getAssigneeId());

        if (row != 1) {
            throw new ServiceException("工单状态已变化，请刷新后重试");
        }

        // 创建订单操作日志
        saveOrderLog(oldOrder, "指派人：" + assigneeId, "REASSIGN", oldOrder.getStatus(), "1", assigneeId,now);

        return row;
    }

    /**
     * 驳回订单
     * @param orderId
     * @param reason
     * @return
     */
    @Override
    @Transactional
    public int rejectOrder(Long orderId, String reason) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(orderId);
        if(!"0".equals(oldOrder.getStatus()))
            throw new ServiceException("只有待派单状态的工单才能驳回");

        // 创建新的状态信息
        RepairOrder repairOrder = RepairOrder.builder()
                .id(orderId)
                .status("6")
                .build();
        repairOrder.setRemark(reason);
        repairOrder.setUpdateTime(now);
        repairOrder.setUpdateBy(username);
        int row = repairOrderMapper.rejectOrder(repairOrder);
        // 更新订单状态
        if (row != 1) {
            throw new ServiceException("工单状态已变化，请刷新后重试");
        }

        // 创建订单操作日志
        saveOrderLog(oldOrder, "驳回原因：" + reason, "REJECT", "0", "6", null,now);

        return row;
    }

    /**
     * 取消订单
     * @param orderId
     * @return
     */
    @Override
    @Transactional
    public int cancelOrder(Long orderId) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(orderId);
        checkReporter(oldOrder, userId);
        // 订单状态不是待派单和待接单，不能取消
        if (!"0".equals(oldOrder.getStatus()) && !"1".equals(oldOrder.getStatus()))
            throw new ServiceException("只有待派单和待接单状态的工单才能取消");

        // 创建新的状态信息
        RepairOrder newRepairOrder = RepairOrder.builder()
                .id(orderId)
                .reporterId(userId)
                .status("5")
                .build();
        newRepairOrder.setUpdateTime(now);
        newRepairOrder.setUpdateBy(SecurityUtils.getUsername());
        // 更新订单状态
        int row = repairOrderMapper.updateRepairOrder(newRepairOrder);
        // 订单状态更新失败，抛出异常
        if (row != 1)
            throw new ServiceException("工单状态已变化，请刷新后重试");

        // 创建订单操作日志
        saveOrderLog(oldOrder, "取消原因：" + "无", "CANCEL", oldOrder.getStatus(), "5", oldOrder.getAssigneeId(), now);

        return row;
    }

    /**
     * 未修好，重新打开订单
     * @param id
     * @param repairOrderReopenDTO
     * @return
     */
    @Override
    @Transactional
    public int reopenOrder(Long id, RepairOrderReopenDTO repairOrderReopenDTO) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(id);
        checkReporter(oldOrder, userId);

        if (repairOrderReopenDTO == null || repairOrderReopenDTO.getReason() == null
                || repairOrderReopenDTO.getReason().trim().isEmpty()) {
            throw new ServiceException("反馈原因不能为空");
        }

        String reason = repairOrderReopenDTO.getReason().trim();
        if (reason.length() > 500) {
            throw new ServiceException("反馈原因不能超过500个字符");
        }

        List<RepairOrderAttachmentDTO> attachments = repairOrderReopenDTO.getAttachments();
        checkAttachments(attachments);

        // 订单状态不是待确认，不能反馈未修好
        if(!"3".equals(oldOrder.getStatus()))
            throw new ServiceException("只有待确认状态的工单才能重新打开");
        //1. 创建新的状态信息
        RepairOrder newOrder = RepairOrder.builder()
                .id(id)
                .reporterId(userId)
                .build();
        newOrder.setUpdateTime(now);
        newOrder.setUpdateBy(username);
        int row = repairOrderMapper.reopenOrder(newOrder);
        if (row != 1)
            throw new ServiceException("工单状态已变化，请刷新后重试");

        //2. 创建订单操作日志
        RepairOrderLog repairOrderLog = saveOrderLog(oldOrder, "反馈原因：" + reason, "REOPEN", "3", "2", oldOrder.getAssigneeId(), now);

        //3. 创建反馈图片信息
        saveAttachments(attachments, newOrder, repairOrderLog, "2", now, userId);

        return row;
    }

    /**
     * 确认订单
     * @param id
     * @return
     */
    @Override
    @Transactional
    public int confirmOrder(Long id) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(id);
        checkReporter(oldOrder, userId);

        // 订单状态不是待确认，不能确认
        if(!"3".equals(oldOrder.getStatus()))
            throw new ServiceException("只有待确认状态的工单才能确认");
        // 创建新的状态信息
        RepairOrder newOrder = RepairOrder.builder()
                .id(id)
                .reporterId(userId)
                .completedTime(now)
                .build();
        newOrder.setUpdateBy(username);
        newOrder.setUpdateTime(now);
        int row = repairOrderMapper.confirmOrder(newOrder);
        if (row != 1)
            throw new ServiceException("工单状态已变化，请刷新后重试");

        // 创建订单操作日志
        saveOrderLog(oldOrder, "确认完成", "CONFIRM", "3", "4", oldOrder.getAssigneeId(),now);

        return row;
    }


    @Override
    @Transactional
    public int acceptOrder(Long id) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(id);
        checkAssignedTechnician(oldOrder, userId);

        if(!"1".equals(oldOrder.getStatus()))
            throw new ServiceException("只有待接单状态的工单才能接单");

        RepairOrder newOrder = RepairOrder.builder()
                .id(id)
                .assigneeId(userId)
                .build();
        newOrder.setAcceptTime(now);
        newOrder.setUpdateBy(username);
        newOrder.setUpdateTime(now);
        // 更新订单状态
        int row = repairOrderMapper.acceptOrder(newOrder);
        if (row != 1)
            throw new ServiceException("工单状态已变化，请刷新后重试");

        // 创建订单操作日志
        saveOrderLog(oldOrder, "接单完成", "ACCEPT", "1", "2", oldOrder.getAssigneeId(),now);

        return row;
    }

    @Override
    @Transactional
    public int completeOrder(Long id, RepairOrderCompeleteDTO repairOrderCompeleteDTO) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = DateUtils.getNowDate();

        RepairOrderDetailVO oldOrder = getOrderOrThrow(id);
        checkAssignedTechnician(oldOrder, userId);

        if (repairOrderCompeleteDTO == null || repairOrderCompeleteDTO.getRepairResult() == null
                || repairOrderCompeleteDTO.getRepairResult().trim().isEmpty()) {
            throw new ServiceException("维修说明不能为空");
        }

        String reason = repairOrderCompeleteDTO.getRepairResult().trim();
        if (reason.length() > 2000) {
            throw new ServiceException("维修说明不能超过2000个字符");
        }

        List<RepairOrderAttachmentDTO> attachments = repairOrderCompeleteDTO.getAttachments();
        checkAttachments(attachments);


        if(!"2".equals(oldOrder.getStatus()))
            throw new ServiceException("只有处理中状态的工单才能完成");

        // 创建新的订单信息
        RepairOrder newOrder = RepairOrder.builder()
                .id(id)
                .repairResult(reason)
                .repairFinishTime(now)
                .assigneeId(userId)
                .build();
        newOrder.setUpdateBy(username);
        newOrder.setUpdateTime(now);
        int row = repairOrderMapper.completeOrder(newOrder);
        if (row != 1)
            throw new ServiceException("工单状态已变化，请刷新后重试");

        // 创建订单操作日志
        RepairOrderLog repairOrderLog = saveOrderLog(oldOrder, reason, "REPAIR", "2", "3", oldOrder.getAssigneeId(), now);

        saveAttachments(attachments, newOrder, repairOrderLog, "1", now, userId);

        return row;
    }

    private RepairOrderDetailVO getOrderOrThrow(Long id){
        if (id == null)
            throw new ServiceException("工单ID不能为空");

        RepairOrderDetailVO order = repairOrderMapper.selectRepairOrderDetailById(id);

        if (order == null)
            throw new ServiceException("工单不存在");

        return order;
    }

    private void checkReporter(RepairOrder order, Long userId) {
        if (!Objects.equals(order.getReporterId(), userId)) {
            throw new ServiceException("只能操作自己提交的工单");
        }
    }

    private void checkAssignedTechnician(RepairOrder order, Long userId) {
        if (!Objects.equals(order.getAssigneeId(), userId)) {
            throw new ServiceException("只能操作分配给自己的工单");
        }
    }

    private void checkAttachments(List<RepairOrderAttachmentDTO> attachments){

        if (attachments == null || attachments.isEmpty()) {
            return;
        }

        if (attachments.size() > 5) {
            throw new ServiceException("每次最多上传5张照片");
        }

        // 图片已通过上传接口上传，这里接收的是文件信息。
            for (RepairOrderAttachmentDTO attachment : attachments) {
                if (attachment == null
                        || attachment.getFileUrl() == null
                        || attachment.getFileUrl().trim().isEmpty()) {
                    throw new ServiceException("反馈图片信息不完整");
                }
            }
    }

    private RepairOrderLog saveOrderLog(RepairOrder order, String content, String actionType, String beforeStatus, String afterStatus, Long afterAssigneeId,Date now){
        RepairOrderLog repairOrderLog = RepairOrderLog.builder()
                .orderId(order.getId())
                .actionType(actionType)
                .operatorId(SecurityUtils.getUserId())
                .operatorName(SecurityUtils.getUsername())
                .beforeStatus(beforeStatus)
                .afterStatus(afterStatus)
                .beforeAssigneeId(order.getAssigneeId())
                .afterAssigneeId(afterAssigneeId)
                .content(content)
                .build();
        repairOrderLog.setCreateTime(now);
        int logRow = repairOrderLogMapper.insertRepairOrderLog(repairOrderLog);
        if (logRow != 1 || repairOrderLog.getId() == null)
            throw new ServiceException("工单操作日志插入失败，请刷新后重试");
        return repairOrderLog;
    }

    private void saveAttachments(List<RepairOrderAttachmentDTO> attachments, RepairOrder repairOrder, RepairOrderLog repairOrderLog, String attachmentType , Date now, Long userId){
        if (attachments == null || attachments.isEmpty()) {
            return;
        }

        for (RepairOrderAttachmentDTO attachment : attachments) {
            RepairOrderAttachment repairOrderAttachment = RepairOrderAttachment.builder()
                    .orderId(repairOrder.getId())
                    .logId(repairOrderLog.getId())
                    .attachmentType(attachmentType)
                    .fileUrl(attachment.getFileUrl())
                    .fileName(attachment.getFileName())
                    .fileSize(attachment.getFileSize())
                    .mimeType(attachment.getMimeType())
                    .uploaderId(userId)
                    .sortOrder(attachment.getSortOrder())
                    .build();
            repairOrderAttachment.setCreateTime(now);
            int attachmentRow = repairOrderAttachmentMapper.insertRepairOrderAttachment(repairOrderAttachment);
            if (attachmentRow != 1)
                throw new ServiceException("工单附件保存失败");
        }

    }

}
