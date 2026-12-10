---
demanda: 2026-12-10-porto-real-cnpjs-meios-pagamento-sefaz
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: CNPJs para a extração de meios eletrônicos de pagamento (SEFAZ-RJ)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Empresas cadastradas de janeiro de 2022 em diante | parâmetro "Início de atividade a partir de" (padrão 01/01/2022), critério em `dhInicioAtividade` | sim |
| 2 | CNPJ com 14 caracteres | só pessoa jurídica; pontuação removida; quem não tem 14 caracteres fica de fora | sim |
| 3 | Separados por ponto e vírgula | cada linha termina em `;` (como no exemplo do manual) | sim |
| 4 | CSV compactado em .ZIP, sem acento no nome | `CNPJS_MEIOS_PAGAMENTO_20220101.csv` no resultado `CNPJS_MEIOS_PAGAMENTO_20220101.zip` | sim (o conteúdo do zip não foi baixado: ver observações) |

## Totais

Execução em Porto Real, início de atividade a partir de 01/01/2022. Conferência pelo script `[AGENTE] Conferência - tributos` (9391555, versão 15, só leitura). Ele busca **todos** os econômicos sem critério e filtra a data no código, e também refaz o caminho do script pelo critério:

| Medida | Valor |
|---|---|
| Econômicos na base | 9.181 (todos com data de início de atividade) |
| Início de atividade a partir de 01/01/2022 | 6.053 (pelo código) = 6.053 (pelo critério) |
| — pessoa jurídica / física | 4.708 / 1.345 |
| — por situação | INICIO 4.779; SUSPENSO 719; BAIXADO 390; PROVISORIO 163; IRREGULAR 1; REGULAR 1 |
| Jurídicas sem CNPJ de 14 caracteres (ficam de fora) | 15 |
| CNPJs válidos (com repetição) | 4.693 |
| **CNPJs no arquivo (sem repetição)** | **4.619** (os dois caminhos dão a mesma lista: `iguaisAoIndependente -> true`) |

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Início de atividade a partir de | 01/01/2022 |

## Execuções

- Script `[AGENTE] CNPJs para extracao de meios eletronicos de pagamento (SEFAZ-RJ)`: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393482
  - versão 1: erro "A propriedade retornar não existe. (Linha: 21)", corrigido na versão 2
  - versão 2: Concluído (3,7 s) com RESULTADO, PREFEITURA MUNICIPAL DE PORTO REAL

## Observações para o técnico

- **Abra o RESULTADO antes de mandar para a SEFAZ.** Eu não baixei o arquivo, porque ele tem dados do cliente. Confira se o .zip tem só o `CNPJS_MEIOS_PAGAMENTO_20220101.csv`, com 4.619 linhas no formato `27722859000160;`. Se o Studio puser o CSV dentro de outra pasta ou de um segundo zip, me avise que eu ajusto.
- O manual pede "só CNPJ de estabelecimentos localizados no município" (é o que a caixa de confirmação declara). O script pega todos os econômicos do cadastro da prefeitura. Se houver econômico de fora do município, ele entra.
- Entram todas as situações (baixados, suspensos, provisórios), como combinado. Para mandar só os ativos, é outra regra: avise.
- 15 econômicos de pessoa jurídica estão sem CNPJ de 14 caracteres no cadastro e ficam de fora.
