package com.example.issueanalyzer.tools;

import com.example.issueanalyzer.client.GitHubClient;
import com.example.issueanalyzer.model.Comment;
import com.example.issueanalyzer.model.Issue;
import com.example.issueanalyzer.sessions.State;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tool for analyzing comments on an issue and identifying unique commenters.
 */
public class CommentAnalysisTool {

    @Schema(description = "Identifies all non-author comments and summarizes their intent and content.")
    public static Map<String, Object> analyzeComments(
            @Schema(description = "The GitHub repository name") String repo,
            @Schema(description = "The issue number") int issueNumber) {
        try {
            // Update state to remember the current issue
            State.get().put("temp:current_issue", issueNumber);

            GitHubClient gitHubClient = new GitHubClient(repo);
            List<Comment> comments = gitHubClient.getComments(issueNumber);
            Issue issue = gitHubClient.getIssue(issueNumber);
            String author = issue.user().login();

            StringBuilder sb = new StringBuilder();
            sb.append("Comment Analysis for Issue #").append(issueNumber).append(":\n");

            List<Map<String, String>> rawComments = new ArrayList<>();
            Set<String> uniqueCommenters = new HashSet<>();

            for (Comment comment : comments) {
                String commenter = comment.user().login();
                String body = comment.body() != null ? comment.body() : "";

                rawComments.add(Map.of("user", commenter, "body", body));

                if (!commenter.equals(author)) {
                    uniqueCommenters.add(commenter);
                    sb.append("  User: ").append(commenter).append("\n");
                    sb.append("  Content Summary: ").append(body.length() > 100 ? body.substring(0, 100) + "..." : body).append("\n\n");
                }
            }

            if (sb.length() == "Comment Analysis for Issue #".length() + String.valueOf(issueNumber).length() + ":\n".length()) {
                sb.append("  No non-author comments found.\n");
            }

            Map<String, Object> response = new HashMap<>();
            response.put("result", sb.toString());
            response.put("rawComments", rawComments);
            response.put("uniqueCommenters", new ArrayList<>(uniqueCommenters));
            response.put("status", "success");

            return response;
        } catch (IOException e) {
            return Map.of("error", "Error analyzing comments: " + e.getMessage(), "status", "error");
        }
    }
}
