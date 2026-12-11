---
data: '2026-12-11'
sistema: folha
status: validada
origem: 2026-12-11-itaguai-remover-rescisao-indevida
tags: [rescisao, reintegracao, service-layer, delete, script-padrao]
---

# Matrícula reintegrada com rescisão pendurada: script padrão para excluir a rescisão

**Sintoma (ticket Movidesk 71228, Betha CI-99860):** a matrícula voltou a "Trabalhando" depois da reintegração, mas segue com data de saída e o cálculo acusa folha de rescisão que não aparece. Na lista de matrículas a data de saída fica preenchida.

**Causa:** o registro de rescisão continua ligado à matrícula (`rescisao.id` no `GET https://pessoal.betha.cloud/service-layer/v1/api/matricula/<id>`; o `content` da tela não traz).

**Correção:** excluir a rescisão: `DELETE .../v1/api/rescisao` com `[{"idIntegracao":"<id>","idGerado":<id>,"conteudo":{"id":<id>}}]` e `Variavel.TOKEN_FOLHA`. Só se a situação for TRABALHANDO; se for DEMITIDO, a rescisão pode ser legítima e a situação precisa ser ajustada antes. Informar também os afastamentos de demissão da matrícula. **Trava:** nunca excluir se houver folha de rescisão calculada: `Dados.folha.v1.remuneracoes.busca(campos: "id", criterio: "matricula.id = ${m.id} and tipoProcessamento = 'RESCISAO' and subTipoProcessamento = 'INTEGRAL'")` com algum resultado (regra do técnico).

**Resposta do DELETE (técnico):** vem sempre HTTP 200, então `resposta.sucesso()` não serve. O corpo é o lote: `{id, operacao: "REMOVER", situacao, retorno: [{idIntegracao, idGerado, situacao, mensagem}]}`; `situacao` é `EXECUTADO`, `EXECUTANDO` ou `ERRO` (no lote e em cada item). O DELETE é um **lote** e não executa em tempo real: a resposta costuma vir `EXECUTANDO` ou aguardando. Espere ~5 s e consulte `.../pessoa/lotes/{id}` até `EXECUTADO` ou `ERRO`; trate qualquer outro status como em andamento (o nome exato do status de espera não foi confirmado).

**Script pronto:** `demandas/2026-12-11-itaguai-remover-rescisao-indevida/script.groovy` (e `script-simulacao.groovy`, só leitura). Reuse em vez de fazer outro. A simulação foi validada em Itaguaí e o técnico executou o script real (`p_confirmar = SIM`) em 2026-12-11: deu certo (endpoint `/rescisao` e espera do lote confirmados).
