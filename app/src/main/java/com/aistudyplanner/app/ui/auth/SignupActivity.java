package com.aistudyplanner.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.ui.main.MainActivity;
import com.aistudyplanner.app.util.AuthValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;

public class SignupActivity extends AppCompatActivity {

    private TextInputLayout nameLayout, emailLayout, passwordLayout, confirmLayout;
    private TextInputEditText nameInput, emailInput, passwordInput, confirmInput;
    private MaterialButton signupButton;
    private MaterialTextView errorText, loginLink;
    private View progressOverlay, strengthLayout;
    private View strengthBar;
    private MaterialTextView strengthText;
    private MaterialTextView loadingText;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        userRepository = new UserRepository(this);

        nameLayout = findViewById(R.id.name_layout);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        confirmLayout = findViewById(R.id.confirm_layout);
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        confirmInput = findViewById(R.id.confirm_input);
        signupButton = findViewById(R.id.signup_button);
        errorText = findViewById(R.id.error_text);
        loginLink = findViewById(R.id.login_link);
        progressOverlay = findViewById(R.id.progress_overlay);
        loadingText = findViewById(R.id.loading_text);
        strengthLayout = findViewById(R.id.strength_layout);
        strengthBar = findViewById(R.id.strength_bar);
        strengthText = findViewById(R.id.strength_text);

        setupTextWatchers();
        setupClickListeners();
    }

    private void setupTextWatchers() {
        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                nameLayout.setError(null);
                emailLayout.setError(null);
                passwordLayout.setError(null);
                confirmLayout.setError(null);
                errorText.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        nameInput.addTextChangedListener(clearErrorWatcher);
        emailInput.addTextChangedListener(clearErrorWatcher);
        passwordInput.addTextChangedListener(clearErrorWatcher);
        confirmInput.addTextChangedListener(clearErrorWatcher);

        passwordInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupClickListeners() {
        signupButton.setOnClickListener(v -> handleSignup());

        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    private void handleSignup() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirm = confirmInput.getText().toString().trim();

        AuthValidator.ValidationResult nameResult = AuthValidator.validateName(name);
        if (!nameResult.isValid()) {
            nameLayout.setError(nameResult.getErrorMessage());
            nameInput.requestFocus();
            return;
        }

        AuthValidator.ValidationResult emailResult = AuthValidator.validateEmail(email);
        if (!emailResult.isValid()) {
            emailLayout.setError(emailResult.getErrorMessage());
            emailInput.requestFocus();
            return;
        }

        AuthValidator.ValidationResult passResult = AuthValidator.validatePassword(password);
        if (!passResult.isValid()) {
            passwordLayout.setError(passResult.getErrorMessage());
            passwordInput.requestFocus();
            return;
        }

        AuthValidator.ValidationResult confirmResult = AuthValidator.validateConfirmPassword(password, confirm);
        if (!confirmResult.isValid()) {
            confirmLayout.setError(confirmResult.getErrorMessage());
            confirmInput.requestFocus();
            return;
        }

        showLoading(true, getString(R.string.creating_account));

        userRepository.signup(name, email, password, new UserRepository.SignupCallback() {
            @Override
            public void onSuccess(com.aistudyplanner.app.data.local.entity.UserEntity user) {
                runOnUiThread(() -> {
                    showLoading(false, null);
                    userRepository.cachePasswordHash(email, password);
                    Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    showLoading(false, null);
                    showError(message);
                });
            }
        });
    }

    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            strengthLayout.setVisibility(View.GONE);
            return;
        }
        strengthLayout.setVisibility(View.VISIBLE);

        AuthValidator.ValidationResult result = AuthValidator.validatePasswordWithStrength(password);

        if (!result.isValid()) {
            strengthBar.setBackgroundColor(ContextCompat.getColor(this, R.color.error));
            strengthText.setText(result.getErrorMessage());
            strengthText.setTextColor(ContextCompat.getColor(this, R.color.error));
            return;
        }

        String label = result.getStrengthLabel();
        int colorRes;
        int widthPercent;

        switch (label != null ? label : "") {
            case "Weak":
                colorRes = R.color.error;
                widthPercent = 25;
                break;
            case "Fair":
                colorRes = R.color.warning;
                widthPercent = 50;
                break;
            case "Strong":
                colorRes = R.color.success;
                widthPercent = 75;
                break;
            case "Very Strong":
                colorRes = R.color.accent;
                widthPercent = 100;
                break;
            default:
                colorRes = R.color.error;
                widthPercent = 0;
        }

        strengthBar.getLayoutParams().width = 0;
        strengthBar.setBackgroundColor(ContextCompat.getColor(this, colorRes));
        strengthText.setText(label);
        strengthText.setTextColor(ContextCompat.getColor(this, colorRes));
        strengthText.setVisibility(View.VISIBLE);

        strengthBar.getLayoutParams().width = widthPercent;
        strengthBar.requestLayout();
    }

    private void showLoading(boolean show, String text) {
        progressOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        signupButton.setEnabled(!show);
        signupButton.setText(show ? "" : getString(R.string.sign_up));
        if (show && text != null) {
            loadingText.setText(text);
        }
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }
}
