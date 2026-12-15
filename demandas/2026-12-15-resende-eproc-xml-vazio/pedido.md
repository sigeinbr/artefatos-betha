---
cliente: Prefeitura de Resende
entidade: PREFEITURA MUNICIPAL DE RESENDE
sistema: procuradoria
tipo: script_grava
recebido_em: 2026-12-15
tecnico: gabriel.maia
---

# Corrigir a leitura do retorno do EPROC (TJRJ)

## Pedido do cliente (texto original)

> O script "Integração com Tribunal de Justiça - EPROC - TJRJ" dá erro em Resende: "Erro ao executar função de leitura XML (proximo). Detalhes: Unexpected EOF in prolog at [row,col {unknown-source}]: [1,0]". Corrigir e criar uma cópia na Custom, no sistema Procuradoria, para o técnico colar em Resende e testar.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Não falhar com "Unexpected EOF in prolog" ao ler o retorno | correção | leitura do retorno e da advertência |
| 2 | Cópia corrigida na Custom, em Procuradoria | entrega | com o mesmo parâmetro `idExecucaoFiscal` |
| 3 | Manter o envio e as gravações como estavam | restrição | |
| 4 | ~~Enviar CEP, logradouro e bairro do imóvel nas CDAs de IPTU~~ | cancelado | autorizado e depois desfeito a pedido do técnico em 2026-12-15: os três campos continuam indo como "null" |
| 5 | Juntar a versão que roda em Resende (2026-12-14) com a cópia | correção | autorizado pelo técnico em 2026-12-15, depois do teste da versão 3 |

## Decisões sobre ambiguidades

- O original lido foi o da Custom (script 9246231): mesma versão (5) e mesmas datas de criação e atualização do print de Resende. A base do cliente não foi aberta. **Isso estava errado:** Resende rodava uma versão mais nova (2026-12-14), com endereço do EPROC, competência e foro próprios.
- Senha do EPROC: fica em branco na cópia e no repositório; o técnico preenche em Resende.
- Mantido da cópia: execução fiscal que já tem processo não é reenviada (a versão de 2026-12-14 reenviava).
