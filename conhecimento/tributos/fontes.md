# Fontes de dados: Tributos (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py tributos`. Gere de novo depois de cada `extrair-base`. Ele mostra poucos campos, porque a maioria das buscas do Tributos **não passa `campos:`** (só 134 dos 390 arquivos usam `campos:`) e porque o tema costuma vir de uma variável (`FONTE_TRIBUTOS = Dados.tributos.v2`, depois `FONTE_TRIBUTOS.dividas.busca(...)`). As tabelas abaixo trazem os filtros e os campos lidos no código.
- Este arquivo guarda o que foi **observado nos exemplos** e explicado lendo o código. **Nada aqui foi confirmado numa demanda ainda.** Quando uma demanda confirmar um campo, a skill `registrar-aprendizado` marca "confirmado" e cita a demanda. O que é dedução diz "provável".
- Sistema 58 no Studio (`/sistemas/58/` no `origem_url` das fichas).
- Base: 390 exemplos de `exemplos/tributos/` (extraídos em 2026-12-02): 172 relatórios (`ficha.md` + `fonte.groovy`), 180 scripts (`script.groovy`) e 38 componentes (`componente.groovy`). Da Betha: 87 relatórios, 114 scripts, 35 componentes. Próprios da Custom: 85 relatórios, 66 scripts, 3 componentes (`componente-endereco-utils`, `componente-utils`, `componente-valida-data-limite`). 31 artefatos ficaram de fora (teste no nome, origem "Padrão"/`DINAMICA_V1`, código protegido, fonte inacessível): ver `exemplos/_controle/tributos.yml`.

## Ativos usados

Contagem por `grep` nos 390 `*.groovy` (comentários incluídos). "Usos" = ocorrências de `Dados.<ativo>.<versão>`, inclusive declarações de variável. "Exemplos" = em quantos aparece; R/S/C = relatórios/scripts/componentes.

| Ativo | Usos | Exemplos (R/S/C) | Observação |
|---|---|---|---|
| `Dados.tributos.v2` | 1049 | 333 (171/140/22) | o ativo do sistema: cadastros (contribuinte, imóvel, econômico), lançamentos (débitos), dívida ativa, parcelamentos, guias, pagamentos, tabelas auxiliares. Quase sempre guardado numa variável (`FONTE_TRIBUTOS`, `FonteTributos`, `fonteTrib`, `fntTrib`) |
| `Dados.dinamico.v2` | 173 | 173 (172/1/0) | todos os relatórios (`Dados.dinamico.v2.novo(esquema)`) e o script `saneamento-economico` |
| `Dados.cidadaoweb.v1` | 149 | 31 (0/31/0) | só nos scripts de integração com o Cidadão Web (`tributos-NN-cw-*`, `tributos-envio-manual-de-*-ao-cw`): configuração, controle e espelhos `*Cw` |
| `Dados.procuradoria.v2` | 65 | 22 (9/12/1) | dívida e execução fiscal na Procuradoria. **O método é `buscar`, não `busca`** (ver "Procuradoria") |
| `Dados.suite.licenciamento.v1` | 37 | 35 (8/27/0) | dados da entidade logada (`entidades.busca(criterio: "id = $contextoExecucao.idEntidade")`) |
| `Dados.arrecadacao.v1` | 23 | 18 (3/14/1) | `baixaAutomaticaPagamentos` (grava as linhas da baixa bancária), `integrarDados` (grava a integração contábil), `registrosTabelasAuxiliares`, `economicosMovimentacoes` |
| `Dados.contabilidade.v1` | 21 | 11 (7/4/0) | receitas e naturezas do Contábil para conciliação e demonstrativos (`receitasTributacaoExercicio`, `nivelNaturezaReceita`, `parametrosOrcamentarios`, `contribuintesReceitasArrecadacoes`) |
| `Dados.procuradoria.v1` | 14 | 8 (3/4/1) | endereços da pessoa na Procuradoria (`componente-endereco-utils`), `dividas`, `dividasReceitas`, `documentosDividaScript` |
| `Dados.tributosServices.v1` | 5 | 5 (0/5/0) | `baixasAutomaticas.cria` (cabeçalho da baixa), `divida.movtoSpc` (SPC), `cbm.processa`, `integracoescontabeis.historico.cria`. Todos gravam |
| `Dados.tributosRelease.v2` | 4 | 4 (3/0/1) | canal de teste: 3 aparecem só em comentário `// TEST` ao lado de `Dados.tributos.v2; // PROD` (`componente-utilitarios-v2`, linhas 1–2); o único uso real é `extrato-do-contribuinte-rj`, linha 221 (`guiaUnificada.composicao`). Provável sobra de teste: não use |
| `Dados.suite.autorizacoes.v1` | 3 | 3 (3/0/0) | usuários, grupos e permissões (`relatorio-de-permissoes-tributos`, linha 23); também em `tributos-historico-dos-imoveis` (linha 33) e na cópia `historico-de-alteracao-no-imovel` |
| `Dados.arrecadacao2.v1` | 3 | 3 | `dividasMovtos` (`auditoria-tce-cancelamento-de-creditos-2020-2023`, linha 28), `imoveisInfoComplementaresOpcoes`; `conveniosMensagens` só em comentário |
| `Dados.empresas.v1` | 3 | 3 (0/3/0) | `gerenciador.cria` do REGIN/REDESIM (grava) |
| `Dados.pessoal.v2`, `Dados.patrimonio.v1`, `Dados.compras.v1` | 1 cada | 1 cada | bancos (`tributos-32-cw-guias-emissoes`), distritos (`componente-endereco-utils`, linha 207), entidade (`pmi-alvara-de-licenca-provisorio`, linha 70) |

Componentes importados: ver `componentes.md`.

## Temas de `Dados.tributos.v2` mais usados

Contagem com um script Python (`python -I`) que tira comentários e soma o acesso direto (`Dados.tributos.v2.dividas`) e o acesso pela variável (`FONTE_TRIBUTOS.dividas`). Sub-temas (`debitos.receitas`, `pagamentos.detalhes`) contam no tema-pai.

| Tema | Exemplos | Para que serve |
|---|---|---|
| `imoveis` | 80 | cadastro imobiliário (inscrição, endereço, responsável, campos adicionais); sub-temas `movimentacoes`, `historico` |
| `dividas` | 68 | dívida ativa (uma linha por dívida inscrita); sub-temas `receitas`, `movimentacoes`, `debitosInscritos`, `saldoDividasAgrupadas` |
| `contribuintes` | 62 | cadastro de pessoas (física/jurídica) |
| `parcelamentos` | 61 | parcelamentos (acordos) com `parcelas`, `composicoes` (`.agrupadas`), `receitas`, `taxas` |
| `pagamentos` | 54 | pagamentos (baixas); o detalhe por receita está em `pagamentos.detalhes` |
| `debitos` | 53 | lançamentos do exercício (uma linha por parcela de um lançamento); sub-tema `receitas` |
| `tabelaAuxiliar` (`registros`) e `tabelasAuxiliares` | 53 e 40 | tabelas genéricas do cliente, usadas como **armazém de configuração** (ver "Tabelas auxiliares") |
| `economicos` | 47 | cadastro econômico (empresas, autônomos); sub-temas `atividades`, `historico`, `movimentacoes` |
| `contribuinte` (singular) | 38 | só sub-temas por pessoa: `contribuinte.enderecos`, `contribuinte.telefones`, `contribuinte.camposAdicionais` |
| `creditosTributarios` | 29 | cadastro dos créditos (IPTU, ISS, taxas); `creditosTributarios.receitas` liga crédito × receita |
| `acrescimos` | 24 | **cálculo** de correção, juros e multa: `acrescimos.debitos/dividas/parcelamentos.calcula(...)` (ver "Acréscimos") |
| `emissaoGuias` | 24 | as guias de uma emissão, pelo protocolo (base de todo carnê e guia) |
| `transferenciasImoveis` | 23 | ITBI (transferência de imóvel), com `itens`, `compra`, `venda` |
| `imovel`, `economico`, `obra` (singular) | 22, 17, 5 | campos adicionais e dados auxiliares por id: `imovel.camposAdicionais`, `economico.camposAdicionais`, `obra.camposAdicionais` |
| `convenios` | 22 | convênios bancários (banco, agência, conta, carteira) |
| `enderecoCorrespondencia` | 21 | endereço de entrega do carnê, por cadastro |
| `obras` | 17 | obras (alvará de obra, habite-se, SisObra) |
| `receitasDiversas`, `notasAvulsas` | 15 cada | lançamentos de receita diversa e nota fiscal avulsa |
| `numerosBaixa`, `guiasEmitidas` | 12, 10 | o "nosso número" / número de baixa de cada guia emitida |
| `integracoesContabeis` (e `integracoescontabeis`, `integracoesContabeisReceitas`, `integracoesContabeisDetalhamentos`) | 12 + 10 + 11 + 8 | lotes da integração contábil |
| `documentos` | 12 | documentos emitidos (alvarás, certidões): `nroDocumento`, `anoDocumento`, `dtEmissao`, `dtValidade`, `cancelado` |
| `municipios`, `bairros`, `logradouros` | 12, 10, 9 | tabelas de endereço |
| `configuracoes` | 8 | `configuracoes.acrescimos`, `configuracoes.integracoescontabeis` |
| `manutencoesCalculos` | 7 | isenções, imunidades, cancelamentos e outros benefícios (requerimentos) |
| `guiaUnificada` | 7 | guia que junta várias parcelas (`composicao`) |
| Outros (1 a 6 exemplos) | — | `lancamentos`, `receitas`, `plantaValores`, `camposAdicionais`, `alvara`, `habitese`, `certidaoNegativa`, `termoParcelamento`, `notaAvulsa`, `notificacoes(.debitos/.dividas)`, `notificacoesDividas`, `notificacoesDebitos`, `simulacaoParcelamento`, `contribuicoesMelhorias`, `indexadores(.movimentacoes)`, `calculosTributarios`, `errosCalculosTributarios`, `configGeracaoParcelas`, `beneficiosFiscais`, `maioresDevedores`, `simplesnacional(.eventos/.inscobra/.periodos/.pgdas)`, `competencias`, `loteEnvioSisobra`, `cobrancaCompartilhada`, `baixasAutomaticasHomologadasEstornadas`, `baixaAutomaticaNaoHomologadas`, `unidadesGestorasCreditos`, `encerramentoMensal`, `TransparenciaTributosArrecadacoes`, `IncentivoFiscalTransparencia`, `secoes`, `distritos`, `contadores`, `cartorios`, `agrupamentos`, `movimentacoesMEI`, `atividadesEconomicas`, `informacoesBaixa`, `manutencao`, `manutencaoDeSaldos`, `simam` |

## O modelo de dados do Tributos

### Contribuinte, referente e cadastros

- **Contribuinte** (`contribuintes`) é a pessoa. Os lançamentos e as dívidas apontam para ele por `idContribuinte` (débitos) ou `contribuinte.id` (dívidas, parcelamentos). Campos vistos: `id`, `codigo` (o código mostrado ao usuário), `nome`, `cpfCnpj`, `situacao` (`'ATIVADO'`: `tributos-baixa-do-simples-nacional`, linha 185), `tipoPessoa` (enum; `.valor == 'FISICA'`: `guia-de-itbi-pix-rj`, linha 543), `enderecoFormatado`, `createdIn`, `pessoaJuridica.naturezaJuridica.descricao` (`listagem-de-contribuintes`; `auditoria-tce-isencao-imunidade-de-itbi-2019-2020`).
- Endereço e telefone da pessoa **não vêm em `contribuintes`**: busque no sub-tema com o id em `parametros`, não no critério: `contribuinte.enderecos.busca(parametros: [idContribuinte: id], criterio: "principal = 'SIM'", primeiro: true)` (`detalhamento-de-parcelamento`, linha 101; 9 exemplos) e `contribuinte.telefones.busca(parametros: [idContribuinte: id], criterio: "principal = 'SIM'", primeiro: true)` (`tributos-notificacao-de-debitos`, linha 400). O endereço já vem montado em `enderecoFormatado` (visto em 2026-12-10-porto-real-maiores-devedores).
- **Referente** é o cadastro a que o lançamento se refere. O tipo aparece como `tipoCadastro` no débito (`IMOVEIS`, `ECONOMICOS`, `TRANSFERENCIA_IMOVEIS`, `PARCELAMENTO`...: `tributos-carne-febraban`, linhas 136, 160, 188–213) e como `referente.tipo` na dívida. Cada tipo tem o seu id na linha: `idImovel`, `idEconomico`, `idTransferenciaImoveis`, `idReceitaDiversa`, `idNotaAvulsa`, `idContribuicaoMelhoria` (débito) / `idContribuicao`, `idObra`. O código mostrado é `referente.identificador` (débito) ou `referente.codigo` (dívida); a descrição, `referente.descricao`.
- O filtro "por referente" dos extratos troca o código digitado pelo id do cadastro antes de filtrar (`tributos-extrato-do-contribuinte`, linhas 135–184): imóvel e econômico por `codigo = N`; nota avulsa por `codigo = 'N'` (texto); ITBI por `codigoPorAno = 'N'`; contribuição de melhoria e receita diversa por `codigo = N`.

### Imóveis (`imoveis`, `imovel`)

| Uso | Como aparece | Visto em |
|---|---|---|
| Filtros | `id = X`, `codigo = N` / `codigo in (...)`, `quadra in (...)`, `lote in (...)`, `complemento in (...)`, `bairro.id in (...)`, `responsavel.id`, `corresponsavel.id` | `tributos-listagem-de-imoveis` (linhas 80–121), `listagem-de-contribuintes-planilhada` |
| Campos | `inscricaoImobiliariaFormatada`, `quadra`, `lote`, `loteamento(id, nome)`, `condominio(id, nome)`, `bloco`, `apartamento`, `matricula`, `tipoImovel`, `situacao`, `responsavel(id, nome, cpfCnpj)`, `corresponsavel(id, nome, cpfCnpj)`, `logradouro(codigo, nome, tipoLogradouroDescricao)`, `bairro.nome`, `distrito.nome`, `localidade.municipio(nome, uf)`, `numero`, `cep`, `face.abreviatura`, `secao` | `tributos-carne-febraban` (linhas 188–197), `tributos-relacao-de-imoveis-por-loteamento`, `guia-receita-diversa-rj` |
| Movimentação | `imoveis.movimentacoes.busca(criterio: "...", ordenacao: "dhMovimentacao desc", campos: "idImovel, dhMovimentacao", parametros: [limit: 1])` | `tributos-listagem-de-imoveis`, linha 262 |
| Histórico de alteração | campos `anterior`, `atual`, `campo`, `dhAlteracao`, `usuario` | `tributos-historico-dos-imoveis`, `historico-de-alteracao-no-imovel` (código idêntico) |
| Campos adicionais (BCI) | `imovel.camposAdicionais.busca(criterio: ..., parametros: [idImovel: id, ano: ano])`; cada linha tem `campoAdicional.titulo`, `texto`, `vlCampo`, `areaTexto`, `opcoes`, `dhCampo`. O componente `utilitarios_v2` monta um mapa `titulo → linha` (`componente-utilitarios-v2`, linhas 4–15) | `tributos-grafica` (linha 33), `componente-utils` (linha 257) |
| Planta de valores | `plantaValores`: `ano`, `bairro(codigo, nome)`, `logradouro(codigo, nome, tipoLogradouroDescricao)`, `secao.nroSecao`, `vlMetroQuadrado` | `planta-de-valores-logradouros` |

- Os relatórios por condomínio e por loteamento recebem **o título do campo adicional como parâmetro** (`pCampoTipoUso`, `pCampoFracao`, `pCampoAreaConstruida`...) e leem `vlCampo`/`texto` do campo com esse título (`tributos-relacao-de-imoveis-por-condominio`, `tributos-relacao-de-imoveis-por-loteamento`). Provável: os campos do BCI variam por município, por isso vêm do usuário.

### Econômicos (`economicos`, `economico`)

- Filtros vistos: `id = X`, `codigo = N`, `contribuinte.id = X`, `contribuinte.id = X and principal = 'SIM'` (`tributos-baixa-do-simples-nacional`, linha 206). Campos: `codigo`, `idEconomico`, `nome`, `descricao`, `situacao`, `tipoMovimentacao`, `dhMovimentacao`, `nroProcesso`, `atividade(codigoCnae, descricao)`, `contribuinte(nome, cpfCnpj)` (`fontes-observadas.md`).
- Endereço do estabelecimento na própria linha do `economicos`: `enderecoFormatado`, `logradouro(...)`, `numero`, `complemento`, `bairro`, `cep`, `municipio(nome, uf, codigoIBGE)` (visto em 2026-12-14-porto-real-empresas-sem-nfse-municipio; lição `licoes/2026-12-14-municipio-do-economico.md`).
- Atividades: `economicos.atividades.busca(criterio: "idEconomico in (...)")` (5 exemplos; `tributos-extrato-do-contribuinte`, linha 336) e `economico.atividades` na certidão (`tributos-certidao-negativa-de-debitos`, linha 169); `principal`, `atividade(codigoCnae, descricao)`, `servico(itemLista, descricao)`.
- Campos adicionais por data: `economico.camposAdicionais.busca(criterio: "dtBase <= ...", parametros: [idEconomico: id, ano: ano], ordenacao: "dtBase desc")` (`componente-utilitarios-v2`, linha 52; `tributos-grafica-economicos`, linha 23).
- Baixados por data de abertura: `Dados.arrecadacao.v1.economicosMovimentacoes` (`tributos-relacao-de-economicos-baixados-por-data-de-abertura`, linha 7).

### Créditos tributários e receitas

- **Crédito tributário** (`creditosTributarios`) é o tributo (IPTU, ISS, taxa de licença...). **Receita** é cada parcela de valor dentro do crédito (tributo, taxa de lixo, expediente). A ligação é `creditosTributarios.receitas`: `receita(id, abreviatura, descricao)` + `creditoTributario(id, abreviatura, descricao)`. Exemplos buscam todas as ligações de uma vez (`creditosTributarios.receitas.busca()` sem critério: `saldo-da-divida-por-credito-tributario`, linha 46) ou filtram por abreviatura (`"creditoTributario.abreviatura = 'DAS' and receita.abreviatura = 'ISS-F'"`: `tributos-pgdas-simples-nacional`, linha 11).
- Nos débitos o crédito vem como `idCredito`, `descricaoCredito`, `abreviaturaCredito`; nas dívidas, como `creditoTributario(id, abreviatura, descricao)`.

### Lançamentos: `debitos` e `debitos.receitas`

- Uma linha de `debitos` = **uma parcela** de um lançamento (`idLancamento` agrupa as parcelas e a cota única). Filtros vistos: `idContribuinte`, `idImovel`, `idEconomico`, `idTransferenciaImoveis`, `idCredito`, `ano`, `situacao`, `unica = 'SIM'|'NAO'`, `dtVencimento < 'yyyy-MM-dd'`, `idLancamento`, `porDiferenca`, `apenasUmaForma = true`, `dhLancamento like '%yyyy-MM%'`, `imovel.endereco.bairro.id` (`acompanhamento-de-lancamentos-em-imoveis`, linha 72; `analise-de-lancamentos-do-ano`, linha 50; `tributos-envio-portal-do-gestor`, linha 231; `controle-de-lancamentos-por-bairro-rj`, linha 147).
- Campos lidos na linha: `id`, `idLancamento`, `idContribuinte`, `ano`, `nroParcela`, `dtVencimento`, `dtQuitacao`, `unica` (enum SIM/NAO), `situacao` (enum), `idConfigParcelamento` + `descricaoParcelamento` (a "forma de pagamento": única ou N parcelas), `qtdParcelas`, `siglaIndexador` (moeda), `complementar`, `tipoCadastro`, `referente(identificador, descricao, tipo)`, `vlLancado`, `vlDesconto`, `vlBeneficio`, `descricaoTipoServico`, `comentarioReceitaDiversa`, `contribuinte(id, codigo, nome, cpfCnpj, tipoPessoa)` (`tributos-relatorio-de-parcelas-lancadas`, linhas 69–119; `tributos-carne-febraban`, linhas 125–148).
- **O valor por receita** está em `debitos.receitas`: cada linha tem `vlLancado`, `vlDesconto`, `vlBeneficio`, `descricao` e o débito em `debito(...)`. O critério usa o prefixo `debito.` (`"debito.idContribuinte in (...) and debito.situacao in (...) and debito.tipoCadastro = '...'"`: `tributos-relatorio-de-parcelas-lancadas`, linhas 53–71). 8 exemplos.
- Situações de débito vistas no critério: `ABERTO`, `PAGA`, `INSCRITA`, `PARCELADA`, `PAGA_PARCELAMENTO`, `ELIMINADA`, `CANCELADA`, `SIMULADA`, `ISENTA`, `SUSPENSA`, `PRESCRITA`, `REMIDA`, `ABAIXO_LIMITE`, `ENGLOBADA`, `INSCRITA_ENGLOBADA` (`acompanhamento-de-lancamentos-por-ano`, linha 40; `resumo-de-lancamentos-por-receita`, linha 23).
- "Valor do lançamento" sem somar todas as formas de pagamento: o componente `valores` escolhe a forma principal (a única não vencida ou o parcelado de menor total) e devolve `vlLancamento`/`vlDescontoLancamento` só para ela (`componente-valores`, linhas 42–79). Somar todas as linhas de `debitos` de um lançamento conta a única **e** as parcelas.
- `lancamentos` (8 exemplos) aparece em comparativos e na alteração de data (`lancamento.id`: `tributos-alteracao-da-data-de-lancamento-de-debito`).
- `lancamentos`, usado com sucesso: critério `ano`, `simulado = 'NAO'`, `idCreditoTributario`, `dhCancelamento is null`; campos `id`, `idCalculoTributario`, `imovel(id, codigo, inscricaoImobiliariaFormatada)`. O sub-tema `lancamentos.receitas` só filtra por `lancamento.id` e traz `valorLancado`, `lancamento(id)` e `creditoReceita(receita(id, abreviatura, descricao))` (visto em 2026-12-02-pinheiral-iptu-taxas-por-imovel).
- `imoveis.camposAdicionais`, usado com sucesso em massa: critério `campoAdicional.titulo = '...' and ano = N`; campos `idImovel`, `vlCampo` (visto em 2026-12-02-pinheiral-iptu-taxas-por-imovel).

### Dívida ativa: `dividas`

- Uma linha = uma dívida inscrita (por crédito, ano e parcela). Filtros vistos: `id`, `codigo = '...'` (texto), `codigoLong = N` (o número usado pela Procuradoria; `componente-utils`, linha 116), `contribuinte.id`, `idImovel`, `idEconomico`, `idDebito`, `ano`, `dataVencimento < '...'`, `dataCancelamento`, `dataPrescricao`, `executada = 'SIM'|'NAO'`, `protestada = 'SIM'|'NAO'`, `penhora = true`, `statusDivida = 'AJUIZADA'`, `situacao`/`situacaoDivida` (`listagem-de-imoveis-planilhada`, linhas 100–101; `tributos-certidao-negativa-de-debitos`, linhas 233–274; `guia-de-parcelamento-rj`, linha 194).
- **Dois campos de situação**: `situacao` e `situacaoDivida` aparecem com os mesmos valores (`ABERTO`, `PARCELADA`, `INSCRITA`, `CANCELADA`, `PRESCRITA`, `REMIDA`, `SUSPENSA`, `PAGA`). Os exemplos da Betha mais novos usam `situacaoDivida` (certidão negativa, `componente-utilitario-cnd`); os da Custom misturam (`demonstrativo-sintetico-de-dividas-ativas-canceladas-por-ano`, linhas 41–50, usa `situacao`). Provável: `situacao` é a da parcela da dívida e `situacaoDivida` a consolidada; confira em **Explorar fontes de dados** antes de escolher. `statusDivida` é outro campo (`AJUIZADA`).
- Campos: `codigo`, `ano`, `parcela`, `numeroInscricao`, `dataInscricao`, `dataVencimento`, `dataCancelamento`, `dataPrescricao`, `dataQuitacao`, `valorTributoInscrito`, `valorTributoAtual`, `creditoTributario(...)`, `creditoReceita.receita(...)`, `contribuinte(id, codigo, nome, cpfCnpj)`, `referente(codigo, tipo, descricao, identificador)`, `executada`, `protestada`, `idTransferenciaImoveis`, `idReceitaDiversa`, `idObra`, `idContribuicaoMelhoria` (`auditoria-tce-cancelamento-de-creditos-2020-2023`, linha 22; `tributos-relatorio-de-acompanhamento-das-dividas`; `tributos-carne-febraban`, linhas 150–167).
- Por receita: `dividas.receitas` com prefixo `divida.` no critério (`"divida.codigoLong = N"`: `custom-consulta-informacoes-da-divida-na-base-tributos-procuradoria`, linha 14; ordenação `"ano asc"`: `tributos-extrato-do-contribuinte`, linha 268). Movimentações: `dividas.movimentacoes` (6 exemplos; `relatorio-de-movimentacao-da-divida-rj`).
- **Confirmado**: `dividas` por `dataInscricao`, `dataCancelamento`, `dataEstorno` e `situacaoDivida`; campos `valorTributoInscrito`, `valorTributoAtual`, `valorCorrecaoInscrito`, `valorJurosInscrito`, `valorMultaInscrito`. Cancelada × estornada: ver `licoes/2026-12-15-divida-cancelada-inclui-inscricao-estornada.md` (visto em 2026-12-15-porto-real-levantamento-geral-divida).

### Parcelamentos

| Tema | Filtros e campos vistos | Visto em |
|---|---|---|
| `parcelamentos` | `id`, `nroParcelamento = N`; `parametros: [dataBase: 'yyyy-MM-dd', qtdParcelasVencidas: N]` para "acordos com N parcelas vencidas"; campos `nroParcelamento`, `anoParcelamento`, `qtdParcela`, `nroProcesso`, `contribuinte(...)`, `configParcelamento(id, descricao)`, `dtParcelamento`, `cancelado` | `detalhamento-de-parcelamento` (linha 87), `relacao-de-acordos-por-parcelas-vencidas-rj` (linha 41) |
| `parcelamentos.parcelas` | `parcelamento.id`, `parcelamento.contribuinte.id`, `situacao = 'ABERTO'`, `dtVencimento`; `ordenacao: "parcelamento.anoParcelamento, nroParcela, dtVencimento asc"`; campos `nroParcela`, `dtVencimento`, `vlParcela`, `situacao`; `parcelaGeradaPorDiferencaPagamento` (SimNao) = "Parcela complementar" da tela, `vlDiferencaPagamento`, `parcelamento.nroParcelamento = N` no critério (ver `licoes/2026-12-03-parcela-complementar-do-parcelamento.md`; visto em `2026-12-03-frontin-extrato-parcela-complementar`) | `tributos-extrato-do-contribuinte` (linha 302), `tributos-certidao-negativa-de-debitos` (linha 236) |
| `parcelamentos.composicoes` / `.composicoes.agrupadas` | o que foi parcelado (dívidas e débitos de origem): `parcelamento.id in (...)`; campos `idParcelamento`, `ano`, `divida.referente.codigo` | `tributos-carne-febraban` (linhas 69–80), `detalhamento-de-parcelamento` (linha 124) |
| `parcelamentos.receitas` | valor da dívida que entrou no parcelamento: `divida.id = X and parcelamento.cancelado = 'NAO'` | `tributos-relatorio-de-valores-das-dividas` (linha 402) |
| `parcelamentos.taxas` | taxas do acordo | 8 usos (`tributos-relatorio-de-acordos`) |
| `termoParcelamento` | documento do termo: `busca(parametros: [nroDocumento, nroParcelamento])`, `termoParcelamento.parcelas`, `termoParcelamento.composicao.buscaAgrupada(...)` | `tributos-termo-de-parcelamento` (linhas 38–57) |
| `simulacaoParcelamento` | `criterio: "id = '<idSimulacao>'"` (id **com aspas**) | `tributos-simulacao-de-parcelamento` (linha 18) |

### Pagamentos

- `pagamentos` (o pagamento) filtra por `debito.id`, `divida.id`, `parcela.parcelamento.id`, `nroBaixa`, `dataPagamento <= '...'`, `dataPagamentoString >= '...'`, `sistemaOrigem = 'PROTOCOLO'`, `tipoLancamento = 'DEBITO'|'PARCELAMENTO'`, `valorDiferenca != 0` e, quase sempre, `dataHoraEstorno is null` (sem os estornados) (`acompanhamento-de-lancamentos-em-imoveis`, linha 118; `controle-de-guias-emitidas-rj`, linha 43; `tributos-atualizar-pagamento-protocolo`, linha 16).
- `pagamentos.detalhes` (36 usos, 13 exemplos): **uma linha por receita paga**. É a base da arrecadação. Filtros: `pagamento.id is not null`, `dataHoraEstorno is null`, `tipoBaixa in (...)`, `dataCreditoString >= 'yyyy-MM-dd'`, `pagamento.idConvenio in (...)`, `debito.id in (...)`, `debito.idImovel`, `divida.id`, `tipoPagamento in ('NORMAL','INDEVIDO')`. Aceita `parametros: [incluirEstornados: true]` (`relatorio-de-arrecadacao-classificada`, linhas 152–188). Campos: `pagamento(dataCredito, idConvenio)`, `creditoTributario(id, descricao, tipoCadastro)`, `receita(id, descricao)`, `tipoReceitaPagamento` (enum; `JURO_FINANCIAMENTO` vem sem receita: linha 197), `valorPagoLancado`, `valorPagoJuros`, `valorPagoMulta`, `valorPagoCorrecao`, `valorPagoMultaParcelada`, `valorPagoJurosParcelado`, `valorPagoCorrecaoParcelada`, `valorDescontoConcedido{Lancado,Juros,Multa,Correcao}`, `divida` (lista: `pgto.divida.size() > 0` separa dívida de exercício, linha 226), `idImovel`, `idEconomico`, `idTransfImoveis`.
- **Confirmado** em `pagamentos.detalhes`: critério `dataPagamento`, `tipoGuia = 'DIVIDA_ATIVA'|'PARCELAMENTO'`, `divida.id > 0`, `divida.creditoTributario.id`, `dataHoraEstorno is null`; campo `pagamento(dataPagamento, tipoPagamento)`. Há mais tipos que NORMAL e INDEVIDO: ver `licoes/2026-12-15-tipos-de-pagamento-alem-de-normal-e-indevido.md` (visto em 2026-12-15-porto-real-levantamento-geral-divida).
- `pagamentos.detalhes.valores` filtra por `debito.contribuinte.id`, `divida.contribuinte.id`, `parcelamento.contribuinte.id` e devolve o pago por débito (`tributos-extrato-do-contribuinte`, linhas 226, 254, 283).
- Nomes `*String` para data em texto: `dataCreditoString`, `dataPagamentoString`. Provável: existem para comparar como texto `'yyyy-MM-dd'`.

### Guias, carnês e baixa bancária

| Tema | Como é usado | Visto em |
|---|---|---|
| `emissaoGuias` | **sem critério**: `busca(parametros: [protocoloEmissao: parametros.protocolo?.valor])`. O relatório de carnê é chamado pela tela de emissão, que passa o `protocolo`. Cada guia tem `classificacao` (enum `DEBITO`, `DIVIDA_ATIVA` ou parcelamento) e, conforme ela, `debito(...)`, `divida(...)` ou `parcela(nroParcela, dtVencimento, parcelamento(...))`; mais `numeroBaixa`, `nossoNumero`, `codigoBarras`, `represNumerica`, `dataVcto(ano, mes, dia)`, `valorTotal`, `valorDevido`, `valorJuro`, `valorMulta`, `valorCorrecao`, `valorDesconto`, `receitas(receita(descricao, abreviatura), valorTotal, valorOriginal)`, `convenio(nroConvenio, carteira, agenciaBancaria(nroAgencia, digAgencia))` | `tributos-carne-febraban` (linhas 65–275), 21 relatórios de guia/carnê |
| `guiaUnificada` | `busca(parametros: [...])` e `guiaUnificada.composicao.busca(parametros: [idGuiaUnificada: id])`; `contribuinte`, `convenio`, `dtVencimento` | `tributos-guia-unificada` (linhas 50–111) |
| `numerosBaixa` | por `id` (= número de baixa), `debito.id`, `debito.situacao`; `numerosBaixa.sistemasBetha` | `tributos-dam-febraban` (linha 78), `registro-guias-fly-bb-pix-v2` (linha 125) |
| `guiasEmitidas` | `numeroBaixa = N`, `idDebito = X` (`ordenacao: "dtVencimento desc"`); campos `idDebito`, `idDivida`, `idParcela`, `numeroBaixa` | `extrato-do-imovel-rj` (linha 662), `tributos-cobranca-registrada` (linha 56) |
| `convenios` | `id`, `nroConvenio = '...'` (texto), `disponivel = 'SIM'`; `descricao`, `contaBancaria`, `dvContaBancaria`, `carteira`, `agenciaBancaria(id, nroAgencia, digAgencia, banco(id, numero, nome))` | `tributos-baixa-automatica-nexxera` (linha 30), `relatorio-de-arrecadacao-classificada` (linha 112) |
| `enderecoCorrespondencia` | `criterio: "classificacao = 'CONTRIBUINTE'|'IMOVEIS'|'ECONOMICOS' and id = X"`; `logradouro(tipoLogradouroDescricao, nome, municipio(nome, estado.uf))`, `numero`, `bairro.nome`, `cep` | `tributos-carne-febraban` (linhas 186–226) |
| `baixasAutomaticasHomologadasEstornadas`, `baixaAutomaticaNaoHomologadas` | arquivos de baixa já lidos (`nroArquivo`, `nomeArquivo`, `convenio.id`) para evitar arquivo repetido | `valida-febraban-rj`, `movimento-dos-convenios` |

### Documentos, certidões e ITBI

| Tema | Como é usado | Visto em |
|---|---|---|
| `certidaoNegativa` | `busca(parametros: [nroDocumento, ano, tipoCertidao])`; o tipo vem do parâmetro `tipo` (ex.: `CERTIDAO_NEGATIVA_CONTRIBUINTES`) | `tributos-certidao-negativa-de-debitos` (linhas 119–123, 199) |
| `alvara` (+ `alvara.atividades`) | `busca(parametros: [tipoAlvara, ano, nroDocumento], primeiro: true)` | `tributos-alvara-de-licenca-localizacao-e-funcionamento` (linhas 31–47) |
| `habitese`, `obras`, `obra`, `emissaoAlvara` | habite-se e alvará de obra; `obras.sisobras` para o SisObra (`parametros: [dtInicial, dtFinal]`) | `tributos-habite-se` (linhas 54–76), `relatorio-de-obras`, `tributos-execucao-sisobra` (linha 27) |
| `documentos` | listagem de alvarás: `anoDocumento`, `nroDocumento`, `natureza`, `dtEmissao`, `dtValidade`, `cancelado`, `idEconomico`, `idContribuinte` | `tributos-listagem-de-alvaras`, `relatorio-de-alvaras-rj` |
| `notasAvulsas` / `notaAvulsa` | lista por critério; documento por `parametros: [idNota: id]` e `notaAvulsa.servicos` | `tributos-nota-avulsa` (linhas 73–82) |
| `transferenciasImoveis` | ITBI: `codigoPorAno = '...'`, `codigo = N and anoCadastro = A`; campos `codigo`, `anoCadastro`, `dataCadastro`, `dataTransferencia`, `tipoCobranca`, `statusCertidaoITBI`, `situacao`. Sub-temas `itens` (`imovel.id`, `transferenciaImovel.id`), `compra` (`comprador.id`), `venda` (`vendedor.id`). Em `itens`: critério por `transferenciaImovel.anoCadastro`, `imovel.id`/`imovel.codigo`; `campos: "imovel(id), transferenciaImovel(codigo)"`; **sem bairro** (o filtro de bairro passa por `imoveis` com `bairro.id`, ver `licoes/2026-12-10-filtro-de-bairro-no-itbi.md`) | `tributos-listagem-de-itbi` (linhas 1–40, 207), `tributos-carne-febraban` (linhas 202–207); visto em `2026-12-10-porto-real-itbi-filtro-bairro` |
| `manutencoesCalculos` | requerimentos de isenção, imunidade, cancelamento: `referente(codigo, tipoCadastro)`, `requerente.id`, `valorLancado`, `valorBeneficioLancado`, `vinculoCreditoComReceita(idReceita, receita(...))`; sub-temas `lancamentos`, `creditosReceitas` | `tributos-relatorio-de-requerimento-de-isencoes` (linha 184), `tributos-relatorio-de-lancamentos-cancelados` |
| `notificacoes`, `notificacoesDividas`, `notificacoesDebitos`, `notificacaoDivida` | notificações de cobrança emitidas por lote (`subLote`, `nroDocumento`) | `tributos-notificacao-de-divida`, `tributos-notificacao-de-debitos` |

### Acréscimos (correção, juros e multa)

- `Dados.tributos.v2.acrescimos.<tipo>.calcula(parametros: [<tipo>: "id1-id2-id3", dataBase: data])`, com `<tipo>` = `debitos`, `dividas` ou `parcelamentos`. **Os ids vão juntos por hífen**, não por vírgula (`componente-acrescimos`, linhas 11–15). Devolve uma linha por receita com `id`, `abreviatura`, `creditoTributario.id`, `valor`, `correcao`, `juro`, `multa`, `total`, `valorRemissao` e, em parcelamento, `numeroParcela` (`tributos-extrato-do-contribuinte`, linhas 387–410; `contribuintes-com-dividas-em-aberto`, linhas 29–30; `guia-de-parcelamento-rj`, linha 239).
- O componente `acrescimos` (`calcular(tipo, listaIds, dataBase)`) manda lotes de 100 ids e junta o resultado (`componente-acrescimos`). 15 exemplos usam o componente; 16 chamam `acrescimos.dividas.calcula` direto, quase sempre **uma dívida por chamada** dentro do laço (`saldo-da-divida-por-credito-tributario`, linha 50).
- `configuracoes.acrescimos.busca(primeiro: true)` traz a configuração de acréscimos da entidade (`tributos-extrato-do-contribuinte`, linha 33).
- Provável: `calcula` só calcula e não grava (não recebe `conteudo:`). O classificador marca "grava" porque não é `busca` (ver `padroes.md`, "Divergências do classificador").

### Tabelas auxiliares

- `tabelasAuxiliares.busca(criterio: "descricao = '<nome da tabela>'", primeiro: true)` dá o `codigoTabelaAuxiliar`; os registros vêm de `tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: cod], criterio: "campo1 = '...'")`. Cada registro tem `id`, `idTabelaAuxiliar`, `codigoTabelaAuxiliar`, `campo1`…`campo9` (texto) e, no critério, `campo1int`/`campo2int` (numérico) (`relatorio-de-arrecadacao-classificada`, linhas 55–69; `componente-valida-data-limite`, linhas 21–32).
- Os scripts da Betha usam essas tabelas para guardar **configuração e credenciais** de integração: "Configurações Nexxera" (chave da API: `componente-executa-nexxera`, linhas 5–17), PIX do Banco do Brasil/Itaú/Santander (`tributos-cria-configuracao-do-pix-banco-do-brasil`, linha 53), "Retorno Arrecadações SAPO", "Configuração contábil desktop", "Mensagens carnê - V 2.2", REDESIM, e-Sfinge. Não copie o conteúdo dessas tabelas para a base.
- Escrever nelas é `tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: c], conteudo: [...])` / `.atualiza(parametros: [codigoTabelaAuxiliar: c, idRegistro: id], conteudo: [...])` (`componente-utils`, linhas 162–188): **grava**.

### Integração contábil

- `integracoesContabeis`: `id`, `dataMovimentacao`, `identificacaoIntegracao`, `identificacaoIntegracaoOrigem`, `situacao`, `tipoIntegracao`, `tipoLancamentoIntegrados`, `motivoEstorno(id, descricao)`, `convenio(...)` (`tributos-relatorio-de-conferencia-contabil`). `integracoesContabeisReceitas`: `integracoesContabeis.id = X`, `valorTributo` (`componente-cancela-lancamento`, linha 23). `integracoesContabeisDetalhamentos`: `idIntegracoesContabeis`, `pagamento.id`.
- O envio grava em `Dados.arrecadacao.v1.integrarDados.cria(parametros: [idIntegracao: id], conteudo: [...])` ou `.enviarDadoEspecifico(...)` (`componente-cancela-lancamento`, linha 29; `tributos-integracao-contabil-lancamentos-de-debitos`, linha 51).
- Do lado do Contábil, os relatórios de conciliação leem `Dados.contabilidade.v1.receitasTributacaoExercicio`, `recursos`, `deducao`, `contasBancariasEntidades` (`conciliacao-da-arrecadacao-tributos-x-contabil`) e `nivelNaturezaReceita`/`parametrosOrcamentarios` (`tributos-demonstrativo-de-saldo-de-divida-ativa`).

### Procuradoria (`Dados.procuradoria.v2` / `.v1`)

- **O método é `buscar(...)`** em todos os 22 exemplos que leem a Procuradoria: `Dados.procuradoria.v2.dividas.buscar(criterio: "idUnico = $codigo", primeiro: true)` (`listagem-de-dividas-planilhada`, linha 56), `execucoesFiscais.buscar(criterio: "processo = '...'")`, `execucoesFiscaisDividas.buscar(criterio: "idDivida = X and desativado = 'NAO'")` (`valores-das-dividas-rj`, linha 557), `dividasReceitas.buscar(criterio: "idDivida = X")`, `documentosDividaScript.buscar(criterio: "tipoDocumento = 'C' and idDivida = X and dtCanc is null")` (`excel-de-dividas-com-mais-de-uma-cda-ativa`, linha 14).
- Ligação Tributos × Procuradoria: `dividas.codigoLong` (Tributos) = `dividas.idUnico` (Procuradoria) (`extrato-do-imovel-rj`, linhas 110–128; `componente-utils`, linha 116).
- Situações de execução vistas: `AJUIZAMENTO`, `TRAMITACAO`, encerrada (`inserir-dividas-da-peticao-na-execucao`, linha 1). Protestos: `procuradoria.v2.protestos` (`tributos-extrato-do-contribuinte-com-informacoes-do-ajuizamento-e-protesto`).

### Cidadão Web (`Dados.cidadaoweb.v1`)

- Só nos 31 scripts de integração. Padrão: `configIntegracoes.busca(primeiro: true)` dá `disponivel` e `autorizacao`; `controleIntegracoes` guarda a data da última integração por serviço (`dhUltimaIntegracao`); os temas `*Cw` (`imoveisCw`, `debitosCw`, `dividasCw`, `receitasCw`...) devolvem os registros alterados desde então. O lote é enviado por `POST` ao serviço do Cidadão Web e o controle é atualizado com `controleIntegracoes.atualiza(conteudo: ...)` (`tributos-14-cw-imoveis`, linhas 1–60). Todos gravam.

### Gestão Fiscal / Fiscalização do ISS (`Dados.gestaoFiscal.v1`, sistema 125 no Studio)
Usados com sucesso (execução "Concluído") em `demandas/2026-12-14-custom-auto-de-infracao`:
- `autoDeInfracao.emitir.busca(parametros: ["id": identificadorEmissao], primeiro: true)` → `AutoDocumento`: `id`, `ano`, `idAuto`, `idAcaoFiscal`, `texto`, `protocoloExecucao`. É o que liga o termo emitido pela tela ao auto.
- `autoInfracao.busca(criterio: "id = <idAuto>")` → `Auto`: `sigla`, `codigo`, `ano` (número "FISS-10/2026" = sigla-codigo/ano), `descricao` (aba DESCRIÇÃO, até 4000), `dhAuto`, `dataLimiteRecurso` (1800-01-01 = vazio), `processoAdministrativo`, `contribuinte(id, codigo, nome, cpfCnpj, inscricaoMunicipal, telefone)`, `acaoFiscal`, `notificacaoFiscal`, `situacao`. Filtra também por `codigo = N`.
- `autoInfracao.infracoes.busca(parametros: [idAuto: id])` → `AutoInfracao`: `valor`, `quantidade`, `percentual`, `agravante`, `atenuante`, `valorDesconto`, `valorTotal`, `valorTotalComDesconto`, `infracao(descricao, detalhamento, penalidade, legislacao, valorMonetario, percentual)`. `infracao.penalidade` é o campo "Penalidade" de "Cadastros de procedimento fiscal".
- `autoInfracao.autoridadesFiscais.busca(parametros: [idAuto: id])` → `fiscal(nome, matricula, usuario, ...)`.
- `pessoa.enderecos.busca(parametros: [idPessoa: id], criterio: "principal = 'SIM'")` → `logradouro(nome, tipoLogradouroAbreviatura)`, `numero`, `complemento`, `bairro.nome`, `municipio(nome, uf)`, `cep`.
- `pessoa.servicos.busca(parametros: [idPessoa: id])` → `cnae(codigo, descricao)`, `servico(codigo, descricao)`, `ordem`.
- **Gravam (não usar em fonte):** `numeracao.gerar` e `numeracao.armazenar` (numeração do documento do termo), além de `*.cria`, `*.criar`, `*.inserir`, `numerobaixa.usar`.

### Entidade e contexto

- Entidade: `Dados.suite.licenciamento.v1.entidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "id, endereco, bairro, cnpj, cep, numero, telefone, email, site, municipio(nome, estado(nome))")` (`tributos-listagem-de-imoveis`, linha 65). Em scripts, `entidade.nome`/`entidade.codigo` também aparecem.
- Usuário: `usuario.id` (143 usos, quase todos em `Notificacao.nova(...).para(usuario.id)`). Protocolo: `Execucao.atual.protocolo` (13 usos; gravado na baixa automática: `tributos-baixa-automatica-nexxera`, linha 43) e `contextoExecucao.idProtocolo`.

## Relatórios por assunto

| Assunto | Qtde | Exemplos (slug) | Temas principais |
|---|---|---|---|
| Guias e carnês (pelo protocolo de emissão) | 31 | `tributos-carne-febraban`, `tributos-carne-iptu`, `tributos-carne-febraban-pix`, `tributos-carne-febraban-pix-2-0`, `tributos-carne-febraban-qrcode-rj`, `tributos-carne-iptu-qrcode-rj`, `tributos-carne-4-laminas-qrcode-rj`, `guia-de-agua`, `guia-de-iptu`, `guia-de-iss-autonomo`, `guia-de-itbi`, `guia-de-receitas-diversas`, `guia-de-itbi-rj`, `guia-de-itbi-pix-rj`, `guia-de-pagamento-iptu-rj`, `guia-de-pagamento-iptu-pix-rj`, `guia-de-parcelamento-rj`, `guia-de-parcelamento-pix-rj`, `guia-receita-diversa-rj`, `guia-receita-diversa-pix-rj`, `guia-pix-iptu-banco-do-brasil`, `tributos-guia-unificada`, `guia-unificada-rj`, `guia-unificada-pix-rj`, `guia-unificada-com-pix-banco-do-brasil`, `custom-guia-unificada-com-pix-banco-do-brasil`, `tributos-grafica`, `tributos-grafica-economicos`, `grafica-economicos-rj`, `controle-de-guias-emitidas-rj`, `tributos-informacoes-para-o-carne` (script) | `emissaoGuias`, `guiaUnificada`, `enderecoCorrespondencia`, `imoveis`, `parcelamentos.composicoes.agrupadas`, `acrescimos.parcelamentos` |
| Extratos e fichas do contribuinte/imóvel | 9 | `tributos-extrato-do-contribuinte`, `tributos-extrato-do-contribuinte-v-2`, `tributos-extrato-do-contribuinte-com-informacoes-do-ajuizamento-e-protesto`, `extrato-do-contribuinte-rj`, `extrato-do-contribuinte-sintetico`, `extrato-do-imovel-rj`, `ficha-cadastral-de-contribuinte-rj`, `historico-de-alteracoes-contribuinte-rj`, `relatorio-de-parcelas-lancadas` (= `tributos-relatorio-de-parcelas-lancadas`) | `debitos.receitas`, `dividas.receitas`, `parcelamentos.parcelas`, `pagamentos.detalhes.valores`, `acrescimos`, `numerosBaixa`, `guiasEmitidas` |
| Dívida ativa (saldos, resumos, livro, movimentação) | 22 | `tributos-resumo-das-dividas`, `tributos-resumo-das-dividas-sintetico`, `resumo-das-dividas` (+`-pmr`, `-tcerj`), `tributos-relatorio-de-valores-das-dividas`, `relatorio-de-valores-das-dividas-sem-nome-do-contribuinte-rj`, `valores-das-dividas-rj`, `saldo-da-divida-por-credito-tributario` (+`-relatorio`), `tributos-demonstrativo-de-saldo-de-divida-ativa`, `tributos-relatorio-contabil-da-divida-ativa`, `tributos-relatorio-de-acompanhamento-das-dividas`, `tributos-livro-da-divida-ativa`, `dividas-por-contribuintes`, `dividas-abertas-por-imovel`, `contribuintes-com-dividas-em-aberto`, `demonstrativo-sintetico-de-dividas-ativas-canceladas-por-ano`, `relatorio-de-movimentacao-da-divida-rj`, `relatorio-de-movimentacao-de-dividas-situacao-atual-rj`, `tributos-relacao-dos-maiores-contribuintes-devedores`, `certidao-de-inscricao` | `dividas`, `dividas.receitas`, `acrescimos.dividas`, `parcelamentos.receitas`, `pagamentos.detalhes`, `procuradoria.v2.*`, `maioresDevedores` |
| Notificações e termos de cobrança | 6 | `tributos-notificacao-de-debitos`, `tributos-notificacao-de-divida`, `notificacao-de-divida-ativa`, `notificacao-de-cobranca-amigavel`, `termo-de-reconhecimento-de-divida`, `debitos-nao-inscritos` | `notificacoes*`, `debitos`, `dividas` |
| Lançamentos (controle, comparativos, saldo) | 19 | `tributos-relatorio-sintese-de-lancamentos`, `tributos-resumo-de-valores-lancados`, `tributos-relatorio-de-parcelas-lancadas-por-credito-tributario`, `tributos-demonstrativo-de-saldo-de-lancamento`, `tributos-comparativo-iptu` (= `comparativo-iptu`), `comparativo-de-lancamentos-rj`, `acompanhamento-de-lancamentos-em-imoveis`, `acompanhamento-de-lancamentos-por-ano`, `analise-de-lancamentos-do-ano`, `controle-de-lancamentos-por-bairro-rj`, `controle-de-lancamentos-por-credito-e-periodo-rj` (= `-pm-resende`), `resumo-de-lancamentos-por-receita`, `resumo-de-valores-em-aberto`, `debitos-dos-contribuintes`, `relatorio-de-calculo-simulado`, `relatorio-inconsistencias-de-calculo`, `espelho-de-memoria-de-calculo-do-imovel` | `debitos`, `debitos.receitas`, `lancamentos`, `calculosTributarios`, `errosCalculosTributarios`, `acrescimos.debitos` |
| Arrecadação | 17 | `relatorio-de-arrecadacao-classificada` (= `tributos-relatorio-de-arrecadacao-classificada` = `-versao-9`), `pmi-relatorio-de-arrecadacao-classificada`, `relatorio-de-arrecadacao-classificada-por-rubrica`, `relatorio-de-arrecadacao-para-contabilizacao`, `tributos-valores-arrecadados` (= `valores-arrecadados`), `contabilidade-valores-arrecadados-rj`, `tributos-resumo-de-valores-arrecadados` (+`-relatorio`), `tributos-resumo-de-arrecadacao-mensal`, `tributos-resumo-dos-debitos-arrecadados`, `tributos-relatorio-de-parcelas-arrecadadas`, `tributos-relatorio-de-lancamentos-pagos`, `tributos-relacao-dos-maiores-contribuintes-pagadores`, `movimento-dos-convenios`, `relatorio-de-baixa-manual`, `relatorio-manutencoes-de-pagamentos`, `itbi-pagos-nao-transferidos` | `pagamentos.detalhes`, `convenios`, `tabelaAuxiliar.registros` (conta contábil × receita), `baixasAutomaticasHomologadasEstornadas`, `informacoesBaixa`, `manutencao` |
| Integração e conferência contábil | 3 | `tributos-relatorio-de-conferencia-contabil`, `conciliacao-da-arrecadacao-tributos-x-contabil`, `auditoria-tce-rj-abril-2026-item-14-rj` | `integracoesContabeis*`, `contabilidade.v1.*` |
| Parcelamentos e acordos | 10 | `tributos-relatorio-de-acordos`, `relacao-de-parcelamentos`, `tributos-relacao-de-acordos-por-parcelas-vencidas` (= `relacao-de-acordos-por-parcelas-vencidas-rj`), `grafico-parcelamentos-em-atraso`, `detalhamento-de-parcelamento`, `detalhamento-de-parcelamentos-por-execucao-fiscal`, `tributos-termo-de-parcelamento`, `dev-termo-de-parcelamento`, `tributos-simulacao-de-parcelamento` (= `rj-simulacao-de-parcelamento`) | `parcelamentos.*`, `termoParcelamento`, `simulacaoParcelamento`, `pagamentos` |
| Certidões e documentos | 19 | `tributos-certidao-negativa-de-debitos`, `pmi-certidao-negativa-de-debitos`, `pmepf-certidao-negativa-de-debitos-economico`, `tributos-certidao-fiscal-venal`, `tributos-certidao-de-itbi`, `tributos-certidao-de-baixa-de-atividade`, `tributos-certidao-de-desmembramento` (= `-remembramento`), `certidao-de-nao-cadastrado`, `certidao-de-requerimento`, `tributos-alvara-de-licenca-localizacao-e-funcionamento` (= `alvara-de-licenca-localizacao-e-funcionamento`), `tributos-alvara-de-licenca-localizacao-e-funcionamento-provisorio`, `pmi-alvara-de-licenca-provisorio`, `tributos-alvara-de-obras`, `tributos-habite-se`, `tributos-nota-avulsa`, `tributos-nota-avulsa-em-3-vias`, `tributos-nota-avulsa-global` | `certidaoNegativa`, `alvara`, `habitese`, `obras`, `notaAvulsa`, `transferenciasImoveis`, utilitário `utilitario_cnd` |
| Cadastro imobiliário | 13 | `tributos-listagem-de-imoveis`, `tributos-espelho-cadastral-de-imoveis-opcoes-de-bci` (+`-v-2`), `tributos-historico-dos-imoveis` (= `historico-de-alteracao-no-imovel`), `historico-do-imovel`, `tributos-relacao-de-imoveis-por-condominio`, `tributos-relacao-de-imoveis-por-loteamento`, `listagem-de-imoveis-imunes-isentos-iptu`, `imoveis-imunes-isentos-iptu`, `planta-de-valores-geral`, `planta-de-valores-logradouros`, `relatorio-de-obras` | `imoveis`, `imovel.camposAdicionais`, `plantaValores`, `obras` |
| Cadastro econômico | 8 | `tributos-listagem-de-economicos`, `listagem-de-economicos-rj`, `tributos-espelho-do-cadastro-economico`, `economico-por-cnae`, `tributos-relacao-de-economicos-baixados-por-data-de-abertura`, `tributos-listagem-de-alvaras`, `relatorio-de-alvaras-rj`, `tributos-relatorio-de-pendencias-do-simples-nacional` | `economicos`, `economico.camposAdicionais`, `economicos.atividades`, `documentos` |
| Contribuintes e cadastros gerais | 6 | `listagem-de-contribuintes`, `tributos-relacao-de-bairros`, `tributos-relacao-de-logradouros`, `tributos-listagem-de-itbi`, `relatorio-de-permissoes-tributos`, `tributos-relatorio-de-receitas-diversas` | `contribuintes`, `bairros`, `logradouros`, `transferenciasImoveis`, `suite.autorizacoes` |
| Benefícios fiscais (isenção, cancelamento) | 5 | `relatorio-de-isencao` (= `relatorio-de-isencao-rj`), `relacao-de-beneficios-fiscais`, `tributos-relatorio-de-requerimento-de-isencoes`, `tributos-relatorio-de-lancamentos-cancelados` | `manutencoesCalculos`, `beneficiosFiscais` |

A contagem soma 172 só de forma aproximada: alguns relatórios cabem em dois assuntos. Os scripts estão em `padroes.md`, "Scripts".

## Valores (enums) vistos no código

| Campo | Valores vistos | Onde |
|---|---|---|
| `unica`, `executada`, `protestada`, `principal`, `cancelado`, `desativado`, `disponivel` | `'SIM'`, `'NAO'` (texto, não booleano) | `acompanhamento-de-lancamentos-em-imoveis` (linha 72), `listagem-de-imoveis-planilhada` (linha 100), `contribuinte.enderecos` com `principal = 'SIM'` |
| `penhora`, `apenasUmaForma` | `true` (booleano) | `tributos-certidao-negativa-de-debitos` (linha 274), `tributos-envio-portal-do-gestor` (linha 231) |
| `tipoCadastro` (débito) / `referente.tipo` (dívida) | `IMOVEIS`, `ECONOMICOS`, `TRANSFERENCIA_IMOVEIS`, `PARCELAMENTO`, `CONTRIBUINTE` | `tributos-carne-febraban` (linhas 136, 186–213) |
| `classificacao` (guia) | `DEBITO`, `DIVIDA_ATIVA`, parcelamento | `tributos-carne-febraban` (linhas 125, 149) |
| `tipoReferente` (parâmetro dos extratos) | `IMOVEL`, `ECONOMICO`, `NOTA_AVULSA`, `CONTRIBUICAO_MELHORIA`, `TRANSFERENCIA_IMOVEIS`, `RECEITA_DIVERSA` | `tributos-extrato-do-contribuinte` (linhas 137–177) |
| `tipoPagamento` / `tipoLancamento` (pagamento) | `NORMAL`, `INDEVIDO` / `DEBITO`, `PARCELAMENTO` | `pcsp-saldo-da-divida-em-uma-data-especifica-v-2` (linha 95), `elimina-residuos-indevidos-de-parcelamento` (linha 4) |
| `sistemaOrigem` (pagamento) | `PROTOCOLO` (e outros sistemas Betha: e-Nota, Livro Eletrônico) | `tributos-atualizar-pagamento-protocolo` (linha 16) |
| `tipoPessoa` | `FISICA` e jurídica | `guia-de-itbi-pix-rj` (linha 543) |

Os campos enum chegam como objeto com `valor` e `descricao` (`receita.debito.unica.valor == "SIM"`: `tributos-relatorio-de-parcelas-lancadas`, linha 116). O componente `enumerador` converte para mapa `[valor:, descricao:]` e dá o esquema pronto (`enumerador.esquema`).

## Armadilhas (fontes)

- **`busca` sem `campos:` devolve o registro todo** e é o estilo dominante no Tributos (ex.: `FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel")`: `tributos-carne-febraban`, linha 189). Funciona, mas pesa. Num relatório novo, peça só o que usa.
- **Datas no critério com e sem aspas no mesmo relatório:** `dtVencimento < '${dataBase}'` (linha 229) e `dtVencimento >= ${dataBase}` (linha 240) em `tributos-certidao-negativa-de-debitos`. Use sempre com aspas e `yyyy-MM-dd`, como a maioria.
- **Procuradoria usa `buscar`**; Tributos usa `busca`. Trocar dá erro de método (provável; nenhum exemplo erra).
- **`parametros` versus critério**: vários temas pedem o filtro principal em `parametros:` e não aceitam no critério (`emissaoGuias`, `alvara`, `certidaoNegativa`, `termoParcelamento`, `contribuinte.enderecos`, `imovel.camposAdicionais`, `tabelaAuxiliar.registros`, `obras.sisobras`). Confira em **Explorar fontes de dados**.
- **Ids fixos de um cliente no código:** `componente-utils` (linhas 62–74) e `extrato-do-imovel-rj` (linhas 39–50) buscam `indexadores.movimentacoes` por `indexador.id = <número>` (custas judiciais de um município do RJ); `relatorio-de-arrecadacao-classificada` usa `codigoTabelaAuxiliar = 999999` e `campo1int = 2021` (linhas 60–63) e um id de receita fixo para juros de financiamento (linha 197–199); `altera-guia` e `desvinculo-de-debito-ao-imovel` têm ids de imóvel e bairro fixos. Esses ids não existem em outra entidade.
- **Variável com nome errado:** `guia-de-pagamento-iptu-rj` (linha 256) e `guia-de-pagamento-iptu-pix-rj` (linha 267) buscam o econômico com `"id = $idImovel"`. Provável: no ramo `ECONOMICOS` a variável `idImovel` guarda o id do econômico; leia o laço antes de reaproveitar.
- **`receitaDiversa.lancamentos` pede `parametros: [idReceitaDiversa: X]`.** Só no critério dá erro na execução, e a busca não pode rodar para débitos sem receita diversa (`licoes/2026-12-03-receita-diversa-lancamentos-exige-parametro.md`).
- `Dados.tributosRelease.v2` é canal de teste (ver "Ativos usados"). `extrato-do-contribuinte-rj`, linha 221, o usa em produção.
