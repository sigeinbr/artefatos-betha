# Ajustes no componente de dados (cópia `[AGENTE]`)

Campos novos `g_*` nos mapas, para o componente de estrutura montar os arquivos no leiaute 03/11/2020. Nenhum campo existente foi alterado.

| Mapa | Campos acrescentados |
|---|---|
| aposentados e aposentados baixas | `g_codigo_ibge`, `g_nome_ente`, `g_uf_ente`, `g_tipo_fundo`, `g_tipo_poder`, `g_co_poder`, `g_teto` (da entidade e do parâmetro); `g_dt_ing_ente` (data de admissão na origem), `g_nu_dependentes`, `g_tempo_mun`, `g_tempo_est`, `g_tempo_fed` (dias, das experiências anteriores) |
| pensionistas e pensionistas baixas | os 7 da entidade; `g_tipo_instituidor` (campo adicional PROGETEC, padrão 2), `g_tipo_relacao` (grau do dependente 1–6, senão `relacao_pensionista`, senão 6), `g_vl_compens` (rubricas AJUDA_COMPENSATORIA) |
| pensionistas baixas | `dt_baixa` passa a receber a data da cessação (`apos.dataInicial`), que antes ficava só em `dataSituacao` |

`co_poder` do mapa de aposentados trazia `tipoPoder` (administração direta/indireta); o arquivo novo usa `g_co_poder` (`codigoPoder`).

# Regras no componente de estrutura

- `IN_ABONO_PERMANENCIA`, `IN_PREV_COMP`, `IN_PARID_SERV`: 1 = Sim, 2 = Não (dicionário). Antes saía 0/1 ou vazio/"NAO".
- Tempos de contribuição: inteiros, em dias.
- `CO_TIPO_POPULACAO` dos aposentados: 4 (civil) ou 9 (militar, massa 2); o parâmetro de população cobrida só vale para os ativos.
- Baixas de aposentados/pensionistas: `CO_SITUACAO` 12 = falecido (motivo de baixa 13 do script) e 13 = benefício cessado (demais motivos). Servidores: o script já gravava 12 = exonerado/demitido e 13 = falecido.
- Valores monetários e teto com duas casas e vírgula.
