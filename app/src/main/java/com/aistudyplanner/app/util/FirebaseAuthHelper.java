package com.aistudyplanner.app.util;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

import java.util.concurrent.Executors;

public class FirebaseAuthHelper {

    private final FirebaseAuth firebaseAuth;
    private final Executor executor;

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(String errorMessage);
    }

    public interface ResetCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    public FirebaseAuthHelper() {
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public FirebaseAuthHelper(FirebaseAuth firebaseAuth, Executor executor) {
        this.firebaseAuth = firebaseAuth;
        this.executor = executor;
    }

    public void signUp(String email, String password, AuthCallback callback) {
        executor.execute(() -> {
            Task<AuthResult> task = firebaseAuth.createUserWithEmailAndPassword(email, password);
            try {
                AuthResult result = Tasks.await(task);
                if (result.getUser() != null) {
                    callback.onSuccess(result.getUser());
                } else {
                    callback.onError("Registration failed. Please try again.");
                }
            } catch (Exception e) {
                callback.onError(getErrorMessage(e));
            }
        });
    }

    public void signIn(String email, String password, AuthCallback callback) {
        executor.execute(() -> {
            Task<AuthResult> task = firebaseAuth.signInWithEmailAndPassword(email, password);
            try {
                AuthResult result = Tasks.await(task);
                if (result.getUser() != null) {
                    callback.onSuccess(result.getUser());
                } else {
                    callback.onError("Login failed. Please try again.");
                }
            } catch (Exception e) {
                callback.onError(getErrorMessage(e));
            }
        });
    }

    public void sendPasswordResetEmail(String email, ResetCallback callback) {
        executor.execute(() -> {
            Task<Void> task = firebaseAuth.sendPasswordResetEmail(email);
            try {
                Tasks.await(task);
                callback.onSuccess();
            } catch (Exception e) {
                callback.onError(getErrorMessage(e));
            }
        });
    }

    public void signOut() {
        firebaseAuth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public boolean isUserLoggedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    public void reauthenticate(String email, String password, AuthCallback callback) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            callback.onError("No user logged in");
            return;
        }
        executor.execute(() -> {
            com.google.firebase.auth.AuthCredential credential =
                    com.google.firebase.auth.EmailAuthProvider.getCredential(email, password);
            Task<Void> task = user.reauthenticate(credential);
            try {
                Tasks.await(task);
                callback.onSuccess(user);
            } catch (Exception e) {
                callback.onError(getErrorMessage(e));
            }
        });
    }

    public void updatePassword(String newPassword, AuthCallback callback) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            callback.onError("No user logged in");
            return;
        }
        executor.execute(() -> {
            Task<Void> task = user.updatePassword(newPassword);
            try {
                Tasks.await(task);
                callback.onSuccess(user);
            } catch (Exception e) {
                callback.onError(getErrorMessage(e));
            }
        });
    }

    public void deleteAccount(AuthCallback callback) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            callback.onError("No user logged in");
            return;
        }
        executor.execute(() -> {
            Task<Void> task = user.delete();
            try {
                Tasks.await(task);
                callback.onSuccess(user);
            } catch (Exception e) {
                callback.onError(getErrorMessage(e));
            }
        });
    }

    private String getErrorMessage(Exception e) {
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak. Use at least 8 characters with numbers and special characters.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Invalid email or password. Please check your credentials.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No account found with this email address.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account already exists with this email address.";
        }
        if (e instanceof java.util.concurrent.TimeoutException) {
            return "Request timed out. Please check your connection.";
        }
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        if (msg.contains("network error") || msg.contains("network")) {
            return "Network error. Please check your internet connection.";
        }
        if (msg.contains("too many requests")) {
            return "Too many attempts. Please try again later.";
        }
        if (msg.contains("user disabled")) {
            return "This account has been disabled.";
        }
        if (msg.contains("operation not allowed")) {
            return "This sign-in method is not enabled.";
        }
        return "An error occurred. Please try again.";
    }
}
