# AI Office Copilot

AI智能办公协同系统，基于 Spring Boot、LangChain4j、Flowable、MyBatis-Plus、MySQL、Redis、Milvus 和 Vue3 实现。

## 功能概览

- 组织权限管理：用户、部门、角色、权限。
- 基础办公：考勤、日程会议、公告通知。
- 流程审批：请假审批、报销审批、流程配置、审批记录。
- AI协同：自然语言发起请假、报销、会议、公告等操作。
- RAG检索：HyDE、Hybrid Search、RRF、LLM Rerank。
- Agent Memory：Redis短期记忆，MySQL + Milvus卡片盒式长期记忆。
- ReAct Trace：展示 Intent、Action、Observation、Final 执行轨迹。

## 技术栈

Spring Boot / LangChain4j / Flowable / MyBatis-Plus / MySQL / Redis / Milvus / Vue3 / Element Plus

## 环境变量

```bash
DB_URL=jdbc:mysql://localhost:3306/ai_oa?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
DB_USERNAME=root
DB_PASSWORD=root
REDIS_HOST=localhost
REDIS_PORT=6379
MILVUS_ENABLED=true
MILVUS_URI=http://localhost:19530
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_API_KEY=your-api-key
OPENAI_CHAT_MODEL=gpt-5.1
OPENAI_EMBEDDING_MODEL=text-embedding-3-small
```

## 启动

1. 初始化数据库：

```bash
mysql -u root -p < sql/schema.sql
```

2. 启动后端：

```bash
mvn spring-boot:run
```

3. 启动前端：

```bash
cd frontend
npm install
npm run dev
```
