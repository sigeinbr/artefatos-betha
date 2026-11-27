# Fontes de dados: Almoxarifado (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py almoxarifado`. Gere de novo depois de cada `extrair-base`.
- Este arquivo guarda o que foi **explicado a partir dos exemplos**. Nada aqui foi testado ainda numa demanda: quando uma demanda confirmar um campo, a skill `registrar-aprendizado` marca "confirmado" e cita a demanda.
- Sistema 40 no Studio (`/sistemas/40/`).

## Temas mais usados (quantas vezes aparecem nos 67 exemplos)

| Tema | Usos | Para que serve |
|---|---|---|
| `Dados.almoxarifado.v1.movimentoAlmoxarifado` | 80 | cada entrada ou saída de material, já com quantidade e valor; base de saldo, consumo, balancete e demonstrativos |
| `Dados.almoxarifado.v1.materiais` | 23 | cadastro do material (grupo, classe, tipo, unidade) |
| `Dados.almoxarifado.v1.entradaMaterialItem` / `entradaMaterial` | 17 / 13 | nota de entrada: cabeçalho (fornecedor, comprovante, processo) e itens |
| `Dados.almoxarifado.v1.saidaMaterialItem` / `saidaMaterial` | 14 / 14 | nota de saída: cabeçalho (organograma, responsável, local de entrega) e itens |
| `Dados.almoxarifado.v1.entradaMaterialItemLote` / `saidaMaterialItemLote` | 14 / 8 | lotes e validade dos itens |
| `Dados.almoxarifado.v1.posicaoEstoque` | 12 | mínimo, máximo, ponto de reposição, consumo médio e localização física |
| `Dados.almoxarifado.v1.entidades`, `pessoas`, `almoxarifados` | 18 / 17 / 10 | cabeçalho, fornecedores/responsáveis e o almoxarifado (parâmetro quase sempre obrigatório) |

Outros sistemas usados nas fontes do Almoxarifado: `Dados.contratos.v1.empenhos` (empenho da entrada, nas notas de entrada RJ/PMPR), `Dados.compras.v1.processosAdministrativos`, `Dados.compras.v1.materiais`/`classes`.

## Dados.almoxarifado.v1.movimentoAlmoxarifado

| Campo | Significado | Visto em |
|---|---|---|
| `tipoMovimento` | `"ENTRADA"` ou `"SAIDA"`: decide se soma ou subtrai no saldo | relatorio-de-saldo-do-estoque, demonstrativo-mensal-das-operacoes |
| `quantidadeMovimento`, `valorTotalMovimento`, `precoMedio` | quantidade e valor do movimento | relatorio-de-saldo-do-estoque |
| `dataHoraMovimento` | data e hora do movimento; filtro de período | relatorio-de-saldo-do-estoque |
| `almoxarifado(id, descricao)` | almoxarifado do movimento; filtro `almoxarifado.id in (...)` | quase todos |
| `material(id, codigoMaterial, descricao, descricaoCompleta, tipoMaterial, grupo(id, descricao), classe(id, descricao), unidadeMedida(simbolo))` | material | relatorio-de-saldo-do-estoque |
| `materialEspecificacao(id, codigoEspecificacao, descricaoCompleta, unidadeMedida(simbolo))` | especificação: **é a chave do saldo** (o mesmo material pode ter várias) | relatorio-de-saldo-do-estoque |
| `organograma(id, numero, descricao)` | centro de custo/órgão, quando o almoxarifado controla por organograma | relatorio-de-saldo-do-estoque |
| `entradaMaterial(situacaoEntrada, numeroEntrada, dataEntrada, fornecedor(pessoa(nome)), numeroComprovante, naturezaMovimentacao(descricao))` | dados da entrada que gerou o movimento | demonstrativo-mensal-das-operacoes |
| `saidaMaterial(situacaoSaida, numeroSaida, dataSaida, naturezaMovimentacao(descricao), organograma(...))` | dados da saída que gerou o movimento | demonstrativo-mensal-das-operacoes |

**Confirmado na demanda 2026-11-27-porto-real-balancete-por-almoxarifado** (totais conferidos contra as notas):
- `entidade(id, nome)` e `almoxarifado(id, descricao)` funcionam direto na busca do movimento; o critério aceita `entidade.id = X` e `almoxarifado.id in (...)`.
- `entradaMaterial(situacaoEntrada)` e `saidaMaterial(situacaoSaida)` vêm no próprio movimento. Numa prefeitura, até 31/12/2025, nenhum movimento tinha nota não finalizada.
- A soma de `valorTotalMovimento` por almoxarifado é igual à soma de `valorTotalItens` das notas de entrada e de saída `FINALIZADA`.

**Confirmado na demanda 2026-11-27-porto-real-balancete-por-organograma:**
- `organograma(id, numero, descricao)` vem em todos os movimentos de uma prefeitura (11.518 até 31/12/2025, nenhum sem organograma) e é sempre o mesmo da nota (`entradaMaterial.organograma` / `saidaMaterial.organograma`). O critério aceita `organograma.id in (...)`.
- Numa base sem controle de estoque por organograma, a entrada leva o organograma de quem comprou (ex.: a própria prefeitura) e a saída o de quem recebeu: o saldo "por organograma" sai negativo nas secretarias. Avise o técnico quando o pedido for saldo por organograma.
- Os ids de organograma são os da fonte `Dados.compras.v1.organogramas` (lista de parâmetro: `conhecimento/almoxarifado/licoes/2026-11-27-lista-de-organogramas-vem-do-compras.md`).

## Dados.almoxarifado.v1.entradaMaterial

| Campo | Significado | Visto em |
|---|---|---|
| `situacaoEntrada` | situação; os relatórios usam só `'FINALIZADA'` | relacao-de-entradas-rj |
| `numeroEntrada`, `dataEntrada`, `valorEntrada`, `valorTotalItens` | identificação e valores | relacao-de-entradas-rj |
| `fornecedor(id, pessoa(nome, cpfCnpj))` | fornecedor | nota-de-entrada-rj |
| `numeroComprovante`, `numeroAnoProcesso`, `numeroAnoContrato`, `numeroAnoSolicitacao` | nota fiscal, processo, contrato e solicitação (`numero/ano`) | nota-de-entrada-rj, relacao-de-entradas-rj |
| `naturezaMovimentacao(descricao)` | natureza (compra, doação, transferência...) | nota-de-entrada |
| `organograma(numero, descricao)`, `almoxarifado(id, descricao)` | destino | nota-de-entrada |

**Confirmado na demanda 2026-11-27-porto-real-entradas-almoxarifado** (execução Concluído, totais conferidos):
- `numeroComprovante` = "Número do comprovante/NF" e `valorEntrada` = "Valor do comprovante/NF" (descrições do Explorar fontes de dados).
- **Não existe data da NF** em `entradaMaterial`. Os campos de data são `dataEntrada` e `dataCadastro`.
- `entidade(id, nome)` funciona direto na busca de entradas; `estornada` (Boolean) e `serie` também existem.
- `valorEntrada` (valor da NF) pode diferir de `valorTotalItens` (soma dos itens): 106 de 3311 entradas em 2025, numa prefeitura, com diferença total de R$ 1.522,00. Quando o pedido diz "valor da entrada", pergunte qual dos dois; nessa demanda o técnico escolheu a soma dos itens.
- Sem filtro de entidade, a busca traz as entradas de **todas as entidades do banco** do contexto (prefeitura, câmara, fundos).

**Exemplo de referência para "entradas por fornecedor/processo/nota":** `exemplos/almoxarifado/relacao-de-entradas-rj/` e `exemplos/almoxarifado/nota-de-entrada-rj/`.

## Dados.almoxarifado.v1.saidaMaterial

| Campo | Significado | Visto em |
|---|---|---|
| `situacaoSaida` | situação; os relatórios usam só `'FINALIZADA'` | demonstrativo-mensal-das-operacoes |
| `numeroSaida`, `dataSaida`, `valorTotalItens`, `observacao` | identificação | nota-de-saida-rj |
| `organograma(id, numero, descricao)`, `localEntrega(descricao)` | quem recebeu | relatorio-de-saidas-por-centro-de-custo |
| `responsavel(matricula, pessoa(nome), cargo(nome))`, `responsavelRetirada(...)` | responsáveis | nota-de-saida-rj |
| `naturezaMovimentacao(id, descricao, classificacao)` | natureza (consumo, transferência...) | nota-de-saida-rj |

**Confirmado na demanda 2026-11-27-porto-real-balancete-por-almoxarifado:** `dataSaida`, `situacaoSaida`, `valorTotalItens`, `entidade(id)` e `almoxarifado(id)` na mesma busca; `dataSaida` aceita o critério-texto sem aspas (`dataSaida <= 2025-12-31T23:59:59`).

## Dados.almoxarifado.v1.almoxarifados

`id`, `descricao`, `entidade(id, ...)`. No diálogo do parâmetro, a Descrição é a coluna `descricao` (vem como "descricao (opcional)"). É a fonte "Listagem dos almoxarifados" (categoria Geral) para parâmetros de lista; filtre pela entidade escolhida com o filtro avançado de `conhecimento/_geral/licoes/2026-11-27-lista-dependente-de-outro-parametro.md`.

## Dados.almoxarifado.v1.posicaoEstoque

`quantidadeMinima`, `quantidadeMaxima`, `pontoReposicao`, `consumoMedio` e `localizacaoFisica(descricao, localizacaoFisicaPai(...))` (a localização é uma árvore; os exemplos sobem até 7 níveis de `localizacaoFisicaPai`). Visto em: limite-de-saldos-de-materiais, posicao-do-estoque, saldo-de-estoque-por-item.
