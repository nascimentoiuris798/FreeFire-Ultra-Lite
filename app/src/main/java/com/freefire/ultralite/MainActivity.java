package com.freefire.ultralite;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Gravity;
import android.graphics.Color;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQ = 701;
    private TextView status;
    private TextView log;
    private ICommandService commandService;
    private String pendingPackage;
    private String pendingMode;
    private boolean serviceBinding;

    private final Shizuku.UserServiceArgs serviceArgs =
            new Shizuku.UserServiceArgs(new ComponentName(
                    "com.freefire.ultralite", CommandService.class.getName()))
                    .daemon(false)
                    .tag("freefire-ultralite-command")
                    .version(1);

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            runOnUiThread(() -> {
                commandService = ICommandService.Stub.asInterface(binder);
                serviceBinding = false;
                status.setText("Shizuku conectado; servico auxiliar pronto.");
                if (pendingPackage != null && pendingMode != null) {
                    String packageName = pendingPackage;
                    String mode = pendingMode;
                    pendingPackage = null;
                    pendingMode = null;
                    executeMode(packageName, mode);
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            runOnUiThread(() -> {
                commandService = null;
                serviceBinding = false;
                status.setText("Servico Shizuku desconectado.");
            });
        }
    };

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
            (requestCode, grantResult) -> runOnUiThread(() -> {
                if (requestCode == REQ) {
                    refresh();
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        connectCommandService();
                    } else {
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
        if (serviceBinding) {
            try {
                Shizuku.unbindUserService(serviceArgs, serviceConnection, true);
            } catch (Exception ignored) {
            }
        }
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
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(REQ);
            return;
        }
        connectCommandService();
    }

    private void connectCommandService() {
        if (commandService != null || serviceBinding) return;
        try {
            serviceBinding = true;
            status.setText("Conectando servico auxiliar...");
            Shizuku.bindUserService(serviceArgs, serviceConnection);
        } catch (Exception exception) {
            serviceBinding = false;
            status.setText("Falha ao iniciar servico: " + exception.getMessage());
        }
    }

    private void apply(String packageName, String mode) {
        if (commandService == null) {
            pendingPackage = packageName;
            pendingMode = mode;
            connect();
            return;
        }
        executeMode(packageName, mode);
    }

    private void restore() {
        if (commandService == null) {
            pendingPackage = "both";
            pendingMode = "standard";
            connect();
            return;
        }
        executeMode("com.dts.freefireth", "standard");
        executeMode("com.dts.freefiremax", "standard");
    }

    private void executeMode(String packageName, String mode) {
        if (commandService == null) {
            log.setText("Servico auxiliar ainda nao esta pronto.");
            return;
        }
        new Thread(() -> {
            try {
                String result;
                if ("both".equals(packageName)) {
                    result = commandService.setGameMode("standard", "com.dts.freefireth")
                            + "\n" + commandService.setGameMode("standard", "com.dts.freefiremax");
                } else {
                    result = commandService.setGameMode(mode, packageName);
                }
                String finalResult = result;
                runOnUiThread(() -> log.setText(finalResult));
            } catch (Exception exception) {
                String message = "Falha: " + exception.getMessage();
                runOnUiThread(() -> log.setText(message));
            }
        }).start();
    }
}
