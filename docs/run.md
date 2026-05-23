# 运行说明

## 环境要求

- JDK 17 或 JDK 21
- Maven 3.9+
- Node.js 20+
- MySQL 8+

当前后端已经接入 LangChain4j，不能再使用 JDK 9 编译运行。

## 数据库初始化

```powershell
docker compose up -d mysql
mysql -uroot -proot < sql/schema.sql
```

## 启动后端

PowerShell 中建议显式指定 JDK 21：

```powershell
$env:JAVA_HOME="D:\develop\Java\jdk-21"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

## 启动前端

```powershell
cd frontend
npm install
npm run dev
```

访问：

```text
http://localhost:5173
```

## AI 配置

在 `src/main/resources/application.yml` 中配置：

```yaml
app:
  ai:
    base-url: https://api.deepseek.com/v1
    api-key: 你的APIKey
    chat-model: deepseek-chat
    embedding-model: text-embedding-3-small
```

未配置 `api-key` 时，AI 对话会返回配置缺失提示；RAG embedding 会使用禁用模型返回空向量，不会伪造真实 AI 效果。

## 当前 AI 链路

后端 AI 部分已统一为 LangChain4j：

- `ChatModel`：由 `OpenAiChatModel` 创建，DeepSeek 走 OpenAI 兼容接口。
- `EmbeddingModel`：由 `OpenAiEmbeddingModel` 创建。
- `AiServices`：构建 `OfficeAssistant`、`DocumentAssistant`、`TaskPlanningAssistant`。
- `Tool Calling`：通过 `OfficeToolSet` 的 `@Tool` 方法执行 OA 业务。
- `RAG`：通过 `EmbeddingStore<TextSegment>`、`EmbeddingStoreContentRetriever` 检索知识库。
- `Milvus`：启用 `app.milvus.enabled=true` 后使用 LangChain4j `MilvusEmbeddingStore`。
- `Chat Memory`：`OrchestratorAgent` 使用 LangChain4j `MessageWindowChatMemory` 保存最近 20 条上下文。

主要代码位置：

```text
src/main/java/com/mdkj/ai/oa/ai/config/LangChain4jConfig.java
src/main/java/com/mdkj/ai/oa/agent/service/OfficeAssistant.java
src/main/java/com/mdkj/ai/oa/agent/service/OfficeToolSet.java
src/main/java/com/mdkj/ai/oa/agent/service/OrchestratorAgent.java
src/main/java/com/mdkj/ai/oa/rag/service/KnowledgeBaseService.java
src/main/java/com/mdkj/ai/oa/rag/config/MilvusConfig.java
```
