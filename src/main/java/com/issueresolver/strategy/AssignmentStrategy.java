package com.issueresolver.strategy;

import com.issueresolver.domain.PaymentIssue;
import com.issueresolver.domain.Agent;
import java.util.List;
import java.util.Map;

public interface AssignmentStrategy {
    Map<PaymentIssue, Agent> mapAgent(List<PaymentIssue> issues, List<Agent> agents);
}
