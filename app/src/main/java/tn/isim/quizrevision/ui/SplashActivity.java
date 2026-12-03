package tn.isim.quizrevision.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.quizrevision.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable goToMain = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish(); // le Splash ne doit jamais être revu avec « Retour »
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        handler.postDelayed(goToMain, 1500);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(goToMain);
        super.onDestroy();
    }
}
