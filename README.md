# FreeFire Ultra Lite

APK auxiliar para aplicar o modo de jogo do Android (Game Mode) ao Free Fire e Free Fire MAX por meio do Shizuku.

## O que faz
- Solicita autorização pelo Shizuku.
- Tenta ativar `performance` para `com.dts.freefireth` (Free Fire) ou `com.dts.freefiremax` (Free Fire MAX).
- Permite restaurar o modo `standard`.
- Não modifica APKs, recursos internos, texturas ou mecanismos antitrapaça.

## Requisitos
- Android 6.0 ou superior.
- Shizuku instalado e iniciado pelo método compatível com o aparelho.
- Autorização do usuário para este app no Shizuku.
- O fabricante/versão do Android precisa oferecer suporte ao comando `cmd game mode`. Em aparelhos sem suporte, o comando pode falhar sem alterar o jogo.

## Compilar
O GitHub Actions compila automaticamente um APK de depuração a cada envio para `main`. O arquivo fica em **Actions → Build APK → Artifacts**.

> O modo desempenho não garante aumento de FPS: o efeito depende do suporte do sistema e do hardware. Teste e compare no mesmo cenário.
