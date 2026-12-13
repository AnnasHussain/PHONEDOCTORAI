package com.example.phonedoctorai.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.databinding.ItemDiagnosticReportBinding;
import com.example.phonedoctorai.utils.DiagnosticUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private List<DiagnosticReport> reports = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

    public void setReports(List<DiagnosticReport> reports) {
        this.reports = reports;
        notifyDataSetChanged();
    }

    public DiagnosticReport getReportAt(int position) {
        return reports.get(position);
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDiagnosticReportBinding binding = ItemDiagnosticReportBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReportViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        DiagnosticReport report = reports.get(position);
        holder.binding.tvTimestamp.setText(dateFormat.format(new Date(report.getTimestamp())));
        holder.binding.tvHealthStatus.setText(report.getHealthStatus());
        
        String batteryText = holder.itemView.getContext().getString(com.example.phonedoctorai.R.string.diag_result_battery) + ": " + 
                report.getBatteryLevel() + "% (" + report.getBatteryStatus() + ")";
        holder.binding.tvBattery.setText(batteryText);
        
        String storageText = holder.itemView.getContext().getString(com.example.phonedoctorai.R.string.storage_label_available) + ": " + 
                DiagnosticUtils.formatSize(report.getAvailableStorage());
        holder.binding.tvStorage.setText(storageText);
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        final ItemDiagnosticReportBinding binding;
        ReportViewHolder(ItemDiagnosticReportBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
