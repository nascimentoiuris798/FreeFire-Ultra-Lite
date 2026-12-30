# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.4.0
- Corrigido o retorno de permissao do Shizuku: agora usa Shizuku.OnRequestPermissionResultListener, conforme a documentacao oficial, e remove o listener em onDestroy.
- Tela atualiza o estado apos a autorizacao e informa quando o usuario nega.
- Mantidas as dependencias oficiais Shizuku API + Provider 13.1.5.
- Definida compatibilidade de compilacao Java 17.
- R8/minificacao e reducao de recursos habilitados em debug e release.
- Removidos metadados de dependencias do APK/Bundle.
- Workflow agora tem gatilhos push e workflow_dispatch, concorrencia para evitar builds duplicados, verifica a versao do Gradle, limpa e compila, verifica existencia do APK, calcula SHA-256 e publica artefato.

## Diagnostico do GitHub Actions
- O GitHub reconhece .github/workflows/android.yml como workflow "Build APK" e retorna state=active.
- O repositorio tem branch padrao main.
- As consultas por SHA nao retornaram workflow runs.
- Isso indica que o arquivo esta registrado/ativo, mas nao prova que a execucao foi disparada. A API de leitura disponivel nesta conexao nao permite consultar todas as configuracoes administrativas nem disparar workflow_dispatch.
- Causas ainda possiveis: Actions desabilitado nas configuracoes do repositorio, politica de Actions bloqueando execucoes, ou commits feitos por uma credencial que nao gera evento push. A documentacao GitHub confirma que pushes realizados com GITHUB_TOKEN nao iniciam novos workflows, enquanto workflow_dispatch e excecao.

## Validacao pendente
- [ ] Confirmar que uma execucao foi criada no Actions.
- [ ] Build verde.
- [ ] Conferir tamanho real e SHA-256 do APK.
- [ ] Instalar e abrir o APK em aparelho real.
- [ ] Testar autorizacao Shizuku e comandos game mode no aparelho.
- [ ] Medir FPS/estabilidade; nenhum ganho foi comprovado.

## Pesquisa tecnica
- Shizuku API — dependencias API e Provider e callback proprio de permissao: https://github.com/RikkaApps/Shizuku-API
- GitHub Docs — diagnostico de workflows: https://docs.github.com/en/actions/how-tos/troubleshoot-workflows
- GitHub Docs — execucao manual: https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow
- GitHub Docs — eventos push/workflow_dispatch e restricao do GITHUB_TOKEN: https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows
- Gradle Actions — setup-gradle instala versao definida via gradle-version: https://github.com/gradle/actions/blob/main/docs/setup-gradle.md

## Escopo e limites
Este repositorio gera um app auxiliar. Nao modifica o APK original do Free Fire, texturas, mapas, assets ou bibliotecas internas. O modo de jogo Android depende do fabricante/versao e nao garante FPS maior.
