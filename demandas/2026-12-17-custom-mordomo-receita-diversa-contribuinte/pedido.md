---
cliente: Não informado pelo técnico
entidade: Não informada pelo técnico
sistema: tributos
tipo: script_grava
recebido_em: 2026-12-17
tecnico: gabriel.maia
---

# Mordomo de API do Maia (Tributos): PATCH do contribuinte da receita diversa

## Pedido do técnico (resumo, sem nomes de pessoas)

> Usar o `[AGENTE] Mordomo de API do Maia` para um PATCH em receitas diversas que troque o contribuinte
> do cadastro. O PATCH fica dentro da leitura das dívidas que têm uma receita diversa como referente, com a
> verificação: a dívida é de uma pessoa e o cadastro da receita diversa está em outra pessoa (erro de
> migração). Exemplo citado: receita diversa 176338563. Não executar, só criar o script.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Usar o Mordomo do Tributos (script 9393997) | artefato | Versão 4 publicada |
| 2 | Ler as dívidas com receita diversa como referente | filtro | `dividas`, `idReceitaDiversa is not null` |
| 3 | Só quando o contribuinte da dívida difere do contribuinte do cadastro | verificação | `divida.contribuinte.id` x `receitasDiversas.contribuinte.id` |
| 4 | PATCH do contribuinte no cadastro da receita diversa | operação | `receitasDiversas`, corpo só com `idGerado` e `idPessoa` |
| 5 | Não executar | restrição | Nenhuma execução, nem simulação |

## Decisões sobre ambiguidades

- Quem é o certo, a dívida ou o cadastro? → A dívida, pelo exemplo do técnico. O cadastro recebe o contribuinte da dívida.
- Dívidas da mesma receita diversa em nome de pessoas diferentes → decisão do agente: não envia e imprime `CONFLITO`.
- Situação da dívida → decisão do agente: lê todas, inclusive pagas e canceladas (o pedido não restringe).
- Parâmetro `idReceitaDiversa` (opcional) → acrescentado pelo agente para testar com uma só receita diversa antes de rodar tudo.
