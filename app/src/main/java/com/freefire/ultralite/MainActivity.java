package com.freefire.ultralite;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import rikka.shizuku.Shizuku;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private static final int REQ = 701;
    private TextView status;
    private TextView log;

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
            (requestCode, grantResult) -> runOnUiThread(() -> {
                if (requestCode == REQ) {
                    refresh();
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        status.setText("Autorizacao do Shizuku nao concedida.");
                    }
                }
            });

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Shizuku.addRequestPermissionResultListener(permissionListener);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 32, 28, 24);
        root.setBackgroundColor(Color.rgb(12, 18, 28));

        TextView title = new TextView(this);
        title.setText("FREEFIRE ULTRA LITE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Otimizacao auxiliar • Android + Shizuku");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 24);
        root.addView(subtitle);

        status = new TextView(this);
        status.setTextColor(Color.YELLOW);
        root.addView(status);

        addButton(root, "Conectar / solicitar Shizuku", this::connect);
        addButton(root, "Ativar desempenho — Free Fire",
                () -> apply("com.dts.freefireth", "performance"));
        addButton(root, "Ativar desempenho — Free Fire MAX",
                () -> apply("com.dts.freefiremax", "performance"));
        addButton(root, "Restaurar modo padrao (ambos)", this::restore);

        TextView note = new TextView(this);
        note.setText("O modo desempenho depende do suporte do Android e do fabricante. Este app nao altera arquivos internos do jogo.");
        note.setTextColor(Color.LTGRAY);
        note.setPadding(0, 18, 0, 12);
        root.addView(note);

        log = new TextView(this);
        log.setTextColor(Color.WHITE);
        log.setTextSize(13);
        root.addView(log);

        setContentView(root);
        refresh();
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }

    private void addButton(LinearLayout root, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(view -> action.run());
        root.addView(button);
    }

    private void refresh() {
        if (!Shizuku.pingBinder()) {
            status.setText("Shizuku nao conectado. Inicie o servico no app Shizuku.");
            return;
        }
        boolean granted = Shizuku.checkSelfPermission()
                == PackageManager.PERMISSION_GRANTED;
        status.setText(granted
                ? "Shizuku conectado e autorizado."
                : "Shizuku conectado — autorizacao necessaria.");
    }

    private void connect() {
        if (!Shizuku.pingBinder()) {
            status.setText("Abra o Shizuku e inicie o servico primeiro.");
            return;
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            refresh();
            return;
        }
        Shizuku.requestPermission(REQ);
    }

    private void apply(String packageName, String mode) {
        runShell("cmd game mode " + mode + " " + packageName);
    }

    private void restore() {
        runShell("cmd game mode standard com.dts.freefireth; "
                + "cmd game mode standard com.dts.freefiremax");
    }

    private void runShell(String command) {
        if (!Shizuku.pingBinder()
                || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            status.setText("Conecte e autorize o Shizuku antes.");
            return;
        }

        log.setText("Executando comando...");
        new Thread(() -> {
            String result;
            try {
                Process process = Shizuku.newProcess(
                        new String[]{"sh", "-c", command}, null, null);
                StringBuilder output = new StringBuilder();
                try (BufferedReader stdout = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));
                     BufferedReader stderr = new BufferedReader(
                        new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    while ((line = stdout.readLine()) != null) {
                        output.append(line).append('\n');
                    }
                    while ((line = stderr.readLine()) != null) {
                        output.append(line).append('\n');
                    }
                }
                int exitCode = process.waitFor();
                result = "Codigo: " + exitCode + "\n" + output;
                if (output.length() == 0) {
                    result += "O sistema nao retornou detalhes. Verifique se o modo e suportado.";
                }
            } catch (Exception exception) {
                result = "Falha: " + exception.getMessage();
            }
            String finalResult = result;
            runOnUiThread(() -> log.setText(finalResult));
        }).start();
    }
}
