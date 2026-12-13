package com.example.phonedoctorai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.phonedoctorai.R;
import com.example.phonedoctorai.databinding.FragmentTouchTestBinding;
import com.example.phonedoctorai.utils.TouchTestView;

public class TouchTestFragment extends Fragment {

    private FragmentTouchTestBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTouchTestBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.touchTestView.setOnTouchEventListener(count -> {
            binding.tvFingerCount.setText(getString(R.string.touch_fingers_format, count));
        });

        binding.btnResetTouch.setOnClickListener(v -> binding.touchTestView.reset());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
