# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.3.0
- Objetivo mantido: APK auxiliar pequeno, sem dependencias visuais e sem servicos desnecessarios.
- R8/minificacao e reducao de recursos habilitados em debug e release.
- Interface feita com widgets nativos Android.
- Manifesto sem QUERY_ALL_PACKAGES e sem permissoes de armazenamento, internet ou notificacoes.
- Dependencias Shizuku API 13.1.5 e Shizuku Provider 13.1.5. A dependencia Provider foi adicionada porque o Manifest declara rikka.shizuku.ShizukuProvider; apenas a API nao basta para fornecer essa classe.
- Criado/confirmado app/proguard-rules.pro para preservar o ShizukuProvider declarado no Manifest.
- Versao atualizada para 0.3.0 (versionCode 3).
- CI compila APK debug e publica artefato de 14 dias.

## Validacao pendente
- Aguardar GitHub Actions concluir o build do commit desta etapa.
- Conferir tamanho real e SHA-256 do APK.
- Confirmar que o APK inclui Provider e instala sem erro.
- Teste fisico de Shizuku e comando game mode ainda nao realizado.
- Sem medicao real de FPS; nao prometer melhora de desempenho.

## Checklist tecnico
- [x] Projeto Android Gradle com AGP 8.7.3 e Gradle 8.9 (versoes compativeis).
- [x] Java 17 no workflow (requisito do AGP 8.x).
- [x] R8 e shrinkResources habilitados.
- [x] Provider Shizuku incluido como dependencia.
- [x] ProGuard rules presente.
- [x] Workflow de CI e upload de APK configurados.
- [ ] Build verde no GitHub Actions.
- [ ] APK instalado e testado em aparelho real.
- [ ] Comparacao de tamanho e medicao de desempenho.

## Pesquisa tecnica consultada
- Android Developers — R8 e otimizacao de apps: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Android Developers — AGP 8.7 requer Gradle 8.9: https://developer.android.com/build/releases/about-agp
- Android Developers — AGP 8.x requer JDK 17: https://developer.android.com/build/jdks
- Shizuku API — a integracao requer API e Provider, e o Provider deve estar declarado no Manifest: https://github.com/RikkaApps/Shizuku-API

## Limites
O projeto e um app auxiliar. Nao modifica o pacote, assets, texturas ou bibliotecas do Free Fire. O modo de jogo Android pode nao ser suportado por todos os fabricantes/aparelhos e nao garante FPS maior.
