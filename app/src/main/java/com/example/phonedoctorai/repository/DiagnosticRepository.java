package com.example.phonedoctorai.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.phonedoctorai.database.AppDatabase;
import com.example.phonedoctorai.database.dao.DiagnosticDao;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import java.util.List;

public class DiagnosticRepository {

    private final DiagnosticDao diagnosticDao;
    private final LiveData<List<DiagnosticReport>> allReports;

    public DiagnosticRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        diagnosticDao = db.diagnosticDao();
        allReports = diagnosticDao.getAllReports();
    }

    public LiveData<List<DiagnosticReport>> getAllReports() {
        return allReports;
    }

    public LiveData<DiagnosticReport> getLatestReport() {
        return diagnosticDao.getLatestReport();
    }

    public void insert(DiagnosticReport report) {
        AppDatabase.databaseWriteExecutor.execute(() -> diagnosticDao.insertReport(report));
    }

    public void deleteAllReports() {
        AppDatabase.databaseWriteExecutor.execute(diagnosticDao::deleteAllReports);
    }

    public void delete(DiagnosticReport report) {
        AppDatabase.databaseWriteExecutor.execute(() -> diagnosticDao.deleteReport(report));
    }

    public void update(DiagnosticReport report) {
        AppDatabase.databaseWriteExecutor.execute(() -> diagnosticDao.updateReport(report));
    }

    public List<DiagnosticReport> getAllReportsSync() {
        return diagnosticDao.getAllReportsSync();
    }
}
