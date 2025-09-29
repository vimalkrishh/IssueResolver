package com.issueresolver.strategy;

import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.domain.Agent;
import java.util.*;

public class FirstComeFirstServeStrategy implements AssignmentStrategy {
    
    @Override
    public Map<PaymentIssue, Agent> mapAgent(List<PaymentIssue> issues, List<Agent> agents) {
        Map<PaymentIssue, Agent> assignments = new HashMap<>();
        
        // Sort issues by creation date (first come first serve)
        issues.sort(Comparator.comparing(PaymentIssue::getCreatedAt));
        
        for (PaymentIssue issue : issues) {
            // Find available agents with expertise for this issue type
            List<Agent> availableAgents = agents.stream()
                    .filter(agent -> agent.isAvailable() && agent.hasExpertise(issue.getType()))
                    .collect(ArrayList::new, (list, agent) -> list.add(agent), ArrayList::addAll);
            
            if (!availableAgents.isEmpty()) {
                // Simple assignment - pick first available
                Agent selectedAgent = availableAgents.get(0);
                assignments.put(issue, selectedAgent);
            }
        }
        
        return assignments;
    }
}
