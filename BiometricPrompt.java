package com.example.aero;

import android.app.Activity;
import android.os.Handler;
import java.util.concurrent.Executor;

/**
 * Clase simulada para pruebas. Reemplaza a androidx.biometric.BiometricPrompt.
 * Elimina esta clase cuando la dependencia oficial funcione.
 */
public class BiometricPrompt {
    private final Activity activity;
    private final Executor executor;
    private final AuthenticationCallback callback;

    public BiometricPrompt(Activity activity, Executor executor, AuthenticationCallback callback) {
        this.activity = activity;
        this.executor = executor;
        this.callback = callback;
    }

    public void authenticate(PromptInfo promptInfo) {
        // Simulación: tras 2 segundos, llama a éxito
        new Handler(activity.getMainLooper()).postDelayed(() -> {
            executor.execute(() -> callback.onAuthenticationSucceeded(new AuthenticationResult()));
        }, 2000);
    }

    // Clases internas simuladas
    public static class AuthenticationResult { }

    public static abstract class AuthenticationCallback {
        public void onAuthenticationSucceeded(AuthenticationResult result) { }
        public void onAuthenticationError(int errorCode, CharSequence errString) { }
        public void onAuthenticationFailed() { }
    }

    public static class PromptInfo {
        private PromptInfo() { }
        public static class Builder {
            public Builder setTitle(String title) { return this; }
            public Builder setSubtitle(String subtitle) { return this; }
            public Builder setNegativeButtonText(String text) { return this; }
            public PromptInfo build() { return new PromptInfo(); }
        }
    }
}

