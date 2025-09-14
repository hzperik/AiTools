package com.neuedu.it.aitools.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
public class AiMHCController {
    @Autowired
    @Qualifier("chatMHCClient")
    private ChatClient chatClient;
    @GetMapping("/ai/chat/mhc")
    public String chat(String question){
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
