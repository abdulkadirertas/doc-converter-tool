# Document Converter Tool

A full-stack document processing web application built with **Spring Boot** and **Vanilla JS**. It provides a clean web interface and RESTful endpoints to convert between Word and PDF formats, compress PDFs, and merge multiple PDF files.

## Features

- **Word to PDF Conversion:** Converts `.docx` files into `.pdf` using isolated headless LibreOffice CLI (`soffice.bin`) execution with fail-fast archive validation and timeout protection.
- **PDF to Word Conversion:** Transforms `.pdf` documents into editable `.docx` files.
- **PDF Compression:** Reduces PDF file size while preserving document readability.
- **PDF Merging:** Combines multiple PDF documents (2 to 10 files) into a single PDF file.
- **Web Interface:** Responsive drag-and-drop UI supporting light and dark browser themes.
- **Centralized Error Handling:** Standardized JSON error responses and DTO validation across all endpoints.

## Tech Stack

- **Backend:** Java 23, Spring Boot, Maven
- **Document Engine:** LibreOffice (Headless CLI)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript
- **API Testing:** Postman

## Prerequisites

- **Java 23** or higher
- **Maven 3.8+** (or use the included Maven Wrapper `./mvnw`)
- **LibreOffice** installed on the host machine (required for DOCX-to-PDF conversion)

## Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/abdulkadirertas/doc-converter-tool.git
   cd doc-converter-tool
   ```

2. **Configure LibreOffice path:**
   Update `src/main/resources/application.properties` with the path to your local `soffice.bin` (Windows) or `soffice` (Linux/macOS) binary:
   ```properties
   app.libreoffice.path=C:\\Program Files\\LibreOffice\\program\\soffice.bin
   app.libreoffice.timeout-seconds=30
   ```

3. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the app:**
   Open `http://localhost:8080` in your browser.

## API Endpoints

| Method | Endpoint | Description | Form-Data Key |
| :--- | :--- | :--- | :--- |
| `POST` | `/rest/api/convert/word-to-pdf` | Converts a `.docx` file to `.pdf` | `file` |
| `POST` | `/rest/api/convert/pdf-to-word` | Converts a `.pdf` file to `.docx` | `file` |
| `POST` | `/rest/api/pdf/compress` | Compresses a `.pdf` file | `file` |
| `POST` | `/rest/api/pdf/merge` | Merges 2–10 `.pdf` files into one | `files` |

## API Testing with Postman

A ready-to-use Postman collection covering both `200 OK` and `400/415` validation scenarios is located under `src/test/resources/postman-files/`. Import the `.json` file into Postman to test the endpoints directly.
