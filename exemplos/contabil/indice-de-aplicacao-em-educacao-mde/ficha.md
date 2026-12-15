---
tipo: relatorio
nome: Índice de aplicação em educação (MDE)
sistema: contabil
identificador_publico: 4fb044c9-d965-4778-89b5-ec218897973d
flexibilizado_por: CUSTOM INFORMATICA LTDA (própria)
fontes_dados:
- Dados.contabilidade.v1.balanceteMensalEmpenhos
- Dados.contabilidade.v1.despesaConsorcioPrestacaoContas
- Dados.contabilidade.v1.despesaOrcamentaria
- Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita
- Dados.contabilidade.v1.movimentacaoContabilEmpenho
- Dados.contabilidade.v1.operacoesBancarias
- Dados.contabilidade.v1.saldosDisponibilidadeRecursos
- Dados.contabilidade.v1.siconfiRREOAnexoIII
parametros:
- p_dataFinal
- p_entidade
- p_superavitAnterior
- p_superavitPermitido
origem_url: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/68/relatorio/3193566
extraido_em: '2026-12-15'
versao: '4'
fonte_nome: '[AGENTE] Fonte - Índice de aplicação em educação (MDE)'
---

# Índice de aplicação em educação (MDE)

Receita de impostos, despesa empenhada, liquidada e paga e o índice de MDE, com as regras do Anexo 08 do RREO.

## Para que serve

Entrega em uma linha a receita de impostos, o empenhado, o liquidado, o pago e o índice de educação (linha 29 do Anexo 08), com a memória das linhas 22 a 28. Até outubro usa a liquidada; em novembro e dezembro, a empenhada menos os restos sem disponibilidade.

Use como modelo para calcular uma parte de um anexo do RREO sem chamar o componente inteiro, buscando os meses numa consulta só (`mes <= N`).
