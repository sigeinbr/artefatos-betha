---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: script_leitura
recebido_em: 2026-12-14
tecnico: gabriel.maia
---

# Coluna de município no "Empresas sem emissão de NFS-e no período (CSV)" (ajuste)

## Pedido do cliente (texto original)

> pegue esse script e adicione uma coluna de municipio da empresa: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/script/9393502

Script entregue na demanda `2026-12-10-porto-real-empresas-sem-nfse` (e-Nota, sistema 122), já renomeado sem `[AGENTE]` (versão 9). Ajuste feito na cópia `[AGENTE] Empresas sem emissão de NFS-e no período (CSV) (ajuste)` (script 9393910).

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Coluna com o município da empresa | coluna | `MUNICIPIO`, logo depois de `CNPJ`, no formato `NOME - UF`; vem de `municipio(nome, uf)` do `tributos.v2.economicos` (endereço do cadastro econômico) |
| 2 | Todo o resto igual ao script entregue | — | mesmos parâmetros, filtros, linhas e ordem; o RESUMO.txt ganha a contagem "sem município" |

## Decisões sobre ambiguidades

- (do agente) "Município da empresa" = município do endereço do **cadastro econômico** (o estabelecimento no Tributos), que já é a fonte das outras colunas. O econômico tem `municipio(nome, uf)` direto, sem busca extra por linha. Se a prefeitura quiser o município do endereço do **contribuinte** (pessoa), é outra fonte (`contribuinte.enderecos`).
- (do agente) Formato `NOME - UF` numa coluna só, porque o pedido é de uma coluna.
