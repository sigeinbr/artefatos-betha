---
demanda: 2026-12-01-pirai-vales-transporte-quebras
veredito: aprovado
conferido_em: '2026-12-01'
entidade_contexto: PREFEITURA MUNICIPAL DE PIRAI
---

# Conferência: Relação de Vales Transportes com quebra por empresa e por servidor

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Quebra por empresa ("Local de Compra" da foto) | grupo `Empresa` (`empresaCodigo` + `empresaNome`): `linhaTrajeto.rota.empresa` (id + nome fantasia, ou razão social) e o CNPJ no cabeçalho do grupo; o cabeçalho se repete em cada página | sim |
| 2 | Quebra por pessoa | grupo `Servidor` (`matricula`) dentro da empresa | sim |
| 3 | Linha por trajeto: Matrícula, Nome, Linha, Dias Utilizados, Qtde, Valor Unitário, Valor Total | colunas `matricula`, `nomeFuncionario`, `linhaOnibus`, `diasUtilizados` ("dias/30"), `quantidadePasses`, `valorUnitario`, `valorEntidade` (= servidor + entidade, como no PMP) | sim |
| 4 | "Meio de Transporte" da foto | coluna `faixa` com o rótulo "Faixa". O RH não tem o campo "meio de transporte". A faixa traz os dias da semana (ex.: "2,3,4,5,6 FEIRA"), igual ao PMP | parcial (ver observações) |
| 5 | "Valor Total Por Servidor" (Qtde e Valor Total) | rodapé do grupo `Servidor`: `qtdeServidor`, `valorServidor` | sim |
| 6 | Total por empresa | rodapé do grupo `Empresa`: nº de servidores, Qtde e Valor Total | sim |
| 7 | Manter filtros e ordenação do PMP | mesmos parâmetros (Competência, Seleção Avançada, Ordenação, Rota) e mesmo filtro em memória; a ordenação vale dentro de cada empresa | sim |
| 8 | Total geral | resumo "Total geral (N servidor(es))", com cabeçalho e rodapé de página | sim |

## Totais

| Medida | Relatório (v3) | Consulta independente | Diferença |
|---|---|---|---|
| Servidores distintos | 611 | 611 | 0 |
| Qtde de passes | 43.547 | 43.547 | 0 |
| Valor total | 474.264,61 | 474.264,61 | 0 |
| Empresas | 4 grupos | 4 | 0 |
| Maior empresa (subtotal do grupo) | 242.577,51 (496 servidores) | 242.577,51 | 0 |

Consulta independente: `[AGENTE] Conferência - rh` (script 9391097, versão 2), executada no contexto de Piraí. Ela soma direto de `Dados.rh.v1.despesasValeTransporte`, sem esquema nem grupos: compara a competência por texto (`"2026-11"`), soma `valorServidor + valorEntidade` e conta as matrículas e as empresas num mapa. Foram 1.203 linhas de trajeto.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Entidade de contexto | PREFEITURA MUNICIPAL DE PIRAI |
| Competência | Mês anterior (11/2026) |
| Seleção Avançada | vazia |
| Ordenação | Matrícula |
| Rota | vazia (todas) |

## Execuções

- Fonte `[AGENTE] Fonte - Relação de Vales Transportes por empresa` (script 9391096), versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/75/script/9391096
- Relatório `[AGENTE] Relação de Vales Transportes por empresa` (3192422), versão 3: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/75/relatorio/3192422. Executado em Piraí: Concluído (82 páginas, ~30 s)
- Conferência `[AGENTE] Conferência - rh` versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/75/script/9391097. Concluído (resultado via `suspender`)

## Observações para o técnico

- **Origem:** o "Relação de Vales Transportes - PMP" só existe na base de Piraí. Por pedido do técnico, a base de Piraí foi aberta **só para leitura**: a fonte PMP foi lida por VISUALIZAR (salva em `fonte-original-pmp.groovy`). Nada foi editado, copiado nem executado lá.
- **Layout:** o .jrxml do PMP não foi lido, porque baixar exige abrir o editor, o que criaria rascunho na base do cliente. O layout novo parte do .jrxml do "Relação de Vales Transportes - RJ" da Custom (de onde o PMP foi copiado) e segue a foto do modelo.
- **O que a cópia [AGENTE] não tem do PMP:** a fonte PMP acrescentou `valorOrganograma`. A fonte nova continua calculando esse campo (uma busca por matrícula, agora sem repetir), mas o layout novo não o mostra, porque a foto não tem essa coluna. Se o PMP mostra o organograma, inclua a coluna ao aplicar. A coluna "Assinatura" do RJ também saiu, porque não está na foto.
- **"Local de Compra" = empresa da rota** (`linhaTrajeto.rota.empresa`). O código mostrado é o id da pessoa jurídica no Betha, não o código do sistema antigo (na foto, 125254).
- **Dias Utilizados** mostra `quantidadeDias/30`, com o "30" fixo como na foto. Se o cliente quiser os dias do mês da competência, é um ajuste de uma linha na fonte.
- **"Meio de Transporte"** não existe no cadastro do RH. A coluna mostra a Faixa, como o PMP.
- Para aplicar no modelo PMP: troque o código da fonte PMP pelo `fonte.groovy` e suba o `relatorio.jrxml` no relatório PMP. Os nomes dos parâmetros são os mesmos.
