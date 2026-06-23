package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.UserDao;
import com.aistudyplanner.app.data.local.entity.UserEntity;
import com.aistudyplanner.app.util.FirebaseAuthHelper;
import com.aistudyplanner.app.util.PasswordUtils;
import com.aistudyplanner.app.util.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    private final UserDao dao;
    private final SessionManager sessionManager;
    private final FirebaseAuthHelper firebaseAuthHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.dao = db.userDao();
        this.sessionManager = new SessionManager(context);
        this.firebaseAuthHelper = new FirebaseAuthHelper();
    }

    public UserRepository(UserDao dao, SessionManager sessionManager, FirebaseAuthHelper firebaseAuthHelper) {
        this.dao = dao;
        this.sessionManager = sessionManager;
        this.firebaseAuthHelper = firebaseAuthHelper;
    }

    public interface LoginCallback {
        void onSuccess(UserEntity user);
        void onError(String message);
    }

    public interface SignupCallback {
        void onSuccess(UserEntity user);
        void onError(String message);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String message);
    }

    public void login(String email, String password, boolean rememberMe, LoginCallback callback) {
        executor.execute(() -> {
            try {
                firebaseAuthHelper.signIn(email, password, new FirebaseAuthHelper.AuthCallback() {
                    @Override
                    public void onSuccess(com.google.firebase.auth.FirebaseUser firebaseUser) {
                        String firebaseUid = firebaseUser.getUid();
                        UserEntity existingUser = dao.getUserByFirebaseUid(firebaseUid);

                        if (existingUser != null) {
                            existingUser.setLastLoginAt(System.currentTimeMillis());
                            existingUser.setEmailVerified(firebaseUser.isEmailVerified());
                            dao.update(existingUser);

                            sessionManager.createLoginSession(
                                    existingUser.getId(), firebaseUid,
                                    existingUser.getName(), existingUser.getEmail(), rememberMe
                            );
                            callback.onSuccess(existingUser);
                        } else {
                            UserEntity emailUser = dao.getUserByEmail(email);
                            if (emailUser != null) {
                                emailUser.setFirebaseUid(firebaseUid);
                                emailUser.setLastLoginAt(System.currentTimeMillis());
                                emailUser.setEmailVerified(firebaseUser.isEmailVerified());
                                dao.update(emailUser);

                                sessionManager.createLoginSession(
                                        emailUser.getId(), firebaseUid,
                                        emailUser.getName(), emailUser.getEmail(), rememberMe
                                );
                                callback.onSuccess(emailUser);
                            } else {
                                String name = email.split("@")[0];
                                UserEntity newUser = new UserEntity(name, email, firebaseUid);
                                newUser.setLastLoginAt(System.currentTimeMillis());
                                newUser.setEmailVerified(firebaseUser.isEmailVerified());
                                long id = dao.insert(newUser);
                                newUser.setId(id);

                                sessionManager.createLoginSession(
                                        id, firebaseUid, name, email, rememberMe
                                );
                                callback.onSuccess(newUser);
                            }
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        UserEntity localUser = dao.getUserByEmail(email);
                        if (localUser != null && localUser.getPasswordHash() != null
                                && PasswordUtils.verifyPassword(password, localUser.getPasswordHash())) {
                            localUser.setLastLoginAt(System.currentTimeMillis());
                            dao.update(localUser);

                            sessionManager.createLoginSession(
                                    localUser.getId(), localUser.getFirebaseUid() != null
                                            ? localUser.getFirebaseUid() : "local_" + localUser.getId(),
                                    localUser.getName(), localUser.getEmail(), rememberMe
                            );
                            callback.onSuccess(localUser);
                        } else {
                            callback.onError(errorMessage);
                        }
                    }
                });
            } catch (Exception e) {
                callback.onError("An unexpected error occurred. Please try again.");
            }
        });
    }

    public void signup(String name, String email, String password, SignupCallback callback) {
        executor.execute(() -> {
            try {
                UserEntity existing = dao.getUserByEmail(email);
                if (existing != null && existing.getFirebaseUid() != null) {
                    callback.onError("An account already exists with this email address.");
                    return;
                }

                firebaseAuthHelper.signUp(email, password, new FirebaseAuthHelper.AuthCallback() {
                    @Override
                    public void onSuccess(com.google.firebase.auth.FirebaseUser firebaseUser) {
                        String firebaseUid = firebaseUser.getUid();

                        if (existing != null) {
                            existing.setFirebaseUid(firebaseUid);
                            existing.setName(name);
                            existing.setUpdatedAt(System.currentTimeMillis());
                            existing.setLastLoginAt(System.currentTimeMillis());
                            existing.setEmailVerified(firebaseUser.isEmailVerified());
                            dao.update(existing);

                            sessionManager.createLoginSession(
                                    existing.getId(), firebaseUid, name, email, false
                            );
                            callback.onSuccess(existing);
                        } else {
                            UserEntity newUser = new UserEntity(name, email, firebaseUid);
                            newUser.setLastLoginAt(System.currentTimeMillis());
                            newUser.setEmailVerified(firebaseUser.isEmailVerified());
                            long id = dao.insert(newUser);
                            newUser.setId(id);

                            sessionManager.createLoginSession(
                                    id, firebaseUid, name, email, false
                            );
                            callback.onSuccess(newUser);
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        callback.onError(errorMessage);
                    }
                });
            } catch (Exception e) {
                callback.onError("An unexpected error occurred. Please try again.");
            }
        });
    }

    public void cachePasswordHash(String email, String password) {
        executor.execute(() -> {
            UserEntity user = dao.getUserByEmail(email);
            if (user != null) {
                user.setPasswordHash(PasswordUtils.hashPassword(password));
                dao.update(user);
            }
        });
    }

    public void logout() {
        try {
            firebaseAuthHelper.signOut();
        } catch (Exception ignored) {}
        sessionManager.logout();
    }

    public void sendPasswordResetEmail(String email, OperationCallback callback) {
        firebaseAuthHelper.sendPasswordResetEmail(email, new FirebaseAuthHelper.ResetCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void updateProfile(long userId, String name, String avatarUrl) {
        executor.execute(() -> {
            long now = System.currentTimeMillis();
            if (name != null) dao.updateName(userId, name, now);
            if (avatarUrl != null) dao.updateAvatar(userId, avatarUrl, now);
            sessionManager.updateProfile(
                    name != null ? name : sessionManager.getUserName(),
                    sessionManager.getUserEmail()
            );
        });
    }

    public void syncEmailVerifiedStatus(long userId, boolean verified) {
        executor.execute(() -> dao.updateEmailVerified(userId, verified));
    }

    public UserEntity getLocalUserByEmail(String email) {
        return dao.getUserByEmail(email);
    }

    public LiveData<UserEntity> getUserById(long id) {
        return dao.getUserById(id);
    }

    public UserEntity getUserByIdSync(long id) {
        return dao.getUserByIdSync(id);
    }

    public long getUserId() {
        return sessionManager.getLocalUserId();
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }
}
