package com.example.achadosperdidosucsal;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CadastroItemActivity extends AppCompatActivity {
    private static final String ESTADO_CAMINHO = "caminhoAtual";
    private static final String ESTADO_TIPO_MIDIA = "tipoMidia";
    private static final String ESTADO_CAPTURA_PENDENTE = "capturaPendente";

    private EditText nome, descricao, cep, local, data;
    private Spinner tipo;
    private TextView txtMidia, txtPermissaoCamera, txtStatusCep;
    private ProgressBar progressoCep;
    private Button btnBuscarCep;
    private DatabaseHelper db;
    private File arquivoAtual;
    private String tipoMidia = "";
    private String capturaPendente = "";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handlerTela = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String> permissaoCameraLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                atualizarStatusPermissao();
                if (concedida) {
                    executarCapturaPendente();
                } else if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                    mostrarDialogoConfiguracoes();
                } else {
                    Toast.makeText(this, "A câmera é necessária para registrar a mídia", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> fotoLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), ok -> tratarResultado(ok));

    private final ActivityResultLauncher<Uri> videoLauncher = registerForActivityResult(
            new ActivityResultContracts.CaptureVideo(), ok -> tratarResultado(ok));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_item);

        db = new DatabaseHelper(this);
        nome = findViewById(R.id.editNome);
        descricao = findViewById(R.id.editDescricao);
        cep = findViewById(R.id.editCep);
        local = findViewById(R.id.editLocal);
        data = findViewById(R.id.editData);
        tipo = findViewById(R.id.spinnerTipo);
        txtMidia = findViewById(R.id.txtMidia);
        txtPermissaoCamera = findViewById(R.id.txtPermissaoCamera);
        txtStatusCep = findViewById(R.id.txtStatusCep);
        progressoCep = findViewById(R.id.progressoCep);
        btnBuscarCep = findViewById(R.id.btnBuscarCep);

        if (savedInstanceState != null) {
            String caminho = savedInstanceState.getString(ESTADO_CAMINHO);
            tipoMidia = savedInstanceState.getString(ESTADO_TIPO_MIDIA, "");
            capturaPendente = savedInstanceState.getString(ESTADO_CAPTURA_PENDENTE, "");
            if (caminho != null && !caminho.isEmpty()) {
                arquivoAtual = new File(caminho);
                txtMidia.setText(tipoMidia + " capturado(a): " + arquivoAtual.getName());
            }
        }

        ArrayAdapter<String> sp = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Perdido", "Encontrado"}
        );
        tipo.setAdapter(sp);

        btnBuscarCep.setOnClickListener(v -> buscarCep());
        findViewById(R.id.btnFoto).setOnClickListener(v -> verificarPermissao("FOTO"));
        findViewById(R.id.btnVideo).setOnClickListener(v -> verificarPermissao("VIDEO"));
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvar());
        findViewById(R.id.btnCancelar).setOnClickListener(v -> finish());

        atualizarStatusPermissao();
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarStatusPermissao();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (arquivoAtual != null) {
            outState.putString(ESTADO_CAMINHO, arquivoAtual.getAbsolutePath());
        }
        outState.putString(ESTADO_TIPO_MIDIA, tipoMidia);
        outState.putString(ESTADO_CAPTURA_PENDENTE, capturaPendente);
    }

    private void buscarCep() {
        String numeroCep = cep.getText().toString().replaceAll("[^0-9]", "");

        if (numeroCep.length() != 8) {
            cep.setError("Digite um CEP com 8 números");
            return;
        }

        mostrarCarregandoCep(true);
        txtStatusCep.setText("");

        executor.execute(() -> {
            String mensagem;
            Endereco endereco = null;

            try {
                endereco = ViaCepService.buscarEndereco(numeroCep);
                mensagem = "ENDEREÇO ENCONTRADO";
            } catch (ViaCepService.CepException e) {
                mensagem = e.getMessage();
            } catch (IOException e) {
                mensagem = "Falha de conexão. Verifique a internet.";
            } catch (JSONException e) {
                mensagem = "Resposta inválida do servidor.";
            }

            Endereco resultadoEndereco = endereco;
            String resultadoMensagem = mensagem;

            handlerTela.post(() -> {
                mostrarCarregandoCep(false);
                txtStatusCep.setText(resultadoMensagem);

                if (resultadoEndereco != null) {
                    local.setText(resultadoEndereco.formatado());
                }
            });
        });
    }

    private void mostrarCarregandoCep(boolean carregando) {
        progressoCep.setVisibility(carregando ? View.VISIBLE : View.GONE);
        btnBuscarCep.setEnabled(!carregando);
    }

    private void verificarPermissao(String tipoCaptura) {
        capturaPendente = tipoCaptura;

        if (temPermissaoCamera()) {
            executarCapturaPendente();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            mostrarExplicacao();
        } else {
            permissaoCameraLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private boolean temPermissaoCamera() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void atualizarStatusPermissao() {
        if (txtPermissaoCamera == null) return;

        if (temPermissaoCamera()) {
            txtPermissaoCamera.setText("CÂMERA: PERMISSÃO CONCEDIDA");
            txtPermissaoCamera.setTextColor(0xFF3C7D23);
        } else {
            txtPermissaoCamera.setText("CÂMERA: PERMISSÃO NÃO CONCEDIDA");
            txtPermissaoCamera.setTextColor(0xFFB94932);
        }
    }

    private void mostrarExplicacao() {
        new AlertDialog.Builder(this)
                .setTitle("Precisamos da câmera")
                .setMessage("A câmera é usada para registrar a foto ou o vídeo do item perdido ou encontrado.")
                .setPositiveButton("Continuar", (dialogo, botao) ->
                        permissaoCameraLauncher.launch(Manifest.permission.CAMERA))
                .setNegativeButton("Agora não", null)
                .show();
    }

    private void mostrarDialogoConfiguracoes() {
        new AlertDialog.Builder(this)
                .setTitle("Permissão negada")
                .setMessage("Para registrar fotos e vídeos, ative a permissão da câmera nas Configurações do app.")
                .setPositiveButton("Abrir Configurações", (dialogo, botao) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.fromParts("package", getPackageName(), null));
                    startActivity(intent);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void executarCapturaPendente() {
        if (capturaPendente == null || capturaPendente.isEmpty()) return;
        String tipoCaptura = capturaPendente;
        capturaPendente = "";
        iniciarCaptura(tipoCaptura);
    }

    private void iniciarCaptura(String tipo) {
        tipoMidia = tipo;
        File pasta = getExternalFilesDir(
                "FOTO".equals(tipo)
                        ? Environment.DIRECTORY_PICTURES
                        : Environment.DIRECTORY_MOVIES
        );

        if (pasta == null) {
            Toast.makeText(this, "Não foi possível acessar a pasta de mídia", Toast.LENGTH_SHORT).show();
            return;
        }

        String carimbo = new SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
        ).format(new Date());

        arquivoAtual = new File(
                pasta,
                tipo + "_" + carimbo + ("FOTO".equals(tipo) ? ".jpg" : ".mp4")
        );

        Uri uri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                arquivoAtual
        );

        try {
            if ("FOTO".equals(tipo)) {
                fotoLauncher.launch(uri);
            } else {
                videoLauncher.launch(uri);
            }
        } catch (ActivityNotFoundException e) {
            if (arquivoAtual.exists()) arquivoAtual.delete();
            arquivoAtual = null;
            tipoMidia = "";
            Toast.makeText(this, "Nenhum app de câmera encontrado", Toast.LENGTH_LONG).show();
        }
    }

    private void tratarResultado(boolean ok) {
        if (ok && arquivoAtual != null && arquivoAtual.exists() && arquivoAtual.length() > 0) {
            txtMidia.setText(tipoMidia + " capturado(a): " + arquivoAtual.getName());
        } else {
            if (arquivoAtual != null && arquivoAtual.exists()) {
                arquivoAtual.delete();
            }
            arquivoAtual = null;
            tipoMidia = "";
            txtMidia.setText("Captura cancelada");
        }
    }

    private void salvar() {
        String n = nome.getText().toString().trim();

        if (TextUtils.isEmpty(n)) {
            nome.setError("Informe o nome do item");
            return;
        }

        ItemAchado item = new ItemAchado(
                n,
                descricao.getText().toString().trim(),
                local.getText().toString().trim(),
                data.getText().toString().trim(),
                tipo.getSelectedItem().toString(),
                tipoMidia,
                arquivoAtual == null ? "" : arquivoAtual.getAbsolutePath()
        );

        long id = db.inserir(item);

        if (id != -1) {
            Toast.makeText(this, "Item salvo com sucesso", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erro ao salvar", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
