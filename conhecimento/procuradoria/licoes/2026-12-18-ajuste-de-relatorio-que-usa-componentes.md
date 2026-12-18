---
data: '2026-12-18'
sistema: procuradoria
status: validada
origem: 2026-12-18-resende-espolio-responsavel-demonstrativo-execucao
tags: [procuradoria, componentes, importar, peticao-intermediaria, documentosDivida, contribIdTrib]
---

# Ajuste de relatório da Procuradoria que usa componentes do cliente

**Contexto:** o "Demonstrativo de Débitos de Processos de Execução" (natureza Petição Intermediária, Procuradoria = sistema 126) existia só em Resende. O técnico importou o relatório e a fonte para a Custom.

**Descobertas:**
- A fonte faz `importar "ajuizamento_situacao"`. Sem o componente na Custom, a cópia falha com "Script com identificador 'ajuizamento_situacao' não encontrado". Depois aparece "Ocorreu um erro na importação do componente <ajuizamento_situacao>" até que existam também os componentes que ele importa: `acrescimos`, `endereco_utils`, `enumerador` e `utils`. Antes de testar, liste os `importar` da fonte e dos componentes e peça ao técnico que importe todos de uma vez.
- A cópia `[AGENTE]` do relatório continuou apontando para a fonte original. Para trocar: no editor, PROPRIEDADES → Script de fonte dinâmica. Depois confira o mapeamento dos parâmetros.
- `getAjuizamentoSituacao(codigoExecucao)` devolve `contribIdTrib`, que é o `id` de `Dados.tributos.v2.contribuintes`. Use esse id; `contribCodigo` com `codigo = '...'` não achou nenhum.
- Os parâmetros do relatório (`idDocumento`, `tipoDocumento`, `anoDocumento`) são de `Dados.procuradoria.v1.documentosDivida`, que só aceita esses três em `parametros` (sem critério). Para achar um documento de teste, use `Dados.procuradoria.v2.documentosDividaScript.buscar(criterio: "codigoExecucaoFiscal = X", campos: "idDocumento, tipoDocumento, anoDocumento, tipoPeticaoIntermediaria")`. A petição intermediária tem `tipoDocumento = 'I'`; CDA é `'C'`. O `idPeticao` da execução fiscal não é o `idDocumento`.
- Documento inexistente: a fonte original quebra com "codigoExecucao = 0 and" (o critério de reserva termina em `and`). Isso não é erro do ajuste.
