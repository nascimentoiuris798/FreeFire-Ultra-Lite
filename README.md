# FreeFire Ultra Lite

Aplicativo auxiliar Android, pequeno e independente, para tentar selecionar o modo de jogo do sistema para Free Fire / Free Fire MAX usando Shizuku.

## Otimizacoes
- APK release compilado com R8/minificacao e remocao de recursos nao utilizados.
- Interface feita com componentes nativos do Android.
- Sem bibliotecas visuais ou servicos permanentes.
- Metadados de dependencias removidos do APK.
- Dependencias externas limitadas a Shizuku API e Provider.

## Funcoes
- Verifica conexao e autorizacao do Shizuku.
- Usa Shizuku UserService (API recomendada) para executar comandos permitidos.
- Tenta ativar o modo performance para Free Fire (com.dts.freefireth) ou Free Fire MAX (com.dts.freefiremax).
- Permite restaurar o modo standard.
- Restringe os comandos a esses dois pacotes e aos modos performance/standard.

## Requisitos
- Android 7.0 ou superior (minSdk 24, exigido pela Shizuku API 13.1.5).
- Aplicativo Shizuku instalado e iniciado.
- A autorizacao Shizuku deve ser concedida ao FreeFire Ultra Lite.

## Limites importantes
Este projeto e um app auxiliar: nao modifica o APK original do Free Fire, texturas, mapas ou arquivos internos do jogo. O comando de modo de jogo depende do suporte da versao do Android e do fabricante. Nao ha garantia de aumento de FPS; o resultado precisa ser medido no aparelho.

## Compilacao
O GitHub Actions compila a variante release com R8 e reducao de recursos. O APK e assinado com a chave de depuracao do Android apenas para testes e publicado como artefato temporario por 14 dias em Actions > Build APK > Artifacts. Nao e uma chave de distribuicao.
