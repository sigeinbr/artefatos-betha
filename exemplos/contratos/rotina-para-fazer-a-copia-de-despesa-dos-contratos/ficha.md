---
tipo: script
nome: Rotina para fazer a cópia de despesa dos contratos
sistema: contratos
identificador_publico: 97f828ca-65c2-48c4-b925-4410366913ff
flexibilizado_por: BETHA SISTEMAS - DIRETORIA DE PRODUTOS
fontes_dados:
- Dados.contabilidade.v1.balanceteOrcamentarioDespesaDiario
- Dados.contabilidade.v1.relacionamentoRecurso
- Dados.contratos.v1.contratacoes
- Dados.contratos.v1.despesas
- Dados.contratos.v1.parametrosExercicios
parametros:
- pContratacaoOrigem
- pContratacaoDestino
- pExercicioOrigem
- pExercicioDestino
- pEntidade
origem_url: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/103/script/9220602
extraido_em: '2026-11-27'
versao: '7'
---

# Rotina para fazer a cópia de despesa dos contratos

Script que executa a cópia de despesas vinculadas a contratações entre exercícios distintos. Os exercícios de origem e destino são definidos por parâmetros fornecidos na execução. Durante o processo, o campo "Valor Estimado (R$)" será preenchido automaticamente com o valor 1, para ajustes posteriores conforme necessário.

## Para que serve

_(a preencher por quem revisar: o que o artefato entrega e quando usar como modelo)_
