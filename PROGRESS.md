# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.6.1
- Corrigido minSdk para 24: Shizuku API 13.1.5 exige Android 7.0+.
- Substituida a chamada privada Shizuku.newProcess por Shizuku UserService, usando AIDL e CommandService.
- Comandos limitados a Free Fire / Free Fire MAX e aos modos performance/standard.
- Listener proprio de permissao Shizuku mantido.
- CommandService preservada nas regras R8 por ser instanciada pelo Shizuku.
- Release com R8, reducao de recursos e assinatura debug para teste.
- Workflow compila assembleRelease, verifica o APK, calcula SHA-256 e publica artefato.
- Versao do app: 0.6.0 (versionCode 6).

## Historico de compilacao
- Run 16: falhou porque minSdk 23 era inferior ao 24 exigido pela Shizuku API.
- Run 22: corrigido minSdk, mas Shizuku.newProcess era privado.
- Run 29: substituicao por UserService compilou ate a etapa AIDL; erro encontrado: AIDL exige que todos os metodos tenham IDs de transacao ou nenhum. A interface foi corrigida atribuindo ID 1 a setGameMode e mantendo o ID reservado destroy=16777114.
- Proxima execucao precisa validar o AIDL e o Java do UserService.

## Validacao pendente
- [ ] Build release verde.
- [ ] Conferir tamanho e SHA-256 do APK.
- [ ] Instalar e abrir APK em aparelho real.
- [ ] Testar Shizuku e comandos game mode.
- [ ] Medir FPS/estabilidade; nenhum ganho comprovado.

## Pesquisa tecnica
- Shizuku API — API + Provider, UserService e transacoes AIDL: https://github.com/RikkaApps/Shizuku-API
- GitHub Actions — diagnostico: https://docs.github.com/en/actions/how-tos/troubleshoot-workflows
- Gradle Actions — setup-gradle: https://github.com/gradle/actions/blob/main/docs/setup-gradle.md

## Escopo
Este repositorio gera um app auxiliar. Nao modifica o APK original do Free Fire, assets, texturas, mapas ou bibliotecas internas. O modo de jogo depende do fabricante/Android e nao garante FPS maior.
