package com.issueresolver.domain;

import com.issueresolver.enums.IssueType;
import com.issueresolver.enums.IssuePriority;
import com.issueresolver.enums.IssueStatus;
import java.util.Date;
import java.util.UUID;

public class PaymentIssue {
    private String issueId;
    private String transactionId;
    private IssueType type;
    private IssuePriority priority;
    private volatile IssueStatus status;
    private String subject;
    private String description;
    private String customerEmail;
    private volatile String assignedAgentId;
    private Date createdAt;
    private String resolution;

    public PaymentIssue(String transactionId, IssueType type, IssuePriority priority, 
                       String subject, String description, String customerEmail) {
        this.issueId = UUID.randomUUID().toString();
        this.transactionId = transactionId;
        this.type = type;
        this.priority = priority;
        this.status = IssueStatus.OPEN;
        this.subject = subject;
        this.description = description;
        this.customerEmail = customerEmail;
        this.createdAt = new Date();
    }

    public synchronized void updateStatus(IssueStatus status) throws Exception {
        validateStatusTransition(this.status, status);
        this.status = status;
    }

    private void validateStatusTransition(IssueStatus from, IssueStatus to) throws Exception {
        if (from == to) return; // Same status is always OK
        
        switch (from) {
            case OPEN:
                if (to != IssueStatus.IN_PROGRESS && to != IssueStatus.WAITING) {
                    throw new Exception(
                        "Open issues can only transition to IN_PROGRESS or WAITING");
                }
                break;
                
            case WAITING:
                if (to != IssueStatus.IN_PROGRESS && to != IssueStatus.OPEN) {
                    throw new Exception(
                        "Waiting issues can only transition to IN_PROGRESS or back to OPEN");
                }
                break;
                
            case IN_PROGRESS:
                if (to != IssueStatus.RESOLVED) {
                    throw new Exception(
                        "In-progress issues can only be RESOLVED. Current: " + to);
                }
                break;
                
            case RESOLVED:
                throw new Exception(
                    "Resolved issues are final and cannot be changed. " +
                    "Create a new issue if additional work is needed.");
                
            default:
                throw new IllegalStateException("Unknown status: " + from);
        }
    }

    public synchronized void resolve(String resolution) throws Exception {
        this.updateStatus(IssueStatus.RESOLVED);
        this.setResolution(resolution);
        this.resolution = resolution;
    }

    public synchronized void assignToAgent(String agentId) throws Exception {
        this.assignedAgentId = agentId; 
        if (this.status == IssueStatus.OPEN || this.status == IssueStatus.WAITING)
            updateStatus(IssueStatus.IN_PROGRESS);
        else {
            throw new Exception("Issue cannot be assigned in its current state: " + this.status);   
        }
            
    }


    public String getIssueId() { return issueId; }
    public String getTransactionId() { return transactionId; }
    public IssueType getType() { return type; }
    public IssuePriority getPriority() { return priority; }
    public IssueStatus getStatus() { return status; }
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public String getCustomerEmail() { return customerEmail; }
    public String getAssignedAgentId() { return assignedAgentId; }
    public Date getCreatedAt() { return createdAt; }
    public String getResolution() { return resolution; }

    public void setIssueId(String issueId) { this.issueId = issueId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public void setType(IssueType type) { this.type = type; }
    public void setPriority(IssuePriority priority) { this.priority = priority; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setDescription(String description) { this.description = description; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public void setAssignedAgentId(String assignedAgentId) { this.assignedAgentId = assignedAgentId; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setResolution(String resolution) { this.resolution = resolution; }
}
