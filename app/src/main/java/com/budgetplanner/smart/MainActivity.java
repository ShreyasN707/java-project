package com.budgetplanner.smart;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SmartBudgetLuxPrefs";
    private static final String KEY_TOTAL_BUDGET = "total_budget";
    private static final String KEY_TOTAL_DAYS = "total_days";
    private static final String KEY_SPENT = "spent";
    private static final String KEY_DAYS_PASSED = "days_passed";
    private static final String KEY_ACTIVE = "is_active";

    private TextInputEditText etTotalBudget, etTotalDays, etExpense;
    private TextView tvHeaderStatus, tvRemainingBudget, tvBudgetDetail, tvDailyLimit, tvRemainingDays, tvNewDailyLimit, tvTotalSpent, tvActionTitle;
    private LinearProgressIndicator budgetProgressBar;
    private MaterialButton btnStartPlan, btnAddExpense, btnReset;
    private LinearLayout layoutStartPlanFields, layoutAddExpenseFields;

    private double totalBudget = 0;
    private int totalDays = 0;
    private double spent = 0;
    private int daysPassed = 0;
    private boolean isActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        loadData();
        updateUI(false); // Initial load without animation

        btnStartPlan.setOnClickListener(v -> startPlan());
        btnAddExpense.setOnClickListener(v -> addExpense());
        btnReset.setOnClickListener(v -> resetPlan());
    }

    private void initViews() {
        etTotalBudget = findViewById(R.id.etTotalBudget);
        etTotalDays = findViewById(R.id.etTotalDays);
        etExpense = findViewById(R.id.etExpense);
        
        tvHeaderStatus = findViewById(R.id.tvHeaderStatus);
        tvRemainingBudget = findViewById(R.id.tvRemainingBudget);
        tvBudgetDetail = findViewById(R.id.tvBudgetDetail);
        tvDailyLimit = findViewById(R.id.tvDailyLimit);
        tvRemainingDays = findViewById(R.id.tvRemainingDays);
        tvNewDailyLimit = findViewById(R.id.tvNewDailyLimit);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvActionTitle = findViewById(R.id.tvActionTitle);
        
        budgetProgressBar = findViewById(R.id.budgetProgressBar);
        
        btnStartPlan = findViewById(R.id.btnStartPlan);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnReset = findViewById(R.id.btnReset);

        layoutStartPlanFields = findViewById(R.id.layoutStartPlanFields);
        layoutAddExpenseFields = findViewById(R.id.layoutAddExpenseFields);
    }

    private void startPlan() {
        String budgetStr = etTotalBudget.getText().toString();
        String daysStr = etTotalDays.getText().toString();

        if (budgetStr.isEmpty() || daysStr.isEmpty()) {
            Toast.makeText(this, "Configuration incomplete", Toast.LENGTH_SHORT).show();
            return;
        }

        totalBudget = Double.parseDouble(budgetStr);
        totalDays = Integer.parseInt(daysStr);

        if (totalDays <= 0) {
            Toast.makeText(this, "Minimum 1 day required", Toast.LENGTH_SHORT).show();
            return;
        }

        spent = 0;
        daysPassed = 0;
        isActive = true;

        saveData();
        updateUI(true);
        Toast.makeText(this, "Strategy Committed ⚡", Toast.LENGTH_SHORT).show();
    }

    private void addExpense() {
        if (!isActive) return;

        String expenseStr = etExpense.getText().toString();
        if (expenseStr.isEmpty()) {
            Toast.makeText(this, "Enter transaction value", Toast.LENGTH_SHORT).show();
            return;
        }

        double expense = Double.parseDouble(expenseStr);
        spent += expense;
        daysPassed += 1;

        etExpense.setText("");
        saveData();
        updateUI(true);

        if (daysPassed >= totalDays) {
            isActive = false;
            saveData();
            updateUI(true);
            Toast.makeText(this, "Horizon Reached", Toast.LENGTH_LONG).show();
        }
    }

    private void resetPlan() {
        totalBudget = 0;
        totalDays = 0;
        spent = 0;
        daysPassed = 0;
        isActive = false;

        saveData();
        updateUI(true);
        etTotalBudget.setText("");
        etTotalDays.setText("");
        etExpense.setText("");
        Toast.makeText(this, "Environment Reset", Toast.LENGTH_SHORT).show();
    }

    private void updateUI(boolean animate) {
        double currentRemainingBudget = totalBudget - spent;
        int currentRemainingDays = Math.max(0, totalDays - daysPassed);

        // Header Status
        if (!isActive) {
            tvHeaderStatus.setText("Ready to Plan? 📈");
        } else if (currentRemainingBudget < 0) {
            tvHeaderStatus.setText("Out of Funds ⚠️");
        } else {
            tvHeaderStatus.setText("Optimized ✨");
        }

        // Main Balance
        tvRemainingBudget.setText(String.format(Locale.getDefault(), "₹%.2f", Math.max(0, currentRemainingBudget)));
        tvTotalSpent.setText(String.format(Locale.getDefault(), "₹%.2f", spent));

        // Progress Bar
        if (totalBudget > 0) {
            int progress = (int) ((spent / totalBudget) * 100);
            budgetProgressBar.setProgress(Math.min(100, progress), animate);
            tvBudgetDetail.setText(String.format(Locale.getDefault(), "%d%% of capital utilized", progress));
            
            if (progress > 100) {
                budgetProgressBar.setIndicatorColor(ContextCompat.getColor(this, R.color.accent_rose));
            } else if (progress > 80) {
                budgetProgressBar.setIndicatorColor(ContextCompat.getColor(this, R.color.accent_gold));
            } else {
                budgetProgressBar.setIndicatorColor(ContextCompat.getColor(this, R.color.accent_emerald));
            }
        } else {
            budgetProgressBar.setProgress(0, false);
            tvBudgetDetail.setText("Configure strategy to track");
        }

        // Metrics
        tvDailyLimit.setText(String.format(Locale.getDefault(), "₹%.2f", totalDays > 0 ? totalBudget / totalDays : 0));
        tvRemainingDays.setText(String.valueOf(currentRemainingDays));
        
        if (isActive && currentRemainingDays > 0) {
            double newLimit = currentRemainingBudget / currentRemainingDays;
            tvNewDailyLimit.setText(String.format(Locale.getDefault(), "₹%.2f", Math.max(0, newLimit)));
        } else {
            tvNewDailyLimit.setText("--");
        }

        // Layout States
        if (isActive) {
            tvActionTitle.setText("Process Transaction");
            layoutStartPlanFields.setVisibility(View.GONE);
            layoutAddExpenseFields.setVisibility(View.VISIBLE);
        } else {
            tvActionTitle.setText("Update Forecast");
            layoutStartPlanFields.setVisibility(View.VISIBLE);
            layoutAddExpenseFields.setVisibility(View.GONE);
        }

        if (animate) {
            applyEntranceAnimation(findViewById(R.id.cardMainProgress));
            applyEntranceAnimation(findViewById(R.id.metricsContainer));
        }
    }

    private void applyEntranceAnimation(View view) {
        view.setAlpha(0f);
        view.setTranslationY(20f);
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(400)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void saveData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putFloat(KEY_TOTAL_BUDGET, (float) totalBudget);
        editor.putInt(KEY_TOTAL_DAYS, totalDays);
        editor.putFloat(KEY_SPENT, (float) spent);
        editor.putInt(KEY_DAYS_PASSED, daysPassed);
        editor.putBoolean(KEY_ACTIVE, isActive);
        editor.apply();
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        totalBudget = prefs.getFloat(KEY_TOTAL_BUDGET, 0);
        totalDays = prefs.getInt(KEY_TOTAL_DAYS, 0);
        spent = prefs.getFloat(KEY_SPENT, 0);
        daysPassed = prefs.getInt(KEY_DAYS_PASSED, 0);
        isActive = prefs.getBoolean(KEY_ACTIVE, false);
    }
}
