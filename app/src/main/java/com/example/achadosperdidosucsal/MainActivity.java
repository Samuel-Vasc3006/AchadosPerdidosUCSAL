package com.example.achadosperdidosucsal;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EditText matricula = findViewById(R.id.editMatricula);
        EditText senha = findViewById(R.id.editSenha);
        Button acessar = findViewById(R.id.btnAcessar);
        acessar.setOnClickListener(v -> {
            String m = matricula.getText().toString().trim();
            String s = senha.getText().toString().trim();
            if (TextUtils.isEmpty(m)) { matricula.setError("Informe a matrícula"); return; }
            if (TextUtils.isEmpty(s)) { senha.setError("Informe a senha"); return; }
            Toast.makeText(this, "Login realizado", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.putExtra("usuario", m);
            startActivity(intent);
        });
    }
}
