---
data: '2026-12-17'
sistema: tributos
status: nao_validada
origem: 2026-12-17-custom-mordomo-receita-diversa-contribuinte
tags: [service-layer, patch, receitasDiversas, dividas, contribuinte, migracao]
---

# Trocar o contribuinte do cadastro da receita diversa pelo Service Layer

**Descoberta:** o recurso `receitasDiversas` (`PATCH https://tributos.betha.cloud/service-layer-tributos/api/receitasDiversas`) guarda o contribuinte em `idPessoa`. Schema `receitasDiversasUpdate`: `idGerado.id`, `idPessoa`, `idCreditoTributario`, `idEconomico`, `idImovel`, `idTipoServico`, `descricaoServico`, `nroProcesso`, `dtReceitaDiversa`. O schema marca `idGerado`, `dtReceitaDiversa` e `idPessoa` como obrigatórios; não se sabe se o servidor exige a data no PATCH (`exemplos/tributos/unificacao-rj` manda só `idGerado` e `idPessoa`).

**Ligação com a dívida:** `Dados.tributos.v2.dividas` tem `idReceitaDiversa` e `contribuinte.id`, os dois filtráveis. `Dados.tributos.v2.receitasDiversas` tem `id`, `codigo` e `contribuinte.id` (lido na API de metadados em 2026-12-17). `id` e `codigo` são campos diferentes.

**Causa do problema:** a migração pode deixar a dívida em nome de uma pessoa e o cadastro da receita diversa em nome de outra.

**Como usar:**
```groovy
Dados.tributos.v2.dividas.busca(criterio: "idReceitaDiversa is not null", campos: "id, codigo, idReceitaDiversa, contribuinte(id, codigo, nome)")
// divergente: divida.contribuinte.id != receitaDiversa.contribuinte.id
conteudo = [idIntegracao: "${receita.id}".toString(), receitasDiversas: [idGerado: [id: receita.id], idPessoa: idContribuinteDaDivida]]
```
Agrupe as dívidas por receita diversa antes de enviar: várias parcelas apontam para o mesmo cadastro. Script `[AGENTE] Mordomo de API do Maia` (9393997, versão 4). Não executado: validar com o técnico.
