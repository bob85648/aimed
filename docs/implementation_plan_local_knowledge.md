# Enable Local Knowledge Base Plan

## Goal
Switch the RAG (Retrieval-Augmented Generation) source from the cloud-based Pinecone database to local Markdown files located in `src/main/resources/knowledge`.

## Proposed Changes

### 1. [AiMedAgentConfig.java](file:///e:/study/AiMed/src/main/java/com/digitzh/aimed/config/AiMedAgentConfig.java)
- **Add** a new `@Bean` named `contentRetrieverLocal`.
- **Logic**:
  - Use `FileSystemDocumentLoader` to load files (like `医院信息.md`, `科室信息.md`, `神经内科.md`).
  - Create an `InMemoryEmbeddingStore` (stores vectors in RAM).
  - Use `EmbeddingStoreIngestor` to split documents, compute embeddings (using the existing `embeddingModel`), and store them.
  - Return a `ContentRetriever` based on this in-memory store.

### 2. [AiMedAgent.java](file:///e:/study/AiMed/src/main/java/com/digitzh/aimed/assistant/AiMedAgent.java)
- **Modify** the `@AiService` annotation.
- **Change** `contentRetriever = "contentRetrieverAiMedPincone"` to `contentRetriever = "contentRetrieverLocal"`.

## Verification Plan
1.  **Code Compilation**: Ensure all imports are correct and beans are wired properly.
2.  **Manual Verification**: 
    - The user can start the application.
    - Ask a question contained in the knowledge files (e.g., about "神经内科" or "医院地址").
    - Verify the AI answers correctly based on the local file content.
