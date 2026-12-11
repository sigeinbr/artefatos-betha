---
demanda: 2026-12-10-porto-real-empresas-sem-nfse
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Empresas sem emissão de NFS-e no período (CSV)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Script no sistema de nota que gera CSV | script `[AGENTE] Empresas sem emissão de NFS-e no período (CSV)` no e-Nota (sistema 122); resultado `EMPRESAS_SEM_NFSE_<inicial>_<final>.zip` com o `.csv` e um `RESUMO.txt` | sim |
| 2 | Nome | coluna `NOME` (nome do contribuinte do econômico) | sim |
| 3 | CNPJ | coluna `CNPJ` (14 caracteres, sem pontuação; um por linha, sem repetição) | sim |
| 4 | Telefone | coluna `TELEFONE` (telefone do contribuinte no cadastro) | sim |
| 5 | E-mail | coluna `EMAIL` (e-mail do contribuinte no cadastro) | sim |
| 6 | Não emitiu nota da data ___ até ___ | parâmetros `Data inicial` e `Data final` (obrigatórios); CNPJ sem nenhuma NFS-e no e-Nota com emissão no período (o dia final entra inteiro) | sim |
| 7 | Optante do Simples ou não | parâmetro `Optante do Simples Nacional` (Todos / Sim / Não) e coluna `OPTANTE_SIMPLES` | sim |
| 8 | Só empresas ativas no período (resposta do técnico) | econômico de pessoa jurídica com início de atividade até a data final e situação ativa (ou encerrado depois da data final) | sim |

## Totais

Execução do script em Porto Real, 01/11/2026 a 30/11/2026. A consulta independente é o `[AGENTE] Conferência - e-Nota` (9393513, versão 3, só leitura). Ela lê as notas **uma busca por dia**, filtra a situação do econômico **no critério** (no servidor) e não no código, e testa uma amostra pela busca de nota **por prestador**.

| Medida | Script | Consulta independente | Diferença |
|---|---|---|---|
| Notas consideradas no período | 32.008 | 32.008 | 0 |
| CNPJs que emitiram nota no período | 2.918 | 2.918 | 0 |
| Econômicos PJ ativos que emitiram (fora da lista) | 670 | 670 | 0 |
| **Empresas no arquivo (Optante = Todos)** | **6.052** | **6.052** | 0 |
| Amostra: 20 CNPJs da lista com nota do prestador no período | — | 0 de 20 | ok |
| Controle: 5 CNPJs que emitiram, achados pela mesma busca | — | 5 de 5 | ok |

Arquivo lido em memória na página do Studio. Só contagens foram anotadas, e nada foi baixado.

| Conferência do CSV (Optante = Todos) | Valor |
|---|---|
| Linhas (sem o cabeçalho) | 6.052 |
| Linhas com 5 colunas | 6.052 |
| CNPJs com 14 caracteres / distintos | 6.052 / 6.052 |
| Com telefone / com e-mail | 4.584 / 2.141 |
| OPTANTE_SIMPLES = SIM / NAO | 25 / 6.027 |

Filtro do Simples: com Optante = Sim, o arquivo saiu com **25 linhas, todas SIM**, igual à contagem de SIM do arquivo com Todos.

Composição (resumo do script): 9.181 econômicos lidos; 1.550 fora por pessoa física ou sem CNPJ de 14 caracteres; 870 fora por não estarem ativos no período; 670 fora por terem emitido nota. Os 6.052 restantes são CNPJs distintos: um CNPJ com mais de um econômico entra uma vez.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Data inicial | 01/11/2026 |
| Data final | 30/11/2026 |
| Optante do Simples Nacional | Todos; Sim |

## Execuções

- Script `[AGENTE] Empresas sem emissão de NFS-e no período (CSV)`: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/script/9393502
  - versões 2 a 8: erros e diagnósticos (filtro de data das notas, enums em texto, campos `principal`, cadastro do e-Nota sem situação). Ver as lições.
  - versão 9: Concluído (44 s) com RESULTADO, Optante = Todos; Concluído (20 s) com RESULTADO, Optante = Sim. PREFEITURA MUNICIPAL DE PORTO REAL.
- Conferência `[AGENTE] Conferência - e-Nota`: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/script/9393513
  - versão 2: a amostra sem conferir o CNPJ da nota achada deu 20 de 20 (a busca por prestador sem comparar o CNPJ não serve de prova). Corrigido na versão 3.
  - versão 3: contagens acima.

## Observações para o técnico

- **"Ativas no período" vem do cadastro econômico do Tributos**, que o e-Nota também lê. No cadastro de contribuintes do próprio e-Nota, a situação do econômico está vazia em 27.062 dos 27.070 PJ, e só 69 estão "autorizados" a emitir. Esses campos não servem para isso. Regra usada: pessoa jurídica, início de atividade até a data final e situação Ativado, Início, Reinício, Provisório, Regular ou Irregular. Um econômico baixado, suspenso ou cancelado só entra se a data da situação for depois da data final. O Tributos não guarda o histórico da situação, só a atual.
- **Optante do Simples:** vale o último movimento do Simples (Tributos) com data de efeito até a data final. Sem movimento, vale o campo "optante do Simples" atual do econômico. Em Porto Real o cadastro tem pouca informação: só 29 CNPJs com movimento e 25 optantes na lista. Se a prefeitura esperava muito mais optantes, o cadastro do Simples precisa ser atualizado no Tributos; o script não tem de onde tirar.
- **Telefone e e-mail** são os do contribuinte no cadastro do Tributos: 1.468 sem telefone e 3.911 sem e-mail.
- **Notas que contam como emitidas:** qualquer NFS-e no período, inclusive cancelada ou substituída. Não contam rascunho, nota rejeitada pelo ambiente nacional nem nota de homologação. O cruzamento é pelo CNPJ do prestador.
- 2.918 CNPJs emitiram nota em novembro, mas só 670 estão entre os econômicos PJ ativos. Os demais são prestadores sem econômico ativo no cadastro (de fora do município, pessoa física, baixados...).
- Na linha "Fora pelo filtro do Simples", o `RESUMO.txt` conta econômicos, não CNPJs (um CNPJ com dois econômicos conta duas vezes).
- O período inteiro de novembro levou de 20 s a 44 s. Períodos longos (um ano) leem mais notas e devem demorar mais.

## Versão no Tributos (pedido de 2026-12-11)

O técnico pediu o mesmo script no **Tributos** (sistema 58), com os mesmos filtros, para ver se sai a mesma informação em Porto Real.

**Resultado: não sai.** O Tributos não enxerga as notas do e-Nota.

- Fontes que um script do Tributos enxerga (API de metadados, `@current` = Tributos): não há `notaEletronica` nem `notaEletronicaParc`. As únicas fontes com NFS-e são `monitorDfe.v1.nfs` (Monitor DF-e) e as declarações de ISS (`arrecadacao2.v1.declaracoes`), que não são a nota emitida.
- Criado `[AGENTE] Empresas sem emissão de NFS-e no período (CSV)` no Tributos (script 9393653), com os mesmos 3 parâmetros e o mesmo código, trocando só a leitura das notas por `Dados.monitorDfe.v1.nfs` (`script-tributos.groovy`). Executado em PREFEITURA MUNICIPAL DE PORTO REAL, 01/11/2026 a 30/11/2026, Todos:
  - versão 1 (critério `dataHoraEmissao >= 2026-11-01 and dataHoraEmissao < 2026-12-01`): **erro** "Erro na leitura dos dados da fonte monitorDfe.v1.nfs.busca, motivo: Erro interno do servidor".
  - versões 2 a 6 (diagnóstico só leitura, `primeiro: true`, sem critério): todas com **erro**, com qualquer conjunto de campos: `situacao` → "O campo 'situacao' não existe em 'nfs'"; `id, dataHoraEmissao, situacaoNfs, prestador(...)` e `chaveAcesso, codigoVerificacao` → `java.lang.Number.valueOf(java.lang.String)`; `id, prestador(cpf_cnpj)` → "O tipo 'Object' não existe"; `id, numero, dataHoraEmissao` → "Não há um valor padrão definido para o tipo java.lang.Number".
  - versão 7: código completo de volta (igual a `script-tributos.groovy`), sem nova execução.
- Não houve números para comparar com os 6.052 do e-Nota.

**Conclusão:** para essa lista, use o script do **e-Nota** (9393502). Ele já lê o cadastro econômico e o Simples do Tributos, então o resultado é o que o Tributos daria se tivesse as notas. O script 9393653 no Tributos fica como registro da tentativa: não deve ser entregue.
