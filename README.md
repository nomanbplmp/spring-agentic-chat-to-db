# Agentic Chat-to-Database Application

This project is a **Spring Boot + LangChain4j + MCP** based agentic application that enables natural language chat with a relational database.  
The system integrates an **AI model (Ollama / LLaMA3 or OpenAI)** with a **database tool service (mcp-db-server)** to translate user questions into SQL queries, run them against Postgres, and return structured JSON answers.  

---

## 🚀 Features  
1. **Agentic Database Chat**  
   - Ask questions in plain English, get valid SQL queries executed against Postgres.  
   - Uses `db.schema` tool to inspect schema before generating queries.  

2. **Schema-Aware SQL Generation**  
   - Enforces strict use of **actual table/column names** from the schema.  
   - Prevents hallucinations of non-existent fields.  

3. **Streaming & Real-Time Responses**  
   - Uses WebFlux & WebSockets for low-latency streaming responses.  
   - Supports live updates as queries are processed.  

4. **Multiple AI Providers**  
   - **Default:** Ollama running LLaMA3 locally.  
   - **Optional:** OpenAI GPT models (API key required).  

5. **Postgres Integration**  
   - Built-in Postgres service via Docker Compose.  
   - Example schema with `customers` and `orders` tables.  

6. **RAG-Ready**  
   - Pluggable vector DB pipeline to enhance accuracy by grounding model responses with schema + domain context.  

---

## 🛠️ Architecture  

```
[ Client (curl / Postman / UI) ]
             |
         REST / WS
             |
   [ chat-agent-api (Spring Boot) ]
        |         \
   ChatClient      DatabaseTool
        |              |
    AI Model      [mcp-db-server]
   (Ollama/Llama3)   |
                     v
                Postgres DB
```

- **chat-agent-api**: Main service exposing `/chat` API.  
- **mcp-db-server**: Tool server providing `db.schema` and `sql.query` tools.  
- **Postgres**: Sample database for demo queries.  
- **Ollama / OpenAI**: Model provider for LLM reasoning.  

---

## 📂 Project Structure  

```
spring-mcp-chat/
│
├── chat-agent-api/         # Spring Boot agentic API
│   ├── src/main/java/com/example/agent/
│   │   ├── DbChatController.java   # REST controller for chat
│   │   ├── config/                 # LangChain + DB configs
│   │   └── component/              # DatabaseTool integration
│   └── resources/application.yml
│
├── mcp-db-server/          # Database tool service
│   ├── DbToolsService.java         # Implements db.schema + sql.query
│   └── resources/application.yml
│
├── docker-compose.yml      # Spins up all services (chat API, db server, Postgres, Ollama)
└── README.md               # Project documentation
```

---

## ⚙️ Prerequisites  

- **Java 21**  
- **Maven 3.9+**  
- **Docker & Docker Compose**  
- **Ollama** (for local LLaMA3 inference)  
  ```bash
  brew install ollama
  ollama pull llama3
  ```  
- (Optional) **OpenAI API Key** (if using GPT models)  

---

## ▶️ Running the Project  

1. **Clone the repo**  
   ```bash
   git clone https://github.com/your-org/spring-mcp-chat.git
   cd spring-mcp-chat
   ```

2. **Start services with Docker Compose**  
   ```bash
   docker compose up --build
   ```

   This brings up:  
   - `chat-agent-api` on **:8080**  
   - `mcp-db-server` on **:8081**  
   - `Postgres` on **:5432**  
   - `Ollama` service (if running inside Docker)  

3. **Verify database is seeded**  
   ```bash
   docker exec -it spring-mcp-chat-db-1 psql -U demo -d sales -c "\dt"
   ```

---

## 💬 Example Usage  

### Query via curl
```bash
curl -s http://localhost:8080/chat   -H 'Content-Type: application/json'   -d '{"question":"List customers with more than 1 order"}' | jq
```

### Example JSON Response
```json
[
  { "id": 1, "name": "Alice", "order_count": 3 },
  { "id": 2, "name": "Bob", "order_count": 2 }
]
```

---

## 🔐 Configuration  

- **Ollama (default)**  
  In `application.yml`:  
  ```yaml
  spring:
    ai:
      ollama:
        base-url: http://host.docker.internal:11434
        chat:
          options:
            model: llama3
            temperature: 0.0
  ```

- **OpenAI (optional)**  
  Set API key securely:  
  ```bash
  export SPRING_AI_OPENAI_API_KEY=sk-xxxx
  ```

---

## 📈 Roadmap  
- [ ] Add RAG with vector DB (e.g., Chroma/FAISS).  
- [ ] Add schema auto-refreshing.  
- [ ] Add web-based chat UI with streaming.  
- [ ] Support multi-turn conversations with memory.  

---

## 🤝 Contributing  
Contributions welcome! Please fork, create a feature branch, and submit a PR.  

---

## 📜 License  
MIT License. See `LICENSE` for details.  
