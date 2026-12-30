package com.freefire.ultralite;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.content.Context;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQ = 701;
    private TextView status, result;
    private ICommandService commandService;
    private String pendingPackage, pendingMode;
    private boolean serviceBinding;
    private boolean pendingReboot;

    private final Shizuku.UserServiceArgs serviceArgs =
        new Shizuku.UserServiceArgs(new ComponentName("com.freefire.ultralite", CommandService.class.getName()))
            .daemon(false).tag("freefire-ultralite-command").processNameSuffix("command").version(6);

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            runOnUiThread(() -> {
                commandService = ICommandService.Stub.asInterface(binder);
                serviceBinding = false;
                refresh();
                if (pendingReboot) { pendingReboot = false; requestDeviceReboot(); }
                if (pendingPackage != null && pendingMode != null) {
                    String p = pendingPackage, m = pendingMode;
                    pendingPackage = null; pendingMode = null;
                    if ("both".equals(p)) restore(); else executeMode(p, m);
                }
            });
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            runOnUiThread(() -> { commandService = null; serviceBinding = false; refresh(); });
        }
    };

    private final Shizuku.OnBinderReceivedListener binderReceivedListener = () -> runOnUiThread(() -> {
        refresh();
        if (result != null) result.setText("Shizuku detectado. Toque em conectar para iniciar o servico auxiliar.");
    });

    private final Shizuku.OnBinderDeadListener binderDeadListener = () -> runOnUiThread(() -> {
        commandService = null;
        serviceBinding = false;
        if (status != null) status.setText("Conexao Shizuku perdida. Reinicie o servico no app Shizuku.");
        if (result != null) result.setText("O Binder do Shizuku foi desconectado.");
    });

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> runOnUiThread(() -> {
            if (requestCode == REQ) {
                refresh();
                if (grantResult == PackageManager.PERMISSION_GRANTED) connectCommandService();
                else { status.setText("Permissao Shizuku nao concedida."); if (result != null) result.setText("Sem permissao: autorize o Ultra Lite dentro do Shizuku e tente novamente."); }
            }
        });

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 13, 24));
        getWindow().setNavigationBarColor(Color.rgb(8, 13, 24));
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 702);
        }
        Shizuku.addRequestPermissionResultListener(permissionListener);
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener);
        Shizuku.addBinderDeadListener(binderDeadListener);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(24), dp(22), dp(24));
        root.setBackgroundColor(Color.rgb(8, 13, 24));
        scroll.addView(root);

        LinearLayout hero = new LinearLayout(this);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        TextView avatar = new TextView(this);
        avatar.setText("UL");
        avatar.setTextColor(Color.WHITE);
        avatar.setTextSize(21);
        avatar.setTypeface(Typeface.DEFAULT_BOLD);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(0, 220, 180), Color.rgb(36, 102, 255)});
        circle.setShape(GradientDrawable.OVAL);
        avatar.setBackground(circle);
        hero.addView(avatar, new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(14), 0, 0, 0);
        TextView title = label("ULTRA LITE", 23, Color.WHITE, true);
        TextView sub = label("GAME PERFORMANCE CENTER", 10, Color.rgb(115, 202, 218), true);
        titles.addView(title); titles.addView(sub);
        hero.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(hero);

        TextView tagline = label("Painel leve para preparar seu Free Fire.", 14, Color.LTGRAY, false);
        tagline.setPadding(0, dp(14), 0, dp(18));
        root.addView(tagline);

        LinearLayout statusCard = card();
        TextView statusTitle = label("STATUS DO SISTEMA", 11, Color.rgb(115, 202, 218), true);
        statusCard.addView(statusTitle);
        status = label("Verificando Shizuku...", 14, Color.WHITE, true);
        status.setPadding(0, dp(8), 0, 0);
        statusCard.addView(status);
        root.addView(statusCard);

        TextView games = label("ESCOLHA SEU JOGO", 12, Color.rgb(175, 190, 215), true);
        games.setPadding(0, dp(22), 0, dp(8));
        root.addView(games);
        addAction(root, "FREE FIRE", "Ativar perfil de desempenho", () -> apply("com.dts.freefireth", "performance"));
        addAction(root, "FREE FIRE MAX", "Ativar perfil de desempenho", () -> apply("com.dts.freefiremax", "performance"));

        Button connect = button("CONECTAR / AUTORIZAR SHIZUKU", true);
        connect.setOnClickListener(v -> connect());
        root.addView(connect, matchWrap());

        Button restore = button("RESTAURAR MODO PADRÃO", false);
        restore.setOnClickListener(v -> restore());
        root.addView(restore, matchWrap());
        LinearLayout adbCard = card();
        adbCard.addView(label("DEPURAÇÃO SEM FIO (ADB)", 13, Color.rgb(115, 202, 218), true));
        TextView adbInfo = label("Conexão automática: o app encontra o serviço ADB Wi-Fi sozinho. Você só precisa ativar a Depuração sem fio e informar o código de pareamento do Android. Depois, o Ultra Lite conecta e mostra uma notificação enquanto o serviço estiver ativo.", 12, Color.LTGRAY, false);
        adbInfo.setPadding(0, dp(8), 0, dp(10));
        adbCard.addView(adbInfo);
        Button adbSettings = button("ABRIR CONFIGURAÇÕES ADB WI-FI", true);
        adbSettings.setOnClickListener(v -> openWirelessDebuggingSettings());
        adbCard.addView(adbSettings, matchWrap());
        Button adbPair = button("CONECTAR ADB WI-FI AUTOMATICAMENTE", false);
        adbPair.setOnClickListener(v -> showAdbPairingAssistant());
        LinearLayout.LayoutParams adbPairParams = matchWrap(); adbPairParams.topMargin = dp(8);
        adbCard.addView(adbPair, adbPairParams);
        LinearLayout.LayoutParams ap = matchWrap(); ap.topMargin = dp(14);
        root.addView(adbCard, ap);

        Button reboot = button("REINICIAR CELULAR", false);
        reboot.setOnClickListener(v -> confirmDeviceReboot());
        LinearLayout.LayoutParams bp = matchWrap(); bp.topMargin = dp(10);
        root.addView(reboot, bp);

        LinearLayout resultCard = card();
        TextView rt = label("RESULTADO", 11, Color.rgb(115, 202, 218), true);
        resultCard.addView(rt);
        result = label("Aguardando uma ação.", 13, Color.WHITE, false);
        result.setPadding(0, dp(8), 0, 0);
        resultCard.addView(result);
        LinearLayout.LayoutParams rp = matchWrap(); rp.topMargin = dp(16);
        root.addView(resultCard, rp);

        TextView foot = label("O Android precisa oferecer suporte ao modo de jogo. Este app nao altera arquivos do Free Fire nem garante aumento de FPS.", 11, Color.rgb(145, 155, 175), false);
        foot.setPadding(dp(2), dp(18), dp(2), dp(4));
        root.addView(foot);
        setContentView(scroll);
        refresh();
    }

    private void addAction(LinearLayout root, String name, String description, Runnable action) {
        LinearLayout box = card();
        TextView n = label(name, 16, Color.WHITE, true);
        TextView d = label(description, 12, Color.LTGRAY, false);
        d.setPadding(0, dp(5), 0, dp(10));
        box.addView(n); box.addView(d);
        Button b = button("OTIMIZAR AGORA", true);
        b.setOnClickListener(v -> action.run());
        box.addView(b, matchWrap());
        LinearLayout.LayoutParams p = matchWrap(); p.bottomMargin = dp(10);
        root.addView(box, p);
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(15), dp(16), dp(15));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(19, 29, 47)); bg.setCornerRadius(dp(17));
        bg.setStroke(dp(1), Color.rgb(37, 57, 82));
        box.setBackground(bg);
        return box;
    }

    private Button button(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(primary ? Color.rgb(5, 18, 28) : Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? Color.rgb(0, 220, 180) : Color.rgb(34, 48, 70));
        bg.setCornerRadius(dp(12));
        b.setBackground(bg);
        b.setAllCaps(false);
        return b;
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        Shizuku.removeBinderReceivedListener(binderReceivedListener);
        Shizuku.removeBinderDeadListener(binderDeadListener);
        if (serviceBinding) try { Shizuku.unbindUserService(serviceArgs, serviceConnection, true); } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        if (status == null) return;
        if (!Shizuku.pingBinder()) status.setText("Shizuku desconectado — inicie o servico no app Shizuku.");
        else status.setText(Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            ? "Shizuku conectado e autorizado." : "Shizuku conectado — falta autorizar.");
    }

    private void openWirelessDebuggingSettings() {
        try { startActivity(new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); }
        catch (Exception e) { if (result != null) result.setText("Nao consegui abrir as Opcoes do desenvolvedor: " + e.getMessage()); }
    }


    private void showAdbPairingAssistant() {
        if (android.os.Build.VERSION.SDK_INT < 30) {
            result.setText("Depuração sem fio com pareamento automático exige Android 11 ou superior.");
            return;
        }
        EditText code = new EditText(this);
        code.setSingleLine(true);
        code.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        code.setHint("Código de pareamento (6 dígitos)");
        new android.app.AlertDialog.Builder(this)
            .setTitle("Conectar ADB Wi-Fi")
            .setMessage("Ative a Depuração sem fio nas Opções do desenvolvedor e escolha 'Parear dispositivo com código'. O Ultra Lite vai localizar IP e porta automaticamente. Digite somente o código de seis dígitos.")
            .setView(code)
            .setNegativeButton("Cancelar", (d, w) -> d.dismiss())
            .setPositiveButton("CONECTAR", (d, w) -> {
                String pairingCode = code.getText().toString().trim();
                if (!pairingCode.matches("[0-9]{6}")) {
                    result.setText("Digite o código de seis dígitos exibido pelo Android.");
                    return;
                }
                discoverAndPairAdb(pairingCode);
            }).show();
    }

    private void discoverAndPairAdb(String code) {
        result.setText("Procurando automaticamente o serviço de pareamento ADB Wi-Fi...");
        new Thread(() -> {
            NsdManager nsd = (NsdManager) getSystemService(Context.NSD_SERVICE);
            if (nsd == null) {
                runOnUiThread(() -> result.setText("Este Android não disponibilizou a descoberta de serviços de rede."));
                return;
            }
            final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            final java.util.concurrent.atomic.AtomicReference<NsdServiceInfo> found = new java.util.concurrent.atomic.AtomicReference<>();
            final java.util.concurrent.atomic.AtomicReference<String> error = new java.util.concurrent.atomic.AtomicReference<>();
            final NsdManager.DiscoveryListener listener = new NsdManager.DiscoveryListener() {
                @Override public void onDiscoveryStarted(String type) {}
                @Override public void onServiceFound(NsdServiceInfo service) {
                    if ("_adb-tls-pairing._tcp.".equals(service.getServiceType()) ||
                        service.getServiceType().contains("_adb-tls-pairing")) {
                        nsd.resolveService(service, new NsdManager.ResolveListener() {
                            @Override public void onResolveFailed(NsdServiceInfo s, int e) {
                                error.set("Não foi possível localizar o serviço de pareamento (erro " + e + ").");
                                latch.countDown();
                            }
                            @Override public void onServiceResolved(NsdServiceInfo s) {
                                found.set(s);
                                latch.countDown();
                            }
                        });
                    }
                }
                @Override public void onServiceLost(NsdServiceInfo service) {}
                @Override public void onDiscoveryStopped(String type) {}
                @Override public void onStartDiscoveryFailed(String type, int e) {
                    error.set("Falha ao iniciar descoberta de rede (erro " + e + ").");
                    latch.countDown();
                    try { nsd.stopServiceDiscovery(this); } catch (Exception ignored) {}
                }
                @Override public void onStopDiscoveryFailed(String type, int e) {}
            };
            try {
                nsd.discoverServices("_adb-tls-pairing._tcp.", NsdManager.PROTOCOL_DNS_SD, listener);
                boolean ready = latch.await(25, java.util.concurrent.TimeUnit.SECONDS);
                try { nsd.stopServiceDiscovery(listener); } catch (Exception ignored) {}
                NsdServiceInfo service = found.get();
                if (!ready || service == null) {
                    String msg = error.get() != null ? error.get() :
                        "Serviço não encontrado. Deixe aberta a tela 'Parear dispositivo com código' e tente novamente.";
                    runOnUiThread(() -> result.setText(msg));
                    return;
                }
                String host = service.getHost().getHostAddress();
                int port = service.getPort();
                runOnUiThread(() -> result.setText("Serviço encontrado automaticamente. Fazendo pareamento seguro..."));
                boolean paired = UltraAdbConnectionManager.getInstance(this).pair(host, port, code);
                if (!paired) throw new java.io.IOException("O Android não confirmou o pareamento.");
                runOnUiThread(() -> result.setText("Pareamento autorizado. Conectando à sessão ADB automaticamente..."));
                boolean connected = UltraAdbConnectionManager.getInstance(this).connectTls(this, 20000);
                if (!connected && !UltraAdbConnectionManager.getInstance(this).isConnected())
                    throw new java.io.IOException("Pareamento concluído, mas a sessão ADB não conectou. Confira se a Depuração sem fio continua ativa.");
                android.content.Intent serviceIntent = new android.content.Intent(this, AdbStatusService.class);
                if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent);
                else startService(serviceIntent);
                runOnUiThread(() -> result.setText("ADB WI-FI CONECTADO! IP e portas foram encontrados automaticamente. A notificação do Ultra Lite indica que a conexão está ativa."));
            } catch (Exception e) {
                runOnUiThread(() -> result.setText("Falha na conexão ADB: " + e.getClass().getSimpleName() + ": " + e.getMessage()));
            }
        }, "ultra-lite-adb-discovery").start();
    }

    private void confirmDeviceReboot() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Reiniciar o celular?")
            .setMessage("O aparelho sera reiniciado. Salve seus arquivos antes de continuar.")
            .setNegativeButton("Cancelar", (d, w) -> d.dismiss())
            .setPositiveButton("Reiniciar", (d, w) -> {
                if (commandService != null) requestDeviceReboot();
                else { pendingReboot = true; connect(); }
            }).show();
    }

    private void requestDeviceReboot() {
        if (commandService == null) { if (result != null) result.setText("Shizuku nao esta conectado; nao foi possivel solicitar reinicializacao."); return; }
        if (result != null) result.setText("Solicitando reinicializacao ao Android...");
        new Thread(() -> {
            try {
                String message = commandService.rebootDevice();
                runOnUiThread(() -> { if (result != null) result.setText(message); });
            } catch (Exception e) {
                runOnUiThread(() -> { if (result != null) result.setText("Falha ao solicitar reinicializacao: " + e.getMessage()); });
            }
        }).start();
    }
    private void connect() {
        if (!Shizuku.pingBinder()) {
            try {
                if (UltraAdbConnectionManager.getInstance(this).isConnected()) {
                    status.setText("ADB Wi-Fi conectado e autorizado.");
                    if (pendingPackage != null && pendingMode != null) {
                        String p = pendingPackage, m = pendingMode;
                        pendingPackage = null; pendingMode = null;
                        if ("both".equals(p)) { executeAdbMode("com.dts.freefireth", "standard"); executeAdbMode("com.dts.freefiremax", "standard"); }
                        else executeAdbMode(p, m);
                    } else if (result != null) result.setText("Usando a conexão ADB Wi-Fi autorizada.");
                    return;
                }
            } catch (Exception ignored) {}
            status.setText("Shizuku e ADB Wi-Fi desconectados.");
            if (result != null) result.setText("Conecte pelo Shizuku ou use 'Conectar ADB Wi-Fi automaticamente' para autorizar este aparelho.");
            return;
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) { if (result != null) result.setText("Aguardando autorizacao do Shizuku..."); Shizuku.requestPermission(REQ); return; }
        connectCommandService();
    }

    private void connectCommandService() {
        if (!Shizuku.pingBinder()) {
            serviceBinding = false;
            if (result != null) result.setText("Shizuku desconectado. Inicie o servico Shizuku e tente novamente.");
            return;
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            serviceBinding = false;
            if (result != null) result.setText("Permissao Shizuku ausente. Autorize o Ultra Lite no Shizuku.");
            return;
        }
        if (commandService != null || serviceBinding) return;
        try {
            serviceBinding = true; status.setText("Conectando servico auxiliar..."); if (result != null) result.setText("Conectando ao servico de desempenho...");
            Shizuku.bindUserService(serviceArgs, serviceConnection);
        } catch (Throwable e) { serviceBinding = false; status.setText("Falha ao conectar: " + e.getMessage()); if (result != null) result.setText("Falha ao iniciar o servico: " + e.getMessage()); }
    }

    private String installedGameName(String pkg) {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(pkg, 0);
            CharSequence label = getPackageManager().getApplicationLabel(info);
            return label == null ? pkg : label.toString();
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private void apply(String pkg, String mode) {
        String gameName = installedGameName(pkg);
        if (gameName == null) {
            if (result != null) result.setText("JOGO NAO ENCONTRADO: este pacote do Free Fire nao esta instalado. Instale o jogo oficial e tente novamente.\nPacote verificado: " + pkg);
            return;
        }
        if (result != null) result.setText("Jogo detectado: " + gameName + "\nPacote: " + pkg + "\nVerificando Shizuku e preparando o comando...");
        if (commandService == null) {
            pendingPackage = pkg;
            pendingMode = mode;
            connect();
            return;
        }
        executeMode(pkg, mode);
    }

    private void openGame(String pkg) {
        try {
            android.content.Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch == null) {
                result.setText("Modo enviado ao Android, mas nao encontrei uma tela de inicio para o jogo. Abra-o manualmente.");
                return;
            }
            launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        } catch (Exception e) {
            result.setText("Comando enviado. Nao consegui abrir o jogo automaticamente: " + e.getMessage());
        }
    }

    private void restore() {
        if (commandService == null) { pendingPackage = "both"; pendingMode = "standard"; connect(); return; }
        executeMode("com.dts.freefireth", "standard");
        executeMode("com.dts.freefiremax", "standard");
    }

    private void executeAdbMode(String pkg, String mode) {
        if (android.os.Build.VERSION.SDK_INT < 30) {
            result.setText("ADB Wi-Fi exige Android 11 ou superior.");
            return;
        }
        result.setText("Enviando comando pelo ADB Wi-Fi...");
        new Thread(() -> {
            try {
                UltraAdbConnectionManager manager = UltraAdbConnectionManager.getInstance(this);
                if (!manager.isConnected()) throw new java.io.IOException("ADB Wi-Fi não está conectado. Faça o pareamento primeiro.");
                String command = "shell:cmd game mode " + mode + " " + pkg;
                io.github.muntashirakon.adb.AdbStream stream = manager.openStream(command);
                java.io.InputStream input = stream.openInputStream();
                java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                stream.close();
                String response = output.toString("UTF-8").trim();
                runOnUiThread(() -> {
                    result.setText("Resposta do Android via ADB: " + (response.isEmpty() ? "comando enviado; sem texto de retorno." : response));
                    if ("performance".equals(mode)) openGame(pkg);
                });
            } catch (Exception e) {
                runOnUiThread(() -> result.setText("Falha no comando ADB: " + e.getClass().getSimpleName() + ": " + e.getMessage()));
            }
        }, "ultra-lite-adb-command").start();
    }

    private void executeMode(String pkg, String mode) {
        if (commandService == null) {
            try {
                if (UltraAdbConnectionManager.getInstance(this).isConnected()) { executeAdbMode(pkg, mode); return; }
            } catch (Exception ignored) {}
            result.setText("Serviço indisponível. Conecte o Shizuku ou autorize o ADB Wi-Fi.");
            return;
        }
        result.setText("Enviando comando ao Android...");
        new Thread(() -> {
            try {
                String r = commandService.setGameMode(mode, pkg);
                runOnUiThread(() -> {
                    result.setText(r);
                    if ("performance".equals(mode)) {
                        result.append("\nAbrindo o jogo detectado...");
                        openGame(pkg);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> result.setText("Falha: " + e.getMessage()));
            }
        }).start();
    }
}