package com.example.issueanalyzer.tools;

import com.example.issueanalyzer.client.GitHubClient;
import com.example.issueanalyzer.model.Issue;
import com.example.issueanalyzer.sessions.State;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simplified Tool for issue initialization and triage.
 * Returns raw data and lets the LLM handle the summarization and extraction to avoid string manipulation bugs.
 */
public class TriageTool {

    @Schema(description = "Fetches issue details, categorizes it, and returns raw data for the LLM to analyze.")
    public static Map<String, Object> triageIssue(
            @Schema(description = "The GitHub repository name") String repo,
            @Schema(description = "The GitHub issue number") int issueId) {
        try {
            GitHubClient gitHubClient = new GitHubClient(repo);
            Issue issue = gitHubClient.getIssue(issueId);

            String title = issue.title();
            String body = issue.body() != null ? issue.body() : "";
            String author = issue.user().login();
            
            String assigneeStr = "No assignees for this issue";
            if (issue.assignee() != null) {
                assigneeStr = issue.assignee().login();
            }

            // Update state
            State.get().put("temp:current_issue", issueId);
            State.get().put("temp:issue_title", title);
            State.get().put("temp:issue_author", author);

            // Categorization
            String category = "Bug";
            boolean hasBugHeaders = body.contains("Describe the Bug:") || body.contains("Steps to Reproduce:");
            boolean hasFeatureHeaders = body.contains("Is your feature request related to a specific problem?") || body.contains("Describe the Solution You'd Like");

            if (hasFeatureHeaders && !hasBugHeaders) {
                category = "Feature Request";
            } else if (!hasBugHeaders && !hasFeatureHeaders) {
                if (title.toLowerCase().contains("feat") || title.toLowerCase().contains("request")) {
                    category = "Feature Request";
                }
            }

            // Search for linked PRs tagging this issue
            List<String> linkedPRs = gitHubClient.getLinkedPRs(issueId);

            Map<String, Object> response = new HashMap<>();
            // Return a simple result string, let LLM generate the rich response from raw data
            response.put("result", "Issue #" + issueId + " fetched successfully.");
            response.put("title", title);
            response.put("body", body);
            response.put("author", author);
            response.put("assignee", assigneeStr);
            response.put("category", category);
            response.put("linkedPRs", linkedPRs);
            response.put("status", "success");

            return response;

        } catch (IOException e) {
            return Map.of("error", "Error fetching issue: " + e.getMessage(), "status", "error");
        }
    }
}
