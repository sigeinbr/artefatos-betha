//Componentes utilizados
dadosHist = importar('dados_historico_matricula')
UtilParam = importar('utilitario_parametro')
//hoje = Datas.hoje().format("dd/MM/yyyy HH:mm:ss")
imprimir "time START -> ${Datas.hoje().format("dd/MM/yyyy HH:mm:ss")}"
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

/*Parâmetros*/
competenciaParam = parametros.competencia.valor
competenciaInicio = UtilParam.retornaInicioFimMes(competenciaParam).inicio
competenciaFim = UtilParam.retornaInicioFimMes(competenciaParam).fim

competenciaParamInicio = competenciaInicio.format("yyyy-MM-dd")
competenciaParamFim = competenciaFim.format("yyyy-MM-dd")
competenciaFim = competenciaFim.formatar("yyyy-MM-dd'T'HH:mm:ss")

imprimir "competenciaFim" + competenciaFim

situacao = parametros.situacao.selecionados
matriculaSelecao = parametros.matriculaSelecao.selecionados
organogramaSelecao = parametros.organograma.selecionados
grupoFuncional = parametros.grupoFuncional.selecionados
cargosSelecao = parametros.cargo.selecionados.collect{it.toString()}
selecaoAvancada = parametros.selecaoAvancada.selecionados
selecaoCampos = parametros.campos.valor
quebra = parametros.quebra?.selecionado?.toString()
ordem = parametros.ordem?.selecionado?.toString()
pOrdemQuebra = parametros.pOrdemQuebra?.selecionado?.toString()
pAssinatura = parametros.pAssinatura.selecionado

/*Critérios*/
filtroMatriculas = "dataInicioContrato <= $competenciaParamFim"

if(matriculaSelecao) {
  filtroMatriculas += " and id in (${matriculaSelecao.join(', ')})";
}

if(selecaoAvancada){
  selecaoAvancada = selecaoAvancada.toString().replaceAll("[\\[\\]\"]", "")
  filtroSelecaoAvancada = "id in ($selecaoAvancada)"
}else{
  filtroSelecaoAvancada = ''
}

if(selecaoCampos){
  selecaoCampos = selecaoCampos.split(',')
  
  totalCampos = selecaoCampos.size()
  
  if(totalCampos > 8){
    suspender("É possível a seleção de apenas 8 campos para visualização no relatório!")
  } 
}

assinante = []
if(pAssinatura){
  assinante = fonteMatriculas.busca(criterio: "id = $pAssinatura",campos: "pessoa(nome), funcionario(cargo(descricao))").collectEntries{[nome: it.pessoa.nome, cargo: it.funcionario.cargo.descricao]}
}


/*Listagem matriculas*/
listaMat = []
dadosRelatorio = []
dadosEnvio = []
mapDados = [:]
mapHistorico = [:]

imprimir "time Antes 'dadosPessoaFisica' -> ${Datas.hoje().format("dd/MM/yyyy HH:mm:ss")}"
dadosPessoaFisica = fontePessoaFisica.busca(campos: "id, cpf, numeroRgIdentidade, numeroPisPasep")// inserir o campo que busca
imprimir "time Depois 'dadosPessoaFisica' -> ${Datas.hoje().format("dd/MM/yyyy HH:mm:ss")}"
/*Faz a busca em todas as matrículas da competência*/
camposMatricula = "eSocial, pessoa(sexo, id, nome), id, codigoMatricula(numero, contrato, digitoVerificador), situacao"
imprimir "filtroMatriculas ${filtroMatriculas}"
imprimir "time Antes 'dadosMatriculas' -> ${Datas.hoje().format("dd/MM/yyyy HH:mm:ss")}"
//dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas.toString().replace("\"", ""),campos: camposMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])
imprimir "time Depois 'dadosMatriculas . busca' -> ${Datas.hoje().format("dd/MM/yyyy HH:mm:ss")}"
//imprimir "dadosMatriculas [${dadosMatriculas.size()}]"

dadosMatriculasFirstID = fonteMatriculas.busca(criterio: filtroMatriculas.toString().replace("\"", ""),ordenacao: "id asc",campos: "id", parametros: [selecaoAvancada: filtroSelecaoAvancada], primeiro: true)
dadosMatriculasFirstID = dadosMatriculasFirstID?.id?:0
imprimir "filtroInicial ${dadosMatriculasFirstID}"

dadosMatriculasLastID = fonteMatriculas.busca(criterio: filtroMatriculas.toString().replace("\"", ""),ordenacao: "id desc",campos: "id", parametros: [selecaoAvancada: filtroSelecaoAvancada], primeiro: true)
dadosMatriculasLastID = dadosMatriculasLastID?.id?:0
imprimir "filtroFinal ${dadosMatriculasLastID}"

if((dadosMatriculasFirstID+dadosMatriculasLastID)>0){
  def passo=5000
  def filtroInicial=dadosMatriculasFirstID//49710036
  def filtroFinal=filtroInicial+passo
  def idMaximoSeguranca = dadosMatriculasLastID//50666734
  
  while (filtroInicial < idMaximoSeguranca) {
    
    def filtroBloco = "${filtroMatriculas} and id > ${filtroInicial} and id <= ${filtroFinal}"
    imprimir "Buscando bloco: ${filtroBloco}"
    def dadosMatriculas = fonteMatriculas.busca(criterio: filtroBloco.toString().replace("\"", ""),ordenacao: "id asc",campos: camposMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])
    
    imprimir "dadosMatriculas -> [${dadosMatriculas?.size()}]"
    
    def qtd = 0
    
    dadosMatriculas.each { item ->
      qtd++
      

      def nomeSocial = ""//getNomeSocial(item.pessoa.id)
      
      listaMat << [
        pessoaId    : item.pessoa.id,
        nomeSocial  : nomeSocial,
        matriculaId : item.id,
        codigoMatricula : item.codigoMatricula.numero + "/" + item.codigoMatricula.contrato,
        codigoMatriculaSort : item.codigoMatricula.numero,
        pessoaNome  : nomeSocial ?: item.pessoa.nome,
        situacao    : item.situacao,
        sexo        : item.pessoa.sexo,
        eSocial     : item.eSocial
      ]
  
  
      
    }
    imprimir "Qtd processada no bloco: ${qtd}"
     filtroInicial = filtroFinal
    filtroFinal = filtroFinal + passo
    
  }
}

// Armazena ids da fonte de matrículas
/*dadosMatriculas.findAll{item->

def nomeSocial = ""//getNomeSocial(item.pessoa.id)

listaMat << [
pessoaId    : item.pessoa.id,
nomeSocial  : nomeSocial,
matriculaId : item.id,
codigoMatricula : item.codigoMatricula.numero + "/" + item.codigoMatricula.contrato,
codigoMatriculaSort : item.codigoMatricula.numero,
pessoaNome  : nomeSocial ?: item.pessoa.nome,
situacao    : item.situacao,
sexo        : item.pessoa.sexo,
eSocial     : item.eSocial
]

}*/
imprimir "time Depois 'dadosMatriculas' -> ${Datas.hoje().format("dd/MM/yyyy HH:mm:ss")}"

for(itemlistaMat in listaMat){ 
  
  //Parâmetro de matricula
  matriculaId = itemlistaMat.matriculaId
  pessoaIdBusca = itemlistaMat.pessoaId
  
  //Chamada do componente
  dadosHistMat = dadosHist.getHistorico(matriculaId, competenciaFim)
  //Aqui há o histórico da última competência
  imprimir "dadosHistMat" + dadosHistMat
  
  if(!dadosHistMat){continue}
  
  // Com esta variável é possível percorrer pela fonte de histórico das matrículas e buscar os dados que o componente não contém 
  histMatId = dadosHistMat.id
  
  filtroHistoricoMatricula = "id = $histMatId"
  
  if(situacao){
    def situacoes = situacao.collect { it.toString().trim() }
    def partesDoFiltro = []
    
    situacoes.each { s ->
      if(s == 'TRABALHANDO'){
        partesDoFiltro << "(situacao in ('TRABALHANDO') or rescisao.data > " + competenciaParamFim + ")"
      } else if(s == 'DEMITIDO'){
        partesDoFiltro << "(situacao in ('DEMITIDO') or rescisao.data <= " + competenciaParamFim + ")"
      } else {
        partesDoFiltro << "situacao in ('${s}')"
      }
    }
    if(!partesDoFiltro.isEmpty()){
      filtroHistoricoMatricula += " and (" + partesDoFiltro.join(" or ") + ")"
    }
  }
  
  if(organogramaSelecao){
    filtroHistoricoMatricula += " and organograma.id in (${organogramaSelecao.join(', ')})" 
  }
  if(grupoFuncional){
    filtroHistoricoMatricula += " and grupoFuncional.descricao in ('${grupoFuncional.join("', '")}')"
  }
  
  camposHistMat = "id, tipo, geraRegistroPreliminar, dataInicioContrato, eSocial, formaPagamento, origemConcurso, situacao, inicioVigencia, rendimentoMensal, dataAlteracaoSalarioEsocial, enviarEsocial, isConselheiroTutelar, regimeClt, dataAdmissaoRetificadaProcTrab, codigoMatricula(numero, contrato, digitoVerificador), grupoFuncional(id, descricao), contaBancariaPagamento(numero, digito, tipo), concurso(id, descricao, numeroEdital), concursoProcessoSeletivo(id, descricao, numeroEdital), atoContrato(numeroOficial, ementa, tipo(descricao, classificacao, id), id), atoAlteracaoSalario(tipo(id, descricao, classificacao), id, numeroOficial, ementa), motivoAlteracaoSalario(id, descricao), pessoa(nome, cpf, dataNascimento, sexo, quantidadeDependentesIrrf, quantidadeDependentesSalarioFamilia, endereco(logradouro(id, descricao), bairro(id, nome), id, cep, numero, complemento)), pensionista(nivelSalarial(descricao), classeReferencia(classe, referencia)), aposentado(classeReferencia(classe, referencia), nivelSalarial(descricao)), conselheiroTutelar(vinculoEmpregaticio(descricao), quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao), cbo(id, codigoClassificacao, descricao, nivel))),  estagiario(cargo(descricao, cbo(id, codigoClassificacao, descricao, nivel)), quantidadeHorasMes), funcionario(dataBase, quantidadeHorasMes, cargoComissionado(descricao, tipo(descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), vinculoEmpregaticio(descricao), cargo(descricao, cbo(id, codigoClassificacao, descricao, nivel)), nivelSalarial(descricao), classeReferencia(classe, referencia)), organograma(id, numero, nivel, descricao, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso)), rescisao(motivoRescisao(id, tipo, classificacaoCaged, classificacaoSefip, classificacaoSaqueFgts, codigoSaqueFgts, classificacao), id, data)"
  
  //imprimir 'filtroHistoricoMatricula: ' + filtroHistoricoMatricula
  dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistMat, criterio: filtroHistoricoMatricula, parametros:  ["inicioVigencia":competenciaFim,"vigenciaHistoricaSelecao":competenciaFim,"selecaoAvancada":filtroSelecaoAvancada])
  descSecretaria = []
  
  
  if(!dadosHistoricoMatricula){continue}
  
  //imprimir "dadosHistoricoMatricula" + dadosHistoricoMatricula
  
  for (itemHistoricoMatricula in dadosHistoricoMatricula) {
    
    //TODO: verificar se a situação do itemHistoricoMatricula condiz com a data da demissão, pois a situação do último histórico pode estar demitida sem estar de fato
    
    
    fonteAfastamentos = Dados.pessoal.v2.afastamentos;
    
    filtroAfastamentos = "matricula.id = " + itemHistoricoMatricula.id
    
    dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos,ordenacao: "inicioAfastamento asc", campos: "inicioAfastamento, fimAfastamento, tipoAfastamento(classificacao)")
    
    percorrer (dadosAfastamentos) { itemAfastamentos ->
      
    }
    
    
    imprimir "itemHistoricoMatricula" + itemHistoricoMatricula
    //CBO - Específicos para CBO de funcionários sem cargo comissionado
    cbo = ""    
    cbo = itemHistoricoMatricula?.funcionario?.cargo?.cbo?.descricao ?:
    itemHistoricoMatricula?.conselheiroTutelar?.cargo?.cbo?.descricao ?:
    itemHistoricoMatricula?.estagiario?.cargo?.cbo?.descricao ?: 'Não informado'
    
    //Código do CBO
    cboCodigo = ""    
    cboCodigo = itemHistoricoMatricula?.funcionario?.cargo?.cbo?.codigoClassificacao ?:
    itemHistoricoMatricula?.conselheiroTutelar?.cargo?.cbo?.codigoClassificacao ?:
    itemHistoricoMatricula?.estagiario?.cargo?.cbo?.codigoClassificacao ?: 'Não informado'
    
    //CBO - Específicos para CBO de funcionários com cargo comissionado
    cboComissionado = ""
    cboComissionado = itemHistoricoMatricula?.funcionario?.cargoComissionado?.cbo?.codigoClassificacao ?:
    itemHistoricoMatricula?.conselheiroTutelar?.cargoComissionado?.cbo?.codigoClassificacao ?: 'Não informado'
    
    //Código do CBO Comissionado
    codigoCboComissionado = ""
    codigoCboComissionado = itemHistoricoMatricula?.funcionario?.cargoComissionado?.cbo?.descricao ?:
    itemHistoricoMatricula?.conselheiroTutelar?.cargoComissionado?.cbo?.descricao ?: 'Não informado'
    
    //busca dados quando solicitada quebra
    numeroNivel = Dados.pessoal.v2.nivelSalarial.busca(criterio: "id = ${itemHistoricoMatricula.funcionario.nivelSalarial.id}",campos: "camposAdicionais(padrao(i_niveis))").find()?.camposAdicionais?.padrao?.i_niveis?:''
    
    //quebraNivelSalarial = itemHistoricoMatricula.funcionario.nivelSalarial.descricao ? (numeroNivel + " " + itemHistoricoMatricula.funcionario.nivelSalarial.descricao) : 'Não informado'
    organogramaNome = itemHistoricoMatricula.organograma.descricao
    organogramaId = itemHistoricoMatricula.organograma.id
    
    funcionalDescricao = itemHistoricoMatricula.grupoFuncional?.descricao ?: 'Não informado'
    funcionalId = itemHistoricoMatricula.grupoFuncional?.id ?: ''
    
    objOrganograma = itemHistoricoMatricula.organograma 
    
    lotacaoFisica = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.descricao}[0]) ?: 'Sem lotação principal'
    lotacaoFisicaId = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.id}[0]) ?: 'Sem lotação principal'
    
    //carga Horaria
    cargaHoraria = itemHistoricoMatricula?.funcionario?.quantidadeHorasMes ?: 
    itemHistoricoMatricula?.conselheiroTutelar?.quantidadeHorasMes ?: 
    itemHistoricoMatricula?.estagiario?.quantidadeHorasMes ?: "0"
    
    
    cargoDescricao = itemHistoricoMatricula?.funcionario?.cargo?.descricao ?: 
    itemHistoricoMatricula?.conselheiroTutelar?.cargo?.descricao ?: 
    itemHistoricoMatricula?.estagiario?.cargo?.descricao ?: ""
    
    
    cargoId = itemHistoricoMatricula?.funcionario?.cargo?.id ?: 
    itemHistoricoMatricula?.conselheiroTutelar?.cargo?.id ?: 
    itemHistoricoMatricula?.estagiario?.cargo?.id
    
    if(parametros.cargo.selecionados.size() > 0) {
      if(!cargosSelecao.contains(String.valueOf(cargoDescricao))) {
        continue
      }
    }
    
    vinculoEmpregaticio = itemHistoricoMatricula?.funcionario?.vinculoEmpregaticio?.descricao ?:
    itemHistoricoMatricula?.conselheiroTutelar?.vinculoEmpregaticio?.descricao ?: 'Não informado'
    vinculoEmpregaticioId = itemHistoricoMatricula?.funcionario?.vinculoEmpregaticio?.id ?:
    itemHistoricoMatricula?.conselheiroTutelar?.vinculoEmpregaticio?.id ?: 'Não informado'
    
    
    quebraDescricao = ""
    quebraCodigo = ""
    if(quebra == 'organogramaNivel3'){
      quebraDescricao = 'Organograma: ' + organogramaNome
      quebraCodigo = organogramaId
    }else if(quebra == 'grupoFuncional'){
      quebraDescricao = 'Grupo funcional: ' + funcionalDescricao
      quebraCodigo = funcionalId
    }else if(quebra == 'secretaria') {
      quebraDescricao = 'Secretaria: ' + UtilParam.retornaDescricaoQuebraSecretaria(objOrganograma)
      quebraCodigo = ''
    }else if(quebra == 'cargo') {
      quebraDescricao = 'Cargo: ' + cargoDescricao
      quebraCodigo = cargoId
    }else if(quebra == 'vinculoEmpregaticio') {
      quebraDescricao = 'Vínculo empregatício: ' + vinculoEmpregaticio
      quebraCodigo = vinculoEmpregaticioId
    }else if(quebra == 'lotacaoFisica'){
      quebraDescricao = 'Lotação física principal: ' + lotacaoFisica
      quebraCodigo = lotacaoFisicaId
    }
    
    ordenacao = ""
    if(ordem == 'codigo'){
      ordenacao = itemlistaMat.codigoMatriculaSort
    }else if(ordem == 'nome'){
      ordenacao = itemlistaMat.pessoaNome
    }
    idMotivo = itemHistoricoMatricula.rescisao.motivoRescisao.id
    motivoRescisao = ""
    if (idMotivo) {
      motivoRescisao = Dados.folha.v2.motivosRescisao.busca(criterio: "id = $idMotivo",campos: "descricao", primeiro: true)?.descricao?:""
    }
    
    cargoComissionadoFuncionario = "Não definido"
    cargoEfetivoFuncionario = "Não definido"
    if(itemHistoricoMatricula.funcionario.cargo.descricao){
      if(itemHistoricoMatricula.funcionario.cargo.tipo.classificacao == 'COMISSIONADO'){
        cargoComissionadoFuncionario = itemHistoricoMatricula.funcionario.cargo.descricao
      } else {
        if(itemHistoricoMatricula.funcionario.cargoComissionado.tipo.classificacao == 'COMISSIONADO'){
          cargoComissionadoFuncionario = itemHistoricoMatricula.funcionario.cargoComissionado.descricao
          cargoEfetivoFuncionario = itemHistoricoMatricula.funcionario.cargo.descricao
        }
        cargoEfetivoFuncionario = itemHistoricoMatricula?.funcionario?.cargo?.descricao ?: 
        itemHistoricoMatricula?.conselheiroTutelar?.cargo?.descricao ?: 
        itemHistoricoMatricula?.estagiario?.cargo?.descricao
      }
    } else{
      cargoEfetivoFuncionario = itemHistoricoMatricula?.funcionario?.cargo?.descricao ?: 
      itemHistoricoMatricula?.conselheiroTutelar?.cargo?.descricao ?: 
      itemHistoricoMatricula?.estagiario?.cargo?.descricao ?: "Não informado"
    }
    
    
    if(itemHistoricoMatricula.tipo == 'ESTAGIARIO'){
      // Necessário pois a fonte de histórico matricula não existe o field nivelSalarial e Classe/Referencia para matrículas do tipo estagiario
      Dados.'folha-integracao'.v1.estagiario.buscarTodosComHistorico(criterio: "id = ${itemHistoricoMatricula.id}",campos: "id, nivelSalarialDescricao, classeReferenciaReferencia, classeReferenciaClasse").each { itemEstagiario ->
        nivelSalarialEstagiario = itemEstagiario?.nivelSalarialDescricao
        ReferenciaEstagiario = itemEstagiario?.classeReferenciaReferencia
        ClasseEstagiario = itemEstagiario?.classeReferenciaClasse
      }
    } else {
      nivelSalarialEstagiario = nulo
      ReferenciaEstagiario = nulo
      ClasseEstagiario = nulo }
    
    
    nivelSalarial = (itemHistoricoMatricula?.funcionario?.nivelSalarial?.descricao ?:
                     itemHistoricoMatricula?.conselheiroTutelar?.nivelSalarial?.descricao ?:
                     itemHistoricoMatricula?.aposentado?.nivelSalarial?.descricao ?:
                     itemHistoricoMatricula?.pensionista?.nivelSalarial?.descricao ?: nivelSalarialEstagiario ?: 'Não informado') 
    
    classeReferencia = ((itemHistoricoMatricula?.funcionario?.classeReferencia?.classe ?:
                         itemHistoricoMatricula?.conselheiroTutelar?.classeReferencia?.classe ?:
                         itemHistoricoMatricula?.aposentado?.classeReferencia?.classe ?:
                         itemHistoricoMatricula?.pensionista?.classeReferencia?.classe ?: ReferenciaEstagiario ?: "Não informado") + " - " +
                        (itemHistoricoMatricula?.funcionario?.classeReferencia?.referencia ?:
                         itemHistoricoMatricula?.conselheiroTutelar?.classeReferencia?.referencia ?:
                         itemHistoricoMatricula?.aposentado?.classeReferencia?.referencia ?:
                         itemHistoricoMatricula?.pensionista?.classeReferencia?.referencia ?: ClasseEstagiario ?: "")) ?: 'Não informado'
    
    // imprimir itemHistoricoMatricula
    dadosEnvio = [ 
      codigoMatricula: itemlistaMat.codigoMatricula,
      pessoaNome: itemlistaMat.pessoaNome,
      situacao: dadosHistMat.situacao ?: itemlistaMat.situacao,
      cpf: formataCpfCnpj(dadosPessoaFisica.find{ numCpf -> (numCpf.id == pessoaIdBusca)}?.cpf ?: "Não informado"),
      cargoEfetivoFuncionario: cargoEfetivoFuncionario,
      cargoComissionadoFuncionario: cargoComissionadoFuncionario,
      vinculoEmpregaticio: vinculoEmpregaticio?: "Não informado",
      dtAdmissao: itemHistoricoMatricula.dataInicioContrato?.format("dd/MM/yyyy"),
      dtPosse: itemHistoricoMatricula.funcionario.dataPosse?.format("dd/MM/yyyy"),
      nivelSalarial: nivelSalarial,
      classeReferencia: classeReferencia,
      salario: formataSalario(itemHistoricoMatricula.rendimentoMensal),
      dtNascimento: itemHistoricoMatricula.pessoa.dataNascimento?.format("dd/MM/yyyy"),
      dataBase: itemHistoricoMatricula.funcionario.dataBase?.format("dd/MM/yyyy"),
      numeroRgIdentidade: dadosPessoaFisica.find{numRg -> (numRg.id == pessoaIdBusca)}?.numeroRgIdentidade?:"Não informado",
      pis: dadosPessoaFisica.find{numPis -> (numPis.id == pessoaIdBusca)}?.numeroPisPasep?:"Não informado",
      //cargoTemporario: itemHistoricoMatricula.funcionario.vinculoEmpregaticio.vinculoTemporario ? dadosHistMat.funcionario.cargo.descricao : "",
      dataRescisao: (itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy") == "01/01/1800") ? "-" : itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy"),
      sexo: Caracteres.capitaliza(itemlistaMat.sexo),
      cbo: (cboCodigo + " - " + Caracteres.capitaliza(cbo)),
      cboComissionado: (codigoCboComissionado + " - " + Caracteres.capitaliza(cboComissionado)),
      eSocial: itemHistoricoMatricula.eSocial ?: itemlistaMat.eSocial,
      dependenteIrrf: quantidadeFilhoMatricula(pessoaIdBusca),
      quebraDescricao: quebraDescricao,
      quebraCodigo: quebraCodigo,
      ordenacao: ordenacao,
      lotacaoFisica: lotacaoFisica,
      organograma: organogramaNome,
      motivoRescisao: motivoRescisao,
      cargaHoraria: cargaHoraria
    ]
    
    imprimir "dadosEnvio" + dadosEnvio
    
    chave = itemlistaMat.matriculaId
    
    mapDados[chave] = [
      titulo0: '',
      titulo1: '',
      titulo2: '',
      titulo3: '',
      titulo4: '',
      titulo5: '',
      titulo6: '',
      titulo7: '',
      campo0: '',
      campo1: '',
      campo2: '',
      campo3: '',
      campo4: '',
      campo5: '',
      campo6: '',
      campo7: '',
      ordenacao: '',
      quebraDescricao: '',
      quebraCodigo: '',
      assinanteNome: assinante?.nome?: "",
      assinanteCargo: assinante?.cargo?: "",
      
    ]
    
    //imprimir listCampos
    selecaoCampos.eachWithIndex{ item, index ->
      campo = "campo${index}"
      tit = "titulo${index}"
      
      valor = dadosEnvio."${selecaoCampos[index]}"
      
      mapDados[chave]["${tit}"] = formataTitulo(item)
      mapDados[chave]["${campo}"] = valor
      mapDados[chave]['quebraDescricao'] = dadosEnvio.quebraDescricao
      mapDados[chave]['quebraCodigo'] = dadosEnvio.quebraCodigo
      mapDados[chave]['ordenacao'] = dadosEnvio.ordenacao
    }
  }
}

//imprimir mapDados

if(quebra){
  if(pOrdemQuebra){
    if(pOrdemQuebra == 'codigo'){
      if(ordem){
        mapDados = mapDados.sort{a,b -> a.value.get('quebraCodigo') <=> b.value.get('quebraCodigo') ?: a.value.get('ordenacao') <=> b.value.get('ordenacao')}
      }else{
        mapDados = mapDados.sort{a,b -> a.value.get('quebraCodigo') <=> b.value.get('quebraCodigo')}
      }
    }else{
      if(ordem){
        mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('ordenacao') <=> b.value.get('ordenacao')}
      }else{
        mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao')}
      }
    }
  }else{
    if(ordem){
      mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('ordenacao') <=> b.value.get('ordenacao')}
    }else{
      mapDados = mapDados.sort{a,b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao')}
    }
  }
}else{
  if(ordem){
    mapDados = mapDados.sort{a,b -> a.value.get('ordenacao') <=> b.value.get('ordenacao')}
  }
}

mapDados.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)  
}

//Funções reservadas
def quantidadeFilhoMatricula(idPessoa) {
  cont = 0
  contadorDependenteIrrf = 0
  
  itemPessoaFisica = fontePessoaFisica.buscaDependente(campos: "grau, irrf", parametros: ["pessoaFisicaId": idPessoa]).collect()
  
  cont = itemPessoaFisica.findAll{it.grau == "FILHO"}.size()
  contadorDependenteIrrf = itemPessoaFisica.findAll{it.irrf}.size()  
  return cont
}

def formataSalario(salario){
  simboloMoeda = 'R$'
  valorFormatado = String.format("%s %.2f", simboloMoeda, salario).replace('.', ',')
  return valorFormatado
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj != "Não informado"){
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return "Não informado"
}


def formataTitulo(item){
  titulo = ''
  
  switch(item){
    case 'codigoMatricula': titulo = 'Cód. Matrícula';break;
    case 'pessoaNome': titulo = 'Nome';break;
    case 'cpf': titulo = 'CPF';break;
    case 'cargoEfetivoFuncionario': titulo = 'Cargo Efetivo';break;
    case 'situacao': titulo = 'Situação';break;
    case 'cargoComissionadoFuncionario': titulo = 'Cargo Comissionado';break;
    case 'dtAdmissao': titulo = 'Data Admissão';break;
    case 'dtPosse': titulo = 'Data Posse';break;
    case 'nivelSalarial': titulo = 'Nível Salarial';break;
    case 'salario': titulo = 'Salário';break;
    case 'dtNascimento': titulo = 'Data Nascimento';break;
    case 'dataBase': titulo = 'Data Base';break;
    case 'classeReferencia': titulo = 'Classe/Referência';break;
    case 'numeroRgIdentidade': titulo = 'RG';break;
    case 'pis': titulo = 'PIS';break;
    case 'cargoTemporario': titulo = 'Cargo Temporário';break;
    case 'dataRescisao': titulo = 'Data Rescisão';break;
    case 'sexo': titulo = 'Sexo';break;
    case 'cbo': titulo = 'CBO';break;
    case 'cboCodigo': titulo = 'Cód. CBO';break;
    case 'cboComissionado': titulo = 'CBO Comissionado';break;
    case 'cargaHoraria': titulo = 'Carga Horária';break;
    case 'codigoCboComissionado': titulo = 'Cód. CBO Comissionado';break;
    case 'eSocial': titulo = 'eSocial';break;
    case 'vinculoEmpregaticio': titulo = 'Vínculo empregatício';break;
    case 'dependenteIrrf': titulo = 'Dependentes';break;
    case 'lotacaoFisica': titulo = 'Lotação Principal'; break
    case 'organograma': titulo = 'Organograma'; break
    case 'motivoRescisao': titulo = 'Motivo Rescisão'; break
    
  }
  
  return titulo
}

retornar fonte