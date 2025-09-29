package com.issueresolver.service;

import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.domain.Agent;
import com.issueresolver.domain.Customer;
import com.issueresolver.repository.IssueRepository;
import com.issueresolver.repository.AgentRepository;
import com.issueresolver.repository.CustomerRepository;
import com.issueresolver.enums.IssueType;
import com.issueresolver.enums.IssuePriority;
import com.issueresolver.enums.IssueStatus;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class IssueService {
    private IssueRepository issueRepo;
    private AgentRepository agentRepo;
    private CustomerRepository customerRepo;
    private AssignmentCoordinator coordinator;

    public IssueService(IssueRepository issueRepo, AgentRepository agentRepo, 
                       CustomerRepository customerRepo, AssignmentCoordinator coordinator) {
        this.issueRepo = issueRepo;
        this.agentRepo = agentRepo;
        this.customerRepo = customerRepo;
        this.coordinator = coordinator;
    }

    public String createIssue(String transactionId, IssueType type, IssuePriority priority,
                             String subject, String description, String email) {
        PaymentIssue issue = new PaymentIssue(transactionId, type, priority, subject, description, email);
        issueRepo.save(issue);

        Customer customer = customerRepo.findByEmail(email);
        if (customer == null) {
            customer = new Customer(email, "Customer " + email);
            customerRepo.save(customer);
        }
        customer.addIssue(issue.getIssueId());
        customerRepo.save(customer);

        coordinator.tryAssignIssue(issue.getIssueId());

        return issue.getIssueId();
    }

    public String addAgent(String name, List<IssueType> expertise) {
        Agent agent = new Agent(name, expertise);
        agentRepo.save(agent);
        
        // THREAD_SAFE_UPDATE: Trigger assignment check when new agent is added
        coordinator.onAgentFree(agent.getAgentId());
        
        return agent.getAgentId();
    }

    public boolean assignIssue(String issueId) {
        return coordinator.tryAssignIssue(issueId);
    }

    public List<PaymentIssue> getIssues(Map<String, String> filters) {
        if (filters == null || filters.isEmpty()) {
            return issueRepo.findAll();
        }

        String email = filters.get("email");
        if (email != null) {
            return issueRepo.findByEmail(email);
        }

        String statusStr = filters.get("status");
        if (statusStr != null) {
            try {
                IssueStatus status = IssueStatus.valueOf(statusStr.toUpperCase());
                return issueRepo.findByStatus(status);
            } catch (IllegalArgumentException e) {
            }
        }

        return issueRepo.findAll();
    }

    public boolean updateIssue(String issueId, IssueStatus status, String resolution) throws Exception {
        if (status == IssueStatus.RESOLVED) {
            resolveIssue(issueId, resolution);
            return true;
        }
        PaymentIssue issue = issueRepo.findById(issueId);
        if (issue == null) {
            return false;
        }

        issue.updateStatus(status);
        issueRepo.save(issue);

        return true;
    }

    public boolean resolveIssue(String issueId, String resolution) throws Exception {
        PaymentIssue issue = issueRepo.findById(issueId);
        if (issue == null) {
            return false;
        }

        String agentId = issue.getAssignedAgentId();

        if (agentId != null) {
            Agent agent = agentRepo.findById(agentId);
            if (agent != null) {
                issue.resolve(resolution);
                issueRepo.save(issue);
                agent.resolveIssue(issueId, resolution);
                agentRepo.save(agent);
                
                coordinator.onAgentFree(agentId);
                return true;
            }
        }

        return false;
    }

    public Map<String, List<String>> viewAgentsWorkHistory() {
        Map<String, List<String>> workHistory = new HashMap<>();
        List<Agent> agents = agentRepo.findAll();
        
        for (Agent agent : agents) {
            workHistory.put(agent.getAgentId(), agent.getAssignedIssueIds());
        }
        
        return workHistory;
    }
}
