package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Complaint;
import com.hebei.tourism.entity.Message;
import com.hebei.tourism.mapper.ComplaintMapper;
import com.hebei.tourism.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintMapper complaintMapper;
    @Autowired
    private MessageMapper messageMapper;

    @Transactional
    public Result<String> submit(Complaint complaint) {
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        complaint.setComplaintNo("CP" + dateStr + String.format("%04d", new Random().nextInt(10000)));
        complaint.setStatus("PENDING");
        complaintMapper.insert(complaint);

        // 通知管理员
        Message msg = new Message();
        msg.setUserId(1L); // 通知管理员
        msg.setTitle("新投诉待处理");
        msg.setContent("有新的投诉待处理，请及时查看并处理。投诉单号：" + complaint.getComplaintNo());
        msg.setType("COMPLAINT");
        messageMapper.insert(msg);

        return Result.success("投诉提交成功，投诉单号：" + complaint.getComplaintNo());
    }

    @Transactional
    public Result<String> handle(Long id, String status, String result, Long handlerId) {
        complaintMapper.updateStatus(id, status, result, handlerId);

        Complaint complaint = complaintMapper.findById(id);
        if (complaint != null) {
            Message msg = new Message();
            msg.setUserId(complaint.getUserId());
            msg.setType("COMPLAINT");
            if ("COMPLETED".equals(status)) {
                msg.setTitle("投诉已处理");
                msg.setContent("您提交的投诉" + complaint.getComplaintNo() + "已处理完成，处理结果：" + result);
            } else {
                msg.setTitle("投诉处理中");
                msg.setContent("您提交的投诉" + complaint.getComplaintNo() + "正在处理中，请耐心等待。");
            }
            messageMapper.insert(msg);
        }

        return Result.success("操作成功");
    }

    public Result<String> withdraw(Long id, Long userId) {
        Complaint complaint = complaintMapper.findById(id);
        if (complaint == null) return Result.error("投诉不存在");
        if (!userId.equals(complaint.getUserId())) return Result.error("无权操作");
        if ("COMPLETED".equals(complaint.getStatus())) return Result.error("已完成的投诉无法撤诉");
        complaintMapper.updateStatus(id, "WITHDRAWN", "用户主动撤诉", null);
        return Result.success("撤诉成功");
    }

    public PageResult<Complaint> list(Long userId, String status, String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Complaint> list = complaintMapper.findList(userId, status, keyword);
        PageInfo<Complaint> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<Complaint> detail(Long id) {
        Complaint c = complaintMapper.findById(id);
        if (c == null) return Result.error("投诉不存在");
        return Result.success(c);
    }
}
