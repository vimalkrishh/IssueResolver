package com.issueresolver.domain;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private String email;
    private String name;
    private List<String> issueIds;

    public Customer(String email, String name) {
        this.email = email;
        this.name = name;
        this.issueIds = new ArrayList<>();
    }

    public void addIssue(String issueId) {
        if (!issueIds.contains(issueId)) {
            issueIds.add(issueId);
        }
    }

    public String getEmail() { return email; }
    public String getName() { return name; }
    public List<String> getIssueIds() { return new ArrayList<>(issueIds); }
}
