---
tipo: script
nome: '[Tributos] CBM - Integração de Boletos Pagos'
sistema: tributos
identificador_publico: 75b1cefb-74dd-4ae8-b405-9dea3ce4e2c8
flexibilizado_por: BETHA SISTEMAS - DIRETORIA DE PRODUTOS
fontes_dados:
- Dados.tributosServices.v1.cbm
parametros:
- p_cadastrarContribuinte
- user
- pass
- p_data
- p_data_dia
origem_url: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9261235
extraido_em: '2026-12-02'
versao: '45'
---

# [Tributos] CBM - Integração de Boletos Pagos

1º Script. Responsável por buscar os boletos pagos na API da CBM, cadastra nas Receitas Diversas e depois calcula. Caso o parâmetro "Período de Integração" não for informado, será usado o dia anterior como data inicial e o dia da execução como data final.

## Para que serve

_(a preencher por quem revisar: o que o artefato entrega e quando usar como modelo)_
