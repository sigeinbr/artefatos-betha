# Padrões que funcionam: Folha

Cada padrão cita onde foi visto (`exemplos/folha/<slug>`). Estes padrões vêm dos 251 exemplos válidos extraídos em 2026-11-30 (167 relatórios e 84 scripts; 128 da Betha e 123 próprios da Custom). Nenhum foi testado ainda numa demanda do agente. As fontes e os campos estão em `fontes.md`.

## Relatórios

Estudo de 2026-11-30 sobre os 167 relatórios de `exemplos/folha/` (82 da Betha, 85 próprios da Custom). Tudo aqui foi **observado nos exemplos; nada foi validado ainda numa demanda do agente**. Cada padrão cita `exemplos/folha/<slug>/fonte.groovy` pelo slug e pela linha. O código dos componentes foi lido pela API de scripts do Studio (só GET), na entidade Custom, em 2026-11-30; ele não está no repositório.

### Comece por aqui

1. **Não há parâmetro de entidade.** Nenhuma fonte da Folha filtra `entidade.id`. As fontes `Dados.folha.*` e `Dados.pessoal.*` já devolvem só a entidade da execução. Quando precisam do id, os exemplos usam `contextoExecucao.idEntidade` (`declaracao-de-tempo-de-contribuicao`, linha 97; `relatorio-de-encargos-esocial`, linha 146). Os únicos parâmetros "entidade" são a entidade **contábil** da integração (`entidadeContab`, `entidadeContabil`: provisões e resumo para integração contábil).
2. **A folha é `remuneracoes`.** Um registro é uma folha: uma matrícula, uma competência, um tipo e um subtipo de processamento. Os totais já vêm prontos (`totalBruto`, `totalDesconto`, `valorLiquido`). Os eventos e as bases vêm de operações à parte: `buscaEventosDaFolha`, `buscaEventosDeFolhas`, `buscaComEventos` e `buscaComposicoesBasesFolha`.
3. **No critério em texto, a competência vai entre aspas** (`competencia = '2026-10'`), porque é texto `yyyy-MM`. É o oposto da regra das datas (`conhecimento/_geral/armadilhas.md`). Nenhum exemplo põe a competência sem aspas; 24 fontes usam a forma com aspas.
4. **Matrícula na competência = histórico.** Cargo, organograma, salário e conta mudam com o tempo. 39 relatórios importam `dados_historico_matricula` para ler a matrícula como ela estava no último dia da competência.
5. **Dados de pessoa por linha custam caro.** 43 relatórios fazem uma busca de `nomeSocial` por servidor (N+1). Para um relatório novo, traga `pessoa(nomeSocial)` junto ou monte um mapa com uma busca só.
6. **Efeito colateral:** nenhuma fonte de relatório grava. O classificador marca 4 como "grava", e as 4 são falso alarme (ver a seção no fim).

### Os 167 relatórios por finalidade

| Grupo | Qtde | Exemplos (slug) |
|---|---|---|
| Listagens de servidores e pessoas | 20 | `listagem-de-funcionarios-dinamica` (+5 modelos), `listagem-de-pessoas-fisicas-dinamica`, `relatorio-de-funcionarios(-rj)`, `relatorio-de-matriculas-modelo-da-listagem-do-cadastro(-modelo-2)`, `relatorio-de-listagem-de-matriculas`, `relatorio-de-pessoas-fisicas`, `relacao-de-dependentes`, `relatorio-de-aniversariantes`, `listagem-de-efetivos-cargo-comissionado`, `relacao-de-admitidos-e-demitidos-no-mes`, `relatorio-de-demitidos-ocupando-vagas-rj`, `relatorio-de-movimentacao-de-pessoal`, `relacao-de-funcionarios-substituidos` |
| Movimentos por evento, ficha financeira e conferência de cálculo | 18 | `relatorio-de-movimentos-por-eventos` (+`-ii`, `-itaguai`), `relatorio-de-movimentos-por-funcionarios`, `relatorio-de-eventos-lancados-em-variaveis`, `relatorio-comparativo-de-eventos`, `ficha-financeira`, `ficha-financeira-totalizador(-rj)`, `listagem-de-efetivos-cargo-comissionado-eventos`, `relatorio-de-pagamentos-anteriores-rra`, `relatorio-acompanhamento-de-decimo-terceiro-salario`, `relatorio-de-analise-de-calculos-da-folha`, `relatorio-de-logs-de-calculos-modelo-da-listagem-de-folhas`, `gabarito-para-digitacao`, `relacao-de-eventos`, `relacao-das-bases-de-calculo`, `relatorio-de-tipos-de-bases` |
| Afastamentos, férias e frequência | 13 | `relacao-de-afastamentos(-rj)`, `relatorio-de-ferias`, `relatorio-de-escala-de-ferias(-avanca-pagina)`, `relatorio-de-aviso-de-ferias`, `relatorio-de-periodo-aquisitivo-de-ferias`, `relatorio-de-programacao-de-ferias`, `frequencia-mensal` (+`-modelo-2`, `-agrupado-pela-secretaria-e-local`), `folha-individual-de-ponto`, `guia-de-inspecao-medica-pmp` |
| Resumo e extrato da folha (totais por evento) | 12 | `relatorio-de-resumo-mensal-da-folha` (+`-rj`, `-integracao-contabil`, `-patronal-itaguai`), `staf-r-provisionamento-de-ferias-13`, `relatorio-de-extrato-mensal-da-folha` (+`-rj`, `-sem-eventos-informativos`), `relatorio-de-resumo-da-folha-por-funcionario(-rj)`, `resumo-da-folha-para-empenho-por-funcionario-rj`, `relatorio-espelho-demonstrativo-da-folha-de-pagamento-analitico-itaguai` |
| Previdência própria (RPPS): guias, encargos, bases, benefícios | 12 | `guia-de-previdencia-municipal-rj`, `listagem-de-encargos-da-previdencia-municipal-detalhada-rj`, `relatorio-de-encargos-previdencia-municipal-rj`, `relacao-mensal/anual-de-bases-da-assistencia-previdencia-municipal-fundo-financeiro`, `itaguai-relacao-de-salario-de-contribuicao-servidor-efetivo`/`-contratado-ou-comissionado`, `relacao-das-remuneracoes-de-contribuicoes-anexo-xxiii-da-in-128-2022`, `relacao-das-remuneracoes-...-dtc-ao-rgps-anexo-v`, `relatorio-de-alteracoes-no-beneficio-de-aposentados-e-pensionistas`, `relatorio-de-calculo-de-termino-de-beneficio-rj`, `relatorio-de-requerimentos-e-solicitacoes-de-beneficio-por-incapacidade` |
| eSocial, qualificação cadastral e SISOBI | 12 | `conferencia-folha-cloud-x-esocial-s-5001`, `relatorio-comparativo-folha-x-esocial-s-5002`, `conferencia-esocial-x-folha-cloud-eventos-rj`, `configuracao-de-eventos-para-o-esocial`, `relatorio-comparativo-de-rubricas-esocial-x-eventos-folha`, `relatorio-de-envio-para-esocial-cloud`, `relatorio-de-incidencias-para-o-esocial-rj`, `relatorio-de-encargos-esocial`, `relatorio-de-resumo-de-bases-esocial`, `relatorio-fgts-esocial`, `relatorio-do-retorno-da-qualificacao-cadastral`, `relatorio-do-sisobi-sistema-de-controle-de-obitos` |
| Encargos INSS/FGTS/IRRF, guias GPS/DARF e provisões | 11 | `relatorio-de-encargos-inss-fgts` (+`-com-ferias-rj`, `-modelo-resumido`), `relatorio-de-encargos-de-irrf`, `relatorio-da-guia-de-inss-gps`, `relatorio-da-guia-de-irrf-darf`, `rde-`/`rdt-retificacao-de-dados-...-fgts`, `relatorio-de-provisoes-modelo-detalhado`/`-resumido`, `relatorio-de-inconsistencias-de-provisao` |
| Atos e documentos (resoluções, termos de contrato) | 11 | `custom-resolucao-de-ferias(-relatorio)`, `documento-geral-resolucao`, `pm-itaguai-resolucao-de-retificacao`, `resolucao-de-20-dias-de-ferias-rj`, `resolucao-de-ferias-premio-rj`, `termo-aditivo-lei-no-4-084-2023` (+`-pa-no-4598-2026`), `termo-aditivo-lei-no-4-330-2026`, `termo-de-contrato-de-trabalho-lei-no-4-084-2023`/`-4-330-2026` |
| Recibo / contracheque (holerite, férias, RPA) | 10 | `relatorio-de-recibo-de-pagamento` (+`-rj`, `-por-periodo`, `-por-periodo-rj`, `-modelo-da-listagem-de-folhas`, `-rpa`), `contracheque-rj`, `relatorio-de-recibo-de-ferias` (+`-modelo-2`, `-rj`) |
| Líquidos, conta e forma de pagamento | 10 | `relatorio-de-liquidos-da-folha` (+`-dados-historico`, `-por-organograma`, `-rj`, `-rj-2`), `relatorio-de-liquidos-pensionista-judicial-rj`, `listagem-comparativa-dos-liquidos`, `relatorio-de-funcionarios-conta`, `relatorio-de-funcionarios-forma-de-pagamento`, `pis-pasep-banco-do-brasil-rj` |
| Cargos, salários e níveis | 10 | `relatorio-de-cargos`, `relatorio-de-cargos-e-salarios`, `relatorio-de-relacao-de-cargos`, `relatorio-de-alteracoes-de-cargos`, `relatorio-de-alteracoes-salariais`, `relatorio-de-niveis-salariais` (+`-rj`, `-rj-protec`), `relatorio-de-progressao-de-classe-referencia-niveis-salariais`, `relacao-de-tabelas-manutencao-de-estabelecimentos-rj` |
| Fichas cadastrais | 8 | `relatorio-da-ficha-cadastral`, `itaguai-relatorio-da-ficha-cadastral`, `z-fora-de-mercado-relatorio-da-ficha-cadastral-com-foto`, `ficha-cadastral-de-funcionario-rj`, `1-8-ficha-cadastral-funcional-pessoal-rj`, `ficha-cadastral-de-funcionario-com-informacoes-de-ferias-rj`, `custom-ficha-cadastral-com-relacao-de-dependentes`, `ficha-registro-de-pessoas` |
| Comprovante / informe de rendimentos | 6 | `comprovante-de-rendimentos-dirf-pgd-c(-rj)`, `comprovante-de-rendimentos-esocial(-livre)`, `comprovante-de-rendimentos-pensionista`, `informe-de-rendimentos-pensionista-judicial-rj` |
| Rescisão (TRCT, TQRCT, verbas) | 5 | `relatorio-do-trct-termo-de-rescisao-de-contrato-de-trabalho`, `relatorio-de-tqrct-...`, `relatorio-de-recibo-de-rescisao-portaria-302-2002`, `relatorio-de-verbas-rescisorias-rj`, `relatorio-de-rescisoes` |
| Tempo de contribuição, vínculo e investidura | 5 | `certidao-de-tempo-de-contribuicao`, `declaracao-de-tempo-de-contribuicao(-rj)`, `declaracao-de-vinculo-rj`, `declaracao-de-investidura-com-averbacao-rj` |
| Tribunal de contas (e-Sfinge, TCE-SC) | 3 | `e-sfinge-online-resumo-de-proventos-e-descontos`, `relatorio-de-registros-enviados-ao-e-sfinge-online`, `relatorio-de-resumo-de-remessa-ao-e-sfinge-online` |
| Outros | 1 | `relatorio-de-permissoes` (usuários e permissões em `Dados.suite.autorizacoes.v1.autorizacoes`; não é dado de folha) |

**Não há relatório do TCE-RJ na Folha.** O sufixo `-rj` nos slugs marca a versão da Custom (região RJ), não o tribunal. Os únicos relatórios de tribunal são os três do e-Sfinge (TCE-SC).

### Padrão: esqueleto da fonte

O esqueleto é o de sempre (`conhecimento/_geral/bfc-fonte-dinamica.md`). 145 fontes terminam em `retornar fonte` e 28 em `return fonte`. O que é próprio da Folha:

```groovy
UtilParam    = importar("utilitario_parametro")       // competência → datas
histMatricula = importar('dados_historico_matricula') // matrícula na competência
esquema = [
  processamento: Esquema.caracter, matriculaNumero: Esquema.inteiro, matriculaContrato: Esquema.inteiro,
  bruto: Esquema.numero, desconto: Esquema.numero, liquido: Esquema.numero,
  eventosProventos: Esquema.lista(Esquema.objeto([
    eventoCodigo: Esquema.inteiro, eventoDescricao: Esquema.caracter, eventoTipo: Esquema.caracter,
    eventoValorReferencia: Esquema.numero, eventoValorCalculado: Esquema.numero ]))
]
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v1.remuneracoes   // ou v2
```

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 1–73), `contracheque-rj` (linhas 3–120). Os eventos vão numa lista dentro da linha (uma linha por folha) nos recibos. Nos resumos, a linha é a quebra, e os proventos e descontos vão em duas listas (`relatorio-de-resumo-mensal-da-folha`, linhas 272–300).

Fontes mais declaradas nas fichas dos 167: `pessoal.v2.matriculas` 116, `pessoal.v2.pessoaFisica` 84, `folha.v2.remuneracoes` 71 (e `folha.v1.remuneracoes` 10), `pessoal.v2.historicoMatricula` 45, `pessoal.v2.organogramas` 30, `pessoal.v2.entidade` 29, `pessoal.v2.afastamentos` 21, `folha.v2.configuracaoEvento` 21, `manutencaoEstabelecimento` 18 (v2 de pessoal e de folha), `configuracoesOrganogramas` 13, `folha.v2.periodoAquisitivo` 13, `folha.v2.encargosInssFgts` 10, `folha.v2.motivosRescisao` 10. Os campos que existem estão em `conhecimento/folha/fontes-observadas.md`.

Operações próprias, além de `busca`, e quantas fontes as usam: `buscaMatriculaLotacaoFisica` 50, `buscaHistoricoMatricula` 38 (quase sempre pelo componente), `buscaEventosDaFolha` 35, `buscaComposicoesBasesFolha` 30, `buscaEventosDeFolhas` 19, `buscaComEventos` 17, `buscaPeriodoAquisitivo` 8, `entidade.buscaEntidade` 32.

### Padrão: parâmetros típicos

Nomes mais comuns nas fichas dos 167: `selecaoAvancada` 74, `matriculaSelecao` 57, `quebra` 50, `ordem` 50, `competencia` 49, `subTipoProcessamento` 43, `processamentos` 30, `liquidoInicial`/`liquidoFinal` 30, `pHistorico` 24, `matricula` 23, `exibeEventoFerias` 22, `organograma` 16, `matriculas` 16, `dataInicial`/`dataFinal` 14, `competenciaInicial`/`competenciaFinal` 13, `selecaoAvancadaMatricula` 12, `ordemGeral` 12, `funcionario` 12, `tipoProcessamento` 11, `situacao` 11, `pOrdemQuebra` 10, `pDataPagamentoInicial`/`Final` 10, `ordemQuebra` 9, `pAssinatura` 8, `grupoFuncional` 8, `campos` 8.

Como são lidos:

- **Competência** é texto `yyyy-MM` (o componente corta `substring(0,4)` e `substring(5,7)`) ou uma palavra-chave (`MES_ATUAL`, `MES_ANTERIOR`, `PROXIMO_MES`, `PRIMEIRO_MES_ANO`, `ULTIMO_MES_ANO`). Sempre passa por `UtilParam.retornaInicioFimMes(...)`, que devolve `[inicio: Date, fim: Date]` (123 usos em 105 fontes).

```groovy
competencia          = UtilParam.retornaInicioFimMes(parametros.competencia.valor).inicio
competenciaUltimoDia = UtilParam.retornaInicioFimMes(parametros.competencia.valor).fim
criterioFolha = "competencia = '${competencia.formatar("yyyy-MM")}' and ..."
```

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 82–87, 114). Por período: `competenciaInicial` com `.inicio` e `competenciaFinal` com `.fim` (`relatorio-de-resumo-mensal-da-folha`, linhas 40–42; `contracheque-rj`, linhas 72–81, com os nomes `competencia_inicial`/`competencia_final`).
- **Listas múltiplas** (processamentos, subtipos, matrículas): `parametros.x.selecionados`, juntados com `.join("','")` no critério em texto ou passados como lista a `contidoEm` (`contracheque-rj`, linhas 84–93; `relatorio-de-liquidos-da-folha`, linhas 41–50).
- **Seleção avançada** vai em `parametros:` da busca, como texto `"id in (...)"`, e não no critério (74 fontes):

```groovy
filtroSelecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}
dadosFolha.busca(campos: camposFolha, criterio: criterioFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada])
```

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 75–79, 136), `contracheque-rj` (linhas 65–69, 133), `guia-de-previdencia-municipal-rj` (linhas 72–75, 174). `relatorio-de-resumo-mensal-da-folha` passa um `Criterio` no lugar do texto (linhas 144 e 147). Com `pHistorico == "SIM"`, acrescenta `vigenciaHistoricaSelecao: "<fim da competência>T00:00:00.000"`, para a seleção avaliar a matrícula na data (28 fontes; `relatorio-de-liquidos-da-folha`, linhas 30 e 124–128; `relatorio-de-resumo-mensal-da-folha`, linhas 149–151).
- **Faixa de líquido e de salário:** `valorLiquido >= X` e `matricula.rendimentoMensal >= Y`, cada um só se informado (`relatorio-de-recibo-de-pagamento`, linhas 119–130). Alguns preenchem limites artificiais: `0.01`/`999999999.99` (`relatorio-de-liquidos-da-folha`, linhas 74–75), `-9999999.99`/`9999999.99` (`relatorio-de-resumo-mensal-da-folha`, linhas 79–80).
- **Data de pagamento:** `parametros.pDataPagamentoInicial.valor?.formatar("yyyy-MM-dd")` e, no construtor, `[delimitador: '']` (`relatorio-de-liquidos-da-folha`, linhas 33–34 e 115–121).
- **Ordem e quebra:** `parametros.ordem.selecionado?.valor` (`"codigo"` ou nome) e `parametros.quebra.selecionado?.valor`, com os valores `grupoFuncional`, `organogramaNivel3`, `secretaria`, `vinculoEmpregaticio`, `lotacaoFisica`, `cargo` e `classificacaoEvento` (`relatorio-de-resumo-mensal-da-folha`, linhas 91–110 e 172–200). Alguns leem a seleção como texto: `"${parametros.ordem.selecionado}"` (`contracheque-rj`, linha 107; `relacao-de-afastamentos`, linha 54).
- **Campos escolhidos pelo usuário** (listagens dinâmicas): `parametros.campos.valor.split(',')`, até 8, com `titulo0..7`/`campo0..7` no esquema; acima disso, `suspender(...)` (`listagem-de-funcionarios-dinamica`, linhas 4–21, 43 e 49–51).

### Padrão: componentes importados

O código dos 20 mais usados está em `exemplos/folha/componente-*`, e o estudo de cada um em `componentes.md`.

| Componente (identificador) | Fontes | O que é chamado | O que faz (código lido em 2026-11-30) |
|---|---|---|---|
| `utilitario_parametro` | 89 | `retornaInicioFimMes` (123 usos), `retornaDescricaoQuebraSecretaria` (27), `getDescricaoOrganograma` (14), `getIsencaoInssPatronalAfastamento` (4), `retornaDescricaoQuebraSecretariaGabarito` (2), `criarMascara` (1) | `retornaInicioFimMes(anoMes)` → `[inicio, fim]` do mês (aceita `yyyy-MM...` ou as palavras-chave acima). `retornaDescricaoQuebraSecretaria(organograma)` sobe até o nível marcado como `nivelSecretaria` na configuração e devolve `"Secretaria: <número mascarado> - <descrição>"`; recebe o objeto organograma com `configuracao.niveis`. `getDescricaoOrganograma(id, nivelSecretaria=true, nivelRetorno=0)` faz o mesmo pelo id e devolve `[secretariaDescricao, secretariaNumero]`; em erro, devolve um **texto** "Não foi possível formatar...". `criarMascara(numero, idConfiguracao)` formata o número com os separadores da configuração. `getIsencaoInssPatronalAfastamento()` lê `folha.v2.parametrosGerais.buscaParametroCalculo` |
| `dados_historico_matricula` | 39 (+1 `_v2`) | `getMapHistoricos` (20), `getHistorico` (17) | `getMapHistoricos(listaIds, data, campos=null)`: busca `historicoMatricula.buscaHistoricoMatricula` em lotes de 50, com `parametros: [inicioVigencia: data]` e critério `(origem.id in (...) or id in (...))`; ordena por `inicioVigencia desc` e devolve um mapa `id da matrícula → histórico mais recente`. Sem `campos`, usa uma lista padrão grande (cargo, organograma, previdências, conta). `getHistorico(id, data)` devolve um registro (ou `""`) |
| `utilitarios_folha` | 14 (em 6 só importado, sem uso) | `competenciaUtil`, `processamento`, `getDiasAfastados`, `competenciaParaData`, `isSituacaoParametro`, `getDinamicoCriterio`, `getDinamicoParametro`, `getOrdenacaoQuebra` | `processamento(tipo, subtipo)` → mapa de booleanos (`isMensalIntegral`, `isRescisao`...). `competenciaUtil(data)` → `primeiroDia`, `ultimoDia`, formatados e `yearMonth`. `getDiasAfastados(id, data, tipos)` soma os dias de afastamento do tipo dentro do mês (teto 30). `isSituacaoParametro(id, situacoes, data)` traduz o afastamento vigente em TRABALHANDO/AFASTADO/FALTA/CEDIDO/FERIAS/RESCISAO. `getDinamicoCriterio(lista)` vira `"1, 2, 3"`; `getDinamicoParametro(lista)` vira `"id in (1, 2, 3)"`. `getOrdenacaoQuebra(ordem, quebra)` monta a `ordenacao` |
| `valor_por_extenso` | 5 | `getValorPorExtenso(valor)` | Valor em reais por extenso ("cento e dez reais e cinco centavos"). Usa o valor absoluto (negativo sai como positivo); zero devolve só "zero"; acima de 999 trilhões devolve mensagem de erro. Usado no líquido do recibo de férias (`relatorio-de-recibo-de-ferias`, linhas 3 e 118), no RPA (`relatorio-de-recibo-de-pagamento-rpa`, linhas 1 e 146) e no total da certidão (`certidao-de-tempo-de-contribuicao`, linhas 2, 244 e 274, com a primeira letra maiúscula) |
| `dirf_*` (26 componentes) e `dirf_utils` | 2 (+5 só `dirf_utils`) | `RTRT.gerar(anobase, folhas, '', config, true, true)` e afins, `servidores.getSelecaoServidores`, `folhas.buscaFolhas`; `utils.formataCpf`/`formataCnpj` | Apuração dos quadros do comprovante DIRF (`comprovante-de-rendimentos-dirf-pgd-c`, linhas 127–154 e 157–333). Não refaça: chame os componentes |
| `commons_sefip` | 4 | `getVinculoEmpregaticioSefip`, `getCriarFiltroBuscarAfastamentos` | Categoria SEFIP e filtro de afastamentos dos encargos INSS/FGTS e da GPS (`relatorio-de-encargos-inss-fgts`, linhas 815 e 1681). Código não lido |
| `commons_esocial` | 2 | `getConfiguracao`, `getDadosEntidade`, `getDscDominioPessoas`, `formataCpf`, `paraData`, `getDescricaoNatureza` | Comprovante pelo eSocial (`comprovante-de-rendimentos-esocial`, linhas 136–222). Código não lido |
| `integracao_contabil_service` | 3 | `.inicializar(Dados.'folha-integracao'.v1)` | Importado e inicializado nas provisões, e depois não é chamado (`relatorio-de-provisoes-modelo-resumido`, linhas 83–88). Código não lido |
| `assinaturas_tabelas_auxiliares` | 2 (Custom) | `getAssinaturas()` | Lê a tabela auxiliar `identificador = 'assinaturas'` e devolve `[nomeFuncionario, funcao, ordem]` dos registros com os campos "nome funcionario" e "função" (`relatorio-de-liquidos-da-folha-rj`, linha 112; `resumo-da-folha-para-empenho-por-funcionario-rj`, linha 169) |
| `utilitarios_folha_theorema`, `utilitario_previdencia_propria` | 1 cada | `getProcessamentos`, `getOrdemQuebra`, `getOrdemGeral`, `getEncargosPrevidencia` | Os dois têm o mesmo código, menos a fonte de `manutencaoEstabelecimento` (v1 de folha × v1 de pessoal) e os `imprimir`. `getProcessamentos` traduz valores combinados (`MENSAL_INTEGRAL`) em listas de tipo e subtipo; `getEncargosPrevidencia(competencia)` devolve as alíquotas patronal, administrativa e de aporte por tipo de previdência |
| `eventos_esocial`, `esocial_naturezas`, `incidencias_eventos`, `ut_xml_para_json`, `mensagens_qualificacao_cadastral`, `utils_object`, `sefip_arquivo_dez`, `utilitario_eventos`, `utilitario_parametro_relatorio_demitidos` | 1 cada | — | Específicos de um relatório; código não lido |

Atenção: 13 fontes não usam o componente e trazem uma cópia local de `getDescricaoOrganograma` (por exemplo, `relatorio-de-resumo-mensal-da-folha`, linha 359; `relatorio-de-periodo-aquisitivo-de-ferias`, linha 221). Num relatório novo, importe o componente.

### Padrão: competência e processamento no critério

O filtro da folha é sempre o mesmo trio: competência, tipo e subtipo de processamento.

```groovy
// texto: competência COM aspas, enums COM aspas
criterioFolha = "competencia = '${competencia.formatar("yyyy-MM")}' and tipoProcessamento in ('${processamentosSelecao.join("','")}') and subTipoProcessamento in ('${subTipoProcessamentoSelecao.join("','")}')"

// construtor: competência como texto, datas com [delimitador: '']
criterioFolha = Criterio.onde('valorLiquido').maiorOuIgualQue(liquidoInicial)
  .e('competencia').igual(competencia.formatar("yyyy-MM"))
  .e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
  .e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
if (pDataPagamentoInicial) criterioFolha.e('dataPagamento').maiorOuIgualQue(pDataPagamentoInicial, [delimitador: ''])
```

Visto em: `relatorio-de-recibo-de-pagamento` (linha 114), `relatorio-de-liquidos-da-folha` (linhas 101–121), `relatorio-de-resumo-mensal-da-folha` (linhas 124–137), `guia-de-previdencia-municipal-rj` (linhas 89–92). Período: `competencia >= 'AAAA-MM' and competencia <= 'AAAA-MM'` (`relatorio-de-recibo-de-pagamento-por-periodo`, linha 121; ano inteiro em `ficha-financeira`, linha 215).

- **Tipos de processamento:** `MENSAL`, `FERIAS`, `DECIMO_TERCEIRO_SALARIO`, `RESCISAO`. **Subtipos:** `INTEGRAL`, `ADIANTAMENTO`, `COMPLEMENTAR`. Descrição do enum: `folhas.$tipoProcessamento.get("descricao")` (15 fontes; `relatorio-de-recibo-de-pagamento`, linhas 232–233). Traduções à mão: `relatorio-de-liquidos-da-folha` (linhas 78–83).
- **Autônomo (RPA):** `Criterio.onde('matricula.tipo').igual('AUTONOMO')` (`relatorio-de-recibo-de-pagamento-rpa`, linha 70); para excluir: `matricula.tipo != 'AUTONOMO'` (`e-sfinge-online-resumo-de-proventos-e-descontos`, linha 142).
- **Manutenção de estabelecimento vigente** (alíquotas, teto): `inicioVigencia <= 'AAAA-MM'`, `ordenacao: "inicioVigencia desc"`, `primeiro: true` (`guia-de-previdencia-municipal-rj`, linhas 150–152).
- **Afastamentos no mês:** começa até o fim do mês **e** termina depois do início **ou não tem fim**:

```groovy
Criterio.onde('matricula.id').contidoEm(id, [delimitador:''])
  .e('inicioAfastamento').menorOuIgualQue(fimMes.formatar("yyyy-MM-dd"), [delimitador:''])
  .e(Criterio.grupo(Criterio.onde('fimAfastamento').maiorOuIgualQue(inicioMes.formatar("yyyy-MM-dd"), [delimitador:'']).ou('fimAfastamento').ehNulo()))
```

Visto no componente `utilitarios_folha` (`getDiasAfastados`) e, em texto, em `relacao-de-afastamentos` (linha 44: `(fimAfastamento >= X or fimAfastamento is null) and inicioAfastamento <= Y`).

### Padrão: matrícula na competência (histórico)

`relatorio-de-recibo-de-pagamento` decide sozinho: competência anterior à atual → histórico (linhas 104–108; o parâmetro `exibirDadosHistoricos` foi removido, comentário `[DE-14602]`). Os demais perguntam com `pHistorico`.

```groovy
competenciaFimHistorico = competenciaUltimoDia.formatar("yyyy-MM-dd") + 'T00:00:00.000'
mapMatricula = histMatricula.getMapHistoricos(listaIdMatricula, competenciaFimHistorico, camposMatricula + ", origem(id)") ?: [:]
idsFaltantes = listaIdMatricula.unique() - mapMatricula.keySet()
idsFaltantes.collate(100).each { lote ->
  mapMatricula += dadosMatricula.busca(campos: camposMatricula, criterio: "id in (${lote.join(',')})").collectEntries{ [it.id, it] }
}
```

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 87 e 164–189), `relatorio-de-resumo-mensal-da-folha` (linhas 158–171, usando o histórico só para a quebra), `listagem-de-funcionarios-dinamica` (linhas 35–36, data sem `.000`). Inclua `origem(id)` nos campos: a chave do mapa é `origem.id ?: id`.

- Campo que depende do tipo de matrícula: `funcionario.nivelSalarial ?: conselheiroTutelar.nivelSalarial ?: aposentado.nivelSalarial ?: pensionista.nivelSalarial` (`relatorio-de-recibo-de-pagamento`, linhas 214–216). Cargo em comissão antes do efetivo: linha 217.
- Lotação física principal: `fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros: ["matriculaId": id])` (50 fontes; `relatorio-de-resumo-mensal-da-folha`, linha 190). É uma busca por servidor.

### Padrão: eventos, proventos, descontos e líquido

Tipos de evento: `VENCIMENTO` (provento), `DESCONTO`, `INFORMATIVO_MAIS`, `INFORMATIVO_MENOS`. Os informativos aparecem no resumo, mas não entram no bruto nem no líquido.

1. **Use os totais da folha quando bastam:** `totalBruto`, `totalDesconto` e `valorLiquido` vêm em `remuneracoes` (29, 26 e 53 fontes). Os relatórios de líquidos só leem `valorLiquido` (`relatorio-de-liquidos-da-folha`, linha 131).
2. **Eventos em lote:** `buscaEventosDeFolhas(parametros: [folhasIds: "1,2,3"])` devolve `folhaId` em cada evento; monte o mapa por folha em lotes de 50.

```groovy
listIdsFolhas.collate(50).each { ids ->
  dadosFolha.buscaEventosDeFolhas(campos: "folhaId, replicado, tipo, codigoEvento, descricaoEvento, valorReferencia, valorCalculado, classificacaoEvento",
                                  parametros: [folhasIds: ids.join(',')]).each {
    mapaEventosDaFolha[it.folhaId] = (mapaEventosDaFolha[it.folhaId] ?: []) << it
  }
}
```

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 142–144 e 490–498), `relatorio-de-encargos-inss-fgts` (linha 1599). A alternativa é `buscaComEventos`, que traz `folhas.eventos` junto com a folha (`relatorio-de-resumo-mensal-da-folha`, linha 156). `buscaEventosDaFolha(parametros: [idFolha: id])` é uma busca por folha (N+1), usada em 35 fontes (`contracheque-rj`, linha 229).
3. **Soma no recibo:**

```groovy
if (eventos.tipo == 'DESCONTO')   desconto += eventos.valorCalculado
if (eventos.tipo == 'VENCIMENTO') bruto    += eventos.valorCalculado
liquido = bruto - desconto
```

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 301–307), `contracheque-rj` (linhas 248–254). Só `VENCIMENTO` e `DESCONTO` vão para a lista impressa (linhas 335–346), ordenados por tipo e código (linha 348).
4. **Soma no resumo:** agrupe por `quebra + codigoEvento + descricao + tipo`, some `valorCalculado` e conte as matrículas distintas por evento. O total de proventos soma só `VENCIMENTO`, e o de descontos só `DESCONTO`; os informativos vão para as listas sem entrar no total (`relatorio-de-resumo-mensal-da-folha`, linhas 228–293).
5. **Réplica de férias:** evento com `replicado = true` é a cópia, na mensal, do que foi pago nas férias. Com `exibeEventoFerias == "NAO"`, pula (38 fontes; `relatorio-de-recibo-de-pagamento`, linha 254; `relatorio-de-resumo-mensal-da-folha`, linha 214).
6. **Filtro por evento:** pela classificação, que vale para qualquer cliente: `criterio: "classificacaoEvento in ('FUNDPREV', 'FUNDPREV13SAL')"` ou `"configuracao.classificacao = 'PENSAOALIMENTICIA'"` (`guia-de-previdencia-municipal-rj`, linhas 182–185; `comprovante-de-rendimentos-pensionista`, linha 95). Pelo código (`configuracao.codigo = 226`) o relatório só vale para aquele cliente (ver os erros).
7. **Parcelas de empréstimo:** `parcelasEvento(parcela, totalParcela, isEmprestimoRh, razaoSocial, valorParcela)` no evento, separando consignado do RH e lançamento variável (`relatorio-de-recibo-de-pagamento`, linhas 262–292). Aviso de eConsignado não descontado: classificação `DIFERENCAECONSIGNADO` (linhas 354–359).

Classificações de evento vistas: `IRRF`, `IRRF13SAL`, `FGTS`, `FGTS13SAL`, `FGTSAVPRE`, `FGTSSOBFERIAS`, `FUNDPREV`, `FUNDPREV13SAL`, `ABATFUNDOPREVIDENCIAFER`, `PENSAOALIMENTICIA`, `PENSJUDDESC`, `DIFERENCAECONSIGNADO`.

### Padrão: bases de cálculo

`buscaComposicoesBasesFolha(campos: "classificacaoBaseCalculo, valor", parametros: [idFolha: id])`, somando por grupo de classificação. Cada base de previdência só conta se a matrícula contribui para ela (`funcionario.previdenciaFederal`, `previdenciaEstadual`, `previdenciaFundoPrevidencia`, `previdenciaFundoFinanceiro`).

| Base | Classificações |
|---|---|
| INSS | `INSS`, `INSS_13_SALARIO`, `INSS_FERIAS` |
| Previdência estadual | `PREV_ESTADUAL`, `PREV_ESTADUAL_13_SALARIO`, `PREV_ESTADUAL_FERIAS` |
| Fundo de previdência (RPPS) | `FUNDO_PREVIDENCIA`, `FUNDO_PREVIDENCIA_13_SALARIO`, `FUNDO_PREVIDENCIA_FERIAS` |
| Fundo financeiro | `FUNDO_FINANCEIRO`, `FUNDO_FINANCEIRO_13_SALARIO`, `FUNDO_FINANCEIRO_FERIAS` |
| FGTS | `FGTS`, `FGTS_13_SALARIO`, `FGTS_AVISO_PREVIO`, `FGTS_FERIAS` |
| IRRF | `IRRF`, `IRRF_13_SALARIO`, `IRRF_FERIAS`, `IRRF_FERIAS_RESCISAO` |

Visto em: `relatorio-de-recibo-de-pagamento` (linhas 368–400), `contracheque-rj` (linhas 316–348). O FGTS do mês vem dos eventos, não da base (linhas 402–407). No critério da operação, o campo é `base.classificacao` (`guia-de-previdencia-municipal-rj`, linha 187).

### Padrão: recibo / contracheque (10)

Uma linha por folha (matrícula × competência × processamento), com a lista de eventos, as bases, os dados da matrícula e uma mensagem livre (`parametros.mensagem`). Modelo: `relatorio-de-recibo-de-pagamento` (Betha, 515 linhas), na ordem: folhas → mapa de eventos em lote → matrículas (ou histórico) em lote → montagem → ordenação em memória (linhas 460–464) → `inserirLinha`.

- `contracheque-rj` (Custom, competência inicial e final) inverte a ordem: busca as matrículas e, para cada uma, as folhas, os eventos, as bases e os empréstimos (`Dados.rh.v1.emprestimos`), um por um (linhas 133–229). Funciona, mas é lento; veja os erros.
- Recibo de férias: `remuneracoes` de férias + `periodoAquisitivo.buscaPeriodoAquisitivo(parametros: ["matriculaId": id])` + líquido por extenso (`relatorio-de-recibo-de-ferias`, linhas 97, 118 e 160).
- RPA (autônomo): eventos de desconto fora `INSS`, `IRRF`, `SEST`, `SENAT` viram "outros"; endereço por `pessoaFisica.buscaEndereco(parametros: ["pessoaFisicaId": id])` (`relatorio-de-recibo-de-pagamento-rpa`, linhas 129 e 163).

### Padrão: líquidos (10)

Folhas filtradas por competência, processamento, forma de pagamento (`matricula.formaPagamento`), banco e faixa de líquido, agrupadas por matrícula (`groupBy{ it.matricula.id }`). A conta sai de `contaBancariaPagamento(numero, digito, tipo, agencia(numero, digito, banco(nome)))` (`relatorio-de-liquidos-da-folha`, linhas 101–131). Quebra por secretaria pelo componente.

### Padrão: resumo e extrato (12)

`buscaComEventos` + agrupamento por quebra e evento + contagem de servidores distintos por evento e por quebra (`relatorio-de-resumo-mensal-da-folha`, linhas 156–300, e `inserirMapContador`/`getReturnQtdFunc` no fim do arquivo). O resumo para empenho (`resumo-da-folha-para-empenho-por-funcionario-rj`) separa colunas por **código** de evento fixo (18 buscas por folha); não serve de modelo para outro cliente.

### Padrão: encargos INSS/FGTS, GPS e provisões (11)

Fonte própria `Dados.folha.v2.encargosInssFgts` (`relatorio-de-encargos-inss-fgts`, linhas 261 e 303), complementada por `grrfMatricula.buscarMatricula` (linha 321), afastamentos do mês (linha 332), `_.processamento(tipo, subtipo)` (linha 395), `_.competenciaUtil` (linha 581), `_.getDiasAfastados(..., 'LICENCA_MATERNIDADE')` para o salário-maternidade proporcional (linha 778) e a categoria SEFIP pelo `commons_sefip` (linha 815). São fontes de 1.700–1.900 linhas; para um relatório novo de encargos, parta da versão Betha e mude só a saída.

Provisões: `Dados.folha.v2.provisao` e `Dados.'folha-integracao'.v1`, com a entidade contábil vinda de `parametros.entidadeContab.selecionado` (`relatorio-de-provisoes-modelo-resumido`, linhas 83–89).

### Padrão: previdência própria (RPPS) (12)

Guia mensal (`guia-de-previdencia-municipal-rj`, linhas 150–245):
1. Manutenção de estabelecimento vigente → item com `tipoPrevidencia == "PREVIDENCIA_PROPRIA"` → percentuais patronal (`fundoContribuicaoEntidade`), administrativo (`taxaAdministrativaContribuicaoEntidade`) e de aporte (`indiceAporteContribuicaoEntidade`).
2. Folhas da competência só de quem tem `funcionario.previdenciaFundoPrevidencia == true`.
3. Por folha: segurado = soma dos eventos `FUNDPREV`/`FUNDPREV13SAL`; base = composição `FUNDO_PREVIDENCIA*` menos o evento `ABATFUNDOPREVIDENCIAFER`; arredonda ou trunca conforme `parametros.arredonda` (linhas 189–195).
4. Patronal, administrativa e aporte = base × percentual / 100, arredondados por servidor, e somados numa linha só.

Relações de salário de contribuição (Itaguaí, Anexo XXIII da IN 128/2022, Anexo V da DTC): por matrícula e por competência, critério `matricula.id = X and competencia = 'AAAA-MM' and tipoProcessamento in (...)` montado dentro de um laço de meses (`itaguai-relacao-de-salario-de-contribuicao-servidor-efetivo`, linhas 348 e 435). Exigem pelo menos um histórico de fundo de previdência; sem isso, `suspender` (linha 90).

### Padrão: comprovante de rendimentos (6)

- **DIRF** (`comprovante-de-rendimentos-dirf-pgd-c`): a configuração dos quadros vem de `folha.v2.configuracaoDirf` (`eventos(configuracaoEvento(id)), campoDirf`, linha 158). Laço por natureza de rendimento (pula `1889`, linha 192) → servidores → folhas → um componente por quadro.
- **eSocial** (`comprovante-de-rendimentos-esocial`): não lê a folha. Lê o retorno do governo, `Dados.pessoal.esocial.v1.retornoS5002`, e os eventos enviados (linhas 152–153).
- **Pensionista** (Custom): 12 buscas, uma por mês, com `competencia = '$anobase-MM'` e os eventos de pensão por folha (`comprovante-de-rendimentos-pensionista`, linhas 86–100).

### Padrão: listagens dinâmicas e fichas (28)

Listagem com colunas escolhidas: um `switch` traduz o nome do campo no valor (`listagem-de-pessoas-fisicas-dinamica`, linha 125: `case 'email': return getEmail(id)`), e a quebra é outro `switch` (`listagem-de-funcionarios-dinamica`, linhas 193–197). Ficha cadastral: `pessoaFisica.busca(...)` com dados pessoais, documentos e endereço (`buscaEndereco`, `buscaEmail`, `buscaTelefone`), mais matrículas e dependentes (`relatorio-da-ficha-cadastral`, linhas 118 e 293).

### Padrão: afastamentos, férias e frequência (13)

- Períodos aquisitivos: `periodoAquisitivo.buscaPeriodoAquisitivo(parametros: ["matriculaId": id], criterio: "situacao in ('EM_ANDAMENTO','ADQUIRIDO','QUITADO','CANCELADO')")`, uma busca por matrícula (`relatorio-de-periodo-aquisitivo-de-ferias`, linhas 136–137).
- Relação de afastamentos: dois modos pelo parâmetro "afastamentos finalizados" (`relacao-de-afastamentos`, linhas 43–47).
- Frequência mensal: matrículas por organograma, afastamentos do mês num mapa por matrícula, uma linha por servidor (`frequencia-mensal`, linhas 93–180).

### Padrão: tribunal de contas (e-Sfinge, TCE-SC) (3)

Lê o que foi enviado em `Dados.'folha-integracao'.v1.envioEsfinge` (`relatorio-de-registros-enviados-ao-e-sfinge-online`, linha 309). Quando `dadosEnvioJson` começa com `BASE64`, decodifica com `BaseCodec.padrao64().decodifica(...)` e lê o zip e os txt com `Arquivo.ler` (linhas 368–378). Filtro "só meus envios": `it.usuarioCriacao == "${contextoExecucao.usuario.id}"` (linha 298). Só leitura.

### Padrão: cabeçalho da entidade

Não existe parâmetro de entidade. O cabeçalho vem de `Dados.pessoal.v2.entidade.buscaEntidade(campos: ...)` (32 fontes), que devolve a entidade da execução:

```groovy
dadosEntidade = Dados.pessoal.v2.entidade.buscaEntidade(campos: "nome, cnpj, telefone(telefonePrincipal), email(emailPrincipal), endereco(numero, complemento, cep, logradouro(descricao, tipoLogradouro(descricao)), bairro(nome, municipio(nome, estado(sigla))))").find()
```

Visto em: `guia-de-previdencia-municipal-rj` (linha 131), `relatorio-de-recibo-de-ferias` (linha 173), `relatorio-da-guia-de-irrf-darf` (linha 140), `relatorio-do-trct-...` (linha 118). Com o id explícito: `criterio: "id = $contextoExecucao.idEntidade"` (`relatorio-fgts-esocial`, linha 182). Variantes: `Dados.pessoal.v2.entidadesDatabase.buscaEntidadesMesmoDatabase` (`guia-de-inspecao-medica-pmp`, linha 36; `pis-pasep-banco-do-brasil-rj`, linha 88) e `nomeResponsavel` para os formulários de FGTS (`rde-...`, linha 15). CNPJ formatado com regex: `relatorio-de-recibo-de-pagamento` (linhas 155–160).

### Padrão: assinaturas

Não há grupo de assinantes como no Contábil (`Dados.contabilidade.v1.assinatura`). Os exemplos usam quatro formas:

1. **Uma matrícula escolhida no parâmetro** (`pAssinatura`, 8 listagens): nome e cargo da matrícula.

```groovy
pAssinatura = parametros.pAssinatura?.selecionado
if (pAssinatura) {
  assinante = fonteMatriculas.busca(criterio: "id = $pAssinatura", campos: "pessoa(nome), funcionario(cargo(descricao))")
                .collectEntries{ [nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao] }
}
```

Visto em: `listagem-de-funcionarios-dinamica` (linhas 47–56), `relatorio-de-demitidos-ocupando-vagas-rj` (linha 52).
2. **Texto livre**: `assinatura1..3 = parametros.assinaturaN.valor` (`certidao-de-tempo-de-contribuicao`, linhas 112–114) ou `parametros.assinatura.selecionado` repassado ao esquema (`relatorio-de-resumo-da-folha-por-funcionario`, linhas 87 e 362).
3. **Tabela auxiliar "assinaturas"** do cliente, pelo componente `assinaturas_tabelas_auxiliares` (Custom, 2 relatórios RJ). A tabela precisa existir no cliente, com os campos "nome funcionario" e "função".
4. **Responsável do organograma**: `organogramas.responsavel(nome, idPessoa)` ou a pessoa do parâmetro `pessoaResponsavel` (`termo-aditivo-lei-no-4-084-2023`, linhas 108, 152–163 e 229).

### Padrão: `suspender` (26 fontes)

Usado para entrada inválida ou configuração ausente: mais de 8 campos (`listagem-de-funcionarios-dinamica`, linha 50), sem histórico de fundo de previdência (`certidao-de-tempo-de-contribuicao`, linha 135), sem manutenção de estabelecimento (`itaguai-relacao-de-salario-de-contribuicao-servidor-efetivo`, linha 111), cliente sem o RH (`certidao-de-tempo-de-contribuicao`, linha 241), ano inválido (`relacao-anual-de-bases-...`, linha 293).

### Exemplos repetidos ou de código idêntico

Mesmo código (hash do código sem espaços):
- `relatorio-de-resumo-mensal-da-folha` = `staf-r-provisionamento-de-ferias-13`. **O nome engana:** o "provisionamento de férias e 13º" é o resumo mensal da folha; o que muda deve estar no .jrxml.
- `documento-geral-resolucao` = `pm-itaguai-resolucao-de-retificacao` = `resolucao-de-20-dias-de-ferias-rj` (três).
- `comprovante-de-rendimentos-dirf-pgd-c` = `-rj`; `comprovante-de-rendimentos-esocial` = `-livre`.
- `ficha-financeira-totalizador` = `-rj`; `ficha-cadastral-de-funcionario-rj` = `1-8-ficha-cadastral-funcional-pessoal-rj`.
- `custom-resolucao-de-ferias` = `-relatorio`; `relatorio-de-recibo-de-ferias` = `-modelo-2`.
- `relatorio-de-niveis-salariais-rj` = `-rj-protec`; `termo-aditivo-lei-no-4-084-2023` = `-pa-no-4598-2026`.

Quase iguais (linhas diferentes no `diff -w`):
- `termo-aditivo-lei-no-4-084-2023` × `-4-330-2026` e `termo-de-contrato-de-trabalho-lei-no-4-084-2023` × `-4-330-2026`: 9 linhas cada, só ordem de linhas. A lei muda no layout, não na fonte. Termo aditivo × termo de contrato: 29.
- `relatorio-de-escala-de-ferias` × `-avanca-pagina`: 16. `relacao-de-afastamentos` × `-rj`: 35. `itaguai-relatorio-da-ficha-cadastral` × `relatorio-da-ficha-cadastral`: 59. `relatorio-de-encargos-inss-fgts` × `-com-ferias-rj`: 65. `relatorio-de-movimentos-por-eventos` × `-itaguai`: 80. `declaracao-de-tempo-de-contribuicao` × `-rj`: 84. `relatorio-de-recibo-de-pagamento-por-periodo` × `-rj`: 86.

### Erros e esquisitices nos exemplos (não copie)

**Recibos**
- `contracheque-rj`:
  - Linha 245: `if(eventoCodigo == 957) margem += ...`. A margem consignável depende do código do evento naquele cliente.
  - Linhas 179–182: a busca de empréstimos roda dentro do laço de folhas e exige `dataInicial <= <início do período>` **e** `dataFinal >= <fim do período>`. Num período de vários meses, o empréstimo que começou ou terminou no meio não aparece.
  - Linha 191: `parcela` pode vir nula (nenhuma parcela na competência), e a linha 202 lê `parcela.dataParcela`. Pode dar erro (não confirmado).
  - Linhas 264–268: o número da parcela é calculado a partir da competência **inicial** do parâmetro, não da competência da folha.
  - Linha 195: compara um texto com `0`.
  - Linha 133: sem matrícula selecionada, busca todas as matrículas e depois as folhas de cada uma (N+1).
- `relatorio-de-recibo-de-pagamento`:
  - Linha 161: `formatCNPJ("12332112332112")` é uma chamada sem efeito, sobra de teste.
  - Linha 467: `imprimir item` grava no log cada recibo inteiro (dados pessoais e valores).
  - Linhas 350–352: `TaxaIRRF` soma o `valorReferencia` (alíquota) de IRRF e de IRRF 13º. Com os dois na mesma folha, a "taxa" sai somada.
  - Linhas 205 e 500–505: uma busca de nome social por recibo.
- `relatorio-de-recibo-de-pagamento-rpa`, linha 132: `logradouro?.tipoLogradouro?.descricao?:"" + " " + logradouro?.descricao?:""`. Pela precedência do `?:`, quando há tipo de logradouro, a descrição do logradouro é descartada (sai "Rua" sem o nome). Use parênteses.
- `relatorio-de-recibo-de-ferias`, linha 173: busca a entidade dentro do laço de folhas.

**Resumos e previdência**
- `resumo-da-folha-para-empenho-por-funcionario-rj`:
  - Linhas 369–372: o bloco "Férias das Folhas" (`configuracao.codigo = 212`) soma em `valorGrati`. As férias saem dentro da gratificação e não existe coluna de férias.
  - Todas as colunas usam códigos de evento fixos (18, 226, 212, 210/288/1002, 42, 289...), com 18 buscas por folha.
- `guia-de-previdencia-municipal-rj`:
  - Linhas 157–162: o "teto" é o **maior `valorInicial`** da tabela de contribuição do segurado, ou seja, o início da última faixa, e não o limite. Não confirmado se é intencional.
  - Linha ~208: `valorTotal` soma segurado + patronal + aporte e deixa de fora a taxa administrativa. Confira com a guia que o cliente usa.
  - Linhas 182–187: três buscas por folha.
  - Linhas 94 e 189–214: vários `imprimir`.
- `relatorio-de-resumo-mensal-da-folha`, linhas 268–270: soma também o `valorReferencia` de todos os servidores (horas, percentuais). O total de referência raramente tem sentido.

**Componentes (lidos no Studio)**
- `utilitarios_folha`:
  - `getSituacao` (linha 36 do componente): `afastamentos.busca(campo : "tipoClassificacao(classificacao)", ...)`. O nome do argumento está errado (`campo`) e o valor lido é `tipoAfastamento.classificacao`, outro campo. Nenhum relatório usa essa função.
  - `getDiasTrab` e `getDiasAfastados` (linhas 71 e 112 do componente) fazem `Datas.data(ano, mes + 1, 1) - 1`, que em dezembro vira `Datas.data(ano, 13, 1)`. O próprio componente trata dezembro à parte em `competenciaUtil` (linha 368), o que indica que a forma genérica dá problema. Não confirmado. `getDiasAfastados` é usada nos encargos INSS/FGTS e na GPS.
- `utilitario_parametro`:
  - `retornaInicioFimMes('PROXIMO_MES')` em dezembro e `('MES_ANTERIOR')` em janeiro montam o mês 13 ou o mês 0 (linhas 158 e 162 do componente). Não confirmado.
  - `retornaDescricaoQuebraSecretaria` busca todos os organogramas do nível secretaria a **cada chamada** (linha 120 do componente). Chamada por servidor (27 fontes), é N+1. Se a configuração não tiver nível secretaria, `orElse(0)` e depois `.nivel` dão erro.
- `utilitario_previdencia_propria` imprime as alíquotas no log a cada tipo (linhas 103–144 do componente).
- `assinaturas_tabelas_auxiliares` imprime cada valor da tabela (linha 12 do componente).

**Outros**
- `frequencia-mensal`, linhas 163–168: `fimAfastamento >= início` **sem** `or fimAfastamento is null`. Afastamento em aberto (sem fim) não aparece na frequência. O `utilitarios_folha` e `relacao-de-afastamentos` (linha 44) fazem certo.
- `relacao-de-afastamentos`, linhas 54–67: calcula `ordem` e não a usa na busca (linha 72).
- `itaguai-relacao-de-salario-de-contribuicao-servidor-contratado-ou-comissionado` (linha 477) e `-servidor-efetivo` (linha 616): `suspender 'O valor ${valor} ...'` entre aspas simples. Em Groovy não interpola, e a mensagem sai com `${valor}` literal.
- `comprovante-de-rendimentos-dirf-pgd-c(-rj)`, linhas 213 e 333: `imprimir JSON.escrever(...)` grava no log a lista de servidores e o registro completo de cada um (CPF e rendimentos). Mais 27 `imprimir` de progresso.
- 6 fontes importam `utilitarios_folha` e não chamam nada dele (`relatorio-de-liquidos-da-folha`, `-por-organograma`, `-rj-2`, `listagem-comparativa-dos-liquidos`, `relatorio-espelho-...-itaguai`). As 3 de provisões inicializam `integracao_contabil_service` e não o usam.
- 43 fontes buscam o nome social por servidor (`getNomeSocial`); 13 copiam `getDescricaoOrganograma` em vez de importar o componente.
- Parâmetro de lista vazio no critério em texto: `tipoProcessamento in ('')` não traz nada (`relatorio-de-recibo-de-pagamento`, linha 114). Com o construtor, a lista nula descarta a condição. Se o parâmetro for opcional, prefira o construtor.

### Relatórios com efeito colateral

`python -I ferramentas/classificar.py` nas 167 `fonte.groovy`: **163 so_leitura e 4 grava**. **Os 4 são falso alarme**, o mesmo caso do Tesouraria: a variável `pessoaFisica` recebe a fonte `Dados.pessoal.v*.pessoaFisica` e, depois, vira o nome do item do laço; `pessoaFisica.dataNascimento.formatar(...)` só formata data.
- `custom-ficha-cadastral-com-relacao-de-dependentes`: linha 7 (fonte) → linha 227 (`.each() { pessoaFisica -> ...}`); formatação nas linhas 231, 234, 242.
- `relatorio-da-ficha-cadastral`: linha 118 → 293; linhas 300, 304, 317 (`estatura.toString()`).
- `itaguai-relatorio-da-ficha-cadastral`: linha 118 → 292; linhas 299, 303, 316.
- `z-fora-de-mercado-relatorio-da-ficha-cadastral-com-foto`: linha 114 (v1) → 272; linhas 277, 281, 293.

Conferido também por grep nas 167 fontes: nenhuma usa `Http`, `Email`, `Notificacao`, `Scripts.*.executar`, `.cria(`, `.atualiza(`, `.salvar(` nem URL. O `Arquivo` aparece só para **ler**: o XML enviado no parâmetro (`relatorio-comparativo-de-rubricas-esocial-x-eventos-folha`, linha 37: `Arquivo.ler(pArquivo, 'xml')`) e o zip do e-Sfinge (`relatorio-de-registros-enviados-ao-e-sfinge-online`, linhas 373–376). `conferencia-folha-cloud-x-esocial-s-5001` tem um `Arquivo.novo(...csv)` comentado (linha 345). Os "token" que aparecem em `relatorio-de-envio-para-esocial-cloud` (linhas 14–15, 91–123) são campos da pendência do eSocial (`tokenGoverno`, `tokenEnviado`) mostrados na listagem, não credenciais.

Ressalva: o classificador não lê os componentes. Os lidos aqui (`utilitario_parametro`, `dados_historico_matricula`, `utilitarios_folha`, `valor_por_extenso`, `assinaturas_tabelas_auxiliares`, `utilitarios_folha_theorema`, `utilitario_previdencia_propria`) só fazem `busca`. Não foram lidos: `commons_sefip`, `commons_esocial`, os `dirf_*`, `integracao_contabil_service` e os de uso único. Pelo nome e pelo uso, parecem só leitura; não confirmado.

## Scripts

Observado nos exemplos (`exemplos/folha/`, extração de 2026-11-30): 84 scripts executáveis (`ficha.md` com `tipo: script` + `script.groovy`), 35 da Betha (Diretoria de Produtos) e 49 próprios da Custom. Nenhum componente da Folha foi extraído; tudo o que os scripts importam está só referenciado (lista no fim).

### Os 84 scripts por finalidade

`python -I ferramentas/classificar.py` em cada `script.groovy`: **33 `grava`, 51 `so_leitura`**, depois do ajuste feito nesta extração (antes eram 32). A coluna "Gravam de fato" vem da leitura do código (ver "Scripts que gravam").

| Grupo | Scripts | `grava` no classificador | Gravam de fato (leitura) |
|---|---|---|---|
| Arquivos de crédito bancário (CNAB 240/086, FEBRABAN, NSGD Caixa) | 14 | 0 | 0 |
| Arquivos atuariais do RPPS (Base Gov, Progetec, 4info, Gestão Atuarial) | 12 | 0 | 0 |
| Previdência estadual RJ (SICOPREV Rio Previdência, layout SISPREV) | 2 | 0 | 0 |
| Obrigações federais em arquivo (RAIS ×2, CAGED, DIRF, SEFIP/GFIP, GRRF, MANAD) | 7 | 2 | 2 (CAGED grava controle; DIRF só notifica) |
| eSocial e classificação de eventos (qualificação cadastral envio/retorno, histórico de eventos, classificação legada) | 4 | 3 | 3 |
| SIOPE (integração Contábil 2020–2026, versão Custom, versão "fontes de integração") | 9 | 8 | 8 (com `gerar = somenteArquivo` os de 2024–2026 não enviam) |
| Integração contábil antiga ("Z - Fora de mercado") | 6 | 3 | 3 |
| Integrações com portais (Transparência Fly, Minha Folha, Portal do Gestor) | 3 | 3 | 3 |
| Tribunais de contas (TCE-RJ Deliberação 293/18; e-Sfinge TCE-SC) | 2 | 1 | 1 |
| Importações a partir de arquivo (lançamentos de variáveis ×2, SISOBI, RPA de autônomo, exclusão do que foi importado) | 5 | 5 | 5 |
| Ajustes de cadastro e de cálculo pela API (organograma, períodos aquisitivos, seleção avançada, conta de pensionista, fórmulas, exclusão de cálculos) | 8 | 8 | 8 |
| Exportações e layouts para terceiros (ConsigFácil ×2, IMC, Folha Desktop ×2, eventos na horizontal, dependentes CSV) | 7 | 0 | 0 |
| Consultas e diagnóstico (só `imprimir`) | 5 | 0 | 0 (1 faz GET autenticado na auditoria da plataforma) |
| **Total** | **84** | **33** | **33** |

Membros de cada grupo (slugs):
- Crédito bancário: `arquivo-credito-em-conta-santander-versao-2005-v060`, `arquivo-de-credito-em-banco-banco-do-brasil-240-v08-8-oficial`, `-beneficiario-oficial`, `-rj`, `z-fora-de-mercado-arquivo-de-credito-em-banco-banco-do-brasil-240-v08-8`, `arquivo-de-credito-em-banco-bradesco-padrao-febraban-240-prefeitura-fundeb`, `arquivo-de-credito-em-banco-hsbc-bamerindus-240`, `arquivo-de-credito-em-banco-itau-cnab-086-versao-050-todos-os-bancos`, `arquivo-de-credito-em-banco-itau-cnab-240-beneficiarios-rj`, `-com-complementar`, `-versao-080`, `credito-em-banco-caixa-economica-nsgd`, `-versao-nova`, `csm-arquivo-de-credito-em-banco-santander-240`.
- Atuariais: `arquivos-atuariais-2015-base-gov`, `-2020-base-gov`, `-2024-base-gov`, `-2026-2025`, `-2023-progetec`, `-2026`, `-2026-previdencia-progetec-iprevi`, `-4-info-atuarial`, `-base-de-dados-2026-municipio-progetec-rj`, `atuarial-base-de-dados-2021-progetec`, `base-de-dados-2023-calculo-atuarial-progetec`, `atuarial-gestao-atuarial-2022-vs00`.
- Exportações: `consigfacil-servidor-rj`, `consigfacil-verbas-rj`, `arquivo-de-folha-de-pagamento-imc`, `exportacao-de-admissoes-para-o-folha-desktop`, `exportacao-de-variaveis-para-folha-desktop`, `eventos-na-horizontal-rj`, `relacao-de-dependentes-csv-pmp`.
- Consultas: `atualizar-tipo-de-cargos` (apesar do nome, só lista cargos de professor), `verificar-campo-adicional-cargo-origem`, `conferencia-eventos-calculados`, `gabriel-maia-rascunho` (lista autorizações de usuários), `auditoria-frontin-neemias-linha-do-tempo`.

### Padrão: orquestrador fino + componente de layout por registro (RAIS, DIRF, MANAD, SEFIP, GRRF)

Os arquivos federais da Betha não montam o layout no script. Cada tipo de registro é um componente (`rais_registro_tipo_0/1/2/9`, `dirf_<registro>`, `manadreg<registro>bf`, `sefip_arquivo_<n>_escrita`, `grrf_registro_<n>`). O script só lê os parâmetros, busca a seleção e passa o arquivo de mão em mão: cada componente recebe o `file` e devolve o `file` com as linhas novas.

```groovy
def gerarRegistroTipoZero = importar("rais_registro_tipo_0").gerarRegistroTipoZero
...
file = utils.iniciaArquivo(anoBase)
int sequencial = 1
file = gerarRegistroTipoZero( sequencial, file, param )
sequencial++
...
for( servidor in selecaoServidores ){
  def registro = gerarRegistroTipoDois(sequencial, servidor, file, vinculosRais, anoBase, configuracaoRais)
  file 			= registro.file
```
Visto em: `arquivo-rais` (linhas 9–12, 31–48), `Resultado.arquivo(file)` na linha 59. `arquivo-rais-generico-1976-2022` é o mesmo código com os componentes `*_generico` (layout GDRAIS 1976–2019).

- **MANAD**: `utils_manad.addLinha('', null, true)` cria o arquivo (linha 51). Cada bloco devolve `[file:, linhas:]` e o script acumula as contagens em `linhas` para os registros de fechamento `0990`, `K990`, `9900`, `9990` e `9999` (`geracao-do-arquivo-do-manad`, linhas 53–140). O bloco K200 (parte contábil) e o bloco L estão comentados (linhas 31, 36–39). Se vier o parâmetro `arquivo`, lê um MANAD já gerado (do Contábil, provável) e copia as linhas que não são dos blocos 0 e 9, somando as contagens do `9900` dele (linhas 107–125).
- **DIRF**: 38 componentes `dirf_*`, um por registro (`RESPO`, `IDREC`, `BPFDEC`, `RTRT`, `INF`...), e `dirf_utils.addLinha(utils.montaRegistroDirf(anobase), null, true)` (`dirf`, linha 78). Fecha com `utils.addLinha('FIMDirf|', file)` e `Resultado.arquivo(file)` (linhas 416 e 419).
- **O que o `addLinha` faz**: o código não está na base, mas `exportacao-de-variaveis-para-folha-desktop` (linhas 18–27) tem uma cópia local com o mesmo nome e a mesma assinatura: cria `Arquivo.novo(nome, 'txt', [encoding: 'iso-8859-1'])` quando `create` é verdadeiro, escreve, chama `novaLinha()` e devolve o arquivo. Provável que o do componente seja igual.
- **SEFIP/GFIP** e **GRRF**: o script cria o arquivo (`Arquivo.novo('SEFIP.RE', 'txt', [encoding: 'iso-8859-1'])`, `arquivo-sefip-gfip` linha 77; `Arquivo.novo('GRRF.RE', ...)`, `arquivo-grrf` linha 12) e cada componente devolve a linha pronta (`arquivoTipoZero.getLinha`, `arquivo-grrf` linhas 15–16).
- **CAGED**: é o único autossuficiente (774 linhas, sem componente). Nome `CGED<ano>.M<mes>` (linha 20), registros A/B/C/X com `preencherZerosEsquerda`/`preencherComEspacos`. Mas grava: ver "Scripts que gravam".
- Parâmetros vindos da tela do Folha: SEFIP, GRRF e CAGED recebem `parametros.id.valor` (id da GFIP, GRRF ou CAGED gerada no sistema) e textos `'true'`/`'false'` (`parametros.mudouEndereco.valor == 'true'`, `arquivo-do-caged` linha 528). Provável que o sistema chame o script com esses parâmetros, não o usuário.

### Padrão: componente que gera e publica os arquivos sozinho (atuariais, SICOPREV, TCE-RJ)

Nos atuariais da Custom, no SICOPREV e no TCE-RJ o componente escreve os arquivos e os põe no resultado. O script só normaliza parâmetros num mapa `param` e chama uma função por arquivo marcado.

```groovy
estruturaBaseGov = importar("arquivos_atuariais_basegov_estrutura_2024");
...
se(selecaoAvancadaParam != null){
  selecaoAvancadaParam = "id in (${(""+selecaoAvancadaParam).substituir("[","").substituir("]","")})"
}senao{
  selecaoAvancadaParam = ""
}
...
ultimoDia = dataFinalDate + 1.mes - 1.dia
...
se("SERVIDORES" in arquivos){
  estruturaBaseGov.getServidores(param);
}
```
Visto em: `arquivos-atuariais-2024-base-gov` (linhas 1, 16–20, 56, 74–79). Nenhum `Resultado` no script.

- `sicoprev-rio-previdencia-rj` é cópia desse modelo (a variável continua `estruturaBaseGov`) com o componente `sicoprev_estrutura_2024`. Só SERVIDORES, APOSENTADOS e PENSIONISTAS estão ativos; dependentes e baixas estão comentados (linhas 92–115).
- Competência `yyyy-MM` em texto vira data com `esquerda(4)`/`direita(2)` e `Datas.data(ano, mes, 1)`; último dia com `+ 1.mes - 1.dia` (linhas 48–56).
- **TCE-RJ Deliberação 293/18**: `tcerj_folhapagamento_estrutura` gera SERVIDOR, FOLHA e LANCAMENTO; `tcerj_folhapagamento_dados.getNomeArquivo(competencia, 1)` monta o nome e devolve `""` se faltar o código do órgão nos campos adicionais da entidade (`tce-rj-deliberacao-293-18`, linhas 46–49). O script só dá o nome do zip: `Resultado.nome('TCE_RJ' + competencia + '.zip')` (linha 80). Para "pagamento anterior" (MENSAL + COMPLEMENTAR) exige data de pagamento e sequencial > 1 (linhas 27–38). O comentário do topo lista entidades que não seguem o padrão (uma unidade auditada por CNPJ).
- Mesmo modelo com `Resultado.nome`: `atuarial-gestao-atuarial-2022-vs00` (`'GestaoAtuarial' + competencia + '.zip'`, linha 27).
- Os três "Base de Dados ... PROGETEC" (`atuarial-base-de-dados-2021-progetec`, `base-de-dados-2023-calculo-atuarial-progetec`, `arquivos-atuariais-base-de-dados-2026-municipio-progetec-rj`) não usam componente: geram `SERVIDORES.csv`, `SERV_FALEC_EXON.csv` e `DEPENDENTES.csv` com `[delimitador:';']` e um `Resultado.arquivo` por arquivo (ex.: `-2021-progetec`, linhas 296, 341, 345, 390, 394, 419).

### Padrão: arquivo de crédito bancário (largura fixa)

São 14 scripts, quase todos da Custom, copiados uns dos outros. Estrutura comum, em `arquivo-de-credito-em-banco-banco-do-brasil-240-v08-8-oficial`:

1. Funções de preenchimento como closures no topo (linhas 2–15), com `take(tamanho)` para truncar:

```groovy
preencherZerosEsquerda = { numero, tamanho ->
  valor = Caracteres.repetir('0', tamanho - numero.tamanho()) + numero
  retornar valor.take(tamanho)
}
```

2. Cada parâmetro de lista vira lista de valores ou `nulo` (assim a condição some do critério):

```groovy
matriculaSelecao = []
percorrer(parametros.matriculaSelecao.selecionados) {
  matriculaSelecao << item.valor
  contador++;
}
se (contador == 0) {
  matriculaSelecao = nulo
}
```
Visto em: linhas 49–58 (o mesmo para seleção avançada, situação, tipo, organograma e grupo funcional, linhas 60–118).

3. Um `Criterio` encadeado em `Dados.folha.v2.remuneracoes`, com a seleção avançada em `parametros:` (linhas 236–254 e 276):

```groovy
criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
...
.e('competencia').igual(competencia.toString());
criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
dadosFolha.busca(campos:campos, ordenacao: ordenacao, parametros:[selecaoAvancada: criterioSelecaoAvancada], criterio: criterioFolha)
```

4. Separa as folhas do banco do arquivo (`numeroBanco in ["001","00100"]`) das de outros bancos, grava header de arquivo, header de lote, segmentos A/B e trailers, e termina com `Resultado.arquivo(arquivo)` (linha 582).

- Codificação: `[encoding: 'iso-8859-1']` em 13 dos 14; o Bradesco FUNDEB usa `utf-8` (`'FUNDEB.rem'`, linha 41).
- Fim de linha CRLF feito à mão: `arquivo.escrever('\r')` antes de `novaLinha()` (BB oficial, linhas 228, 439, 480).
- Nome com carimbo de data e hora: `"ITAU_240${Datas.hoje().formatar("ddMMyyyyHHmmss")}.rem"` (`-itau-cnab-240-versao-080`, linha 50).
- Dois arquivos no mesmo resultado: o Itaú CNAB 086 separa os pagamentos PIX num segundo `.rem` (forma 45, segmento B com a chave CPF) e chama `Resultado.arquivo` duas vezes (`-itau-cnab-086-versao-050-todos-os-bancos`, linhas 426 e 433–456).
- Os Itaú CNAB 240 importam `comp_genericos`; em `-beneficiarios-rj` e `-versao-080` a importação está comentada (linhas 7 e 8).

### Padrão: exportações em CSV/TXT para terceiros

- `Arquivo.novo(nome, 'txt', [encoding: 'iso-8859-1', entreAspas: 'N', delimitador:';'])` e `Resultado.arquivo(arquivoCsv, nomeArquivo)` (`consigfacil-servidor-rj`, linhas 5 e 192): arquivo "txt" que se comporta como CSV sem aspas.
- Delimitador vindo de parâmetro: `Arquivo.novo("horizontal.csv","csv", [delimitador: "$parametros.separador.valor"])` (`eventos-na-horizontal-rj`, linha 87).
- Resultado só quando há linha: `se(mapa.size() > 0){ Resultado.arquivo(arquivo, "sisprev....txt") }` (`layout-sisprev-1-2-rj`, linhas 135–137).
- Valor monetário sem separador para o Folha Desktop: `valorNumerico.toDouble().round(2).abs()` e regex para juntar inteiros e centavos (`exportacao-de-variaveis-para-folha-desktop`, linhas 7–16).

### Padrão: ler arquivo de entrada (parâmetro do tipo arquivo)

São 10 scripts. A forma comum:

```groovy
def arquivoProcessado = Arquivo.ler(processado, 'csv', [ encoding: 'iso-8859-1' ])
arquivoProcessado.pularLinhas(1)
while(arquivoProcessado.contemProximaLinha()) {
  campo = arquivoProcessado.lerLinha().expressao(~/\;/).dividir()
  if ( campo.size() < 20 ) { continue }
```
Visto em: `02-qualificacao-cadastral-retorno` (linhas 17–22).

- Por posição (largura fixa): `linha.substring(0,6)`, `substring(6,11)`... (`importacao-do-sisobi-sistema-de-controle-de-obitos`, linhas 22–34).
- Por delimitador ou por coordenadas, escolhido por parâmetro (`tipoPosicao`): `split(delimitador)` + `getAt(pos - 1)` ou `substring(inicio - 1, fim)` (`importacao-de-lancamentos-de-variaveis`, linhas 56–117).
- Coluna achada pelo cabeçalho: `leitor.lerLinha().split(delimitador, -1)` e procura `CPF`/`NOME` (`excluir-servico-matricula-pessoa-da-importacao`, linhas 131–142). O `-1` mantém as colunas vazias do fim.
- `iso-8859-1` é o padrão. Um comentário registra que UTF-8 deu `MalformedInputException` com planilha exportada do Excel (`importacao-de-servico-de-autonomo-rpa-sapucaia`, linha 166).
- Laço alternativo: `percorrer(enquanto:{arquivo.contemProximaLinha()}){ ... }` (`geracao-do-arquivo-do-manad`, linha 111).
- JSON dentro de txt: `JSON.ler("${Arquivo.ler(arquivo, 'txt').lerLinha()}")` (`z-fora-do-mercado-integracao-contabil-importar-json-eventos`, linhas 2–4).
- Arquivo de retorno por linha importada: `Arquivo.novo('retorno.csv', 'csv')` com `Sucesso`/`Erro;${e}` dentro de `try/catch` (`importacao-de-lancamentos-de-variaveis`, linhas 34–36 e 121–137).

### Padrão: Http (service layer, API de tela e serviços externos)

São 22 scripts com `Http.servico`. Endereços observados:

| Destino | Autenticação | Exemplos |
|---|---|---|
| Service layer do Pessoal: `https://pessoal.betha.cloud/service-layer/v1/api/<recurso>` (`matricula`, `pessoa`, `historico-matricula`, `periodo-aquisitivo-ferias`, `selecao-avancada`, `configuracao-evento`, `servico-autonomo`, `bairro`, `logradouro`, `folha`) | `.chaveIntegracao(Variavel.TOKEN_FOLHA)` ou `Authorization: Bearer` de parâmetro | `excluir-servico-matricula-pessoa-da-importacao`, `importacao-de-servico-de-autonomo-rpa-sapucaia`, `verificacao-do-periodo-aquisitivo-concomitante`, `ajustar-organogramas-inativos-origem-ticket-58740`, `gerador-de-selecao-avancada-por-codigo-pmr`, `e-social-atualizacao-do-historico-de-eventos` |
| Afastamento/rescisão: GET `service-layer/v1/api/afastamento/<id>`; POST e DELETE em `.../api/afastamento` sem id, lote `[{idIntegracao, idGerado, conteudo}]` | Postman ou `.chaveIntegracao(Variavel.TOKEN_FOLHA)` (GET deu 500 de autenticação no Studio) | `2026-12-11-itaguai-ajuste-rescisoes-34606-17055` (lição `2026-12-11-afastamento-service-layer-ajuste-pontual`) |
| Endereço antigo `https://pessoal.cloud.betha.com.br/service-layer/v1/api/folha` e `calculo-folha` | `Authorization` de parâmetro | `delete-deletar-calculos-das-folhas` |
| API de tela: `https://folha.betha.cloud/folha/api/...` e `https://api.folha.betha.cloud/folha/api/base` | `Authorization: Bearer` + `user-access` de parâmetro | `implantacao-migrar-formulas-dos-eventos`, `remodelagem-de-periodos-aquisitivos-rj` (`${ambiente}/folha/api/${tipoPeriodo}/${id}/remodelar`) |
| Fonte adicional do Contábil: `https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados` (2020: `contabilidade-fontes-dados.cloud.betha.com.br/.../funcionariosFolha/dados`) | `chaveIntegracao(Variavel.TOKEN_SIOPE_CONTABIL)` (2024–2026) ou `Bearer` + token da configuração de integração (2020–2023) | `integracao-contabil-siope-*` |
| Auditoria da plataforma: `https://plataforma-auditoria.betha.cloud/auditoria/api/...` (só GET) | `authorization`, `user-access`, `app-context` literais (redigidos) | `auditoria-frontin-neemias-linha-do-tempo` |
| e-Sfinge TCE-SC: `${ambiente}/listar`, `/listarInformacao`, `/listarDetalhesInformacao/<pág>/20` (POST de consulta) | cabeçalho `auth_token` | `busca-dados-tce-e-sfinge` |
| Transparência Fly: `http://e-gov.betha.com.br/transparencia-importacao-rest/` | chave da configuração | `integracao-com-o-transparencia-fly` (por componente) |

Corpo de lote do service layer: lista de `[idIntegracao:, idGerado:, conteudo:]`, e acompanhamento do lote por GET em `.../lotes/<id>` com `sleep(3000)` e limite de 20 tentativas:

```groovy
while (tentativas < 20) {
    sleep(3000) // Thread.sleep nao e permitido no sandbox - sleep()/esperar() sao as formas aceitas
    tentativas = tentativas + 1
    loteResposta = Http.servico(urlBase + "v1/api/pessoa/lotes/${loteId}").chaveIntegracao(token).GET()
    se (loteResposta.sucesso()) {
        loteJson = loteResposta.json()
        se (loteJson.situacao != "EXECUTANDO") {
            return loteJson
```
Visto em: `excluir-servico-matricula-pessoa-da-importacao` (linhas 52–61). O comentário da linha 48 diz que o endpoint de lote é um só para qualquer recurso. Limite de 300 itens por lote (`LOTE_MAXIMO = 300`, linha 9); `verificacao-do-periodo-aquisitivo-concomitante` usa 1 (linha 10, "SL não aceita mais que isso").

- Paginação da API de tela: `.parametro(['limit': limit, 'offset': offset]).GET()` até `hasNext` falso, parando em 401 (`implantacao-migrar-formulas-dos-eventos`, linhas 22–40).
- Envio multipart (SIOPE): `servico.criarFormularioMultipart().parametro("dados", arquivoCsv, Http.TEXTO).parametro("parametros", arquivoJson, Http.JSON)` e `formulario.POST()` (`integracao-contabil-siope-2026`, linhas 379–381). Trata 401 com "Token expirado"/"Token inválido" (linhas 386–390).
- "Prefixa Bearer se faltar": `se(!token.minusculo.expressao(~/bearer/).encontrouPadrao()){ token = "Bearer $token" }` (`e-social-atualizacao-do-historico-de-eventos`, linhas 8–10). Ver os erros abaixo.

### Padrão: chave de integração em variável de ambiente + notificação

Os scripts da Betha de 2024 em diante leem a chave em `Variavel.<NOME>` e, se faltar, mandam uma notificação com link para a ajuda e suspendem:

```groovy
def tokenIntegracao = Variavel.TOKEN_PORTAL_GESTOR
if ((tokenIntegracao == null) || (tokenIntegracao == '')) {
  String link = "https://studio.ajuda.betha.cloud/extensoes/scripts/novidades/2024/dezembro/..."
  Notificacao.nova("Precisa de orientações sobre como configurar uma chave de integração?").para(usuario.id).link(link, 'Acessar ajuda', 'Acessar ajuda', 'blank'  ).enviar()
  suspender "A chave de integração deve ser informada em variáveis de ambiente com o nome 'TOKEN_PORTAL_GESTOR'. ..."
}
```
Visto em: `integracao-com-o-portal-do-gestor` (linhas 4–10); igual em `integracao-com-o-minha-folha` (linhas 3–9) e `integracao-contabil-siope-2024`, `-2025`, `-2026` (linhas 18–24). A DIRF usa o mesmo `Notificacao...enviar()` + `suspender` para avisar da adesão ao Programa Receita Social Autorregularização (`dirf`, linhas 407–414; notificação na 411).

Variáveis vistas: `TOKEN_FOLHA` (5 scripts da Custom; 2 têm `// TODO: confirmar nome real da Variavel`), `TOKEN_MINHA_FOLHA`, `TOKEN_PORTAL_GESTOR`, `TOKEN_SIOPE_CONTABIL` (3). Nenhum script da Folha usa `notifica.execucao` nem Google Chat. O usuário aparece como `usuario.id` (notificações) e `contextoExecucao.usuario.id` (`busca-dados-tce-e-sfinge`, linha 905).

### Padrão: fonte genérica e fontes de integração

- `Dados.folha.v2.fonteGenerica` guarda dados importados por tipo: `importa(conteudo: [tipoRegistro:, identificador:, conteudo: <texto>])`. Visto em `02-qualificacao-cadastral-retorno` (`esocial_qualificacaoCadastral`, linhas 51–54) e `importacao-do-sisobi-...` (`SISOBI`, linha 89; limpeza com `busca(criterio: "tipoRegistro = 'SISOBI'")` + `exclui(parametros: [id:])`, linhas 155–158). Provável que relatórios da Folha leiam esses registros depois.
- Fontes com hífen precisam de aspas: `Dados.'folha-integracao'.v1`, `Dados.'folha-minhafolha'.v1` (16 scripts). Operações de leitura delas: `buscarTodos`, `buscar`, `buscarTodosComHistorico`.
- Outras leituras que não se chamam só `busca`: `buscaEntidade`, `buscaTodos`, `buscaPeriodoAquisitivo(parametros: [matriculaId:])`, `buscaContaBancaria(parametros: [pessoaFisicaId:])`, `buscaDependente`, `buscaSelecaoAvancada`, `buscaComEventos`, `buscaLacamentoEvento` (com o erro de digitação da própria API, `exportacao-de-variaveis-para-folha-desktop` linha 4).

### Arquivos e resultado (resumo)

| Uso | Scripts |
|---|---|
| `Arquivo.novo` | 45 (81 chamadas: `txt` 42, `csv` 24, `json` 1) |
| `encoding: 'iso-8859-1'` | 33 chamadas (`utf-8`: 1) |
| `Resultado.arquivo(arq)` | 49 |
| `Resultado.arquivo(arq, "nome")` | 4 (`consigfacil-*`, `layout-sisprev-1-2-rj`, `z-fora-...-folhas-e-eventos`) |
| `Resultado.nome("x.zip")` | 3 (`tce-rj-deliberacao-293-18`, `atuarial-gestao-atuarial-2022-vs00`, `z-fora-...-folhas-e-eventos`) |
| Sem `Resultado` no script (o componente publica) | atuariais com `*_estrutura_*` e `sicoprev-rio-previdencia-rj` |
| `Arquivo.ler` | 10 |
| `importar(...)` | 42 scripts, 214 chamadas (contando as comentadas) |
| `imprimir` | 77 scripts, 937 chamadas |
| `suspender` | 21 |
| `try/catch` / `tentar/tratar` | 5 / 1 |
| `sleep(...)` | 3 (`excluir-servico-...`, `importacao-de-servico-de-autonomo-...`, `informar-periodo-de-ferias-...`) |

### Scripts que gravam (não executar no cliente)

Pela leitura, 33 gravam ou enviam dados, e o classificador (ajustado nesta extração) marca os mesmos 33. Em 3 deles o motivo que ele aponta não é a gravação principal (Portal do Gestor, DIRF, e-Sfinge): leia a tabela abaixo, não só a saída do classificador.

| Script | O que grava ou envia (linha) |
|---|---|
| `02-qualificacao-cadastral-retorno` | `fonteGenerica.importa` do retorno processado e rejeitado (54, 99); com `limpaImportacaoAnterior = SIM`, apaga os anteriores por componente: `importar("limpa_dados_fonte_generica").excluirDadosPorTipo(...)` (7) |
| `ajustar-organogramas-inativos-origem-ticket-58740` | com `resolver = sim`: GET e POST em `service-layer/v1/api/historico-matricula` trocando o organograma da matrícula (42–53) |
| `alterar-classificacao-de-eventos-do-calculo-legado` | `Dados.folha.v2.remuneracoes.alterarClassificacaoLegado(...)`: muda a classificação de eventos em folhas já calculadas e fechadas (26; chamado FOL-76061 no cabeçalho) |
| `arquivo-do-caged` | gera o arquivo e grava o controle: `Dados.folha.v1.cagedMatricula.importa(...)` com `PENDENTE_VALIDACAO_ENVIO` para cada admitido/demitido (chamada na 256; gravações em 732, 743, 755, 767) |
| `busca-dados-tce-e-sfinge` | os POST (52, 837, 857) são consultas ao e-Sfinge; a gravação é `Dados.'folha-integracao'.v1.envioEsfinge.importa(...)` (917), que o classificador só passou a ver depois do ajuste de 2026-11-30 |
| `delete-deletar-calculos-das-folhas` | DELETE `service-layer/v1/api/folha` e `calculo-folha` (28, 37): apaga folha e cálculo (id fixo na linha 8) |
| `dirf` | só gera arquivo; marcado por `Notificacao.nova(...).enviar()` quando falta a adesão (411) |
| `e-social-atualizacao-do-historico-de-eventos` | PUT `historico-configuracao-evento` para cada histórico dos eventos que vão ao eSocial (86) |
| `excluir-servico-matricula-pessoa-da-importacao` | com `EXECUTAR = true`: DELETE em lote de serviço de autônomo, matrícula e pessoa (83; ordem 221–223). Com `false` só simula |
| `gerador-de-selecao-avancada-por-codigo-pmr` | GET + POST `service-layer/v1/api/selecao-avancada`: substitui as matrículas ou organogramas de uma seleção (52, 83) |
| `get-post-alteracao-pensionista-sem-conta-bancaria` | POST `service-layer/v1/api/matricula` pondo a conta principal na matrícula de pensionista sem conta (33) |
| `implantacao-migrar-formulas-dos-eventos` | POST `api/base` (cria 8 bases, 48–49) e PUT `configuracao-evento/<id>` copiando a fórmula da base de homologação para a oficial (108) |
| `importacao-de-lancamentos-de-variaveis`, `-rj` | `Dados.folha.v2.lancamentoEvento.importa(conteudo:)` por linha do arquivo (124 / 125) |
| `importacao-de-servico-de-autonomo-rpa-sapucaia` | POST `bairro`, `logradouro`, `pessoa`, `matricula`, `servico-autonomo` e `folha` (265, 292, 344, 480, 594, 664) |
| `importacao-do-sisobi-sistema-de-controle-de-obitos` | `fonteGenerica.importa` (89) e `exclui` (157) **sempre**, mesmo com `somenteRelatorio`; sem `somenteRelatorio`, grava a certidão de óbito na pessoa com `Dados.'folha-minhafolha'.v1.pessoaFisicaIntegracao.atualizar(...)` (121), que o classificador só passou a ver depois do ajuste de 2026-11-30 |
| `informar-periodo-de-ferias-faltando-manual-rj` | POST `periodo-aquisitivo-ferias` criando período CANCELADO (50–52) |
| `integracao-com-o-minha-folha` | envia cadastros, recibos e comprovantes pelos componentes `minha_folha_*` (`.gerar(env)`), remove exclusões (`atualizaDadoExcluido.remover`, 195) e **grava a chave de integração** na fonte genérica (`importa`/`atualiza`, 272, 274) |
| `integracao-com-o-portal-do-gestor` | envia indicadores pelos componentes `portal_gestor_*.gerar(exercicio, env, ...)` (60–68) e apaga registros com `utils.excluirDadosPorTipoSemConteudo` (47). O classificador só viu a notificação (8) |
| `integracao-com-o-transparencia-fly` | `Service.criarEEnviarModeloDadosTsp` (96, 129, 205, 256), `importar('div').create(..., PARAMS_SERVICE)` e outros, `finalizarEnvioTxt` (315): publica dados de pessoal no portal |
| `integracao-contabil-siope-2020` … `-2026` (7) | POST multipart na fonte adicional do Contábil (217, 317, 348/350, 365/367, 385/387, 391/393, 379). 2024–2026: com `gerar = somenteArquivo` retorna antes do POST (2026, linha 368), mas ainda pode notificar |
| `remodelagem-de-periodos-aquisitivos-rj` | POST `.../folha/api/<tipoPeriodo>/<id>/remodelar` para cada matrícula (37); sem matrícula escolhida, roda para **todas** as não demitidas e não autônomas (5–12) |
| `verificacao-do-periodo-aquisitivo-concomitante` | POST e DELETE `periodo-aquisitivo-ferias` (27, 35) corrigindo GAP, sobreposição e duplicados; `EXECUTAR = true` fixo (7) |
| `z-fora-de-mercado-integracao-contabil-encargos-sociais`, `-folhas-e-eventos` | `integracaoContabilInconsistencia.criar(...)` (432; 346, 360), `IntegracaoService.consolidar` e `.finalizar` (443–444; 358, 371) |
| `z-fora-de-mercado-integracao-contabil-escrituracao` | `IntegracaoService.consolidar(dados)` e `.finalizar(protocolo, ...)` (34, 36): mesmos métodos que gravam nos outros dois. Provável que grave |
| `z-fora-do-mercado-integracao-contabil-siope-2021-fontes-de-integracao` | POST multipart na fonte adicional (321) |

Ajuste do classificador feito nesta extração (`ferramentas/classificar.py`, com teste em `tests/test_classificar.py`):
- `TEMA` passou a casar o ativo entre aspas e em colchetes (`Dados.'folha-integracao'.v1`, `Dados.'folha-minhafolha'.v1`, `Dados['folha'].v2`). Com isso, `envioEsfinge.importa` e `pessoaFisicaIntegracao.atualizar` entram como operação de tema.
- `.consolidar(` e `.finalizar(` (IntegracaoService da integração contábil antiga) contam como gravação.
- Continuam fora da lista, porque são genéricos demais: `.gerar(env...)` (Minha Folha, Portal do Gestor) e `.create(PARAMS, ..., PARAMS_SERVICE)` (Transparência). Esses scripts já saem `grava` por outras linhas, mas um script novo que só use esses métodos passaria. Na dúvida, trate como "grava".
- Os POST do e-Sfinge são consultas, não gravação. O script grava, mas por outra linha.

Só leitura, conferidos no código: os 14 de crédito bancário, os 12 atuariais, SICOPREV, SISPREV, RAIS ×2, SEFIP, GRRF, MANAD, TCE-RJ, `01-qualificacao-cadastral-envio`, `siope-2023-oficial-por-parametros` (o POST está comentado, linhas 508–534), as 7 exportações, os dois `importar-json` e a comparação de folhas da integração antiga, e os 5 de consulta. `auditoria-frontin-neemias-linha-do-tempo` só faz GET, mas na API de auditoria da plataforma, com credenciais e contexto fixos no código; não serve de modelo.

### Erros e esquisitices que não devem ser copiados

- **Segredos que ficaram no código** (sem `<REDIGIDO>`): `busca-dados-tce-e-sfinge`, linhas 3–11, comentários com usuário e senha do e-Sfinge de homologação **e de produção**; `implantacao-migrar-formulas-dos-eventos`, linhas 11 e 13, um valor de `authorization` (UUID) em comentário. Precisam ser redigidos na base. `auditoria-frontin-neemias-linha-do-tempo`, linha 4: `app_context` fixo (base64 de `{"APP_SYSTEM":33}`) com o nome do município em comentário.
- **Token no log**: `delete-deletar-calculos-das-folhas` linha 25 (`Auth: $auth`), `e-social-atualizacao-do-historico-de-eventos` linha 11, `remodelagem-de-periodos-aquisitivos-rj` linhas 22–23, `integracao-contabil-siope-2022` linha 339.
- **Dados pessoais no log**: `01-qualificacao-cadastral-envio` imprime CPF, PIS, nome e nascimento de cada pessoa e dependente (linhas 16, 24, 35, 42); `02-qualificacao-cadastral-retorno` imprime a lista inteira (46, 89).
- **"Bearer Bearer"**: `e-social-atualizacao-do-historico-de-eventos` prefixa `Bearer` na linha 9 e de novo na 85 (`"Bearer $token"`). O GET (linha 21) usa o token certo, o PUT não.
- **Variável reaproveitada**: `ajustar-organogramas-inativos-origem-ticket-58740`, linha 52: `token = Http.servico(...).POST(...).json()`. Da segunda matrícula em diante, a "chave" passada a `.chaveIntegracao(token)` é a resposta do POST anterior. Linha 23: `novoOrganograma` pode vir nulo e as linhas 32–35 dão erro.
- **Simulação que não simula**: `verificacao-do-periodo-aquisitivo-concomitante`, linha 7: `EXECUTAR = true`, com o comentário "dry-run... Só virar true depois de revisar". `excluir-servico-...` faz certo: `EXECUTAR` vem de parâmetro e o padrão é simular (linhas 4, 214–219).
- **Filtro vazio = tudo**: `remodelagem-de-periodos-aquisitivos-rj` (linhas 5–12) e `gerador-de-selecao-avancada-por-codigo-pmr` (linha 12, `criterioFolha = ""`, busca todas as matrículas). Num script que grava, o filtro vazio deve suspender, não abranger a base toda.
- **Valores fixos de um cliente**: `delete-deletar-calculos-das-folhas` linha 8 (`id = 27836516`); `gerador-de-selecao-avancada-por-codigo-pmr` linhas 3–4 (lista de matrículas) e 5–7 (acrescenta à mesma lista os mesmos números como texto); `conferencia-eventos-calculados` linha 8 (competências 2025-09/2025-10); `auditoria-...` linhas 6–8 (matrícula e datas fixas, ignorando os parâmetros); `arquivo-de-credito-em-banco-banco-do-brasil-240-v08-8-oficial` linhas 216 e 425 (CNPJ fixo no header) e 234 (ids de organograma FUNDEB); `implantacao-migrar-formulas-dos-eventos` linha 101 (`inicioVigencia: '2025-08'`).
- `implantacao-migrar-formulas-dos-eventos`, linha 83: `.GET(` sem fechar parêntese; o `if` seguinte fica dentro da chamada. Pela leitura, não compila (não confirmado no Studio).
- `importacao-de-lancamentos-de-variaveis` linha 110 (e `-rj` linha 111): no modo por coordenadas, `numeroContrato: codigoMatricula.toString()` usa uma variável que não existe; devia ser `contratoMatricula`.
- `importacao-de-lancamentos-de-variaveis-rj`, linha 80: `formatar("YYYY-MM")`. `YYYY` é o ano da semana; perto da virada do ano dá o ano errado. Use `yyyy`.
- `arquivo-sefip-gfip`, linha 31: `valor != null || valor != ""` é sempre verdadeiro (devia ser `&&`). Linha 41: `parametros.indicadorRecolhimentoFgts.toString()` sem `.valor`.
- `arquivo-do-caged`, linha 281: `busca(filtro: ...)` em vez de `criterio:`. Provável que o filtro seja ignorado e venha o CNAE de qualquer estabelecimento (não confirmado).
- `integracao-com-o-transparencia-fly`, linha 68: `enviaEncargoSocial` lê o parâmetro `enviaTotalFolha`. Linha 49: host `http://` sem TLS.
- `integracao-com-o-minha-folha`, linhas 270–274: grava a chave de integração em texto puro na fonte genérica (`minha_folha_chave_acesso`).
- `importacao-do-sisobi-...`: "somente relatório" ainda grava na fonte genérica (linha 89) e apaga as importações anteriores (13, 155–158). Linha 43: `continue` dentro de `while` sem `percorrer` (funciona, mas o padrão BFC é `continuar()`).
- `remodelagem-de-periodos-aquisitivos-rj`, linha 43: `'... ID : ${id}!'` com aspas simples não interpola.
- `e-social-atualizacao-do-historico-de-eventos`, linhas 58 e 61: `incidenciaRpps` copiado duas vezes; campos com erro de digitação herdados da API (`incicativoSuspensao...`, linhas 46, 50).
- `conferencia-eventos-calculados`, linha 28: `[803L, 804, 130L, ...]` mistura `Long` e `Integer`; `contains(804L)` não acha o 804. As variáveis se chamam `jul`/`set`, mas as competências são 09 e 10 (linhas 20–21).
- `get-post-alteracao-pensionista-sem-conta-bancaria`, linha 9: `m.contaBancariaPagamento?.id?:0 != 0` funciona por acaso (precedência: vira `id ?: (0 != 0)`). Linha 28: altera o JSON trocando texto (`Caracteres.substituir`) em vez de mexer no mapa.
- `01-qualificacao-cadastral-envio`: no filtro de matrículas ativas (linhas 12–15), a pessoa com mais de uma matrícula sai repetida no arquivo; na opção "todas" (linhas 34–47), os dependentes saem sempre.
- `ajustar-organogramas-...` linha 19 e `layout-sisprev-1-2-rj` linha 118: cabeçalho escrito como um único `escrever("a; b; c")` num arquivo `csv`. Num CSV do BFC cada `escrever` é uma célula; provável que o cabeçalho saia numa célula só (não confirmado).
- `delete-deletar-calculos-das-folhas` e `e-social-...` montam JSON concatenando texto (`'[{ "idGerado": ' + idFolha + ...`, linha 22). Use `JSON.escrever(lista)`.
- `informar-periodo-de-ferias-faltando-manual-rj`, linha 55: `sleep(5000)` e uma única consulta ao lote; se ainda estiver executando, o resultado não é conferido. Use o laço com limite de `excluir-servico-...` (linhas 49–65).
- Caminhos de lote: `importacao-de-servico-de-autonomo-rpa-sapucaia` consulta `pessoa/lotes/<id>` também para lotes de bairro e logradouro (linha 104). O comentário de `excluir-servico-...` (linha 48) diz que o endpoint é único; não confirmado.

### Componentes importados pelos scripts

Depois desta lista, os 20 componentes mais usados foram trazidos para `exemplos/folha/componente-*` e estudados em `componentes.md` (índice dos 188, famílias e componentes que gravam). Entre os nomes abaixo, `dirf_utils`, `dirf_folhas`, `rais_utils`, `rais_selecao_servidores`, `utils_manad`, `commons_sefip`, `commons_esocial`, `commons_transparencia`, `minha_folha_comunicacao`, `portal_gestor_comunicacao`, `dados_cadastrais_*`, `integracao_contabil_service`, `importacao_lancamento_evento` e `utils_object` já têm código no repositório; os outros, não. O comportamento descrito acima foi deduzido do script que os chama.

- RAIS: `rais_selecao_servidores`, `rais_utils`, `rais_configuracao`, `rais_registro_tipo_0`, `rais_registro_tipo_1`, `rais_registro_tipo_2`, `rais_registro_tipo_9`, `registro_tipo_0_generico`, `rais_registro_tipo_1_generico`, `rais_registro_tipo_2_generico`, `rais_registro_tipo_9_generico`.
- DIRF (38): `dirf_utils`, `dirf_folhas`, `dirf_selecao_naturezas`, `dirf_selecao_servidores`, `dirf_respo`, `dirf_rra`, `dirf_idrec`, `dirf_bpfdec`, `dirf_bpfrra`, `dirf_decpj`, `dirf_rtrt`, `dirf_rtpo`, `dirf_rtirf`, `dirf_rtdp`, `dirf_rtds`, `dirf_rtpa`, `dirf_ridac`, `dirf_rimog`, `dirf_rip65`, `dirf_ripts`, `dirf_riap`, `dirf_riirp`, `dirf_rtpp`, `dirf_ril96`, `dirf_rio`, `dirf_inf`, `dirf_infpa`, `dirf_pse`, `dirf_opse`, `dirf_tpse`, `dirf_rtpse`, `dirf_dtpse`, `dirf_rdtpse`, `dirf_rpde`, `dirf_brpde`, `dirf_vrpde`, `dirf_reembolso_despesas_plano_saude`, `dirf_despesas_plano_saude`.
- MANAD: `utils_manad`, `manadreg0000bf`, `manadreg0001bf`, `manadreg0050bf`, `manadreg0100bf`, `manadreg0990bf`, `manadregk001bf`, `manadregk050bf`, `manadregk100bf`, `manadregk150bf`, `manadregk200bf` (comentado), `manadregk250bf`, `manadregk300bf`, `manadregk990bf`, `manadregl001bf` e `manadregl990bf` (comentados), `manadreg9001bf`, `manadreg9900bf`, `manadreg9990bf`, `manadreg9999bf`.
- SEFIP/GFIP e GRRF: `commons_sefip` (também usado por `01-qualificacao-cadastral-envio` para `getRemoverCaracterEspeciais`), `sefip_service`, `sefip_arquivo_zero_escrita`, `sefip_arquivo_dez_escrita`, `sefip_arquivo_trinta_service`, `sefip_arquivo_trinta_escrita`, `sefip_arquivo_trinta_dois_escrita`, `sefip_arquivo_trinta_dois_service`, `sefip_arquivo_noventa_escrita`, `commons_grrf`, `grrf_registro_zero`, `grrf_registro_dez`, `grrf_registro_quarenta`, `grrf_registro_noventa`.
- Atuariais, SICOPREV e TCE-RJ: `arquivos_atuariais_basegov_estrutura_2015`, `_2020`, `_2024`, `_2025`, `arquivos_atuariais_progetec_estrutura_2023`, `arquivos_atuariais_progetec_estrutura_2026`, `arquivos_atuariais_estrutura_2026_previdencia_prev`, `arquivos_fourinfo_estrutura_2023`, `gestao_atuarial_2022_estrutura`, `sicoprev_estrutura_2024`, `tcerj_folhapagamento_estrutura`, `tcerj_folhapagamento_dados`.
- Transparência Fly: `servicetransparenciafly`, `commons_transparencia`, `dados_cadastrais_commons`, `dados_cadastrais_service`, `total_folha_pagamento`, `service_total_folha`, `encargo_social`, `service_encargo_social`, `servidores_tsp`, `service_servidor`, `quadro_pessoal`, `service_quadro_pessoal`, `div`, `dadosent`, `pes`, `proc`, `geve`, `dadofunhist`, `dadofunger`, `dcal`, `mov`.
- Minha Folha: `minha_folha_estados`, `_municipios`, `_bairros`, `_bairros_somente_em_uso`, `_tiposLogradouros`, `_logradouros`, `_logradouros_somente_em_uso`, `_pessoas`, `_funcionarios`, `_estagiarios`, `_pensionistas`, `_autonomos`, `_aposentados`, `_recibos`, `_comprovante_rendimentos`, `_comprovante_rendimentos_esocial`, `_atualiza_exclusoes`, `_afastamentos`, `_comunicacao`.
- Portal do Gestor: `portal_gestor_matriculas_temp`, `portal_gestor_comunicacao`, `portal_gestor_total_folha`, `portal_gestor_power_numbers`, `portal_gestor_gastos_horas_extras`, `portal_gestor_gastos_cargos_comissionados`, `portal_gestor_gastos_funcoes_gratificadas`, `portal_gestor_quantidade_afastamentos`.
- Integração contábil e SIOPE: `utilitario_parametro` (8 scripts), `integracao_contabil_service`, `integracao_contabil_commons`, `integracao_contabil_escrituracao_service`.
- Importações e utilidades: `importacao_lancamento_evento`, `importacao_lancamento_evento_utils`, `limpa_dados_fonte_generica`, `utils_object` (`removeNulls`), `comp_genericos` (Itaú CNAB 240; comentado em 2 dos 3).

As fontes de relatório da Folha importam ainda (também sem exemplo): `dados_historico_matricula` (39 fontes), `dados_historico_matricula_v2`, `utilitario_parametro` (90), `utilitarios_folha` (14), `utilitarios_folha_theorema`, `valor_por_extenso`, `assinaturas_tabelas_auxiliares`, `commons_esocial`, `esocial_naturezas`, `eventos_esocial`, `incidencias_eventos`, `mensagens_qualificacao_cadastral`, `sefip_arquivo_dez`, `ut_xml_para_json`, `utilitario_eventos`, `utilitario_parametro_relatorio_demitidos`, `utilitario_previdencia_propria`, `dirf_qtmeses` e os `dirf_*` acima.

### Incertezas (para quem revisar)

- Se `utils.addLinha` dos componentes RAIS/DIRF/MANAD é igual à cópia local de `exportacao-de-variaveis-para-folha-desktop`.
- Se `z-fora-de-mercado-integracao-contabil-escrituracao` grava (depende de `integracao_contabil_service.consolidar/finalizar`, que não está na base).
- Se o CAGED com `busca(filtro:)` ignora o filtro (linha 281).
- Se `implantacao-migrar-formulas-dos-eventos` compila (linha 83).
