# Interactive GitHub Issue Analyzer Agent

## Overview
This project implements a production-ready, interactive GitHub Issue Analyzer Agent using Java 17, Maven, and the Google Agent Development Kit (ADK) version 1.3.0. The agent is designed to triage issues, profile authors, analyze duplication, and suggest fixes.

## Architecture
The project follows a modular architecture leveraging the Google ADK framework.

### Components
- **`IssueAnalyzerAgent`**: Defines the agent's persona, instructions, and tools. It uses `LlmAgent` builder and registers tools as `FunctionTool`.
- **`GitHubClient`**: A helper class to interact with the GitHub REST API using OkHttp and Gson.
- **`Main`**: The entry point that demonstrates session management using `SessionService` and fulfills the logging requirements for state persistence.

### State Management
Multi-turn conversational context is maintained using ADK's state management capabilities. Tools receive a `ToolContext` which allows them to read and write state (e.g., `temp:current_issue`).

## Setup and Installation

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build
Navigate to the project directory and run:
```bash
mvn clean install
```

### Environment Variables
Set the `GITHUB_TOKEN` environment variable to allow the agent to make authenticated calls to the GitHub API (recommended to avoid rate limits):
```bash
export GITHUB_TOKEN=your_github_token
```

## Usage Guide

### Running the Agent
You can run the agent using the exec-maven-plugin:
```bash
mvn exec:java
```
This will execute the `Main` class, which simulates the initialization and loading of a session, demonstrating state persistence logging.

### Agent Capabilities
The agent can handle the following operations via its tools:
1.  **Triage Issue**: Summarizes the issue, extracts metadata, and categorizes it as a Bug or Feature Request based on templates.
2.  **Profile Author**: Fetches details about the issue author, including follower counts and association with Google.
3.  **Analyze Duplication**: Scans open issues to find potential duplicates.
4.  **Analyze Comments**: Summarizes discussions on the issue by non-author commenters.
5.  **Reproduction Engine**: Generates simulation code to reproduce the issue.
6.  **Workaround Resolution**: Investigates potential workarounds.
7.  **Source Code Fix**: Provides a fix and unit tests for the issue.
