package com.zekai.aidemo.controller;

import com.zekai.aidemo.config.AiConfig;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.TokenStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Date;

@CrossOrigin
@RestController //表示他是一个控制器 可以直接返回字符串
@RequestMapping(("/ai"))
public class AiController {

    @Autowired
    ChatLanguageModel chatLanguageModel;

    //注入创建好的聊天代理对象
    @Autowired
    AiConfig.Assistant assistant;

    @Autowired
    AiConfig.AssistantUnique assistantUnique;

    //编写一个控制器 去接受来http请求
    @RequestMapping("/chat")
    public String chat(@RequestParam(defaultValue = "你是谁") String message) {
        //调用springboot注入了进来的 聊天模型chatLanguageModel厘米的聊天方法
        String chat = chatLanguageModel.chat(message);
        //将大模型返回的内容传到浏览器
        return chat;
    }

    @RequestMapping("/memoryId_chat")
    public String memoryChat(@RequestParam(defaultValue = "我是谁") String message, int userId) {
        return assistantUnique.chat(userId, message, new Date().toString());
    }

    @RequestMapping(value = "/memoryId_stream_chat", produces = "text/stream;charset=utf-8")
    public Flux<String> memoryChatStream(@RequestParam(defaultValue = "我是谁") String message, int userId) {
        TokenStream stream = assistant.stream(userId, message, new Date().toString());

        return Flux.create(sink -> {
            // 设置部分响应回调：每次收到部分响应时通过sink发送数据
            stream.onPartialResponse(s -> sink.next(s))
                    // 设置完成回调：当收到完成信号时关闭流
                    .onCompleteResponse(c -> sink.complete())
                    // 设置错误回调：发生错误时传递错误信号 它的作用是将 sink 对象的 error 方法作为函数式接口的实现传递进去。
                    .onError(sink::error)//stream.onError(error -> sink.error(error));
                    // 启动流处理
                    .start();
        });
    }

}