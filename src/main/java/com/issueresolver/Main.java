package com.issueresolver;

import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.repository.IssueRepository;
import com.issueresolver.repository.AgentRepository;
import com.issueresolver.repository.CustomerRepository;
import com.issueresolver.service.WaitingQueueManager;
import com.issueresolver.service.AssignmentCoordinator;

import com.issueresolver.service.IssueService;
import com.issueresolver.strategy.FirstComeFirstServeStrategy;
import com.issueresolver.enums.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Issue Resolution System Demo ===");
        
        IssueRepository issueRepo = new IssueRepository();
        AgentRepository agentRepo = new AgentRepository();
        CustomerRepository customerRepo = new CustomerRepository();
        
        WaitingQueueManager queueManager = new WaitingQueueManager();
        FirstComeFirstServeStrategy strategy = new FirstComeFirstServeStrategy();
        
        AssignmentCoordinator coordinator = new AssignmentCoordinator(
            issueRepo, agentRepo, queueManager, strategy
        );
        
        IssueService issueService = new IssueService(
            issueRepo, agentRepo, customerRepo, coordinator
        );
        
        System.out.println("\n1. Adding agents");
        String agent1Id = issueService.addAgent("Vimal", Arrays.asList(IssueType.PAYMENT, IssueType.INSURANCE));
        String agent2Id = issueService.addAgent("Nithya", Arrays.asList(IssueType.GOLD, IssueType.MUTUAL_FUND));
        String agent3Id = issueService.addAgent("Vishal", Arrays.asList(IssueType.PAYMENT));
        
        System.out.println("Added 3 agents");
        
        System.out.println("\n2. Creating issues");
        String issue1Id = issueService.createIssue("TXN001", IssueType.PAYMENT, IssuePriority.HIGH, 
            "Payment Failed", "Credit card payment failed", "customer1@email.com");
        String issue2Id = issueService.createIssue("TXN002", IssueType.GOLD, IssuePriority.MEDIUM, 
            "Gold Purchase Issue", "Unable to buy gold", "customer2@email.com");
        String issue3Id = issueService.createIssue("TXN003", IssueType.PAYMENT, IssuePriority.LOW, 
            "Refund Request", "Need refund for failed transaction", "customer3@email.com");
        
        System.out.println("Created 3 issues");
        
        System.out.println("\n3. Checking issue assignments");
        List<PaymentIssue> allIssues = issueService.getIssues(null);
        for (PaymentIssue issue : allIssues) {
            System.out.println("Issue " + issue.getIssueId() + " - Status: " + issue.getStatus() + 
                " - Agent: " + (issue.getAssignedAgentId() != null ? issue.getAssignedAgentId() : "Unassigned"));
        }
        
        System.out.println("\n4. Checking agent work history");
        Map<String, List<String>> workHistory = issueService.viewAgentsWorkHistory();
        for (Map.Entry<String, List<String>> entry : workHistory.entrySet()) {
            System.out.println("Agent " + entry.getKey() + " assigned issues: " + entry.getValue().size());
        }
        
        System.out.println("\n5. Resolving an issue");
        boolean resolved;
        try {
            resolved = issueService.resolveIssue(issue1Id, "Payment processed successfully after retry");
            System.out.println("Issue resolution result: " + resolved);
        } catch (Exception e) {
            System.out.println("Error resolving issue: " + e.getMessage());
        }

        
        System.out.println("\n6. Final status check");
        allIssues = issueService.getIssues(null);
        for (PaymentIssue issue : allIssues) {
            System.out.println("Issue " + issue.getIssueId() + " - Status: " + issue.getStatus() + 
                " - Resolution: " + (issue.getResolution() != null ? issue.getResolution() : "None"));
        }
        
        System.out.println("\n=== Demo Complete ===");
    }
}
