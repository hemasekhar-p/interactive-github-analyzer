package com.example.issueanalyzer.client;

import com.example.issueanalyzer.model.Comment;
import com.example.issueanalyzer.model.Issue;
import com.example.issueanalyzer.model.UserProfile;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Client for interacting with the GitHub REST API.
 */
public class GitHubClient {

    private final OkHttpClient httpClient;
    private final Gson gson;
    private final String owner;
    private final String repo;
    private final String token;

    public GitHubClient(String repo) {
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
        
        // Read config from environment variables
        this.owner = System.getenv("GITHUB_OWNER");
        this.token = System.getenv("GITHUB_TOKEN");
        this.repo = repo;

        Objects.requireNonNull(owner, "GITHUB_OWNER environment variable must be set");
        Objects.requireNonNull(repo, "Repository name must be specified");
    }

    public GitHubClient() {
        this(System.getenv("GITHUB_REPO"));
    }

    private Request.Builder createRequestBuilder(String url) {
        Request.Builder builder = new Request.Builder().url(url);
        if (token != null && !token.isEmpty()) {
            builder.addHeader("Authorization", "token " + token);
        }
        builder.addHeader("Accept", "application/vnd.github+json");
        builder.addHeader("User-Agent", "GitHub-Issue-Analyzer-Agent");
        return builder;
    }

    public Issue getIssue(int issueId) throws IOException {
        String url = String.format("https://api.github.com/repos/%s/%s/issues/%d", owner, repo, issueId);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            return gson.fromJson(response.body().string(), Issue.class);
        }
    }

    public UserProfile getUserProfile(String username) throws IOException {
        String url = String.format("https://api.github.com/users/%s", username);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            return gson.fromJson(response.body().string(), UserProfile.class);
        }
    }

    public List<Comment> getComments(int issueId) throws IOException {
        String url = String.format("https://api.github.com/repos/%s/%s/issues/%d/comments", owner, repo, issueId);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            Type listType = new TypeToken<List<Comment>>(){}.getType();
            return gson.fromJson(response.body().string(), listType);
        }
    }

    public List<Issue> getOpenIssues() throws IOException {
        String url = String.format("https://api.github.com/repos/%s/%s/issues?state=open", owner, repo);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            Type listType = new TypeToken<List<Issue>>(){}.getType();
            return gson.fromJson(response.body().string(), listType);
        }
    }

    public List<Map<String, String>> getUserRepos(String username) throws IOException {
        List<Map<String, String>> repoDetails = new ArrayList<>();
        int page = 1;
        while (true) {
            String url = String.format("https://api.github.com/users/%s/repos?per_page=100&page=%d", username, page);
            Request request = createRequestBuilder(url).build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response + " for URL: " + url);
                }
                Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();
                List<Map<String, Object>> repos = gson.fromJson(response.body().string(), listType);
                
                if (repos == null || repos.isEmpty()) {
                    break;
                }
                
                for (Map<String, Object> repo : repos) {
                    Map<String, String> detail = new HashMap<>();
                    detail.put("name", (String) repo.get("name"));
                    detail.put("language", repo.get("language") != null ? (String) repo.get("language") : "N/A");
                    
                    Object starsObj = repo.get("stargazers_count");
                    String stars = "0";
                    if (starsObj instanceof Double) {
                        stars = String.valueOf(((Double) starsObj).intValue());
                    } else if (starsObj != null) {
                        stars = String.valueOf(starsObj);
                    }
                    detail.put("stars", stars);
                    
                    repoDetails.add(detail);
                }
                
                if (repos.size() < 100) {
                    break;
                }
                page++;
            }
        }
        return repoDetails;
    }

    public List<String> getUserOrgs(String username) throws IOException {
        String url = String.format("https://api.github.com/users/%s/orgs", username);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();
            List<Map<String, Object>> orgs = gson.fromJson(response.body().string(), listType);
            List<String> orgNames = new ArrayList<>();
            for (Map<String, Object> org : orgs) {
                orgNames.add((String) org.get("login"));
            }
            return orgNames;
        }
    }

    public List<String> getLinkedPRs(int issueId) throws IOException {
        // Search for PRs in the repo that mention "#issueId"
        String url = String.format("https://api.github.com/search/issues?q=repo:%s/%s+type:pr+%%23%d", owner, repo, issueId);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            JsonObject searchResult = gson.fromJson(response.body().string(), JsonObject.class);
            JsonArray items = searchResult.getAsJsonArray("items");
            List<String> prLinks = new ArrayList<>();
            if (items != null) {
                for (JsonElement item : items) {
                    JsonObject pr = item.getAsJsonObject();
                    prLinks.add(pr.get("html_url").getAsString());
                }
            }
            return prLinks;
        }
    }

    public Map<String, Object> getPullRequest(int prId) throws IOException {
        String url = String.format("https://api.github.com/repos/%s/%s/pulls/%d", owner, repo, prId);
        Request request = createRequestBuilder(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response + " for URL: " + url);
            }
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(response.body().string(), type);
        }
    }
}
