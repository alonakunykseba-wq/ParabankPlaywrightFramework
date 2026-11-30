# Parabank Playwright Hybrid Automation Framework

Welcome to the Parabank Playwright Automation Framework! 
This project is an advanced, enterprise-grade test automation portfolio demonstrating hybrid API and UI testing using modern tools.

## 🚀 Tech Stack
*   **Language:** Java
*   **UI & API Automation:** Playwright (playwright-java)
*   **Test Runner:** TestNG
*   **Build Tool:** Maven
*   **Data Parsing:** Jackson-databind
*   **AI Failure Triage:** Ollama with Llama 3.2 (local LLM)
*   **CI:** GitHub Actions

## 🏗️ Framework Architecture & Features
*   **Hybrid Testing:** Combines fast API setup calls with UI verifications in a single test block.
*   **Parallel Execution:** Implements `ThreadLocal<Page>` and `ThreadLocal<BrowserContext>` to guarantee thread-safe parallel execution of browsers.
*   **Page Object Model (POM):** Clean separation of UI locators from test logic.
*   **Data Driven Testing:** Utilizes TestNG `@DataProvider` combined with JSON/Excel data files.
*   **Test Isolation:** Every test creates a brand new user via the API/UI in the `@BeforeMethod` to guarantee 100% test independence and eliminate data collisions.
*   **Automated Test Environment:** Testcontainers pulls and starts the Parabank Docker container on a dynamic port and waits until it is ready before the suite runs. No manual Docker setup is needed.
*   **Flaky Test Handling:** a custom RetryAnalyzer, applied to every test through an IAnnotationTransformer listener, reruns failed tests up to 2 times.
*   **AI-Assisted Failure Triage:** on failure, the page HTML is sent to a local Llama 3.2 model, which suggests the likely root cause and a corrected Playwright selector. The endpoint is configurable in config.properties (ollamaApiUrl).
*   **Failure Evidence:** screenshots and page source are captured on failure and uploaded as CI artifacts.

## 🛠️ How to Run

Prerequisites

*  Java 21 and Maven
*  Docker running (Docker Desktop on Windows/macOS). Testcontainers starts Parabank automatically.
*  (Optional, for AI triage) Ollama with the model pulled: ollama pull llama3.2
* Clone the repository: git clone https://github.com/alonakunykseba-wq/ParabankPlaywrightFramework.git

# First run only: install Playwright browsers
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install --with-deps"

# Run the regression suite
mvn clean test

Reports, screenshots and logs are written to target/.

## ⚙️ CI Pipeline

The GitHub Actions workflow runs on every pull request to master and can also be started manually. It sets up JDK 21, installs Playwright browsers, starts a local Ollama server with Llama 3.2, runs the full suite, and uploads the test reports and failure screenshots as artifacts.

## 📝 Test Scope
Please refer to the [Test Plan](TEST_PLAN.md) for the complete breakdown of the 20 Core Test Cases covering Authentication, Account Management, Money Transfers, Loan Processing, and Transaction Filtering.
