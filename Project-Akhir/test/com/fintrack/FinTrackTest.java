package com.fintrack;

import com.fintrack.config.AppContainer;
import com.fintrack.model.Category;
import com.fintrack.model.Insight;
import com.fintrack.model.SavingsGoal;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.service.AnalyticsService;
import com.fintrack.service.BudgetService;
import com.fintrack.service.GoalService;
import com.fintrack.service.TransactionService;
import com.fintrack.service.filter.CategoryFilter;
import com.fintrack.service.filter.CompositeFilter;
import com.fintrack.service.filter.SearchTextFilter;
import com.fintrack.service.filter.TypeFilter;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class FinTrackTest {
    public static void main(String[] args) throws Exception {
        AppContainer container = new AppContainer();
        TransactionService txService = container.getTransactionService();
        AnalyticsService analytics = container.getAnalyticsService();
        BudgetService budgetService = container.getBudgetService();
        GoalService goalService = container.getGoalService();

        // 1. Dummy data seeded
        List<Transaction> all = txService.getAll();
        assertTrue(!all.isEmpty(), "Dummy transactions should be seeded");

        // 2. Observer & CRUD test
        AtomicBoolean notified = new AtomicBoolean(false);
        txService.addObserver(() -> notified.set(true));

        Transaction added = txService.save(new Transaction(
                "Tes Proyek", 500_000, TransactionType.INCOME,
                Category.FREELANCE, LocalDate.now(), "Unit test"));
        assertTrue(notified.get(), "Observer must be notified on save");
        assertTrue(txService.getAll().size() == all.size() + 1, "Transaction count should increase");

        // 3. CompositeFilter (OCP) test
        CompositeFilter filter = new CompositeFilter()
                .add(new TypeFilter(TransactionType.INCOME))
                .add(new CategoryFilter(Category.FREELANCE))
                .add(new SearchTextFilter("Tes Proyek"));
        List<Transaction> filtered = txService.search(filter);
        assertTrue(filtered.size() == 1 && filtered.get(0).getId().equals(added.getId()), "CompositeFilter should match exact transaction");

        // Delete cleanup
        assertTrue(txService.delete(added.getId()), "Delete should return true");
        assertTrue(txService.getAll().size() == all.size(), "Transaction count should return to original");

        // 4. Analytics & Strategy Insights test
        YearMonth now = YearMonth.now();
        assertTrue(analytics.getMonthlyIncome(now) > 0, "Monthly income should be positive");
        assertTrue(analytics.getMonthlyExpense(now) > 0, "Monthly expense should be positive");
        List<Insight> insights = analytics.generateInsights(now);
        assertTrue(insights.size() == 3, "All 3 insight strategies should produce insights");

        // 5. Budget & Goal test
        budgetService.updateLimit(Category.FOOD, 2_500_000);
        boolean updated = budgetService.getAllBudgets().stream()
                .anyMatch(b -> b.getCategory() == Category.FOOD && b.getMonthlyLimit() == 2_500_000);
        assertTrue(updated, "Budget limit should update");

        SavingsGoal firstGoal = goalService.getAllGoals().get(0);
        double before = firstGoal.getCurrentAmount();
        goalService.deposit(firstGoal.getId(), 250_000);
        assertTrue(firstGoal.getCurrentAmount() == before + 250_000, "Goal deposit should increase current amount");

        // 6. CSV Export test
        File tempCsv = Files.createTempFile("fintrack-test", ".csv").toFile();
        tempCsv.deleteOnExit();
        container.getReportExporter().export(txService.getAll(), tempCsv);
        assertTrue(tempCsv.length() > 0, "Exported CSV must not be empty");

        System.out.println("ALL TESTS PASSED (" + txService.getAll().size() + " dummy transactions verified).");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }
}
