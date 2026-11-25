package com.hebei.tourism.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Message;
import com.hebei.tourism.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    @Autowired
    private MessageMapper messageMapper;

    public PageResult<Message> list(Long userId, String type, Integer isRead, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Message> list = messageMapper.findByUserId(userId, type, isRead);
        PageInfo<Message> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    public Result<String> markRead(Long id) {
        messageMapper.markRead(id);
        return Result.success("已读");
    }

    public Result<String> markAllRead(Long userId) {
        messageMapper.markAllRead(userId);
        return Result.success("全部已读");
    }

    public int countUnread(Long userId) {
        return messageMapper.countUnread(userId);
    }
}
