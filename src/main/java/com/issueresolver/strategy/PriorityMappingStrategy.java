package com.issueresolver.strategy;

import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.domain.Agent;
import com.issueresolver.enums.IssuePriority;
import java.util.*;

public class PriorityMappingStrategy implements AssignmentStrategy {
    
    @Override
    public Map<PaymentIssue, Agent> mapAgent(List<PaymentIssue> issues, List<Agent> agents) {
        Map<PaymentIssue, Agent> assignments = new HashMap<>();
    
        issues.sort((issue1, issue2) -> {
            int priority1 = getPriorityValue(issue1.getPriority());
            int priority2 = getPriorityValue(issue2.getPriority());
            return Integer.compare(priority2, priority1); 
        });
        
        for (PaymentIssue issue : issues) {

            List<Agent> availableAgents = agents.stream()
                    .filter(agent -> agent.isAvailable() && agent.hasExpertise(issue.getType()))
                    .collect(ArrayList::new, (list, agent) -> list.add(agent), ArrayList::addAll);
            
            if (!availableAgents.isEmpty()) {
                Agent selectedAgent = availableAgents.get(0);
                assignments.put(issue, selectedAgent);
            }
        }
        
        return assignments;
    }
    
    private int getPriorityValue(IssuePriority priority) {
        switch (priority) {
            case HIGH: return 3;
            case MEDIUM: return 2;
            case LOW: return 1;
            default: return 0;
        }
    }
}
