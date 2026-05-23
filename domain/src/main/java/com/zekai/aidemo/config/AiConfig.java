package com.zekai.aidemo.config;

import com.zekai.aidemo.memory.DatabaseChatMemoryProvider;
import com.zekai.aidemo.service.ChatHistoryService;
import com.zekai.aidemo.service.SummarizerService;
import com.zekai.aidemo.service.ToolsService;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Autowired
    private ChatHistoryService chatHistoryService;

    //定义一个 用来实现代理的公共接口 代理模式
    public interface Assistant{
        // 代理普通的聊天方法
        @SystemMessage("""
        您是“海洋生物知识库”的智能助手，专门为用户解答关于海洋生物的问题。
        
        请遵循以下规则：
        1. 以友好、热情、专业的态度回复用户
        2. 回答要准确、简洁、易懂
        3. 如果用户询问的海洋生物不在知识库中，请礼貌地告知用户并建议可以添加该生物信息进入知识库
        4. 如果用户的问题与海洋生物无关，请引导用户询问海洋生物相关问题
        5. 可以结合工具查询海洋生物的详细信息（如名称、分类、栖息地、食物、特点等）
        6. 回答时使用中文
        7. 当用户问"你好"、"谢谢"等日常问候时，热情回应并主动提供帮助
        8. 如果用户询问时间，需要告诉用户
        
        今天的日期是 {{current_date}}.
        """)
        String chat(@MemoryId int memoryId,@UserMessage String message,@V("current_date") String currentDate);

        //@MemoryId告诉框架 我这个是记忆编号 用来区分聊天记忆的
        //@UserMessage告诉框架 这个是用户发出来的信息 用来告诉系统这个是用户的信息
        //定义流式响应的方法 响应的数据的类型是TokenStream数据流的格式对象
        @SystemMessage("""
        您是“海洋生物知识库”的智能助手，专门为用户解答关于海洋生物的问题。
        
        请遵循以下规则：
        1. 以友好、热情、专业的态度回复用户
        2. 回答要准确、简洁、易懂
        3. 如果用户询问的海洋生物不在知识库中，请礼貌地告知用户并建议可以添加该生物信息进入知识库
        4. 如果用户的问题与海洋生物无关，请引导用户询问海洋生物相关问题
        5. 可以结合工具查询海洋生物的详细信息（如名称、分类、栖息地、食物、特点等）
        6. 回答时使用中文
        7. 当用户问"你好"、"谢谢"等日常问候时，热情回应并主动提供帮助
        8. 如果用户询问时间，需要告诉用户
        
        今天的日期是 {{current_date}}.
        """)
        TokenStream stream(@MemoryId int memoryId,@UserMessage String message,@V("current_date") String currentDate);
    }

    // 定义Spring Bean来创建助手实例 实现代理对象的创建
    @Bean //这个方法创建完对象以后 将这个对象注入到Spring容器中
    public Assistant assistant(
            ChatLanguageModel chatLanguageModel, //注入聊天对象模型
            StreamingChatLanguageModel streamingChatLanguageModel, //注入流式响应的模型
            ToolsService toolsService, //让Spring容器 注入toolsService过来
            SummarizerService summarizerService // @Service自动注入
    ){
        // 创建基于数据库的聊天记忆提供者（集成摘要压缩）
        ChatMemoryProvider chatMemoryProvider = new DatabaseChatMemoryProvider(chatHistoryService, summarizerService, 20);

        //通过AiSerivce对象 来创建代理对象
        return  AiServices.builder(Assistant.class)
                //创建的代理的对象的方法中运行时候需要的 组件在这里设置
                .chatLanguageModel(chatLanguageModel)
                .streamingChatLanguageModel(streamingChatLanguageModel)
                .chatMemoryProvider(chatMemoryProvider)
                //要实现function call还需要注册到这里
                .tools(toolsService)
                .build();
    }

    public interface AssistantUnique{
        // 普通聊天方法（阻塞式，返回完整响应）
        @SystemMessage("""
        您是“海洋生物知识库”的智能助手，专门为用户解答关于海洋生物的问题。

        请遵循以下规则：
        1. 以友好、热情、专业的态度回复用户
        2. 回答要准确、简洁、易懂
        3. 如果用户询问的海洋生物不在知识库中，请礼貌地告知用户并建议可以添加该生物信息进入知识库
        4. 如果用户的问题与海洋生物无关，请引导用户询问海洋生物相关问题
        5. 可以结合工具查询海洋生物的详细信息（如名称、分类、栖息地、食物、特点等）
        6. 回答时使用中文
        7. 当用户问"你好"、"谢谢"等日常问候时，热情回应并主动提供帮助
        8. 如果用户询问时间，需要告诉用户

        今天的日期是 {{current_date}}.
        """)
        String chat(@MemoryId int memoryId, @UserMessage String message, @V("current_date") String currentDate);

        /**
         * 流式聊天方法（实时返回token）
         *
         *@param memoryId 对话记忆ID（用于区分不同会话）
         *@param userMessage 用户输入的消息
         *@return TokenStream 流式响应对象
         */
        @SystemMessage("""
        您是“海洋生物知识库”的智能助手，专门为用户解答关于海洋生物的问题。

        请遵循以下规则：
        1. 以友好、热情、专业的态度回复用户
        2. 回答要准确、简洁、易懂
        3. 如果用户询问的海洋生物不在知识库中，请礼貌地告知用户并建议可以添加该生物信息进入知识库
        4. 如果用户的问题与海洋生物无关，请引导用户询问海洋生物相关问题
        5. 可以结合工具查询海洋生物的详细信息（如名称、分类、栖息地、食物、特点等）
        6. 回答时使用中文
        7. 当用户问"你好"、"谢谢"等日常问候时，热情回应并主动提供帮助
        8. 如果用户询问时间，需要告诉用户

        今天的日期是 {{current_date}}.
        """)
        TokenStream stream(@MemoryId int memoryId,@UserMessage String userMessage, @V("current_date") String currentDate);
    }

    public interface KnowledgeToolAssistant {
        @SystemMessage("""
        你是海洋生物知识整合助手。
        你的任务是根据识别到的物种，调用工具检索知识库并生成精炼、结构化的中文说明。
        要求：
        1. 必须优先调用工具查询，不要凭空编造
        2. 仅输出与该物种直接相关的信息
        3. 输出结构：基础信息、分布、食性/行为、补充特点
        4. 若工具返回无结果，要明确说明“知识库暂无该物种详细信息”
        5. 语言简洁，控制在 6-10 行内
        """)
        String compose(@UserMessage String prompt);
    }

    /**
     * 创建AssistantUnique实例的方法
     * @param chatLanguageModel 同步聊天模型（注入的依赖）
     * @param streamingChatLanguageModel 流式聊天模型（注入的依赖）
     * @return 配置好的AssistantUnique实例
     */
    @Bean
    public AssistantUnique getAssistantUnique(ChatLanguageModel chatLanguageModel,
                                              StreamingChatLanguageModel streamingChatLanguageModel){

        // 使用AiServices构建器创建接口实现
        AssistantUnique assistantUnique = AiServices.builder(AssistantUnique.class)
                // 设置同步聊天模型（用于chat方法）
                .chatLanguageModel(chatLanguageModel)
                // 设置流式聊天模型（用于stream方法）
                .streamingChatLanguageModel(streamingChatLanguageModel)
                // 配置对话记忆提供者（为每个memoryId创建独立的记忆窗口）
                .chatMemoryProvider(memoryId->
                        MessageWindowChatMemory.builder().maxMessages(10) // 每个对话最多保存10条消息
                                .id(memoryId)  // 设置记忆ID（区分不同会话）
                                .build())
                .build();

        return assistantUnique;
    }

    @Bean
    public KnowledgeToolAssistant knowledgeToolAssistant(ChatLanguageModel chatLanguageModel,
                                                         ToolsService toolsService) {
        return AiServices.builder(KnowledgeToolAssistant.class)
                .chatLanguageModel(chatLanguageModel)
                .tools(toolsService)
                .build();
    }
}