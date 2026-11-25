package com.hebei.tourism.controller;

import com.hebei.tourism.common.PageResult;
import com.hebei.tourism.common.Result;
import com.hebei.tourism.entity.Message;
import com.hebei.tourism.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/list")
    public Result<PageResult<Message>> list(@RequestParam(required = false) String type,
                                             @RequestParam(required = false) Integer isRead,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(messageService.list(userId, type, isRead, pageNum, pageSize));
    }

    @PutMapping("/read/{id}")
    public Result<String> markRead(@PathVariable Long id) {
        return messageService.markRead(id);
    }

    @PutMapping("/readAll")
    public Result<String> markAllRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return messageService.markAllRead(userId);
    }

    @GetMapping("/unreadCount")
    public Result<Integer> unreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(messageService.countUnread(userId));
    }
}
