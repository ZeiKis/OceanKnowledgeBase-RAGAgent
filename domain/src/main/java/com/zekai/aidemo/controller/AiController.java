package com.zekai.aidemo.controller;

import com.zekai.aidemo.config.AiConfig;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.TokenStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import javax.servlet.http.HttpServletResponse;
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
    public String chat(@RequestParam(defaultValue = "你是谁")String message){
        //调用springboot注入了进来的 聊天模型chatLanguageModel厘米的聊天方法
        String chat = chatLanguageModel.chat(message);
        //将大模型返回的内容传到浏览器
        return chat;
    }

//    //创建一个新的接口 带有聊天记忆的
//    @RequestMapping("/chat_memory")
//    public String chatMemory(@RequestParam(defaultValue = "你是谁")String message){
//        //调用 代理对象中的方法
//        return assistant.chat(message);
//    }

//    // 定义HTTP接口端点，处理带有记忆功能的流式聊天请求
//    @RequestMapping(value = "/memory_stream_chat",produces = "text/stream;charset=utf-8")
//    // 返回Flux<String>类型实现流式响应，参数message默认值为"我是谁"
//    public Flux<String> memoryStreamChat(
//            // 从请求参数获取用户消息，默认值"我是谁"
//            @RequestParam(defaultValue = "我是谁") String message,
//            // 注入HttpServletResponse对象（虽然响应式编程中通常不直接使用）
//            HttpServletResponse response) {
//
//        // 调用助手服务的流式接口，获取TokenStream对象
//        TokenStream stream = assistant.stream(message);
//
//        // 创建Flux流式响应
//        return Flux.create(sink -> {
//            // 设置部分响应回调：每次收到部分响应时通过sink发送数据
//            stream.onPartialResponse(s -> sink.next(s))
//                    // 设置完成回调：当收到完成信号时关闭流
//                    .onCompleteResponse(c-> sink.complete())
//                    // 设置错误回调：发生错误时传递错误信号 它的作用是将 sink 对象的 error 方法作为函数式接口的实现传递进去。
//                    .onError(sink::error)//stream.onError(error -> sink.error(error));
//                    // 启动流处理
//                    .start();
//        });
//    }

    @RequestMapping("/memoryId_chat")
    public String memoryChat(@RequestParam(defaultValue = "我是谁") String message,int userId){
        return assistantUnique.chat(userId,message,new Date().toString());
    }

    @RequestMapping(value = "/memoryId_stream_chat",produces = "text/stream;charset=utf-8")
    public Flux<String> memoryChatStream(@RequestParam(defaultValue = "我是谁") String message,int userId){
        TokenStream stream = assistant.stream(userId, message,new Date().toString());

        // 创建Flux流式响应
//        return Flux.create(sink -> {
//            // 设置部分响应回调：每次收到部分响应时通过sink发送数据
//            stream.onPartialResponse(s -> sink.next(s))
//                    // 设置完成回调：当收到完成信号时关闭流
//                    .onCompleteResponse(c-> sink.complete())
//                    // 设置错误回调：发生错误时传递错误信号 它的作用是将 sink 对象的 error 方法作为函数式接口的实现传递进去。
//                    .onError(sink::error)//stream.onError(error -> sink.error(error));
//                    // 启动流处理
//                    .start();
//        });

        return Flux.create(sink -> {
            // 设置部分响应回调：每次收到部分响应时通过sink发送数据
            stream.onPartialResponse(s -> sink.next(s))
                    // 设置完成回调：当收到完成信号时关闭流
                    .onCompleteResponse(c-> sink.complete())
                    // 设置错误回调：发生错误时传递错误信号 它的作用是将 sink 对象的 error 方法作为函数式接口的实现传递进去。
                    .onError(sink::error)//stream.onError(error -> sink.error(error));
                    // 启动流处理
                    .start();
        });
    }

}