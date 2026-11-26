# FinTrack Studio — Personal Finance & Cashflow Analytics (Java Swing + SOLID)

Aplikasi desktop manajemen keuangan pribadi berbasis **Java Swing** dan **Java2D** tanpa database (menggunakan *in-memory dummy data*) yang dirancang dengan arsitektur **SOLID Principles**.

## Fitur Utama
- **Dashboard Analitik**: 4 kartu KPI (Total Saldo, Pemasukan, Pengeluaran, Rasio Tabungan), **Grouped Bar Chart** arus kas 4 bulan terakhir, **Donut Chart** distribusi pengeluaran per kategori, daftar 5 transaksi terbaru, dan **Smart Financial Insights** otomatis.
- **Manajemen Transaksi (CRUD)**: Tambah, Edit, Hapus transaksi, pencarian *real-time*, filter berdasarkan Tipe & Kategori, serta **Ekspor Laporan ke CSV**.
- **Anggaran & Target Tabungan**: Progress bar anggaran bulanan per kategori (indikator hijau/kuning/merah), ubah batas anggaran, tambah target tabungan, dan setor dana tabungan.

## Penerapan Prinsip SOLID
1. **Single Responsibility Principle (SRP)**
   - `model/`: Entitas murni (`Transaction`, `Budget`, `SavingsGoal`, `Insight`).
   - `repository/`: Hanya menangani penyimpanan & pengambilan data (`InMemoryTransactionRepository`, `DummyDataSeeder`).
   - `service/`: Hanya menangani logika bisnis (`TransactionService`, `BudgetService`, `GoalService`, `AnalyticsService`).
   - `ui/`: Hanya menangani tampilan Swing (`DashboardPanel`, `TransactionsPanel`, `BudgetsGoalsPanel`, `DonutChartPanel`, `BarChartPanel`).
2. **Open/Closed Principle (OCP)**
   - `TransactionFilter` (`TypeFilter`, `CategoryFilter`, `SearchTextFilter`, `CompositeFilter`): Kriteria filter baru dapat ditambahkan tanpa mengubah `TransactionService`.
   - `FinancialInsightStrategy` (`SavingsRateInsightStrategy`, `TopExpenseCategoryStrategy`, `BudgetHealthInsightStrategy`): Aturan insight baru dapat ditambahkan tanpa mengubah `AnalyticsService`.
3. **Liskov Substitution Principle (LSP)**
   - `InMemoryRepository<T, ID>` mengimplementasikan `Repository<T, ID>` sehingga dapat diganti dengan implementasi database (mis. JDBC/SQLite) tanpa merusak service atau UI.
   - Seluruh panel halaman mewarisi `ViewPanel` dan dapat dipertukarkan secara seragam di `CardLayout`.
4. **Interface Segregation Principle (ISP)**
   - Repository dipecah menjadi `ReadableRepository` dan `WritableRepository`.
   - `Identifiable<ID>`, `TransactionObserver`, dan `ReportExporter` adalah kontrak kecil yang spesifik.
5. **Dependency Inversion Principle (DIP)**
   - UI dan Service bergantung pada abstraksi (`TransactionRepository`, `ReportExporter`, `FinancialInsightStrategy`), bukan kelas konkret. Seluruh dependensi dirakit di satu titik pada `AppContainer`.

## Cara Menjalankan
Jalankan langsung melalui file `run.bat`, atau via terminal:
```powershell
mkdir out
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Out-File -Encoding ascii sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out com.fintrack.Main
```
