package com.issueresolver.repository;

import com.issueresolver.domain.Customer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap; // THREAD_SAFE_UPDATE: Added for thread safety

public class CustomerRepository {
    // THREAD_SAFE_UPDATE: Changed from HashMap to ConcurrentHashMap for thread safety
    private Map<String, Customer> customers;

    public CustomerRepository() {
        // THREAD_SAFE_UPDATE: Using ConcurrentHashMap instead of HashMap
        this.customers = new ConcurrentHashMap<>();
    }

    public Customer save(Customer customer) {
        customers.put(customer.getEmail(), customer);
        return customer;
    }

    public Customer findByEmail(String email) {
        return customers.get(email);
    }

    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }
}
