# Componentes do Tributos

Componente é um script do tipo `COMPONENTE` que outros scripts importam. Os 38 abaixo foram extraídos em 2026-12-02 da entidade Custom, sistema 58, para `exemplos/tributos/componente-<nome>/` (ficha + `componente.groovy`). 35 são da Betha e 3 são próprios da Custom (`endereco_utils`, `utils`, `valida_data_limite`). Tudo aqui foi **observado no código**; nada foi validado numa demanda.

O nome usado para importar é o `importado_como` da ficha (o identificador do componente), não o `nome` (ex.: `[Tributos] Serviço para inserir dados` é `postsl`). No Tributos aparecem quatro formas de importar, todas equivalentes:
- `importar "x"` e `importar 'x'` (sem parênteses; a mais comum nos scripts da Betha);
- `importar("x")` (ex.: `tributos-integracao-contabil-lancamentos-de-debitos`, linhas 14–15);
- `Scripts.x.importar()` (ex.: `Scripts.utilitarios_contabil_cloud.importar()`, componente que não está entre os 38; ver "Imports que não são componentes extraídos").

"Grava?" diz o que o código faz de fato: **grava** = cria, altera ou exclui registro na base Betha; **efeito externo** = chamada HTTP a serviço fora da base (contabilidade, Service Layer, banco, Nexxera, bombeiros, Livro Eletrônico, REDESIM), e-mail, notificação ou assinatura digital. Um script que importa um componente com efeito externo **não pode** ser executado no contexto do cliente pelo agente (regra "na dúvida, grava dados").

## Índice

| Pasta (`exemplos/tributos/`) | Importado como | Grava? | Classificador | Importado por |
|---|---|---|---|---|
| `componente-acrescimos` | `acrescimos` | não | `so_leitura` | 15 fontes: extratos do contribuinte e do imóvel, resumos das dívidas, detalhamento de parcelamento, `debitos-nao-inscritos`, `tributos-relatorio-de-acordos`, `tributos-envio-portal-do-gestor` (linha 59) |
| `componente-assinar-xml` | `assinar_xml` | não na base; **efeito externo**: `Assinador.assinar` (assinatura digital, que chama o script `callback_assinatura`) | `grava` | os 8 `montaxml*` |
| `componente-bombeiros-funcoes` | `bombeiros_funcoes` | não na base; **efeito externo**: HTTP (token e boletos pagos) na API dos bombeiros | `so_leitura` (**incompleto**: não vê o HTTP feito por `servico.METODO(...)`) | `tributos-cbm-integracao-de-boletos-pagos` (linha 6) |
| `componente-cancela-lancamento` | `cancela_lancamento` | **sim**: `Dados.arrecadacao.v1.integrarDados.cria` (linha 29) | `grava` | `tributos-integracao-contabil-lancamento-de-debitos-com-incentivos`, `-isentos`, `-dos-debitos-com-imunidades`, `-lancamentos-de-debitos-com-remissao` (linha 4) |
| `componente-configuracaointegracao-fly` | `configuracaointegracao_fly` | **sim**: cria tabela auxiliar (`tabelasAuxiliares.cria`, linha 49) | `grava` | `tributos-verifica-cnpj-irregulares-comunicado-cgsn-se-no-5-2026-topar`, `tributos-verifica-pendencia-ou-regularidade-empresas-em-inicio-de-atividade-simples-nacional` (linha 25) |
| `componente-endereco-utils` (Custom) | `endereco_utils` | não | `so_leitura` | 13 fontes: guias RJ (ITBI, IPTU, receita diversa, unificada, com e sem PIX), `extrato-do-imovel-rj`, `detalhamento-de-parcelamento*`, `historico-do-imovel`, `pmi-alvara-de-licenca-provisorio` |
| `componente-enumerador` | `enumerador` | não | `so_leitura` | 115 exemplos (o mais importado) e os componentes `utils`, `valores`, `integracaocontabil.desktop.utils` |
| `componente-executa-nexxera` | `executa_nexxera` | não na base; **efeito externo**: HTTP na API da Nexxera (GET, POST e PUT, que marca arquivo como não lido); pode executar `Scripts.configuracao_nexxera` (linha 11, provável que crie a tabela) | `grava` | `tributos-baixa-automatica-nexxera` (linha 5), `tributos-baixa-automatica-nexxera-recuperar-arquivos` (linha 2) |
| `componente-executa-servico` | `executa_servico` | não na base; **efeito externo**: POST na API REDESIM (Empreendedor Digital), inclusive `informaRecebimento`; pode executar `Scripts.configuracao_redesim_ed` (linha 10) | `grava` | `tributos-empreendedor-digital-redesim` (linha 19) |
| `componente-formata-cpfcnpj` | `formata_cpfcnpj` | não | `so_leitura` | `dev-termo-de-parcelamento` (linha 14), `grafica-economicos-rj`, `tributos-grafica-economicos` (linha 2) |
| `componente-integracaocontabil-desktop-utils` | `integracaocontabil.desktop.utils` | não | `so_leitura` | `tributos-integracao-arrecadacao-contabil-desktop` (linha 10) |
| `componente-integracaocontabil-utils` | `integracaocontabil.utils` | **sim**: `integracoescontabeis.historico.cria` e `.dadosintegrados.cria` (linhas 13, 24); **efeito externo**: POST na API da contabilidade (linha 92) | `grava` | `tributos-ajusta-divergencia-...-por-lote` (36), `-por-periodo` (43), `tributos-integracao-arrecadacao-contabil-desktop` (11), `tributos-integracao-contabil-arrecadacao-estorno` (27) |
| `componente-montarfiltros` | `montarfiltros` | não | `so_leitura` | 8 fontes: resumos e valores das dívidas, `tributos-relatorio-de-pendencias-do-simples-nacional`, `tributos-relatorio-de-requerimento-de-isencoes`, `pcsp-saldo-da-divida-em-uma-data-especifica-v-2` |
| `componente-montaxmlalteracao` | `montaxmlalteracao` | não na base; **efeito externo**: notificação, e-mail com anexo e assinatura (via `assinar_xml`) | `grava` | `tributos-execucao-sisobra` (linha 5) |
| `componente-montaxmlalteracao2` | `montaxmlalteracao2` | idem | `grava` | `tributos-execucao-sisobra-2-0` (linha 5) |
| `componente-montaxmlalvara` | `montaxmlalvara` | idem | `grava` | `tributos-execucao-sisobra` (linha 3) |
| `componente-montaxmlalvara2` | `montaxmlalvara2` | idem | `grava` | `tributos-execucao-sisobra-2-0` (linha 3) |
| `componente-montaxmldsm` | `montaxmldsm` | não na base; **efeito externo**: assinatura (via `assinar_xml`) | `so_leitura` (**incompleto**: não segue o `importar`) | `tributos-execucao-sisobra` (linha 2) |
| `componente-montaxmldsm2` | `montaxmldsm2` | idem | `so_leitura` (**incompleto**) | `tributos-execucao-sisobra-2-0` (linha 2) |
| `componente-montaxmlhabitese` | `montaxmlhabitese` | não na base; **efeito externo**: notificação, e-mail e assinatura | `grava` | `tributos-execucao-sisobra` (linha 4) |
| `componente-montaxmlhabitese2` | `montaxmlhabitese2` | idem | `grava` | `tributos-execucao-sisobra-2-0` (linha 4) |
| `componente-pathsl` | `pathsl` | **sim, por serviço externo**: PATCH no Service Layer do Tributos, que altera registros da base do cliente | `grava` | `tributos-importa-arquivo-retorno-sapo` (176), `tributos-integracao-contabil-desktop-cancelamentos-de-debitos-lancados` (229), `tributos-integracao-contabil-desktop-lancamentos-de-debitos` (198) |
| `componente-pixbb` | `pixbb` | não na base; **efeito externo**: POST no OAuth e na API PIX do Banco do Brasil (registra QR Code de arrecadação) | `grava` | `tributos-carne-febraban-pix` (linha 311) |
| `componente-pixbb-v-2` | `pixbb_v_2` | idem | `grava` | 9 fontes de guia/carnê PIX: `guia-de-itbi-pix-rj`, `guia-de-pagamento-iptu-pix-rj`, `guia-de-parcelamento-pix-rj`, `guia-receita-diversa-pix-rj`, `guia-unificada-pix-rj`, `tributos-carne-4-laminas-qrcode-rj`, `tributos-carne-febraban-pix-2-0`, `tributos-carne-febraban-qrcode-rj`, `tributos-carne-iptu-qrcode-rj` |
| `componente-portalgestor-tabela` | `portalgestor.tabela` | **sim**: cria tabela auxiliar e cria/altera/exclui registros dela; **efeito externo**: HTTP (inclusive DELETE) no Portal do Gestor | `grava` | `tributos-envio-portal-do-gestor` (linha 58) |
| `componente-postsl` | `postsl` | **sim, por serviço externo**: POST no Service Layer do Tributos, que cria registros na base do cliente | `grava` | `tributos-cria-campos-adicionais-redesim-empreendedor-digital` (7), `tributos-importa-arquivo-retorno-sapo` (118, 155), `tributos-integracao-contabil-desktop-cancelamentos-de-debitos-lancados` (144, 175), `tributos-integracao-contabil-desktop-lancamentos-de-debitos` (113, 143) |
| `componente-ruc-actv-econ-v4` | `ruc_actv_econ_v4` | não (lê o XML e consulta CNAE) | `so_leitura` | `tributos-regin-arquivo-xml` (linha 34) |
| `componente-ruc-comp-v4` | `ruc_comp_v4` | não | `so_leitura` | `tributos-regin-arquivo-xml` (37) |
| `componente-ruc-estab-v4` | `ruc_estab_v4` | não | `so_leitura` | `tributos-regin-arquivo-xml` (40) |
| `componente-ruc-general-v4` | `ruc_general_v4` | não | `so_leitura` | `tributos-regin-arquivo-xml` (31) |
| `componente-ruc-prof-v4` | `ruc_prof_v4` | não | `so_leitura` | `tributos-regin-arquivo-xml` (46) |
| `componente-ruc-relat-prof-v4` | `ruc_relat_prof_v4` | não | `so_leitura` | `tributos-regin-arquivo-xml` (43) |
| `componente-situacao-declaracao` | `situacao_declaracao` | não na base; **efeito externo**: POST de consulta no Livro Eletrônico (só lê a situação) e notificação em caso de falha | `grava` | `tributos-verifica-cnpj-irregulares-comunicado-cgsn-se-no-5-2026-topar` (23), `tributos-verifica-pendencia-ou-regularidade-empresas-em-inicio-de-atividade-simples-nacional` (5) |
| `componente-utilitario-cnd` | `utilitario_cnd` | não | `so_leitura` | `pmi-certidao-negativa-de-debitos` (4), `tributos-certidao-negativa-de-debitos` (12) |
| `componente-utilitarios-v2` | `utilitarios_v2` | não | `so_leitura` | `comparativo-de-lancamentos-rj`, `comparativo-iptu`, `tributos-comparativo-iptu` (linha 1), `guia-de-itbi-pix-rj` (11), `guia-de-itbi-rj` (8), `tributos-espelho-do-cadastro-economico` (13) |
| `componente-utils` (Custom) | `utils` | **sim**, só nas funções de numeração (tabela auxiliar 7: `registros.atualiza`/`cria`, linhas 162, 180); as demais funções só leem | `grava` | 10 exemplos: `relatorio-de-arrecadacao-classificada-por-rubrica` (62), `resumo-das-dividas*` (5), `detalhamento-de-parcelamento*` (2), `guia-receita-diversa-pix-rj` (3), `guia-receita-diversa-rj` (1), `auditoria-tce-rj-abril-2026-item-14*` (2) |
| `componente-valida-data-limite` (Custom) | `valida_data_limite` | **não**: só lê a tabela "Parametrização de vencimento", notifica o usuário e suspende | `grava` (**errado** quanto à base: o que dispara é `Notificacao.nova`) | `guia-de-itbi-pix-rj` (1), `guia-de-pagamento-iptu-pix-rj` (6), `guia-receita-diversa-pix-rj` (4), `guia-unificada-pix-rj` (4) |
| `componente-valores` | `valores` | não | `so_leitura` | 8 fontes: extratos do contribuinte (`tributos-extrato-do-contribuinte*`, `extrato-do-contribuinte-rj`), `extrato-do-imovel-rj`, relatórios de parcelas lançadas |

## Onde o classificador errou ou ficou incompleto

`ferramentas/classificar.py` marca como `grava` qualquer HTTP POST/PUT/PATCH/DELETE, `Notificacao.nova`, `Email.novo`, `Assinador.assinar` e `.executar(`. Por isso:
- **Errado:** `valida_data_limite` deu `grava`, mas o componente só lê a tabela auxiliar; o que disparou foi `Notificacao.nova` (linhas 52, 73). `situacao_declaracao`, `pixbb`, `pixbb_v_2`, `executa_nexxera`, `executa_servico`, `assinar_xml` e os `montaxml*` também deram `grava` sem gravar nada na base: o efeito deles é externo.
- **Incompleto:** `bombeiros_funcoes` deu `so_leitura`, mas faz POST na API dos bombeiros por `servico.METODO(metodo, ...)` (linhas 31, 33), forma que o classificador não reconhece. `montaxmldsm` e `montaxmldsm2` deram `so_leitura`, mas chamam `assinar_xml.montarAssinatura` (linhas 45 e 46): o classificador não segue `importar`.
- **Certo:** `cancela_lancamento`, `configuracaointegracao_fly`, `integracaocontabil.utils`, `portalgestor.tabela`, `utils` (só nas funções de numeração), `postsl` e `pathsl` gravam de fato (os dois últimos pelo Service Layer). Os `ruc_*_v4` dão `so_leitura` e de fato só leem.

Atenção às **fontes de relatório** que importam `pixbb`/`pixbb_v_2` (guias e carnês PIX): executar o relatório faz POST no Banco do Brasil e registra QR Codes. Não são "só leitura", mesmo sendo relatórios.

## Funções exportadas

### Utilidades de leitura (Betha)

#### `enumerador`

| Exportado | O que faz |
|---|---|
| `converter(enumType)` | copia o enum vindo da fonte para um mapa (linhas 1–7). Uso típico: `enumerador.converter(debito.situacao).valor` (519 chamadas nos exemplos) |
| `esquema` | `Esquema.objeto([valor: caracter, descricao: caracter])` (linhas 8–11), usado para declarar campos enum no esquema da fonte (33 exemplos; ex.: `tipoPessoa: enumerador.esquema`) |

#### `acrescimos`

`calcular(tipo, listaIds, dataBase = Datas.hoje())`: chama `Dados.tributos.v2['acrescimos.' + tipo].calcula(parametros: [<tipo>: "id1-id2-...", dataBase:])` em lotes de até 100 ids, com os ids unidos por `-` (linhas 4–19), e devolve a lista de todos os lotes. `tipo` observado: `'debitos'`, `'dividas'`, `'parcelamentos'`. Cuidado: o lote fecha quando `id == listaIds.last()`; se o último id aparecer repetido antes do fim, o lote fecha mais cedo, sem perder ids (provável).

#### `valores`

Importa `enumerador`. Guarda em memória as receitas por lançamento (`lancamentosStorage`) e a forma de pagamento principal (`formasPagtoStorage`).

| Exportado | O que faz |
|---|---|
| `receita(receita, dataBase, listagemReceitas)` | devolve `[vlLancamento, vlDescontoLancamento]` só se a receita for da **forma de pagamento principal** do lançamento: a de menor valor (lançado − desconto) entre as únicas não vencidas e os parcelamentos (linhas 53–63). Débito `CANCELADA` devolve zeros (linha 49) |
| `receitas(receitas, dataBase)` | filtra a lista, deixando só as receitas com `vlLancamento > 0` em `receita(...)` (linhas 26–35) |

Sem `listagemReceitas`, `fnLancamento` busca `debitos.receitas` com o critério `"debito.idLancamen = ..."` (linha 18): o nome do campo está truncado; provável que falhe ou não filtre. Os exemplos passam a lista.

#### `montarfiltros`

Monta texto de critério a partir dos parâmetros do relatório (cada parâmetro com `.valor`). Todas as funções devolvem `""` quando nada foi informado.

| Exportado | O que faz |
|---|---|
| `contribuinte(params)`, `imovel(params)`, `economico(params)`, `receitaDiversa(params)`, `transferenciaImovel(params)` | lê `params.<x>De`, `params.<x>Ate` e `params.id<X>`; gera `((<x>.codigo >= De and <x>.codigo <= Ate) or <x>.id in (...))` (linhas 1–143) |
| `generico(nomeFiltro, idParam, deParam, ateParam)` | o mesmo, com o campo informado: `nomeFiltro.codigo` e `nomeFiltro.id` (linhas 224–251). O mais usado (75 chamadas) |
| `data(nomeFiltro, dataParam, deParam, ateParam)` | intervalo `>= 'AAAA-MM-DD'` / `<=` e igualdade; formata `Date` em `yyyy-MM-dd` (linhas 146–185) |
| `inteiro(nomeFiltro, inteiroParam, deParam, ateParam)` | `nomeFiltro in (...)`. De/até são concatenados **sem operador** (linhas 190, 198); provável erro. Os exemplos só usam a lista (`inteiro("ano", parametros.ano, nulo, nulo)`) |
| `listaDeOpcoes(nomeFiltro, param)` | `nomeFiltro = '<param.selecionado.valor>'` (linhas 216–222) |
| `juntar(lista)` | junta os critérios não vazios com `and`, cada um entre parênteses (linhas 253–264) |

#### `formata_cpfcnpj`

| Exportado | O que faz |
|---|---|
| `retorno(campo)` | 14 dígitos → `00.000.000/0000-00`; senão → `000.000.000-00`. Com `Variavel.ocultarCPF == "SIM"` e 11 dígitos devolve `000.***.***-00` (linhas 1–21) |
| `retornoSimples(campo)` | sem máscara; com `ocultarCPF` devolve `000******00` (linhas 23–30) |

#### `utilitarios_v2`

| Exportado | O que faz |
|---|---|
| `camposAdicionaisImovel(idImovel)` | `imovel.camposAdicionais.busca(parametros: [idImovel:])` em mapa por título do campo (linhas 4–15) |
| `camposAdicionaisObra(idObra)` | o mesmo para `obra.camposAdicionais` (linhas 18–29) |
| `camposAdicionaisEconomico(idEconomico, data)` | `economico.camposAdicionais` com `dtBase <= data`, o mais recente de cada título, formatado por tipo (DATA, HORA, DATAHORA, CPF, CNPJ, NUMERICO, LISTA/MULTIPLA_SELECAO...); devolve lista de `[chave: "Título: valor"]` (linhas 48–122) |
| `formatacaoCpfCnpj(campo)` | mesma máscara de `formata_cpfcnpj.retorno`, sem ocultar (linhas 31–46) |
| `formatarTel(campo)` | `(DD)NNNNN-NNNN` (11 dígitos) ou `(DD)NNNN-NNNN` (linhas 126–142) |
| `formataInscricao(unidade, c1..c5)` | `c1.c2.c3.c4.c5.<unidade com 3 dígitos>` (linhas 145–163) |
| `parseBigDecimal(valor)` | texto sem ponto vira decimal com 2 casas (`"1234"` → `12.34`) (linhas 166–175) |

A linha 2 tem comentada a fonte `Dados.tributosRelease.v2` ("TEST").

#### `utilitario_cnd`

`possuiPendencia(idContribuinte, idReferente, tipoReferente, dataBase)`: `tipoReferente` `"IMOVEL"` ou `"ECONOMICO"`. Procura débito `ABERTO` não único, dívida `ABERTO`/`SUSPENSA` e parcela de parcelamento `ABERTO` do contribuinte naquele imóvel/econômico (linhas 15–24); devolve `true` se achar algum. `dataBase` não é usado. Usa `.size()` sobre `busca(..., primeiro: true)`, que conta os campos do registro e não os registros (provável); o resultado só vale como "achou / não achou".

### Utilidades próprias da Custom

#### `endereco_utils` (Custom)

Monta o endereço em uma linha (`Logradouro, Nº x - Bairro - Complemento, Município, UF, Quadra, Lote, Distr., Cond., Apt, Bloco, CEP: 00000-000`). Cada função recebe `(dados, id)` e devolve `""` se `dados` estiver vazio ou `id` for nulo ou `0` (comentário da linha 2). Sem município no registro, usa o da entidade (`buscaCidade`, linha 5: uma consulta a `bairros.entidade` a cada chamada).

| Exportado | Fonte esperada em `dados` |
|---|---|
| `imoveis` | `Dados.tributos.v2.imoveis` (linhas 12–33) |
| `contribuinteEndereco`, `contribuinteEndereco2` | `contribuintes.enderecos` / `contribuinte.enderecos`; o código das duas é igual (linhas 36–77) |
| `enderecoCorrespondencia` | `enderecoCorrespondencia` (município em `logradouro.municipio`) (linhas 80–101) |
| `economicos` | `economicos` (linhas 104–123) |
| `alvara` | `alvara` (lê `dados.economico.*`) (linhas 126–145) |
| `termoParcelamento` | `termoParcelamento` (lê `dados.contribuinte.endereco.*`) (linhas 148–167) |
| `procPessoasEnderecos` | `Dados.procuradoria.v1.pessoasEnderecos`: busca logradouro, tipo, bairro e município na Procuradoria por id (linhas 170–216) |

Em `procPessoasEnderecos`: o apartamento sai rotulado "Quadra:" (linha 211) e o distrito é buscado em `Dados.patrimonio.v1.distritos.busca(...)` **sem** `primeiro: true` (linha 207), devolvendo lista; provável que o nome do distrito não saia.

#### `utils` (Custom)

Importa `enumerador`. Usa `Dados.tributos.v2` e `Dados.procuradoria.v2`. Nos exemplos só aparecem `formatarCpfCnpj` (11), `formatarProcessoJudicial` (3) e `montarInscricaoImobiliaria` (2).

| Exportado | O que faz |
|---|---|
| `formatarCpfCnpj(cpfCnpj)` | máscara de CNPJ (14) ou CPF (11); outro tamanho devolve `""` (linhas 9–26) |
| `montarInscricaoImobiliaria(imovel)` | `campo1...campo5` de `imovel.inscricaoImobiliaria` separados por ponto (linhas 29–37) |
| `formatarProcessoJudicial(processo)` | 20 dígitos → `NNNNNNN-DD.AAAA.J.TR.OOOO` (linhas 40–51) |
| `calculaCustasEHonoraios(valor)` | custas = soma das movimentações de 1º de janeiro de 8 indexadores fixos (ids 36568–36576) + taxa judiciária de 4% limitada pelo indexador 36573 (mínimo em 01/01, máximo em 31/12); honorários = 10% (linhas 54–109). Ids fixos: válido só na base para a qual foi escrito (provável) |
| `retornaPessoaTrib(idPessoaProc)` | dívida da Procuradoria (`idUnico`) → dívida do Tributos (`codigoLong`) → `[id, codigo]` do contribuinte (linhas 111–125) |
| `ultimaMovimentacaoTipo(idExecucao)` | tipo da última movimentação da execução fiscal na Procuradoria (linhas 127–144) |
| `joinWithE(lista)` | `"a, b e c"` (linhas 147–158). Cuidado: `ret = list.unique().sort()` altera a própria lista |
| `pegarNumeroDocumento(nomeRegistro)` | **grava.** Numeração anual na tabela auxiliar **código 7** (`campo1` = nome, `campo2` = ano, `campo3` = último número): incrementa ou cria o registro do ano com 1 (linhas 171–193) |
| `atualizaNumeroDocumento(idRegistro, numeroAtual)` | **grava.** `campo3 = numeroAtual + 1` na tabela 7 (linhas 161–168) |
| `formatarTelefone(numero)` | `(DD) NNNN-NNNN` ou `(DD) NNNNN-NNNN` (linhas 196–212) |
| `pegarAcrescimos(lancamento, ids, database, nroParcela, receita)` | `DEBITO`, `DIVIDA_ATIVA` ou `PARCELAMENTO`: chama `acrescimos.<tipo>.calcula` e soma total, multa e juros da receita (ou da parcela) (linhas 215–252). Passa a data como `database`, minúsculo; o tema usa `dataBase` (ver `acrescimos`), provável que a data seja ignorada |
| `buscaCamposAdicionaisImoveis(agrupamento, criterio, idImovel, ano)` | campos adicionais do imóvel de um agrupamento, já formatados (linhas 254–283) |

#### `valida_data_limite` (Custom)

`validaData(dtVctoOriginal, dtVencimentoGuia, abreviaturaCredito, contribuinte, tipoCredito)`: lê a tabela auxiliar **"Parametrização de vencimento"** (`campo1` = crédito, `campo2` = data limite `AAAA-MM-DD`, `campo3int` = ano, `campo4` = tipo de crédito). Procura primeiro pela abreviatura do crédito e, se não achar, pelo tipo com `campo1` vazio (linhas 31, 61). Se o vencimento original for até a data limite e o vencimento da guia passar dela, **notifica o usuário e suspende** a emissão (linhas 51–53, 72–74). Usa o ano de hoje, não o do lançamento. Um usuário de suporte está isento pelo id fixo na linha 19. Não grava nada.

### SisObra (`montaxml*` e `assinar_xml`)

Geram os XML do SisObra Pref (Receita Federal) e mandam assinar. São usados só pelos scripts `tributos-execucao-sisobra` (versão 1.01 do leiaute) e `tributos-execucao-sisobra-2-0` (versão 1.03). Todos importam `assinar_xml` **dentro** da função.

| Componente | Exportado | Entrada | O que faz |
|---|---|---|---|
| `montaxmlalvara` | `montarXmlAlvara(dataBase, emailUsuario, codigoObras, user)` | competência e códigos de obra | obras de `obras.sisobras` na competência, alvarás de `documentos` (natureza `ALVARA_OBRA`, não cancelados), confere se já foi enviado (`loteEnvioSisobra.consultaDocumentoReceita`), lê responsáveis e áreas (`obra.responsaveisExecucao`, `obra.responsaveistecnicos`, `obras.sisobra.novo`) |
| `montaxmlalvara2` | `montarXmlAlvara(emailUsuario, alvarasIds, user)` | ids dos alvarás | o mesmo, partindo dos ids; gera também `erros-alvara.csv` |
| `montaxmlhabitese` / `2` | `montarXmlHabitese(...)` | idem | habite-se (`obra.habitese` na v1, `documentos` na v2) e o alvará da obra, que precisa já ter sido enviado |
| `montaxmlalteracao` / `2` | `montarXmlAlteracaoSituacao(...)` | idem | documentos cancelados/alterados (`documentos.cancelados` na v1) com o protocolo do envio anterior |
| `montaxmldsm` / `2` | `montarXmlDsm(dataBase, user)` | competência | declaração sem movimento (`<dsm><infDsm>`). A v1 suspende se já houver DSM com sucesso na competência (linhas 16–20); a v2 tem essa checagem comentada |
| `assinar_xml` | `montarAssinatura(nome, tag, uriTagName, zip, tipo, lote, user)` | arquivo e tag | `Assinador.assinar` com algoritmo `SHA1_INCLUSIVE`, assinante = `user`; ao terminar, chama o script `callback_assinatura` com o parâmetro `assinado` e notifica (linhas 4–31). `tipo` = `DSM` ou `LOTE` |

Comum aos `montaxml*` de alvará, habite-se e alteração: até **20 documentos por XML** (`idx == 20`), vários XML num `.zip`; acentos trocados por regex antes de escrever (ex.: `montaxmlalvara`, linhas 388–407); erros vão para um HTML (e CSV na v2), notificação ao usuário e **e-mail** com o HTML anexo para `emailUsuario`. O zip vai para `Resultado.arquivo` e para a assinatura com `tipo = 'LOTE'`. Nenhum grava na base; o envio à Receita é feito depois, pelo callback (provável: `exemplos/tributos/tributos-callback-assinatura-sisobra`).

Em `montaxmldsm`: `ultimoDiaMes = dataBase != 2 ? 31 : 28` (linha 10) compara a data com 2, então o fim da competência é sempre o dia 31 (provável erro; em meses de 30 dias a data é inválida ou rola para o mês seguinte).

### REGIN (`ruc_*_v4`)

Os 6 componentes leem o mesmo XML do REGIN (`Arquivo.ler(arquivo, 'xml', [encoding:])`, linha 2), cada um percorrendo o arquivo inteiro atrás das tags de um bloco, e devolvem uma lista de mapas. Todos exportam `registrar(arquivoParam, Fonte_Tributos, buscaTabAnexo, codigoTabAnexo, buscaAnexo, encodingArquivo)`. **Não gravam**: o script `tributos-regin-arquivo-xml` é quem usa as listas.

| Componente | Bloco / prefixo das tags | Consultas |
|---|---|---|
| `ruc_general_v4` | `RGE_*` (protocolo, RUC, tipo de registro, porte, motivo de baixa) | `municipios`; anexos 257, 153, 2000 |
| `ruc_actv_econ_v4` | `RUC_ACTV_ECON` / `RAE_*` (CNAE, principal, percentual) | `cnaes` (descrição do CNAE) |
| `ruc_comp_v4` | `RCO_*` (constituição, registro mercantil, natureza jurídica, capital) | `naturezasJuridicas`, `paises`, `municipios`; anexo 151 |
| `ruc_estab_v4` | `RES_*` (estabelecimento, área, uso) | `municipios`; anexos 155, 152, 156 |
| `ruc_relat_prof_v4` | `RUC_RELAT_PROF` / `RRP_*` (sócios e responsáveis, CPF/CNPJ, tipo de relação) | anexo 24 |
| `ruc_prof_v4` | `RPR_*` (documento e dados complementares dos profissionais) | `municipios`, `paises`; anexo 151 |

`buscaAnexo(codigoItem, codigoAnexo)` é definida no script chamador: lê a tabela auxiliar "Tabela de anexos - Regin" (`campo1` = item, `campo3` = anexo, devolve `campo2`). Se a tabela não existir, o script importa `anexos_regin_v4` e a cria (`tributos-regin-arquivo-xml`, linhas 14–18).

### PIX do Banco do Brasil (`pixbb`, `pixbb_v_2`)

Exportam `qrCode(conteudo)`. **Ao importar**, já executam `importar 'configpixbb'` / `'configpixbb_v_2'` e `.autorizar()` para pegar as credenciais (linhas 1–2), componente que não está na Custom. `qrCode` pega um token OAuth (`grant_type=client_credentials`, escopo `pix.arrecadacao-requisicao`) e faz POST em `pix-bb/v1/arrecadacao-qrcodes` com o `gw-dev-app-key`. Devolve `[qrCode, linkQrCode, situacao, dataHoraSolicitacao, codigoSolicitacao, versaoSolicitacao]`.

Diferenças: a v1 recebe `authorization` pronto da configuração; a v2 monta o Basic com `clientId:clientSecret` (linhas 4–5). Na falha do POST, a v2 devolve `null` (linhas 13–14, 47–54); a v1 não testa o sucesso e devolve o JSON de erro do banco como se fosse o QR Code (linhas 41–43), com os campos vazios (provável). As fontes que usam importam o `configpixbb*` antes, por conta própria (ex.: `tributos-carne-febraban-pix-2-0`, linhas 255–256).

### Integração contábil

#### `cancela_lancamento`

`enviar(idIntegracao, motivo)`: lê a integração (`tributos.v2.integracoesContabeis`) e as receitas dela (`integracoesContabeisReceitas`) e, para cada receita, **cria** em `Dados.arrecadacao.v1.integrarDados` (parâmetro `idIntegracao`) o registro `[idIntegracaoOrigem, data, valor: valorTributo, motivo]` (linhas 1–31). Usado pelos 4 scripts de incentivos, isenções, imunidades e remissões.

#### `integracaocontabil.utils`

| Exportado | O que faz |
|---|---|
| `enviarParaContabilidade(idIntegracao, tributacaoArrecadacao)` | busca a autenticação em `integracoescontabeis.autenticacao` e faz POST na API de arrecadações da contabilidade (`/anulacoes` quando há `idIntegracaoOrigem`). Sucesso → `salvarDadosIntegrados`; erro → `salvarHistoricoInconsistencia` (linhas 79–108) |
| `salvarDadosIntegrados(idIntegracao, json)` | **grava** `integracoescontabeis.dadosintegrados.cria` com o protocolo da execução (linhas 22–34) |
| `salvarHistoricoInconsistencia(idIntegracao, json, msg)` | **grava** `integracoescontabeis.historico.cria` com situação `INCONSISTENTE` (linhas 7–17) |
| `montarValorPorContribuinte(pagamentos, closureSoma)`, `montarValorPorItem(pagamento, valor)` | `[nome, tipoPessoa, numeroDocumento, valor]`; suspende se o contribuinte não tiver CPF/CNPJ (linhas 39–74) |

No `tratar` de `salvarDadosIntegrados`, `salvarHistoricoInconsistencia` é chamada com 2 argumentos em vez de 3 (linha 32); provável erro ao registrar a falha.

#### `integracaocontabil.desktop.utils`

Gera as linhas do arquivo da integração contábil desktop (SAPO). Não grava. **Ao importar**, lê a tabela auxiliar "Configuração contábil desktop" e guarda o `campo1` do último registro em `receitaDeducao` (linhas 8–13). O comentário da linha 2 diz que o identificador deveria ser `integracaocontabil.desktop.receita.deducoes.utils`, mas o importado é `integracaocontabil.desktop.utils`.

| Exportado | O que faz |
|---|---|
| `montarDadosArrecadacaoEstorno(descConvenio, enviarContribuintes, idIntegracaoContabil, entidade, exercicio, dataMovimentacao, codigoTabelaCreditos, codigoTabelaReceitas, isEstorno, hashOriginal, listaContrib)` | para cada receita paga, busca a conta contábil na tabela de créditos (`campo4` crédito, `campo9` convênio, `campo6` entidade) e a rubrica na tabela de receitas (`campo1` exercício, `campo8` descrição, `campo5` tipo); suspende se faltar. Monta as linhas `D` (e `E` no estorno, que exige o retorno do SAPO na tabela "Retorno Arrecadações SAPO") e devolve `[segmentoC, segmentoD, receitas, valorLote]` (linhas 170–472). Com `receitaDeducao == 'Sim'`, o valor do lote soma diferenças, descontos e benefícios fiscais (linhas 199–203) |
| `completarComZero(valor, tamanho, caracter = '0')` | completa à esquerda (linhas 15–17) |

### Serviços com efeito externo

#### `postsl` e `pathsl` (Service Layer do Tributos)

Os dois exportam `registrar(token, json, servico)`: enviam `json` para `<service-layer-tributos>/api/<servico>` com o token no `Authorization` e depois consultam `GET <servico>/<idLote>` a cada 5 s até `statusLote == 'PROCESSADO'`.
- `postsl` faz **POST** (cria) e devolve a lista `[idIntegracao, idGerado]` ou `[erro, mensagem]` por item (linhas 1–54).
- `pathsl` faz **PATCH** (altera) e só **imprime** o resultado da consulta; devolve o valor de `imprimir` (provável `null`) (linhas 52–54). Quem precisa do retorno deve usar `postsl` ou ler o log.

O laço de consulta não tem limite de tentativas: se o lote nunca for processado, o script fica esperando (provável).

#### `executa_servico` (REDESIM / Empreendedor Digital)

`retornaRegistro(servicoApi, maximoRegistros, versaoApi, identificador)`: lê a tabela auxiliar "Configurações REDESIM (Empreendedor Digital)" (`campo1` URL, `campo2`/`campo3` credenciais, `campo8` usuários a notificar, `campo9` quantidade de empresas). Se a tabela não existir, executa `Scripts.configuracao_redesim_ed` e suspende (linhas 9–12). Faz POST em `<url><servicoApi>` para `recuperaEstabelecimentos`, `informaRecebimento` ou `recuperaEstabelecimentoPorIdentificador` e devolve `[registro: json, usuariosNotificar]`. `informaRecebimento` avisa a REDESIM que o registro foi lido (efeito externo).

#### `executa_nexxera`

`retornaRegistro(servicoApi, anoExercicio, arquivo)`: chave da API na tabela auxiliar "Configurações Nexxera" (`campo1`); sem a tabela, executa `Scripts.configuracao_nexxera` e suspende (linhas 10–13). `buscaBaixa` lista os arquivos do ano (GET); `leArquivo` pede o download (POST) e devolve o conteúdo; `recuperaArquivo` faz PUT em `files/unread` (marca o arquivo como não lido de novo) e devolve lista vazia.

#### `situacao_declaracao` (Livro Eletrônico)

`situacaoDeclaracao(sistemaId, database, entidade, token, cpfCnpj)`: POST de consulta no serviço de CND do Livro Eletrônico com autenticação Basic montada dos quatro primeiros argumentos (linha 9). Situação 0/1/2 → `SEM_PENDENCIAS_DECLARACOES`, `COM_PENDENCIAS_DECLARACOES`, `ECONÔMICO_SUSPENSO`. Qualquer outra resposta: **notifica e suspende** (linhas 28–33). As credenciais vêm da tabela criada por `configuracaointegracao_fly`.

#### `configuracaointegracao_fly`

`registrar(Fonte_Tributos)`: **cria** a tabela auxiliar "Configuração Integração sistemas Fly" com os campos Database, Código Entidade, Token de Integração, "Considera Econômico Suspenso Irregular?" e "Possui integração com Livro Eletrônico?" (linhas 1–51). Não confere se ela já existe; quem chama é que deve conferir.

#### `bombeiros_funcoes` (CBM)

| Exportado | O que faz |
|---|---|
| `getToken(urlBase, urlAuth, bodyAuth)` | POST de autenticação na API do CBM; devolve `access_token` ou `null` (linhas 56–73) |
| `buscarBoletos(urlBase, urlBoletosPagos, bodyPeriodo, token)` | POST que traz os boletos pagos no período, em mapas com datas, valores, beneficiário e pagador (linhas 91–142) |
| `getCreditoTributario()` | ids do crédito, da receita e do crédito-receita do crédito tributário de descrição fixa `'Integracao Bombeiros TCE'` (linhas 76–88) |
| `atualizarPeriodo(dataInicial, dataFinal)` | quebra o intervalo `AAAA-MM-DD` em semanas de 7 dias (linhas 145–191) |
| `getFirstAndLastDayOfMonth(ano, mes)` | `["AAAA-MM-01", "AAAA-MM-<último>"]` (linhas 194–207) |

Qualquer resposta diferente de 200 suspende o script (linhas 36–38).

#### `portalgestor.tabela` (Portal do Gestor)

Controla a tabela auxiliar **"Integração com Portal do Gestor"** (campos `service`, `exercicio`, `idLote`, `protocoloExecucao`, `dhExecucao`, `idGerado`). As chamadas HTTP usam `.chaveIntegracao(Variavel.INTEGRACAO_PORTAL)` e a URL de produção (a de teste está declarada na linha 4, sem uso).

| Exportado | O que faz |
|---|---|
| `buscarTabela()` | devolve a tabela; se não existir, **cria**; suspende se faltar algum campo (linhas 7–86) |
| `buscarRegistro(codigoTabela, servico, exercicio)` | registro do serviço e exercício (linhas 88–103) |
| `criarRegistro(codigoTabela, servico, exercicio, idLote, protocolo, idGerado = 0)` | **cria** registro (linhas 105–122) |
| `atualizarRegistro(original, idGerado)` | **altera** registro (linhas 124–138) |
| `validarDados(exercicio, codTabela)` | **exclui** registros sem `idLote`; consulta no Portal o lote dos registros sem `idGerado` (até 20 tentativas de 20 s) e grava o `idGerado`; para cada serviço com mais de um registro no ano, mantém o mais recente e **exclui os outros no Portal (DELETE) e na tabela** (linhas 184–315) |

Serviços tratados em `validarDados` (linha 186): `powernumbers`, `empresasalvara`, `empresasiptu`, `empresasiss`, `empresasoutros`, `dividaprotestadanaoprotestada`, `dividavaloracumulado`, `tributospendentespagamento`, `maioresvaloresdivida`, `maioresvaloresprotestados`.

## Imports que não são componentes extraídos

| Nome no `importar` | Situação | Onde |
|---|---|---|
| `parametros_emissao_ti`, `motivos_emissao_ti`, `leiaute_simples_nacional` | código protegido pela Betha (erro 422), não extraídos | `tributos-verifica-cnpj-irregulares-comunicado-cgsn-se-no-5-2026-topar` (linhas 24, 26, 27) |
| `integracaocontabil.busca_id_origem` | código protegido (422) | `tributos-integracao-contabil-cancelamentos-de-debitos-lancados` (linha 3) |
| `integracaocontabil.entidades` | não está na lista de componentes do Tributos na Custom (provável: de outro sistema ou removido) | `tributos-integracao-contabil-lancamentos-de-debitos` (15), `tributos-integracao-contabil-arrecadacao-estorno` (28), `tributos-integracao-contabil-lancamento-da-divida-ativa` (39), `tributos-ajusta-divergencia-...-por-lote` (37), `-por-periodo` (44) |
| `configpixbb`, `configpixbb_v_2` | não encontrados na lista (idem). Importados por `pixbb`/`pixbb_v_2` e pelas fontes PIX | `tributos-carne-febraban-pix` (262) e 9 fontes PIX (ver `pixbb_v_2`) |
| `busca_receitas_simples` | não está na lista de componentes; provável: é o script `tributos-cria-configuracao-de-receitas-para-o-simples-nacional-inscobra-e-baixa` (exporta `existeTabela`, que **cria** a tabela auxiliar, e `abreviaturaReceita`, que **envia notificação** se faltar configuração). Trate como "grava" (`licoes/2026-12-10-daf607-cpf-cnpj-alfanumerico.md`) | `tributos-baixa-do-simples-nacional` (11), `tributos-inscobra-dividas-do-simples-nacional` (23) |
| `cobranca_filtros` | não encontrado | `tributos-cobranca-registrada` (18) |
| `envio_service_layer` | não encontrado; o `importar` está **comentado** | `unificacao-rj` (linha 33) |
| `anexos_regin_v4` | componente que cria a tabela "Tabela de anexos - Regin"; a tabela de dados não foi guardada | `tributos-regin-arquivo-xml` (linha 17) |
| `Scripts.utilitarios_contabil_cloud.importar()` | componente não extraído (forma `Scripts.x.importar()`) | `auditoria-tce-rj-abril-2026-item-14` e `-rj`, `conciliacao-da-arrecadacao-tributos-x-contabil` (40), `relatorio-de-arrecadacao-classificada-por-rubrica` (61), `tributos-relatorio-contabil-da-divida-ativa`, `tributos-relatorio-de-conferencia-contabil` |
| `Scripts.utilitarios.extensoes`, `Scripts.buscacontribuinte`, `Scripts.buscaidseconomicos`, `Scripts.buscaloteamento` | não extraídos | `extrato-do-contribuinte-sintetico` (linhas 3–6) |
| `Scripts.removedor` | não extraído | `registro-guias-fly-bb-pix-v2` (linha 5) |

Scripts executados (não importados) pelos componentes: `Scripts.configuracao_nexxera` (`executa_nexxera`), `Scripts.configuracao_redesim_ed` (`executa_servico`) e o callback `callback_assinatura` (`assinar_xml`).

Componentes que importam outros: `utils`, `valores` e `integracaocontabil.desktop.utils` importam `enumerador`; os 8 `montaxml*` importam `assinar_xml`; `pixbb` e `pixbb_v_2` importam `configpixbb` e `configpixbb_v_2`.
