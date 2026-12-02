package com.example.achadosperdidosucsal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private final List<ItemAchado> itens = new ArrayList<>();
    private ItemAdapter adapter;
    private EditText editBusca;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raizDashboard), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(dp(16), barras.top + dp(10), dp(16), Math.max(dp(16), barras.bottom));
            return insets;
        });

        db = new DatabaseHelper(this);

        TextView txtUsuario = findViewById(R.id.txtUsuario);
        txtUsuario.setText("Matrícula: " + getIntent().getStringExtra("usuario"));

        editBusca = findViewById(R.id.editBusca);
        ListView lista = findViewById(R.id.listaItens);
        TextView vazio = findViewById(R.id.txtVazio);

        adapter = new ItemAdapter(this, itens);
        lista.setAdapter(adapter);
        lista.setEmptyView(vazio);

        findViewById(R.id.btnNovoItem).setOnClickListener(v ->
                startActivity(new Intent(this, CadastroItemActivity.class)));

        findViewById(R.id.btnMapa).setOnClickListener(v ->
                startActivity(new Intent(this, MapaActivity.class)));

        findViewById(R.id.btnBuscar).setOnClickListener(v -> carregarBusca());

        lista.setOnItemClickListener((p, v, pos, id) -> abrirDetalhes(itens.get(pos)));

        lista.setOnItemLongClickListener((p, v, pos, id) -> {
            mostrarOpcoes(itens.get(pos));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTodos();
    }

    private void carregarTodos() {
        itens.clear();
        itens.addAll(db.listarTodos());
        adapter.notifyDataSetChanged();
    }

    private void carregarBusca() {
        String termo = editBusca.getText().toString().trim();
        itens.clear();
        itens.addAll(termo.isEmpty() ? db.listarTodos() : db.buscarPorNome(termo));
        adapter.notifyDataSetChanged();
    }

    private void abrirDetalhes(ItemAchado item) {
        Intent intent = new Intent(this, DetalheItemActivity.class);
        intent.putExtra("nome", item.getNome());
        intent.putExtra("descricao", item.getDescricao());
        intent.putExtra("local", item.getLocal());
        intent.putExtra("data", item.getData());
        intent.putExtra("status", item.getStatus());
        intent.putExtra("tipoMidia", item.getTipoMidia());
        intent.putExtra("caminhoMidia", item.getCaminhoMidia());
        startActivity(intent);
    }

    private void mostrarOpcoes(ItemAchado item) {
        new AlertDialog.Builder(this)
                .setTitle(item.getNome())
                .setItems(new String[]{"Editar descrição", "Excluir"}, (d, qual) -> {
                    if (qual == 0) editar(item);
                    else excluir(item);
                })
                .show();
    }

    private void editar(ItemAchado item) {
        EditText campo = new EditText(this);
        campo.setText(item.getDescricao());

        new AlertDialog.Builder(this)
                .setTitle("Editar descrição")
                .setView(campo)
                .setPositiveButton("Salvar", (d, w) -> {
                    item.setDescricao(campo.getText().toString().trim());
                    db.atualizar(item.getId(), item);
                    carregarTodos();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    private void excluir(ItemAchado item) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir item")
                .setMessage("Deseja excluir este registro?")
                .setPositiveButton("Excluir", (d, w) -> {
                    int linhas = db.excluir(item.getId());
                    if (linhas > 0 && item.getCaminhoMidia() != null && !item.getCaminhoMidia().isEmpty()) {
                        File arquivo = new File(item.getCaminhoMidia());
                        if (arquivo.exists()) arquivo.delete();
                    }
                    carregarTodos();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
