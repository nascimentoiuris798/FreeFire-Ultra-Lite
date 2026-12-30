# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.6.0
- Corrigido minSdk para 24: a Shizuku API 13.1.5 exige Android 7.0+.
- Corrigida a chamada a Shizuku.newProcess: na API 13.1.5 ela e privada e nao pode ser chamada pelo app.
- Substituida a execucao antiga por Shizuku UserService, usando interface AIDL e classe CommandService.
- O servico valida estritamente os dois pacotes Free Fire e os modos performance/standard antes de executar o comando.
- Listener proprio de permissao Shizuku mantido.
- Classe CommandService preservada nas regras R8, pois e instanciada pelo Shizuku por nome.
- Variante release configurada com R8, shrinkResources e assinatura debug para testes.
- Workflow compila assembleRelease, verifica existencia do APK, calcula SHA-256 e publica artefato por 14 dias.
- Versao 0.6.0 (versionCode 6).

## Historico de compilacao e erros reais
- Run 16: falhou no Manifest Merger porque minSdk 23 era inferior ao minSdk 24 da Shizuku API 13.1.5.
- Run 22: confirmou que minSdk 24 resolveu o primeiro erro, mas a compilacao Java falhou porque Shizuku.newProcess() tem acesso privado na API 13.1.5.
- A versao 0.6.0 substitui essa chamada por UserService, conforme a documentacao oficial. A nova compilacao ainda precisa validar a implementacao AIDL e gerar o APK.

## Validacao pendente
- [ ] Build release 0.6.0 verde.
- [ ] Conferir tamanho real e SHA-256 do APK.
- [ ] Instalar e abrir APK em aparelho real.
- [ ] Testar autorizacao Shizuku e comandos game mode.
- [ ] Medir FPS/estabilidade; nenhum ganho foi comprovado.

## Pesquisa tecnica
- Shizuku API — API + Provider, UserService e recomendacao de nao usar newProcess: https://github.com/RikkaApps/Shizuku-API
- GitHub Actions — diagnostico de workflows: https://docs.github.com/en/actions/how-tos/troubleshoot-workflows
- GitHub Actions — eventos push e workflow_dispatch: https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows
- Gradle Actions — setup-gradle com gradle-version: https://github.com/gradle/actions/blob/main/docs/setup-gradle.md

## Escopo e limites
Este repositorio gera um app auxiliar. Nao modifica o APK original do Free Fire, texturas, mapas, assets ou bibliotecas internas. O modo de jogo Android depende do fabricante/versao e nao garante FPS maior.
