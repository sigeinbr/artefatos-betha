---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: script_leitura
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# CNPJs dos econômicos para a extração de meios eletrônicos de pagamento (SEFAZ-RJ)

## Pedido do cliente (texto original)

> Crie um script que extraia, de acordo com os critérios acima, as empresas cadastradas de janeiro de 2022 para frente. Crie na entidade Custom, sistema Tributos.

"Critérios acima" = página "Solicitação da extração" do manual da SEFAZ-RJ (meios eletrônicos de pagamento), enviada pelo técnico em PDF. Em resumo: relação de estabelecimentos em CSV compactado em .ZIP, CNPJ com 14 caracteres, separados por ponto e vírgula, nome de arquivo sem acentos ou caracteres especiais, e só CNPJs de estabelecimentos do município.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Econômicos com início de atividade a partir de 01/01/2022 | filtro | parâmetro `dataInicial` (Data, obrigatório, padrão 01/01/2022); critério `dhInicioAtividade >= 'AAAA-MM-DDT00:00:00'` |
| 2 | Um CNPJ por linha, 14 caracteres, terminado em `;` | coluna | só contribuinte JURIDICA; tira pontuação; aceita CNPJ alfanumérico; completa com zeros à esquerda se vier numérico curto |
| 3 | Sem CNPJ repetido | total | `unique()`: vários econômicos podem ter o mesmo contribuinte |
| 4 | Arquivo CSV dentro de um .ZIP, nome sem acento | arquivo | `CNPJS_MEIOS_PAGAMENTO_<AAAAMMDD>.csv` no resultado, que sai como `CNPJS_MEIOS_PAGAMENTO_<AAAAMMDD>.zip` (`Resultado.nome`); quebra de linha Windows, ISO-8859-1 |

## Decisões sobre ambiguidades

- Cliente para testar? → Porto Real (PREFEITURA MUNICIPAL DE PORTO REAL). O script fica na Custom.
- "Cadastradas de janeiro de 2022 em diante": qual data? → início de atividade (`dhInicioAtividade` do econômico).
- Quais situações? → todas (inclusive baixados, suspensos e provisórios).
- Período fixo ou parâmetro? → parâmetro de data, com 01/01/2022 como padrão.
- Pessoa física → fica de fora, porque a SEFAZ pede CNPJ (14 caracteres).
