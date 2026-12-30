# Registro tecnico — FreeFire Ultra Lite

## 2026-12-30 — etapa 0.2.0
- Objetivo: reduzir o tamanho do APK auxiliar e manter a instalacao simples.
- Ativado R8/minificacao nos builds debug e release.
- Ativada remocao de recursos nao utilizados.
- Mantida a interface nativa do Android; nenhuma biblioteca de UI foi adicionada.
- Removida a permissao ampla QUERY_ALL_PACKAGES do Manifest.
- Mantida apenas a dependencia Shizuku API 13.1.5.
- Atualizada a versao para 0.2.0 (versionCode 2).
- Documentados os limites: o app auxiliar nao altera o pacote do Free Fire nem garante FPS.

## Validacao pendente
- Aguardar o GitHub Actions concluir a compilacao.
- Conferir o tamanho real do APK e se R8 preservou o ShizukuProvider.
- Instalar e testar no aparelho; ainda nao ha teste fisico confirmado.
- Comparar o tamanho do APK com a versao anterior, se houver artefato anterior disponivel.

## Proximas etapas
- Corrigir qualquer erro real de compilacao reportado pelo Actions.
- Medir tamanho e comportamento antes de decidir novas dependencias ou funcoes.
- Nao prometer reducao de travamentos/FPS sem medicao.

## Pesquisa tecnica consultada
- Android Developers: R8 remove codigo nao utilizado e otimiza bytecode; a reducao de recursos depende de minificacao ativa. https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Android Developers: a reducao otimizada de recursos foi introduzida no AGP 8.12; este projeto ainda usa AGP 8.7.3, portanto nao habilitamos essa opcao sem atualizar e validar a cadeia de build. https://developer.android.com/blog/posts/improve-app-performance-with-optimized-resource-shrinking
- Documentacao oficial do Shizuku: o provider precisa estar exportado, com multiprocess=false e permissao INTERACT_ACROSS_USERS_FULL. https://github.com/RikkaApps/Shizuku-API

## Observacao sobre CI
- Os arquivos foram enviados pelo conector GitHub. A consulta de execucoes por SHA ainda nao retornou uma execucao do Actions; por isso, compilacao e tamanho final do APK continuam NAO verificados. Se o GitHub nao iniciar o workflow automaticamente para esses commits, sera necessario iniciar Build APK manualmente em Actions > Build APK > Run workflow.
