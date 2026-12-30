package com.freefire.ultralite;

import android.os.RemoteException;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Shizuku UserService. Runs with Shizuku's shell-level privileges.
 * Configures Android Game Mode only for the two explicitly allowed game packages.
 */
public class CommandService extends ICommandService.Stub {

    public CommandService() { super(); }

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

        String configResult = "Nao alterada (modo padrao solicitado).";
        if ("performance".equals(mode)) {
            configResult = ensurePerformanceOverlay(packageName);
        }

        String supportedModes = inspectSupportedModes(cmd, packageName);
        CommandResult result = runCommand(12, cmd.getAbsolutePath(),
                "game", "mode", mode, packageName);

        StringBuilder message = new StringBuilder();
        message.append(result.exitCode == 0 ? "COMANDO CONCLUIDO" : "ANDROID RECUSOU O COMANDO");
        message.append("\nPacote: ").append(packageName);
        message.append("\nModo solicitado: ").append(mode);
        message.append("\nCodigo de saida: ").append(result.exitCode);
        message.append("\nAndroid API: ").append(sdk);
        message.append("\nUID do servico: ").append(android.os.Process.myUid());
        if ("performance".equals(mode)) {
            message.append("\nConfiguracao Game Mode: ").append(configResult);
        }
        if (!supportedModes.isEmpty()) {
            message.append("\nModos informados pelo Android: ").append(supportedModes);
        }
        if (!result.output.isEmpty()) {
            message.append("\nResposta: ").append(result.output);
        } else {
            message.append("\nResposta do sistema vazia.");
        }
        if (result.exitCode != 0) {
            message.append("\nO servico Shizuku executou, mas o Android nao confirmou a ativacao do modo.");
        }
        return message.toString();
    }

    @Override
    public String rebootDevice() throws RemoteException {
        File reboot = new File("/system/bin/reboot");
        if (!reboot.exists() || !reboot.canExecute()) {
            return "REINICIALIZACAO INDISPONIVEL: /system/bin/reboot nao pode ser executado neste aparelho.";
        }
        CommandResult result = runCommand(4, reboot.getAbsolutePath());
        if (result.exitCode == 0) return "Comando de reinicializacao aceito pelo Android. O aparelho deve reiniciar em instantes.";
        return "O Android recusou a reinicializacao. Codigo: " + result.exitCode
                + (result.output.isEmpty() ? "" : "\nResposta: " + result.output);
    }

    /**
     * Android AOSP documents device_config game_overlay as a way to expose
     * Game Mode interventions for a package. Preserve any existing config.
     * A conservative 0.9 scale is used only when no performance entry exists.
     */
    private String ensurePerformanceOverlay(String packageName) {
        File deviceConfig = new File("/system/bin/device_config");
        if (!deviceConfig.exists() || !deviceConfig.canExecute()) {
            return "device_config indisponivel neste firmware; comando normal sera tentado.";
        }

        CommandResult get = runCommand(5, deviceConfig.getAbsolutePath(),
                "get", "game_overlay", packageName);
        if (get.exitCode != 0) {
            return "nao foi possivel consultar configuracao atual: " + get.output
                    + "; comando normal sera tentado.";
        }

        String current = get.output.trim();
        if ("null".equalsIgnoreCase(current) || current.isEmpty()) {
            current = "";
        }

        if (current.matches("(?s).*(^|:)mode=2(?:,|$).*")) {
            return "ja existe uma configuracao Performance; mantida sem sobrescrever: " + current;
        }

        String updated = current.isEmpty()
                ? "mode=2,downscaleFactor=0.9"
                : current + ":mode=2,downscaleFactor=0.9";

        CommandResult put = runCommand(5, deviceConfig.getAbsolutePath(),
                "put", "game_overlay", packageName, updated);
        if (put.exitCode != 0) {
            return "Android nao permitiu cadastrar intervencao: " + put.output
                    + "; comando normal sera tentado.";
        }

        CommandResult verify = runCommand(5, deviceConfig.getAbsolutePath(),
                "get", "game_overlay", packageName);
        if (verify.exitCode == 0 && updated.equals(verify.output.trim())) {
            return "cadastrada e confirmada: " + updated
                    + " (escala 90%, configuracao preserva entradas anteriores).";
        }
        return "comando de cadastro executado, mas leitura de confirmacao divergiu: "
                + verify.output;
    }

    private String inspectSupportedModes(File cmd, String packageName) {
        CommandResult r = runCommand(5, cmd.getAbsolutePath(),
                "game", "list-modes", packageName);
        return "codigo " + r.exitCode + (r.output.isEmpty() ? " (sem detalhes)" : ": " + r.output);
    }

    private static final class CommandResult {
        final int exitCode;
        final String output;
        CommandResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output == null ? "" : output;
        }
    }

    private CommandResult runCommand(int timeoutSeconds, String... command) {
        Process process = null;
        final AtomicReference<String> output = new AtomicReference<>("");
        Thread readerThread = null;
        try {
            process = new ProcessBuilder(command).redirectErrorStream(true).start();
            final Process running = process;
            readerThread = new Thread(() -> {
                StringBuilder text = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(running.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (text.length() < 6000) text.append(line).append('\n');
                    }
                } catch (Exception ignored) { }
                output.set(text.toString().trim());
            }, "ultra-lite-command-output");
            readerThread.start();

            if (!process.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return new CommandResult(124, "tempo esgotado apos " + timeoutSeconds + " segundos");
            }
            readerThread.join(1500);
            return new CommandResult(process.exitValue(), output.get());
        } catch (Exception e) {
            return new CommandResult(125, e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally {
            if (process != null && process.isAlive()) process.destroyForcibly();
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
