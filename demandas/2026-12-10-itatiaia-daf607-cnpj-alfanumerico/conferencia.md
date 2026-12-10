---
demanda: 2026-12-10-itatiaia-daf607-cnpj-alfanumerico
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL DE ITATIAIA
---

# Conferência: Baixa do Simples Nacional com CPF/CNPJ alfanumérico no DAF607

O script grava dados (`baixaAutomaticaPagamentos.cria`). Por isso a conferência foi feita **só na simulação**, que é o mesmo código com a gravação trocada por um resumo. O script real foi publicado e **não foi executado**.

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Partir do "[Tributos] Baixa do Simples Nacional" da base Custom | cópia da versão 34 (script 63680) em `[AGENTE] Baixa do Simples Nacional - CNPJ alfanumerico (ajuste)` | sim |
| 2 | Posições 55-68 lidas como alfanuméricas | `lerCampoDocumento(linha, 54, 14)`: texto, sem espaços, em maiúsculas; vazio = só zeros ou só espaços | sim |
| 3 | Posições 75-88 lidas como alfanuméricas | `lerCampoDocumento(linha, 74, 14)`: CNPJ com letras, CPF com zeros ou espaços à esquerda | sim |
| 4 | CNPJ com letras reconhecido e validado | `validarCnpjAlfanumerico`: dígito verificador pelo cálculo novo da Receita (caractere = ASCII − 48). Conferido em Python com o exemplo oficial `12.ABC.345/01DE-35` | sim |
| 5 | Resto do script sem mudança | diff contra `script-original.groovy`: só o bloco de funções novas e a troca do trecho que lia o documento (`TIPO = 'JURIDICA'` até o `validarDocumento` aninhado) por `identificarDocumento(linha)` | sim |

## Simulação (arquivo fictício)

Arquivo montado por `gera-teste-daf607.py`: 1 header e 6 linhas de detalhe com documentos fictícios.

| Linha | Caso | Esperado | Resultado |
|---|---|---|---|
| 2 | CNPJ numérico em 55-68 | PJ | PJ |
| 3 | CNPJ alfanumérico em 55-68 | PJ | PJ |
| 4 | 55-68 zerado, CNPJ alfanumérico em 75-88 | PJ | PJ |
| 5 | 55-68 em branco, CPF com zeros em 75-88 | PF (11 dígitos) | PF |
| 6 | 55-68 em branco, CPF com espaços em 75-88 | PF (11 dígitos) | PF |
| 7 | 55-68 zerado, CNPJ alfanumérico começando com `000` em 75-88 | PJ | PJ |

Contagens da simulação: 7 linhas lidas, 6 baixas que seriam criadas, 0 contribuintes já existentes (são fictícios), 6 por receita diversa. A configuração de receitas do Simples existe na entidade ("config ok"), a competência 11/2025 foi encontrada e o crédito/receita de receita diversa também.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| BaixaAutomaticaId | `SIMULACAO` (ignorado pela simulação) |
| Arquivo | arquivo fictício de `gera-teste-daf607.py` |

## Execuções

- Script real `[AGENTE] Baixa do Simples Nacional - CNPJ alfanumerico (ajuste)` versão 3: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393348 (publicado, **não executado**)
- Simulação `[AGENTE] Baixa do Simples Nacional - CNPJ alfanumerico - SIMULACAO` versão 4: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393350, Concluído com o resumo "SIMULACAO OK" no ERRO (o resumo sai por `suspender`)
  - versões 2 e 3 da simulação pararam na linha 2: o `retornar` dentro de `se { }` não saía da função (ver lição)

## Observações para o técnico

- Não houve teste com arquivo real no layout novo. Se a Receita/Serpro preencher campo vazio de outro jeito (nem zeros nem espaços), o script para com "CPF/CNPJ não informado" e mostra o conteúdo das posições.
- CNPJ com dígito verificador inválido nas posições 55-68 ou 75-88 (sem `000` no começo) não interrompe: só sai "ATENÇÃO" no log, como o original, que não validava esses campos.
- A simulação não chama `contribuintes.validarCpfCnpj` (valida o CPF localmente). O script real continua usando o serviço da Betha para CPF; para CNPJ usa a validação local, porque não sabemos se o serviço aceita letras.
- Só o Simples Nacional foi alterado. O pedido cita também o DAF607 do ISS Substituto Tributário: se houver script próprio para ele, é outra demanda.
