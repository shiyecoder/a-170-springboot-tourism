package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.Message;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface MessageMapper {
    List<Message> findByUserId(@Param("userId") Long userId, @Param("type") String type, @Param("isRead") Integer isRead);
    int insert(Message message);
    int markRead(Long id);
    int markAllRead(Long userId);
    int countUnread(Long userId);
}
