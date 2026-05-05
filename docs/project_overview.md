# AiMed 项目结构与运行机制详解

本文档旨在帮助你理解 AiMed 项目（基于 Spring Boot + LangChain4j 的医疗 AI 助手），为你向导师汇报提供清晰的思路和可视化的思维导图。

## 1. 项目概览 (Project Overview)
**AiMed** 是一个集成 AI 大模型能力的医疗助手应用。
*   **核心功能**：用户可以通过自然语言与 AI 对话，咨询医疗问题，甚至直接预约挂号。
*   **技术栈**：
    *   **后端框架**：Spring Boot 3.2.6 (Java 17)
    *   **AI 核心库**：LangChain4j (用于连接 Java 代码和大模型)
    *   **大模型 (LLM)**：通义千问 (Qwen) / DeepSeek (通过 OpenAI 协议兼容)
    *   **数据库**：MySQL (存预约业务数据), MongoDB (存聊天记录), Pinecone (向量数据库，用于知识库检索)

---

## 2. 核心代码结构 (Code Structure)
项目遵循标准的 Spring Boot 分层架构，并增加了 AI 相关的模块。

| 包名 (Package) | 作用 | 对应文件示例 |
| :--- | :--- | :--- |
| `controller` | **入口层**。接收前端/用户的请求。 | `AiMedController.java` (定义 `/aimed/chat` 接口) |
| `assistant` | **AI 代理层**。定义 AI 的"大脑"和行为。 | `AiMedAgent.java` (定义 AI 如何对话、用什么工具) |
| `tools` | **工具箱**。AI 可以调用的具体 Java 方法。 | `AppointmentTools.java` (挂号、取消、查号源) |
| `config` | **配置层**。组装 AI 组件。 | `AiMedAgentConfig.java` (配置向量检索、记忆内存) |
| `service` | **业务逻辑层**。传统的业务代码。 | `AppointmentService` (操作数据库里的预约表) |
| `entity` / `bean` | **数据模型**。 | `Appointment` (预约单实体), `ChatForm` (聊天请求参数) |

---

## 3. LangChain 核心概念通俗解释
你提到不太懂 LangChain，可以把它想象成 **"大模型的强力胶水"**。
普通的大模型（像 ChatGPT 网页版）只能聊天，不知道你的私有数据，也不能帮你操作数据库。LangChain（本项目用的 Java 版本叫 LangChain4j）解决了这个问题：

1.  **Agent (代理/助手)**：
    *   就是 `AiMedAgent`。它不仅仅是聊天，它是一个"有任务的智能体"。它被赋予了**角色**（"你是一位医疗助手..."）和**能力**（工具）。
2.  **Memory (记忆)**：
    *   配置在 `chatMemoryProvider`。就像人的短时记忆，让 AI 记得你上一句说了什么（本项目记最近 10-20 条）。
3.  **RAG (检索增强生成)**：
    *   配置在 `contentRetrieverAiMedPincone`。
    *   **问题**：AI 不知道具体的"医院科室规定"或"排班表"。
    *   **解决**：先把知识变成向量存在 Pinecone (数据库) 里。当用户问问题时，**先去数据库查资料**，把查到的资料和用户的问题一起贴给 AI，AI 就能回答它原本不知道的问题了。
4.  **Tools (工具)**：
    *   配置在 `tools`。
    *   **问题**：AI 无法伸手去你的 MySQL 数据库里写一条"预约成功"的记录。
    *   **解决**：你写好一个 Java 方法 `bookAppointment`，告诉 AI "如果你需要预约，就调用这个函数"。AI 会生成一个特殊的指令，LangChain 帮你运行这个 Java 方法，把结果返给 AI。

---

## 4. 系统协作流程 (How it works)
当用户发送一句 "帮我挂个皮肤科的号" 时，后台发生了什么？

1.  **接收请求**：
    *   用户请求 -> `AiMedController` (/aimed/chat)。
2.  **唤醒 Agent**：
    *   Controller 调用 `AiMedAgent.chat(...)`。
3.  **大脑思考 (LangChain 工作)**：
    *   **检索 (RAG)**：Agent 先去 Pinecone 查一下有没有关于"皮肤科"的特殊知识（如有）。
    *   **构建提示词 (Prompt)**：Agent 把 "系统设定" + "历史聊天记录" + "查到的知识" + "用户的要求" 拼在一起。
    *   **思考**：发给大模型 (Qwen/DeepSeek)。
4.  **调用工具 (Function Calling)**：
    *   大模型判断：用户想挂号。
    *   大模型回复：*请调用 `queryDepartment` 查一下号源*。
    *   **执行**：LangChain 自动运行 `AppointmentTools.queryDepartment()` 方法。
    *   **反馈**：Java 代码返回 "有号"。
5.  **生成回复**：
    *   Agent 把 "有号" 这个结果再次发给大模型。
    *   大模型最终回复用户："皮肤科目前有号，需要帮您预约哪位医生？"
6.  **返回用户**：
    *   Controller 把文字以流 (Stream) 的形式推送到用户界面。

---

## 5. 项目思维导图 (Mind Map)
请在汇报时展示此结构，说明你对代码的掌控。

```mermaid
mindmap
  root((AiMed 医疗助手))
    后端基础 (Spring Boot)
      Controller (Web入口)
        AiMedController
          :::controller
      Service (业务逻辑)
        AppointmentService
          :::service
      DAO/Mapper (数据库访问)
        AppointmentMapper
          :::mapper
    AI 核心 (LangChain4j)
      Config (装配)
        AiMedAgentConfig
          :::config
        DeepSeek/Qwen 配置
      Agent (智能体)
        AiMedAgent (接口)
          :::agent
        Prompt Template (人设指令)
      Capabilities (能力)
        Memory (聊天记忆)
          MongoDB / In-Memory
        RAG (知识检索)
          Pinecone (向量库)
        Tools (功能工具)
          AppointmentTools
            :::tools
            bookAppointment (预约)
            cancelAppointment (取消)
            queryDepartment (查号)
```

### 简单的类交互图 (Sequence Diagram)
展示代码是如何"协作"的：

```mermaid
sequenceDiagram
    participant U as 用户 (User)
    participant C as Controller (AiMedController)
    participant A as AI Agent (AiMedAgent)
    participant T as Tools (AppointmentTools)
    participant LLM as 大模型 (Qwen/DeepSeek)

    U->>C: 发送: "我要挂号"
    C->>A: chat(message)
    A->>LLM: 包含(用户消息 + 历史记录 + RAG知识)
    LLM->>A: 决定调用工具: queryDepartment
    A->>T: 执行 Java 方法: queryDepartment()
    T-->>A: 返回: true (有号)
    A->>LLM: 告知执行结果: 有号
    LLM-->>A: 生成最终回复: "有号，请问约什么时候？"
    A-->>C: 返回流式文本
    C-->>U: 显示回复
```

## 6. 汇报话术建议 (Tips)
*   **如果不懂细节**：就强调**流程**。"Controller 接收请求，转交给 LangChain 管理的 Agent，Agent 根据情况决定是查知识库还是调工具，最后由大模型生成回答。"
*   **LangChain 的作用**：不要说太细的配置，就说它是**连接业务代码和大模型的桥梁**，让大模型能落地到具体的业务场景（如挂号）。
