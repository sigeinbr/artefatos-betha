# Fontes de dados: Folha (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py folha`. Gere de novo depois de cada `extrair-base`.
- Este arquivo guarda o que foi **observado nos exemplos** e explicado lendo o código. **Nada aqui foi confirmado numa demanda ainda.** Quando uma demanda confirmar um campo, a skill `registrar-aprendizado` marca "confirmado" e cita a demanda. O que é dedução diz "provável".
- Sistema 33 no Studio (`/sistemas/33/` no `origem_url` das fichas).
- Base: 251 exemplos válidos de `exemplos/folha/` (167 relatórios, 84 scripts; 128 da Betha e 123 próprios da Custom).
- O `fontes-observadas.md` **não** lista os campos pedidos nos métodos especiais (`buscaEventosDaFolha`, `buscaComposicoesBasesFolha`, `buscaHistoricoMatricula` etc.). As tabelas abaixo trazem esses campos, lidos no código.

## Ativos usados

Como contei: script Python (rodado com `python -I`) sobre os 251 `*.groovy`. Antes de contar: tirei comentários `//` de linha inteira e `/* */`; juntei chamadas quebradas em linhas; troquei a forma com colchetes `Dados['folha'].v2` por `Dados.folha.v2` (usada nos 20 scripts de crédito em banco, ex.: `arquivo-de-credito-em-banco-hsbc-bamerindus-240`, linhas 167–168). "Usos" = ocorrências de `Dados.<ativo>.<versão>` no código, **inclusive declarações de variável nunca consultadas**. "Exemplos" = em quantos aparece; R/S = relatórios/scripts.

| Ativo | Usos | Exemplos (R/S) |
|---|---|---|
| `Dados.pessoal.v2` | 543 | 184 (142/42) |
| `Dados.folha.v2` | 226 | 149 (108/41) |
| `Dados.dinamico.v2` | 168 | 168 (167/1): todos os relatórios e 1 script |
| `Dados.folha.v1` | 33 | 20 (11/9) |
| `Dados.'folha-integracao'.v1` | 33 | 28 (12/16): integração contábil, SIOPE, e-Sfinge, provisões |
| `Dados.pessoal.v1` | 21 | 9 (4/5) |
| `Dados.rh.v1` | 13 | 9 (5/4) |
| `Dados.pessoal.esocial.v1` | 7 | 4 (4/0): retornos S-5001/S-5002 e eventos enviados |
| `Dados.'folha-minhafolha'.v2` / `.v1` | 4 / 2 | 4 / 2 |
| `Dados.suite.autorizacoes.v1`, `Dados.suite.licenciamento.v1` | 2 / 1 | 2 / 1 |

- O nome com hífen exige aspas: `Dados.'folha-integracao'.v1` (`relatorio-de-provisoes-modelo-detalhado`, linha 78).
- 20 exemplos (todos scripts) não chamam `Dados.*`: os arquivos RAIS, SEFIP, MANAD, atuariais e SICOPREV fazem tudo dentro de componentes (`importar("rais_registro_tipo_0")`, `importar("sicoprev_estrutura_2024")`); 5 usam só `Http` ou lógica própria (`auditoria-frontin-neemias-linha-do-tempo`, `e-social-atualizacao-do-historico-de-eventos`, `implantacao-migrar-formulas-dos-eventos` e os dois `z-fora-do-mercado-integracao-contabil-importar-json-*`).
- Componentes (`importar(...)`): 164 nomes em 143 exemplos. Os mais usados: `utilitario_parametro` (97 exemplos, quase sempre como `UtilParam`), `dados_historico_matricula` (39), `utilitarios_folha` (14), família `dirf_*` (3 a 8 cada), `commons_sefip` (6), `integracao_contabil_service` (6).

Código idêntico (mesmo hash): `relatorio-de-resumo-mensal-da-folha` = `staf-r-provisionamento-de-ferias-13`; `comprovante-de-rendimentos-dirf-pgd-c` = `-rj`; `1-8-ficha-cadastral-funcional-pessoal-rj` = `ficha-cadastral-de-funcionario-rj`; `comprovante-de-rendimentos-esocial` = `-livre`; `documento-geral-resolucao` = `pm-itaguai-resolucao-de-retificacao` = `resolucao-de-20-dias-de-ferias-rj`; `termo-aditivo-lei-no-4-084-2023` = `-pa-no-4598-2026`; `custom-resolucao-de-ferias` = `-relatorio`; `relatorio-de-niveis-salariais-rj` = `-protec`; `ficha-financeira-totalizador` = `-rj`; `relatorio-de-recibo-de-ferias` = `-modelo-2`. As contagens contam cada cópia.

## Temas mais usados

Mesma contagem. Quando o código guarda a fonte numa variável e chama um método especial (`fonte.buscaDependente(...)`), o uso conta para o tema da variável (`pessoaFisica`).

| Tema | Usos | Exemplos (R/S) | Para que serve |
|---|---|---|---|
| `pessoal.v2.matriculas` | 145 | 136 (116/20) | o vínculo (matrícula): tipo, situação, cargo, organograma, conta de pagamento, rescisão. Também dá a lotação física (`buscaMatriculaLotacaoFisica`) |
| `pessoal.v2.pessoaFisica` | 137 | 102 (84/18) | a pessoa: documentos, nome social, dependentes, filiação, endereço, contas |
| `folha.v2.remuneracoes` | 106 | 103 (71/32) | **a folha calculada** (uma linha por matrícula × competência × processamento). Eventos e bases saem por métodos dela |
| `pessoal.v2.historicoMatricula` | 50 | 50 (44/6) | a matrícula como estava numa data (salário, cargo, organograma da época). 8 exemplos só declaram |
| `pessoal.v2.organogramas` | 46 | 33 (30/3) | descrição da unidade por `numero`; responsável |
| `pessoal.v2.entidade` | 44 | 44 (27/17) | dados da entidade logada (`buscaEntidade`): nome, CNPJ, endereço, responsável |
| `folha.v2.configuracaoEvento` | 24 | 23 (21/2) | cadastro dos eventos (rubricas): código, tipo, classificação, eSocial |
| `pessoal.v2.afastamentos` | 23 | 21 (21/0) | afastamentos da matrícula (licenças, auxílio-doença, demissão) |
| `folha.v1.remuneracoes` | 16 | 14 (10/4) | a mesma folha na versão 1 (ver "v1 × v2") |
| `folha.v2.periodoAquisitivo` | 14 | 14 (13/1) | períodos aquisitivos de férias (`buscaPeriodoAquisitivo`) |
| `pessoal.v2.manutencaoEstabelecimento` | 14 | 14 (14/0) | parâmetros da entidade por vigência: regime do IRRF, encargos, RPPS |
| `pessoal.v2.configuracoesOrganogramas` | 13 | 13 (13/0) | níveis da máscara do organograma (dígitos por nível) |
| `pessoal.v2.cargo` | 12 | 9 (4/5) | cadastro de cargos; campos adicionais do cargo |
| `folha.v2.encargosInssFgts` | 10 | 10 (10/0) | valores de INSS/FGTS/SAT por folha (guia, eSocial) |
| `folha.v2.motivosRescisao` | 10 | 10 (10/0) | descrição do motivo de rescisão por id |
| `folha.v1.configuracaoEvento` | 7 | 3 (3/0) | eventos e as bases que compõem (`compoemBases`) |
| `pessoal.v2.nivelSalarial` | 7 | 7 (7/0) | níveis salariais, classes e referências |
| `folha.v2.manutencaoEstabelecimento` | 6 | 6 (4/2) | encargos de fundo de previdência por vigência |
| `folha.v2.configuracaoDirf` | 6 | 6 (5/1) | quais eventos vão em cada campo da DIRF / comprovante |
| `pessoal.v2.entidadesDatabase` | 5 | 5 (2/3) | outras entidades do mesmo banco (`buscaEntidadesMesmoDatabase`) |
| `folha.v2.lancamentoEvento` | 5 | 5 (2/3) | lançamentos variáveis (`buscaLacamentoEvento`; `importa` grava) |
| `pessoal.v2.selecaoAvancada` | 5 | 5 (4/1) | traduz a seleção avançada em ids (`buscaSelecaoAvancada`) |
| Outros com 1 a 4 usos | — | — | `folha.v2`: `fonteGenerica`, `parametrosGerais`, `tabelaAuxiliar`, `pagamentoAnterior`, `configuracaoIntegracaoContabil`, `provisao`, `grrfMatricula`, `programacaoFerias`, `planosPrevidencia`, `tipoBase`, `mediasVantagens`, `configuracaoTrct`, `encargosIrrf`, `calculoFolha`, `logs`, `configuracaoTransparencia`, `matriculas`; `pessoal.v2`: `tipoAfastamento`, `atos`, `cbos`, `bancos`, `pessoaJuridica`, `movimentacao`, `ocorrenciasDisciplinar`, `jornadasTrabalho`, `tipoCargo`, `tiposAto`, `municipios`, `bairros`, `logradouros`, `grupoFuncional`, `vinculoEmpregaticio`; `rh.v1`: `experienciaAnterior`, `tempoServico`, `emprestimos`, `recrutamentoSelecao`, `convocacao`, `matriculaSubstituicao` |

## O modelo de dados da Folha

### Pessoa física × matrícula

- **Pessoa** (`pessoal.v2.pessoaFisica`) é o indivíduo. **Matrícula** (`pessoal.v2.matriculas`) é cada vínculo dele com a entidade. Uma pessoa pode ter várias matrículas.
- Ligação: `matricula.pessoa.id` = `pessoaFisica.id`. Os exemplos buscam a pessoa por id dentro do laço de matrículas ou de folhas: `fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial")` (`relacao-de-afastamentos`, linha 199; `ficha-financeira`, linha 759). Esse critério `id = ${idPessoa}` aparece 47 vezes.
- Número da matrícula: `codigoMatricula(numero, contrato, digitoVerificador)`. O texto mostrado é `"$numero-$contrato"` (`contracheque-rj`, linha 218). `contrato` separa vínculos da mesma pessoa com o mesmo número (provável).
- `tipo` da matrícula: `FUNCIONARIO`, `ESTAGIARIO`, `APOSENTADO`, `PENSIONISTA`, `AUTONOMO` (e `conselheiroTutelar` como sub-objeto). Cada tipo tem o seu sub-objeto com cargo e previdência: `funcionario(...)`, `estagiario(...)`, `aposentado(...)`, `pensionista(...)`, `conselheiroTutelar(...)`. O cargo muda de lugar conforme o tipo: `getCargo` em `ficha-financeira` (linhas 197–204) lê `estagiario.cargo.descricao` para estagiário e `funcionario.cargo.descricao` para os demais.
- Busca típica de matrículas (`ficha-financeira`, linhas 140–154):

```groovy
filtroMatriculas = "tipo in ('FUNCIONARIO', 'ESTAGIARIO', 'APOSENTADO', 'PENSIONISTA')"
if ( ! parmListarDemitidos ) filtroMatriculas += " and situacao not in ('DEMITIDO', 'CESSADO', 'INATIVO')"
fonteMatriculas.busca(criterio: filtroMatriculas, campos: camposMatriculas,
                      ordenacao: "pessoa.nome asc", parametros: ["selecaoAvancada": selecao])
```

- Admitidos e demitidos no período: `dataInicioContrato >= X and dataInicioContrato <= Y` e `rescisao.data >= X and rescisao.data <= Y`, datas sem aspas (`relacao-de-admitidos-e-demitidos-no-mes`, linhas 40–45).
- Campos da matrícula vistos: `id`, `tipo`, `situacao`, `rendimentoMensal` (salário contratual), `dataInicioContrato` (admissão), `formaPagamento` (`CREDITO_EM_CONTA`...), `contaBancariaPagamento(numero, digito, tipo, agencia(numero, digito, banco(nome, numeroBanco)))`, `organograma(id, numero, descricao)`, `grupoFuncional(id, descricao)`, `jornadaTrabalho(cargaHorariaSemanal)`, `rescisao(data, motivoRescisao(id, classificacao, classificacaoSefip))`, `pessoa(nome, cpf, pis, ctps, serieCtps, dataNascimento, sexo, ...)`, `inicioVigencia`, `origem.id`. Visto em: `contracheque-rj` (linha 132), `ficha-financeira` (linha 148), `relacao-de-admitidos-e-demitidos-no-mes` (linha 62).

### Cargo, nível salarial, vínculo e previdência (dentro de `funcionario`)

| Campo da matrícula | Significado | Visto em |
|---|---|---|
| `funcionario.cargo(id, descricao, cbo(...), tipo(classificacao))`, `funcionario.cargoComissionado(...)` | cargo efetivo e cargo em comissão. O id liga a `pessoal.v2.cargo` (`criterio: "id = $Folha.matricula.funcionario.cargo.id"`) | `arquivos-atuariais-base-de-dados-2026-municipio-progetec-rj` (linha 130) |
| `funcionario.nivelSalarial(id, descricao, valor)`, `funcionario.classeReferencia(classe, referencia)` | nível, classe e referência do plano de cargos | `contracheque-rj` (linhas 132, 143–145) |
| `funcionario.vinculoEmpregaticio(id, descricao, sefip, categoriaTrabalhador(codigoESocial))` | vínculo (efetivo, comissionado, contratado). `categoriaTrabalhador.codigoESocial` é a categoria do eSocial | `relatorio-de-encargos-esocial` (linha 171), `relacao-de-afastamentos` (linha 92) |
| `funcionario.previdenciaFederal`, `previdenciaEstadual`, `previdenciaFundoPrevidencia`, `previdenciaFundoFinanceiro`, `previdenciaFundoAssistencia` | **booleanos**: a que regime a matrícula contribui. INSS = federal; fundo de previdência / fundo financeiro = RPPS | `contracheque-rj` (linhas 132, 149–152, 319–336) |
| `funcionario.unidadePagamento`, `quantidadeHorasMes` | unidade de pagamento (ler a descrição com `.$unidadePagamento`) e horas/mês | `contracheque-rj` (linhas 147–153) |
| `aposentado.previdencias.tipo`, `pensionista.previdencias.tipo`, `aposentado(tipoDeBeneficio, situacaoBeneficio)`, `pensionista(dataObito, duracaoBeneficio)` | previdência e benefício de inativos | `listagem-de-encargos-da-previdencia-municipal-detalhada-rj` (catálogo) |

### Pensionista: benefício, instituidor, responsável e cota

**Confirmado** em `2026-12-10-itaprev-listagem-pensionistas-dinamica` (execução "Concluído" no ITAPREVI): `pessoal.v2.historicoMatricula.buscaHistoricoMatricula` com `pensionista(numeroBeneficio, tipoDeBeneficio, situacaoBeneficio, duracaoBeneficio, motivoInicioBeneficio, dependenciaInstituidor, dataObito, dataCessacaoBeneficio, matriculaOrigemId, nomeMatriculaOrigem, cpfMatriculaOrigem, matriculaEmpresaOrigem, entidadeOrigemDescricao, camposAdicionais(padrao(cota_rateio)), responsavel(id, nome, cpf, dataNascimento, sexo, endereco(...), telefone(numero), email(endereco)))`. O instituidor é a matrícula `pensionista.matriculaOrigemId` (não o `origem.id`). Detalhes e o que não existe no sistema: `licoes/2026-12-10-pensionista-instituidor-responsavel-e-cota.md`.

### Organograma

- A matrícula traz `organograma(id, numero, descricao, nivel)`. `numero` é a máscara sem separadores.
- Para achar a unidade de nível superior (secretaria), os exemplos leem os níveis em `configuracoesOrganogramas` e cortam o número: `folha-individual-de-ponto` (linhas 87–127) pega `niveis(nivel, quantidadeDigitos)`, faz `numero.esquerda(digitosNivel1) + '0'.repetir(digitosNivel2)` e busca `organogramas` por `numero = '...'`. Outro caminho é o componente: `UtilParam.retornaDescricaoQuebraSecretaria(itemMatriculas.organograma)` (`relacao-de-afastamentos`, linha 128).
- Filtro `configuracao.emUso = true` aparece em `ajustar-organogramas-inativos-origem-ticket-58740` e `relatorio-de-liquidos-pensionista-judicial-rj` (com `and nivel = 1`).
- Lotação física (diferente do organograma): `fonteMatriculas.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica(numero, descricao)", criterio: "principal = true", parametros: ["matriculaId": id])` (`relacao-de-afastamentos`, linha 116; 51 exemplos usam o método, 43 com `principal = true`). Por data: `dataInicio`, `dataFim`, `ordenacao: "dataInicio desc"` (`relacao-mensal-de-bases-da-assistencia-previdencia-municipal-fundo-financeiro`, linha 188).

### Histórico da matrícula (dados de uma data)

A matrícula de `matriculas` traz o estado **atual**. Para salário, cargo ou organograma de uma competência passada, os exemplos usam o histórico:

- Direto: `Dados.pessoal.v2.historicoMatricula.buscaHistoricoMatricula(criterio: "id = $m or origem.id = $m", parametros: ["inicioVigencia": "AAAA-MM-DDT23:59:59"], primeiro: true, valorPadrao: false, campos: "rendimentoMensal, inicioVigencia, rescisao(data), funcionario(salarioAlterado, ...)")` (`ficha-financeira`, linhas 425–436). O parâmetro `inicioVigencia` é a data de referência (último dia do mês às 23:59:59).
- `origem.id`: os registros de histórico apontam para a matrícula original. O filtro `id = X or origem.id = X` aparece em 15 exemplos (`declaracao-de-vinculo-rj`, linha 78; `ficha-financeira-totalizador`, linha 297; `integracao-contabil-siope-2026`, linha 135).
- Pelo componente: `histMatricula = importar('dados_historico_matricula')`, com `histMatricula.getHistorico(idMatricula, data)` (uma matrícula) e `histMatricula.getMapHistoricos(listaIds, data, campos)` (mapa id → matrícula histórica) (`relacao-de-admitidos-e-demitidos-no-mes`, linha 69; `ficha-cadastral-de-funcionario-com-informacoes-de-ferias-rj`, linha 169). 39 exemplos importam esse componente.
- Consequência vista: filtrar cargo pela fonte não dá o cargo da época. `relacao-de-admitidos-e-demitidos-no-mes` filtra o cargo em memória depois do histórico (linha 84, comentário "Não é possivel filtrar pela fonte por conta dos dados históricos").
- Parâmetro `vigenciaHistoricaSelecao` (data) aparece junto da seleção avançada em `frequencia-mensal-modelo-2` (linha 133) e `integracao-contabil-siope-2023` (linha 117). Provável: aplica a seleção avançada sobre os dados históricos.

### Campos adicionais do funcionário

- Lidos em `matriculas` ou `historicoMatricula`: `funcionario(camposAdicionais(<grupo>(<chave>, ...)))`. Campos SIOPE em Piraí (grupo `padrao`): `codigo_do_local_do_exerci`, `categoria_profissional_si`, `segmento_de_atuacao`, todos lista (`valor` + `descricao` "código-descrição"); grupo `betha_siope_padrao` com os S/N da qualificação (`prof_hab_medio_superior`, `trab_educ_pedagogia`...) (`siope-2023-oficial-por-parametros`; visto em 2026-12-01-pirai-siope-campos-adicionais).
- Chave inexistente não dá erro, vem vazia; a chave é o rótulo cortado em 25 caracteres (`licoes/2026-12-01-descobrir-chave-de-campo-adicional.md`).
- Pela folha (`remuneracoes.matricula.funcionario`) **não** vem: "O campo 'camposAdicionais' não existe em 'FuncionarioFonteDados'" (`licoes/2026-12-01-remuneracoes-sem-campos-adicionais.md`).

### A folha calculada: `Dados.folha.v2.remuneracoes`

Uma linha = um cálculo de folha de uma matrícula numa competência, para um tipo e subtipo de processamento. O `id` da linha é o **id da folha** (`idFolha`), usado nos métodos de eventos e bases.

**Filtros (critério)**

| Filtro | Forma | Visto em |
|---|---|---|
| Competência | texto `'AAAA-MM'` **com aspas**: `competencia = '$comp'`, `competencia >= '${ano}-01' and competencia <= '${ano}-12'`; no `Criterio`: `.e('competencia').igual(competencia.toString())` | `ficha-financeira` (linha 215), `arquivo-de-credito-em-banco-hsbc-bamerindus-240` (linha 217), `guia-de-previdencia-municipal-rj` (linha 89, `.formatar('yyyy-MM')`) |
| Tipo de processamento | `tipoProcessamento in ('MENSAL', 'FERIAS', 'RESCISAO', 'DECIMO_TERCEIRO_SALARIO')` | `ficha-financeira` (linha 218) |
| Subtipo | `subTipoProcessamento`: `INTEGRAL`, `COMPLEMENTAR`, `ADIANTAMENTO` | `contracheque-rj` (linha 168), `relatorio-de-encargos-esocial` (linha 228) |
| Matrícula | `matricula.id = X`, `matricula.id in (...)`, `matricula.situacao not in ('DEMITIDO','CESSADO')`, `matricula.tipo`, `matricula.organograma.id`, `matricula.grupoFuncional.id`, `matricula.rendimentoMensal` | `consigfacil-servidor-rj` (linha 28), `arquivo-de-credito-em-banco-hsbc-bamerindus-240` (linhas 204–217) |
| Valores | `valorLiquido` entre mínimo e máximo | `contracheque-rj` (linhas 163–164) |
| Folha fechada | `dataFechamento is not null` | `ficha-financeira` (linha 216) |
| Conta de pagamento | `matricula.contaBancariaPagamento.tipo` diferente de `'ELETRONICA'` e `'NSGD'` (arquivos de crédito) | `arquivo-de-credito-em-banco-hsbc-bamerindus-240` (linhas 215–216) |
| Seleção avançada | `parametros: [selecaoAvancada: "id in (...)"]` | `guia-de-previdencia-municipal-rj` (linha 174); o parâmetro aparece em 144 exemplos |

**Campos vistos**

| Campo | Significado | Visto em |
|---|---|---|
| `id` | id da folha; vai em `idFolha` / `folhasIds` | `contracheque-rj` (linhas 175, 229) |
| `competencia` | competência. Lida como data/ano-mês: `folha.competencia.getYear()`, `.getMonthValue()`; `toString()` dá `AAAA-MM` | `ficha-financeira` (linhas 701–704) |
| `tipoProcessamento`, `subTipoProcessamento` | tipo e subtipo; descrição com `folha.$tipoProcessamento.get("descricao")` | `contracheque-rj` (linhas 213–214) |
| `dataPagamento`, `dataFechamento` | data de pagamento; data de fechamento (vazia = aberta) | `ficha-financeira` (linhas 216, 220) |
| `totalBruto`, `totalDesconto`, `valorLiquido` | totais da folha | `ficha-financeira` (linha 220) |
| `saldoFgts`, `totalAvosAdquiridos` | saldo de FGTS, avos | `ficha-financeira` (linha 220) |
| `isFolhasAnteriores`, `isPagamentoMesAnterior` | folha de pagamento anterior (diferença de competência). A ficha financeira usa com o regime de caixa do IRRF (linhas 331–346) | `ficha-financeira`, `relatorio-de-encargos-esocial` (linha 355) |
| `codigoMatricula(numero, contrato)`, `matricula(...)` | matrícula **como estava no cálculo** (provável): campos de `matriculas` aninhados | `contracheque-rj` (linha 175) |
| `parametrosCalculoFerias(...)`, `parametrosCalculoRescisao(...)`, `parametrosCalculoDecimoTerceiro(...)`, `pagamentoFeriasRescisao(...)`, `pagamentoAnterior(...)` | parâmetros do cálculo (datas de gozo, desligamento, motivo, aviso prévio) | catálogo (`fontes-observadas.md`) |

**Métodos da fonte** (todos em `remuneracoes`, v1 e v2)

| Método | Parâmetro | Campos vistos | Uso |
|---|---|---|---|
| `buscaEventosDaFolha` | `parametros: [idFolha: id]` | `codigoEvento, descricaoEvento, tipo, classificacaoEvento, valorCalculado, valorReferencia, replicado, configuracaoEventoId, lancamentoVariavel, lancamentoEvento(id, parcelas, dataInicial, dataFinal), dependencia(pessoaDependente(nome, cpf))` | eventos de **uma** folha (38 exemplos). `contracheque-rj` (linha 229) |
| `buscaEventosDeFolhas` | `parametros: ["folhasIds": "1,2,3"]` (texto separado por vírgula) | os mesmos + `folhaId` | eventos de **várias** folhas numa chamada; agrupar por `folhaId`. `ficha-financeira` (linhas 541–544, lotes de 100) |
| `buscaComEventos` | critério igual ao `busca` | campos da folha + `eventos(codigoEvento, valorCalculado, tipo, replicado, ...)` | folha já com a lista de eventos (27 exemplos). `ficha-financeira` (linha 296) |
| `buscaComposicoesBasesFolha` | `parametros: [idFolha: id]` | `valor, classificacaoBaseCalculo, siglaBase, descricaoBase, codigoEvento, descricaoEvento` | quanto de cada evento entrou em cada base (INSS, FGTS, IRRF, RPPS). `contracheque-rj` (linha 316), `ficha-financeira` (linha 415) |
| `buscaRateioDependentesEventoDaFolha` | `parametros: ["idFolha": id, "idEvento": id]` | `dependencia(pessoaDependente(nome, id, cpf)), valor` | rateio de pensão por dependente. `arquivo-de-credito-em-banco-banco-do-brasil-240-v08-8-beneficiario-oficial` (linha 284) |

**Confirmado** em `2026-11-30-resende-descompressao-salarial`: `busca` (critério competência + `MENSAL` + `INTEGRAL`) → `buscaEventosDeFolhas` com `folhasIds` em lotes de 100. A soma dos eventos `VENCIMENTO` não replicados bateu com a soma de `totalBruto`. Campos usados com sucesso: `codigoEvento, descricaoEvento, tipo, valorCalculado, replicado, folhaId`; na folha: `matricula(tipo, dataInicioContrato, codigoMatricula(numero, contrato), pessoa(nome), funcionario|estagiario(cargo(descricao), nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado|pensionista(nivelSalarial, classeReferencia))`. `aposentado` não tem `cargo` (lição `2026-11-30-proventos-da-folha-por-evento.md`).

Encadeamento típico (`contracheque-rj`, linhas 133–316): `matriculas.busca` → para cada matrícula, `remuneracoes.busca(criterio: matricula.id + competência + processamento)` → para cada folha, `buscaEventosDaFolha(idFolha)` e `buscaComposicoesBasesFolha(idFolha)`.

### Eventos e bases: dois vocabulários diferentes

- **Tipo do evento** (`tipo`): `VENCIMENTO`, `DESCONTO`, `INFORMATIVO_MAIS`, `INFORMATIVO_MENOS`. Para só proventos e descontos: `['VENCIMENTO','DESCONTO'].contains(e.tipo)` (`ficha-financeira`, linha 553).
- **Classificação do evento** (`classificacaoEvento`): códigos curtos sem separador, como `IRRF`, `IRRF13SAL`, `IRRFFERIASRESC`, `INSS`, `INSS13SAL`, `PREVEST`, `PREVESTDECSAL`, `FUNDPREV`, `FUNDPREV13SAL`, `FUNDFIN`, `FUNDFIN13SAL`, `PENSAOALIMENTICIA`, `ABATFUNDOPREVIDENCIAFER`. No critério da v2 o filtro é `configuracao.classificacao in (...)`, não `classificacaoEvento`: `criterio: "configuracao.classificacao in ('IRRF','IRRF13SAL','IRRFFERIASRESC')"` (`relatorio-da-guia-de-irrf-darf`, linha 130).
- **Classificação da base** (`classificacaoBaseCalculo` no retorno, `base.classificacao` no critério): códigos com sublinhado, como `INSS`, `INSS_13_SALARIO`, `INSS_FERIAS`, `FGTS`, `FGTS_13_SALARIO`, `FGTS_FERIAS`, `FGTS_AVISO_PREVIO`, `PREV_ESTADUAL`, `PREV_ESTADUAL_13_SALARIO`, `PREV_ESTADUAL_FERIAS`, `FUNDO_PREVIDENCIA`, `FUNDO_PREVIDENCIA_13_SALARIO`, `FUNDO_PREVIDENCIA_FERIAS`, `FUNDO_FINANCEIRO`, `FUNDO_FINANCEIRO_13_SALARIO`, `FUNDO_FINANCEIRO_FERIAS`, `FUNDO_ASSISTENCIA*`. `contracheque-rj` (linhas 319–340) soma a base só se o booleano de previdência da matrícula estiver ligado.
- Outro jeito de identificar a base: `siglaBase` (`ficha-financeira`, linha 415, agrupa por sigla). Não confirmado qual é a relação entre sigla e classificação.
- `replicado = true`: evento replicado de outra folha (ex.: férias dentro da mensal, provável). `contracheque-rj` esconde quando o parâmetro `exibeEventoFerias` é `NAO` (linha 235); `ficha-financeira` também (linha 554).
- `configuracaoEventoId` liga o evento da folha a `folha.v2.configuracaoEvento` (`criterio: "id = $evento.configuracaoEventoId"`, `relatorio-de-movimentos-por-eventos`).

### Cadastro de eventos: `Dados.folha.v2.configuracaoEvento`

- Campos: `id, codigo, descricao, inicioVigencia, tipo, naturezaRubrica, classificacao, unidade, taxa, enviaEsocial, codigoEsocial, tabelaRubricas, enviaTransparencia, processamentoMensal, processamentoFerias, ..., compoemHorasMes, incideDsr, enviaRais, ato(numeroOficial), camposAdicionais(...)` (`relacao-de-eventos`, linhas 75–76).
- Filtros: `desabilitado = false` (`conferencia-eventos-calculados`, linha 2); `tipo in (...)`, `enviaEsocial = true`, `enviaTransparencia = true`, `inicioVigencia >= '...'` **com aspas** (`relacao-de-eventos`); `(id in (...) or origem.id in (...))` (`configuracao-de-eventos-para-o-esocial`, linha 83).
- Versionado por vigência como a matrícula: `buscaHistorico(..., ordenacao: "codigo asc, inicioVigencia desc")` (`configuracao-de-eventos-para-o-esocial`, linha 98).
- Motivos de rescisão ligados ao evento: `buscaMotivosRescisao(parametros: [idConfiguracaoEvento: id])` (`relacao-de-eventos`, linha 136).
- Eventos por campo da DIRF: `folha.v2.configuracaoDirf.busca(campos: "eventos(id, configuracaoEvento(codigo)), campoDirf")` (`ficha-financeira`, linha 131).

### Encargos: `encargosInssFgts`, `encargosIrrf`, `manutencaoEstabelecimento`

- `folha.v2.encargosInssFgts`: valores por folha. Critério com os mesmos campos da folha: `competencia = 'AAAA-MM' and tipoProcessamento in ('MENSAL','RESCISAO')`, `matricula.id in (...)`, `parametros: [selecaoAvancada: ...]` (`relatorio-de-encargos-esocial`, linhas 152–164). Campos: `descontadoSegurado, descontadoSegurado13, devolucaoSegurado, abatimentoInss, inss, inssFerias, inss13Salario, excedenteInss, excedenteInss13Salario, totalSest, totalSenat, abatimentoSalarioMaternidade, configuracaoEncargosSociais(encargosGeral(percentualGilRat))`, `matricula(...)` (linhas 170–172).
- O mesmo exemplo busca `encargosInssFgts` com `id in (ids de remuneracoes)` (linhas 252–272). Provável: o id do encargo é o id da folha.
- Pagamento anterior (diferença de competências passadas) = folha `MENSAL`/`RESCISAO` com `subTipoProcessamento = 'COMPLEMENTAR'` (`relatorio-de-encargos-esocial`, linha 228), com as competências devidas vindas de `folha.v2.pagamentoAnterior` (linha 184).
- Regime do IRRF por vigência: `pessoal.v2.manutencaoEstabelecimento.busca(campos: "id, inicioVigencia, encargosIrrf(id, calculoIrrf)", ordenacao: "inicioVigencia desc")`; vale a primeira com `inicioVigencia <= competência`; `calculoIrrf == 'REGIME_CAIXA'` (`ficha-financeira`, linhas 184–194).
- Encargos de fundo de previdência: `folha.v2.manutencaoEstabelecimento` com `inicioVigencia <= 'AAAA-MM'` e `encargosFundoPrevidencias(fundoContribuicaoEntidade, taxaAdministrativaContribuicaoEntidade, tipoPrevidencia, ...)` (`guia-de-previdencia-municipal-rj`, linhas 150–152).
- GRRF: `folha.v2.grrfMatricula.buscarMatricula(criterio: "matricula.id in (...) and competencia='AAAA-MM'")` (`relatorio-de-encargos-inss-fgts`, linha 321).

### Afastamentos

- `pessoal.v2.afastamentos`: `inicioAfastamento`, `fimAfastamento`, `quantidade`, `unidade`, `decorrente`, `tipoAfastamento(id, descricao, classificacao)`, `matricula(id, situacao, codigoMatricula(...), pessoa(id, nome))` (`relacao-de-afastamentos`, linha 71).
- Datas **sem aspas** no critério. Afastamento que toca o período: `(fimAfastamento >= ${dataIni} or fimAfastamento is null) and inicioAfastamento <= ${dataFim}`; que começa no período: `inicioAfastamento >= X and inicioAfastamento <= Y` (`relacao-de-afastamentos`, linhas 41–50). `fimAfastamento is null` = afastamento em aberto.
- `tipoAfastamento.classificacao` vista: `LICENCA_MATERNIDADE`, `PRORROGACAO_DA_LICENCA_MATERNIDADE`, `ABORTO_NAO_CRIMINOSO`, `ADOCAO_GUARDA_JUDICIAL_DE_CRIANCA` (`relatorio-de-encargos-inss-fgts`, linha 314), `AUXILIO_DOENCA_EMPREGADOR`, `ACIDENTE_DE_TRABALHO_PREVIDENCIA` (`declaracao-de-tempo-de-contribuicao-rj`, linha 125), `LICENCA_COM_VENCIMENTOS` (`resolucao-de-ferias-premio-rj`) e **`DEMITIDO`**: a demissão aparece também como afastamento (`declaracao-de-tempo-de-contribuicao-rj`, linha 238).
- `decorrente`: `ACIDENTE_DOENCA`, `RESCISAO` (enum visto em critérios).
- `pessoal.v2.tipoAfastamento`: `perdeTempoServico` (`certidao-de-tempo-de-contribuicao`, linha 870) e campos adicionais.

### Férias

- `folha.v2.periodoAquisitivo.buscaPeriodoAquisitivo(parametros: ["matriculaId": id], criterio: "situacao in ('EM_ANDAMENTO','ADQUIRIDO')", campos: "situacao, dataInicial, dataFinal, competenciaFechamentoProvisao", valorPadrao: false)` (`relatorio-de-escala-de-ferias`, linhas 123–126). Outros campos: `saldo, faltas, diasAdquiridos, cancelados, suspensos, pagou1TercoIntegral, diasAnuladosRescisao`.
- `folha.v2.programacaoFerias`: `matricula(id), dataAgendamento, dataPagamento, dataInicialGozo, dataFinalGozo, diasGozo, situacao` (`relatorio-de-programacao-de-ferias`, linha 57).
- Os dados de gozo calculados estão na própria folha de férias: `remuneracoes.parametrosCalculoFerias(dataInicioGozo, dataFimGozo, diasAbono, ...)` (catálogo).

### Rescisão

- Na matrícula: `rescisao(data, motivoRescisao(id, classificacao, classificacaoSefip, classificacaoSaqueFgts))`.
- Descrição do motivo: `folha.v2.motivosRescisao.busca(criterio: "id in (...)", campos: "id, descricao")` (`listagem-de-funcionarios-dinamica`, linha 140).
- Na folha de rescisão: `parametrosCalculoRescisao(dataDesligamento, motivoRescisao, avisoPrevioIndenizado, tipoAvisoPrevio, reporVaga, ...)` (catálogo).
- `folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo")` (`relatorio-de-rescisoes`, linha 159). **Confirmado** em `2026-12-15-itaguai-data-desligamento-retroativo`: só filtra por `id` e `motivoRescisao.*`, o `id` é o do cálculo (≠ id da folha/rescisão/matrícula) e a ligação com a folha é `remuneracoes` com filtro `calculoId` (`licoes/2026-12-15-data-desligamento-retroativo-esocial.md`).

### Dependentes, filiação e dados da pessoa

| Método de `pessoaFisica` | Parâmetro | Campos vistos | Visto em |
|---|---|---|---|
| `busca` | critério `id = X`, `cpf = '...'` | `nome, nomeSocial, cpf, dataNascimento, numeroRgIdentidade, numeroCarteiraTrabalho, serieCarteiraTrabalho, numeroPisPasep, estadoCivil, grauEscolaridade, ...` | `folha-individual-de-ponto` (linha 134) |
| `buscaDependente` | `["pessoaFisicaId": id]` | `grau, pessoaDependente(id, nome, cpf, dataNascimento), irrf, salarioFamilia, pensao, percentualDesconto, contaBancaria(...)` | `01-qualificacao-cadastral-envio` (linha 23); 33 exemplos |
| `buscaFiliacao` | `["pessoaFisicaId": id]` | `nome, tipoFiliacao, naturezaFiliacao` | `1-8-ficha-cadastral-funcional-pessoal-rj` (linha 94) |
| `buscaContaBancaria`, `buscaEndereco`, `buscaTelefone`, `buscaEmail`, `buscaDeficiencia`, `buscaCertidao`, `buscaFoto`, `buscaHistorico` | `["pessoaFisicaId": id]` (o `buscaHistorico` usa critério `cpf = '...'`) | | `consigfacil-servidor-rj` (linha 105), `certidao-de-tempo-de-contribuicao` (linha 399) |

`grau` do dependente: `FILHO`, `CONJUGE`, `MENOR_TUTELADO`, `PAI_MAE` (critérios e comparações).

### Entidade

`pessoal.v2.entidade` não usa `busca`: usa `buscaEntidade(campos: "id, nome, cnpj, endereco(...), telefone(telefonePrincipal), ...")`, com ou sem `primeiro: true` (`guia-de-previdencia-municipal-rj`, linha 131). Devolve a entidade logada. `cpfResponsavel` serve para achar a matrícula do prefeito/responsável (`custom-resolucao-de-ferias`, linhas 85 e 93). Entidades do mesmo banco: `entidadesDatabase.buscaEntidadesMesmoDatabase` (`consigfacil-servidor-rj`, linha 23).

### RH e outras fontes

| Fonte | Campos / uso | Visto em |
|---|---|---|
| `rh.v1.emprestimos` | consignados; critério `parcelas.situacao != 'PENDENTE' and matricula.id = X and dataInicial <= D and dataFinal >= D` (datas sem aspas) | `contracheque-rj` (linhas 179–182) |
| `rh.v1.tempoServico` | `parametros: ["idFuncionarios": id, "idPessoaFisica": id]`, `cargoOcupados(numeroMatricula, dataInicio, dataFinal, cargo)` | `declaracao-de-tempo-de-contribuicao` (linha 171) |
| `rh.v1.experienciaAnterior` | `experienciaAnteriorPrevidencia(tipoPrevidencia, inicioPrevidencia, finalPrevidencia)` | `arquivos-atuariais-base-de-dados-2026-municipio-progetec-rj` (linha 165) |
| `rh.v1.matriculaSubstituicao` | `titular(id), substitutos(id), dataInicio, dataFim` | `relacao-de-funcionarios-substituidos` (linha 44) |
| `pessoal.v2.atos` | `buscaAtos(criterio: "id = X", campos: "numeroOficial, dataPublicacao")` | `declaracao-de-tempo-de-contribuicao` (linha 270) |
| `pessoal.v2.selecaoAvancada` | `buscaSelecaoAvancada(criterio: "id in (...)", campos: "id")` | `relatorio-de-logs-de-calculos-modelo-da-listagem-de-folhas` (linha 30) |
| `folha.v2.provisao` | provisão de férias e 13º; `ordenacao: "id,tipoProvisao asc"` | `relatorio-de-provisoes-modelo-detalhado` (linha 109) |
| `pessoal.esocial.v1.retornoS5001` / `retornoS5002` / `eventosEnviados` | conferência folha × eSocial | `conferencia-folha-cloud-x-esocial-s-5001` (linhas 162, 222) |

## v1 × v2

| Informação | v1 | v2 | Observação |
|---|---|---|---|
| Folha calculada | `folha.v1.remuneracoes` (14 exemplos) | `folha.v2.remuneracoes` (103) | os mesmos métodos (`busca`, `buscaEventosDaFolha`, `buscaComposicoesBasesFolha`, `buscaComEventos`) existem nas duas (`arquivo-de-folha-de-pagamento-imc`, linha 2, comentário). Os arquivos de crédito do BB/Bradesco ainda usam v1 (`Dados['folha'].v1.remuneracoes`) |
| Filtro de classificação do evento em `buscaEventosDaFolha` | `criterio: "classificacaoEvento in ('FUNDPREV', 'FUNDPREV13SAL')"` (`guia-de-previdencia-municipal-rj`, linhas 182 e 185) | `criterio: "configuracao.classificacao in (...)"` (4 exemplos, ex.: `relatorio-da-guia-de-irrf-darf`, linha 130) | só um exemplo v1; não confirmado se a forma de cada versão funciona na outra |
| Filtro de base | `base.classificacao in (...)` (`arquivo-de-folha-de-pagamento-imc`, linha 408; `guia-de-previdencia-municipal-rj`, linha 187) | igual | mesma forma |
| Matrícula | `pessoal.v1.matriculas` (3) | `pessoal.v2.matriculas` (136) | v1 só em `arquivo-do-caged` e scripts antigos; os campos vistos são os mesmos nomes (`codigoMatricula`, `funcionario.vinculoEmpregaticio`, `rescisao.motivoRescisao.classificacaoCaged`) |
| Pessoa | `pessoal.v1.pessoaFisica` (4) | `pessoal.v2.pessoaFisica` (102) | mesmos nomes de campo vistos (`numeroCarteiraTrabalho`, `numeroPisPasep`, `grauEscolaridade`) |
| Eventos | `folha.v1.configuracaoEvento` com `compoemBases(descricao)` | `folha.v2.configuracaoEvento` | `compoemBases` só visto na v1 (`itaguai-relacao-de-salario-de-contribuicao-servidor-efetivo`) |
| Organograma | `pessoal.v1.organogramas` (2) | `pessoal.v2.organogramas` (33) | mesmos campos (`configuracao.niveis(...)`) |

Para código novo, os exemplos indicam v2. A v1 aparece em artefatos antigos ou `z-fora-de-mercado-*`.

## Valores (enums) vistos no código

| Campo | Valores | Exemplos |
|---|---|---|
| `tipoProcessamento` | `MENSAL`, `FERIAS`, `RESCISAO`, `DECIMO_TERCEIRO_SALARIO` | `ficha-financeira` (linha 218) |
| `subTipoProcessamento` | `INTEGRAL`, `COMPLEMENTAR`, `ADIANTAMENTO` | `relatorio-de-encargos-esocial` (linha 228), `relatorio-fgts-esocial` |
| matrícula `tipo` | `FUNCIONARIO`, `ESTAGIARIO`, `APOSENTADO`, `PENSIONISTA`, `AUTONOMO` | `ficha-financeira` (linha 140) |
| matrícula `situacao` | `TRABALHANDO`, `FALTA`, `AFASTADO`, `CEDIDO`, `SUSPENSO`, `FERIAS`, `DEMITIDO`, `SEM_VINCULO`, `APOSENTADO`, `PENSIONISTA`, `CESSADO`, `BENEFICIO_SUSPENSO`, `EM_SERVICO`, `INATIVO` | mapa completo em `folha-individual-de-ponto` (linhas 34–48); "fora de serviço" = `not in ('DEMITIDO', 'CESSADO', 'INATIVO')` (`ficha-financeira`, linha 141) |
| evento `tipo` | `VENCIMENTO`, `DESCONTO`, `INFORMATIVO_MAIS`, `INFORMATIVO_MENOS` | `ficha-financeira` (linha 553) |
| `contaBancariaPagamento.tipo` | `ELETRONICA`, `NSGD` (excluídos dos arquivos de crédito) | `arquivo-de-credito-em-banco-hsbc-bamerindus-240` (linhas 215–216) |
| `formaPagamento` | `CREDITO_EM_CONTA` | 3 exemplos |
| `periodoAquisitivo.situacao` | `EM_ANDAMENTO`, `ADQUIRIDO` | `relatorio-de-escala-de-ferias` (linha 124) |
| `encargosIrrf.calculoIrrf` | `REGIME_CAIXA` | `ficha-financeira` (linha 193) |
| emprestimo `parcelas.situacao` | `PENDENTE` | `contracheque-rj` (linha 180) |

Descrição de enum: prefixo `$` no campo, `item.$tipoProcessamento.get("descricao")` ou `item.matricula.$situacao.descricao` (`contracheque-rj`, linha 213; `arquivo-de-credito-em-banco-banco-do-brasil-240-v08-8-oficial`, linha 345). Visto também com `$estadoCivil`, `$unidadePagamento`, `$sefip`, `$grauEscolaridade`, `$raca`.

## Armadilhas (fontes)

- **Fontes declaradas e não usadas**: 38 declarações em 32 exemplos. As mais comuns: `pessoal.v2.historicoMatricula` (8 exemplos, ex.: `relatorio-de-liquidos-da-folha`), `pessoal.v2.matriculas` (7, ex.: `relatorio-da-guia-de-irrf-darf`), `Dados.'folha-integracao'.v1.ato`/`.folha` (5, ex.: `relatorio-da-ficha-cadastral`, linha 126), `folha.v2.periodoAquisitivo` (3), `pessoal.v2.organogramas` (`relatorio-de-rescisoes`), `folha.v2.remuneracoes` (`relatorio-de-pessoas-fisicas`), `folha.v2.matriculas` (`e-sfinge-online-resumo-de-proventos-e-descontos`). Não copie a declaração achando que a fonte é necessária. `folha.v2.matriculas` só aparece aí; para matrícula use `pessoal.v2.matriculas`.
- **Nome com erro de digitação**: o método é `buscaLacamentoEvento` (sem "n") (`relatorio-de-eventos-lancados-em-variaveis`, linha 268; `exportacao-de-variaveis-para-folha-desktop`, linha 4).
- **Classificação do evento ≠ classificação da base**: `IRRF13SAL` (evento) e `INSS_13_SALARIO` (base) são vocabulários diferentes. Filtrar a base com código de evento não acha nada (provável).
- **Campo de retorno ≠ campo de filtro**: o evento devolve `classificacaoEvento`, mas a v2 filtra por `configuracao.classificacao`; a base devolve `classificacaoBaseCalculo`, mas filtra por `base.classificacao`.
- **Nomes diferentes para o mesmo documento**: na matrícula, `pessoa(pis, ctps, serieCtps, grauInstrucao)`; em `pessoaFisica`, `numeroPisPasep`, `numeroCarteiraTrabalho`, `serieCarteiraTrabalho`, `grauEscolaridade`.
- **Aspas nas datas**: `competencia = 'AAAA-MM'` e `inicioVigencia <= 'AAAA-MM'` vão **com** aspas; `inicioAfastamento`, `dataInicioContrato`, `rescisao.data` e as datas de `emprestimos` vão **sem** aspas (`yyyy-MM-dd`). No histórico, a data vai em `parametros: ["inicioVigencia": "AAAA-MM-DDT23:59:59"]`.
- **Cargo e salário atuais × da época**: `matriculas` traz o estado atual. Para competência passada, use o histórico (seção acima). A própria folha traz `matricula(...)`, provavelmente como estava no cálculo (não confirmado).
- **Organograma por `numero` sem `configuracao`**: `folha-individual-de-ponto` busca `numero = '...'` sem filtrar a configuração (linhas 88 e 122). Se a entidade tiver mais de uma configuração, pode vir mais de uma linha (provável). Outros exemplos filtram `configuracao.emUso = true`.
- **Critério com nome errado**: `arquivo-do-caged` passa `filtro:` em vez de `criterio:` na busca de `folha.v1.manutencaoEstabelecimento` (linha 281). Provável que o filtro seja ignorado. Não copie.
- **`campos` posicional**: `relacao-de-admitidos-e-demitidos-no-mes` chama `fonteMatriculas.busca(camposMatricula, criterio: ...)` com os campos sem nome (linha 64). Executa no exemplo, mas use `campos:`.
- **Parâmetro calculado e não usado**: `relacao-de-afastamentos` monta `ordem` (linhas 60–67) e não passa para a busca; a ordenação é feita em memória (linhas 185–187).
- **Lista vazia no `Criterio`**: `contracheque-rj` e os arquivos de crédito montam `.e('tipoProcessamento').contidoEm(lista)` mesmo com a lista possivelmente vazia (`contracheque-rj`, linhas 162–168). Provável que o `Criterio` ignore a condição vazia; não confirmado.
- **Lotes**: os exemplos grandes buscam primeiro só `id` e depois os detalhes em lotes de 50 a 100 ids (`relatorio-de-encargos-esocial`, linhas 286–296; `ficha-financeira`, linha 540).
- **Scripts que gravam dados** (tratar como "grava dados", nunca executar no cliente): `fonteGenerica.importa` (`02-qualificacao-cadastral-retorno`, `importacao-do-sisobi-sistema-de-controle-de-obitos`, `integracao-com-o-minha-folha`), `lancamentoEvento.importa` (`importacao-de-lancamentos-de-variaveis`, `-rj`), `remuneracoes.alterarClassificacaoLegado` (`alterar-classificacao-de-eventos-do-calculo-legado`, linha 26), `'folha-integracao'.v1.envioEsfinge.importa` (`busca-dados-tce-e-sfinge`, linha 917), `pessoaFisicaIntegracao.atualizar` (`importacao-do-sisobi-...`, linha 121), `minhafolha.integracaoContabilInconsistencia.criar` (`z-fora-de-mercado-integracao-contabil-*`), além de `servicoAutonomo` em `excluir-servico-matricula-pessoa-da-importacao` e `importacao-de-servico-de-autonomo-rpa-sapucaia`.
