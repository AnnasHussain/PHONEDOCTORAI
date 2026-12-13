package com.example.phonedoctorai.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.phonedoctorai.MainActivity;
import com.example.phonedoctorai.R;
import com.example.phonedoctorai.adapters.OnboardingAdapter;
import com.example.phonedoctorai.databinding.ActivityOnboardingBinding;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private OnboardingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupOnboardingItems();

        binding.viewPager.setAdapter(adapter);

        binding.btnNext.setOnClickListener(v -> {
            if (binding.viewPager.getCurrentItem() + 1 < adapter.getItemCount()) {
                binding.viewPager.setCurrentItem(binding.viewPager.getCurrentItem() + 1);
            } else {
                completeOnboarding();
            }
        });

        binding.btnSkip.setOnClickListener(v -> completeOnboarding());

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == adapter.getItemCount() - 1) {
                    binding.btnNext.setText(R.string.get_started);
                } else {
                    binding.btnNext.setText(R.string.next);
                }
            }
        });
    }

    private void setupOnboardingItems() {
        List<OnboardingAdapter.OnboardingItem> items = new ArrayList<>();

        items.add(new OnboardingAdapter.OnboardingItem(
                R.drawable.app_icon,
                getString(R.string.onboarding_title_1),
                getString(R.string.onboarding_desc_1)
        ));

        items.add(new OnboardingAdapter.OnboardingItem(
                R.drawable.app_icon,
                getString(R.string.onboarding_title_2),
                getString(R.string.onboarding_desc_2)
        ));

        items.add(new OnboardingAdapter.OnboardingItem(
                R.drawable.app_icon,
                getString(R.string.onboarding_title_3),
                getString(R.string.onboarding_desc_3)
        ));

        adapter = new OnboardingAdapter(items);
    }

    private void completeOnboarding() {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        prefs.edit().putBoolean("onboarding_finished", true).apply();

        startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
        finish();
    }
}
