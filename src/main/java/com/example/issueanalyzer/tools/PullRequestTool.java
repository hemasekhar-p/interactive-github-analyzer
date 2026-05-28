package com.example.issueanalyzer.tools;

import com.example.issueanalyzer.client.GitHubClient;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tool for pull request triage and analysis.
 */
public class PullRequestTool {

    @Schema(description = "Fetches Pull Request details and returns raw data for the LLM to analyze.")
    public static Map<String, Object> triagePullRequest(
            @Schema(description = "The GitHub repository name") String repo,
            @Schema(description = "The GitHub pull request number") int prId) {
        try {
            GitHubClient gitHubClient = new GitHubClient(repo);
            Map<String, Object> pr = gitHubClient.getPullRequest(prId);

            String title = (String) pr.get("title");
            String body = pr.get("body") != null ? (String) pr.get("body") : "";
            
            Map<String, Object> user = (Map<String, Object>) pr.get("user");
            String author = user != null ? (String) user.get("login") : "Unknown";

            List<Map<String, Object>> assignees = (List<Map<String, Object>>) pr.get("assignees");
            StringBuilder assigneesSb = new StringBuilder();
            if (assignees != null && !assignees.isEmpty()) {
                for (Map<String, Object> assignee : assignees) {
                    if (assigneesSb.length() > 0) assigneesSb.append(", ");
                    assigneesSb.append(assignee.get("login"));
                }
            } else {
                assigneesSb.append("No assignees assigned yet");
            }

            List<Map<String, Object>> requestedReviewers = (List<Map<String, Object>>) pr.get("requested_reviewers");
            StringBuilder reviewersSb = new StringBuilder();
            if (requestedReviewers != null && !requestedReviewers.isEmpty()) {
                for (Map<String, Object> reviewer : requestedReviewers) {
                    if (reviewersSb.length() > 0) reviewersSb.append(", ");
                    reviewersSb.append(reviewer.get("login"));
                }
            } else {
                reviewersSb.append("No reviewers requested yet");
            }

            Map<String, Object> response = new HashMap<>();
            response.put("result", "Pull Request #" + prId + " fetched successfully.");
            response.put("title", title);
            response.put("body", body);
            response.put("author", author);
            response.put("assignees", assigneesSb.toString());
            response.put("reviewers", reviewersSb.toString());
            response.put("status", "success");

            return response;

        } catch (IOException e) {
            return Map.of("error", "Error fetching pull request: " + e.getMessage(), "status", "error");
        }
    }
}
