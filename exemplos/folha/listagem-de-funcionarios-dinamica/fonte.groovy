dadosHist = importar('dados_historico_matricula')
UtilParam = importar('utilitario_parametro')

esquema = [
  titulo0: Esquema.caracter, 
  titulo1: Esquema.caracter,
  titulo2: Esquema.caracter, 
  titulo3: Esquema.caracter,
  titulo4: Esquema.caracter, 
  titulo5: Esquema.caracter, 
  titulo6: Esquema.caracter, 
  titulo7: Esquema.caracter,
  campo0: Esquema.caracter, 
  campo1: Esquema.caracter, 
  campo2: Esquema.caracter, 
  campo3: Esquema.caracter,
  campo4: Esquema.caracter, 
  campo5: Esquema.caracter, 
  campo6: Esquema.caracter, 
  campo7: Esquema.caracter,
  quebraDescricao: Esquema.caracter,
  assinanteNome: Esquema.caracter, 
  assinanteCargo: Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;

/* Parâmetros*/
competenciaParam = parametros.competencia?.valor
def datasCompetencia = UtilParam.retornaInicioFimMes(competenciaParam)

def dataCompetenciaFim = datasCompetencia.fim.format("yyyy-MM-dd")
def inicioVigenciaFormatado = dataCompetenciaFim + "T00:00:00"

situacao = parametros.situacao?.selecionados
matriculaSelecao = parametros.matriculaSelecao?.selecionados
organogramaSelecao = parametros.organograma?.selecionados
grupoFuncional = parametros.grupoFuncional?.selecionados
cargosSelecao = parametros.cargo?.selecionados?.collect{it.toString()}
selecaoCampos = parametros.campos?.valor ? parametros.campos.valor.split(',').toList() : []
quebra = parametros.quebra?.selecionado?.toString()
ordem = parametros.ordem?.selecionado?.toString()
pOrdemQuebra = parametros.pOrdemQuebra?.selecionado?.toString()
pAssinatura = parametros.pAssinatura?.selecionado

if(selecaoCampos.size() > 8){
  suspender("É possível a seleção de apenas 8 campos para visualização no relatório!")
}

assinante = [:]
if(pAssinatura){
  assinante = fonteMatriculas.busca(criterio: "id = $pAssinatura", campos: "pessoa(nome), funcionario(cargo(descricao))").collectEntries{[nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}
}

def filtroSelecaoAvancada = ""
if (parametros.selecaoAvancada?.selecionados?.size() > 0) {
  def selecaoId = ("" + parametros.selecaoAvancada.selecionados).replace("[", "").replace("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

def condicoesCriterio = ["id > 0"] 
if (situacao) {
  def partesSituacao = []
  situacao.findAll{ it != null && it.toString().trim() != '' }.each { s ->
    def sStr = s.toString().trim()
    if (sStr == 'TRABALHANDO') {
      partesSituacao << "situacao = 'TRABALHANDO'"
    } else if (sStr == 'DEMITIDO') {
      partesSituacao << "situacao = 'DEMITIDO'"
    } else {
      partesSituacao << "situacao = '${sStr}'"
    }
  }
  if (!partesSituacao.isEmpty()) {
      condicoesCriterio << "(" + partesSituacao.join(" or ") + ")"
  }
}

def organogramaSafelist = organogramaSelecao?.findAll{ it != null && it.toString().trim() != '' }
if (organogramaSafelist && !organogramaSafelist.isEmpty()) {
  condicoesCriterio << "organograma.id in (${organogramaSafelist.join(', ')})" 
}

def funcionalSafelist = grupoFuncional?.findAll{ it != null && it.toString().trim() != '' }
if (funcionalSafelist && !funcionalSafelist.isEmpty()) {
  condicoesCriterio << "grupoFuncional.descricao in ('${funcionalSafelist.join("', '")}')"
}

def matriculaSafelist = matriculaSelecao?.findAll{ it != null && it.toString().trim() != '' }
if (matriculaSafelist && !matriculaSafelist.isEmpty()) {
  condicoesCriterio << "id in (${matriculaSafelist.join(', ')})"
}

def criterioHistorico = condicoesCriterio.join(" and ")

def camposHistMat = "id, tipo, geraRegistroPreliminar, dataInicioContrato, eSocial, formaPagamento, origemConcurso, situacao, inicioVigencia, rendimentoMensal, dataAlteracaoSalarioEsocial, enviarEsocial, isConselheiroTutelar, regimeClt, dataAdmissaoRetificadaProcTrab, codigoMatricula(numero, contrato, digitoVerificador), grupoFuncional(id, descricao), contaBancariaPagamento(numero, digito, tipo), concurso(id, descricao, numeroEdital), concursoProcessoSeletivo(id, descricao, numeroEdital), atoContrato(numeroOficial, ementa, tipo(descricao, classificacao, id), id), atoAlteracaoSalario(tipo(id, descricao, classificacao), id, numeroOficial, ementa), motivoAlteracaoSalario(id, descricao), pessoa(id, nome, cpf, dataNascimento, sexo, quantidadeDependentesIrrf, quantidadeDependentesSalarioFamilia, endereco(logradouro(id, descricao), bairro(id, nome), id, cep, numero, complemento)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), conselheiroTutelar(vinculoEmpregaticio(id, descricao), quantidadeHorasMes, cargo(id, descricao, cbo(id, codigoClassificacao, descricao, nivel)), cargoComissionado(descricao, tipo(descricao), cbo(id, codigoClassificacao, descricao, nivel))), estagiario(cargo(id, descricao, cbo(id, codigoClassificacao, descricao, nivel)), quantidadeHorasMes), funcionario(dataPosse, dataBase, quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), vinculoEmpregaticio(id, descricao), cargo(id, descricao, tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), nivelSalarial(descricao), classeReferencia(classe, referencia)), organograma(id, numero, nivel, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)), rescisao(motivoRescisao(id, tipo, classificacaoCaged, classificacaoSefip, classificacaoSaqueFgts, codigoSaqueFgts, classificacao), id, data), origem.id"
def dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistMat, criterio: criterioHistorico, 
                                                                              ordenacao: "inicioVigencia asc", parametros: [ "selecaoAvancada": filtroSelecaoAvancada, vigenciaHistoricaSelecao: inicioVigenciaFormatado, inicioVigencia: inicioVigenciaFormatado] )

if(!dadosHistoricoMatricula){
    retornar fonte
}

/* Consulta RG e PIS fonte de Pessoas */
def mapPessoaFisica = [:]
def reqRgPis = selecaoCampos.contains('numeroRgIdentidade') || selecaoCampos.contains('pis')

if (reqRgPis) {
    def pessoasIds = dadosHistoricoMatricula.collect{ it.pessoa?.id }.unique().findAll{ it != null }
    if (!pessoasIds.isEmpty()) {
        pessoasIds.collate(100).each { loteIds ->
            fontePessoaFisica.busca(
                criterio: "id in (${loteIds.join(',')})", 
                campos: "id, cpf, numeroRgIdentidade, numeroPisPasep"
            ).each { pf ->
                mapPessoaFisica[pf.id] = pf
            }
        }
    }
}

/*def mapPessoaFisica = [:]
def reqRgPis = selecaoCampos.contains('numeroRgIdentidade') || selecaoCampos.contains('pis')
if (reqRgPis) {
    def pessoasIds = dadosHistoricoMatricula.collect{ it.pessoa?.id }.unique().findAll{ it != null }
    if (!pessoasIds.isEmpty()) {
        fontePessoaFisica.busca(criterio: "id in (${pessoasIds.join(',')})", campos: "id, cpf, numeroRgIdentidade, numeroPisPasep").each { pf ->
            mapPessoaFisica[pf.id] = pf
        }
    }
}*/

def mapMotivoRescisao = [:]
if (selecaoCampos.contains('motivoRescisao')) {
    def motivosIds = dadosHistoricoMatricula.collect{ it.rescisao?.motivoRescisao?.id }.unique().findAll{ it != null }
    if (!motivosIds.isEmpty()) {
        Dados.folha.v2.motivosRescisao.busca(criterio: "id in (${motivosIds.join(',')})", campos: "id, descricao").each { mr ->
            mapMotivoRescisao[mr.id] = mr.descricao
        }
    }
}

def mapDados = [:]

for (itemHistorico in dadosHistoricoMatricula) {
    def cargoDescricao = itemHistorico.funcionario?.cargo?.descricao ?: itemHistorico.conselheiroTutelar?.cargo?.descricao ?: itemHistorico.estagiario?.cargo?.descricao ?: "Não informado"
    if(cargosSelecao && !cargosSelecao.isEmpty() && !cargosSelecao.contains(String.valueOf(cargoDescricao))) {
        continue 
    }

    def cboCodigo = ""
    def cboDescricao = ""
    if(selecaoCampos.contains('cbo') || selecaoCampos.contains('cboCodigo')){
        cboCodigo = itemHistorico.funcionario?.cargo?.cbo?.codigoClassificacao ?: itemHistorico.conselheiroTutelar?.cargo?.cbo?.codigoClassificacao ?: itemHistorico.estagiario?.cargo?.cbo?.codigoClassificacao ?: 'Não informado'
        cboDescricao = itemHistorico.funcionario?.cargo?.cbo?.descricao ?: itemHistorico.conselheiroTutelar?.cargo?.cbo?.descricao ?: itemHistorico.estagiario?.cargo?.cbo?.descricao ?: 'Não informado'
    }

    def cboComissionado = ""
    def codigoCboComissionado = ""
    if(selecaoCampos.contains('cboComissionado') || selecaoCampos.contains('codigoCboComissionado')){
        cboComissionado = itemHistorico.funcionario?.cargoComissionado?.cbo?.codigoClassificacao ?: itemHistorico.conselheiroTutelar?.cargoComissionado?.cbo?.codigoClassificacao ?: 'Não informado'
        codigoCboComissionado = itemHistorico.funcionario?.cargoComissionado?.cbo?.descricao ?: itemHistorico.conselheiroTutelar?.cargoComissionado?.cbo?.descricao ?: 'Não informado'
    }

    def organogramaNome = selecaoCampos.contains('organograma') || quebra == 'organogramaNivel3' || quebra == 'secretaria' ? itemHistorico.organograma?.descricao : ''
    def organogramaId = itemHistorico.organograma?.id
    def funcionalDescricao = quebra == 'grupoFuncional' ? (itemHistorico.grupoFuncional?.descricao ?: 'Não informado') : ''
    def funcionalId = itemHistorico.grupoFuncional?.id ?: ''

    def matriculaId = itemHistorico.id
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

    def cargaHoraria = selecaoCampos.contains('cargaHoraria') ? (itemHistorico.funcionario?.quantidadeHorasMes ?: itemHistorico.conselheiroTutelar?.quantidadeHorasMes ?: itemHistorico.estagiario?.quantidadeHorasMes ?: "0") : ""
    def vinculoEmpregaticio = selecaoCampos.contains('vinculoEmpregaticio') || quebra == 'vinculoEmpregaticio' ? (itemHistorico.funcionario?.vinculoEmpregaticio?.descricao ?: itemHistorico.conselheiroTutelar?.vinculoEmpregaticio?.descricao ?: 'Não informado') : ""
    def vinculoEmpregaticioId = itemHistorico.funcionario?.vinculoEmpregaticio?.id ?: itemHistorico.conselheiroTutelar?.vinculoEmpregaticio?.id ?: 'Não informado'

    def quebraDescricao = ""
    def quebraCodigo = ""
    switch(quebra){
        case 'organogramaNivel3': quebraDescricao = 'Organograma: ' + organogramaNome; quebraCodigo = organogramaId; break;
        case 'grupoFuncional': quebraDescricao = 'Grupo funcional: ' + funcionalDescricao; quebraCodigo = funcionalId; break;
        case 'secretaria': quebraDescricao = 'Secretaria: ' + UtilParam.retornaDescricaoQuebraSecretaria(itemHistorico.organograma); quebraCodigo = ''; break;
        case 'cargo': quebraDescricao = 'Cargo: ' + cargoDescricao; quebraCodigo = itemHistorico.funcionario?.cargo?.id ?: itemHistorico.conselheiroTutelar?.cargo?.id ?: itemHistorico.estagiario?.cargo?.id; break;
        case 'vinculoEmpregaticio': quebraDescricao = 'Vínculo empregatício: ' + vinculoEmpregaticio; quebraCodigo = vinculoEmpregaticioId; break;
        case 'lotacaoFisica': quebraDescricao = 'Lotação física principal: ' + lotacaoFisica; quebraCodigo = lotacaoFisicaId; break;
    }

    def codigoMatriculaCompleto = itemHistorico.codigoMatricula?.numero + "/" + itemHistorico.codigoMatricula?.contrato
    def pessoaNome = itemHistorico.pessoa?.nome ?: "Não informado"
    def ordenacao = ordem == 'codigo' ? itemHistorico.codigoMatricula?.numero : pessoaNome

    def motivoRescisao = ""
    if (selecaoCampos.contains('motivoRescisao') && itemHistorico.rescisao?.motivoRescisao?.id) {
        motivoRescisao = mapMotivoRescisao[itemHistorico.rescisao.motivoRescisao.id] ?: ""
    }

    def descCargoBase = itemHistorico.funcionario?.cargo?.descricao ?: itemHistorico.conselheiroTutelar?.cargo?.descricao ?: itemHistorico.estagiario?.cargo?.descricao ?: "Não definido"
    def classCargoBase = itemHistorico.funcionario?.cargo?.tipo?.classificacao ?: ""
    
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
  

    def nivelSalarial = "Não informado"
    def classeReferencia = "Não informado"
    if (selecaoCampos.contains('nivelSalarial') || selecaoCampos.contains('classeReferencia')) {
        nivelSalarial = itemHistorico.funcionario?.nivelSalarial?.descricao ?: itemHistorico.conselheiroTutelar?.nivelSalarial?.descricao ?: itemHistorico.aposentado?.nivelSalarial?.descricao ?: itemHistorico.pensionista?.nivelSalarial?.descricao ?: 'Não informado'
        
        def p1 = itemHistorico.funcionario?.classeReferencia?.classe ?: itemHistorico.conselheiroTutelar?.classeReferencia?.classe ?: itemHistorico.aposentado?.classeReferencia?.classe ?: itemHistorico.pensionista?.classeReferencia?.classe ?: ""
        def p2 = itemHistorico.funcionario?.classeReferencia?.referencia ?: itemHistorico.conselheiroTutelar?.classeReferencia?.referencia ?: itemHistorico.aposentado?.classeReferencia?.referencia ?: itemHistorico.pensionista?.classeReferencia?.referencia ?: ""
        classeReferencia = p1 || p2 ? "${p1} - ${p2}" : "Não informado"
    }

    def dependentesIrrf = selecaoCampos.contains('dependenteIrrf') ? (itemHistorico.pessoa?.quantidadeDependentesIrrf ?: 0) : 0

    def rgStr = "Não informado"
    def pisStr = "Não informado"
    if(reqRgPis && itemHistorico.pessoa?.id) {
        rgStr = mapPessoaFisica[itemHistorico.pessoa.id]?.numeroRgIdentidade ?: "Não informado"
        pisStr = mapPessoaFisica[itemHistorico.pessoa.id]?.numeroPisPasep ?: "Não informado"
    }

    def dataRescisao = itemHistorico.rescisao?.data?.format("dd/MM/yyyy")
    dataRescisao = dataRescisao == "01/01/1800" ? "-" : (dataRescisao ?: "")

    def dadosEnvio = [ 
        codigoMatricula: codigoMatriculaCompleto,
        pessoaNome: pessoaNome,
        situacao: itemHistorico.situacao ?: "Não informado",
        cpf: formataCpfCnpj(itemHistorico.pessoa?.cpf ?: "Não informado"),
        cargoEfetivoFuncionario: cargoEfetivoFuncionario,
        cargoComissionadoFuncionario: cargoComissionadoFuncionario,
        vinculoEmpregaticio: vinculoEmpregaticio ?: "Não informado",
        dtAdmissao: itemHistorico.dataInicioContrato?.format("dd/MM/yyyy") ?: "",
        dtPosse: itemHistorico.funcionario?.dataPosse?.format("dd/MM/yyyy") ?: "",
        nivelSalarial: nivelSalarial,
        classeReferencia: classeReferencia,
        salario: formataSalario(itemHistorico.rendimentoMensal ?: 0),
        dtNascimento: itemHistorico.pessoa?.dataNascimento?.format("dd/MM/yyyy") ?: "",
        dataBase: itemHistorico.funcionario?.dataBase?.format("dd/MM/yyyy") ?: "",
        numeroRgIdentidade: rgStr,
        pis: pisStr,
        dataRescisao: dataRescisao,
        sexo: itemHistorico.pessoa?.sexo ? Caracteres.capitaliza(itemHistorico.pessoa.sexo) : "",
        cbo: (cboCodigo + " - " + Caracteres.capitaliza(cboDescricao)),
        cboComissionado: (codigoCboComissionado + " - " + Caracteres.capitaliza(cboComissionado)),
        eSocial: itemHistorico.eSocial ?: "",
        dependenteIrrf: dependentesIrrf,
        quebraDescricao: quebraDescricao,
        quebraCodigo: quebraCodigo,
        ordenacao: ordenacao,
        lotacaoFisica: lotacaoFisica,
        organograma: organogramaNome,
        motivoRescisao: motivoRescisao,
        cargaHoraria: cargaHoraria
    ]

    def chave = matriculaId
    
    mapDados[chave] = [
        titulo0: '', titulo1: '', titulo2: '', titulo3: '', titulo4: '', titulo5: '', titulo6: '', titulo7: '',
        campo0: '', campo1: '', campo2: '', campo3: '', campo4: '', campo5: '', campo6: '', campo7: '',
        ordenacao: dadosEnvio.ordenacao,
        quebraDescricao: dadosEnvio.quebraDescricao,
        quebraCodigo: dadosEnvio.quebraCodigo,
        assinanteNome: assinante?.nome ?: "",
        assinanteCargo: assinante?.cargo ?: ""
    ]

    selecaoCampos.eachWithIndex{ item, index ->
        def campo = "campo${index}"
        def tit = "titulo${index}"
        mapDados[chave]["${tit}"] = formataTitulo(item)
      	mapDados[chave]["${campo}"] = dadosEnvio."${item}"?.toString() ?: ""
    }
}

mapDados = mapDados.sort { a, b ->
    if (quebra) {
        def valQuebraA = pOrdemQuebra == 'codigo' ? a.value.quebraCodigo : a.value.quebraDescricao
        def valQuebraB = pOrdemQuebra == 'codigo' ? b.value.quebraCodigo : b.value.quebraDescricao
        
      	if (valQuebraA != valQuebraB) {
            return (valQuebraA?.toString() ?: "") <=> (valQuebraB?.toString() ?: "")
        }
    }
  	return (a.value.ordenacao?.toString() ?: "") <=> (b.value.ordenacao?.toString() ?: "")
}

mapDados.each{ chave, valor ->
    fonte.inserirLinha(valor)  
}

/* Funções Formatadoras */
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
        'motivoRescisao': 'Motivo Rescisão'
    ]
    return titulos[item] ?: ''
}

retornar fonte