package com.zekai.aidemo;

import com.zekai.aidemo.dto.AuthResponse;
import com.zekai.aidemo.service.AuthService;
import com.zekai.aidemo.dto.RegisterRequest;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByCharacterSplitter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@SpringBootTest
class LangChain4ApplicationTests {

    @Test
    void contextLoads() {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("http://langchain4j.dev/demo/openai/v1")
                .apiKey("demo")
                .modelName("gpt-4o-mini")
                .build();
        String chat = model.chat("你好，你是谁？");
        System.out.println(chat);
    }

    // deepseek密钥:your_deepseek_api_key
    @Test
    void contextLoads2() {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey("your_deepseek_api_key")
                .modelName("deepseek-chat")
                .build();
        String chat = model.chat("你好，你是谁？");
        System.out.println(chat);
    }

    @Test
    void testImageModel(){
        WanxImageModel wanxImageModel = WanxImageModel.builder()
                .modelName("wanx2.1-t2i-plus")//模型的名称有很多
                .apiKey("你的密钥")
                .build();

        Response<Image> generate = wanxImageModel.generate("冬日北京的都市街景，青灰瓦顶、朱红色外墙的两间相邻中式商铺比肩而立，檐下悬挂印有剪纸马的暖光灯笼，在阴天漫射光中投下柔和光晕，映照湿润鹅卵石路面泛起细腻反光。左侧为书法店：靛蓝色老旧的牌匾上以遒劲行书刻着“文字渲染”。店门口的玻璃上挂着一幅字，自上而下，用田英章硬笔写着“专业幻灯片 中英文海报 高级信息图”，落款印章为“1k token”朱砂印。店内的墙上，可以模糊的辨认有三幅竖排的书法作品，第一幅写着着“阿里巴巴”，第二幅写着“通义千问”，第三福写着“图像生成”。一位白发苍苍的老人背对着镜头观赏。右侧为花店，牌匾上以鲜花做成文字“真实质感”；店内多层花架陈列红玫瑰、粉洋牡丹和绿植，门上贴了一个圆形花边标识，标识上写着“2k resolution”，门口摆放了一个彩色霓虹灯，上面写着“细腻刻画 人物 自然 建筑”。两家店中间堆放了一个雪人，举了一老式小黑板，上面用粉笔字写着“Qwen-Image-2.0 正式发布”。街道左侧，年轻情侣依偎在一起，女孩是瘦脸，身穿米白色羊绒大衣，肉色光腿神器。女孩举着心形透明气球，气球印有白色的字：“生图编辑二合一”。里面有一个毛茸茸的卡皮巴拉玩偶。男孩身着剪裁合体的深灰色呢子外套，内搭浅色高领毛衣。街道右侧，一个后背上写着“更小模型，更快速度”的骑手疾驰而过。整条街光影交织、动静相宜。");

        System.out.println(generate);
    }

    // 多轮对话测试
    @Test
    public void test2(){
        //这里采用langChain的官方接口
        ChatLanguageModel model = OpenAiChatModel.builder().apiKey("demo")
                .modelName("gpt-4o-mini").build();
        UserMessage userMessage1 = UserMessage.userMessage("你好，我是谢韦宝？");
        ChatResponse response1 = model.chat(userMessage1);
        //大模型的第一次响应
        AiMessage aiMessage1 = response1.aiMessage();

        System.out.println(aiMessage1.text());
        System.out.println("-------");

        ChatResponse response2 = model.chat(userMessage1, aiMessage1, UserMessage.userMessage("我叫什么"));

        System.out.println(response2.aiMessage().text());
    }

    @Test  // 标记这是一个JUnit测试方法
    public void test4() {  // 定义测试方法名为test4

        // 1. 创建QwenEmbeddingModel实例
        // 使用建造者模式配置模型参数
        QwenEmbeddingModel model = QwenEmbeddingModel.builder()
                .apiKey("your_qwen_api_key")
                .build();  // 完成模型构建

        // 2. 调用模型进行文本嵌入
        // 对输入文本"我是小红"生成嵌入向量
        Response<Embedding> embed = model.embed("我是小红");

        // 3. 打印嵌入结果
        // 输出嵌入结果的元信息（如token用量等）
        System.out.println(embed.content().toString());

        // 4. 输出嵌入向量的维度
        // 打印嵌入向量的长度（维度大小）
        System.out.println(embed.content().vector().length);
    }


    @Test
    void testEmbedContent(){
        //1、构建向量化模型
        QwenEmbeddingModel embeddingModel = QwenEmbeddingModel.builder()
                .apiKey("your_qwen_api_key")
                .build();

        //2、创建向量化数据库
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        //3、将知识数据 向量化存储到向量数据库中 直接调用from静态方法
        TextSegment textSegment1 = TextSegment.from("""
            小丑鱼：雀鲷科海葵鱼亚科鱼类，体长10-18厘米，体色鲜艳，有白色条纹。
                    与海葵共生，主要分布在印度洋-太平洋珊瑚礁海域。
            """);
        //将这个文本向量化
        Response<Embedding> embedded = embeddingModel.embed(textSegment1);
        Embedding embedding1 = embedded.content();
        //然后放到向量数据库中 embedded.content()向量数据->textSegment1原始文本
        embeddingStore.add(embedding1,textSegment1);

        TextSegment textSegment2 = TextSegment.from("""
            蓝鲸：须鲸科哺乳动物，体长可达33米，体重超过200吨，是地球上现存最大的动物。
                以磷虾为食，一天可进食4吨磷虾。分布于全球各大洋。
            """);
        //向量化存储
        embeddingStore.add(embeddingModel.embed(textSegment2).content(),textSegment2);

        //4、构建一个向量化的检索对象 进行匹配 设置参数
        Response<Embedding> embed = embeddingModel.embed("蓝鲸有什么特征呀");
        Embedding queryEmbedding = embed.content();
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(1)//设置 返回多少个结果
                .minScore(0.7)//设置相似度的阈值 比较数据之间的相似度 如果符合0.8以上 就吻合
                .build();

        //5、进行检索
        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(searchRequest);

        System.out.println("蓝鲸有什么特征呀?");
        //输出结果
        if (!result.matches().isEmpty()){
            System.out.println(result.matches().get(0).score()); //输出分数
            System.out.println(result.matches().get(0).embedded().text());//输出匹配的内容
        }else {
            System.out.println("没有匹配的结果喔，向量数据库中没有对应的数据");
        }
    }

    @Test
    void testDocument(){
        String url = "rag/terms-of-service.txt";
        //1、用文档加载器 加载文档
        Document document = ClassPathDocumentLoader.loadDocument(
                url
                , new TextDocumentParser());

        //输出读取到的文档
//        System.out.println(document);

        //分词器分词
        DocumentByCharacterSplitter splitter = new DocumentByCharacterSplitter(
                //200个字符为一段
                200,
                //设置重叠的字符数量
                100);

        QwenEmbeddingModel embeddingModel = QwenEmbeddingModel.builder()
                .apiKey("your_qwen_api_key")  // 设置API密钥
                .build();

        List<TextSegment> segments = splitter.split(document);

        //向量化
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();

        System.out.println(embeddings);

    }


    
    @Test
    public void test() throws URISyntaxException {
        // 1. 加载文档
        Path documentPath = Paths.get(getClass().getClassLoader()
                .getResource("rag/terms-of-service.txt").toURI());
        TextDocumentParser textDocumentParser = new TextDocumentParser();
        Document document = FileSystemDocumentLoader.loadDocument(documentPath, textDocumentParser);

        // 2. 分割文档
        // 建议增大分段长度（如200-500字符），20字符太短可能无法保留完整语义
        DocumentByCharacterSplitter splitter = new DocumentByCharacterSplitter(200, 100);
        List<TextSegment> segments = splitter.split(document);
        System.out.println("分割后得到 " + segments.size() + " 个文本片段");

        // 3. 初始化嵌入模型
        QwenEmbeddingModel embeddingModel = QwenEmbeddingModel.builder()
                .apiKey("your_qwen_api_key")
                .build();

        // 4. 向量化所有文本片段
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();

        // 5. 创建向量存储并添加数据
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        // 正确方式：同时添加向量和对应的文本片段
        embeddingStore.addAll(embeddings, segments);

        // 6. 查询处理
        Response<Embedding> embed = embeddingModel.embed("虎鲸是什么");
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(embed.content())
                .maxResults(3)  // 获取前3个结果
                .minScore(0.6)  // 设置最低相似度阈值
                .build();

        // 7. 执行搜索并处理结果
        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(request);
        if (result.matches().isEmpty()) {
            System.out.println("未找到匹配结果！");
        } else {
            System.out.println("找到 " + result.matches().size() + " 个匹配结果:");
            for (EmbeddingMatch<TextSegment> match : result.matches()) {
                // 添加null检查确保安全
                TextSegment segment = match.embedded();
                if (segment != null) {
                    System.out.printf("相似度: %.4f | 内容: %s%n",
                            match.score(),
                            match.embedded().text());
                } else {
                    System.out.println("警告: 找到一个无文本内容的匹配项，分数=" + match.score());
                }
            }
        }
    }

    @Autowired
    private AuthService authService;

    /**
     * 测试用户注册
     */
    @Test
    void testRegisterUser() {
        // 创建注册请求
        RegisterRequest request = new RegisterRequest();
        request.setUsername("测试用户");
        request.setAccount("test1001");
        request.setPassword("123456");

        try {
            // 调用注册服务
            AuthResponse response = authService.register(request);
            System.out.println("注册成功!");
            System.out.println("用户 ID: " + response.getUserId());
            System.out.println("用户名：" + response.getUsername());
            System.out.println("账号：" + response.getAccount());
            System.out.println("Token: " + response.getToken());
        } catch (Exception e) {
            System.out.println("注册失败：" + e.getMessage());
        }
    }

    /**
     * 测试用户登录
     */
    @Test
    void testLoginUser() {
        // 创建登录请求
        com.zekai.aidemo.dto.LoginRequest request = new com.zekai.aidemo.dto.LoginRequest();
        request.setAccount("test001");
        request.setPassword("password123");

        try {
            // 调用登录服务
            AuthResponse response = authService.login(request);
            System.out.println("登录成功!");
            System.out.println("用户 ID: " + response.getUserId());
            System.out.println("用户名：" + response.getUsername());
            System.out.println("Token: " + response.getToken());
        } catch (Exception e) {
            System.out.println("登录失败：" + e.getMessage());
        }
    }


}