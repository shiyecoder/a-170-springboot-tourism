package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.AuditRecord;
import com.hebei.tourism.entity.MerchantInfo;
import com.hebei.tourism.entity.Message;
import com.hebei.tourism.mapper.AuditRecordMapper;
import com.hebei.tourism.mapper.MerchantInfoMapper;
import com.hebei.tourism.mapper.MessageMapper;
import com.hebei.tourism.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MerchantService {

    @Autowired
    private MerchantInfoMapper merchantInfoMapper;
    @Autowired
    private AuditRecordMapper auditRecordMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MessageMapper messageMapper;

    public Result<MerchantInfo> getInfo(Long userId) {
        MerchantInfo info = merchantInfoMapper.findByUserId(userId);
        if (info == null) return Result.error("商家信息不存在");
        return Result.success(info);
    }

    public Result<MerchantInfo> getById(Long id) {
        MerchantInfo info = merchantInfoMapper.findById(id);
        if (info == null) return Result.error("商家信息不存在");
        return Result.success(info);
    }

    @Transactional
    public Result<String> updateInfo(MerchantInfo merchantInfo) {
        merchantInfoMapper.update(merchantInfo);
        return Result.success("店铺信息更新成功");
    }

    public PageResult<MerchantInfo> list(String businessType, String auditStatus, String city, String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<MerchantInfo> list = merchantInfoMapper.findList(businessType, auditStatus, city, keyword);
        PageInfo<MerchantInfo> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    @Transactional
    public Result<String> audit(Long id, String auditStatus, String rejectReason, Long reviewerId) {
        MerchantInfo info = merchantInfoMapper.findById(id);
        if (info == null) return Result.error("商家不存在");

        merchantInfoMapper.updateAuditStatus(id, auditStatus, rejectReason);

        // 更新用户状态
        if ("APPROVED".equals(auditStatus)) {
            userMapper.updateStatus(info.getUserId(), 1);
        }

        // 发送消息
        Message msg = new Message();
        msg.setUserId(info.getUserId());
        msg.setType("AUDIT");
        if ("APPROVED".equals(auditStatus)) {
            msg.setTitle("入驻申请已通过");
            msg.setContent("恭喜！您的商家入驻申请已通过审核，可以开始运营您的店铺了。");
        } else {
            msg.setTitle("入驻申请被拒绝");
            msg.setContent("很抱歉，您的入驻申请未通过审核。拒绝原因：" + rejectReason);
        }
        messageMapper.insert(msg);

        return Result.success("审核完成");
    }
}
