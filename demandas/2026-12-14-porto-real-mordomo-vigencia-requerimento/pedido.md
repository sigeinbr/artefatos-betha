---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: script_grava
recebido_em: 2026-12-14
tecnico: gabriel.maia
---

# Mordomo de API do Maia (Tributos): PATCH da data final de vigência do requerimento

## Pedido do cliente (texto original)

> Ticket 70947 (Movidesk): a cliente quer encerrar uma isenção já deferida sem mudar a situação do
> requerimento para indeferido. Ela pede para alterar a data final de vigência direto no requerimento
> original, mantendo a situação "Deferido". O "Revogação de benefício" sugerido pelo suporte foi recusado.

Pedido do técnico: criar na Custom, para cada sistema, um script único chamado "Mordomo de API do Maia",
que será usado em todos os pedidos de Service Layer daqui em diante. O primeiro uso é um PATCH em
`manutencoesCalculos` com só o `idGerado` e a `dtFimVigencia`. O agente só cria e publica o script:
não executa. O técnico valida e devolve os erros.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Script "Mordomo de API do Maia" na Custom, sistema Tributos | artefato | Criado como `[AGENTE] Mordomo de API do Maia`, por causa da regra do prefixo |
| 2 | PATCH em `manutencoesCalculos` | operação | `https://tributos.betha.cloud/service-layer-tributos/api/manutencoesCalculos` |
| 3 | Corpo só com `idGerado` e o campo alterado | formato | `[{idIntegracao, manutencoesCalculos: {idGerado: {id}, dtFimVigencia}}]` |
| 4 | Não executar | restrição | Publicado, nenhuma execução |

## Decisões sobre ambiguidades

- Nome com ou sem `[AGENTE]`? → Com o prefixo, pela regra inegociável do CLAUDE.md. O técnico renomeia, se quiser.
- Fluxo dos próximos pedidos → publicar o rascunho que houver no Mordomo e criar a versão nova do código nele (um Mordomo por sistema, criado quando o primeiro pedido daquele sistema chegar).
- Token → parâmetro `token` (Senha, obrigatório), enviado como `Authorization: Bearer`.
