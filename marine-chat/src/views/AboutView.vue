<template>
  <div class="about-view">
    <Sidebar />
    <div class="about-main">
      <el-card class="about-card">
        <template #header>
          <div class="card-header">
            <el-icon :size="32" color="#409EFF"><Ship /></el-icon>
            <span>关于海洋生物知识库</span>
          </div>
        </template>
        
        <div class="about-content">
          <h3>🌊 项目介绍</h3>
          <p>海洋生物知识库是一个基于 AI 的智能问答系统，专门为用户解答关于海洋生物的各种问题。</p>
          
          <el-divider />
          
          <h3>✨ 功能特点</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-tag type="success" effect="plain">智能对话</el-tag>
              <p>基于大语言模型，理解自然语言问题</p>
            </el-col>
            <el-col :span="12">
              <el-tag type="success" effect="plain">上下文记忆</el-tag>
              <p>支持多轮对话，记住上下文内容</p>
            </el-col>
            <el-col :span="12">
              <el-tag type="success" effect="plain">流式响应</el-tag>
              <p>实时输出，打字机效果体验</p>
            </el-col>
            <el-col :span="12">
              <el-tag type="success" effect="plain">知识库检索</el-tag>
              <p>基于向量数据库，精准检索知识</p>
            </el-col>
          </el-row>
          
          <el-divider />
          
          <h3>🐟 知识范围</h3>
          <p>涵盖海洋生物的各个方面：</p>
          <ul>
            <li>分类学：鱼类、哺乳类、爬行类、无脊椎动物等</li>
            <li>生态习性：栖息地、食物链、繁殖方式</li>
            <li>形态特征：体型、颜色、特殊器官</li>
            <li>保护现状：濒危物种、保护措施</li>
            <li>有趣知识：海洋生物冷知识、趣闻</li>
          </ul>
          
          <el-divider />
          
          <h3>📝 使用说明</h3>
          <el-steps :active="3" align-center>
            <el-step title="输入问题" description="在输入框输入您的海洋生物问题" />
            <el-step title="等待回答" description="AI 正在思考并检索知识库" />
            <el-step title="获得答案" description="查看详细的解答内容" />
          </el-steps>
          
          <el-divider />
          
          <h3>💡 小贴士</h3>
          <el-alert
            title="可以尝试以下类型的问题"
            type="info"
            :closable="false"
          >
            <ul style="margin: 8px 0 0 20px">
              <li>"小丑鱼有什么特点？" - 询问生物特征</li>
              <li>"鲸鱼生活在哪？" - 询问栖息地</li>
              <li>"珊瑚是怎么形成的？" - 询问生态过程</li>
              <li>"海豚为什么聪明？" - 询问行为习性</li>
            </ul>
          </el-alert>
          
          <el-divider />
          
          <div class="footer">
            <el-text type="info">Powered by LangChain4j & Vue3</el-text>
            <el-text type="info">© 2024 海洋生物知识库</el-text>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import Sidebar from '@/components/Sidebar.vue'
import { Ship } from '@element-plus/icons-vue'
</script>

<style scoped>
.about-view {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.about-main {
  flex: 1;
  margin-left: 280px;
  padding: 24px;
  overflow-y: auto;
  background: #f5f7fa;
}

.about-card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 500;
}

.about-content h3 {
  margin: 20px 0 12px;
  color: #303133;
}

.about-content p {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 12px;
}

.about-content ul {
  margin: 12px 0 12px 24px;
  line-height: 1.8;
  color: #606266;
}

.about-content li {
  margin: 8px 0;
}

.footer {
  text-align: center;
  padding: 20px 0 10px;
}

.footer .el-text {
  display: block;
  margin: 4px 0;
}
</style>
