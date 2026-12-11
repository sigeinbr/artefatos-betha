# Instruções ao técnico: remover rescisão indevida de matrícula

Ticket de origem: Movidesk 71228 (Betha CI-99860). Matrícula 33778 da Prefeitura de Itaguaí.

## O que o script faz
Para cada matrícula informada, na entidade em que roda:
1. Busca a matrícula (`Dados.pessoal.v2.matriculas`, filtro `codigoMatricula.numero = 'N'`) e lê `situacao` e `rescisao(id, data)`. É o mesmo dado do `GET .../matricula/{id}`.
2. Busca os afastamentos da matrícula e **informa** (não exclui) os de demissão.
3. **Trava de segurança:** se existir folha de rescisão calculada (`Dados.folha.v1.remuneracoes` com `tipoProcessamento = 'RESCISAO'` e `subTipoProcessamento = 'INTEGRAL'` para a matrícula), **não exclui** e avisa "Nao pode excluir a rescisao enquanto houver folha de rescisao calculada". Nesse caso, exclua antes a folha calculada.
4. Se a situação for **TRABALHANDO**, sem folha de rescisão calculada, e houver rescisão: com `p_confirmar = SIM`, faz `DELETE https://pessoal.betha.cloud/service-layer/v1/api/rescisao` com `[{"idIntegracao":"<id>","idGerado":<id>,"conteudo":{"id":<id>}}]` (token `Variavel.TOKEN_FOLHA`) e espera o lote terminar. O DELETE é um **lote** e o Service Layer responde 200 mesmo quando falha: o script espera 5 s e consulta o lote até 20 vezes, até a `situacao` ser `EXECUTADO` (e o item do `retorno` também) = `EXCLUIDA`, ou `ERRO` = `ERRO` com a mensagem. Qualquer outro status (`EXECUTANDO`, aguardando...) conta como em andamento e, se passar de ~100 s, o resultado é `PROCESSANDO`.
5. Situação diferente de TRABALHANDO: **não exclui** e avisa (a situação precisa ser ajustada antes; o script não altera a situação).
6. Gera `retorno_rescisao.csv` (matrícula, id, situação, id e data da rescisão, afastamentos de demissão, resultado, mensagem). Resultados: `SIMULACAO`, `EXCLUIDA`, `NAO_EXCLUIDA`, `SEM_RESCISAO`, `NAO_ENCONTRADA`, `PROCESSANDO`, `ERRO`.

## Artefatos no Studio (Custom, Folha)
- `[AGENTE] Remover rescisao indevida de matricula - SIMULACAO` (script 9393713): só leitura, nunca exclui. Já executado em Itaguaí.
- `[AGENTE] Remover rescisao indevida de matricula` (script 9393718): a versão real. **Publicado, não executado.**

## Parâmetros
- `p_matriculas` (obrigatório): lista múltipla indefinida. Digite o número e tecle Enter; pode informar várias.
- `p_confirmar`: `NAO` (padrão) só simula; `SIM` exclui de fato.

## Resultado da simulação (Itaguaí, matrícula 33778)
Situação TRABALHANDO, rescisão 7594724 de 01/02/2022, nenhum afastamento de demissão. Resultado `SIMULACAO: Seria excluida`.

## Como executar
1. Abra o script real na Custom, EXECUTAR, ligue "Executar no contexto de outra entidade" e escolha a Prefeitura de Itaguaí.
2. Informe `33778`. Deixe `p_confirmar = NAO` e confira o retorno (`SIMULACAO`).
3. Repita com `p_confirmar = SIM`.
4. Confira no Folha: a data de saída some da matrícula e o cálculo deixa de acusar folha de rescisão.

## Pontos a conferir (confirmados na execução real de 2026-12-11)
- O recurso `/rescisao` do Service Layer para o DELETE vem do padrão dos exemplos e do corpo informado pelo técnico; a exclusão real **não foi executada** pelo agente.
- A espera do lote usa `.../pessoa/lotes/{id}` (o endpoint de lote é único nos exemplos). A resposta do DELETE é só o lote recém-criado (em geral ainda `EXECUTANDO` ou aguardando); o resultado vem do GET do lote. Se terminar como `PROCESSANDO`, confira na tela depois.

## Como desfazer
Não há desfazer automático: a exclusão apaga o registro de rescisão. Se precisar, cadastre a rescisão de novo pelo sistema. Antes de executar, guarde o `retorno_rescisao.csv` da simulação (tem o id e a data da rescisão).

## Depois
Revise, renomeie (tire o `[AGENTE]`) e flexibilize para o cliente. O agente não faz essa parte. O script serve para qualquer entidade com o mesmo problema; o token precisa ser `Variavel.TOKEN_FOLHA` cadastrado nela.
