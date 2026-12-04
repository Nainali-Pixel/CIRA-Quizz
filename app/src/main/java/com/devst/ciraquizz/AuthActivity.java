package com.devst.ciraquizz;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.devst.ciraquizz.repositorio.UsuarioRepositorio;
import com.devst.ciraquizz.util.MensajesError;
import com.google.firebase.auth.FirebaseAuth;

// Pantalla de inicio de sesión y creación de cuenta con Firebase Authentication
public class AuthActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private final UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();
    private TextView txtTituloAuth, txtSubtituloAuth;
    private EditText edtCorreo, edtContrasena;
    private CheckBox chkMostrarContrasena;
    private ProgressBar cargandoAuth;
    private Button btnAccionAuth, btnCambiarModo;
    private boolean esRegistro = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            abrirMenu();
            return;
        }

        setContentView(R.layout.activity_auth);

        txtTituloAuth        = findViewById(R.id.txtTituloAuth);
        txtSubtituloAuth     = findViewById(R.id.txtSubtituloAuth);
        edtCorreo            = findViewById(R.id.edtCorreo);
        edtContrasena        = findViewById(R.id.edtContrasena);
        chkMostrarContrasena = findViewById(R.id.chkMostrarContrasena);
        cargandoAuth         = findViewById(R.id.cargandoAuth);
        btnAccionAuth        = findViewById(R.id.btnAccionAuth);
        btnCambiarModo       = findViewById(R.id.btnCambiarModo);

        chkMostrarContrasena.setOnCheckedChangeListener((buttonView, marcado) -> {
            int pos = edtContrasena.getSelectionEnd();
            edtContrasena.setInputType(marcado
                    ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            if (pos >= 0) edtContrasena.setSelection(pos);
        });

        btnAccionAuth.setOnClickListener(v -> autenticar());
        btnCambiarModo.setOnClickListener(v -> {
            esRegistro = !esRegistro;
            actualizarModo();
        });

        actualizarModo();
    }

    private void actualizarModo() {
        txtTituloAuth.setText(esRegistro ? "Crear una cuenta" : "Accede a tu cuenta");
        txtSubtituloAuth.setText(esRegistro
                ? "Regístrate con tu correo para guardar tu progreso"
                : "Ingresa tu correo y contraseña para continuar");
        btnAccionAuth.setText(esRegistro ? "Registrarme" : "Iniciar sesión");
        btnCambiarModo.setText(esRegistro
                ? "Ya tengo una cuenta · Iniciar sesión"
                : "¿No tienes cuenta? Crear cuenta");
    }

    private void autenticar() {
        String correo = edtCorreo.getText().toString().trim();
        String clave = edtContrasena.getText().toString();
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.setError("Ingresa un correo válido");
            edtCorreo.requestFocus();
            return;
        }
        if (clave.length() < 6) {
            edtContrasena.setError("Usa al menos 6 caracteres");
            edtContrasena.requestFocus();
            return;
        }

        setOcupado(true);
        if (esRegistro) {
            auth.createUserWithEmailAndPassword(correo, clave)
                    .addOnSuccessListener(r -> abrirMenu())
                    .addOnFailureListener(this::mostrarError);
        } else {
            auth.signInWithEmailAndPassword(correo, clave)
                    .addOnSuccessListener(r -> abrirMenu())
                    .addOnFailureListener(this::mostrarError);
        }
    }

    private void setOcupado(boolean ocupado) {
        edtCorreo.setEnabled(!ocupado);
        edtContrasena.setEnabled(!ocupado);
        chkMostrarContrasena.setEnabled(!ocupado);
        btnAccionAuth.setEnabled(!ocupado);
        btnCambiarModo.setEnabled(!ocupado);
        cargandoAuth.setVisibility(ocupado ? View.VISIBLE : View.GONE);
        if (ocupado) {
            btnAccionAuth.setText(esRegistro ? "Creando cuenta…" : "Ingresando…");
        } else {
            actualizarModo();
        }
    }

    private void mostrarError(Exception e) {
        setOcupado(false);
        Toast.makeText(this, MensajesError.deAuth(e), Toast.LENGTH_LONG).show();
    }

    private void abrirMenu() {
        usuarioRepositorio.registrarIngreso(auth.getCurrentUser());
        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }
}
