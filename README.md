# Calculator

## 1. Documentation

The application uses Java 17, Spring Boot, React and TypeScript. The backend implements the Strategy Design Pattern with stateless strategies and an immutable registry to ensure thread safety. Calculations use `BigDecimal`, while the frontend uses lossless JSON to preserve numerical precision. Numeric input is limited to 10,002 characters per token, a scale of ±10,000 and a JSON document length of 65,536; division is rounded to 10 decimal places using `HALF_UP`. Input validation and REST error handling are implemented on the backend. Automated tests use JUnit, Vitest and React Testing Library to cover arithmetic, large numbers, concurrency and UI behavior.

## 2. What Was Built and How to Run

A desktop-style calculator supporting addition, subtraction, multiplication and division, with negative numbers, decimal numbers, keyboard input and sequential calculations. All calculations are performed by the Java backend through a REST API.

**First, unzip the project archive into a local directory.**

Prerequisites: JDK 17, Node.js (20.19+ in the 20.x series, or 22.12+) and npm. The first run requires internet access to download dependencies. Ports 8080 and 5173 must be available.

### Option A — One-step startup

From the extracted project directory:

- **Windows:** Double-click `start.bat` or run `.\start.bat` in a terminal.
- **macOS / Linux:** Open a terminal in the project directory and run `./start.sh`. If permission is denied, run `chmod +x start.sh` first.

The launcher installs frontend dependencies and starts both the backend and frontend. Once both are ready, open [http://localhost:5173](http://localhost:5173).

To stop the application, press Ctrl+C in the launcher terminal. On Windows, also close the Calculator backend window.

### Option B — Manual startup

Open two terminals in the project root.

**Terminal 1 — Backend:**

```bash
cd backend
./mvnw spring-boot:run
```

On Windows, use `.\mvnw.cmd spring-boot:run` instead.

**Terminal 2 — Frontend:**

```bash
cd frontend
npm ci
npm run dev
```

- Calculator: [http://localhost:5173](http://localhost:5173)
- Backend API: `http://localhost:8080/api/calculator/calculate`

### Run automated tests

From the `backend` directory, run `./mvnw clean test` (Windows: `.\mvnw.cmd clean test`).

From the `frontend` directory, run `npm ci`, `npm test` and `npm run build`.

## 3. How AI Was Used

Development was organized using three separate AI chats and agents:

1. **Chat 1 — Architecture and prompt creation:** Discussed requirements, selected technologies and design patterns, defined development stages and prepared implementation prompts.
https://chatgpt.com/share/6b1f270a-2234-83eb-8bee-60a7b241ae6d
2. **Chat 2 — Code review and prompt creation:** Independently reviewed the implementation, identified potential issues and prepared corrective prompts to improve code quality, architecture and test coverage.
https://chatgpt.com/share/6b1f7f3b-f288-83ed-a08a-aa5bc1cd4bfb
3. **Agent 3 — Implementation (Codex in IntelliJ IDEA):** Executed the prompts, created and modified source code, implemented tests, ran builds and resolved technical issues.
AI-UsedPromptsForCoding.pdf

The developer supervised the process, made architectural decisions and validated the results throughout development.
