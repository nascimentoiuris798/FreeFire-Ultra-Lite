# FreeFire Ultra Lite

Aplicativo auxiliar Android, pequeno e independente, para tentar selecionar o modo de jogo do sistema para Free Fire / Free Fire MAX usando Shizuku.

## Otimizacoes de tamanho do APK
- R8 com otimizacao e remocao de codigo nao utilizado.
- Reducao de recursos nao utilizados (shrinkResources).
- Sem bibliotecas visuais extras; interface feita com componentes nativos do Android.
- Manifesto enxuto, sem a permissao ampla QUERY_ALL_PACKAGES.

## Funcoes
- Verifica conexao e autorizacao do Shizuku.
- Tenta ativar o modo performance para Free Fire (com.dts.freefireth) ou Free Fire MAX (com.dts.freefiremax).
- Permite restaurar o modo standard.

## Limites importantes
Este projeto e um app auxiliar: nao modifica o APK original do Free Fire, texturas, mapas ou arquivos internos do jogo. O comando de modo de jogo depende do suporte da versao do Android e do fabricante. Nao ha garantia de aumento de FPS; o resultado precisa ser medido no aparelho.

## Compilacao
O GitHub Actions executa gradle assembleDebug em cada push para main e publica o APK como artefato temporario (14 dias), em Actions > Build APK > Artifacts.