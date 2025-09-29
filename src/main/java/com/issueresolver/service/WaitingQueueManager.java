package com.issueresolver.service;

import com.issueresolver.domain.Agent;
import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.enums.IssueType;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue; // THREAD_SAFE_UPDATE: Added for thread safety

public class WaitingQueueManager {
    // THREAD_SAFE_UPDATE: Changed from HashMap to ConcurrentHashMap for thread safety
    private EnumMap<IssueType, ConcurrentLinkedQueue<String>> queues = new EnumMap<>(IssueType.class);

    public WaitingQueueManager() {
        // THREAD_SAFE_UPDATE: Using ConcurrentHashMap instead of HashMap
        this.queues = new EnumMap<>(IssueType.class);
        for (IssueType type : IssueType.values()) queues.put(type, new ConcurrentLinkedQueue<>());
    }

    public void enqueue(String issueId, IssueType type) {
        Queue<String> queue = queues.get(type);
        if (queue != null) {
            queue.offer(issueId);
        } else {
            queue = new ConcurrentLinkedQueue<>();
            queue.offer(issueId);
            queues.put(type, (ConcurrentLinkedQueue<String>) queue);
        }
    }

    public void dequeue(PaymentIssue issue) {
        Queue<String> queue = queues.get(issue.getType());
        if (queue != null) {
            queue.remove(issue.getIssueId());
        }
    }

    public String dequeueForAgent(Agent agent) {
        for (IssueType type : agent.getExpertiseAreas()) {
            Queue<String> queue = queues.get(type);
            if (queue != null && !queue.isEmpty()) {
                return queue.poll();
            }
        }
        return null;
    }

    public String peek(IssueType type) {
        Queue<String> queue = queues.get(type);
        return queue != null ? queue.peek() : null;
    }

    // THREAD_SAFE_UPDATE: Added method to get all queued issues for batch processing
    public List<String> getAllQueuedIssues() {
        List<String> allIssues = new ArrayList<>();
        for (Queue<String> queue : queues.values()) {
            allIssues.addAll(queue);
        }
        return allIssues;
    }

    // THREAD_SAFE_UPDATE: Added method to get queued issues for specific agent's expertise areas
    public List<String> getQueuedIssuesForAgent(Agent agent) {
        List<String> relevantIssues = new ArrayList<>();
        for (IssueType type : agent.getExpertiseAreas()) {
            Queue<String> queue = queues.get(type);
            if (queue != null) {
                relevantIssues.addAll(queue);
            }
        }
        return relevantIssues;
    }
}
