---
tipo: script
nome: Inserir dividas da Petição na Execução
sistema: tributos
identificador_publico: 4250e463-d65a-47de-b76e-7f0c8a31de87
flexibilizado_por: CUSTOM INFORMATICA LTDA (própria)
fontes_dados:
- Dados.procuradoria.v2.dividas
- Dados.procuradoria.v2.documentosDividaScript
- Dados.procuradoria.v2.execucoesFiscais
- Dados.procuradoria.v2.execucoesFiscaisDividas
parametros: []
origem_url: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9377303
extraido_em: '2026-12-02'
versao: '2'
---

# Inserir dividas da Petição na Execução

esse script pega dividas abertas em execuções abertas, compara as dividas com status de peticionada na petição da execução, e vê se dessas tem alguma que não esteja nem mesmo cadastrada na execução, e as insere na execução (criado por motivos de bug sistematico)

## Para que serve

_(a preencher por quem revisar: o que o artefato entrega e quando usar como modelo)_
