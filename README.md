# Kerno - Senior Engineer Challenge: Build a Test Suggestion Agent

## Solution

I've created a second agent to review the initial analysis and improve it.

Implemented with Antigravity - Gemini 3.1 Pro (high), plus refactors by hand.

You can read [test-suggestions-report.md](test-suggestions-report.md).

To regenerate report run 
```
gradlew run --args="service-under-test"
```

## Overview

Build a CLI agent that analyzes source code and suggests meaningful test cases. Your agent will use an LLM to reason about code and produce actionable test suggestions.

## What the Agent Should Do

1. Accept a file path (or directory) as input
2. Analyze the code using an LLM of your choice
3. Produce a structured list of suggested test cases

Each test suggestion should include:

- **Test name**: descriptive, following common naming conventions
- **Description**: what the test verifies and why it matters
- **Category**: one of: happy path, edge case, error handling, boundary condition
- **Priority**: (high / medium / low) with brief reasoning

## Requirements

- JVM language (Kotlin preferred)
- [Koog](https://github.com/JetBrains/koog) (JetBrains' Kotlin AI agent framework) for building the agent
- Use any LLM API. Google Gemini has a free tier via [Google AI Studio](https://aistudio.google.com/) that works well for this exercise. OpenAI, Anthropic, or local models (e.g., Ollama) are also fine.
- The agent should work on the provided codebase (a room reservation system, included below)
- The quality of suggestions matters more than quantity

## Provided Codebase

The `service-under-test/` directory contains a small Kotlin room reservation system with the following structure:

```
service-under-test/
└── src/main/kotlin/com/hotel/reservation/
    ├── models/
    │   ├── RoomType.kt          # Room types with base rates and max occupancy
    │   ├── Season.kt            # Seasonal rate multipliers
    │   ├── BookingStatus.kt     # Reservation lifecycle states
    │   ├── Reservation.kt       # Core reservation data class
    │   ├── DiscountCode.kt      # Discount code rules and constraints
    │   └── PricingResult.kt     # Pricing breakdown
    ├── ReservationService.kt    # Core booking logic: create, cancel, conflict detection
    ├── PricingCalculator.kt     # Price calculation with seasonal rates, discounts, stacking rules
    ├── NotificationService.kt   # Booking confirmations with retry logic and rate limiting
    └── ReservationRepository.kt # In-memory repository interface and implementation
```

The codebase has **no existing tests**. Your agent's job is to figure out what to test.

## What We Evaluate

| Area                            | What we're looking for                                                                     |
| ------------------------------- | ------------------------------------------------------------------------------------------ |
| **Quality of test suggestions** | Are they useful? Do they catch real edge cases? Do they reference specific business logic? |
| **Agent design**                | What tools/capabilities does the agent have? How does it explore code?                     |
| **Prompt engineering**          | How effective are the prompts driving the LLM?                                             |
| **Code quality**                | Is the agent code itself well-structured and readable?                                     |

## Deliverables

1. **CLI agent codebase**: Create a private Github repo and share it with @maxidelo, @MrBergin and @antoineFrau
2. **Sample output**: the test suggestions your agent produces for the provided codebase
3. **Used LLM**: LLM version used to generate the suggestions
4. **Do not create PRs**: PRs won't be accepted and will be deleted immediately

## Tip

We strongly recommend installing and trying [Kerno](https://kerno.io), this will help you to deliver a better solution. There is no expecation of you to deliver an exact replica of our product but we'll be use it as a base for discussions

Good Luck!
