package com.issueresolver.service;

import com.issueresolver.domain.Agent;
import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.repository.IssueRepository;
import com.issueresolver.repository.AgentRepository;
import com.issueresolver.strategy.AssignmentStrategy;
import com.issueresolver.enums.IssueStatus;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.ArrayList;

public class AssignmentCoordinator {
    private IssueRepository issueRepo;
    private AgentRepository agentRepo;
    private WaitingQueueManager queueManager;
    private AssignmentStrategy strategy;

    public AssignmentCoordinator(IssueRepository issueRepo, AgentRepository agentRepo, 
                               WaitingQueueManager queueManager, AssignmentStrategy strategy) {
        this.issueRepo = issueRepo;
        this.agentRepo = agentRepo;
        this.queueManager = queueManager;
        this.strategy = strategy;
    }

    public boolean tryAssignIssue(String issueId) {
        PaymentIssue issue = issueRepo.findById(issueId);
        if (issue == null || issue.getStatus() == IssueStatus.IN_PROGRESS || issue.getStatus() == IssueStatus.RESOLVED ) {
            return false;
        }

        List<Agent> availableAgents = agentRepo.findAvailableAgents();
        
        queueManager.enqueue(issueId, issue.getType());

        try {
            issue.updateStatus(IssueStatus.WAITING);
        } catch (Exception e) {
            return false;
        }
        issueRepo.save(issue);
        if (availableAgents.isEmpty()) {
            return false;
        }


        List<String> queuedIssueIds = queueManager.getAllQueuedIssues();
        List<PaymentIssue> issuesToAssign = new ArrayList<>();
        
        for (String queuedId : queuedIssueIds) {
            PaymentIssue queuedIssue = issueRepo.findById(queuedId);
            if (queuedIssue != null && (queuedIssue.getStatus() == IssueStatus.WAITING)) {
                issuesToAssign.add(queuedIssue);
            }
        }
        
        Map<PaymentIssue, Agent> assignments = strategy.mapAgent(issuesToAssign, availableAgents);
        
        for (Map.Entry<PaymentIssue, Agent> entry : assignments.entrySet()) {
            PaymentIssue currIssue = entry.getKey();
            Agent currAgent = entry.getValue();
            assignHelper(currIssue, currAgent);
            
        }

        return issue.getStatus() == IssueStatus.IN_PROGRESS;
    }

    private void assignHelper(PaymentIssue issue, Agent agent) {
            
            try {
                agent.assignIssue(issue.getIssueId());
            } catch (Exception e) {
                return; // Agent is no longer available, skip assignment
            }
            
            try {
                issue.assignToAgent(agent.getAgentId());
            } catch (Exception e) {
                // Rollback agent assignment if issue assignment fails
                // Free up the agent
                agent.unassignIssue();
                return;
            }

            queueManager.dequeue(issue);
            issueRepo.save(issue);
            agentRepo.save(agent);
    }

    public void onAgentFree(String agentId) {
        Agent agent = agentRepo.findById(agentId);
        if (agent == null) return;

        List<PaymentIssue> waitingIssues = new ArrayList<>();

        for (String queuedId : queueManager.getQueuedIssuesForAgent(agent)) {
            PaymentIssue queuedIssue = issueRepo.findById(queuedId);
            if (queuedIssue != null) {                             // check if the issue is deleted 
                waitingIssues.add(queuedIssue);
            }
        }

        List<Agent> singleAgentList = Arrays.asList(agent);
        Map<PaymentIssue, Agent> assignments = strategy.mapAgent(waitingIssues, singleAgentList);

        if (assignments.isEmpty()) return;  

        // THREAD_SAFE_UPDATE: Process only one assignment per agent (single assignment constraint)
        PaymentIssue selectedIssue = assignments.keySet().iterator().next();
        
        assignHelper(selectedIssue, agent);
    }
}
