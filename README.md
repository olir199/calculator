# Calculator

A React desktop-style calculator backed by a Spring Boot decimal arithmetic API. Enter numbers with the keypad, keyboard, or clipboard. Press Enter to evaluate, F9 to toggle the sign, Backspace to edit, or Escape to clear. Choosing another operator evaluates the current pair and carries the result forward.

## Run locally

Install JDK 17 and Node.js with npm (Node 20.19+ in the 20.x line, or 22.12+). The project was verified with Node.js 24.13.0 and npm 11.6.2. Set `JAVA_HOME` to the JDK directory or put `java` and `javac` on your path. Make `node` and `npm` available in the terminal. The first run needs network access to download any uncached Maven and npm dependencies.

### Start both applications

From the repository root, run the launcher for your platform. You can also invoke it by its full path from another directory.

| Platform | Command | How to stop |
|---|---|---|
| Windows (PowerShell or Command Prompt) | `.\start.bat` | Press Ctrl+C in the frontend terminal and close the **Calculator backend** window. |
| Linux or macOS (Bash) | `./start.sh` | Press Ctrl+C in the launcher terminal to stop both services. |

Each launcher runs `npm ci` using the lockfile, starts Spring Boot with the Maven Wrapper, and starts Vite. Once both servers report ready, open [the calculator](http://localhost:5173). Vite proxies `/api` to the backend on port 8080. Both ports must be available. If startup fails, check the Vite terminal and the Maven output (in the backend window on Windows).

### Start manually

Open the repository root in IntelliJ IDEA to work on both applications. The Maven project is linked at `backend/pom.xml`.

Start Spring Boot from the repository root in one terminal.

```bash
cd backend
./mvnw spring-boot:run
```

In a second terminal, start the frontend from the repository root.

```bash
cd frontend
npm ci
npm run dev
```

On Windows, use `.\mvnw.cmd spring-boot:run` for the backend.

## Project layout

```text
backend/
  .mvn/  mvnw  mvnw.cmd  pom.xml
  src/main/java/com/example/calculator/
    controller/  dto/  exception/  model/  service/  strategy/
  src/main/resources/
  src/test/java/
frontend/
  index.html  package.json  package-lock.json  tsconfig.json  vite.config.ts
  src/
    App.tsx  main.tsx
    components/  services/  styles/  types/
start.bat  start.sh
.gitignore
README.md
```

## Architecture and precision

The React and TypeScript keypad manages input, expression display, and pending requests. The Fetch client in `calculatorApi.ts` sends calculations to Spring. Operands and results stay as strings in React. The client uses `lossless-json` to write unquoted numeric tokens and read the exact result text, including scientific notation. Long results scroll horizontally and remain available for copying.

The controller validates an immutable request record and calls `CalculatorService`. At startup, Spring injects the calculation strategies into the service. The service builds an immutable map keyed by `Operation` and checks for duplicate and missing registrations. Each request selects a stateless strategy and works with immutable `BigDecimal` values. Concurrent calls share the registry while keeping their operands and results local.

Addition, subtraction, and multiplication are exact within the accepted inputs. Division uses ten fractional places with `HALF_UP` rounding, then removes trailing zeros.

## REST API

`POST /api/calculator/calculate` accepts `application/json`. Both operands are required JSON numbers. The required operation is one of `ADD`, `SUBTRACT`, `MULTIPLY`, or `DIVIDE`.

```bash
curl --json '{"firstOperand":10.5,"secondOperand":2,"operation":"MULTIPLY"}' http://localhost:8080/api/calculator/calculate
# HTTP 200, {"result":21.0}

curl -i --json '{"firstOperand":1,"secondOperand":0,"operation":"DIVIDE"}' http://localhost:8080/api/calculator/calculate
# HTTP 400, detail "Division by zero is not allowed"
```

Errors use Spring ProblemDetail. Missing fields include an `errors` object keyed by field name. Invalid JSON, unsupported operations, and invalid operands return HTTP 400. Unsupported media types return HTTP 415.

## Tests and build

Run the backend suite from the repository root.

```bash
cd backend
./mvnw clean test
```

Run the frontend checks from the repository root in another terminal.

```bash
cd frontend
npm ci
npm test
npm run build
```

JUnit covers arithmetic, large operands, concurrent use, registration, and Spring service wiring. MockMvc tests exercise the REST endpoint with the Spring-managed service and verify successful responses and input errors. Vitest and React Testing Library cover keypad behavior, pending and error states, delegation, and precision at the JSON boundary. The production frontend build is written to `frontend/dist/`.

## How AI was used

The project developer defined the requirements in stages, including the four operations, the Strategy pattern, and the decimal precision rules. OpenAI Codex used those requirements to implement the Spring Boot service and REST endpoint, build the React interface, and write the tests and startup scripts.

Codex also ran the automated suites and checked the complete calculation path in a browser. For example, it submitted two 10,000-digit operands through the React interface and compared the returned product with the expected 20,000 digits. During keyboard verification, Codex corrected how the UI handled subtraction after an explicitly entered zero and added a regression test for `0 - 2`.

## Limits

- Calculations run sequentially like a desktop calculator. For example, entering `2 + 3 × 4 =` yields `20`.
- The calculator request reader has a numeric-token length limit of 10,002 and a document-length limit of 65,536. Operand scale must be between −10,000 and 10,000. A result can exceed the input limit and still be displayed in full. Reusing such a result as an operand requires a representation within the input limits.
- The UI requires a running backend and times out a request after 30 seconds. After an error, clear the calculator to start again.
- The Vite proxy is for development. A deployment of the static frontend needs a same-origin route for `/api` to the backend. The frontend and backend build separately.
