package com.resolutionfirepro.app;

import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private TextView status;
    private int largura = 720;
    private int altura = 1600;
    private int densidade = 320;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences("config", MODE_PRIVATE);
        largura = prefs.getInt("largura", 720);
        altura = prefs.getInt("altura", 1600);
        densidade = prefs.getInt("densidade", 320);

        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setPadding(48, 64, 48, 48);
        tela.setBackgroundColor(Color.parseColor("#0D0D12"));

        TextView titulo = texto("Resolution Fire Pro", 28, "#FFFFFF");
        titulo.setGravity(Gravity.CENTER);
        tela.addView(titulo);

        TextView subtitulo = texto(
                "Tela esticada pro Free Fire", 16, "#FF7A00");
        subtitulo.setGravity(Gravity.CENTER);
        tela.addView(subtitulo);

        status = texto("", 15, "#CCCCCC");
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 40, 0, 20);
        tela.addView(status);

        tela.addView(botao("Leve  •  720 x 1600", v ->
                escolher(720, 1600, 320)));
        tela.addView(botao("Média  •  600 x 1333", v ->
                escolher(600, 1333, 280)));
        tela.addView(botao("Forte  •  540 x 1200", v ->
                escolher(540, 1200, 240)));

        tela.addView(botao("▶  APLICAR AGORA", v -> {
            if (pronto()) {
                ResolutionManager.aplicar(largura, altura, densidade);
                aviso("Resolução aplicada!");
            }
        }));

        tela.addView(botao("↩  VOLTAR AO NORMAL", v -> {
            if (pronto()) {
                ResolutionManager.restaurar();
                aviso("Tela restaurada!");
            }
        }));

        tela.addView(botao("👁  ATIVAR VIGIA AUTOMÁTICO", v -> {
            if (!pronto()) return;
            if (!temAcessoUso()) {
                aviso("Libera o acesso de uso pro app");
                startActivity(new Intent(
                        Settings.ACTION_USAGE_ACCESS_SETTINGS));
                return;
            }
            startService(new Intent(this, MonitorService.class));
            aviso("Vigia ativado! Abre o Free Fire");
        }));

        tela.addView(botao("⏹  DESATIVAR VIGIA", v -> {
            stopService(new Intent(this, MonitorService.class));
            if (pronto()) ResolutionManager.restaurar();
            aviso("Vigia desativado");
        }));

        ScrollView rolagem = new ScrollView(this);
        rolagem.addView(tela);
        setContentView(rolagem);
        atualizarStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarStatus();
    }

    private void escolher(int l, int a, int d) {
        largura = l;
        altura = a;
        densidade = d;
        getSharedPreferences("config", MODE_PRIVATE).edit()
                .putInt("largura", l)
                .putInt("altura", a)
                .putInt("densidade", d)
                .apply();
        atualizarStatus();
    }

    private boolean pronto() {
        if (!ResolutionManager.shizukuDisponivel()) {
            aviso("Abre o Shizuku e inicia ele primeiro");
            return false;
        }
        if (!ResolutionManager.temPermissao()) {
            ResolutionManager.pedirPermissao(1);
            aviso("Aceita a permissão do Shizuku");
            return false;
        }
        return true;
    }

    private boolean temAcessoUso() {
        AppOpsManager ops = (AppOpsManager)
                getSystemService(Context.APP_OPS_SERVICE);
        int modo = ops.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
        return modo == AppOpsManager.MODE_ALLOWED;
    }

    private void atualizarStatus() {
        if (status == null) return;
        String shizuku = ResolutionManager.shizukuDisponivel()
                ? "Shizuku: ligado ✅" : "Shizuku: desligado ❌";
        status.setText(shizuku + "\nEscolhida: " + largura
                + " x " + altura + "  •  DPI " + densidade);
    }

    private TextView texto(String valor, int tamanho, String cor) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(Color.parseColor(cor));
        return t;
    }

    private Button botao(String valor,
                         android.view.View.OnClickListener acao) {
        Button b = new Button(this);
        b.setText(valor);
        b.setTextSize(17);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor("#1E1E28"));
        b.setPadding(24, 36, 24, 36);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 14, 0, 14);
        b.setLayoutParams(params);
        b.setOnClickListener(acao);
        return b;
    }

    private void aviso(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }
}
