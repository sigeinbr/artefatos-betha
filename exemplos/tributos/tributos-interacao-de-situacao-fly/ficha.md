---
tipo: script
nome: '[Tributos] Interação de situação Fly'
sistema: tributos
identificador_publico: 3c4bee5a-1091-4a54-b4e8-78dbe83f5778
flexibilizado_por: BETHA SISTEMAS - DIRETORIA DE PRODUTOS
fontes_dados:
- Dados.tributos.v2.numerosBaixa
- Dados.tributos.v2.pagamentos
parametros:
- nroBaixa
- situacao
- idGuia
- idPagamento
- sistemaOrigem
- dataVencimento
origem_url: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/302099
extraido_em: '2026-12-02'
versao: '12'
---

# [Tributos] Interação de situação Fly

Este script faz a integração da situação dos lançamentos dos sistema E-nota, Livro e Protocolo.  Deve ser realizado um cópia do mesmo e alterado, informando o código da Entidade e o código do Database. Este NÃO tem a necessidade de criar agendamento, pois sua execução é automática. Logo caso seja executado manual, os parâmetros devem ser preenchidos corretamente e ser tornam obrigatórios..

## Para que serve

_(a preencher por quem revisar: o que o artefato entrega e quando usar como modelo)_
