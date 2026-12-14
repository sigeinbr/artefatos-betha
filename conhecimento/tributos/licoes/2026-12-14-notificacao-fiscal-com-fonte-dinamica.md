---
data: '2026-12-14'
sistema: tributos
status: validada
origem: 2026-12-14-porto-real-notificacao-ambiental
tags: [gestao-fiscal, notificacao-fiscal, auto-de-infracao, copiar, fonte-dinamica, sub-relatorio]
---

# Modelo de notificação fiscal (Gestão Fiscal) com layout próprio: copiar e trocar a fonte Padrão por dinâmica

**Contexto:** "Emissão da Notificação Fiscal - Auto de Infração" (relatório 2682312, Betha, sistema 125) é de origem **Padrão** (fonte "Listagem das notificações fiscais (v1)"), natureza **Notificações Fiscais - Auto de Infração**, parâmetro `idNotificacaoFiscal` (Inteiro, obrigatório) e dois sub-relatórios (autos e autoridades fiscais do auto).

**Como fazer:**
1. COPIAR o original (a cópia mantém natureza e parâmetro).
2. Criar a fonte `[AGENTE]` com o parâmetro `idNotificacaoFiscal` (Inteiro, obrigatório).
3. No rascunho da cópia: PROPRIEDADES → Origem **Dinâmica v2** → Script de fonte dinâmica (busca por JS no select2) → SALVAR. O Studio avisa que colunas, filtros e parâmetros dos sub-relatórios perderam a referência: suba o .jrxml novo (RELATÓRIO), clique no ícone de pasta do cartão para ver os sub-relatórios e exclua cada um pelo menu ⋮ → Excluir. O parâmetro `idNotificacaoFiscal` do relatório continua; ligue-o em FONTE DINÂMICA e PUBLIQUE.

**Leitura dos dados (`Dados.gestaoFiscal.v1`, validado em Porto Real):**

```groovy
nf = gf.notificacaoFiscal.busca(criterio: "id = " + idNotificacao)   // FonteDados: nroNotificacao, ano, auto(id, codigo, ano, descricao...), guia(contribuinte), apuracaoFiscal.acaoFiscal.contribuinte
auto = gf.autoInfracao.busca(criterio: "id = " + nf.auto.id, primeiro: true)  // sigla, processoAdministrativo, contribuinte, descricao, dhAuto
gf.autoInfracao.infracoes.busca(parametros: [idAuto: auto.id])          // infracao.descricao = nome da infração
gf.autoInfracao.autoridadesFiscais.busca(parametros: [idAuto: auto.id]) // fiscal.nome, fiscal.matricula
gf.notificacaoFiscalInfracao.busca(criterio: "notificacaoFiscalId = " + nf.id) // infrações da própria notificação
```

- O tipo `Fiscal` não tem cargo: cargo do autuante, se o layout pedir, é texto fixo.
- Campos de cada tema: API de metadados (`conhecimento/_geral/licoes/2026-11-29-campos-das-fontes-pela-api-de-metadados.md`), fonte `gestaoFiscal`.
- Ver também `2026-12-14-termo-do-auto-de-infracao-no-gestao-fiscal.md` (termo do auto, mesmo sistema).
