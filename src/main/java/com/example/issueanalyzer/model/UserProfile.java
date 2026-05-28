package com.example.issueanalyzer.model;

import com.google.gson.annotations.SerializedName;

/**
 * Represents a GitHub User Profile.
 */
public record UserProfile(
    long id,
    String name,
    String login,
    int followers,
    int following,
    String company,
    String location,
    String email,
    @SerializedName("twitter_username") String twitterUsername
) {}
