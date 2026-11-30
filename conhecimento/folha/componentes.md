# Componentes da Folha

Componente é um script do tipo `COMPONENTE` que outros scripts importam (`importar("nome")`). O nome usado no `importar` é o `identificador` do componente ou o seu identificador público.

Levantamento de 2026-11-30, feito pela API do Studio (só GET) na entidade Custom, sistema 33:
- **Ponto de partida:** os 167 nomes diferentes importados pelos exemplos de `exemplos/folha/`. Os imports internos dos componentes também foram seguidos.
- **188 componentes resolvidos** (1,9 MB): 161 da Betha e 27 próprios da Custom. Só 1 tem o código protegido pela Betha (`dirf_infpa`, erro 422).
- **2 nomes importados não existem** na Custom: `minha_folha_tiposLogradouros` (importado direto por `integracao-com-o-minha-folha`) e `formataOrganograma` (importado por `minha_folha_funcionarios`, `_estagiarios`, `_pensionistas`, `_autonomos` e `_aposentados`). A integração com o Minha Folha não roda inteira na Custom.
- A lista do Studio tem 200 componentes no sistema; 12 não são importados por nenhum exemplo.

**Código no repositório:** os 20 mais usados estão em `exemplos/folha/componente-<nome>/` (ficha + `componente.groovy`), trazidos por um JSON baixado e conferidos por tamanho e hash. O estudo de cada um fica na seção "Os 20 componentes estudados", abaixo. Os outros estão listados só pelo nome. Para ler um deles, use a API de scripts (`.claude/skills/extrair-base/SKILL.md`, "Caminho rápido pela API").

Tudo aqui foi **observado no código**; nada foi validado ainda numa demanda.

## Famílias

| Família (nome no `importar`) | Mantido por | Qtde | Para que serve |
|---|---|---|---|
| `utilitario_parametro`, `utilitarios_folha`, `dados_historico_matricula` (+ `_v2`), `valor_por_extenso`, `utils_object` | Betha | 6 | Utilidades dos relatórios: competência do parâmetro, organograma e secretaria, histórico da matrícula, processamento, afastamentos, valor por extenso |
| `utilitario_parametro_relatorio_demitidos`, `utilitarios_folha_theorema`, `assinaturas_tabelas_auxiliares`, `comp_genericos`, `eventos_esocial` | Custom | 5 | Variantes da Custom dos utilitários, assinaturas lidas da tabela auxiliar, utilidades genéricas e eventos do eSocial |
| `dirf_*` (`dirf_utils`, `dirf_folhas`, `dirf_selecao_*` e um por registro: `respo`, `idrec`, `bpfdec`, `rtrt`, `rtpo`, `rtirf`, `rtdp`, `rtpa`, `rip65`, `pse`...) | Betha | 39 | DIRF: seleção de servidores e naturezas, folhas do ano e um componente por registro do layout. `dirf_infpa` é protegido |
| `rais_*` (`rais_utils`, `rais_configuracao`, `rais_selecao_servidores`, `rais_registro_tipo_0/1/2/9` e as versões `_generico`) | Betha | 15 | RAIS: configuração, seleção, códigos RAIS (país, instrução, desligamento, raça, deficiência) e um componente por registro |
| `manadreg*bf` (0000, 0001, 0050, 0100, 0990, K001...K990, L001, L990, 9001...9999), `utils_manad` | Betha | 19 + 1 | MANAD: um componente por registro e as utilidades (indicativo de folha, rubrica, IRRF, previdência) |
| `commons_sefip`, `sefip_service`, `sefip_arquivo_*` (zero, dez, trinta, trinta e dois, noventa: `_service` e `_escrita`) | Betha | 12 | SEFIP/GFIP: domínios SEFIP (vínculo, ocorrência, recolhimento), validações e um par service/escrita por registro |
| `commons_grrf`, `grrf_registro_*` | Betha | 5 | GRRF |
| `commons_esocial`, `esocial_naturezas`, `mensagens_qualificacao_cadastral` | Betha | 3 | eSocial: domínios, CNPJ/CPF, dados da entidade e do estabelecimento; mensagens da qualificação cadastral |
| `arquivos_atuariais_*_estrutura_<ano>` + `_dados_<ano>` (Base Gov, Progetec, Previdência Prev), `arquivos_fourinfo_*`, `gestao_atuarial_2022_*` | Custom | 18 | Arquivos atuariais do RPPS: a "estrutura" monta e publica os arquivos; os "dados" (até 88 KB) fazem as consultas |
| `sicoprev_estrutura_2024` + `sicoprev_dados_2024`, `tcerj_folhapagamento_estrutura` + `_dados` | Custom | 4 | SICOPREV (Rio Previdência) e folha de pagamento para o TCE-RJ, no mesmo par estrutura/dados |
| `minha_folha_*`, `utils_minha_folha` | Betha | 18 + 1 | Integração com o Minha Folha: um componente por cadastro (pessoas, funcionários, recibos, comprovantes...) e `minha_folha_comunicacao` (envio). **Grava** |
| `portal_gestor_*` | Betha | 11 | Indicadores para o Portal do Gestor (total da folha, horas extras, comissionados, afastamentos) e `portal_gestor_comunicacao` (envio). **Grava** |
| `servicetransparenciafly`, `commons_transparencia`, `dados_cadastrais_*`, `div`, `dadosent`, `pes`, `proc`, `geve`, `mov`, `dcal`, `dadofunhist`, `dadofunger`, `servidores_tsp`, `quadro_pessoal`, `encargo_social`, `total_folha_pagamento`, `service_*` | Betha | ~22 | Transparência Fly: um componente por arquivo (entidade, pessoas, processamentos, eventos, movimentos, cálculo, histórico funcional) e os "service" que enviam. **Grava** |
| `integracao_contabil_service`, `integracao_contabil_commons`, `integracao_contabil_escrituracao_service` | Betha | 3 | Integração contábil antiga ("Z - Fora de mercado"): consolida e finaliza a integração. **Grava** |
| `importacao_lancamento_evento`, `importacao_lancamento_evento_utils`, `limpa_dados_fonte_generica` | Betha | 3 | Importação de lançamentos de variáveis (Service Layer) e limpeza da fonte genérica. **Gravam** |
| `ut_xml_para_json`, `http_status_code_message` | Betha | 2 | Conversão de XML e mensagens de status HTTP |

## Os 20 componentes estudados

"Uso" = quantos exemplos da Folha importam o componente direto, e quantos componentes o importam. As funções que os exemplos chamam vêm com a contagem.

| Componente | Uso (exemplos / componentes) | Tamanho | Classificador |
|---|---|---|---|
| `utilitario_parametro` | 97 / 0 | 10 KB | só leitura |
| `dados_historico_matricula` | 39 / 1 | 3 KB | só leitura |
| `utilitarios_folha` | 14 / 0 | 16 KB | só leitura |
| `dirf_utils` | 8 / 37 | 11 KB | só leitura |
| `commons_sefip` | 6 / 12 | 26 KB | só leitura |
| `integracao_contabil_service` | 6 / 0 | 12 KB | **grava** |
| `valor_por_extenso` | 4 / 0 | 4 KB | só leitura |
| `dirf_folhas` | 3 / 1 | 12 KB | só leitura |
| `rais_utils` | 2 / 12 | 25 KB | só leitura |
| `rais_selecao_servidores` | 2 / 5 | 6 KB | só leitura |
| `commons_esocial` | 2 / — | 30 KB | só leitura |
| `utils_object` | 2 / 11 | 2 KB | só leitura |
| `assinaturas_tabelas_auxiliares` | 2 / 0 | 1 KB | só leitura |
| `importacao_lancamento_evento` | 2 / 0 | 2 KB | **grava** |
| `commons_transparencia` | 1 / 17 | 13 KB | só leitura |
| `utils_manad` | 1 / 16 | 9 KB | só leitura |
| `minha_folha_comunicacao` | 1 / 15 | 11 KB | **grava** |
| `dados_cadastrais_commons` | 1 / 9 | 16 KB | só leitura |
| `dados_cadastrais_service` | 1 / 9 | 3 KB | **grava** |
| `portal_gestor_comunicacao` | 1 / 8 | 11 KB | **grava** |

### `utilitario_parametro` (o mais importado: 97 exemplos)

Usa `Dados.pessoal.v1.'configuracoes-organogramas'`, `Dados.pessoal.v1/v2.organogramas` e `Dados.folha.v2.parametrosGerais`.

- **`retornaInicioFimMes(anoMes)`** (81 exemplos): é assim que os relatórios leem o parâmetro de competência. Aceita os valores fixos `MES_ATUAL`, `PRIMEIRO_MES_ANO`, `ULTIMO_MES_ANO`, `PROXIMO_MES`, `MES_ANTERIOR` ou um texto `AAAA-MM...` (lê os caracteres 0–4 e 5–7). Devolve `[inicio: Date, fim: Date]` (primeiro e último dia do mês).
  - Armadilha: `PROXIMO_MES` e `MES_ANTERIOR` fazem `Datas.data(ano, mes ± 1, 1)`; em dezembro e janeiro o mês sai 13 ou 0. Não está claro se o `Datas.data` ajusta o ano (linhas 157–163); não confie nesses dois valores na virada do ano sem testar.
- **`retornaDescricaoQuebraSecretaria(organograma)`** (24): recebe o organograma da matrícula (com `configuracao.niveis`) e devolve `"Secretaria: <número formatado> - <descrição>"` do nível marcado como `nivelSecretaria`. **Busca todos os organogramas do nível da secretaria a cada chamada** (linha 120): num relatório por servidor, faça um mapa por número antes do laço. Só olha configurações `emUso`.
- **`getDescricaoOrganograma(id, nivelSecretaria = true, nivelRetorno = 0)`** (14): busca o organograma pelo id e devolve `[secretariaDescricao, secretariaNumero]`. Em erro, devolve **texto** em vez de mapa (linha 220), e quem chama com `.secretariaDescricao` quebra. Usa o separador do nível 1 em todos os níveis.
- `retornaDescricaoQuebraSecretariaGabarito` (2), `criarMascara(numero, idConfiguracao)` (1): formatam o número do organograma pela máscara da configuração.
- `getIsencaoInssPatronalAfastamento()` (4): lê `isencaoInssPatronalAfastamento` dos parâmetros de cálculo.

### `dados_historico_matricula` (39)

A matrícula "como estava" no último dia da competência. Fonte: `Dados.pessoal.v2.historicoMatricula`, operação `buscaHistoricoMatricula`.

- `getHistorico(matriculaId, competenciaUltimoDia)` (16): um histórico, critério `(origem.id in (X) or id in (X))`, ordenação `inicioVigencia desc`, `parametros: [inicioVigencia: data, limit: 1]`. Devolve `""` quando não acha, não `null`.
- `getMapHistoricos(listaIds, competenciaUltimoDia, campos = null)` (20): o mesmo em lote (`collate(50)`), devolve um mapa `id da matrícula → histórico` com o mais recente de cada. **Prefira este** num relatório por servidor.
- Os campos padrão (`camposHist`, linha 4) são um bom ponto de partida para "dados da matrícula na data": pessoa, tipo, rendimento, situação, cargo, nível salarial, vínculo (com `sefip`), previdências, organograma com a configuração e a conta bancária de pagamento. Se você passar `campos`, o componente acrescenta `inicioVigencia`; inclua `origem(id), id` também, porque a chave do mapa vem de `origem.id ?: id`.

### `utilitarios_folha` (14)

Usa `Dados.pessoal.v2.afastamentos`.

- `processamento(tipo, subtipo)` (8): mapa de booleanos `isMensal`, `isFerias`, `isRescisao`, `isDecimoTerceiro`, `isIntegral`, `isAdiantamento`, `isComplementar` e as combinações (`isMensalIntegral`, `isFeriasComplementar`...). O mesmo mapa existe em `commons_sefip.processamento`.
- `competenciaUtil(competencia)` (4): `[primeiroDia, ultimoDia, primeiroDiaFormatado, ultimoDiaFormatado ('yyyy-MM-dd'), yearMonth ('yyyy-MM'), ano]`.
- `competenciaParaData(valor)` (4): converte `2026-10`, `202610` ou `2026-10-01` em data; chama `suspender` se não conseguir.
- `isSituacaoParametro(matriculaId, situacoes, data)` (4): diz se a matrícula está em uma das situações (`TRABALHANDO`, `AFASTADO`, `FALTA`, `CEDIDO`, `FERIAS`, `RESCISAO`) no último dia do mês, pelo `decorrente` do afastamento vigente. Uma busca por matrícula.
- `getDiasAfastados(ids, data, classificacoes)` (4): dias afastados na competência, limitado a 30, ignorando `DEMITIDO`. Mostra como montar o critério de "afastamento que toca a competência" com `Criterio` (linhas 115–119): `inicioAfastamento <= fim` e (`fimAfastamento >= início` ou nulo), com `[delimitador:'']` nas datas.
- `getDinamicoCriterio(lista)` (4): transforma a lista do parâmetro em `1, 2, 3` para um `in (...)`. Devolve `nulo` com lista vazia.

### `dirf_utils` (8 exemplos, 37 componentes) e `dirf_folhas` (3)

- `dirf_utils` é a base de todos os `dirf_*`: `addLinha(valor, file, create)` cria `DIRF.txt` em ISO-8859-1 na primeira chamada e devolve o arquivo, que passa de componente em componente; `formataCpf`, `formataCnpj`, `getDescricaoNatureza`, `getCodigoConfiguracaoQuadro` (eventos de cada quadro da DIRF configurados na Folha), `buscaPaginada`, `montaRegistroDirf`.
- `dirf_folhas.buscaFolhas(anoBase, selecao, configuracaoEventos, somenteComRetencao)`: folhas **fechadas** (`dataFechamento is not null`) pagas no ano (`dataPagamento` entre 1/1 e 31/12), separando o 13º (`competencia` do ano e `tipoProcessamento in ('DECIMO_TERCEIRO_SALARIO')`). É o critério de "regime de caixa" da DIRF: o que vale é a data de pagamento, não a competência.

### `commons_sefip` (6 / 12)

Domínios e validações da SEFIP: `getVinculoEmpregaticioSefip` (5), `processamento` (5), `subTipoProcessamento` (5), `getCriarFiltroBuscarAfastamentos` (4), `getIsencaoInssPatronalAfastamento` (5), além de dezenas de validadores (CPF, CNPJ, PIS, CEP, nome) que nenhum exemplo chama direto.

- **Erro (não copie):** em `getCriarFiltroBuscarAfastamentos`, com `isRecisao = true`, a data é formatada como `"yyyy-dd-MM"` (linha 553): dia e mês trocados. No dia 1º de janeiro o texto sai certo por acaso (`AAAA-01-01`), então o erro não aparece.

### `rais_utils` (2 / 12) e `rais_selecao_servidores` (2 / 5)

- `rais_utils`: `iniciaArquivo(ano)` cria `RAIS<ano>.txt` em ISO-8859-1; `preenche(valor, tamanho, completar, lado)` para largura fixa; tabelas de códigos da RAIS (`buscaCodigoPaisRAIS`, `buscaGrauInstrucaoRAIS`, `buscaCodigoDesligamentoRAIS`, `buscaCodigoRacaRais`, `buscaCodigoDeficienciaRais`, `buscaCodigoTipoAdmissaoRais`, `buscaCodigoNaturezaJuridica`).
- `rais_selecao_servidores.buscaMatriculas(anoBase, selecoesAvancadas)` e `vinculosRais`: quem entra na RAIS do ano; `lotacaoFisica` e `buscaDeficiencia` são usados pelos registros.

### `utils_manad` (1 / 16)

Base dos `manadreg*`: `addLinha` (mesma ideia da DIRF), `indicativoTipoFolha(tipo, subtipo)`, `indicativoRubrica(tipo)`, `indicativoIRRF`/`indicativoPS` (incidência de IRRF e previdência pelas composições de base do evento), `ocorrencia`.

### `commons_esocial` (2)

`getEmpresaByCnpj`, `getDadosEntidade`, `getDadosEstabelecimento(nrInsc)`, `getDscDominioPessoas` (descrição de domínio por CPF e recibo), `formataCpf`/`formataCnpj`, `removeAcentos`, `getDescricaoNatureza`, `paraData`. Usado pelos relatórios de conferência eSocial × Folha.

### `valor_por_extenso` (4)

`getValorPorExtenso(valor)`: valor em reais por extenso, com o valor absoluto (o sinal se perde) e `"zero"` para nulo. Usado em recibos.

### `assinaturas_tabelas_auxiliares` (2, Custom)

`getAssinaturas()`: lê a tabela auxiliar da Folha com `identificador = 'assinaturas'` (`Dados.folha.v2.tabelaAuxiliar`) e devolve `[nomeFuncionario, funcao, ordem]`, ordenado pelo identificador do registro. Os campos são achados pela **descrição** ("nome funcionario", "função"), então o cliente precisa ter a tabela com esses nomes. Imprime cada valor (`imprimir "V: $v"`): tire isso ao copiar.

### `utils_object` (2 / 11)

`removeNulls(mapa)`, `ifNull`, `converteConteudoParaArray`. Usado pelos componentes de envio.

### Componentes que gravam (não executar no cliente)

| Componente | Como grava | Onde |
|---|---|---|
| `integracao_contabil_service` | não chama `Dados.*` direto: recebe as fontes em `inicializar(fontes)` e chama `FontesIntegracao.resultadoConsolidacao.importar(conteudo:)` (com até 4 novas tentativas em erro) e `FontesIntegracao.finalizaConsolidacao.finalizar(conteudo:)` | linhas 21, 37, 58; `inicializar` na 251 |
| `minha_folha_comunicacao` | `POST`/`GET` em `https://api.minhafolha.betha.cloud` com `chaveIntegracao(env.authorization)`, e guarda o id de controle na fonte genérica (`Dados.folha.v2.fonteGenerica.importa/atualiza/exclui`) | linhas 10, 21–23, 124–169 |
| `portal_gestor_comunicacao` | `POST` e `PATCH` em `https://portaldogestor.betha.cloud` (a URL de testes está comentada na linha 9) e o mesmo controle na fonte genérica; `excluirDadosPorTipoSemConteudo` apaga registros | linhas 10, 85–116, 158–162, 304 |
| `dados_cadastrais_service` | `POST` multipart do zip em `HOST_TRANSPARENCIA + "enviararquivos"` e `POST` em `"finalizaenvio"` (Transparência Fly) | linhas 27–38, 53–58 |
| `importacao_lancamento_evento` | `POST` em lote no Service Layer (`https://pessoal.betha.cloud/service-layer/v1/api/<endpoint>`) com `Authorization: Bearer <token>` | linhas 5, 51 |

Observações:
- O `importar(...)` de `integracao_contabil_service` passa pelo classificador porque o nome `importar` é o mesmo do import de componente. Os scripts que o usam saem `grava` pelo `.consolidar(`/`.finalizar(`.
- `importacao_lancamento_evento` declara `String token = ''` (linha 4) e usa esse token vazio. Nos dois exemplos que o importam, só a função `enviar` é importada (`def enviar = importar('importacao_lancamento_evento').enviar`, linha 16) e não é chamada: a gravação deles é `Dados.folha.v2.lancamentoEvento.importa`.

### `commons_transparencia`, `dados_cadastrais_commons` (Transparência Fly)

`commons_transparencia` (17 componentes) tem formatação (data, valor, separador), conversões de competência e as buscas `buscarTodasMatriculas`/`buscarIncrementalMatriculas`/`buscarTodosHistoricosMatricula` (envio completo × incremental). `dados_cadastrais_commons` monta os TXT por lote (`fonteArquivoTxt`, `criarArquivoLote`, `empacotarArquivoParaEnvio`) que o `dados_cadastrais_service` envia.

## Padrões que se repetem

- **Componente por registro de layout** (DIRF, RAIS, MANAD, SEFIP, GRRF): o script chama um componente por tipo de registro, e o arquivo (`Arquivo.novo(..., 'txt', [encoding: 'iso-8859-1'])`) passa de mão em mão pelo `addLinha(valor, file, create)`. Para um layout novo, siga `dirf_utils.addLinha` + um componente por registro.
- **Par estrutura/dados** (atuariais, SICOPREV, TCE-RJ, todos da Custom): o componente "dados" faz as consultas e o "estrutura" monta e publica os arquivos. Uma versão por ano: copie a do ano mais recente.
- **Envio com controle na fonte genérica** (Minha Folha, Portal do Gestor): cada registro enviado guarda o id externo em `Dados.folha.v2.fonteGenerica` para saber, na próxima execução, se é inclusão, alteração ou exclusão. Até uma "consulta" desses componentes grava.
- **Fontes injetadas** (`integracao_contabil_service.inicializar(fontes)`): o componente não sabe quais fontes usa; o classificador não vê a gravação no componente.

## Incertezas (para quem revisar)

- Se `Datas.data(ano, 13, 1)` e `Datas.data(ano, 0, 1)` viram janeiro do ano seguinte e dezembro do anterior (afeta `PROXIMO_MES` e `MES_ANTERIOR` de `retornaInicioFimMes`).
- O que fazem `formataOrganograma` e `minha_folha_tiposLogradouros`, que não existem na Custom.
- O conteúdo de `dirf_infpa` (protegido).
