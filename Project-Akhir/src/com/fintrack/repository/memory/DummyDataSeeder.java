package com.fintrack.repository.memory;

import com.fintrack.model.Budget;
import com.fintrack.model.Category;
import com.fintrack.model.SavingsGoal;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.GoalRepository;
import com.fintrack.repository.TransactionRepository;

import java.time.LocalDate;

/**
 * SRP: Responsible solely for populating initial dummy data without database.
 */
public final class DummyDataSeeder {

    private DummyDataSeeder() {
    }

    public static void seed(TransactionRepository txRepo,
                            BudgetRepository budgetRepo,
                            GoalRepository goalRepo) {
        LocalDate now = LocalDate.now();
        LocalDate m1 = now.minusMonths(1);
        LocalDate m2 = now.minusMonths(2);
        LocalDate m3 = now.minusMonths(3);

        // Current month transactions
        txRepo.save(new Transaction("Gaji Bulanan", 9_500_000, TransactionType.INCOME, Category.SALARY, now.withDayOfMonth(1), "Gaji pokok & tunjangan"));
        txRepo.save(new Transaction("Proyek Web Freelance", 3_250_000, TransactionType.INCOME, Category.FREELANCE, now.withDayOfMonth(Math.min(10, now.getDayOfMonth())), "Landing page UMKM"));
        txRepo.save(new Transaction("Dividen Reksadana", 450_000, TransactionType.INCOME, Category.INVESTMENT, now.withDayOfMonth(Math.min(12, now.getDayOfMonth())), "Imbal hasil bulanan"));

        txRepo.save(new Transaction("Sewa Kos & Parkir", 2_100_000, TransactionType.EXPENSE, Category.HOUSING, now.withDayOfMonth(2), "Pembayaran rutin"));
        txRepo.save(new Transaction("Belanja Bulanan & Makan", 1_450_000, TransactionType.EXPENSE, Category.FOOD, now.withDayOfMonth(4), "Supermarket + makan siang"));
        txRepo.save(new Transaction("Listrik & Internet Fiber", 620_000, TransactionType.EXPENSE, Category.UTILITIES, now.withDayOfMonth(5), "Token PLN + Biznet"));
        txRepo.save(new Transaction("BBM & Servis Motor", 380_000, TransactionType.EXPENSE, Category.TRANSPORT, now.withDayOfMonth(7), "Pertamax + ganti oli"));
        txRepo.save(new Transaction("Kursus Java & Arsitektur", 490_000, TransactionType.EXPENSE, Category.EDUCATION, now.withDayOfMonth(9), "Referensi PBO & Clean Code"));
        txRepo.save(new Transaction("Nonton & Kopi Akhir Pekan", 275_000, TransactionType.EXPENSE, Category.ENTERTAINMENT, now.withDayOfMonth(Math.min(14, now.getDayOfMonth())), "Bersama teman kampus"));

        // Previous months (for Cashflow Bar Chart history)
        txRepo.save(new Transaction("Gaji Bulanan", 9_200_000, TransactionType.INCOME, Category.SALARY, m1.withDayOfMonth(1), "Gaji bulan lalu"));
        txRepo.save(new Transaction("Desain UI Aplikasi", 2_100_000, TransactionType.INCOME, Category.FREELANCE, m1.withDayOfMonth(15), "Side project"));
        txRepo.save(new Transaction("Sewa Kos", 2_100_000, TransactionType.EXPENSE, Category.HOUSING, m1.withDayOfMonth(2), "Rutin"));
        txRepo.save(new Transaction("Makan & Kafe", 1_850_000, TransactionType.EXPENSE, Category.FOOD, m1.withDayOfMonth(11), "Konsumsi"));
        txRepo.save(new Transaction("Transportasi", 520_000, TransactionType.EXPENSE, Category.TRANSPORT, m1.withDayOfMonth(18), "Ojek online & BBM"));
        txRepo.save(new Transaction("Tagihan Utilitas", 590_000, TransactionType.EXPENSE, Category.UTILITIES, m1.withDayOfMonth(20), "Listrik & air"));

        txRepo.save(new Transaction("Gaji Bulanan", 9_200_000, TransactionType.INCOME, Category.SALARY, m2.withDayOfMonth(1), "Gaji 2 bulan lalu"));
        txRepo.save(new Transaction("Sewa Kos", 2_100_000, TransactionType.EXPENSE, Category.HOUSING, m2.withDayOfMonth(2), "Rutin"));
        txRepo.save(new Transaction("Makan & Kebutuhan", 1_650_000, TransactionType.EXPENSE, Category.FOOD, m2.withDayOfMonth(12), "Konsumsi"));
        txRepo.save(new Transaction("Hiburan & Liburan", 1_100_000, TransactionType.EXPENSE, Category.ENTERTAINMENT, m2.withDayOfMonth(22), "Trip singkat"));

        txRepo.save(new Transaction("Gaji Bulanan", 8_800_000, TransactionType.INCOME, Category.SALARY, m3.withDayOfMonth(1), "Gaji 3 bulan lalu"));
        txRepo.save(new Transaction("Bonus Kinerja", 1_500_000, TransactionType.INCOME, Category.SALARY, m3.withDayOfMonth(16), "Bonus kuartal"));
        txRepo.save(new Transaction("Sewa Kos", 2_100_000, TransactionType.EXPENSE, Category.HOUSING, m3.withDayOfMonth(2), "Rutin"));
        txRepo.save(new Transaction("Makan & Belanja", 1_900_000, TransactionType.EXPENSE, Category.FOOD, m3.withDayOfMonth(14), "Konsumsi"));
        txRepo.save(new Transaction("Buku & Sertifikasi", 850_000, TransactionType.EXPENSE, Category.EDUCATION, m3.withDayOfMonth(19), "Ujian sertifikasi"));

        // Monthly Budgets
        budgetRepo.save(new Budget(Category.FOOD, 1_800_000));
        budgetRepo.save(new Budget(Category.HOUSING, 2_200_000));
        budgetRepo.save(new Budget(Category.TRANSPORT, 600_000));
        budgetRepo.save(new Budget(Category.UTILITIES, 700_000));
        budgetRepo.save(new Budget(Category.ENTERTAINMENT, 500_000));
        budgetRepo.save(new Budget(Category.EDUCATION, 600_000));

        // Savings Goals
        goalRepo.save(new SavingsGoal("Dana Darurat (6 Bulan)", 30_000_000, 18_500_000, now.plusMonths(8)));
        goalRepo.save(new SavingsGoal("Upgrade Laptop Kerja", 16_000_000, 12_200_000, now.plusMonths(3)));
        goalRepo.save(new SavingsGoal("Liburan Akhir Tahun", 8_000_000, 3_400_000, now.plusMonths(5)));
    }
}
