package com.fintrack.repository.memory;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.repository.BudgetRepository;

public class InMemoryBudgetRepository
        extends InMemoryRepository<Budget, Category>
        implements BudgetRepository {
}
