# AiMed 项目代码深度解析

这份文档是为你向导师汇报准备的"代码级"详解。它涵盖了每一个 Java 文件的作用，特别重点讲解了你关心的 AI 助手 (Assistant)、配置 (Config) 和 RAG 实现。

## 1. 核心问题解答

### Q1: 这个项目使用的是 Spring AI 还是 LangChain4j？
**答案：LangChain4j。**
*   **证据**：`pom.xml` 中引入的是 `dev.langchain4j` 相关的依赖，代码中使用的注解如 `@AiService` 也来自 LangChain4j。Spring AI 是另一个类似的框架，但本项目未使用。

### Q2: RAG (检索增强生成) 在代码里是如何体现的？
RAG 的逻辑是：**用户提问 -> 向量数据库 (Pinecone) 找资料 -> 资料+问题 -> 大模型**。
在代码中，这通过三个文件的配合体现：
1.  **连接向量数据库**：`config/EmbeddingStoreConfig.java` 配置了连接 Pinecone 的参数（API Key, Region 等），生成了一个 `EmbeddingStore` bean。
2.  **配置检索器**：`config/AiMedAgentConfig.java` 中定义了 `contentRetrieverAiMedPincone`，它把上面的 `EmbeddingStore` 包装成了一个"检索器" (ContentRetriever)。
3.  **赋予 Agent 能力**：`assistant/AiMedAgent.java` 在 `@AiService` 注解中加上了 `contentRetriever = "contentRetrieverAiMedPincone"`。这行代码告诉程序："当此 AI 说话时，先去用这个检索器查资料。"

### Q3: test 目录是干嘛的？
`src/test/java` 下的代码是**单元测试**。
*   它们**不参与**网站的正式运行。
*   **作用**：在不启动整个网页后台的情况下，用来测试某个小功能是否好用。比如 `RAGTest.java` 专门用来测 RAG 检索对不对，`LLMTest.java` 专门测大模型通不通。
*   **汇报时**：可以说"我们在 test 目录下编写了测试用例，验证了 RAG 检索准确率和大模型的连通性"。

---

## 2. src/main/java 文件逐个详解

### 根目录 (com.digitzh.aimed)
*   **`MainApp.java`**:
    *   **作用**：**程序的启动入口**。
    *   **讲解**：标准的 Spring Boot 启动类，里面的 `main` 方法是整个系统的起点。

### assistant 目录 (AI 助手定义 - **重点**)
这里定义了 AI 的"人设"和"能力"。
*   **`AiMedAgent.java` (核心)**:
    *   **作用**：**主医疗助手**。
    *   **讲解**：使用了 `@AiService` 注解。它集成了流式输出 (`streamingChatModel`)、记忆 (`chatMemoryProvider`)、工具 (`tools` - 挂号功能) 和 RAG (`contentRetriever`)。这是整个项目最复杂的 Agent。
*   **`SeparateChatAssistant.java`**:
    *   **作用**：**独立的聊天助手** (可能是测试或另一场景用)。
    *   **讲解**：它展示了如何用不同的 Prompt 模板 (`@SystemMessage`) 和不同的参数（如 `username`, `age`）来构造对话。它没有连接 RAG，使用的是普通的 `qwenChatModel`。
*   **`MemoryChatAssistant.java`**:
    *   **作用**：**带记忆的普通助手**。
    *   **讲解**：一个简化版的助手，只配置了 ChatMemory，用于测试"多轮对话"功能，不像 AiMedAgent 那么复杂。
*   **`Assistant.java`**:
    *   **作用**：**最基础的助手**。
    *   **讲解**：没有任何花哨功能，就是最简单的"一问一答"，用于测试最基本的模型连接。

### config 目录 (配置类 - **重点**)
这里主要负责"组装零件"。
*   **`AiMedAgentConfig.java` (核心)**:
    *   **作用**：**配置主 Agent 的组件**。
    *   **关键点**：
        1.  `chatMemoryProviderAiMed`：定义了记忆窗口（记住最近 20 条）。
        2.  `contentRetrieverAiMedPincone`：定义了 RAG 检索器，告诉 Agent 去哪里查找知识库文档，以及匹配度 (`minScore=0.8`) 多少才算查到了。
*   **`EmbeddingStoreConfig.java`**:
    *   **作用**：**连接向量数据库 (Pinecone)**。
    *   **关键点**：配置了 Pinecone 的 API Key、Environment 和 Index 名称。这是 RAG 的底层数据源。
*   **`SeparateChatAssistantConfig.java`**:
    *   **作用**：为 `SeparateChatAssistant` 提供配置。
    *   **关键点**：配置了一个较小的记忆窗口（10条）。
*   **`MemoryChatAssistantConfig.java`**:
    *   **作用**：为 `MemoryChatAssistant` 提供配置。
    *   **关键点**：配置了通用的 `ChatMemory` bean。

### bean 目录 (数据传输对象)
*   **`ChatForm.java`**:
    *   **作用**：**前端传参的格式**。
    *   **讲解**：前端发请求时，JSON 里包含 `memoryId` (你是谁) 和 `message` (你说啥)，这个类就是用来接收这俩数据的。
*   **`ChatMessages.java`**:
    *   **作用**：**聊天记录的存储格式**。
    *   **讲解**：配合 MongoDB 使用。把一长串的聊天历史打包成一个 JSON 字符串存在 MongoDB 里。

### entity 目录 (数据库实体)
*   **`Appointment.java`**:
    *   **作用**：**预约单**。
    *   **讲解**：对应 MySQL 数据库里的 `appointment` 表。包含 `username`, `time`, `department` 等字段。

### mapper 目录 (数据库操作接口)
*   **`AppointmentMapper.java`**:
    *   **作用**：**SQL 执行器**。
    *   **讲解**：继承了 MyBatis-Plus 的 `BaseMapper`，自动拥有了增删改查数据库的能力，不需要手写 SQL。

### service 目录 (业务逻辑)
*   **`AppointmentService.java`**:
    *   **作用**：**预约服务接口**。
    *   **讲解**：定义了预约相关的业务方法规范，比如 `getOne` (查询是否存在预约)。
*   **`Impl/AppointmentServiceImpl.java`** (推测在 Impl 目录下):
    *   **作用**：**预约服务实现**。
    *   **讲解**：具体实现上面的逻辑。

### store 目录 (存储实现)
*   **`MongoChatMemoryStore.java`**:
    *   **作用**：**自定义的记忆存储**。
    *   **讲解**：LangChain4j 默认可能存内存里，重启就没了。这个类实现了 `ChatMemoryStore` 接口，把记忆**持久化到 MongoDB** 中。
    *   **细节**：实现了 `getMessages` (读历史) 和 `updateMessages` (存历史)。

### tools 目录 (AI 工具箱)
*   **`AppointmentTools.java`**:
    *   **作用**：**挂号相关工具**。
    *   **讲解**：用 `@Tool` 注解标记了 `bookAppointment` (挂号) 和 `queryDepartment` (查号)。
    *   **原理**：当 LLM 决定挂号时，LangChain 会自动调用这里的 Java 代码来操作数据库。
*   **`CalculatorTools.java`**:
    *   **作用**：**计算器工具**。
    *   **讲解**：演示用的。教 AI 做加法和平方根，展示 AI 使用工具的通用能力。

### controller 目录 (Web 入口)
*   **`AiMedController.java`**:
    *   **作用**：**接收 HTTP 请求**。
    *   **讲解**：定义了 POST 接口 `/aimed/chat`。它从前端拿到 `ChatForm`，传给 `AiMedAgent`，最后把 AI 的回答流式返回给前端。
