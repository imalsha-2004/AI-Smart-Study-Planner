package com.aistudyplanner.app.ui.auth;

import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.util.AuthValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputEditText emailInput;
    private MaterialButton resetButton;
    private MaterialTextView backToLogin;
    private View progressOverlay;
    private View successContainer;
    private MaterialTextView errorText;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        userRepository = new UserRepository(this);

        emailLayout = findViewById(R.id.email_layout);
        emailInput = findViewById(R.id.email_input);
        resetButton = findViewById(R.id.reset_button);
        backToLogin = findViewById(R.id.back_to_login);
        progressOverlay = findViewById(R.id.progress_overlay);
        successContainer = findViewById(R.id.success_container);
        errorText = findViewById(R.id.error_text);

        emailInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                emailLayout.setError(null);
                errorText.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        resetButton.setOnClickListener(v -> handleResetPassword());

        backToLogin.setOnClickListener(v -> finish());
    }

    private void handleResetPassword() {
        String email = emailInput.getText().toString().trim();

        AuthValidator.ValidationResult emailResult = AuthValidator.validateEmail(email);
        if (!emailResult.isValid()) {
            emailLayout.setError(emailResult.getErrorMessage());
            shakeView(emailLayout);
            return;
        }

        showLoading(true);

        userRepository.sendPasswordResetEmail(email, new UserRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    showLoading(false);
                    showSuccess();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showError(message);
                });
            }
        });
    }

    private void showLoading(boolean show) {
        progressOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        resetButton.setEnabled(!show);
        resetButton.setText(show ? "" : getString(R.string.send_reset_link));
        if (show) {
            findViewById(R.id.loading_animation).setVisibility(View.VISIBLE);
        }
    }

    private void showSuccess() {
        successContainer.setVisibility(View.VISIBLE);
        successContainer.setAlpha(0f);
        successContainer.animate().alpha(1f).setDuration(500).start();

        findViewById(R.id.email_sent_text).setVisibility(View.VISIBLE);
        resetButton.setVisibility(View.GONE);
        emailLayout.setVisibility(View.GONE);

        new Handler().postDelayed(this::finish, 4000);
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
        shakeView(errorText);
    }

    private void shakeView(View view) {
        Animation shake = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left);
        view.startAnimation(shake);
    }
}
