package com.example.achadosperdidosucsal;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;

public class DetalheItemActivity extends AppCompatActivity {
    private String tipoMidia;
    private String caminhoMidia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe_item);

        String nome = texto(getIntent().getStringExtra("nome"));
        String descricao = texto(getIntent().getStringExtra("descricao"));
        String local = texto(getIntent().getStringExtra("local"));
        String data = texto(getIntent().getStringExtra("data"));
        String status = texto(getIntent().getStringExtra("status"));
        tipoMidia = texto(getIntent().getStringExtra("tipoMidia"));
        caminhoMidia = texto(getIntent().getStringExtra("caminhoMidia"));

        ((TextView) findViewById(R.id.txtDetalheNome)).setText(nome);
        ((TextView) findViewById(R.id.txtDetalheDescricao)).setText(descricao.isEmpty() ? "Sem descrição" : descricao);
        ((TextView) findViewById(R.id.txtDetalheLocal)).setText(local.isEmpty() ? "Não informado" : local);
        ((TextView) findViewById(R.id.txtDetalheData)).setText(data.isEmpty() ? "Não informada" : data);
        ((TextView) findViewById(R.id.txtDetalheStatus)).setText(status.isEmpty() ? "Não informado" : status);
        ((TextView) findViewById(R.id.txtDetalheMidia)).setText(tipoMidia.isEmpty() ? "Sem mídia" : tipoMidia);

        Button btnAbrirMidia = findViewById(R.id.btnAbrirMidia);
        btnAbrirMidia.setVisibility(caminhoMidia.isEmpty() ? View.GONE : View.VISIBLE);
        btnAbrirMidia.setText("FOTO".equals(tipoMidia) ? "ABRIR FOTO" : "ABRIR VÍDEO");
        btnAbrirMidia.setOnClickListener(v -> abrirMidia());

        findViewById(R.id.btnVoltarDetalhes).setOnClickListener(v -> finish());
    }

    private String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private void abrirMidia() {
        File arquivo = new File(caminhoMidia);
        if (!arquivo.exists()) {
            Toast.makeText(this, "Arquivo não encontrado", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", arquivo);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "FOTO".equals(tipoMidia) ? "image/*" : "video/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Nenhum app para abrir a mídia", Toast.LENGTH_SHORT).show();
        }
    }
}
