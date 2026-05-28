package com.example.issueanalyzer.tools;

import com.example.issueanalyzer.client.GitHubClient;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Tool for listing user repositories.
 */
public class UserRepositoriesTool {

    @Schema(description = "Lists the public repositories of a given GitHub username with details like language and stars.")
    public static Map<String, Object> listUserRepos(
            @Schema(description = "The GitHub username") String username) {
        try {
            GitHubClient gitHubClient = new GitHubClient();
            List<Map<String, String>> repos = gitHubClient.getUserRepos(username);

            StringBuilder sb = new StringBuilder();
            sb.append("Repositories for ").append(username).append(":\n");
            for (Map<String, String> repo : repos) {
                sb.append("  - ").append(repo.get("name"))
                  .append(" (Language: ").append(repo.get("language"))
                  .append(", Stars: ").append(repo.get("stars")).append(")\n");
            }

            if (repos.isEmpty()) {
                sb.append("  No public repositories found.\n");
            }

            return Map.of("result", sb.toString(), "rawRepos", repos, "status", "success");
        } catch (IOException e) {
            return Map.of("error", "Error fetching repositories: " + e.getMessage(), "status", "error");
        }
    }
}
