---
cliente: Prefeitura de Itaguaí (PM de Itaguaí)
entidade: PREFEITURA MUNICIPAL DE ITAGUAI (database:257,entity:350; o ITAPREVI de Itaguaí é a 257/411, outra entidade)
sistema: folha
tipo: script_leitura
recebido_em: 2026-12-10
tecnico: neemiasfernandes-dev
ticket: Movidesk 71334
---

# Incluir nível e referência/classe no script "Eventos na horizontal - Completo v2"

## Pedido do cliente (texto original)

> Solicito a inclusão da coluna nível e referência/classe no script "Eventos na horizontal - Completo v2".

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Coluna "nível" | coluna | `matricula.funcionario.nivelSalarial.descricao` (coluna "Nivel") |
| 2 | Coluna "referência/classe" | coluna | `matricula.funcionario.classeReferencia.classe` e `.referencia` (colunas "Classe" e "Referencia", separadas) |
| 3 | Coluna "telefone" (pedido depois, pelo técnico) | coluna | `Dados.pessoal.v2.pessoaFisica.buscaTelefone`; todos os números distintos, separados por " / " |

## Decisões sobre ambiguidades

- Onde está o script (Custom ou entidade Prefeitura)? → o técnico mandou verificar primeiro na Custom; se estiver só na Prefeitura, copiar para a Custom e editar lá.
- Excluir o original da Prefeitura depois? → o técnico fará isso (o agente não altera artefato fora de [AGENTE]).
- O script "Eventos na horizontal - Completo v2" (id 9379701, v5) só existia na Prefeitura. Copiado para a Custom como `[AGENTE] Eventos na horizontal - Completo v2` (id 9393644), via COPIAR do "Eventos na horizontal - RJ" da Custom (mesmos 7 parâmetros) e troca do código. → decidido pelo agente; técnico excluirá o da Prefeitura depois.
- Nível/classe/referência: uma coluna cada (Nivel, Classe, Referencia), depois de "Cargo comissionado". "Referência/classe" ficou em duas colunas porque a fonte as separa. → decisão do agente, a confirmar com o técnico.
- Telefone: coluna "Telefone" depois de "E-mail". → pedido do técnico no mesmo ticket.
- Só `funcionario` (efetivos/comissionados); estagiário e `nivelSalarialComissionado`/`classeReferenciaComissionado` ficaram de fora.
