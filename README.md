# DocQA

A Spring Boot-based document question-answering service that ingests PDF documents, chunks the text, stores embeddings in PostgreSQL with pgvector, and answers user queries using Google Gemini embeddings and generation APIs.

## Features

- Upload PDF documents via REST API
- Extract and chunk text from PDFs using Apache PDFBox
- Generate semantic embeddings using Google Gemini embedding API
- Store document metadata and chunks in PostgreSQL
- Perform similarity search over document chunks
- Answer queries with relevant chunks using Google Gemini LLM
- Health check and debugging endpoints

## Requirements

- Java 17
- Maven
- PostgreSQL with pgvector support
- Google Gemini API key
- Internet access for Gemini API calls

## Local setup

1. Start PostgreSQL using Docker Compose:

```bash
cd docqa
docker-compose up -d
```


2. Update database and API key settings in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/docqa 
spring.datasource.username=postgres
spring.datasource.password=" "
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true

GEMINI_API_KEY=your_gemini_api_key_here
```

3. Build and run the application:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

## API Endpoints

### Upload PDF

- URL: `POST /api/documents/upload`
- Body: multipart form data with key `file`
- Response: `Long` document ID

Example (curl):

```bash
curl -F "file=@document.pdf" http://localhost:8080/api/documents/upload
```

### Query Document

- URL: `POST /api/documents/{documentId}/query`
- Body: JSON with `question`
- Response: JSON containing `question`, `answer`, `sourceChunks`, and `documentId`

Example:

```bash
curl -X POST http://localhost:8080/api/documents/1/query \
  -H "Content-Type: application/json" \
  -d '{"question":"What is the main topic?"}'
```

### Health check

- URL: `GET /health`
- Response: `{"status":"up"}`

### Debug search

- URL: `POST /api/debug/search`
- Body: JSON with `documentId` and `question`
- Response: list of relevant chunk texts

Example:

```bash
curl -X POST http://localhost:8080/api/debug/search \
  -H "Content-Type: application/json" \
  -d '{"documentId":1,"question":"Example question"}'
```

## Database schema

Until This Phase The project uses two tables:

- `documents`
  - `id`, `filename`, `file_size`, `total_pages`, `total_chunks`, `status`, `uploaded_at`
- `document_chunks`
  - `id`, `document_id`, `chunk_index`, `chunk_text`, `created_at`

## Notes

- Only text-based PDF uploads are supported.
- The app uses the Gemini embedding and generation APIs via `EmbeddingService` and `LlmService`.
- The `application.properties` file currently contains a placeholder Gemini API key; replace it with a secure value.

## Project structure

- `src/main/java/com/portfolio/docqa/controller` - REST controllers
- `src/main/java/com/portfolio/docqa/service` - business logic and API integration
- `src/main/java/com/portfolio/docqa/entity` - JPA entities
- `src/main/java/com/portfolio/docqa/repository` - Spring Data repositories

## Build

```bash
./mvnw clean package
```

## Run

```bash
./mvnw spring-boot:run
```
