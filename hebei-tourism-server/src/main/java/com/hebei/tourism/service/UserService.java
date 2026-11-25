package com.hebei.tourism.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.MerchantInfo;
import com.hebei.tourism.entity.Message;
import com.hebei.tourism.entity.User;
import com.hebei.tourism.mapper.MerchantInfoMapper;
import com.hebei.tourism.mapper.MessageMapper;
import com.hebei.tourism.mapper.UserMapper;
import com.hebei.tourism.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MerchantInfoMapper merchantInfoMapper;
    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private JwtUtil jwtUtil;
    private static final Set<String> ALLOWED_ROLES = new HashSet<>(Arrays.asList("TOURIST", "MERCHANT", "ADMIN"));

    public Result<Map<String, Object>> login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("账号不存在");
        }
        String md5Pwd = DigestUtil.md5Hex(password);
        if (!md5Pwd.equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }
        if (user.getStatus() == 2) {
            if ("MERCHANT".equals(user.getRole())) {
                return Result.error("您的店铺入驻申请未审核，请等待");
            }
            return Result.error("账号待审核");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        // 如果是商家，返回商家信息
        if ("MERCHANT".equals(user.getRole())) {
            MerchantInfo merchantInfo = merchantInfoMapper.findByUserId(user.getId());
            data.put("merchantInfo", merchantInfo);
        }

        return Result.success("登录成功", data);
    }

    @Transactional
    public Result<String> register(User user) {
        // 检查用户名是否存在
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }

        // 密码加密
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));

        if ("TOURIST".equals(user.getRole())) {
            user.setStatus(1); // 游客直接激活
            if (user.getNickname() == null || user.getNickname().isEmpty()) {
                user.setNickname("游客" + System.currentTimeMillis() % 100000);
            }
            userMapper.insert(user);
            return Result.success("注册成功");
        } else if ("MERCHANT".equals(user.getRole())) {
            user.setStatus(2); // 商家待审核
            userMapper.insert(user);

            // 创建商家信息
            MerchantInfo merchantInfo = user.getMerchantInfo();
            if (merchantInfo != null) {
                merchantInfo.setUserId(user.getId());
                merchantInfo.setAuditStatus("PENDING");
                merchantInfoMapper.insert(merchantInfo);
            }

            // 发送消息
            Message msg = new Message();
            msg.setUserId(user.getId());
            msg.setTitle("入驻申请已提交");
            msg.setContent("您的商家入驻申请已提交，请耐心等待管理员审核。");
            msg.setType("AUDIT");
            messageMapper.insert(msg);

            return Result.success("注册成功，请等待管理员审核");
        }
        return Result.error("不支持的角色类型");
    }

    public Result<User> getInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) return Result.error("用户不存在");
        user.setPassword(null);
        return Result.success(user);
    }

    public Result<String> updateInfo(User user) {
        userMapper.update(user);
        return Result.success("更新成功");
    }

    public Result<String> changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) return Result.error("用户不存在");
        if (!DigestUtil.md5Hex(oldPassword).equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        if (newPassword.length() < 8) {
            return Result.error("新密码长度不能少于8位");
        }
        userMapper.updatePassword(userId, DigestUtil.md5Hex(newPassword));
        return Result.success("密码修改成功");
    }

    public Result<String> resetPassword(String username, String phone, String newPassword) {
        User user = userMapper.findByUsername(username);
        if (user == null) return Result.error("用户不存在");
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            return Result.error("手机号不匹配");
        }
        userMapper.updatePassword(user.getId(), DigestUtil.md5Hex(newPassword));
        return Result.success("密码重置成功");
    }

    public PageResult<User> listUsers(String role, Integer status, String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.findList(role, status, keyword);
        list.forEach(u -> u.setPassword(null));
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<String> updateUserStatus(Long userId, Integer status) {
        userMapper.updateStatus(userId, status);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<String> adminAddUser(User user, Long operatorId) {
        if (!isSuperAdmin(operatorId)) return Result.error("仅超级管理员可操作");
        if (user == null || user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().trim().length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        if (user.getRole() == null || !ALLOWED_ROLES.contains(user.getRole())) {
            return Result.error("角色不合法");
        }
        if (user.getNickname() == null || user.getNickname().trim().isEmpty()) {
            user.setNickname(user.getUsername());
        }
        if (user.getStatus() == null) {
            user.setStatus("MERCHANT".equals(user.getRole()) ? 2 : 1);
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        userMapper.insert(user);
        return Result.success("新增成功");
    }

    @Transactional
    public Result<String> adminUpdateUser(User user, Long operatorId) {
        if (!isSuperAdmin(operatorId)) return Result.error("仅超级管理员可操作");
        if (user == null || user.getId() == null) return Result.error("用户ID不能为空");

        User dbUser = userMapper.findById(user.getId());
        if (dbUser == null) return Result.error("用户不存在");
        if ("admin".equals(dbUser.getUsername()) && !dbUser.getId().equals(operatorId)) {
            return Result.error("超级管理员账号不允许被修改");
        }
        if (user.getRole() != null && !ALLOWED_ROLES.contains(user.getRole())) {
            return Result.error("角色不合法");
        }
        userMapper.adminUpdate(user);
        return Result.success("修改成功");
    }

    @Transactional
    public Result<String> adminDeleteUser(Long targetUserId, Long operatorId) {
        if (!isSuperAdmin(operatorId)) return Result.error("仅超级管理员可操作");
        if (targetUserId == null) return Result.error("用户ID不能为空");
        if (targetUserId.equals(operatorId)) return Result.error("不能删除当前登录账号");

        User target = userMapper.findById(targetUserId);
        if (target == null) return Result.error("用户不存在");
        if ("admin".equals(target.getUsername())) return Result.error("超级管理员账号不允许删除");

        userMapper.delete(targetUserId);
        return Result.success("删除成功");
    }

    private boolean isSuperAdmin(Long userId) {
        if (userId == null) return false;
        User operator = userMapper.findById(userId);
        return operator != null
                && "ADMIN".equals(operator.getRole())
                && "admin".equals(operator.getUsername());
    }
}
