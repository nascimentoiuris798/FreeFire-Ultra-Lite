package com.freefire.ultralite;

import android.os.RemoteException;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class CommandService extends ICommandService.Stub {

    public CommandService() {
        super();
    }

    @Override
    public String setGameMode(String mode, String packageName) throws RemoteException {
        if (!("performance".equals(mode) || "standard".equals(mode))) {
            return "Modo nao permitido.";
        }
        if (!("com.dts.freefireth".equals(packageName)
                || "com.dts.freefiremax".equals(packageName))) {
            return "Pacote nao permitido.";
        }

        try {
            Process process = new ProcessBuilder(
                    "cmd", "game", "mode", mode, packageName)
                    .redirectErrorStream(true)
                    .start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }

            int exitCode = process.waitFor();
            String message = "Pacote: " + packageName
                    + "\nModo: " + mode
                    + "\nCodigo: " + exitCode;
            if (output.length() > 0) {
                message += "\n" + output;
            } else {
                message += "\nO sistema nao retornou detalhes.";
            }
            return message;
        } catch (Exception exception) {
            return "Falha ao executar: " + exception.getMessage();
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
