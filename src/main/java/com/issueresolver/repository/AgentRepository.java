package com.issueresolver.repository;

import com.issueresolver.domain.Agent;
import com.issueresolver.enums.IssueType;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap; // THREAD_SAFE_UPDATE: Added for thread safety
import java.util.stream.Collectors;

public class AgentRepository {
    // THREAD_SAFE_UPDATE: Changed from HashMap to ConcurrentHashMap for thread safety
    private Map<String, Agent> agents;

    public AgentRepository() {
        // THREAD_SAFE_UPDATE: Using ConcurrentHashMap instead of HashMap
        this.agents = new ConcurrentHashMap<>();
    }

    public Agent save(Agent agent) {
        agents.put(agent.getAgentId(), agent);
        return agent;
    }

    public Agent findById(String id) {
        return agents.get(id);
    }

    public List<Agent> findByExpertise(IssueType type) {
        return agents.values().stream()
                .filter(agent -> agent.hasExpertise(type))
                .collect(Collectors.toList());
    }

    public List<Agent> findAll() {
        return new ArrayList<>(agents.values());
    }

    public List<Agent> findAvailableAgents(){
        return agents.values().stream()
                .filter(agent -> agent.isAvailable())
                .collect(Collectors.toList());
    }
}
