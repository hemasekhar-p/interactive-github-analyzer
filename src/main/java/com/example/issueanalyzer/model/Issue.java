package com.example.issueanalyzer.model;

import java.util.List;

/**
 * Represents a GitHub Issue.
 */
public record Issue(
    String title,
    String body,
    List<Label> labels,
    User assignee,
    User user // The creator of the issue
) {
    public record Label(String name) {}
    public record User(String login) {}
}
