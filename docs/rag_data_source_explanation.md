# AiMed 项目代码深度解析

这段代码是否可以把我的 MD 文件传到 Pinecone 里面？如果可以我应该怎么查看？如果不可以给我解释我的 AI 是怎么知道我 MD 文件的？而且我的 test 文件也不在 main 目录里面。

## 1. 结论：RAGTest.java **不能** 上传到 Pinecone
你贴出的 `RAGTest.java` 代码使用的是 `InMemoryEmbeddingStore`（内存存储）。
*   **证据**：代码第 74 行 `new InMemoryEmbeddingStore<>()`。
*   **意味着**：这个测试跑完，数据就随风而去了，**不会**存到云端的 Pinecone 里。

## 2. 真相：是谁把文件传给 AI 的？
经过排查，你的项目中真正负责上传文件到 Pinecone 的代码在另一个文件：**`src/test/java/.../EmbeddingTest.java`**。

在这个文件里，有一个方法 `testUploadKnowledgeLibrary() `（第 70-85 行）：
```java
@Test
public void testUploadKnowledgeLibrary() {
    // 1. 读取 knowledge 目录下的文件
    Document document1 = FileSystemDocumentLoader.loadDocument("src/main/resources/knowledge/医院信息.md");
    // ...
    
    // 2. 存入 embeddingStore (这个 bean 在配置里连的是 Pinecone)
    EmbeddingStoreIngestor.ingest(documents);
}
```
**解释**：
*   **因为你（或别人）运行过这个 `EmbeddingTest.java` 里的 `testUploadKnowledgeLibrary` 方法**。
*   运行的那一瞬间，代码把本地的 `医院信息.md` 读出来，转成向量，**发送到了云端的 Pinecone 数据库**。
*   Pinecone 把这些知识存下来了。

## 3. 为什么 main 目录里没有读文件代码，AI 却知道？
*   **因为 AI 不读你的本地文件，它读的是 Pinecone。**
*   **流程**：
    1.  **准备阶段 (在 `test` 目录)**：程序员运行 `EmbeddingTest` -> 读本地文件 -> **上传** -> Pinecone 云数据库。 (这一步做一次就行了)
    2.  **运行阶段 (在 `main` 目录)**：你启动 Spring Boot 应用 -> 连接 Pinecone -> **下载/查询** -> 回答用户。

就好比：
*   你用 **电脑A (test代码)** 把照片传到了 **百度网盘 (Pinecone)**。
*   你用 **手机B (main代码)** 登录百度网盘看照片。
*   手机B 本地没有照片，但它能看到，因为照片在云端。

## 4. 如何查看 Pinecone 里有啥？
因为 Pinecone 是云数据库，你没法直接用 Java 代码"看"全貌（向量是乱码）。
但你可以运行 `EmbeddingTest.java` 里的 `embeddingSearch()` 方法（第 45 行）：
*   把问题改成 `"医院地址在哪里？"`
*   运行这个测试。
*   如果控制台打印出了正确的地址，说明 **Pinecone 里确实存着这些数据**。

## 5. 总结
*   你的 `RAGTest.java` 只是个**本地模拟**，没真传数据。
*   你的 `src/main` 代码确实不需要读文件，因为它直接连云端数据库。
*   AI 之所以知道，是因为数据**以前**已经被 `EmbeddingTest.java` 传上去了。
