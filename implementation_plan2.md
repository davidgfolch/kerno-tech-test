# Update Test Suggestions Format

The goal is to align the [test-suggestions-report.md](file:///c:/Users/TRENDINGPC/projects/kerno-tech-test/test-suggestions-report.md) output strictly with the requirements set forth in the README file.

## Proposed Changes

### kotlin/agent
#### [MODIFY] [TestSuggestionAgent.kt](file:///c:/Users/TRENDINGPC/projects/kerno-tech-test/src/main/kotlin/agent/TestSuggestionAgent.kt)
- Update the `systemPromptMsg` to use much tighter constraints for JSON fields based on the README:
  - `testName`: must be "descriptive, following common naming conventions"
  - `category`: must be exactly one of "happy path", "edge case", "error handling", "boundary condition"
  - `priority`: must be "(high / medium / low) with brief reasoning" (e.g., "high - this is a critical flow").

#### [MODIFY] [Main.kt](file:///c:/Users/TRENDINGPC/projects/kerno-tech-test/src/main/kotlin/agent/Main.kt)
- Change the markdown output table header to match the required `Test name` instead of `Test case`.

## Verification Plan

### Automated Tests
- Build the project using Gradle.
- Run the agent CLI against the `service-under-test` directory and verify the updated output report in [test-suggestions-report.md](file:///c:/Users/TRENDINGPC/projects/kerno-tech-test/test-suggestions-report.md). It must have `Test name` as the header, and the content in Priority and Category columns must strictly match the updated rules.
