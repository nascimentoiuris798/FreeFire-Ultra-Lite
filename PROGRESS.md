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

## 2026-12-30 — correção diagnóstica 0.6.1
- Incrementada a versão do Shizuku UserService para forçar recriação do processo auxiliar após atualização.
- Melhoradas as mensagens na tela: Shizuku desligado, permissão negada, conexão pendente e falha ao iniciar o serviço agora aparecem no painel de resultado.
- Comando do Game Mode passou a usar caminho absoluto `/system/bin/cmd`, limite de 12 segundos e mensagem específica quando o Android rejeita o modo.
- A documentação Android confirma o comando `cmd game mode [standard|performance|battery] PACOTE`; a disponibilidade e o efeito dependem do aparelho/Android.
- Correção enviada ao branch main; build automático em andamento/aguardando disparo.


## 2026-12-30 — etapa 0.7.0: diagnostico e robustez Shizuku
- CommandService agora valida Android API 31+, existencia/permissao de execucao de `/system/bin/cmd`, pacote e modo antes de chamar Game Mode.
- Leitura da saida do processo passou a ocorrer em thread separada para evitar bloqueio do pipe enquanto aguarda o processo.
- Resultado agora mostra codigo de saida, API Android, UID do servico e resposta textual do sistema, diferenciando falha no servico de recusa do Game Mode.
- MainActivity registra eventos de Binder recebido/perdido, atualiza status ao voltar para a tela e valida Binder/permissao antes de tentar bind.
- Versao do UserService incrementada para 3 para forcar recriacao do processo auxiliar; app atualizado para 0.7.0 / versionCode 7.
- Ainda e necessario instalar e testar em aparelho real; compilacao nao prova suporte do fabricante ao Game Mode.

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

## 2026-12-30 — etapa 0.8.0: deteccao e abertura do jogo
- O botao OTIMIZAR AGORA agora verifica primeiro se o pacote oficial selecionado esta instalado usando PackageManager.
- Adicionadas declaracoes queries para Free Fire normal (com.dts.freefireth) e Free Fire MAX (com.dts.freefiremax), tornando a deteccao explicita.
- A tela informa o nome do jogo detectado e o pacote que sera enviado ao servico Shizuku.
- Quando o comando de modo performance retorna codigo de saida zero, o app tenta abrir automaticamente o jogo selecionado.
- Se o jogo nao estiver instalado, mostra uma mensagem clara com o pacote verificado em vez de tentar enviar um comando inutil.
- Versao 0.8.0 / versionCode 8.
- Ainda depende do teste no aparelho: o comando pode ser aceito sem que o fabricante aplique qualquer melhoria perceptivel.


## 2026-12-30 — correção crítica 0.9.0: inicialização do UserService Shizuku
- Investigação do código e da documentação oficial do Shizuku encontrou a provável causa do botão não avançar: `UserServiceArgs` não definia `processNameSuffix`.
- Na API Shizuku 13.x, esse campo é obrigatório; sem ele, `bindUserService` pode falhar antes de iniciar o serviço auxiliar. Isso explica por que a conexão principal do Shizuku aparecia ativa, mas a ação de otimização não chegava ao comando.
- Adicionado `.processNameSuffix("command")` aos argumentos do UserService.
- Incrementada a versão do UserService para 4 para forçar a recriação do processo auxiliar.
- Incrementada a versão do app para 0.9.0 / versionCode 9.
- Build automática e teste no aparelho ainda pendentes; não declarar resolvido até confirmação real.


## Política de versão durante testes
- A versão pública/de teste permanece identificada como **0.9000** até decisão explícita de publicar a versão 1.0.
- Não incrementar versionCode a cada compilação de teste; manter versionCode 9 nesta fase. Para instalar builds sucessivas com o mesmo versionCode, pode ser necessário desinstalar a anterior antes.
- Mudanças internas e correções ficam registradas neste histórico, sem anunciar novas versões ao usuário.
- A build que corrigiu processNameSuffix concluiu com sucesso no GitHub Actions (run 52, commit aa2f09f).


## Correção da identificação da versão de teste
- Confirmação do usuário: o nome correto da versão é **0.9.0** (zero ponto nove ponto zero).
- Manter `versionName '0.9.0'` durante os testes; não usar `0.9000`.
- Não avançar para 1.0 até decisão explícita de publicação.


## 2026-12-30 — diagnóstico Game Mode e abertura automática
- Relato do teste real: Shizuku/UserService iniciou corretamente, mas o Android recusou `cmd game mode performance` para o pacote do jogo.
- A documentação/AOSP confirma que `cmd game mode` só aceita modos que o Android reconhece como suportados para aquele pacote; portanto, a recusa pode ser ausência de suporte Game Mode para o Free Fire neste firmware, não falha do Shizuku.
- Adicionada consulta diagnóstica `cmd game list-modes <pacote>` antes da tentativa, sem alterar configurações do sistema; a resposta e o código de saída serão exibidos no resultado.
- Ajustado o fluxo: após tentar aplicar o modo performance, o app tentará abrir o jogo automaticamente mesmo se o Android recusar o modo.
- Não forçar `device_config game_overlay` nem aplicar downscale/FPS às cegas; primeiro identificar os modos que o Android anuncia para o pacote.
- Versão mantida em 0.9.0 / versionCode 9; build e validação no aparelho pendentes.


## 2026-12-30 — nova tentativa Game Mode 0.9.0
- Refatorado CommandService para consultar `device_config get game_overlay` antes de solicitar Performance.
- Quando nao existe configuracao para o pacote, tenta cadastrar a intervencao documentada pelo AOSP: `mode=2,downscaleFactor=0.9` (escala conservadora de 90%).
- Se ja existe configuracao, preserva as entradas existentes e acrescenta somente a entrada Performance quando ela ainda nao existe; nunca sobrescreve uma entrada Performance existente.
- Confere a leitura da configuracao apos a tentativa e exibe no painel se foi cadastrada, preservada ou recusada pelo firmware.
- Em seguida consulta `cmd game list-modes` e tenta `cmd game mode performance`.
- A escala 90% pode deixar a imagem ligeiramente menos nítida; a intervencao so atua quando o modo Performance esta ativo. O botao de modo padrao continua a solicitar STANDARD, mas nao apaga a configuracao cadastrada.
- Incrementada a versao interna do Shizuku UserService para 5 para garantir que o processo auxiliar seja recriado.
- Versao do app mantida em 0.9.0 / versionCode 9.
- Pendente: compilacao e teste no Samsung real. Build verde nao comprova que o firmware permita gravar device_config nem que aplique a intervencao.

## 2026-12-30 — etapa de ferramentas ADB Wi-Fi e reinicializacao
- Adicionado atalho para abrir as Opcoes do desenvolvedor, onde o usuario pode ativar Depuracao sem fio.
- A tela informa que o pareamento por codigo ainda exige um host ADB externo; o app nao finge aceitar o codigo nem declara conexao inexistente.
- Adicionada opcao de reinicializacao com confirmacao. A solicitacao e enviada pelo UserService Shizuku e o resultado informa se o Android aceitou ou recusou.
- Incrementada a versao interna do UserService para 6; versionName 0.9.0 e versionCode 9 preservados.
- Integracao ADB completa ainda requer cliente ADB compativel com pareamento TLS do Android.

## 2026-12-30 — assistente ADB Wi-Fi por código
- Adicionada tela assistente com campos para IP, porta de pareamento e código de seis dígitos, com validação local de formato.
- O assistente explica como abrir "Parear dispositivo com código" e deixa explícito que ainda precisa de um cliente ADB host externo para executar o protocolo TLS; não simula pareamento nem armazena o código.
- AOSP documenta que o host inicia `adb pair IP:PORT`, recebe o código e depois conecta ao endpoint TLS de depuração. O Shizuku/UserService não é, por si só, um cliente ADB host.
- A integração ADB TLS nativa no app permanece pendente; requer incorporar/implementar o protocolo host (chaves, TLS e autenticação ADB), não apenas abrir um socket TCP.
- Versão mantida em 0.9.0 / versionCode 9. A build automática foi disparada pela atualização do MainActivity.


## 2026-12-30 — pareamento ADB Wi-Fi nativo (candidato 1.0.0)
- Integrada biblioteca libadb-android 3.1.1 para protocolo ADB Wireless Debugging com pareamento TLS/SPAKE2 por código.
- Criado gerenciador de identidade ADB com chave RSA e certificado persistidos no armazenamento privado do app.
- Criada Application para inicializar correções PRNG e liberar APIs internas necessárias pela implementação da biblioteca.
- O formulário agora chama o pareamento TLS nativo em thread de fundo; não apenas valida os campos nem exige computador.
- Adicionadas dependências JitPack, certificado X.509 e HiddenApiBypass, além das permissões de rede.
- Versão candidata alterada para 1.0.0 / versionCode 10; só considerar estável depois de build bem-sucedido e teste real de pareamento no aparelho.
- Limitação atual: o pareamento autoriza a identidade ADB do app; a conexão TLS de sessão e a execução de comandos pelo ADB ainda precisam ser validadas/ligadas ao fluxo híbrido. Não confundir pareamento bem-sucedido com execução de comandos.


## 2026-12-30 — etapa 1.0.1: ADB Wi-Fi automático e notificação
- Removidos os campos manuais de IP e porta; a tela solicita apenas o código de seis dígitos do pareamento.
- Implementada descoberta automática do serviço mDNS `_adb-tls-pairing._tcp.`, resolução do endereço/porta e pareamento TLS.
- Após parear, o app tenta conectar automaticamente à sessão ADB TLS usando a descoberta mDNS da biblioteca.
- Criado serviço em primeiro plano com notificação persistente de ADB Wi-Fi ativo.
- O fluxo de otimização agora pode usar a sessão ADB autorizada como alternativa ao Shizuku para solicitar `cmd game mode` para os pacotes oficiais do Free Fire.
- Adicionada solicitação de permissão de notificações no Android 13+.
- Versão 1.0.1 / versionCode 11.
- Pendente: validar build, testar descoberta/pareamento/conexão e execução real no aparelho. O firmware pode recusar o Game Mode mesmo quando ADB estiver conectado.
