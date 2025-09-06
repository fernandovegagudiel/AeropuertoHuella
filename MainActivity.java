package com.example.aero;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {
    private EditText editTextName, editTextAge, editTextNationality;
    private Button buttonSubmit;
    private TextView textViewMessage;
    private DatabaseHelper dbHelper;
    private long fingerprintStartTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Inicialización de vistas y base de datos
        editTextName = findViewById(R.id.editTextName);
        editTextAge = findViewById(R.id.editTextAge);
        editTextNationality = findViewById(R.id.editTextNationality);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        textViewMessage = findViewById(R.id.textViewMessage);
        dbHelper = new DatabaseHelper(this);
        buttonSubmit.setOnClickListener(v -> handleSubmit());
    }

    /**
     * Maneja el envío del formulario.
     */
    private void handleSubmit() {
        String name = editTextName.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();
        String nationality = editTextNationality.getText().toString().trim();
        if (name.isEmpty() || ageStr.isEmpty() || nationality.isEmpty()) {
            showMessage("Por favor, complete todos los campos.");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            showMessage("La edad debe ser un número válido.");
            return;
        }
        if (nationality.equalsIgnoreCase("Guatemalteca") || nationality.equalsIgnoreCase("Estadounidense")) {
            dbHelper.insertUser(name, age, nationality, null);
            showMessage("Datos guardados correctamente.");
            clearFields();
        } else {
            startFingerprintProcess(name, age, nationality);
        }
    }

    /**
     * Inicia el proceso de biometría y temporizador.
     */
    private void startFingerprintProcess(String name, int age, String nationality) {
        showMessage("Por favor, escanee su huella digital...");
        fingerprintStartTime = System.currentTimeMillis();
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                long fingerprintEndTime = System.currentTimeMillis();
                long elapsedTime = fingerprintEndTime - fingerprintStartTime;
                dbHelper.insertUser(name, age, nationality, elapsedTime);
                showMessage("Huella verificada y datos guardados. Tiempo: " + elapsedTime + " ms.");
                clearFields();
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                showMessage("Error de huella: " + errString);
            }

            @Override
            public void onAuthenticationFailed() {
                showMessage("La huella no coincide. Intente nuevamente.");
            }
        });
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Verificación de Huella Digital")
                .setSubtitle("Se requiere huella digital para nacionalidades distintas a Guatemalteca o Estadounidense.")
                .setNegativeButtonText("Cancelar")
                .build();
        biometricPrompt.authenticate(promptInfo);
    }

    /**
     * Muestra un mensaje en la interfaz.
     */
    private void showMessage(String msg) {
        textViewMessage.setText(msg);
    }

    /**
     * Limpia los campos del formulario.
     */
    private void clearFields() {
        editTextName.setText("");
        editTextAge.setText("");
        editTextNationality.setText("");
    }
}