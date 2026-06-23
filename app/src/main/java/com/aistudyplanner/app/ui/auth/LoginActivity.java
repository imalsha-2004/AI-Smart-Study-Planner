package com.aistudyplanner.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.ui.main.MainActivity;
import com.aistudyplanner.app.util.AuthValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailInput, passwordInput;
    private MaterialButton loginButton;
    private MaterialCheckBox rememberCheckbox;
    private MaterialTextView errorText, signupLink, forgotPassword;
    private View progressOverlay;
    private MaterialTextView loadingText;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = new UserRepository(this);

        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_button);
        rememberCheckbox = findViewById(R.id.remember_checkbox);
        errorText = findViewById(R.id.error_text);
        signupLink = findViewById(R.id.signup_link);
        forgotPassword = findViewById(R.id.forgot_password);
        progressOverlay = findViewById(R.id.progress_overlay);
        loadingText = findViewById(R.id.loading_text);

        setupTextWatchers();
        setupClickListeners();
    }

    private void setupTextWatchers() {
        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                emailLayout.setError(null);
                passwordLayout.setError(null);
                errorText.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        emailInput.addTextChangedListener(clearErrorWatcher);
        passwordInput.addTextChangedListener(clearErrorWatcher);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> handleLogin());

        signupLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        forgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });
    }

    private void handleLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        boolean rememberMe = rememberCheckbox.isChecked();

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

        showLoading(true, getString(R.string.signing_in));

        userRepository.login(email, password, rememberMe, new UserRepository.LoginCallback() {
            @Override
            public void onSuccess(com.aistudyplanner.app.data.local.entity.UserEntity user) {
                runOnUiThread(() -> {
                    showLoading(false, null);
                    userRepository.cachePasswordHash(email, password);
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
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

    private void showLoading(boolean show, String text) {
        progressOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!show);
        loginButton.setText(show ? "" : getString(R.string.sign_in));
        if (show && text != null) {
            loadingText.setText(text);
        }
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
        if (message.toLowerCase().contains("password")) {
            passwordLayout.setError(" ");
            passwordInput.requestFocus();
        } else if (message.toLowerCase().contains("email") || message.toLowerCase().contains("account")) {
            emailLayout.setError(" ");
            emailInput.requestFocus();
        }
    }
}
