package com.zekai.aidemo.controller;

import com.zekai.aidemo.entity.ChatHistory;
import com.zekai.aidemo.service.ChatHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin
public class ChatHistoryController {

    @Autowired
    private ChatHistoryService chatHistoryService;

    @RequestMapping("/getChatHistory")
    public List<ChatHistory> getChatHistory(Integer userId, int limit) {
        return chatHistoryService.getRecentMessages(userId, limit);
    }

}
