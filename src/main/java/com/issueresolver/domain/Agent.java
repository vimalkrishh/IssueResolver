package com.issueresolver.domain;

import com.issueresolver.enums.IssueType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Agent {
    private String agentId;
    private String name;
    private List<IssueType> expertiseAreas;
    private AtomicBoolean isAvailable;
    private volatile String currentAssignedIssueId;
    private List<String> historyOfAssignedIssues;

    public Agent(String name, List<IssueType> expertiseAreas) {
        this.agentId = UUID.randomUUID().toString();
        this.name = name;
        this.expertiseAreas = new ArrayList<>(expertiseAreas);
        this.isAvailable = new AtomicBoolean(true);
        this.currentAssignedIssueId = null;
        this.historyOfAssignedIssues = new ArrayList<>();
    }

    public synchronized void assignIssue(String issueId) {
        // THREAD_SAFE_UPDATE: Use atomic operations for thread safety
        if (this.isAvailable.compareAndSet(true, false)) {
            this.currentAssignedIssueId = issueId;
            this.historyOfAssignedIssues.add(issueId);
        }
    }

    public void unassignIssue() {
        this.currentAssignedIssueId = null;
        // THREAD_SAFE_UPDATE: Use atomic set operation
        this.isAvailable.set(true);
    }

    public synchronized void resolveIssue(String issueId, String resolution) {
        if (issueId != null && issueId.equals(this.currentAssignedIssueId)) {
            this.currentAssignedIssueId = null;
            // THREAD_SAFE_UPDATE: Use atomic set operation
            this.isAvailable.set(true);
        }
    }

    public boolean hasExpertise(IssueType type) {
        return expertiseAreas.contains(type);
    }

    public String getAgentId() { return agentId; }
    public String getName() { return name; }
    public List<IssueType> getExpertiseAreas() { return new ArrayList<>(expertiseAreas); }
    public boolean isAvailable() { return isAvailable.get(); }
    public String getCurrentAssignedIssueId() { return currentAssignedIssueId; }
    
    public List<String> getAssignedIssueIds() { 
        return historyOfAssignedIssues;
    }
    
    public boolean hasCurrentAssignment() {
        return currentAssignedIssueId != null;
    }
}
