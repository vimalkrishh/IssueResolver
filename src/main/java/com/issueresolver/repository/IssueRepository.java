package com.issueresolver.repository;

import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.enums.IssueType;
import com.issueresolver.enums.IssueStatus;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap; // THREAD_SAFE_UPDATE: Added for thread safety
import java.util.stream.Collectors;

public class IssueRepository {
    // THREAD_SAFE_UPDATE: Changed from HashMap to ConcurrentHashMap for thread safety
    private Map<String, PaymentIssue> issues;

    public IssueRepository() {
        // THREAD_SAFE_UPDATE: Using ConcurrentHashMap instead of HashMap
        this.issues = new ConcurrentHashMap<>();
    }

    public PaymentIssue save(PaymentIssue issue) {
        issues.put(issue.getIssueId(), issue);
        return issue;
    }

    public PaymentIssue findById(String id) {
        return issues.get(id);
    }

    public List<PaymentIssue> findByEmail(String email) {
        return issues.values().stream()
                .filter(issue -> issue.getCustomerEmail().equals(email))
                .collect(Collectors.toList());
    }

    public List<PaymentIssue> findByType(IssueType type) {
        return issues.values().stream()
                .filter(issue -> issue.getType() == type)
                .collect(Collectors.toList());
    }

    public List<PaymentIssue> findByStatus(IssueStatus status) {
        return issues.values().stream()
                .filter(issue -> issue.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<PaymentIssue> findAll() {
        return new ArrayList<>(issues.values());
    }

    public void delete(String id) {
        issues.remove(id);
    }
}
