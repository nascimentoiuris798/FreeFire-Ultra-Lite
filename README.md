# FreeFire Ultra Lite

Aplicativo auxiliar Android, pequeno e independente, para tentar selecionar o modo de jogo do sistema para Free Fire / Free Fire MAX usando Shizuku.

## Otimizacoes de tamanho do APK
- R8/minificacao e remocao de recursos nao utilizados em debug e release.
- Interface com componentes nativos do Android; sem bibliotecas visuais.
- Apenas API e Provider do Shizuku como dependencias externas.
- Manifesto enxuto, sem QUERY_ALL_PACKAGES, armazenamento, internet ou servicos em segundo plano.

## Funcoes
- Verifica conexao e autorizacao do Shizuku.
- Tenta ativar o modo performance para Free Fire (com.dts.freefireth) ou Free Fire MAX (com.dts.freefiremax).
- Permite restaurar o modo standard.

## Requisitos
- Android 6.0 ou superior.
- Aplicativo Shizuku instalado e iniciado; no modo sem root, o servico precisa ser iniciado pelo procedimento do proprio Shizuku.
- A autorizacao Shizuku deve ser concedida ao FreeFire Ultra Lite.

## Limites importantes
Este projeto e um app auxiliar: nao modifica o APK original do Free Fire, texturas, mapas ou arquivos internos do jogo. O comando de modo de jogo depende do suporte da versao do Android e do fabricante. Nao ha garantia de aumento de FPS; o resultado precisa ser medido no aparelho.

## Compilacao
O GitHub Actions executa `gradle assembleDebug` em cada push para `main` e publica o APK debug como artefato temporario por 14 dias. O APK debug e assinado automaticamente com chave de depuracao e serve para teste; nao e uma versao de distribuicao assinada.
