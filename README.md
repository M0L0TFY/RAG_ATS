# RAG Powered Application Tracking System 📃

A Retrieval-Augmented Generation ATS, supporting keyword filtering, and searching by meaning.

## 📚 Tech Stack
- **Language:** Java 21
- **Framework:** Spring Boot 4.0.6, Spring AI
- **Vector Database:** pgvector
- **Infrastructure:** Docker Compose

## ✨ Main Features
- **Semantic Search:** Search by meaning instead of relying on keywords only.
- **Automated ETL Pipeline:** Extract PDF documents, Transform them into chunks and enrich them with metadata, then Load to vector database.
- **GPU integration:** Run LLM on GPU instead of CPU for faster performance.

## 📷 Showcase
After importing the resumes, the user sends their query and the keywords they want to filter.

![input.png](assets/input.png)

The most relevant documents to the query are then retrieved and the LLM generates the answer to the user's query.

![output.png](assets/output.png)

## 📄 License
This project is licensed under the [MIT LICENSE](https://github.com/M0L0TFY/RAG_ATS/blob/main/LICENSE).