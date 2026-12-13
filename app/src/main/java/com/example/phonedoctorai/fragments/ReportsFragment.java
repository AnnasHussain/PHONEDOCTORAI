package com.example.phonedoctorai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.adapters.ReportAdapter;
import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.example.phonedoctorai.databinding.FragmentReportsBinding;
import com.example.phonedoctorai.viewmodels.DiagnosticViewModel;
import com.google.android.material.snackbar.Snackbar;

public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.startAnimation(android.view.animation.AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_up));
        
        DiagnosticViewModel viewModel = new ViewModelProvider(this).get(DiagnosticViewModel.class);
        ReportAdapter adapter = new ReportAdapter();
        
        binding.rvReports.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReports.setAdapter(adapter);
        
        viewModel.getAllReports().observe(getViewLifecycleOwner(), reports -> {
            adapter.setReports(reports);
            if (reports == null || reports.isEmpty()) {
                binding.rvReports.setVisibility(View.GONE);
                binding.getRoot().findViewById(R.id.layoutEmpty).setVisibility(View.VISIBLE);
            } else {
                binding.rvReports.setVisibility(View.VISIBLE);
                binding.getRoot().findViewById(R.id.layoutEmpty).setVisibility(View.GONE);
            }
        });

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                DiagnosticReport report = adapter.getReportAt(position);
                viewModel.delete(report);
                Snackbar.make(binding.getRoot(), "Report deleted", Snackbar.LENGTH_LONG)
                        .setAction("UNDO", v -> viewModel.insert(report))
                        .show();
            }
        }).attachToRecyclerView(binding.rvReports);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
