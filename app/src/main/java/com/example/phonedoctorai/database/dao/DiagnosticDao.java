package com.example.phonedoctorai.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.phonedoctorai.database.entity.DiagnosticReport;

import java.util.List;

@Dao
public interface DiagnosticDao {
    @Insert
    void insertReport(DiagnosticReport report);

    @Query("SELECT * FROM diagnostic_reports ORDER BY timestamp DESC")
    LiveData<List<DiagnosticReport>> getAllReports();

    @Query("SELECT * FROM diagnostic_reports ORDER BY timestamp DESC LIMIT 1")
    LiveData<DiagnosticReport> getLatestReport();

    @Query("DELETE FROM diagnostic_reports")
    void deleteAllReports();

    @androidx.room.Delete
    void deleteReport(DiagnosticReport report);

    @androidx.room.Update
    void updateReport(DiagnosticReport report);

    @Query("SELECT * FROM diagnostic_reports ORDER BY timestamp DESC")
    List<DiagnosticReport> getAllReportsSync();
}

