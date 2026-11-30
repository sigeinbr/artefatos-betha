---
cliente: Prefeitura de Brejetuba
entidade: PREFEITURA MUNICIPAL DE BREJETUBA
sistema: patrimonio
tipo: script_leitura
recebido_em: 2026-11-30
tecnico: jonathan-araujo-imated
---

# Exportação de bens no layout CSV de importação de bens

## Pedido do cliente (texto original)

> Crie um script para extração de dados do patrimônio no layout abaixo (prints do layout "Formato do arquivo CSV" e dois CSV de exemplo: o modelo e um teste de importação). Use a entidade PREFEITURA MUNICIPAL DE BREJETUBA no contexto.

## Layout (resumo dos prints)

- Separador `;`, campos entre aspas aceitos, 1ª linha é o cabeçalho.
- Codificação UTF-8 ou Windows-1252.
- Datas `DD/MM/AAAA` (nem futuras nem anteriores a 1900). Valores `1.234,56` ou `1234,56`.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | `identificacao` (obrig., até 30, única) | coluna | número da placa; vazio → número de registro |
| 2 | `descricao` (obrig.) | coluna | `bens.descricao` |
| 3 | `data_aquisicao` (obrig.) | coluna | `dataAquisicao` em DD/MM/AAAA |
| 4 | `valor_aquisicao` (obrig.) | coluna | `bemValores.vlAquisicao`, `1234,56` |
| 5 | `classificacao` (obrig.) | coluna | descrição do grupo do bem |
| 6 | `categoria` | coluna | `BENS MOVEIS` / `BENS IMOVEIS` pela classificação do tipo do bem |
| 7 | `vida_util`, `percentual_depreciacao_anual`, `percentual_residual` | coluna | do grupo do bem |
| 8 | `tipo_bem` | coluna | descrição da espécie do bem |
| 9 | `estado_conservacao` | coluna | descrição do estado de conservação |
| 10 | `centro_custo` (obrig.) | coluna | organograma nível 1 do bem, `numero-descricao` |
| 11 | `unidade_fisica` (obrig.) | coluna | nome da entidade do bem |
| 12 | `localizacao_fisica` (obrig.) | coluna | descrição da localização física |
| 13 | `responsavel`, `responsavel_cpf` | coluna | pessoa responsável pelo bem |
| 14 | `tag` | coluna | vazio (sem equivalente) |
| 15 | `observacoes` | coluna | `bens.observacao` |
| 16 | `fornecedor`, `fornecedor_cpf_cnpj` | coluna | fornecedor do bem |
| 17 | `comprovante_numero`, `comprovante_data` | coluna | número do comprovante; data do comprovante se existir |
| 18 | `empenho`, `processo` | coluna | `numeroAnoEmpenho`, `numeroAnoProcesso` |
| 19 | Só bens ativos | filtro | exclui `BAIXADO`, `EM_EDICAO`, `AGUARDANDO_TOMBAMENTO` |
| 20 | Entidade | filtro | parâmetro opcional `p_entidade` (vazio = todas do contexto) |
| 21 | Ordem por identificação | ordenação | |

## Decisões sobre ambiguidades

- Quais bens? → só ativos (técnico, 2026-11-30).
- `identificacao` → número da placa (técnico).
- `classificacao` / `categoria` / `tipo_bem` → grupo / móvel-imóvel / espécie (técnico).
- `centro_custo` / `unidade_fisica` / `localizacao_fisica` → organograma N1 / entidade / localização física (técnico), como no arquivo de teste de Itaguaí.
