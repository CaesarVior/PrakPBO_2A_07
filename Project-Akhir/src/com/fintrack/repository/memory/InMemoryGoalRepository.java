package com.fintrack.repository.memory;

import com.fintrack.model.SavingsGoal;
import com.fintrack.repository.GoalRepository;

public class InMemoryGoalRepository
        extends InMemoryRepository<SavingsGoal, String>
        implements GoalRepository {
}
