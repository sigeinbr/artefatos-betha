# Instruções ao técnico: Baixa do Simples Nacional com CPF/CNPJ alfanumérico

**O agente não executou o script real.** Ele grava baixas de pagamento na base do cliente.

## O que mudou em relação ao "[Tributos] Baixa do Simples Nacional" (versão 34)

Só a leitura do CPF/CNPJ das linhas de detalhe (registro 2) do DAF607:

| Posições | Antes | Agora |
|---|---|---|
| 55-68 | texto de 14; vazio só se fosse `00000000000000` | texto sem espaços, em maiúsculas; vazio se for só zeros **ou só espaços**; aceita letras |
| 75-88 | se começava com `000`, CPF validado pelo serviço; senão, CNPJ | CPF de 11 dígitos com zeros **ou espaços** à esquerda; CNPJ com letras; começando com `000`, tenta CPF e depois CNPJ (com dígito verificador do CNPJ alfanumérico) |

O resto (valores, datas, competência, contribuinte, econômico, crédito/receita e gravação da baixa) é o mesmo código.

## Parâmetros

Os mesmos do original: `baixaAutomaticaId` (Caracter, obrigatório) e `arquivo` (Arquivo, obrigatório). O script é usado pela baixa automática do Tributos, como o original.

## Resultado da simulação

Em PREFEITURA MUNICIPAL DE ITATIAIA, com 6 linhas fictícias: todos os documentos foram identificados certo (CNPJ numérico, CNPJ alfanumérico nas duas posições, CPF com zeros e com espaços, CNPJ alfanumérico começando com `000`). Detalhes em `conferencia.md`.

## Como aplicar

1. Revise o código: `[AGENTE] Baixa do Simples Nacional - CNPJ alfanumerico (ajuste)` (script 9393348), igual a `script.groovy` desta pasta.
2. Aplique no script que a baixa automática de Itatiaia usa (o agente não flexibiliza nem renomeia): renomeie/flexibilize a cópia ou leve a mudança para o artefato do cliente.
3. Na primeira baixa com arquivo real, confira no log as linhas "CPF/CNPJ do contribuinte" e se apareceu algum "ATENÇÃO: CNPJ ... dígito verificador inválido".

## Como desfazer

Volte a usar o script original (versão 34). As baixas gravadas seguem o fluxo normal de estorno da baixa automática do Tributos.

## Limpeza

`[AGENTE] Baixa do Simples Nacional - CNPJ alfanumerico - SIMULACAO` (script 9393350) só serviu para o teste. Pode excluir depois da revisão.
