---
demanda: 2026-12-18-resende-espolio-responsavel-demonstrativo-execucao
veredito: aprovado
conferido_em: 2026-12-18
entidade_contexto: PREFEITURA MUNICIPAL DE RESENDE
---

# Conferência: responsável pelo espólio no Demonstrativo de Débitos de Processos de Execução

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Detectar espólio | fonte: contribuinte do Tributos (`contribIdTrib`) com "ESPÓLIO" no nome ou `nome` ≠ `nomeSemEspolio` → `contribEspolio = 'S'` | sim |
| 2 | Nome do responsável logo abaixo do nome do contribuinte | linha nova no cabeçalho (y=94), "Responsável pelo espólio (tipo): nome" | sim |
| 3 | CPF/CNPJ do responsável | coluna CPF / CNPJ da mesma linha, formatado na fonte | sim |
| 4 | Não espólio: layout igual ao de hoje | `printWhenExpression "S".equals($F{contribEspolio})` | sim pelo layout; não executado com contribuinte comum |

## Contagens (Resende)

- Contribuintes do Tributos com "ESPÓLIO" no nome: 25, todos com representante legal (17 Administrador provisório, 8 Inventariante).
- Desses, 43 pessoas na Procuradoria (pelo CPF/CNPJ), com 427 execuções não canceladas. Numa amostra de 10 execuções, as 10 chegam ao representante pelo caminho da fonte (`ajuizamento_situacao.contribIdTrib` → contribuinte do Tributos).
- Amostra de 30 execuções de pessoas com "ESPÓLIO" no nome na Procuradoria: as 30 acham o contribuinte no Tributos e são espólio lá; nenhuma tem representante cadastrado. Nesses casos a linha sai com "não informado no cadastro".

## Execuções

- Fonte `[AGENTE] Fonte - Demonstrativo de Débitos de Processos de Execução (ajuste)` (script 9395223): `classificar.py` = `so_leitura`; publicada.
- Relatório `[AGENTE] Demonstrativo de Débitos de Processos de Execução (ajuste)` (3193864, v2): petição intermediária tipo I, 2024, de um espólio com representante → Concluído, 1 página. A linha "Responsável pelo espólio (Administrador provisório): nome" com o CPF formatado aparece logo abaixo do nome do contribuinte, e o resto do layout desceu sem sobreposição.
- Conferência `[AGENTE] Conferência - espólio e responsável` (script 9395227): só leitura, rodada em Resende várias vezes (`conferencia.groovy`, `conferencia-exemplo.groovy`).

## Limites da conferência

- Não foi executado com contribuinte comum (não espólio) nem com espólio sem representante; os dois casos dependem só do `printWhenExpression` e do texto padrão.
- Uma tentativa com documento inexistente deu erro "codigoExecucao = 0 and" na fonte. O erro já existe na fonte original quando o documento não é achado e não foi mexido.
- Para espólios sem representante no Tributos, o cadastro precisa ser completado no Tributos para o nome aparecer.

## Observações para o técnico

- A fonte depende dos componentes `ajuizamento_situacao`, `acrescimos`, `endereco_utils`, `enumerador` e `utils`, que já existem em Resende.
- Lembrete: renomeie (tire o `[AGENTE]`) e flexibilize para o cliente. O agente não faz essa parte.
