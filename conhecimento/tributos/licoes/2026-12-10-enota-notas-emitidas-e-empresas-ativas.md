---
data: '2026-12-10'
sistema: tributos
status: validada
origem: 2026-12-10-porto-real-empresas-sem-nfse
tags: [e-nota, nota-eletronica, notaEletronicaParc, notasFiscais, dhEmissao, economicos, simples-nacional, cnpj, csv]
---

# e-Nota (sistema 122): notas emitidas por período e quem são as empresas "ativas"

**Pedido típico:** lista (CSV) das empresas que **não** emitiram NFS-e num período, com nome, CNPJ, telefone, e-mail e Simples. O script fica no **e-Nota** (id 122 na URL do Studio), que enxerga as fontes `notaEletronica`, `notaEletronicaParc` e também `tributos`.

**Descobertas (Porto Real, execução Concluído e conferida por outro caminho):**

1. **Notas por período:** use `Dados.notaEletronicaParc.v1.notasFiscais`. O critério de data vai **sem aspas e sem hora**:
   - `dhEmissao >= 2026-11-01 and dhEmissao < 2026-12-01` → ok (para o dia final inteiro, use `< data final + 1 dia`: `Datas.adicionaDias(dataFinal, 1)`).
   - `dhEmissao >= 2026-11-01T00:00:00` (sem aspas) → "Error reading entity from input stream".
   - `dhEmissao >= '2026-11-01T00:00:00'` ou `'2026-11-01'` (com aspas) → `SQLGrammarException: could not extract ResultSet`.
   - `Dados.notaEletronica.v1.notasFiscais` com data → "Erro interno do servidor". Não use para período.
   - Campos úteis: `homolog`, `situacao`, `dadosPrestador(codigo, inscricao, nome, email, telefone)`. Na `Parc`, **`situacao` (e os outros enums) chegam como texto**: `nota.situacao?.valor` dá "No such property: valor for class: java.lang.String". Compare com `"${nota.situacao}"`. Valores: NORMAL, CANCELADA, SUBSTITUIDA, RASCUNHO, AGUARDANDO_VALIDACAO_*, EMISSAO_REJEITADA_PELO_AMBIENTE_NACIONAL.
   - Cruze o prestador pelo CNPJ (`dadosPrestador.inscricao` sem pontuação). O `codigo` do prestador é o do e-Nota, não o do Tributos.
2. **"Empresas ativas" não sai do cadastro do e-Nota:** em `notaEletronicaParc.contribuintes` (27 mil PJ em Porto Real), `situacaoEconomico` estava vazio em quase todos, e `autorizacaoEmissaoNf` era AUTORIZADO em só 69. Use o cadastro econômico do Tributos, lido do próprio e-Nota: `Dados.tributos.v2.economicos` com `situacao` (ATIVADO, INICIO, REINICIO, BAIXADO, SUSPENSO, CANCELADO, PROVISORIO, IRREGULAR, REGULAR), `dtSituacao`, `dhInicioAtividade`, `optanteSimples`, `optanteMei`, `nfseAutorizado` e `contribuinte(nome, cpfCnpj, tipoPessoa, email, telefone)`. O critério `situacao in ('ATIVADO', ...)` funciona.
3. **Simples Nacional:** `Dados.tributos.v2.movimentacoesSimples` (`dtEfeito`, `optante.valor`, `contribuinte(cpfCnpj)`) tem o histórico; sem movimento, use `economicos.optanteSimples`. Em Porto Real havia só 29 CNPJs com movimento e 14 movimentos no e-Nota (`notaEletronicaParc.listaMovimentoSimplesNacionalContribuinte`, que tem `optante` em texto e `pessoa(id)`).
4. **Contatos no e-Nota:** `notaEletronica.pessoas` com `pessoasTelefones(telefone)` e `pessoasEmails(email)`. O campo `principal` existe nas fontes `pessoasTelefones`/`pessoasEmails` avulsas, mas **não** dentro de `pessoas`: "O campo 'principal' não existe em 'PessoasEmails'".

**Como usar:** ver `demandas/2026-12-10-porto-real-empresas-sem-nfse/script.groovy` (notas do mês, 32 mil, em ~40 s) e a conferência `conferencia.groovy` (notas dia a dia + econômicos filtrados no critério).
