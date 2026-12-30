package com.freefire.ultralite;

import android.os.RemoteException;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Shizuku UserService. Runs as shell (or root) and applies Android Game Mode.
 */
public class CommandService extends ICommandService.Stub {

    public CommandService() {
        super();
    }

    @Override
    public String setGameMode(String mode, String packageName) throws RemoteException {
        if (!("performance".equals(mode) || "standard".equals(mode))) {
            return "ERRO: modo nao permitido.";
        }
        if (!("com.dts.freefireth".equals(packageName)
                || "com.dts.freefiremax".equals(packageName))) {
            return "ERRO: pacote nao permitido.";
        }

        int sdk = android.os.Build.VERSION.SDK_INT;
        if (sdk < 31) {
            return "INCOMPATIVEL: Game Mode requer Android 12 ou superior. Android API: " + sdk;
        }

        File cmd = new File("/system/bin/cmd");
        if (!cmd.exists() || !cmd.canExecute()) {
            return "ERRO DO SISTEMA: /system/bin/cmd nao existe ou nao pode ser executado.";
        }

        String supportedModes = inspectSupportedModes(cmd, packageName);
        Process process = null;
        final AtomicReference<String> output = new AtomicReference<>("");
        Thread readerThread = null;
        try {
            process = new ProcessBuilder(
                    cmd.getAbsolutePath(), "game", "mode", mode, packageName)
                    .redirectErrorStream(true)
                    .start();

            final Process running = process;
            readerThread = new Thread(() -> {
                StringBuilder text = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(running.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (text.length() < 6000) text.append(line).append('\n');
                    }
                } catch (Exception ignored) { }
                output.set(text.toString().trim());
            }, "ultra-lite-command-output");
            readerThread.start();

            if (!process.waitFor(12, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return "TEMPO ESGOTADO: o Android nao respondeu ao comando Game Mode.";
            }
            readerThread.join(1500);

            int exitCode = process.exitValue();
            String details = output.get();
            StringBuilder message = new StringBuilder();
            message.append(exitCode == 0 ? "COMANDO CONCLUIDO" : "ANDROID RECUSOU O COMANDO");
            message.append("\nPacote: ").append(packageName);
            message.append("\nModo solicitado: ").append(mode);
            message.append("\nCodigo de saida: ").append(exitCode);
            message.append("\nAndroid API: ").append(sdk);
            message.append("\nUID do servico: ").append(android.os.Process.myUid());
            if (!supportedModes.isEmpty()) message.append("\nModos informados pelo Android: ").append(supportedModes);
            if (!details.isEmpty()) message.append("\nResposta: ").append(details);
            else message.append("\nResposta do sistema vazia.");
            if (exitCode != 0) {
                message.append("\nO servico Shizuku executou, mas o Android nao aceitou o modo para este jogo.");
            }
            return message.toString();
        } catch (Exception exception) {
            return "FALHA AO EXECUTAR O COMANDO: "
                    + exception.getClass().getSimpleName() + ": " + exception.getMessage();
        } finally {
            if (process != null && process.isAlive()) process.destroyForcibly();
        }
    }


    /**
     * Reads the modes the Android GameManager reports for this package.
     * This is diagnostic only: it does not change device configuration.
     */
    private String inspectSupportedModes(File cmd, String packageName) {
        Process diagnostic = null;
        try {
            diagnostic = new ProcessBuilder(
                    cmd.getAbsolutePath(), "game", "list-modes", packageName)
                    .redirectErrorStream(true)
                    .start();
            if (!diagnostic.waitFor(5, TimeUnit.SECONDS)) {
                diagnostic.destroyForcibly();
                return "consulta list-modes excedeu 5 segundos";
            }
            String text;
            try (java.io.InputStream in = diagnostic.getInputStream()) {
                text = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim();
            }
            return "codigo " + diagnostic.exitValue() + (text.isEmpty() ? " (sem detalhes)" : ": " + text);
        } catch (Exception e) {
            return "consulta indisponivel: " + e.getClass().getSimpleName() + ": " + e.getMessage();
        } finally {
            if (diagnostic != null && diagnostic.isAlive()) diagnostic.destroyForcibly();
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
