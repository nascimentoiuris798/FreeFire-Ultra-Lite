# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.5.0
- Diagnostico do primeiro build real: Manifest Merger falhou porque Shizuku API 13.1.5 exige minSdk 24 e o app declarava 23.
- Corrigido minSdk para 24 (Android 7.0+), sem forcar override inseguro.
- Variante debug mantida sem minificacao para facilitar depuracao.
- Variante release configurada com R8, shrinkResources e assinatura debug para gerar APK instalavel de teste.
- Workflow alterado para compilar assembleRelease, validar o arquivo, exibir tamanho/SHA-256 e publicar o artefato release.
- Versao 0.5.0 (versionCode 5).
- Corrigido listener de permissao Shizuku na etapa 0.4.0.

## Historico do Actions
- O workflow esta registrado e ativo no GitHub.
- Foram localizadas execucoes reais (runs 15, 16, 17 e 18); o gatilho push funciona.
- Run 16 falhou no Manifest Merger: minSdk 23 incompatível com Shizuku API 13.1.5, que declara minSdk 24.
- Run 17 foi cancelado por uma nova atualizacao enquanto outra compilacao estava pendente.
- Run 18 compilou a versao 0.4.0 antes da correcao minSdk 24; nao valida a versao 0.5.0.
- Concorrencia configurada para manter apenas a execucao mais recente por branch, evitando builds redundantes.

## Validacao pendente
- [ ] Build release 0.5.0 verde.
- [ ] Conferir tamanho real e SHA-256 do APK.
- [ ] Instalar e abrir APK em aparelho real.
- [ ] Testar autorizacao Shizuku e comandos game mode.
- [ ] Medir FPS/estabilidade; nenhum ganho foi comprovado.

## Pesquisa tecnica
- Shizuku API 13.1.5 declara minSdk 24 e requer API + Provider: https://github.com/RikkaApps/Shizuku-API
- GitHub Actions — diagnostico e execucao manual: https://docs.github.com/en/actions/how-tos/troubleshoot-workflows
- GitHub Actions — eventos push e workflow_dispatch: https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows
- Gradle Actions — setup-gradle com gradle-version: https://github.com/gradle/actions/blob/main/docs/setup-gradle.md

## Escopo e limites
Este repositorio gera um app auxiliar. Nao modifica o APK original do Free Fire, texturas, mapas, assets ou bibliotecas internas. O modo de jogo Android depende do fabricante/versao e nao garante FPS maior.
