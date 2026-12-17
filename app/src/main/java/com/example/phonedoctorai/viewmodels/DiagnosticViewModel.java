package com.example.phonedoctorai.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.repository.DiagnosticRepository;
import com.example.phonedoctorai.models.DeviceMetrics;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import android.content.Context;
import java.util.List;

public class DiagnosticViewModel extends AndroidViewModel {

    private final DiagnosticRepository repository;
    private final LiveData<List<DiagnosticReport>> allReports;

    public DiagnosticViewModel(@NonNull Application application) {
        super(application);
        repository = new DiagnosticRepository(application);
        allReports = repository.getAllReports();
    }

    public LiveData<List<DiagnosticReport>> getAllReports() {
        return allReports;
    }

    public LiveData<DiagnosticReport> getLatestReport() {
        return repository.getLatestReport();
    }

    public void insert(DiagnosticReport report) {
        repository.insert(report);
    }

    public void deleteAllReports() {
        repository.deleteAllReports();
    }

    public void delete(DiagnosticReport report) {
        repository.delete(report);
    }

    public void update(DiagnosticReport report) {
        repository.update(report);
    }

    public int calculateSmartHealthScore(DeviceMetrics metrics) {
        return DiagnosticUtils.calculateHealthScore(getApplication(), metrics);
    }

    public String getHealthStatusFromScore(int score) {
        return DiagnosticUtils.getHealthGrade(getApplication(), score);
    }
}
