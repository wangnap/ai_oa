# API 调试示例

## 健康检查

```bash
curl http://localhost:8080/api/health
```

## AI 统一入口

AI 层使用 LangChain4j。运行真实模型调用前，需要在 `src/main/resources/application.yml` 或环境配置中设置：

```yaml
app:
  ai:
    base-url: https://api.deepseek.com/v1
    api-key: 你的APIKey
    chat-model: deepseek-chat
    embedding-model: text-embedding-3-small
```

```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"帮我请3天假\"}"
```

```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"创建任务：整理AI办公系统项目周报\"}"
```

## 知识库

```bash
curl -X POST http://localhost:8080/api/rag/documents \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"请假制度\",\"content\":\"员工请假需要先由部门负责人审批，再由HR审批。\"}"
```

```bash
curl -X POST http://localhost:8080/api/rag/query \
  -H "Content-Type: application/json" \
  -d "{\"question\":\"请假制度怎么规定？\",\"topK\":3}"
```

## Milvus 状态

```bash
curl http://localhost:8080/api/rag/milvus/status
```
