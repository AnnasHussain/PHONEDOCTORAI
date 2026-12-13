package com.example.phonedoctorai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.navigation.Navigation;
import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentDiagnosticsBinding;

public class DiagnosticsFragment extends Fragment {

    private FragmentDiagnosticsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDiagnosticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.btnFullTest.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.fullDiagnosticFragment));

        binding.cardBattery.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.batteryFragment));

        binding.cardStorage.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.storageFragment));

        binding.cardRam.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.ramFragment));

        binding.cardThermal.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.thermalFragment));

        binding.cardTouch.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.touchTestFragment));

        binding.cardSensors.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.sensorTestFragment));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
