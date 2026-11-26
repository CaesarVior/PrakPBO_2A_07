package com.fintrack.service;

import com.fintrack.model.SavingsGoal;
import com.fintrack.repository.GoalRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * SRP + DIP: Manages personal savings goals and deposits.
 */
public class GoalService {
    private final GoalRepository goalRepository;
    private final List<TransactionObserver> observers = new ArrayList<>();

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    public void addObserver(TransactionObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (TransactionObserver observer : observers) {
            observer.onDataChanged();
        }
    }

    public List<SavingsGoal> getAllGoals() {
        return goalRepository.findAll();
    }

    public void saveGoal(SavingsGoal goal) {
        goalRepository.save(goal);
        notifyObservers();
    }

    public void deposit(String goalId, double amount) {
        goalRepository.findById(goalId).ifPresent(goal -> {
            goal.addDeposit(amount);
            goalRepository.save(goal);
            notifyObservers();
        });
    }
}
