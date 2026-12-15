// Data de desligamento retroativa do eSocial (ticket 67984).
// Fica no calculo da rescisao (buscaCalculoRescisao), que nao traz matricula nem folha:
// 1) calculos do mesmo motivo, com data retroativa valida e mesma data de rescisao da matricula;
// 2) para cada candidato, a folha de rescisao da matricula e achada pelo filtro calculoId das remuneracoes.
buscarDataRetroativa = { mat ->
  resultado = ""
  idMotivo = mat.rescisao?.motivoRescisao?.id
  if (idMotivo && mat.rescisao?.data) {
    dataRescisaoMatricula = mat.rescisao.data.format("yyyy-MM-dd")
    candidatos = []
    calculos = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo", criterio: "motivoRescisao.id = " + idMotivo) ?: []
    calculos.each { c ->
      if (c.dataDesligamentoRetroativo && c.dataDesligamentoRetroativo.format("yyyy").toInteger() > 1900
          && c.dataRescisao && c.dataRescisao.format("yyyy-MM-dd") == dataRescisaoMatricula) {
        candidatos << c
      }
    }
    candidatos.each { c ->
      if (resultado == "") {
        folhas = Dados.folha.v2.remuneracoes.busca(campos: "id", criterio: "calculoId = " + c.id + " and matricula.id = " + mat.id + " and tipoProcessamento = 'RESCISAO'") ?: []
        if (folhas.size() > 0) {
          resultado = c.dataDesligamentoRetroativo.format("dd/MM/yyyy")
        }
      }
    }
  }
  return resultado
}


esquema = [
        //Entidade
        cnpjEntidade                    : Esquema.caracter,
        nomeEntidade                    : Esquema.caracter,
        enderecoEntidade                : Esquema.caracter,
        bairroEntidade                  : Esquema.caracter,
        cidadeEntidade                  : Esquema.caracter,
        ufEntidade                      : Esquema.caracter,
        cepEntidade                     : Esquema.caracter,
        cnaeEntidade                    : Esquema.caracter,
        cnpjTomadorObra                 : Esquema.caracter,

        //Trabalhador
        pisPasepTrabalhador             : Esquema.caracter,
        nomeTrabalhador                 : Esquema.caracter,
        enderecoTrabalhador             : Esquema.caracter,
        bairroTrabalhador               : Esquema.caracter,
        cidadeTrabalhador               : Esquema.caracter,
        siglaUfTrabalhador              : Esquema.caracter,
        cepTrabalhador                  : Esquema.caracter,
        ctpsCompletaTrabalhador         : Esquema.caracter,
        cpfTrabalhador                  : Esquema.caracter,
        dataNascimentoTrabalhador       : Esquema.caracter,
        nomePaiTrabalhador              : Esquema.caracter,
        nomeMaeTrabalhador              : Esquema.caracter,
        codigoMatricula                 : Esquema.caracter,
        
        //Dados do contrato
        tipoContrato                    : Esquema.caracter,
        causaAfastamentoContrato        : Esquema.caracter,
        remuneracaoMesAnteriorContrato  : Esquema.numero,
        dataAdmissaoContrato            : Esquema.caracter,
        dataAvisoPrevisoContrato        : Esquema.caracter,
        dataAfastamentoContrato         : Esquema.caracter,
        dataDesligamentoRetroativoContrato: Esquema.caracter,
        codigoAfastamentoContrato       : Esquema.caracter,
        pensaoAlimenticiaTrctContrato   : Esquema.numero,
        pensaoAlimenticiaFgtsContrato   : Esquema.numero,
        categoriaTrabalhadorContrato    : Esquema.caracter,
        codigoSindicalContrato          : Esquema.caracter,
        cnpjNomeEntidadeSindicalContrato: Esquema.caracter,
        camposRescisoriasList           : Esquema.lista(Esquema.objeto([
                descricaoCampoContrato: Esquema.caracter,
                tipoProvento          : Esquema.caracter,
                taxaContrato          : Esquema.numero,
                valorTotalContrato    : Esquema.numero
        ])),
        camposDeducaoList               : Esquema.lista(Esquema.objeto([
                descricaoCampo    : Esquema.caracter,
                tipoDesconto      : Esquema.caracter,
                taxaDesconto      : Esquema.numero,
                valorTotalDesconto: Esquema.numero
        ]))
]

//Lista de fonte de dados utilizado para relatório
fonte = Dados.dinamico.v2.novo(esquema)
pessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteEntidade = Dados.pessoal.v2.entidade
fonteMotivosRescisao = Dados.folha.v2.motivosRescisao
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteConfiguracaoTrct = Dados.folha.v2.configuracaoTrct
fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento
fonteParametrosGerais = Dados.folha.v2.parametrosGerais
fonteEventos = Dados.folha.v2.configuracaoEvento

//Variaveis Auxiliares
folhaRescisao = null
eventosFolhaLista = []
dadosTrabalhador = [:]
dadosContrato = [:]
dadosDeducao = [:]
camposRescisoriasLista = []
camposDeducaoLista = []
trct = []
trctDeducao = []
provisoesFeriasRescisao = []
dadosParametrosGerais = fonteParametrosGerais.buscaParametroCalculo(campos: "id, unidade", primeiro: true)
mEventos = [:]

// Parâmetro Seleção Avançada
contador = 0
percorrer(parametros.selecaoAvancadaMatricula.selecionados) {
    contador++
}
if (contador > 0) {
    selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoAvancada = "id in ($selecaoId)"
} else {
    filtroSelecaoAvancada = ''
}

contador = 0
percorrer(parametros.matriculas.selecionados) {
    contador++
}
if (contador > 0) {
    selecaoId = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoMatricula = selecaoId
} else {
    filtroSelecaoMatricula = ''
}

dataInicio = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor
processamento = parametros.processamento.selecionado

//Fim parâmetro
def init() {
    imprimir "Obtendo as configurações do TRCT da entidade"
    configuracaoTrct()
  
    imprimir "Obtendo os dados dos eventos"
    fonteEventos.busca(campos: "codigo, classificacao").each { itEvento ->
        mEventos[itEvento.codigo] = itEvento
    }

    imprimir "Obtendo os dados do empregador"
    camposEntidade = "id, endereco(logradouro(descricao, tipoLogradouro(descricao), municipio(nome, estado(sigla)), cep), numero, complemento, bairro(nome, municipio(nome, estado(sigla)))), cnpj, nome"
    fonteEntidade.buscaEntidade(campos: camposEntidade).each { entidade ->
        cnaeEmpregador = ''
        filtroManutencaoEstabelecimento = "entidade = " + entidade.id
        fonteManutencaoEstabelecimento.busca(criterio: filtroManutencaoEstabelecimento, campos: "encargosGeral(cnaePreponderante)").each { itemManutencao ->
            cnaeEmpregador = formatarCnaePreponderante(itemManutencao.encargosGeral.cnaePreponderante)
        }

        logradouro = entidade.endereco.logradouro.descricao
        nrLogradouro = entidade.endereco.numero
        tipoLogradouro = entidade.endereco.logradouro.tipoLogradouro.descricao
        complemento = entidade.endereco.complemento
        enderecoEntidadeAux = tipoLogradouro + ' ' + logradouro + ', ' + nrLogradouro + ', ' + complemento

        dadosEmpregador = [
                cnpj            : entidade.cnpj,
                nome            : entidade.nome,
                enderecoEntidade: enderecoEntidadeAux,
                bairro          : entidade.endereco.bairro.nome,
                municipio       : entidade.endereco.logradouro.municipio.nome,
                uf              : entidade.endereco.logradouro.municipio.estado.sigla,
                cep             : formatarCep(entidade.endereco.logradouro.cep),
                cnae            : cnaeEmpregador,
                cnpjTomadorObra : ''
        ]
    }

    criterioMatricula = retornaCriterioMatricula()
    camposMatriculas = "id,pessoa(endereco(logradouro(descricao, tipoLogradouro(descricao)), numero, complemento, bairro(nome, municipio(nome, uf)), cep), ctps, serieCtps, ufEmissaoCtps, id, pis, nome, cpf, dataNascimento), funcionario(vinculoEmpregaticio(sefip, vinculoTemporario, dataFinalObrigatoria), sindicato(sindicato(numero), cnpj, razaoSocial, id), quantidadeHorasMes, unidadePagamento, dataTerminoContratoTemporario), conselheiroTutelar(vinculoEmpregaticio(sefip), sindicato(sindicato(numero), id, cnpj, razaoSocial), naturezaAtividade, quantidadeHorasMes, unidadePagamento, dataTerminoContratoTemporario), rendimentoMensal, dataInicioContrato, rescisao(motivoRescisao(id), data), codigoMatricula.numero"
    dadosMatriculas = fonteMatriculas.busca(campos: camposMatriculas, criterio: criterioMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])
    dadosMatriculaAux = []

    percorrer(dadosMatriculas) { item -> dadosMatriculaAux << item }
    dadosMatriculaAux.forEach({ matricula ->
        initList()
        logradouro = matricula.pessoa.endereco.logradouro.descricao
        nrLogradouro = matricula.pessoa.endereco.numero
        complemento = matricula.pessoa.endereco.complemento
        tipoLogradouro = matricula.pessoa.endereco.logradouro.tipoLogradouro.descricao
        enderecoTrabalhador = tipoLogradouro + ' ' + logradouro + ', ' + nrLogradouro + ', ' + complemento
        ctpsTrabalhador = matricula.pessoa.ctps + ', ' + matricula.pessoa.serieCtps + ', ' + matricula.pessoa.ufEmissaoCtps
        nomeMae = retornaFiliacao(matricula,1)
        nomePai = retornaFiliacao(matricula,2)
        
      
        dadosTrabalhador.codigoMatricula = matricula.codigoMatricula.numero
        dadosTrabalhador.pis = matricula.pessoa.pis
        dadosTrabalhador.nome = matricula.pessoa.nome
        dadosTrabalhador.endereco = enderecoTrabalhador
        dadosTrabalhador.bairro = matricula.pessoa.endereco.bairro.nome
        dadosTrabalhador.municipio = matricula.pessoa.endereco.bairro.municipio.nome
        dadosTrabalhador.uf = matricula.pessoa.endereco.bairro.municipio.uf
        dadosTrabalhador.cep = formatarCep(matricula.pessoa.endereco.cep)
        dadosTrabalhador.ctps = ctpsTrabalhador
        dadosTrabalhador.cpf = formatarCpf(matricula.pessoa.cpf)
        dadosTrabalhador.dataNascimento = tratarDatasComAnoIncorreto(matricula.pessoa.dataNascimento.formatar('dd/MM/yyyy'))
        dadosTrabalhador.mae = nomeMae
        dadosTrabalhador.pai = nomePai
      
        categoriaTrabalhadorContrato = ""
        if (matricula.funcionario.vinculoEmpregaticio?.sefip?.size() > 0) { //$sefip
            categoriaTrabalhadorContrato = matricula.funcionario.vinculoEmpregaticio.$sefip.get('descricao')
        } else if(matricula.conselheiroTutelar.vinculoEmpregaticio?.sefip?.size() > 0) {
            categoriaTrabalhadorContrato = matricula.conselheiroTutelar.vinculoEmpregaticio.$sefip.get('descricao')
        }

        codigoSindicalContrato = ''
        //Tratamento campo 31
        if (matricula.funcionario.sindicato.sindicato.numero != '' || matricula.conselheiroTutelar.sindicato.sindicato.numero != '') {
            if (matricula.funcionario.sindicato.sindicato.numero != '') {
                codigoSindicalContrato = formatarCnpj(matricula.funcionario.sindicato.sindicato.numero)
            } else {
                codigoSindicalContrato = formatarCnpj(matricula.conselheiroTutelar.sindicato.sindicato.numero)
            }
        } else {
            if (matricula.funcionario.naturezaAtividade != 'RURAL' || matricula.conselheiroTutelar.naturezaAtividade != 'RURAL') {
                codigoSindicalContrato = '999.000.000.00000-3'
            }
        }

        //Tratamento campo 32
        if (matricula.funcionario.sindicato.id != 0 || matricula.conselheiroTutelar.sindicato.id != 0) {
            if (matricula.funcionario.sindicato.id != 0) {
                cnpjNomeEntidadeSindicalContrato = formatarCnpj(matricula.funcionario.sindicato.cnpj) + ' - ' + matricula.funcionario.sindicato.razaoSocial + '.'
            } else {
                cnpjNomeEntidadeSindicalContrato = formatarCnpj(matricula.conselheiroTutelar.sindicato.cnpj) + ' - ' + matricula.conselheiroTutelar.sindicato.razaoSocial + '.'
            }
        } else {
            cnpjNomeEntidadeSindicalContrato = '37.115.367/0035-00 - Ministério do Trabalho e Emprego - MTE.'
        }

        dadosContrato.remuneracaoMesAnteriorContrato = matricula.rendimentoMensal
        dadosContrato.dataAdmissaoContrato = tratarDatasComAnoIncorreto(matricula.dataInicioContrato.formatar('dd/MM/yyyy'))
        dadosContrato.categoriaTrabalhadorContrato = categoriaTrabalhadorContrato ? tratarCategoriaSefip(categoriaTrabalhadorContrato.substring(0, 2)) : categoriaTrabalhadorContrato
        dadosContrato.codigoSindicalContrato = codigoSindicalContrato
        dadosContrato.cnpjNomeEntidadeSindicalContrato = cnpjNomeEntidadeSindicalContrato
        dadosContrato.dataAfastamentoContrato = tratarDatasComAnoIncorreto(matricula.rescisao.data.formatar('dd/MM/yyyy'))
        dadosContrato.dataDesligamentoRetroativoContrato = buscarDataRetroativa(matricula)
        //Busca: dataAvisoPrevisoContratoContrato
        dadoRemuneracoes(matricula)
        //Busca: classificacaoHomolognet, codigoAfastamentoContrato, causaAfastamentoContrato
        dadoMotivoRecisao(matricula)
        //Busca: pensaoAlimenticiaFgtsContrato
        dadoDependentePessoaFisica(matricula)
        //Busca: tipoContrato
        campo21(matricula)

        //Campos 50 em diante.
        totalBruto = 0.00
        incrementaCampoVazio = 0

        createFieldRescisoria(eventosFolhaLista, trct, 'SALDO_SALARIO', createDescricaoRescisoria50(eventosFolhaLista, trct, matricula))
        createFieldRescisoria(eventosFolhaLista, trct, 'COMISSAO', '51 Comissões')
        createFieldRescisoria(eventosFolhaLista, trct, 'GRATIFICACAO', '52 Gratificação')

        criaCampoVerbasRescisoriasComTaxa('INSALUBRIDADE', trct, eventosFolhaLista)
        criaCampoVerbasRescisoriasComTaxa('PERICULOSIDADE', trct, eventosFolhaLista)
        criaCampoVerbasRescisoriasComTaxa('HORAS_ADICIONAL_NOTURNO', trct, eventosFolhaLista)
        criaCampoVerbasRescisoriasComTaxa('HORAS_EXTRAS', trct, eventosFolhaLista)

        createFieldRescisoria(eventosFolhaLista, trct, 'GORGETAS', '57 Gorjetas')
        createFieldRescisoria(eventosFolhaLista, trct, 'DSR', '58 Descanso Semanal Remunerado (DSR)')
        createFieldRescisoria(eventosFolhaLista, trct, 'DSR_REFLEXO', '59 Reflexo do DSR sobre Sálario Variável')
        createFieldRescisoria(eventosFolhaLista, trct, 'MULTA_ART_477_CLT', '60 Multa Art. 477, §  8º/CLT')
        createFieldRescisoria(eventosFolhaLista, trct, 'MULTA_ART_479_CLT', '61 Multa Art. 479')
        createFieldRescisoria(eventosFolhaLista, trct, 'SALARIO_FAMILIA', '62 Salário-família')

        createFieldRescisoria(eventosFolhaLista, trct, 'DECIMO_TERCEIRO_SALARIO_PROPORCIONAL', createDescricaoRescisoria63(eventosFolhaLista, trct))
        createFieldRescisoria(eventosFolhaLista, trct, 'DECIMO_TERCEIRO_SALARIO_PROPORCIONAL_EXER_ANTERIOR', '64.1 13º Salário-Exerc. - /12 avos')

        criaCampo65('FERIAS_PROPORCIONAIS', trct, eventosFolhaLista, matricula.rescisao.data)
        criaCampo66('FERIAS_VENCIDAS', trct, matricula.rescisao.data)
      	criaCampo67('FERIAS_VENCIDAS_REFLEXO', trct, matricula.rescisao.data)

        createFieldRescisoria(eventosFolhaLista, trct, 'UM_TERCO_FERIAS_VENCIDA', '68 Terço Constituc. de Férias')
        createFieldRescisoria(eventosFolhaLista, trct, 'AVISO_PREVIO_INDENIZADO', '69 Aviso-Prévio Indenizado')
        createFieldRescisoria(eventosFolhaLista, trct, 'DECIMO_TERC_SALA_AVISO_PREV_INDENIZADO', '70 13º Sálario (Aviso-Prévio Indenizado)')
        createFieldRescisoria(eventosFolhaLista, trct, 'FERIAS_AVISO_PREVIO_INDENIZADO', '71 Férias (Aviso-Prévio Indenizado)')
        createFieldRescisoria(eventosFolhaLista, trct, 'ABONO_GRAT_FERIAS_EXCEDENTE', '80 - Abono/Gratificação de Férias Excedente')
        createFieldRescisoria(eventosFolhaLista, trct, 'LICENCA_PREMIO_INDENIZADA', '84 - Licença-Prêmio Indenizada')
        createFieldRescisoria(eventosFolhaLista, trct, 'INDENIZACAO_INCENTIVO_DEMISSAO', '87 - Indenização a Título de Incentivo à Demissão')
        createFieldRescisoria(eventosFolhaLista, trct, 'ABONO_DESVINCULADO_SALARIO', '89 - Abonos Desvinculados do Salário')
        criaCampo95('OUTRAS_VERBAS_DEVIDAS_MES_AFASTAMENTO', eventosFolhaLista, trct)

        criaCampoRescisoria('', '', 0.00, 0.00)
        for (i = 0; i < (camposRescisoriasLista.size() % 3); i++) {
            criaCampoRescisoria('', '', 0.00, 0.00)
        }

        criaCampoRescisoria('', '', 0.00, 0.00)
        createFieldRescisoria(eventosFolhaLista, trct, 'AJUSTE_SALDO_DEVEDOR', '99 Ajuste do saldo devedor')
        createFieldRescisoria(eventosFolhaLista, trct, 'TOTAL_BRUTO', 'TOTAL BRUTO')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'PENSAO_ALIMENTICIA', '100 Pensão Alimentícia')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'ADIANTAMENTO_SALARIAL', '101 Adiantamento Salarial')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'ADIANTAMENTO_SALARIAL_DECIMO_TERC', '102 Adiantamento 13º Salário')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'AVISO_PREVIO_INDENIZADO_DESCONTADO', '103 Aviso Prévio Indenizado 0 dias')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'INDENIZACAO_ART_480_CLT', '104 Indenização Art. 480 CLT')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'EMPRESTIMO_CONSIGNADO', '105 Empréstimo em consignação')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'VALE_TRANSPORTE', '106 Vale Transporte')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'PREVIDENCIA_SOCIAL', '112.1 Previdência Social', "SEM_DECIMO")
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'PREVIDENCIA_SOCIAL', '112.2 Previdência Social - 13º Salário', "COM_DECIMO")
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'CONTRIB_PREVIDENCIA_COMPLEMENTAR', '113 - Contr. Previdência Complementar')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'IRRF', '114.1 IRRF', "SEM_DECIMO")
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'IRRF', '114.2 IRRF sobre 13º Salário', "COM_DECIMO")
        //        createFieldDeducao(eventosFolhaLista, trctDeducao, 'OUTROS_DESCONTOS', '115 - Outros descontos')
        criaCampoOutroDeducao('OUTROS_DESCONTOS', eventosFolhaLista, trctDeducao)
        for (i = 0; i < (camposDeducaoLista.size() % 3); i++) {
            createFieldDeducao(eventosFolhaLista, trctDeducao, 'evento', '')
        }

        createFieldDeducao(eventosFolhaLista, trctDeducao, 'evento', '')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'evento', '')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'TOTAL_DEDUCAO', 'TOTAL DEDUÇÕES')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'evento', '')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'evento', '')
        createFieldDeducao(eventosFolhaLista, trctDeducao, 'VALOR_LIQUIDO', 'VALOR LÍQUIDO')


        fonte.inserirLinha(
                //Entidade
                cnpjEntidade: formatarCnpj(dadosEmpregador.cnpj),
                nomeEntidade: dadosEmpregador.nome,
                enderecoEntidade: dadosEmpregador.enderecoEntidade,
                bairroEntidade: dadosEmpregador.bairro,
                cidadeEntidade: dadosEmpregador.municipio,
                ufEntidade: dadosEmpregador.uf,
                cepEntidade: dadosEmpregador.cep,
                cnaeEntidade: dadosEmpregador.cnae,
                cnpjTomadorObra: dadosEmpregador.cnpjTomadorObra,

                //Trabalhador
                pisPasepTrabalhador: formatarPisPasep(dadosTrabalhador.pis),
                nomeTrabalhador: dadosTrabalhador.nome,
                enderecoTrabalhador: dadosTrabalhador.endereco,
                bairroTrabalhador: dadosTrabalhador.bairro,
                cidadeTrabalhador: dadosTrabalhador.municipio,
                siglaUfTrabalhador: dadosTrabalhador.uf,
                cepTrabalhador: dadosTrabalhador.cep,
                ctpsCompletaTrabalhador: dadosTrabalhador.ctps,
                cpfTrabalhador: dadosTrabalhador.cpf,
                dataNascimentoTrabalhador: dadosTrabalhador.dataNascimento,
                nomePaiTrabalhador: dadosTrabalhador.pai,
                nomeMaeTrabalhador: dadosTrabalhador.mae,
                codigoMatricula: dadosTrabalhador.codigoMatricula,
                
                //Dados do contrato
                tipoContrato: dadosContrato.tipoContrato,
                causaAfastamentoContrato: dadosContrato.causaAfastamentoContrato,
                remuneracaoMesAnteriorContrato: dadosContrato.remuneracaoMesAnteriorContrato,
                dataAdmissaoContrato: dadosContrato.dataAdmissaoContrato,
                dataAvisoPrevisoContrato: dadosContrato.dataAvisoPrevisoContrato,
                dataAfastamentoContrato: dadosContrato.dataAfastamentoContrato,
                dataDesligamentoRetroativoContrato: dadosContrato.dataDesligamentoRetroativoContrato,
                codigoAfastamentoContrato: dadosContrato.codigoAfastamentoContrato,
                pensaoAlimenticiaTrctContrato: dadosContrato.pensaoAlimenticiaTrctContrato,
                pensaoAlimenticiaFgtsContrato: dadosContrato.pensaoAlimenticiaFgtsContrato,
                categoriaTrabalhadorContrato: dadosContrato.categoriaTrabalhadorContrato,
                codigoSindicalContrato: dadosContrato.codigoSindicalContrato,
                cnpjNomeEntidadeSindicalContrato: dadosContrato.cnpjNomeEntidadeSindicalContrato,
                camposRescisoriasList: camposRescisoriasLista,
                camposDeducaoList: camposDeducaoLista
        )
        initList()
    })
}


def createDescricaoRescisoria50(eventosFolhaLista, trct, matricula) {
    def competenciaFolha = converterYearmonthParaLocalDate(folhaRescisao.competencia)
    def primeiroDiaCompetencia = primeiroDiaCompetenciaFormatoAnoMesDia(competenciaFolha)
    def ultimoDiaCompetencia = ultimoDiaCompetenciaFormatoAnoMesDia(competenciaFolha)
    def qtdDiasMes = Datas.diferencaDias(primeiroDiaCompetencia, ultimoDiaCompetencia) + 1
    def eventosTrct = []
    def parteDesc = 0.00;
    def campoDescAux = 0.00;
    
  if (trct.size() > 0) {
        eventosTrct = trct.find { t -> t.tipoProvento.equals("SALDO_SALARIO") }?.eventos;
    }
    
    imprimir "eventosTrct: ${eventosTrct}"
  
    for (it in eventosTrct) {
        def eventoSelecionado = eventosFolhaLista.find { eventoFolha -> eventoFolha.codigoEvento == it.configuracaoEvento.codigoEvento }

        if (eventoSelecionado == null) { continue; }

        def vencimento = eventoSelecionado.tipo.equals("VENCIMENTO")
        def desconto = eventoSelecionado.tipo.equals("DESCONTO")
        def classificacaoEventosFaltas = eventoSelecionado.classificacaoEvento.equals("FALTAS") || eventoSelecionado.classificacaoEvento.equals("FALTADSR")
        def horas = eventoSelecionado.parametrosEvento.unidade.equals("HORAS");
        def automatico = eventoSelecionado.parametrosEvento.unidade.equals("AUTOMATICO");
        def dias = eventoSelecionado.parametrosEvento.unidade.equals("DIAS");
        def horasAutomaticoDias = horas || automatico || dias;
        def parametroTrabalharHoras = dadosParametrosGerais.unidade.equals("HORAS");
        def quantidadeHoraMesMatricula = 0
        def unidadePagamentoMensalista = false

        if (matricula.funcionario.quantidadeHorasMes != 0) {
            quantidadeHoraMesMatricula = matricula.funcionario.quantidadeHorasMes
        } else {
            quantidadeHoraMesMatricula = matricula.conselheiroTutelar.quantidadeHorasMes
        }

        if (matricula.funcionario.unidadePagamento != '') {
            unidadePagamentoMensalista = matricula.funcionario.unidadePagamento.equals("MENSALISTA")
        } else {
            unidadePagamentoMensalista = matricula.conselheiroTutelar.unidadePagamento.equals("MENSALISTA")
        }

        if ((vencimento || desconto) && (classificacaoEventosFaltas) && (horasAutomaticoDias)) {
            if ((horas || automatico) && parametroTrabalharHoras) {
                parteDesc += (eventoSelecionado.valorReferencia / quantidadeHoraMesMatricula)
                if (unidadePagamentoMensalista) {
                    parteDesc = parteDesc * 30
                } else {
                    parteDesc = parteDesc * qtdDiasMes
                }
            } else {
                parteDesc += eventoSelecionado.valorReferencia
            }
            if (vencimento) {
                parteDesc = parteDesc * 1
            } else if (desconto) {
                parteDesc = parteDesc * -1
            }
        }
      
        imprimir "parteDesc: "+parteDesc
        imprimir 'horasAutomaticoDias: '+horasAutomaticoDias
        imprimir 'parametroTrabalharHoras: '+parametroTrabalharHoras
        imprimir 'unidadePagamentoMensalista: '+unidadePagamentoMensalista
        imprimir 'qtdDiasMes: '+qtdDiasMes
        imprimir 'automatico: '+automatico
        imprimir 'horas: '+horas
        imprimir 'idFolha: '+folhaRescisao.id
        
      if (horasAutomaticoDias) {
            def filtroRemuneracoes = "base.classificacao = 'PAGA_PROPORCIONAL'"
            fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: filtroRemuneracoes, campos: "codigoEvento, valor", parametros: ["idFolha": folhaRescisao.id]).each { bases ->
                def eventoMapeado = mEventos[bases.codigoEvento]
              
                if (!eventoMapeado.classificacao.equals("FALTAS") && !eventoMapeado.classificacao.equals("FALTADSR")) {
                    campoDescAux += bases.valor
                }
                
                imprimir "campoDescAux: ${campoDescAux}"
            }

            if ((horas || automatico) && parametroTrabalharHoras) {
                campoDescAux = campoDescAux / quantidadeHoraMesMatricula
                if (unidadePagamentoMensalista) {
                    campoDescAux = campoDescAux * 30
                } else {
                    campoDescAux = campoDescAux * qtdDiasMes
                }
            }

            if (vencimento) {
                campoDescAux = campoDescAux * 1
            } else if (desconto) {
                campoDescAux = campoDescAux * -1
            }
        }
        imprimir "campoDescAux: "+campoDescAux
        campoDescAux += parteDesc
        imprimir "campoDescAux: "+campoDescAux
    }
  
    def mensagem = "50 Saldo de Salário " + Numeros.arredonda(campoDescAux,0) + "/dias (líquido de " + Numeros.arredonda(parteDesc,0) + "/faltas e DSR)"
    return mensagem
}

def createDescricaoRescisoria63(eventosFolhaLista, trct) {
    def eventosTrct = null
    eventosTrct = trct.find { t -> t.tipoProvento.equals("DECIMO_TERCEIRO_SALARIO_PROPORCIONAL") }
    if (eventosTrct == null) {
        return "63 13º Salário Proporcional /12 avos"
    }

    def campoDescAux = 0;
    for (it in eventosTrct.eventos) {
        def eventoSelecionado = eventosFolhaLista.find { eventoFolha -> eventoFolha.codigoEvento == it.configuracaoEvento.codigoEvento }
        if (eventoSelecionado == null) {
            continue;
        }

        if (campoDescAux < eventoSelecionado.valorReferencia) {
            campoDescAux = eventoSelecionado.valorReferencia
        }
    }
    def mensagem = "63 13º Salário Proporcional " + Numeros.inteiro(campoDescAux.toString()) + "/12 avos"
    return mensagem;
}

def criaCampo65(tipoEvento, listaConfigTrct, eventosFolhaRescisao, dataRescisaoMatricula) {
    def descricaoCampo
    def configTrct = listaConfigTrct.find({ it.tipoProvento == tipoEvento })
    if (configTrct == null) {
        descricaoCampo = montaDescricaoCampoVarbasRescisoriasComAvos(tipoEvento, null)
        return criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, 0.00)
    }

    def avos = 0
    def periodoAquisitivoFeriasAnoRescisao = provisoesFeriasRescisao.find({
        it.periodoAquisitivo.dataInicial <= dataRescisaoMatricula && it.periodoAquisitivo.dataFinal >= dataRescisaoMatricula
    })?.periodoAquisitivo

    if (periodoAquisitivoFeriasAnoRescisao != null) {
        def diasFeriasPagosRescisao = periodoAquisitivoFeriasAnoRescisao.diasAdquiridos - periodoAquisitivoFeriasAnoRescisao.diasAnuladosRescisao
        avos = Math.round(diasFeriasPagosRescisao / 2.5)
    }

    def valor = 0.00;
    for (eventoConfigTrct in configTrct.eventos) {
        for (evento in eventosFolhaRescisao) {
            if (eventoConfigTrct.configuracaoEvento.codigoEvento == evento.codigoEvento) {
                valor += evento.valorCalculado
            }
        }
    }

    descricaoCampo = montaDescricaoCampoVarbasRescisoriasComAvos(tipoEvento, avos)
    return criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, valor)
}

def criaCampo66(tipoEvento, listaConfigTrct, dataRescisaoMatricula) {
    imprimir "tipoEvento: " + tipoEvento
    def configTrct = [:]
    listaConfigTrct.each { it ->

        if (it.tipoProvento == tipoEvento) {
            imprimir "Imprimir : " + it
            configTrct = it;
        }
    }

    if (configTrct == null) {
        criaCampoRescisoria('66.1 Férias Venc. Per. Aquis. à', tipoEvento, 0.00, 0.00)
    }

    def descricaoCampo = ''
    def eventosConfigTrct = configTrct.eventos.collect { it.configuracaoEvento.codigoEvento }

    def periodosAquisitivosFeriasVencidas = []
    if (configTrct != null) {
        periodosAquisitivosFeriasVencidas = provisoesFeriasRescisao.findAll({
            return /*(it.periodoAquisitivo.dataFinal < dataRescisaoMatricula) &&*/ (eventosConfigTrct.contains(it.eventoCodigo.toLong()))
        })
    }

    if (periodosAquisitivosFeriasVencidas.isEmpty() || configTrct == null) {
        descricaoCampo = montaDescricaoCampoVarbasRescisoriasComPeriodo(tipoEvento, null, null, null)
        criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, 0.00)
        return
    }
    def campos = []
    def chave = [:]
    for (periodoAquisitivoFeriasAnoRescisao in periodosAquisitivosFeriasVencidas) {
        def variavel = periodoAquisitivoFeriasAnoRescisao.periodoAquisitivo.dataInicial;

        if (chave[("${variavel}".toString())] == null) {

            def objeto = [
                    dataInicial: periodoAquisitivoFeriasAnoRescisao.periodoAquisitivo.dataInicial,
                    dataFinal  : periodoAquisitivoFeriasAnoRescisao.periodoAquisitivo.dataFinal,
                    valorTotal : Numeros.arredonda(periodoAquisitivoFeriasAnoRescisao.valorCalculado,2)
            ]
            chave << [("${variavel}".toString()): objeto]

        } else {

            chave[("${variavel}".toString())].valorTotal += Numeros.arredonda(periodoAquisitivoFeriasAnoRescisao.valorCalculado,2)
        }
    }

    chave.each() { key, value ->
        campos << [dataInicial: value.dataInicial, dataFinal: value.dataFinal, valor: value.valorTotal]
    }

    if (campos.size() > 1) {
        campos.eachWithIndex { campo, index ->
            descricaoCampo = montaDescricaoCampoVarbasRescisoriasComPeriodo(tipoEvento, campo.dataInicial, campo.dataFinal, index)
            criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, campo.valor)
        }
        return
    }

    descricaoCampo = montaDescricaoCampoVarbasRescisoriasComPeriodo(tipoEvento, campos[0].dataInicial, campos[0].dataFinal, null)
    return criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, campos[0].valor)
}

def criaCampoVerbasRescisoriasComTaxa(tipoEvento, listaConfigTrct, eventosFolhaRescisao) {
    def descricaoCampo
    def configTrct = listaConfigTrct.find({ it.tipoProvento == tipoEvento })
    if (configTrct == null) {
        descricaoCampo = montaDescricaoCampoVarbasRescisoriasComTaxa(tipoEvento, null, null)
        return criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, 0.00)
    }

    def campos = []
    for (evento in eventosFolhaRescisao) {
        for (eventoConfigTrct in configTrct.eventos) {
            if (eventoConfigTrct.configuracaoEvento.codigoEvento == evento.codigoEvento) {
                campos << [
                        taxa : evento.parametrosEvento.taxa,
                        valor: evento.valorCalculado
                ]
            }
        }
    }

    if (campos.isEmpty()) {
        descricaoCampo = montaDescricaoCampoVarbasRescisoriasComTaxa(tipoEvento, null, null)
        return criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, 0.00)
    }

    if (campos.size() > 1) {
        return campos.eachWithIndex { campo, index ->
            descricaoCampo = montaDescricaoCampoVarbasRescisoriasComTaxa(tipoEvento, campo.taxa, index)
            criaCampoRescisoria(descricaoCampo, tipoEvento, campo.taxa, campo.valor)
        }
    }

    descricaoCampo = montaDescricaoCampoVarbasRescisoriasComTaxa(tipoEvento, campos[0].taxa, null)
    return criaCampoRescisoria(descricaoCampo, tipoEvento, campos[0].taxa, campos[0].valor)
}

def montaDescricaoCampoVarbasRescisoriasComPeriodo(tipoEvento, dataInicial, dataFinal, indice) {
    def indiceDescricao = indice ? ".${indice + 1}" : ".1"
    def dtInicialFormatada = dataInicial ? dataInicial.formatar("dd/MM/yyyy") : ""
    def dtFinalFormatada = dataFinal ? dataFinal.formatar("dd/MM/yyyy") : ""

    return [
            "FERIAS_VENCIDAS": "66${indiceDescricao} Férias Venc. Per. Aquis. ${dtInicialFormatada} à ${dtFinalFormatada}",
    ][tipoEvento] ?: ""
}

def montaDescricaoCampoVarbasRescisoriasComTaxa(tipoEvento, taxa, indice) {
    def taxaDescricao = taxa ?: ""
    def indiceDescricao = indice ? ".${indice + 1}" : ""

    return [
            "INSALUBRIDADE"          : "53${indiceDescricao} Adic. de Insalubridade ${taxaDescricao}%",
            "PERICULOSIDADE"         : "54${indiceDescricao} Adic. de Periculosidade ${taxaDescricao}%",
            "HORAS_ADICIONAL_NOTURNO": "55${indiceDescricao} Adic. Noturno ${taxaDescricao}%",
            "HORAS_EXTRAS"           : "56${indiceDescricao == "" ? ".1" : indiceDescricao} Horas Extras horas a ${taxaDescricao - 100}% ",
    ][tipoEvento] ?: ""
}

def montaDescricaoCampoVarbasRescisoriasComAvos(tipoEvento, avos) {
    def avosDescricao = avos ?: ""

    return [
            "FERIAS_PROPORCIONAIS": "65 Férias Proporcionais ${avosDescricao}/12 avos",
    ][tipoEvento] ?: ""
}

def createFieldDeducao(eventosFolhaLista, trctDeducaoLista, evento, descricao, eventoCompartilhado = "") {
    def retornaValorDefault = true
    def descricaoCampoContrato = ''
    def tipoProvento = ''
    def taxaContrato = 0.00
    def valorTotalContrato = 0.00

    if (evento != "evento") {
        trctDeducaoLista.forEach({ itemTrct ->
            if (itemTrct.tipoDesconto == evento) {
                itemTrct.eventos.forEach({ itemEvento ->
                    def folhaEvento = eventosFolhaLista.find { it.codigoEvento == itemEvento.configuracaoEvento.codigoEvento }
                    if (folhaEvento == null) return;

                    def possuiMesmoCodigoEvento = itemEvento.configuracaoEvento.codigoEvento == folhaEvento.codigoEvento

                    switch (evento) {
                        case "IRRF":
                            if ("SEM_DECIMO".equals(eventoCompartilhado)) {
                                if ("IRRF".equals(folhaEvento.classificacaoEvento.toString()) && possuiMesmoCodigoEvento) {
                                    descricaoCampoContrato = descricao
                                    if (itemTrct.tipoDesconto == evento) {
                                        tipoProvento = evento
                                        taxaContrato = folhaEvento.parametrosEvento.taxa
                                        valorTotalContrato += folhaEvento.valorCalculado
                                        retornaValorDefault = false
                                    }
                                }
                            } else if ("COM_DECIMO".equals(eventoCompartilhado)) {
                                if ("IRRF13SAL".equals(folhaEvento.classificacaoEvento.toString()) && possuiMesmoCodigoEvento) {
                                    descricaoCampoContrato = descricao
                                    if (itemTrct.tipoDesconto == evento) {
                                        tipoProvento = evento
                                        taxaContrato = folhaEvento.parametrosEvento.taxa
                                        valorTotalContrato += folhaEvento.valorCalculado
                                        retornaValorDefault = false
                                    }
                                }
                            }
                            break;
                        case "PREVIDENCIA_SOCIAL":
                            if ("SEM_DECIMO".equals(eventoCompartilhado)) {
                              listaPrevidencias = ["INSS", "FUNDPREV", "FUNDFIN", "PREVCOMPL", "FUNDASS"]
                                    if (listaPrevidencias.contains(folhaEvento.classificacaoEvento.toString()) && possuiMesmoCodigoEvento) {
                                    descricaoCampoContrato = descricao
                                    if (itemTrct.tipoDesconto == evento) {
                                        tipoProvento = evento
                                        taxaContrato = folhaEvento.parametrosEvento.taxa
                                        valorTotalContrato += folhaEvento.valorCalculado
                                        retornaValorDefault = false
                                    }
                                }
                            } else if ("COM_DECIMO".equals(eventoCompartilhado)) {
                               listaPrevidencias = ["INSS13SAL", "FUNDPREV13SAL", "FUNDFIN13SAL", "PREVCOMPL13SAL", "FUNDASS13SAL"]
                                if (listaPrevidencias.contains(folhaEvento.classificacaoEvento.toString()) && possuiMesmoCodigoEvento) {
                                    descricaoCampoContrato = descricao
                                    if (itemTrct.tipoDesconto == evento) {
                                        tipoProvento = evento
                                        taxaContrato = folhaEvento.parametrosEvento.taxa
                                        valorTotalContrato += folhaEvento.valorCalculado
                                        retornaValorDefault = false
                                    }
                                }
                            }
                            break;
                        default:
                            if (possuiMesmoCodigoEvento) {
                                descricaoCampoContrato = descricao
                                if (itemTrct.tipoDesconto == evento) {
                                    tipoProvento = evento
                                    taxaContrato = folhaEvento.parametrosEvento.taxa
                                    valorTotalContrato += folhaEvento.valorCalculado
                                    retornaValorDefault = false
                                }
                            }
                            break;
                    }

                    if (!retornaValorDefault && descricaoCampoContrato != '') {
                        criaCampoDeducao(descricaoCampoContrato, tipoProvento, taxaContrato, valorTotalContrato)
                        descricaoCampoContrato = ''
                        tipoProvento = ''
                        taxaContrato = 0.00
                        valorTotalContrato = 0.00
                    }
                })
            }
        })
    }

    if (evento == 'TOTAL_DEDUCAO') {
        totalBruto = 0.00
        if (camposDeducaoLista.size() > 0) {
            for (int i = 0; i < camposDeducaoLista.size(); i++) {
                imprimir "camposDeducaoLista.get(i): " + camposDeducaoLista.get(i)
                totalBruto += camposDeducaoLista.get(i).valorTotalDesconto
            }
        }
        criaCampoDeducao(descricao, evento, 0.00, totalBruto)

        retornaValorDefault = false
    }

    if (evento == 'VALOR_LIQUIDO') {
        totalLiquido = 0.00
        for (int i = 0; i < camposRescisoriasLista.size(); i++) {
            if (camposRescisoriasLista.get(i).tipoProvento == 'TOTAL_BRUTO') {
                for (int j = 0; j < camposDeducaoLista.size(); j++) {
                    if (camposDeducaoLista.get(j).tipoDesconto == 'TOTAL_DEDUCAO') {
                        totalLiquido = camposRescisoriasLista.get(i).valorTotalContrato - camposDeducaoLista.get(j).valorTotalDesconto
                    }
                }
            }
        }
        criaCampoDeducao(descricao, evento, 0.00, totalLiquido)
        retornaValorDefault = false
    }

    if (retornaValorDefault) {
        criaCampoDeducao(descricao, evento, 0.00, 0.00)
    }
}

def criaCampoDeducao(descricaoCampo, tipoDesconto, taxaDesconto, valorTotalDesconto) {
    camposDeducaoLista << [
            descricaoCampo    : descricaoCampo,
            tipoDesconto      : tipoDesconto,
            taxaDesconto      : taxaDesconto,
            valorTotalDesconto: valorTotalDesconto
    ]
}

def createFieldRescisoria(eventosFolhaLista, trct, evento, descricao) {
    def retornaValorDefault = true
    def descricaoCampoContrato = ''
    def tipoProvento = ''
    def taxaContrato = 0.00
    def valorTotalContrato = 0.00

    if (evento != '') {
        trct.forEach({ itemTrct ->
            if (itemTrct.tipoProvento == evento) {
                itemTrct.eventos.forEach({ itemEvento ->
                    eventosFolhaLista.forEach({ folhaEvento ->
                        descricaoCampoContrato = alteraDescricaoEvento(tipoProvento, folhaEvento) ? alteraDescricaoEvento(evento, folhaEvento) : descricao
                        if (itemEvento.configuracaoEvento.codigoEvento == folhaEvento.codigoEvento) {
                            tipoProvento = evento
                            taxaContrato = folhaEvento.parametrosEvento.taxa
                            valorTotalContrato += folhaEvento.valorCalculado
                            retornaValorDefault = false
                        }
                    })
                })
                if (!retornaValorDefault) {
                    criaCampoRescisoria(descricaoCampoContrato, tipoProvento, taxaContrato, valorTotalContrato)
                    retornaValorDefault = false
                }

                descricaoCampoContrato = ''
                tipoProvento = ''
                taxaContrato = 0.00
                valorTotalContrato = 0.00
            }
        })
    }

    if (evento == 'TOTAL_BRUTO') {
        totalBruto = 0.00
        for (int i = 0; i < camposRescisoriasLista.size(); i++) {
            totalBruto += camposRescisoriasLista.get(i).valorTotalContrato
        }
        criaCampoRescisoria(descricao, evento, 0.00, totalBruto)
        retornaValorDefault = false
    }

    if (retornaValorDefault) {
        criaCampoRescisoria(descricao, evento, 0.00, 0.00)
    }
}

def criaCampoRescisoria(descricaoCampo, tipoEvento, taxaContrato, valorTotalContrato) {
    camposRescisoriasLista << [
            descricaoCampoContrato: descricaoCampo.toString(),
            tipoProvento          : tipoEvento,
            taxaContrato          : taxaContrato,
            valorTotalContrato    : valorTotalContrato
    ]
}

def initList() {
    dadosTrabalhador = [
            pis           : '',
            nome          : '',
            endereco      : '',
            bairro        : '',
            municipio     : '',
            uf            : '',
            cep           : '',
            ctps          : '',
            cpf           : '',
            dataNascimento: '',
            mae           : ''
    ]

    dadosContrato = [
            tipoContrato                    : '',
            causaAfastamentoContrato        : '',
            remuneracaoMesAnteriorContrato  : '',
            dataAdmissaoContrato            : '',
            dataAvisoPrevisoContrato        : '',
            dataAfastamentoContrato         : '',
            dataDesligamentoRetroativoContrato: '',
            codigoAfastamentoContrato       : '',
            pensaoAlimenticiaTrctContrato   : 0.00,
            pensaoAlimenticiaFgtsContrato   : 0.00,
            categoriaTrabalhadorContrato    : '',
            codigoSindicalContrato          : '',
            cnpjNomeEntidadeSindicalContrato: '',
    ]

    dadosDeducao = [
            pensaoAlimenticiaDeducao              : 0.00,
            adiantamentoSalarialDeducao           : 0.00,
            adiantamentoDecimoTerceiroDeducao     : 0.00,
            avisoPrevioIndenizadoDeducao          : 0.00,
            previdenciaSocialDeducao              : 0.00,
            previdenciaSocialDecimoTerceiroDeducao: 0.00,
            irrfDeducao                           : 0.00,
            irrfDecimoTerceiroDeducao             : 0.00,
            totalDeducoesDeducao                  : 0.00,
            valorLiquidoDeducao                   : 0.00,
    ]

    camposRescisoriasLista = []
    camposDeducaoLista = []
    folhaRescisao = null
    eventosFolhaLista = []
    provisoesFeriasRescisao = []
}

//Funções de manipulação de dados
def alteraDescricaoEvento(evento, folhaEvento) {
    taxa = folhaEvento.parametrosEvento.taxa
    valorReferencia = folhaEvento.valorReferencia
    if (taxa == 0.00 || taxa == null) {
        taxa = ''
    }
    if (valorReferencia == 0.00 || valorReferencia == '' || valorReferencia == null) {
        valorReferencia = ''
    }

    mapaDescricaoFormatado = [
            'INSALUBRIDADE'          : '53 Adic. de Insalubridade ' + taxa + ' %',
            'PERICULOSIDADE'         : '54 Adic. de Periculosidade ' + taxa + ' %',
            'HORAS_ADICIONAL_NOTURNO': '55 Adic. Noturno ' + taxa + ' %',
            'FERIAS_PROPORCIONAIS'   : '65 Férias Proporcionais ' + valorReferencia + ' /12 avos',
            'FERIAS_VENCIDAS'        : '66.1 Férias Venc. Per. Aquis. 01/01/2015 à 31/12/2015',
      		'FERIAS_VENCIDAS_REFLEXO': '67.1 Férias Venc. Reflexo Per. Aquis. 01/01/2015 à 31/12/2015'
    ]

    return mapaDescricaoFormatado[evento] ? mapaDescricaoFormatado[evento] : ''
}

def retornaFiliacao(matricula, tipo) {
    nome = ""
    idPessoaFisicaFiliacao = matricula.pessoa.id
    percorrer(pessoaFisica.buscaFiliacao(campos: "id,nome, tipoFiliacao", parametros: [pessoaFisicaId: idPessoaFisicaFiliacao])) { filiacao ->
        if (filiacao.tipoFiliacao.toString() == "MAE" && tipo == 1 ) {nome = filiacao.nome;}
        if (filiacao.tipoFiliacao.toString() == "PAI" && tipo == 2 ) {nome = filiacao.nome;}
    }
    return nome;
}

def retornaCriterioMatricula() {
    if (dataInicio == null) {
        reuturn null;
    }

    def filtroBase = Criterio.onde('rescisao.data').maiorOuIgualQue(dataInicio, [formatacao: 'yyyy-MM-dd'])
            .e('tipo').igual('FUNCIONARIO')
            .e('rescisao.data').menorOuIgualQue(dataFinal, [formatacao: 'yyyy-MM-dd'])
    if (filtroSelecaoMatricula != "") {
        return filtroBase.e('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
    }
    return filtroBase
}

def dadoRemuneracoes(matricula) {
    def criterio = Criterio.onde('matricula.id').igual(matricula.id)
            .e('tipoProcessamento').igual('RESCISAO')
            .e('subTipoProcessamento').igual(processamento.toString())
    camposRemu = "codigoMatricula(numero, contrato, digitoVerificador), parametrosCalculoRescisao(dataPagamento, motivoRescisao, classificacaoSefip, dataAvisoPrevio, tipoAvisoPrevio, avisoPrevioIndenizado, dataDesligamento, depositoMesAnterior, consideraAvosPerdidos, trabalhouDiaRescisao, reporVaga), parametrosCalculoFerias(folhasInternasFerias(id, competencia, totalBruto, totalDesconto, totalLiquido, diasGozo), dataPagamento, pagarUmTercoIntegral, dataInicioGozo, dataFimGozo, diasGozo, diasAbono, dataInicioPeriodoAquisitivoFerias, dataFinalPeriodoAquisitivoFerias, faltasEnquadradas, diasAdquiridos, faltasNaoJustificadas, faltasProporcionais, saldoDias, diasDireito, pagarDecimoTerceiro, anoPagarDecimoTerceiro, consideraAvosPerdidos), parametrosCalculoDecimoTerceiro(dataPagamento, ano, consideraAvosPerdidos), pagamentoFeriasRescisao(periodoAquisitivo(movimentacoes(id, tipo, dataMovimento, quantidade), id, situacao, dataInicial, dataFinal, competenciaFechamentoProvisao, faltasBrutas, faltasEnquadradas, faltas, diasAdquiridos, cancelados, diasAnuladosRescisao, suspensos, saldo, pagou1TercoIntegral, dataHoraUltimaRemodelagem), id, eventoDescricao, eventoCodigo, valorReferencia, valorCalculado, compoeMediaVantagem), id, tipoProcessamento, subTipoProcessamento, competencia, dataPagamento, dataFechamento, totalBruto, totalDesconto, totalAvosAdquiridos, saldoFgts, valorLiquido"
    def dadosFonteRemuneracoes = fonteRemuneracoes.busca(campos: camposRemu, criterio: criterio).collect{it}
    imprimir "criterio: " + criterio
    imprimir "dadosFonteRemuneracoes: " + dadosFonteRemuneracoes
    for (dadosRemuneracoes in dadosFonteRemuneracoes) {
        folhaRescisao = dadosRemuneracoes
        dadosRemuneracoes.pagamentoFeriasRescisao.each { provisoesFeriasRescisao << it }
        dadosContrato.dataAvisoPrevisoContrato = tratarDatasComAnoIncorreto(dadosRemuneracoes.parametrosCalculoRescisao.dataAvisoPrevio.formatar('dd/MM/yyyy'))

        percorrerEventosFolhas(dadosRemuneracoes)
    }
}

def percorrerEventosFolhas(folha) {
    camposEventos = "lancamentoEvento(id, dataInicial, dataFinal, parcelas), parametrosEvento(id, classificacao, taxa, unidade, compoemHorasMes, mensalIntegral, mensalAdiantamento, feriasIntegral, decimoTerceiroIntegral, decimoTerceiroAdiantamento, rescisaoIntegral), id, replicado, tipo, classificacaoEvento, lancamentoVariavel, valorReferencia, valorCalculado, codigoEvento, descricaoEvento"
    fonteRemuneracoes.buscaEventosDaFolha(campos: camposEventos, parametros: ["idFolha": folha.id]).each { it ->
        eventosFolhaLista << it
    }
}

def configuracaoTrct() {
    def listEventoFolha = [
            'SALDO_SALARIO', 'COMISSAO', 'GRATIFICACAO', 'INSALUBRIDADE', 'PERICULOSIDADE', 'HORAS_ADICIONAL_NOTURNO',
            'HORAS_EXTRAS', 'GORGETAS', 'DSR', 'DSR_REFLEXO', 'MULTA_ART_477_CLT', 'MULTA_ART_479_CLT', 'SALARIO_FAMILIA',
            'DECIMO_TERCEIRO_SALARIO_PROPORCIONAL', 'DECIMO_TERCEIRO_SALARIO_PROPORCIONAL_EXER_ANTERIOR',
            'FERIAS_PROPORCIONAIS', 'FERIAS_VENCIDAS', 'UM_TERCO_FERIAS_VENCIDA', 'AVISO_PREVIO_INDENIZADO',
            'DECIMO_TERC_SALA_AVISO_PREV_INDENIZADO', 'FERIAS_AVISO_PREVIO_INDENIZADO', 'AJUSTE_SALDO_DEVEDOR',
            'ABONO_DESVINCULADO_SALARIO', 'ABONO_GRAT_FERIAS_EXCEDENTE', 'LICENCA_PREMIO_INDENIZADA','INDENIZACAO_INCENTIVO_DEMISSAO' ,'OUTRAS_VERBAS_DEVIDAS_MES_AFASTAMENTO',
      		'FERIAS_VENCIDAS_REFLEXO'
    ]

    def eventoDeducaoFolha = [
            'VALE_TRANSPORTE', 'PENSAO_ALIMENTICIA', 'ADIANTAMENTO_SALARIAL',
            'ADIANTAMENTO_SALARIAL_DECIMO_TERC', 'AVISO_PREVIO_INDENIZADO_DESCONTADO',
            'PREVIDENCIA_SOCIAL', 'IRRF', 'OUTROS_DESCONTOS', 'CONTRIB_PREVIDENCIA_COMPLEMENTAR','EMPRESTIMO_CONSIGNADO', 'INDENIZACAO_ART_480_CLT'
    ]

    fonteConfiguracaoTrct.busca(campos: "eventos(configuracaoEvento(id, descricao, classificacao, codigoEvento), id), id, tipoProvento, tipoDesconto").each { itemTrct ->
        if (listEventoFolha.contains(itemTrct.tipoProvento)) {
            trct << itemTrct
        } else if (eventoDeducaoFolha.contains(itemTrct.tipoDesconto)) {
            trctDeducao << itemTrct
        }
    }
}

def dadoMotivoRecisao(matricula) {
    criterioMotivo = Criterio.onde('id').igual(matricula.rescisao.motivoRescisao.id)
    fonteMotivosRescisao.busca(criterio: criterioMotivo, campos: "classificacaoHomolognet").each { motivo ->
        homolognet = motivo.$classificacaoHomolognet != '' ? motivo.$classificacaoHomolognet.get('descricao') : ''
        dadosContrato.codigoAfastamentoContrato = homolognet != '' ? homolognet.substring(0, 3) : ''
        dadosContrato.causaAfastamentoContrato = homolognet != '' ? homolognet.substring(6, homolognet.length()) : ''
    }
}

def dadoDependentePessoaFisica(matricula) {
    pessoaFisica.buscaDependente(campos: "aplicacaoDesconto, valorDesconto, pensao, percentualPensaoFgts, percentualDesconto", parametros: ["pessoaFisicaId": matricula.pessoa.id]).each { dependente ->
        if (dependente.pensao) {
            if (dependente.aplicacaoDesconto == 'VALOR_PERCENTUAL') {
                if (dependente.percentualDesconto != null && dependente.percentualDesconto > 0) {
                    dadosContrato.pensaoAlimenticiaTrctContrato = dependente.percentualDesconto
                }
                if (dependente.percentualPensaoFgts != null && dependente.percentualPensaoFgts > 0) {
                    dadosContrato.pensaoAlimenticiaFgtsContrato = dependente.percentualPensaoFgts
                }
            }
        }
    }
}

def campo21(matricula) {
    if (!isDateNull(matricula.funcionario.dataTerminoContratoTemporario)) {
        dtVincTemp = matricula.funcionario.dataTerminoContratoTemporario
    } else {
        dtVincTemp = matricula.conselheiroTutelar.dataTerminoContratoTemporario
    }

    if (matricula.funcionario.vinculoEmpregaticio.vinculoTemporario) {
        vinc_temp = matricula.funcionario.vinculoEmpregaticio.vinculoTemporario
    } else {
        vinc_temp = false
    }

    if (matricula.funcionario.vinculoEmpregaticio.dataFinalObrigatoria) {
        obrig_dtfinal = matricula.funcionario.vinculoEmpregaticio.dataFinalObrigatoria
    } else {
        obrig_dtfinal = false
    }

    if ((obrig_dtfinal == true && isDateNull(dtVincTemp)) || vinc_temp != true) {
        dadosContrato.tipoContrato = 'Contrato de trabalho por prazo indeterminado.'
    } else {
        if (vinc_temp == true && (obrig_dtfinal == true || !isDateNull(dtVincTemp))) {
            dadosContrato.tipoContrato = 'Contrato de trabalho por prazo determinado.'
        }
    }
}

def criaCampo95(evento, eventosFolhaLista, trct) {
    def contadorSubItem = 1;
    def listaEventoCriado = []
    trct.each { itemTrct ->
        if (itemTrct.tipoProvento == evento) {
            itemTrct.eventos.each { itemEvento ->
                eventosFolhaLista.eachWithIndex { folhaEvento, idx ->
                    if (itemEvento.configuracaoEvento.codigoEvento == folhaEvento.codigoEvento) {
                        listaEventoCriado << [
                                descricao         : itemEvento.configuracaoEvento.descricao,
                                taxaContrato      : folhaEvento.parametrosEvento.taxa,
                                valorTotalContrato: folhaEvento.valorCalculado,
                        ]
                    }
                }
            }
        }
    }

    if (!listaEventoCriado.isEmpty()) {
        listaEventoCriado.each { item ->
            if (listaEventoCriado.size() == 1) {
                criaCampoRescisoria("95 - " + item.descricao, evento, item.taxaContrato, item.valorTotalContrato)
            } else {
                criaCampoRescisoria("95.${contadorSubItem} - " + item.descricao, evento, item.taxaContrato, item.valorTotalContrato)
            }
            contadorSubItem++
        }

    }
}

void criaCampoOutroDeducao(evento, eventosFolhaLista, trct) {
    def contadorSubItem = 1;
    def taxaContrato = 0
    def valorTotalContrato = 0
    trct.each { itemTrct ->
        if (itemTrct.tipoDesconto == evento) {
            itemTrct.eventos.each { itemEvento ->
                eventosFolhaLista.eachWithIndex { folhaEvento, idx ->
                    if (itemEvento.configuracaoEvento.codigoEvento == folhaEvento.codigoEvento) {
                        valorTotalContrato += folhaEvento.valorCalculado
                    }
                }
            }
        }
    }
    criaCampoDeducao("115 - Outros descontos", evento, taxaContrato, valorTotalContrato)
}

def tratarCategoriaSefip(categoria) {
    mapaCategoriaDescricao = [
            '04': 'Empregado sob contrato trabalho por prazo determinado (Lei nº 9.601/98)',
            '07': 'Menor aprendiz (Lei 10.097/2000)',
            '01': 'Empregado',
            '12': 'Empregado',
            '19': 'Empregado',
            '20': 'Empregado',
            '21': 'Empregado',
            '03': 'Trabalhador não vinculado ao RGPS, mas com direito ao FGTS'
    ]
    return mapaCategoriaDescricao[categoria] ?: ''
}

// Funções de formatação de campos.
def isDateNull(date) {
    date = date.formatar('dd/MM/yyyy')
    if (date.equals("01/01/1800")) {
        return true
    }
    return false
}

def tratarDatasComAnoIncorreto(data) {
    if (data.equals("01/01/1800")) {
        return ""
    }
    return data
}

def formatarCpf(nrCpf) {
    return nrCpf != "" ? ((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11))) : ""
}

def formatarPisPasep(nrPisPasep) {
    return nrPisPasep != "" ? (nrPisPasep.substring(0, 3) + "." + nrPisPasep.substring(3, 8) + "." + nrPisPasep.substring(8, 10) + "-" + nrPisPasep.substring(10, 11)) : ""
}

def formatarCnpj(nrCnpj) {
    return nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
}

def formatarCnaePreponderante(cnae) {
    return cnae.length() >= 7 ? (cnae.substring(0, 2) + "." + cnae.substring(2, 4) + "-" + cnae.substring(4, 5) + "/" + cnae.substring(5, 7)) : cnae
}

def formatarCep(cep) {
    return cep.length() == 8 ? cep.substring(0, 5) + "-" + cep.substring(5, 8) : cep
}

def primeiroDiaCompetenciaFormatoAnoMesDia(data) {
    return Datas.data(data.ano, data.mes, 1)
}

def ultimoDiaCompetenciaFormatoAnoMesDia(data) {
    return ((Datas.data(data.ano, data.mes, 1) + 1.meses) - 1.dias)
}

def converterYearmonthParaLocalDate(competencia) {
    def mesAno = competencia.toString().split('-')
    return Datas.data(mesAno[0].toInteger(), mesAno[1].toInteger(), 1)
}

def criaCampo67(tipoEvento, listaConfigTrct, dataRescisaoMatricula) {
    imprimir "tipoEvento: " + tipoEvento
    def configTrct = [:]
    listaConfigTrct.each { it ->

        if (it.tipoProvento == tipoEvento) {
            imprimir "Imprimir : " + it
            configTrct = it;
        }
    }

    if (configTrct == null) {
        criaCampoRescisoria('67.1 Férias Venc. Reflexo Per. Aquis. à', tipoEvento, 0.00, 0.00)
    }

    def descricaoCampo = ''
    def eventosConfigTrct = configTrct.eventos.collect { it.configuracaoEvento.codigoEvento }

    def periodosAquisitivosFeriasVencidas = []
    if (configTrct != null) {
      	imprimir provisoesFeriasRescisao;
        periodosAquisitivosFeriasVencidas = provisoesFeriasRescisao.findAll({
            return /*(it.periodoAquisitivo.dataFinal < dataRescisaoMatricula) &&*/ (eventosConfigTrct.contains(it.eventoCodigo.toLong()))
        })
    }

    if (periodosAquisitivosFeriasVencidas.isEmpty() || configTrct == null) {
        descricaoCampo = montaDescricaoCampoVerbasRescisoriasComPeriodoCampo67(tipoEvento, null, null, null)
        criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, 0.00)
        return
    }
    def campos = []
    def chave = [:]
    for (periodoAquisitivoFeriasAnoRescisao in periodosAquisitivosFeriasVencidas) {
        def variavel = periodoAquisitivoFeriasAnoRescisao.periodoAquisitivo.dataInicial;

        if (chave[("${variavel}".toString())] == null) {

            def objeto = [
                    dataInicial: periodoAquisitivoFeriasAnoRescisao.periodoAquisitivo.dataInicial,
                    dataFinal  : periodoAquisitivoFeriasAnoRescisao.periodoAquisitivo.dataFinal,
                    valorTotal : Numeros.arredonda(periodoAquisitivoFeriasAnoRescisao.valorCalculado,2)
            ]
            chave << [("${variavel}".toString()): objeto]

        } else {

            chave[("${variavel}".toString())].valorTotal += Numeros.arredonda(periodoAquisitivoFeriasAnoRescisao.valorCalculado,2)
        }
    }

    chave.each() { key, value ->
        campos << [dataInicial: value.dataInicial, dataFinal: value.dataFinal, valor: value.valorTotal]
    }

    if (campos.size() > 1) {
        campos.eachWithIndex { campo, index ->
            descricaoCampo = montaDescricaoCampoVerbasRescisoriasComPeriodoCampo67(tipoEvento, campo.dataInicial, campo.dataFinal, index)
            criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, campo.valor)
        }
        return
    }

    descricaoCampo = montaDescricaoCampoVerbasRescisoriasComPeriodoCampo67(tipoEvento, campos[0].dataInicial, campos[0].dataFinal, null)
    return criaCampoRescisoria(descricaoCampo, tipoEvento, 0.00, campos[0].valor)
}

def montaDescricaoCampoVerbasRescisoriasComPeriodoCampo67(tipoEvento, dataInicial, dataFinal, indice) {
    def indiceDescricao = indice ? ".${indice + 1}" : ".1"
    def dtInicialFormatada = dataInicial ? dataInicial.formatar("dd/MM/yyyy") : ""
    def dtFinalFormatada = dataFinal ? dataFinal.formatar("dd/MM/yyyy") : ""

    return [
            "FERIAS_VENCIDAS_REFLEXO": "67${indiceDescricao} Férias Venc. Reflexo Per. Aquis. ${dtInicialFormatada} à ${dtFinalFormatada}",
    ][tipoEvento] ?: ""
}

init()
retornar fonte
// 2026-12-15
