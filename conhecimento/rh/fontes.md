# Fontes de dados: RH (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py rh`. Gere de novo depois de cada `extrair-base`.
- Este arquivo guarda o que foi **observado nos exemplos** e explicado lendo o código. **Nada aqui foi confirmado numa demanda ainda.** O que é dedução diz "provável".
- Sistema 75 no Studio (`/sistemas/75/` no `origem_url` das fichas).
- Base: 61 exemplos válidos de `exemplos/rh/` (extraídos em 2026-12-01): 33 relatórios, 21 scripts e 7 componentes. Da Betha: 27 relatórios, 19 scripts e os 7 componentes. Próprios da Custom: 6 relatórios (`declaracao-de-tempo-de-servico-rj`, `declaracao-de-tempo-de-servico-documento-rj`, `pessoas-curso`, `relacao-de-vales-transportes-rj`, `relatorio-de-contratos-temporarios-itaguai`, `relatorio-de-licenca-premio-ferias-premio-rj`) e 2 scripts (`econsig-pinheiral`, `takada`).
- O RH lê servidor, pessoa, afastamento e organograma em `Dados.pessoal.v2`, o mesmo ativo da Folha. Para matrícula, pessoa física, histórico, organograma e lotação física, leia `conhecimento/folha/fontes.md` ("O modelo de dados da Folha"); aqui ficam só as diferenças vistas no RH.

## Ativos usados

Contagem por `grep` nos 61 `*.groovy` (comentários incluídos; os dois `Dados.*.release.v1` estão comentados). "Exemplos" = em quantos aparece.

| Ativo | Usos | Exemplos | Observação |
|---|---|---|---|
| `Dados.pessoal.v2` | 83 | 34 | matrícula, pessoa, afastamentos, organograma, entidade, ocorrências disciplinares |
| `Dados.rh.v1` | 77 | 44 | os temas próprios do RH (abaixo) e as operações de importação |
| `Dados.dinamico.v2` | 33 | 33 | todos os relatórios (`Dados.dinamico.v2.novo(esquema)`) |
| `Dados.folha.v2` | 10 | 4 | `remuneracoes`, `configuracaoEvento`, `lancamentoEvento` (contratos temporários, licença-prêmio RJ, eConsig) |
| `Dados.pessoal.v1` | 6 | 5 | `matriculas`, `pessoaJuridica`, `bancos`, `tipoAfastamento`, `historicoMatricula`, `entidade` (ver "v1 × v2") |
| `Dados.suite.licenciamento.v1.entidades` | 4 | 4 | município e CNPJ da entidade nos relatórios de tempo de serviço (`certidao-de-tempo-de-contribuicao`, linha 143) |
| `Dados.'folha-minhafolha'.v2.cadastroRescisao` | 1 | 1 | ato e data de pagamento da rescisão (`declaracao-de-tempo-de-servico-rj`, linha 540) |
| `Dados.rh.release.v1`, `Dados.pessoal.release.v1` | 2 | 1 | só em comentário (`relatorio-de-atestados`, linhas 34–35). Provável: canal de versão nova das fontes; não use |

Componentes importados: ver `componentes.md`.

## Relatórios por assunto

| Assunto | Qtde | Exemplos (slug) | Temas principais |
|---|---|---|---|
| Medicina e segurança do trabalho | 10 | `relatorio-de-atestados`, `relatorio-de-acidentes-de-trabalho`, `relatorio-de-c-a-t`, `relatorio-ppp`, `relatorio-ppra`, `relatorio-pgr`, `ltcat-laudo-tecnico-das-condicoes-ambientais-do-trabalho`, `declaracao-de-recebimento-de-epi-epc`, `comprovante-de-agendamento-de-consultas-exames`, `relatorio-de-procedimentos-medicos` | `atestados`, `acidenteTrabalho`, `cats`, `atendimentosMedicos`, `ppp`, `ppra`, `pgr`, `grupoExposicao`, `profissional`, `controleEntregaEpi`, `agendamentos`, `ConfiguracaoProcedimentoMedico` |
| Tempo de serviço, averbação e certidões | 5 | `certidao-de-tempo-de-contribuicao`, `relatorio-de-tempo-de-servico`, `relatorio-de-tempo-de-servico-estagiarios`, `declaracao-de-tempo-de-servico-rj`, `declaracao-de-tempo-de-servico-documento-rj` | `tempoServico`, `experienciaAnterior`, `averbacaoDetalhada`; `pessoal.v2.afastamentos`/`tipoAfastamento`, `movimentacao` |
| Vínculo, cargos e atos | 6 | `relatorio-de-contratos-temporarios` (+`-itaguai`), `relatorio-de-cargos-e-salarios`, `relatorio-de-funcoes-gratificadas`, `relatorio-de-aposentadorias-e-pensoes`, `relacao-de-ocorrencias-disciplinares-dos-funcionarios` | `pessoal.v2.matriculas`, `pessoal.v2.cargo`, `funcaoGratificada`, `processoAposentadoriaPensao`, `pessoal.v2.ocorrenciasDisciplinar` |
| Licença-prêmio e adicionais | 3 | `relatorio-de-licencas-premio`, `relatorio-de-licenca-premio-ferias-premio-rj`, `relatorio-de-periodos-aquisitivos-de-adicionais` | `gestaoPeriodoAquisitivo`, `configuracaoLicencaPremio`, `periodoAquisitivoAdicional` |
| Cursos e bolsa de estudo | 3 | `relatorio-de-cursos`, `pessoas-curso`, `relacao-de-bolsas-de-estudo` | `planejamentoCurso`, `curso`, `cargos`, `pessoaFisicaCurso`, `bolsaEstudos` |
| Empréstimos e margem consignável | 2 | `relatorio-de-emprestimos`, `relatorio-de-margem-consignavel` | `emprestimos`, `margemConsignavel` |
| Plano de saúde | 2 | `relatorio-de-planos-de-saude`, `relatorio-de-despesas-de-plano-de-saude` | `configuracaoPlanoSaude`, `despesasPlanoSaude` |
| Diárias e vale-transporte | 2 | `relacao-de-diarias`, `relacao-de-vales-transportes-rj` | `diaria`, `despesasValeTransporte` |

Os scripts (importações, eConsig) estão em `padroes.md`, "Scripts".

## Temas `Dados.rh.v1` por assunto

Os campos completos estão em `fontes-observadas.md`. Aqui ficam os filtros, as operações especiais e o que surpreende. "Data nula" no RH vem como **01/01/1800**: os exemplos testam `dataFinal.format("yyyy-MM-dd") != "1800-01-01"` (`relatorio-de-funcoes-gratificadas`, linha 58; `relatorio-de-tempo-de-servico`, linha 141; 11 fontes testam 1800).

### Medicina e segurança do trabalho

| Tema | Filtros e operações vistos | Visto em |
|---|---|---|
| `atestados` | `Criterio.onde('inicioAtestado').maiorOuIgualQue(dataInicial, [formatacao: 'yyyy-MM-dd'])`, `matricula.id`, `estabelecimento.id`, `profissional.id`, `motivoConsultaMedica.id` com `contidoEm(..., [delimitador: ''])`, e `duracao` (dias) comparado ao parâmetro `qtdDias`; aceita `parametros: [selecaoAvancada: "id in (...)"]` com ids de **matrícula**. CIDs à parte: `buscaCidsAtestado(campos: "codigo", parametros: ["idAtestado": id])` | `relatorio-de-atestados` (linhas 93, 168–194) |
| `acidenteTrabalho` | `dataOcorrencia` **com aspas** (`dataOcorrencia >= '...'`), `matricula.id in (...)`, seleção avançada em `parametros`. Traz `tipoAcidente`, `agenteCausador`, `situacaoGeradora`, `tipoLocalAcidente` (enum: `VIA_PUBLICA`, `AREA_RURAL`...), `atendimentosMedico(dataHora, atestado(id), diagnostico(lesao, internacao))`, testemunhas e endereço | `relatorio-de-acidentes-de-trabalho` (linhas 70–124), `relatorio-de-c-a-t` (linha 490) |
| `cats` | `acidenteTrabalho.matricula.id in (...)`, `tipoCat in ('...')`; campos `numeroCat`, `dataEmissao`, `iniciativaCat`, `obito`, `dataObto` (sic), `tipoResponsavelCat`. Ligação com o acidente por `acidenteTrabalho.id` | `relatorio-de-acidentes-de-trabalho` (linhas 139–146), `relatorio-de-c-a-t` (linhas 35, 157) |
| `atendimentosMedicos` | `busca(criterio: "id = X", primeiro: true)` **sem `campos`** | `relatorio-de-c-a-t` (linha 483) |
| `ppp` | **não tem critério**: é uma fonte calculada por funcionário, `busca(campos: ..., parametros: ["idFuncionario": id])`. Devolve tudo do PPP: `lotacaoAtribuicoes`, `profissiografias`, `fatoresRiscos`, `examesMedicos`, `cats`, `responsaveisMonitoracaoBiologica`, `representanteEmpresa` | `relatorio-ppp` (linha 152) |
| `ppra` | `busca(criterio: "id = $pPPRA")`; lotações em `ppraLotacoesFisicas(lotacaoFisica(id))`, descrição buscada em `pessoal.v2.lotacaoFisica` | `relatorio-ppra` (linhas 42–53) |
| `pgr` | operação especial `buscaPgrCompleto(parametros: ["idPgr": id])`: devolve o PGR com `ppraLotacoesFisicas.inventariosRiscos(risco, planosAcao)` | `relatorio-pgr` (linhas 78–100) |
| `grupoExposicao` (GHE) | `busca(criterio: "inicioVigencia >= 'yyyy-MM-ddT00:00:00'")` sem `campos`; usa `riscosAmbientais.cargos.cargo.descricao` e `responsavel.id` | `ltcat-laudo-tecnico-das-condicoes-ambientais-do-trabalho` (linhas 7, 157–168) |
| `profissional` | `id in (...)` ou `nome = '...' and cpf = '...'`; campos `nome`, `cpf`, `numeroConselho` | `ltcat-...` (linha 169), `relatorio-ppp` (linha 336) |
| `controleEntregaEpi` | `dataEntrega = yyyy-MM-dd` (sem aspas), `matricula.id in (...)`, seleção avançada; CA em `equipamentos.solicitacaoEquipamentoProtecao.certificadoAprovacao` | `declaracao-de-recebimento-de-epi-epc` (linhas 32–46) |
| `agendamentos` | `id = <idAgendamento>`; o parâmetro é lido como `parametros.idAgendamento.toString()`, sem `.valor` (provável: o relatório é chamado pela tela de agenda) | `comprovante-de-agendamento-de-consultas-exames` (linhas 30–33) |
| `ConfiguracaoProcedimentoMedico` | nome do tema **com C maiúsculo**; sem critério, filtra em memória por vigência e tipo; campos `codigoTuss`, `procedimentoDiagnostico`, `indicadorBiologico`, `valor` | `relatorio-de-procedimentos-medicos` (linhas 12, 18) |

- A CAT junta muitas fontes por linha (atestado, atendimento, acidente, vínculo, pessoa, matrícula, histórico da matrícula, CNAE em `pessoal.v2.manutencaoEstabelecimento.encargosGeral.cnaePreponderante`): `relatorio-de-c-a-t`, linhas 353–572.
- O LTCAT conta servidores com `fonteMatriculas.busca(criterio: ...).size()` por sexo e situação (linhas 135–142).

### Tempo de serviço e averbação

| Tema | Como é usado | Visto em |
|---|---|---|
| `tempoServico` | **fonte calculada**, sem critério: `busca(campos: ..., parametros: ["idPessoaFisica": id, "idFuncionarios": "1,2", "exibirExperienciaAnterior": bool, "dataEmissao": "yyyy-MM-dd"])`. Devolve `totalLiquido` (dias), `totalAnos/Meses/Dias`, `totalDiasAverbado`, `frequenciaDias(ano, bruto, faltas, licencas, tempoLiquido)` e `cargoOcupados(numeroMatricula, dataInicio, dataFinal, cargo, cbo)`. `idFuncionarios` vai como texto separado por vírgula | `relatorio-de-tempo-de-servico` (linhas 154–165), `certidao-de-tempo-de-contribuicao` (linhas 203–217) |
| `experienciaAnterior` | `criterio: "pessoafisica.id = X"` (minúsculo funcionou); `experienciaAnteriorPrevidencia(tipoPrevidencia, inicioPrevidencia, finalPrevidencia)`, filtrada em memória por `tipoPrevidencia == "ESTADUAL"` | `certidao-de-tempo-de-contribuicao` (linhas 601–603) |
| `averbacaoDetalhada` | `criterio: "nomePessoaFisica = '...'"` (pelo nome, não pelo id); campos `contagemTempo` (`TEMPO_DE_SERVICO`...), `tipoAverbacao`, `periodoInicial/Final`, `experienciaAnterior.pessoaJuridica.razaoSocial` | `declaracao-de-tempo-de-servico-rj` (linhas 153–172) |

- Afastamento que desconta tempo: `pessoal.v2.tipoAfastamento.perdeTempoServico` (`certidao-de-tempo-de-contribuicao`, linha 867) ou, na versão RJ, `pessoal.v1.tipoAfastamento` com `"perdeTempoServico is true"` (`declaracao-de-tempo-de-servico-rj`, linha 279).
- Estagiário não tem `tempoServico`: o relatório soma dias de contrato menos afastamentos com `perdeTempoServico` (`relatorio-de-tempo-de-servico-estagiarios`, linhas 212–218) e acha o fim por afastamento `decorrente = 'RESCISAO'` (linha 302).
- Atos de admissão e demissão: `pessoal.v2.movimentacao` com `matricula.id = X`, `tipoMovimentacao in ('ADMISSAO', 'DEMISSAO', 'RESCISAO')`, `ato(numeroOficial, dataCriacao)`, `ordenacao: "dataMovimentacao desc"` (`declaracao-de-tempo-de-servico-documento-rj`, linhas 41–58).

### Licença-prêmio e adicionais

| Tema | Como é usado | Visto em |
|---|---|---|
| `gestaoPeriodoAquisitivo` | períodos de licença-prêmio. Filtro `situacao in ('...')`; a matrícula filtra como `Criterio...e("matricula").contidoEm(ids, [delimitador: ""])` (o objeto, sem `.id`). Campos: `dataInicial/Final`, `direito`, `saldo`, `cancelados`, `suspensos`, `composicoes(dataInicio, dataFim, quantidade)`, `movimentacoes(tipo, dataMovimento, quantidade, motivo, concessao(dataInicioGozo, dataFimGozo, diasGozo, diasAbono, dataPagamento), suspensao(...), cancelamento(...))`, `configuracaoLicencaPremio(...)`. **A matrícula vem no formato antigo**: `matricula(numero, contrato, pessoa(...))`, sem `codigoMatricula` | `relatorio-de-licencas-premio` (linha 52), `relatorio-de-licenca-premio-ferias-premio-rj` (linhas 68–79) |
| `configuracaoLicencaPremio` | `suspensoes.tipoAfastamento` e `cancelamentos.tipoAfastamento`: quais afastamentos suspendem ou cancelam o período | `relatorio-de-licenca-premio-ferias-premio-rj` (linha 90), `takada` (linha 2) |
| `periodoAquisitivoAdicional` | adicionais por tempo (triênio, quinquênio). Filtros `matricula.id in`, `configuracaoAdicional.id in`, `situacao in`; seleção avançada em `parametros`; `ordenacao: "dataInicial desc"`. Campos como os da licença-prêmio, mais `composicoes.origem` e `configuracaoAdicional(descricao, classificacaoAdicional)` | `relatorio-de-periodos-aquisitivos-de-adicionais` (linhas 45–62) |

- `relatorio-de-licencas-premio` passa `selecaoAvancada: "id in (0)"` quando o parâmetro vem vazio (linhas 45–50). Provável: o parâmetro é obrigatório na tela.
- Para os dados da matrícula na data de emissão, esse relatório usa `Dados.pessoal.v1.historicoMatricula.buscaHistoricoMatricula(criterio: "(origem.id = X or id = X)", parametros: ["inicioVigencia": "yyyy-MM-ddT23:59:59"])` (linhas 123–125); a CAT faz o mesmo na v2 com `inicioVigencia <= '...T23:59:59'` no critério (linha 571).

### Empréstimos, margem consignável e eConsig

| Tema | Como é usado | Visto em |
|---|---|---|
| `emprestimos` | `matricula.id in`, `dataInicial >= yyyy-MM-dd` (sem aspas), `situacao in`, `numeroContrato in ('...')`, `ordenacao: "matricula.pessoa.nome asc"`. Campos: `pessoaJuridica` (financiador), `verba(banco, configuracoesEvento(codigo))`, `parcelas(numero, dataParcela, dataPagamento, valorParcela, situacao)`, `residuo`, `econsignado`; a matrícula tem `codigoMatriculaFormatado`. **`importa(conteudo:)` grava** | `relatorio-de-emprestimos` (linhas 44–73), `componente-importacao-emprestimos` (linha 7) |
| `margemConsignavel` | `competenciaMargem = 'yyyy-MM'` (com aspas) e `matricula.id in (...)` em lotes de 100 (`collate(100)`); `eventos(evento(codigo, descricao, tipo), valor)`, `valorMargem`, `dataValidade` | `relatorio-de-margem-consignavel` (linhas 41, 68–74) |
| `configuracaoMargemConsignavel` | quais eventos compõem a base (`eventos`) e quais são de empréstimo (`eventosEmprestimos`), `percentual`, `opcaoNegativa` | `econsig-pinheiral` (linha 57) |
| `verbaEmprestimo` | verbas de consignação por código da instituição concessora | `importacao-de-emprestimo-econsignado` (linha 2) |

- A seleção avançada vira lista de ids de matrícula assim: `fonteMatriculas.busca(campos: "id", parametros: [selecaoAvancada: "id in (${selecoes.join(',')})"])` (`relatorio-de-emprestimos`, linha 205). Com mais de 50 ids o relatório filtra em memória em vez de pôr no critério (linhas 63 e 78).
- O eConsignado casa a matrícula pelo campo `eSocial` da matrícula (`eSocial in ('...')`, lotes de 25: `importacao-de-emprestimo-econsignado`, linhas 16–19).

### Plano de saúde

| Tema | Como é usado | Visto em |
|---|---|---|
| `configuracaoPlanoSaude` | `id in (...)`, `ordenacao: "descricao asc"`; `empresa(razaoSocial, cnpj, numeroAns)`, `abrangenciaPlano`, `tipoSubsidio` | `relatorio-de-planos-de-saude` (linha 29), `componente-importacao-despesas-plano-saude` (linha 175) |
| `despesasPlanoSaude` | `matricula.id` e `competencia` com `Criterio` (texto `yyyy-MM`), `ordenacao: "competencia asc"`. Cada registro tem a lista `despesas(beneficiario, $tipo, valor, planoSaude(numeroContrato, carteiraIdentificacao, configuracao(descricao, empresa)))` | `relatorio-de-despesas-de-plano-de-saude` (linhas 36, 64–98, 105–113) |

- Esse relatório pede só `campos: "matricula(pessoa(id)), matricula(id)"` (linha 36) e depois lê `competencia`, `despesas` e `matricula.funcionario.cargo`. Provável: o tema devolve o registro inteiro mesmo assim. Não confie nisso num relatório novo: peça os campos.
- Descrição de enum: `despesa.$tipo.get("descricao")` e `linha.matricula.$tipo` (linhas 71, 93).

### Cursos e bolsa de estudo

| Tema | Como é usado | Visto em |
|---|---|---|
| `planejamentoCurso` | turma do curso: `curso.id in`, `id in`, período `dataFinal >= X and dataInicial <= Y` (datas sem aspas); `participantes(matricula, pessoaFisica, frequencia, nota, certificado)`, `cronogramas(instrutor, data, horaInicial, horaFinal, conteudo)`, vagas | `relatorio-de-cursos` (linhas 48–87) |
| `cargos` (rh.v1) | cargos com os cursos exigidos (`cursos(id, descricao, tipoCurso)`); não é o cadastro de cargos da Folha | `relatorio-de-cursos` (linha 69) |
| `curso`, `pessoaFisicaCurso` | cursos feitos pela pessoa: `pessoaFisica.id in (...)`, `curso(descricao, frequenciaMinima, instituicaoEnsino)`, `dataInicial/Final` | `pessoas-curso` (linhas 18–27) |
| `bolsaEstudos` | `pessoaFisica.id in`, `dataInicial >= yyyy-MM-dd`; instituição filtrada em memória; `bolsaAcompanhamento(serie, aprovado, periodoLetivo)` | `relacao-de-bolsas-de-estudo` (linhas 17–25) |

### Diárias e vale-transporte

| Tema | Como é usado | Visto em |
|---|---|---|
| `diaria` | `dataSolicitacao >= yyyy-MM-dd and dataSolicitacao <= ...`, `matricula.id in`; `destinos(distancia(...), meioTransporte, dataPartida, dataRetorno)`, `despesas(tipoDiaria, quantidade, valorUnitario, valorTotal)`, `finalidade`, `numeroControle` | `relacao-de-diarias` (linhas 48–59) |
| `despesasValeTransporte` | uma linha por trajeto; competência em `valeTransporteDespesa.competencia`. O exemplo **não filtra no critério**: busca tudo com a seleção avançada e filtra competência e rota em memória | `relacao-de-vales-transportes-rj` (linhas 36–45) |

### Vínculo, função gratificada e aposentadoria

| Tema | Como é usado | Visto em |
|---|---|---|
| `funcaoGratificada` | `criterio: "funcionario.id = <id da matrícula>"` (o campo chama `funcionario`, não `matricula`); `funcao(descricao)`, `dataInicial/Final`, `atoInicial/atoFinal(tipo, numeroOficial)` | `relatorio-de-funcoes-gratificadas` (linhas 33, 53) |
| `processoAposentadoriaPensao` | `instituidor.id = X`, seleção avançada em `parametros`; `matriculaSolicitante`, `servidorSolicitante(id, nome)`, `motivo`, `tipo`, `tipoCalculo`, `percentualProporcional`, `ato` | `relatorio-de-aposentadorias-e-pensoes` (linhas 32–44) |
| `pessoal.v2.cargo` | `buscaTodos(criterio: "origem.id is null and extinto = false", valorPadrao: false)` (só a versão original de cada cargo); vagas, remunerações, cursos, organogramas e áreas de atuação | `relatorio-de-cargos-e-salarios` (linhas 58–87) |
| `pessoal.v2.ocorrenciasDisciplinar` | `Criterio.onde('id').naoEhNulo()` + `dataOcorrencia` com `[formatacao: "data", delimitador: "'"]`; o filtro por funcionário no critério está comentado e é feito em memória | `relacao-de-ocorrencias-disciplinares-dos-funcionarios` (linhas 23–41) |

- Contrato temporário: `funcionario.vinculoEmpregaticio.vinculoTemporario` (filtrado em memória) e `funcionario(dataTerminoContratoTemporario, motivoContratoTemporario, hipoteseLegalContratoTemporario, prazoDeterminadoContratoTemporario, clausulaAssecuratoriaContratoTemporario)` (`relatorio-de-contratos-temporarios`, linhas 80 e 88).

## `Dados.pessoal` e `Dados.folha` no RH

- Os mesmos campos e regras da Folha (`conhecimento/folha/fontes.md`). Os mais usados: `pessoal.v2.pessoaFisica` (22 exemplos), `pessoal.v2.matriculas` (21), `pessoal.v2.afastamentos` (6), `pessoal.v2.entidade` (6, `buscaEntidade`), `pessoal.v2.historicoMatricula` (5).
- Nome social por linha (N+1): 16 fontes fazem `fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial")` (ex.: `relatorio-de-emprestimos`, linha 212). Mesma recomendação da Folha: traga junto ou monte um mapa.
- Seleção avançada: os relatórios do RH montam o texto `"id in (1, 2)"` e passam em `parametros: [selecaoAvancada: ...]` **no tema do RH** (atestados, acidentes, EPI, adicionais, aposentadorias), não só em `matriculas`.
- `folha.v2.remuneracoes.buscaComEventos` aparece em `relatorio-de-licenca-premio-ferias-premio-rj` (linha 165, com o evento `1` fixo na linha 169) e em `econsig-pinheiral` (linha 277). Competência com aspas, como na Folha.

### v1 × v2

- `pessoal.v1.matriculas`: a matrícula é procurada por `numero`/`contrato` separados (`importacao-de-emprestimo`, linhas 201–208). Na v2 é `codigoMatricula(numero, contrato, digitoVerificador)`.
- `pessoal.v1.entidade.buscaEntidade` é usada para o município (`comprovante-de-agendamento-de-consultas-exames`, linha 32); os outros usam `pessoal.v2.entidade` ou `suite.licenciamento.v1.entidades`.
- Nos temas `rh.v1`, a matrícula aninhada varia: `codigoMatriculaFormatado` (empréstimos, margem), `numero`/`contrato` direto (`gestaoPeriodoAquisitivo`, `valeTransporteDespesa.matricula.numero`) ou só `id`. Confira o tema em **Explorar fontes de dados** antes de pedir o campo.

## Armadilhas vistas nos exemplos (não copie)

- **Formato de data com `MM` na hora:** `parametros.pDataInicial.valor?.format("yyyy-MM-dd'T'hh:MM:ss")` (`relatorio-de-acidentes-de-trabalho`, linhas 26–27) põe o **mês** no lugar dos minutos e usa hora de 12h. Use `HH:mm:ss`.
- **`else (condição) { ... }`** em `relatorio-de-atestados` (linha 175): não é `else if`; o bloco do "menor que" roda em qualquer caso não coberto antes.
- `relatorio-de-c-a-t`, linha 354: `fonte.busca(filtro, campos: ...)` com o critério posicional, sem `criterio:`.
- `declaracao-de-tempo-de-servico-rj` busca a averbação pelo **nome** da pessoa (linha 154) e depois testa `iea.idPessoaFisica`, que não foi pedido em `campos` (linha 163).
- `takada` busca afastamentos com `"matricula.id = null and inicioAfastamento = null and fimAfastamento = null"` (linha 14): placeholders nunca preenchidos. É um rascunho de diagnóstico, não modelo.
