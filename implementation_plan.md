# Test Suggestion Agent

> Antigravity Gemini3.1 Pro (High)

Build a CLI agent in Kotlin that analyzes source code and suggests meaningful test cases using an LLM. The agent will traverse a given directory or file, utilize the JetBrains' Koog framework and an LLM (e.g., Google Gemini) to generate structured test suggestions.

## Skills Needed for Implementation

- **Kotlin Programming**: Strong proficiency in Kotlin, including Coroutines for asynchronous LLM API interactions.
- **CLI Development**: Familiarity with CLI libraries (like `Clikt` or `kotlinx-cli`) for robust command-line argument parsing.
- **Agentic Frameworks**: Knowledge of JetBrains' [Koog framework](https://github.com/JetBrains/koog) for modeling agent behavior and tool integration.
- **LLM Prompt Engineering**: Experience designing prompts to extract high-quality code reasoning, effectively categorizing tests (happy path, edge case, etc.), and enforcing structured output.
- **Serialization & Parsing**: Using `kotlinx.serialization` (or similar) to map the LLM's structured output into Kotlin data classes.
- **Software Testing Concepts**: Understanding of edge cases, boundary conditions, and test priority to evaluate the LLM's output.

## Technical Decisions

- **LLM/API**: Ollama (for local execution)
- **Output Format**: The CLI will print to the console and also generate a Markdown file report (`test-suggestions-report.md`) with the suggested tests.
- **Build Tool**: Gradle (using Kotlin DSL)

## Proposed Changes

### Build and Config

#### [NEW] build.gradle.kts
Setup the Kotlin application, dependencies (Clikt, Koog, Serialization, Coroutines, etc.), and application entry point.

### Core Application

#### [NEW] src/main/kotlin/agent/Main.kt
CLI entry point to accept the target file/directory path and the LLM API configuration.

#### [NEW] src/main/kotlin/agent/CodeScanner.kt
Service to traverse directories, read Kotlin files, and prepare the source code context.

#### [NEW] src/main/kotlin/agent/TestSuggestionAgent.kt
The core implementation utilizing the Koog framework. It will contain the system instructions and manage the LLM prompts.

#### [NEW] src/main/kotlin/agent/models/TestSuggestion.kt
Data structs representing the structured response required by the task (Test Name, Description, Category, Priority).

## Verification Plan

### Automated Tests
- Simple unit tests to verify directory traversal and file parsing logic.
- Basic tests ensuring the serialization format matches the expected model.

### Manual Verification
- Run the compiled CLI against the provided `service-under-test` directory.
- Verify that the console outputs rich, high-quality test suggestions for components like `PricingCalculator.kt` and `ReservationService.kt`.
