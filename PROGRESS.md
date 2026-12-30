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