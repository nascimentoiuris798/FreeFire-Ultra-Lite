# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.3.0
- Objetivo: APK auxiliar pequeno, sem dependencias visuais e sem servicos desnecessarios.
- R8/minificacao e reducao de recursos habilitados em debug e release.
- Interface feita com widgets nativos Android.
- Manifesto sem QUERY_ALL_PACKAGES e sem permissoes de armazenamento, internet ou notificacoes.
- Dependencias Shizuku API 13.1.5 e Shizuku Provider 13.1.5. O Provider e necessario porque o Manifest declara rikka.shizuku.ShizukuProvider.
- Regra ProGuard presente para preservar o ShizukuProvider declarado no Manifest.
- Versao 0.3.0 (versionCode 3).
- CI configurado para compilar APK debug, mostrar tamanho/SHA-256 e publicar artefato por 14 dias.

## Estado verificado
- Arquivos de build, Manifest, codigo Java, workflow e regras ProGuard conferidos no repositorio.
- AGP 8.7.3 com Gradle 8.9 e Java 17: combinacao compativel segundo a documentacao Android.
- Consulta de execucoes para o commit mais recente nao retornou workflow run. Portanto, nao existe ainda APK compilado/tamanho/hash verificados nesta etapa. A tela Actions do GitHub precisa permitir a execucao; se necessario, iniciar manualmente em Actions > Build APK > Run workflow.

## Validacao pendente
- [ ] GitHub Actions concluir build com sucesso.
- [ ] Conferir tamanho real e SHA-256 do APK.
- [ ] Confirmar instalacao e abertura do APK.
- [ ] Testar Shizuku e comando game mode em aparelho real.
- [ ] Medir FPS/estabilidade antes e depois; nao ha ganho comprovado ainda.

## Pesquisa tecnica
- Android Developers — R8 e otimizacao de apps: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Android Developers — compatibilidade AGP/Gradle: https://developer.android.com/build/releases/about-agp
- Android Developers — JDK para Android Gradle Plugin: https://developer.android.com/build/jdks
- Shizuku API — dependencia API + Provider e declaracao do Provider no Manifest: https://github.com/RikkaApps/Shizuku-API

## Limites e escopo
Este repositorio gera um app auxiliar. Nao modifica o APK original do Free Fire, texturas, mapas, assets ou bibliotecas internas. O modo de jogo Android depende do fabricante/versao e nao garante FPS maior.
