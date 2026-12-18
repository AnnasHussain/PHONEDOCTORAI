

package com.example.phonedoctorai.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.phonedoctorai.MainActivity;

public class SplashActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "settings";
    private static final String KEY_ONBOARDING_FINISHED = "onboarding_finished";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        navigateToNextScreen();
    }

    private void navigateToNextScreen() {

        SharedPreferences preferences = getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
        );

        boolean onboardingFinished = preferences.getBoolean(
                KEY_ONBOARDING_FINISHED,
                false
        );

        Intent intent;

        if (onboardingFinished) {
            intent = new Intent(this, MainActivity.class);
        } else {
            intent = new Intent(this, OnboardingActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
