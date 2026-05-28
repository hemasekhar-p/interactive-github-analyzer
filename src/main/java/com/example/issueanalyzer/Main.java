package com.example.issueanalyzer;

import com.example.issueanalyzer.agent.IssueAnalyzerAgent;
import com.google.adk.sessions.InMemorySessionService;

import com.google.adk.agents.LlmAgent;
import com.google.adk.web.AdkWebServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main class to launch the GitHub Issue Analyzer Agent with Dev UI.
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // Ensure environment variables are set
        if (System.getenv("GITHUB_OWNER") == null ||
            System.getenv("GITHUB_REPO") == null ||
            System.getenv("GITHUB_TOKEN") == null) {
            logger.error("Error: GITHUB_OWNER, GITHUB_REPO, and GITHUB_TOKEN environment variables must be set.");
            System.exit(1);
        }

        logger.info("Launching GitHub Issue Analyzer Agent Dev UI...");

        LlmAgent agent = IssueAnalyzerAgent.AGENT;

        InMemorySessionService sessionService = new InMemorySessionService();
        String sessionId = "test-session-id";
        
        logger.info("Creating new session...");
        createOrLoadSession(sessionService, sessionId, true);

        logger.info("Simulating context switch / reloading session...");
        createOrLoadSession(sessionService, sessionId, false);

        // Start the built-in development engine interface as in the reference project
        AdkWebServer.start(agent);
    }

    private static void createOrLoadSession(InMemorySessionService sessionService, String sessionId, boolean isNew) {
        boolean sessionExists = !isNew; 
        
        if (sessionExists) {
            logger.info("Initial persistent state");
        } else {
            logger.info("No existing session found. Creating new session context.");
            sessionService.createSession("GitHubIssueAnalyzer",sessionId);
        }
    }
}
