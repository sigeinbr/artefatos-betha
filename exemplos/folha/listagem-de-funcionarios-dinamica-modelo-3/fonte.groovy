// Componentes utilizados
UtilParam = importar('utilitario_parametro')

esquema = [
  codigoMatricula: Esquema.caracter,
  pessoaNome: Esquema.caracter,
  quebraDescricao: Esquema.caracter,
  assinanteNome: Esquema.caracter,
  assinanteCargo: Esquema.caracter,
  jornadaTrabalhoDesc: Esquema.caracter,
  jornadaTrabalhoCod: Esquema.caracter,
  listaCampos: Esquema.objeto([
    descricaoCampo: Esquema.caracter,
    valorCampo: Esquema.caracter,
  ])
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteJornadasTrabalho = Dados.pessoal.v2.jornadasTrabalho;

competenciaParam = parametros.competencia?.valor
def datasCompetencia = UtilParam.retornaInicioFimMes(competenciaParam)
def dataCompetenciaFim = datasCompetencia.fim.format("yyyy-MM-dd")
def inicioVigenciaFormatado = dataCompetenciaFim + "T00:00:00"

def matriculaSafelist = parametros.matriculaSelecao?.selecionados ?: []
def temMatriculaEspecifica = !matriculaSafelist.isEmpty()

def situacaoSafelist = parametros.situacao?.selecionados ?: []
def organogramaSafelist = parametros.organograma?.selecionados ?: []
def grupoFuncionalSafelist = parametros.grupoFuncional?.selecionados ?: []
def selecaoAvancadaSafelist = parametros.selecaoAvancada?.selecionados ?: []


def cargosSafelist = []
def paramCargos = parametros?.cargos

if (paramCargos != null) {
    def cargosList = null
    
    try {
        if (paramCargos.hasProperty('selecionados') && paramCargos.selecionados != null) {
            cargosList = paramCargos.selecionados
        }
    } catch (Exception e) { }
    
    if (cargosList == null) {
        try {
            if (paramCargos.hasProperty('valor') && paramCargos.valor != null) {
                cargosList = paramCargos.valor
            }
        } catch (Exception e) { }
    }
    
    if (cargosList == null) {
        cargosList = paramCargos
    }
    if (cargosList instanceof String) {
        cargosList = cargosList.trim().isEmpty() ? [] : cargosList.split(',').collect { it.trim() }
    } else if (!(cargosList instanceof List) && !(cargosList instanceof Object[])) {
        cargosList = [cargosList]
    }
  
    cargosList.each { item ->
        if (item == null || item == "") return
        
        def nomeCargo = ""
        try {
            if (item.hasProperty('descricao') && item.descricao != null) {
                nomeCargo = item.descricao.toString()
            } else if (item.hasProperty('valor') && item.valor != null) {
                nomeCargo = item.valor.toString()
            } else {
                nomeCargo = item.toString()
            }
        } catch (Exception e) {
            nomeCargo = item?.toString() ?: ""
        }
        
        if (nomeCargo && (nomeCargo.contains("descricao") || nomeCargo.contains("valor"))) {
            def matchDesc = (nomeCargo =~ /"descricao"\s*:\s*"([^"]+)"/)
            def matchVal  = (nomeCargo =~ /"valor"\s*:\s*"([^"]+)"/)
            if (matchDesc.find()) {
                nomeCargo = matchDesc[0][1]
            } else if (matchVal.find()) {
                nomeCargo = matchVal[0][1]
            }
        }

        if (nomeCargo && !nomeCargo.trim().isEmpty() && !nomeCargo.contains("Parametro@") && !nomeCargo.contains("selecionados")) {
            cargosSafelist << nomeCargo.trim().toUpperCase()
        }
    }
}

cargosSafelist = cargosSafelist.unique()

selecaoCampos = parametros.campos?.valor ?: []
if (selecaoCampos && selecaoCampos instanceof String) {
  selecaoCampos = selecaoCampos.split(',').toList()
}

quebra = parametros.quebra?.selecionado?.toString()
ordem = parametros.ordem?.selecionado?.toString()
pOrdemQuebra = parametros.pOrdemQuebra?.selecionado?.toString()
pAssinatura = parametros.pAssinatura?.selecionado

assinante = [:]
if(pAssinatura){
  assinante = fonteMatriculas.busca(criterio: "id = $pAssinatura", campos: "pessoa(nome), funcionario(cargo(descricao))").collectEntries{[nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}
}

def filtroSelecaoAvancada = ""
if (!temMatriculaEspecifica && !selecaoAvancadaSafelist.isEmpty()) {
  filtroSelecaoAvancada = "id in (${selecaoAvancadaSafelist.join(',')})"
}

def condicoesCriterio = ["id > 0"] 

if (temMatriculaEspecifica) {
  condicoesCriterio << "id in (${matriculaSafelist.join(', ')})"
}

if (!temMatriculaEspecifica) {
    if (!situacaoSafelist.isEmpty()) {
      def partesSituacao = situacaoSafelist.collect { sStr -> "situacao = '${sStr}'" }
      condicoesCriterio << "(" + partesSituacao.join(" or ") + ")"
    }

    if (!organogramaSafelist.isEmpty()) {
      condicoesCriterio << "organograma.id in (${organogramaSafelist.join(', ')})" 
    }

    if (!grupoFuncionalSafelist.isEmpty()) {
      condicoesCriterio << "grupoFuncional.descricao in ('${grupoFuncionalSafelist.join("', '")}')"
    }
}

def criterioHistorico = condicoesCriterio.join(" and ")

def camposHistMat = "id, tipo, geraRegistroPreliminar, dataInicioContrato, eSocial, formaPagamento, origemConcurso, situacao, inicioVigencia, rendimentoMensal, dataAlteracaoSalarioEsocial, enviarEsocial, isConselheiroTutelar, regimeClt, dataAdmissaoRetificadaProcTrab, codigoMatricula(numero, contrato, digitoVerificador), grupoFuncional(id, descricao), jornadaTrabalho(id), contaBancariaPagamento(agencia(numero, digito, banco(numeroBanco)), numero, digito, tipo), concurso(id, descricao, numeroEdital), concursoProcessoSeletivo(id, descricao, numeroEdital), atoContrato(numeroOficial, ementa, tipo(descricao, classificacao, id), id), atoAlteracaoSalario(tipo(id, descricao, classificacao), id, numeroOficial, ementa), motivoAlteracaoSalario(id, descricao), pessoa(id, nome, cpf, dataNascimento, sexo, quantidadeDependentesIrrf, quantidadeDependentesSalarioFamilia, deficiencias(tipo), telefone(numero), endereco(logradouro(tipoLogradouro(descricao), id, descricao), bairro(id, nome, municipio(nome, uf)), id, cep, numero, complemento)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), conselheiroTutelar(vinculoEmpregaticio(id, descricao), quantidadeHorasMes, cargo(id, descricao, cbo(id, codigoClassificacao, descricao, nivel)), cargoComissionado(descricao, tipo(descricao), cbo(id, codigoClassificacao, descricao, nivel))), estagiario(cargo(id, descricao, cbo(id, codigoClassificacao, descricao, nivel)), quantidadeHorasMes), funcionario(dataPosse, dataBase, quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), vinculoEmpregaticio(id, descricao), cargo(id, descricao, tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), nivelSalarial(descricao), classeReferencia(classe, referencia)), organograma(id, numero, nivel, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)), rescisao(motivoRescisao(id, tipo, classificacaoCaged, classificacaoSefip, classificacaoSaqueFgts, codigoSaqueFgts, classificacao), id, data)"

def paramsBusca = [ vigenciaHistoricaSelecao: inicioVigenciaFormatado, inicioVigencia: inicioVigenciaFormatado]
if (filtroSelecaoAvancada) {
    paramsBusca.selecaoAvancada = filtroSelecaoAvancada
}

def dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(
    campos: camposHistMat, 
    criterio: criterioHistorico, 
    ordenacao: "inicioVigencia asc", 
    parametros: paramsBusca
)

if(!dadosHistoricoMatricula){
    retornar fonte
}

def mapJornadasTrabalho = [:]
def jornadasIds = dadosHistoricoMatricula.collect { it.jornadaTrabalho?.id }.unique().findAll { it != null }
if (!jornadasIds.isEmpty()) {
    jornadasIds.collate(100).each { loteJornadasIds ->
        def filtroJornadas = "id in (${loteJornadasIds.join(',')})"
        fonteJornadasTrabalho.busca(
            criterio: filtroJornadas, 
            campos: "id, descricao, codigo"
        ).each { jt ->
            mapJornadasTrabalho[jt.id] = jt.descricao
        }
    }
}

def mapPessoaFisica = [:]
def reqDadosPessoais = selecaoCampos.intersect(['numeroRgIdentidade', 'pis', 'cnh', 'estadoCivil', 'escolaridade', 'nomeSocial']).size() > 0
if (reqDadosPessoais) {
    def pessoasIds = dadosHistoricoMatricula.collect{ it.pessoa?.id }.unique().findAll{ it != null }
    if (!pessoasIds.isEmpty()) {
        pessoasIds.collate(100).each { loteIds ->
            fontePessoaFisica.busca(
                criterio: "id in (${loteIds.join(',')})", 
                campos: "id, cpf, numeroRgIdentidade, numeroPisPasep, nomeSocial, estadoCivil, numeroCnh, grauEscolaridade, situacaoGrauEscolaridade"
            ).each { pf ->
                mapPessoaFisica[pf.id] = pf
            }
        }
    }
}

def mapMotivoRescisao = [:]
if (selecaoCampos.contains('motivoRescisao')) {
    def motivosIds = dadosHistoricoMatricula.collect{ it.rescisao?.motivoRescisao?.id }.unique().findAll{ it != null }
    if (!motivosIds.isEmpty()) {
        motivosIds.collate(100).each { lote ->
            Dados.folha.v2.motivosRescisao.busca(criterio: "id in (${lote.join(',')})", campos: "id, descricao").each { mr ->
                mapMotivoRescisao[mr.id] = mr.descricao
            }
        }
    }
}

def mapDados = [:]

for (itemHistorico in dadosHistoricoMatricula) {
    def cargoBaseDesc = itemHistorico.funcionario?.cargo?.descricao ?: itemHistorico.conselheiroTutelar?.cargo?.descricao ?: itemHistorico.estagiario?.cargo?.descricao ?: ""
    def cargoComissDesc = itemHistorico.funcionario?.cargoComissionado?.descricao ?: itemHistorico.conselheiroTutelar?.cargoComissionado?.descricao ?: ""
    
    def cargoBaseLimpo = String.valueOf(cargoBaseDesc).trim().toUpperCase()
    def cargoComissLimpo = String.valueOf(cargoComissDesc).trim().toUpperCase()
    
    if (!temMatriculaEspecifica && !cargosSafelist.isEmpty()) {
        def possuiCargoBase = cargoBaseLimpo != "" && cargosSafelist.contains(cargoBaseLimpo)
        def possuiCargoComiss = cargoComissLimpo != "" && cargosSafelist.contains(cargoComissLimpo)
        
        if (!possuiCargoBase && !possuiCargoComiss) {
            continue 
        }
    }

    def matriculaId = itemHistorico.id
    def pessoaId = itemHistorico.pessoa?.id

    def cboCodigo = itemHistorico.funcionario?.cargo?.cbo?.codigoClassificacao ?: itemHistorico.conselheiroTutelar?.cargo?.cbo?.codigoClassificacao ?: itemHistorico.estagiario?.cargo?.cbo?.codigoClassificacao ?: 'Não informado'
    def cboDescricao = itemHistorico.funcionario?.cargo?.cbo?.descricao ?: itemHistorico.conselheiroTutelar?.cargo?.cbo?.descricao ?: itemHistorico.estagiario?.cargo?.cbo?.descricao ?: 'Não informado'

    def cboComissionado = itemHistorico.funcionario?.cargoComissionado?.cbo?.descricao ?: itemHistorico.conselheiroTutelar?.cargoComissionado?.cbo?.descricao ?: 'Não informado'
    def codigoCboComissionado = itemHistorico.funcionario?.cargoComissionado?.cbo?.codigoClassificacao ?: itemHistorico.conselheiroTutelar?.cargoComissionado?.cbo?.codigoClassificacao ?: 'Não informado'

    def organogramaNome = itemHistorico.organograma?.descricao ?: ""
    def organogramaId = itemHistorico.organograma?.id
    def funcionalDescricao = itemHistorico.grupoFuncional?.descricao ?: 'Não informado'
    def funcionalId = itemHistorico.grupoFuncional?.id ?: ''

    def lotacaoFisica = 'Sem lotação principal'
    def lotacaoFisicaId = 'Sem lotação principal'
    if (selecaoCampos.contains('lotacaoFisica') || quebra == 'lotacaoFisica') {
        if(matriculaId){
            def buscaLotacao = fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(id, descricao), principal", parametros:["matriculaId": matriculaId]).find()
            if (buscaLotacao) {
                lotacaoFisica = buscaLotacao.lotacaoFisica?.descricao ?: 'Sem lotação principal'
                lotacaoFisicaId = buscaLotacao.lotacaoFisica?.id ?: 'Sem lotação principal'
            }
        }
    }

    def cargaHoraria = itemHistorico.funcionario?.quantidadeHorasMes ?: itemHistorico.conselheiroTutelar?.quantidadeHorasMes ?: itemHistorico.estagiario?.quantidadeHorasMes ?: "0"
    def vinculoEmpregaticio = itemHistorico.funcionario?.vinculoEmpregaticio?.descricao ?: itemHistorico.conselheiroTutelar?.vinculoEmpregaticio?.descricao ?: 'Não informado'
    def vinculoEmpregaticioId = itemHistorico.funcionario?.vinculoEmpregaticio?.id ?: itemHistorico.conselheiroTutelar?.vinculoEmpregaticio?.id ?: 'Não informado'

    def quebraDescricao = ""
    def quebraCodigo = ""
    switch(quebra){
        case 'organogramaNivel3': quebraDescricao = 'Organograma: ' + organogramaNome; quebraCodigo = organogramaId; break;
        case 'grupoFuncional': quebraDescricao = 'Grupo funcional: ' + funcionalDescricao; quebraCodigo = funcionalId; break;
        case 'secretaria': quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(itemHistorico.organograma); quebraCodigo = ''; break;
        case 'cargo': quebraDescricao = 'Cargo: ' + (cargoBaseDesc ?: "Não informado"); quebraCodigo = itemHistorico.funcionario?.cargo?.id ?: itemHistorico.conselheiroTutelar?.cargo?.id ?: itemHistorico.estagiario?.cargo?.id; break;
        case 'vinculoEmpregaticio': quebraDescricao = 'Vínculo empregatício: ' + vinculoEmpregaticio; quebraCodigo = vinculoEmpregaticioId; break;
        case 'lotacaoFisica': quebraDescricao = 'Lotação física principal: ' + lotacaoFisica; quebraCodigo = lotacaoFisicaId; break;
    }

    def codigoMatriculaCompleto = (itemHistorico.codigoMatricula?.numero ?: "") + "/" + (itemHistorico.codigoMatricula?.contrato ?: "")
    
    def dadosPf = mapPessoaFisica[pessoaId]
    def nomeSocial = dadosPf?.nomeSocial ?: ""
    def pessoaNome = nomeSocial ?: (itemHistorico.pessoa?.nome ?: "Não informado")
    
    def ordenacao = ordem == 'codigo' ? itemHistorico.codigoMatricula?.numero : pessoaNome

    def descCargoBase = itemHistorico.funcionario?.cargo?.descricao ?: itemHistorico.conselheiroTutelar?.cargo?.descricao ?: itemHistorico.estagiario?.cargo?.descricao ?: "Não definido"
    def classCargoBase = itemHistorico.funcionario?.cargo?.tipo?.classificacao?.toString() ?: ""
    def descCargoPortaria = itemHistorico.funcionario?.cargoComissionado?.descricao ?: itemHistorico.conselheiroTutelar?.cargoComissionado?.descricao
    
    def cargoEfetivoFuncionario = "Não definido"
    def cargoComissionadoFuncionario = "Não definido"

    if (classCargoBase == 'COMISSIONADO') {
        cargoComissionadoFuncionario = descCargoBase
    } else {
        cargoEfetivoFuncionario = descCargoBase
        if (descCargoPortaria) {
            cargoComissionadoFuncionario = descCargoPortaria
        }
    }
    if (cargoEfetivoFuncionario != "Não definido" && cargoEfetivoFuncionario == cargoComissionadoFuncionario) {
        cargoEfetivoFuncionario = "Não definido"
    }

    def nivelSalarial = itemHistorico.funcionario?.nivelSalarial?.descricao ?: itemHistorico.conselheiroTutelar?.nivelSalarial?.descricao ?: itemHistorico.aposentado?.nivelSalarial?.descricao ?: itemHistorico.pensionista?.nivelSalarial?.descricao ?: itemHistorico.estagiario?.nivelSalarial?.descricao ?: 'Não informado'
    def p1 = itemHistorico.funcionario?.classeReferencia?.classe ?: itemHistorico.conselheiroTutelar?.classeReferencia?.classe ?: itemHistorico.aposentado?.classeReferencia?.classe ?: itemHistorico.pensionista?.classeReferencia?.classe ?: itemHistorico.estagiario?.classeReferencia?.classe ?: ""
    def p2 = itemHistorico.funcionario?.classeReferencia?.referencia ?: itemHistorico.conselheiroTutelar?.classeReferencia?.referencia ?: itemHistorico.aposentado?.classeReferencia?.referencia ?: itemHistorico.pensionista?.classeReferencia?.referencia ?: itemHistorico.estagiario?.classeReferencia?.referencia ?: ""
    def classeReferencia = (p1 || p2) ? "${p1} - ${p2}" : "Não informado"

    def dataRescisao = itemHistorico.rescisao?.data?.format("dd/MM/yyyy")
    dataRescisao = dataRescisao == "01/01/1800" ? "-" : (dataRescisao ?: "-")
    
    def deficienciasStr = itemHistorico.pessoa?.deficiencias?.collect { it.tipo }?.findAll { it != null }?.join(', ') ?: "Não informado"
    def escolaridadeFormatada = ((dadosPf?.grauEscolaridade ?: "") + " " + (dadosPf?.situacaoGrauEscolaridade ?: "")).trim() ?: "-"
    
    def jornadaId = itemHistorico.jornadaTrabalho?.id
    def jornadaDeTrabalho = mapJornadasTrabalho[jornadaId] ?: "Não informado"

    def dadosEnvio = [ 
        codigoMatricula: codigoMatriculaCompleto,
        pessoaNome: pessoaNome,
        situacao: itemHistorico.situacao ?: "Não informado",
        cpf: formataCpfCnpj(itemHistorico.pessoa?.cpf ?: "Não informado"),
        cargoEfetivoFuncionario: cargoEfetivoFuncionario,
        cargoComissionadoFuncionario: cargoComissionadoFuncionario,
        vinculoEmpregaticio: vinculoEmpregaticio ?: "Não informado",
        dtAdmissao: itemHistorico.dataInicioContrato?.format("dd/MM/yyyy") ?: "-",
        dtPosse: (itemHistorico.funcionario?.dataPosse?.format("dd/MM/yyyy") == "01/01/1800") ? "-" : itemHistorico.funcionario?.dataPosse?.format("dd/MM/yyyy") ?: "-",
        nivelSalarial: nivelSalarial,
        classeReferencia: classeReferencia,
        salario: formataSalario(itemHistorico.rendimentoMensal ?: 0),
        dtNascimento: itemHistorico.pessoa?.dataNascimento?.format("dd/MM/yyyy") ?: "-",
        dataBase: (itemHistorico.funcionario?.dataBase?.format("dd/MM/yyyy") == "01/01/1800") ? "-" : itemHistorico.funcionario?.dataBase?.format("dd/MM/yyyy") ?: "-",
        numeroRgIdentidade: reqDadosPessoais && dadosPf ? (dadosPf.numeroRgIdentidade ?: "Não informado") : "Não informado",
        pis: reqDadosPessoais && dadosPf ? (dadosPf.numeroPisPasep ?: "Não informado") : "Não informado",
        dataRescisao: dataRescisao,
        sexo: itemHistorico.pessoa?.sexo ? Caracteres.capitaliza(itemHistorico.pessoa.sexo) : "-",
        cbo: (cboCodigo + " - " + Caracteres.capitaliza(cboDescricao)),
        cboComissionado: (codigoCboComissionado + " - " + Caracteres.capitaliza(cboComissionado)),
        eSocial: itemHistorico.eSocial ?: "-",
        dependenteIrrf: itemHistorico.pessoa?.quantidadeDependentesIrrf ?: 0,
        lotacaoFisica: lotacaoFisica,
        organograma: organogramaNome,
        motivoRescisao: itemHistorico.rescisao?.motivoRescisao?.id ? (mapMotivoRescisao[itemHistorico.rescisao.motivoRescisao.id] ?: "-") : "-",
        cargaHoraria: cargaHoraria,
        formaPagamento: itemHistorico.formaPagamento?.toString()?.replaceAll("_", " ") ?: "-",
        nomeSocial: nomeSocial ?: "-",
        endereco: getEndereco(itemHistorico.pessoa?.endereco),
        contato: getTelefone(itemHistorico.pessoa?.telefone),
        contaBancaria: getContaBancaria(itemHistorico),
        deficiencia: deficienciasStr,
        estadoCivil: reqDadosPessoais && dadosPf ? (dadosPf.estadoCivil ?: "-") : "-",
        cnh: reqDadosPessoais && dadosPf ? (dadosPf.numeroCnh ?: "Não informado") : "Não informado",
        escolaridade: escolaridadeFormatada,
        jornadaDeTrabalho: jornadaDeTrabalho
    ]

    def listaCampos = selecaoCampos.collect { campo ->
        [
            descricaoCampo: formataTitulo(campo),
            valorCampo: dadosEnvio."${campo}"?.toString() ?: "-"
        ]
    }

    mapDados[matriculaId] = [
        codigoMatricula: dadosEnvio.codigoMatricula,
        pessoaNome: pessoaNome,
        jornadaTrabalhoDesc: jornadaDeTrabalho,
        jornadaTrabalhoCod: jornadaId ?: "-",
        listaCampos: listaCampos,
        ordenacao: ordenacao,
        quebraDescricao: quebraDescricao,
        quebraCodigo: quebraCodigo,
        assinanteNome: assinante?.nome ?: "",
        assinanteCargo: assinante?.cargo ?: ""
    ]
}

def valoresOrdenados = mapDados.values().toList()

valoresOrdenados.sort { a, b ->
    def comparacao = 0
    if (quebra) {
        def campoQuebra = (pOrdemQuebra == 'codigo') ? 'quebraCodigo' : 'quebraDescricao'
      	comparacao = (a[campoQuebra]?.toString() ?: '') <=> (b[campoQuebra]?.toString() ?: '')
    }
    if (comparacao == 0 && ordem) {
      	comparacao = (a['ordenacao']?.toString() ?: '') <=> (b['ordenacao']?.toString() ?: '')
    }
    return comparacao
}

valoresOrdenados.each { valor ->
    fonte.inserirLinha(valor)  
}

def formataSalario(salario){
    if(!salario) return 'R$ 0,00'
    return String.format('R$ %.2f', salario).replace('.', ',')
}

def formataCpfCnpj(pCpfCnpj){
    if(pCpfCnpj && pCpfCnpj != "Não informado"){
        def limpo = pCpfCnpj.replaceAll("[^0-9]", "")
        if (limpo.length() == 11) {
            return "${limpo[0..2]}.${limpo[3..5]}.${limpo[6..8]}-${limpo[9..10]}"
        } else if (limpo.length() == 14) {
            return "${limpo[0..1]}.${limpo[2..4]}.${limpo[5..7]}/${limpo[8..11]}-${limpo[12..13]}"
        }
    }
    return "Não informado"
}

def getEndereco(endereco) {
  def enderecoFormatado = ""
  if (endereco?.logradouro?.tipoLogradouro?.descricao) enderecoFormatado += endereco.logradouro.tipoLogradouro.descricao + " "
  if (endereco?.logradouro?.descricao) enderecoFormatado += endereco.logradouro.descricao + ", "
  if (endereco?.numero) enderecoFormatado += endereco.numero + " - "
  if (endereco?.bairro?.nome) enderecoFormatado += endereco.bairro.nome + " - CEP: "
  if (endereco?.cep) enderecoFormatado += endereco.cep + " - "
  if (endereco?.bairro?.municipio?.nome && endereco?.bairro?.municipio?.uf) enderecoFormatado += endereco.bairro.municipio.nome + "/" + endereco.bairro.municipio.uf
  return enderecoFormatado ?: "-"
}

def getTelefone(listaTelefone) {
    if (!(listaTelefone instanceof List)) listaTelefone = listaTelefone ? [listaTelefone] : []
    def telefones = listaTelefone.collect { it.get("numero") }
    return telefones ? telefones.first() : "-"
}

def getContaBancaria(item) {
    def agNum = item.contaBancariaPagamento?.agencia?.numero ?: ''
    def agDig = item.contaBancariaPagamento?.agencia?.digito ?: ''
    def cNum = item.contaBancariaPagamento?.numero ?: ''
    def cDig = item.contaBancariaPagamento?.digito ?: ''
    def bancoNum = item.contaBancariaPagamento?.agencia?.banco?.numeroBanco ?: ''
    if(cNum) return "Banco: ${bancoNum} - Agência: ${agNum}${agDig} - Conta: ${cNum}${cDig}"
    return "-"
}

def formataTitulo(item){
    def titulos = [
        'codigoMatricula': 'Cód. Matrícula', 
        'pessoaNome': 'Nome', 
        'cpf': 'CPF', 
        'cargoEfetivoFuncionario': 'Cargo Efetivo',
        'situacao': 'Situação', 
        'cargoComissionadoFuncionario': 'Cargo Comissionado', 
        'dtAdmissao': 'Data Admissão',
        'dtPosse': 'Data Posse', 
        'nivelSalarial': 'Nível Salarial', 
        'salario': 'Salário',
        'dtNascimento': 'Data Nascimento',
        'dataBase': 'Data Base', 
        'classeReferencia': 'Classe/Referência', 
        'numeroRgIdentidade': 'RG', 'pis': 'PIS',
        'cargoTemporario': 'Cargo Temporário', 
        'dataRescisao': 'Data Rescisão', 
        'sexo': 'Sexo', 
        'cbo': 'CBO',
        'cboCodigo': 'Cód. CBO', 
        'cboComissionado': 'CBO Comissionado', 
        'cargaHoraria': 'Carga Horária',
        'codigoCboComissionado': 'Cód. CBO Comissionado', 
        'eSocial': 'eSocial', 
        'vinculoEmpregaticio': 'Vínculo empregatício',
        'dependenteIrrf': 'Dependentes', 
        'lotacaoFisica': 'Lotação Principal', 
        'organograma': 'Organograma', 
        'motivoRescisao': 'Motivo Rescisão',
        'endereco': 'Endereço',
        'formaPagamento': 'Forma de pagamento',
        'contaBancaria': 'Conta Bancária',
        'nomeSocial': 'Nome social',
        'contato': 'Contato',
        'deficiencia': 'Deficiência',
        'estadoCivil': 'Estado civil',
        'cnh': 'Nº da CNH',
        'escolaridade': 'Grau de escolaridade',
        'jornadaDeTrabalho': 'Jornada de Trabalho'
    ]
    return titulos[item] ?: item
}

retornar fonte