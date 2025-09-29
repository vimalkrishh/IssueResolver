# Issue Resolver System - UML Class Diagram with Relationship Explanations

## Class Diagram Structure

```plantuml
@startuml IssueResolver System Architecture

!theme blueprint
title Issue Resolver System - Class Relationships

' ===== DOMAIN LAYER =====
package "Domain Layer" {
    class Agent {
        - agentId: String
        - name: String
        - expertiseAreas: List<IssueType>
        - isAvailable: AtomicBoolean
        - currentAssignedIssueId: String
        - historyOfAssignedIssues: List<String>
        --
        + assignIssue(issueId: String): void
        + resolveIssue(issueId: String, resolution: String): void
        + hasExpertise(type: IssueType): boolean
        + isAvailable(): boolean
        + hasCurrentAssignment(): boolean
    }

    class PaymentIssue {
        - issueId: String
        - transactionId: String
        - type: IssueType
        - priority: IssuePriority
        - status: IssueStatus
        - customerEmail: String
        - assignedAgentId: String
        --
        + assignToAgent(agentId: String): void
        + resolve(resolution: String): void
        + updateStatus(status: IssueStatus): void
    }

    class Customer {
        - email: String
        - name: String
        - issueIds: List<String>
        --
        + addIssue(issueId: String): void
    }
}

' ===== REPOSITORY LAYER =====
package "Repository Layer (Data Access)" {
    class AgentRepository {
        - agents: ConcurrentHashMap<String, Agent>
        --
        + findAvailableByExpertise(type: IssueType): List<Agent>
        + save(agent: Agent): Agent
        + findById(id: String): Agent
    }

    class IssueRepository {
        - issues: ConcurrentHashMap<String, PaymentIssue>
        --
        + save(issue: PaymentIssue): PaymentIssue
        + findById(id: String): PaymentIssue
        + findByStatus(status: IssueStatus): List<PaymentIssue>
    }

    class CustomerRepository {
        - customers: ConcurrentHashMap<String, Customer>
        --
        + save(customer: Customer): Customer
        + findByEmail(email: String): Customer
    }
}

' ===== SERVICE LAYER =====
package "Service Layer (Business Logic)" {
    class IssueService {
        - issueRepo: IssueRepository
        - agentRepo: AgentRepository
        - customerRepo: CustomerRepository
        - coordinator: AssignmentCoordinator
        --
        + createIssue(...): String
        + addAgent(name: String, expertise: List<IssueType>): String
        + resolveIssue(issueId: String, resolution: String): boolean
    }

    class AssignmentCoordinator {
        - issueRepo: IssueRepository
        - agentRepo: AgentRepository
        - queueManager: WaitingQueueManager
        - strategy: AssignmentStrategy
        --
        + tryAssignIssue(issueId: String): boolean
        + onAgentFree(agentId: String): boolean
    }

    class WaitingQueueManager {
        - queues: ConcurrentHashMap<IssueType, ConcurrentLinkedQueue<String>>
        --
        + enqueue(issueId: String, type: IssueType): void
        + getAllQueuedIssues(): List<String>
        + getQueuedIssuesForAgent(agent: Agent): List<String>
    }
}

' ===== STRATEGY PATTERN =====
package "Strategy Pattern (Assignment Algorithms)" {
    interface AssignmentStrategy {
        + mapAgent(issues: List<PaymentIssue>, agents: List<Agent>): Map<String, String>
    }

    class FirstComeFirstServeStrategy {
        + mapAgent(issues: List<PaymentIssue>, agents: List<Agent>): Map<String, String>
    }

    class PriorityMappingStrategy {
        + mapAgent(issues: List<PaymentIssue>, agents: List<Agent>): Map<String, String>
    }
}

' ===== ENUMS =====
package "Enums (Value Objects)" {
    enum IssueType {
        PAYMENT_FAILURE
        REFUND_REQUEST
        ACCOUNT_ISSUE
        TECHNICAL_SUPPORT
        BILLING_INQUIRY
    }

    enum IssuePriority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    enum IssueStatus {
        OPEN, IN_PROGRESS, RESOLVED, CLOSED
    }
}

' ===== RELATIONSHIP DEFINITIONS =====

' 1. COMPOSITION RELATIONSHIPS (Strong ownership)
IssueService *-- IssueRepository : "owns and manages"
IssueService *-- AgentRepository : "owns and manages"
IssueService *-- CustomerRepository : "owns and manages"
IssueService *-- AssignmentCoordinator : "owns and manages"

AssignmentCoordinator *-- WaitingQueueManager : "owns and manages"

' 2. AGGREGATION RELATIONSHIPS (Weak ownership)
AssignmentCoordinator o-- IssueRepository : "uses for data access"
AssignmentCoordinator o-- AgentRepository : "uses for data access"
AssignmentCoordinator o-- AssignmentStrategy : "uses strategy instance"

' 3. ASSOCIATION RELATIONSHIPS (Usage)
AgentRepository --> Agent : "stores and retrieves"
IssueRepository --> PaymentIssue : "stores and retrieves"
CustomerRepository --> Customer : "stores and retrieves"

' 4. DEPENDENCY RELATIONSHIPS (Method parameters/return types)
WaitingQueueManager ..> Agent : "uses in method parameters"
AssignmentStrategy ..> PaymentIssue : "uses in method parameters"
AssignmentStrategy ..> Agent : "uses in method parameters"

' 5. INHERITANCE RELATIONSHIPS
FirstComeFirstServeStrategy --|> AssignmentStrategy : "implements"
PriorityMappingStrategy --|> AssignmentStrategy : "implements"

' 6. DOMAIN MODEL RELATIONSHIPS
Agent ||--o{ IssueType : "has expertise in multiple types"
PaymentIssue ||--|| IssueType : "belongs to exactly one type"
PaymentIssue ||--|| IssuePriority : "has exactly one priority"
PaymentIssue ||--|| IssueStatus : "has exactly one status"

Customer ||--o{ PaymentIssue : "can create multiple issues"
Agent ||--o| PaymentIssue : "can be assigned to at most one issue (CONSTRAINT)"

@enduml
```

## Detailed Relationship Explanations

### 1. **Composition Relationships (Strong Ownership - Diamond Arrow)**
- **IssueService ⬥→ Repositories**: IssueService owns and controls the lifecycle of all repository instances
- **IssueService ⬥→ AssignmentCoordinator**: IssueService creates and manages the AssignmentCoordinator
- **AssignmentCoordinator ⬥→ WaitingQueueManager**: AssignmentCoordinator owns the queue manager

**Meaning**: If the owner is destroyed, the owned objects are also destroyed.

### 2. **Aggregation Relationships (Weak Ownership - Empty Diamond)**
- **AssignmentCoordinator ◇→ Repositories**: Uses repository instances but doesn't own them
- **AssignmentCoordinator ◇→ AssignmentStrategy**: Uses strategy instance but strategy can exist independently

**Meaning**: The owned objects can exist independently of the owner.

### 3. **Association Relationships (Simple Arrow)**
- **Repository → Domain Objects**: Repositories store and manage domain objects
- **Agent ←→ PaymentIssue**: Bidirectional relationship for assignment tracking

**Meaning**: Objects know about each other and can interact.

### 4. **Dependency Relationships (Dashed Arrow)**
- **Services ..> Domain Objects**: Services use domain objects as method parameters
- **Strategy ..> Domain Objects**: Strategy algorithms operate on domain objects

**Meaning**: One class uses another as a method parameter or return type.

### 5. **Inheritance Relationships (Triangle Arrow)**
- **Concrete Strategies ↗ AssignmentStrategy**: Implementation of strategy pattern
- **Enums**: Value objects used throughout the system

**Meaning**: "Is-a" relationship - concrete strategies are types of assignment strategies.

### 6. **Domain Model Relationships**

#### **Agent ←→ PaymentIssue (0..1 to 1)**
- **Constraint**: Each agent can be assigned to **at most one issue** (Single Assignment Constraint)
- **Implementation**: Agent.currentAssignedIssueId field
- **Thread Safety**: AtomicBoolean for isAvailable field

#### **Customer → PaymentIssue (1 to many)**
- **Meaning**: One customer can create multiple issues
- **Implementation**: Customer maintains list of issue IDs

#### **PaymentIssue → IssueType/Priority/Status (many to 1)**
- **Meaning**: Each issue has exactly one type, priority, and status
- **Implementation**: Enum fields in PaymentIssue class

## Key Design Patterns Used

### 1. **Repository Pattern**
- Abstracts data access logic
- Provides consistent interface for data operations
- Thread-safe implementation using ConcurrentHashMap

### 2. **Strategy Pattern**
- Different assignment algorithms (FCFS, Priority-based)
- Allows runtime switching of assignment strategies
- Enables batch processing of issues and agents

### 3. **Facade Pattern**
- IssueService provides simplified interface to complex subsystem
- Hides complexity of coordination between repositories and assignment logic

### 4. **Observer Pattern (Implicit)**
- When agents become free, system automatically checks for queued work
- Trigger: resolveIssue() → onAgentFree() → assignment check

## Thread Safety Implementation

### **Concurrent Data Structures Used:**
- `ConcurrentHashMap` in all repositories
- `ConcurrentLinkedQueue` in WaitingQueueManager
- `AtomicBoolean` in Agent class

### **Thread-Safe Operations:**
- Agent assignment: `compareAndSet(true, false)`
- Agent availability: `compareAndSet(false, true)`
- Queue operations: Thread-safe add/remove
- Batch processing: Atomic assignment decisions

## System Flow

1. **Issue Creation**: Customer → IssueService → Repository → AssignmentCoordinator
2. **Agent Addition**: IssueService → Repository → onAgentFree() → Assignment Check
3. **Assignment Process**: Get all queued issues → Strategy decides → Atomic assignment
4. **Issue Resolution**: Agent resolves → Update status → onAgentFree() → Check queue

This design ensures thread safety while maintaining the single assignment constraint and enabling optimal batch processing of issues.
