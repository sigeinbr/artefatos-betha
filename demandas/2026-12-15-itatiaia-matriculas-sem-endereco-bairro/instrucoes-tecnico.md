# Instruções: incluir endereços que faltam (Itatiaia)

Artefatos na Custom/Folha (sistema 33):
- `[AGENTE] Incluir endereco por CSV - SIMULACAO` (script 9394507, v4): só lê. Já executada em Itatiaia.
- `[AGENTE] Incluir endereco por CSV` (script 9394526, v9): **grava**. Quem executa é o técnico, nunca o agente.

## O que aconteceu na primeira execução real (2026-12-16)
- Erro 1 (do script): o `postar` usava `return` dentro do `se`. No BFC isso só sai do bloco, e o status virou erro mesmo com o lote criado (`{"id":...}`). Corrigido na v3.
- Erro 3 (do script): o POST do historico-pessoa montava a pessoa só com campos da fonte `Dados` (sem telefones, contas, filiações) e mandava `raca`/`corOlhos` vazios. Na v7/v9 o script faz GET em `historico-pessoa/<id>`, troca só `enderecos` e devolve o JSON inteiro no POST, com `inicioVigencia` = data de hoje (o histórico antigo fica preservado).
- Erro 2 (dos dados): o `inicioVigencia` foi enviado como `2022-04-30T00:00:00.000`, que a API recusa. Agora vai como `yyyy-MM-dd HH:mm:ss`. Corrigido na v3.
- Efeito no cadastro: **nenhuma pessoa foi alterada** (todos os lotes de `historico-pessoa` falharam). Bairros e logradouros chegaram a ser criados: JARDIM NORMANDY, BOTAFOGO, ENG.PASSOS, VALE DA SANTA CLARA, SÃO BENEDITO, SITIO RECANTO CRISTAIS (bairros) e DAS TRES CACHOEIRAS, GEORGETA M.MARINS MOTTA (logradouros). A simulação v4 confirmou: 0 bairros e 0 logradouros por criar, e nenhum duplicado entre eles. Ao reexecutar, eles são achados, não criados de novo.
- Os 94 endereços continuam pendentes.


## Resultado da simulação (Itatiaia, 2026-12-16, CSV de 94 linhas)
- Linhas lidas: 94. Pessoas achadas pelo CPF: 94 de 94. Já com endereço: 0.
- Cidades: todas achadas, sem ambiguidade. Itatiaia 76, Resende 10, Volta Redonda 3, Barra Mansa 3, Queluz 1 (casou com SP), Bananal 1 (casou com SP).
- Bairros: 87 já existem e 7 linhas criariam bairro (6 nomes: JARDIM NORMANDY, BOTAFOGO, ENG.PASSOS, VALE DA SANTA CLARA, SÃO BENEDITO, SITIO RECANTO CRISTAIS).
- Logradouros: 92 já existem e 2 seriam criados (DAS TRES CACHOEIRAS, GEORGETA M.MARINS MOTTA).
- Endereços que seriam enviados: 94.

## O que o script faz
Para cada linha do CSV, procura a pessoa pelo CPF. Se ela não tem endereço na nuvem, resolve município (só busca), bairro e logradouro (nome igual dentro do município, sem diferenciar caixa, acento e prefixo RUA/AV; cria se faltar) e envia um `historico-pessoa` novo (`criacaoNovoHistoricoCorrente: true`) com os dados atuais da pessoa mais o endereço. Quem já tem endereço é pulado. Escreve `retorno_enderecos.csv` com o status de cada linha (`ENDERECO_INCLUIDO`, `JA_TEM_ENDERECO`, `PESSOA_NAO_ENCONTRADA`, `CIDADE_NAO_ENCONTRADA`, `ERRO_*`).

## Parâmetros
- `arquivos` (Arquivo): CSV com `;`, iso-8859-1, cabeçalho `cpf;logradouro;numero;complemento;cep;bairro;cidade`.
- `limite` (Inteiro): quantas linhas processar. Padrão 1.

## Como executar
1. Arquivo pronto (94 linhas, já convertido): `C:\Users\Neemias\AppData\Local\Temp\claude\s\206098812946\scratchpad\enderecos_itatiaia_94.csv`. Ele tem CPFs: não vai para o repositório. Apague depois.
2. Abra `[AGENTE] Incluir endereco por CSV` (Custom, Folha) e clique em EXECUTAR. Ligue "Executar no contexto de outra entidade" e escolha **PREFEITURA MUNICIPAL DE ITATIAIA**.
3. **Teste (refazer, depois da correção da v9):** anexe o CSV, deixe `limite = 1` e execute. Baixe o RESULTADO (`retorno_enderecos.csv`) e confira o status da linha. Veja a pessoa no sistema: o endereço entrou e os demais dados continuam iguais (estado civil, raça, documentos, datas)?
4. **Carga completa:** execute de novo com `limite = 94`. A pessoa do teste volta como `JA_TEM_ENDERECO`, sem duplicar.
5. A execução da carga completa é demorada (cada gravação espera o lote, 3 s ou mais). Se passar do tempo, o retorno mostra até onde foi. Reexecutar é seguro: quem já tem endereço é pulado.

## Pontos a conferir antes
- **Queluz e Bananal** casaram com cidades de SP (o CSV não traz UF).
- **Número 999999** em várias linhas (significa "S/N"): o script grava como está.
- **CEP × cidade:** o script usa a cidade da coluna e ignora o CEP (uma linha com BOTAFOGO em Itatiaia e CEP 22260000, outra com CEP 36130000).
- **Logradouros genéricos** ("Um", "Dez", "28", "RUA B") viram logradouros com esse nome dentro do município.

## Como desfazer
Não há desfazer automático: o histórico novo da pessoa e os bairros/logradouros criados ficam no cadastro. Por isso o teste com `limite = 1` vem primeiro.
