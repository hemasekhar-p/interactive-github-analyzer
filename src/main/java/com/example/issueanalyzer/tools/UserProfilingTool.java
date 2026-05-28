package com.example.issueanalyzer.tools;

import com.example.issueanalyzer.client.GitHubClient;
import com.example.issueanalyzer.model.UserProfile;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tool for profiling a GitHub user.
 */
public class UserProfilingTool {

    @Schema(description = "Fetches details for a given GitHub username including name, ID, followers, following, organizations, location, email, and social media.")
    public static Map<String, Object> profileUser(
            @Schema(description = "The GitHub username") String username) {
        try {
            GitHubClient gitHubClient = new GitHubClient();
            UserProfile profile = gitHubClient.getUserProfile(username);
            List<String> orgs = gitHubClient.getUserOrgs(username);


            long id = profile.id();
            String name = profile.name() != null ? profile.name() : "Not specified";
            int followers = profile.followers();
            int following = profile.following();
            String company = profile.company() != null ? profile.company() : "None";
            String location = profile.location() != null ? profile.location() : "Not specified";
            String email = profile.email() != null ? profile.email() : "Not public";
            String twitter = profile.twitterUsername() != null ? "@" + profile.twitterUsername() : "None";
            
            boolean isGoogle = company.toLowerCase().contains("google") || orgs.stream().anyMatch(o -> o.toLowerCase().contains("google"));
            String contributions = "Prior contribution history: Checked open issues/PRs (Simulated).";

            StringBuilder sb = new StringBuilder();
            sb.append("User Profile for ").append(username).append(":\n");
            sb.append("  Full Name: ").append(name).append("\n");
            // User ID is removed from the default string output as requested
            sb.append("  Followers: ").append(followers).append("\n");
            sb.append("  Following: ").append(following).append("\n");
            sb.append("  Company Field: ").append(company).append("\n");
            
            sb.append("  Organizations:\n");
            if (orgs.isEmpty()) {
                sb.append("    - None\n");
            } else {
                for (String org : orgs) {
                    sb.append("    - ").append(org).append("\n");
                }
            }
            
            sb.append("  Location: ").append(location).append("\n");
            sb.append("  Email: ").append(email).append("\n");
            sb.append("  Twitter: ").append(twitter).append("\n");
            sb.append("  Associated with Google: ").append(isGoogle ? "Yes" : "No").append("\n");
            sb.append("  ").append(contributions).append("\n");

            Map<String, Object> response = new HashMap<>();
            response.put("result", sb.toString());
            response.put("name", name);
            response.put("id", id); // Kept in the map so LLM can answer "user id?"
            response.put("followers", followers);
            response.put("following", following);
            response.put("company", company);
            response.put("organizations", orgs);
            response.put("location", location);
            response.put("email", email);
            response.put("twitter", twitter);
            response.put("status", "success");

            return response;
        } catch (IOException e) {
            return Map.of("error", "Error profiling user: " + e.getMessage(), "status", "error");
        }
    }
}
