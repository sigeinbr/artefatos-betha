//Componentes utilizados
dadosHist = importar('dados_historico_matricula')
UtilParam = importar('utilitario_parametro_relatorio_demitidos')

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
filtroMatriculas = "(rescisao.data >= $competenciaParamInicio or rescisao.data is null)"
imprimir "filtroMatriculas -- $filtroMatriculas"
/*if(matriculaSelecao) {
  filtroMatriculas += " and id in (${matriculaSelecao.join(', ')})";
} else {
  filtroMatriculas += " and (rescisao.data >= $competenciaParamInicio or rescisao.data is null)"
}*/
/*Critérios*/
//filtroMatriculas = "dataInicioContrato <= $competenciaParamFim"

/*if(matriculaSelecao) {
  filtroMatriculas += " and id in (${matriculaSelecao.join(', ')})";
} else {
  filtroMatriculas += " and (rescisao.data >= $competenciaParamInicio or rescisao.data is null)"
}*/

if(selecaoAvancada){
  selecaoAvancada = selecaoAvancada.toString().replaceAll("[\\[\\]\"]", "")
  filtroSelecaoAvancada = "id in ($selecaoAvancada)"
}else{
  filtroSelecaoAvancada = ''
}

mapCampos = [:]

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

imprimir assinante


/*Listagem matriculas*/
listaMat = []
dadosRelatorio = []

dadosPessoaFisica = fontePessoaFisica.busca(campos: "id, cpf, numeroRgIdentidade, numeroPisPasep")// inserir o campo que busca

/*Faz a busca em todas as matrículas da competência*/

camposMatricula = "eSocial, pessoa(sexo, id, nome), id, codigoMatricula(numero, contrato, digitoVerificador), situacao"
//imprimir "filtroMatriculas ${filtroMatriculas}"
dadosMatriculas = fonteMatriculas.busca(criterio: "",campos: camposMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])
// Armazena ids da fonte de matrículas
dadosMatriculas.findAll{item->
  listaMat << [
    pessoaId    : item.pessoa.id,
    matriculaId : item.id,
    codigoMatricula : item.codigoMatricula.numero + "/" + item.codigoMatricula.contrato,
    codigoMatriculaSort : item.codigoMatricula.numero,
    pessoaNome  : item.pessoa.nome,
    situacao    : item.situacao,
    sexo        : item.pessoa.sexo,
    eSocial     : item.eSocial
  ]
}

dadosEnvio = []
mapDados = [:]
mapHistorico = [:]

/*listIdsMatriculas = listaMat.matriculaId
if (listIdsMatriculas) {
mapHistorico = dadosHist.getMapHistoricos(listIdsMatriculas, competenciaFim)
}*/

for(itemlistaMat in listaMat){ 
  
  //Parâmetro de matricula
  matriculaId = itemlistaMat.matriculaId
  pessoaIdBusca = itemlistaMat.pessoaId
  
  //Chamada do componente
  //dadosHistMat = mapHistorico[matriculaId]
  dadosHistMat = dadosHist.getHistorico(matriculaId, competenciaFim)
  if(!dadosHistMat){continue}
  
  // Com esta variável é possível percorrer pela fonte de histórico das matrículas e buscar os dados que o componente não contém 
  histMatId = dadosHistMat.id
  
  filtroHistoricoMatricula = "id = $histMatId"
  
  if(situacao){
    filtroHistoricoMatricula += " and situacao in ('${situacao.join("', '")}')"
  }
  if(organogramaSelecao){
    filtroHistoricoMatricula += " and organograma.id in (${organogramaSelecao.join(', ')})" 
  }
  if(grupoFuncional){
    filtroHistoricoMatricula += " and grupoFuncional.descricao in ('${grupoFuncional.join("', '")}')"
  }
  
  imprimir 'filtroHistoricoMatricula: ' + filtroHistoricoMatricula
  dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: filtroHistoricoMatricula, parametros: [selecaoAvancada: filtroSelecaoAvancada])
  descSecretaria = []
  
  if(!dadosHistoricoMatricula){continue}
  
  for (itemHistoricoMatricula in dadosHistoricoMatricula) {
    
    fonteRemuneracoes = Dados.folha.v1.remuneracoes;
dadosRemuneracoes = fonteRemuneracoes.busca(criterio: "matricula.id = $histMatId", campos: "parametrosCalculoRescisao(reporVaga)")

percorrer (dadosRemuneracoes) { itemRemuneracoes ->
  se(itemRemuneracoes.parametrosCalculoRescisao.reporVaga == true){
    continuar()
  }
}
    
    //imprimir itemHistoricoMatricula
    
    cboComissionado = ""
    cbo = ""
    //CBO - Específicos para CBO de funcionários sem cargo comissionado
    
    if(itemHistoricoMatricula?.funcionario?.cargo?.cbo?.descricao?:null){
      cbo = itemHistoricoMatricula.funcionario.cargo.cbo.descricao
    }
    if(itemHistoricoMatricula?.conselheiroTutelar?.cargo?.cbo?.descricao?:null){
      cbo = itemHistoricoMatricula.conselheiroTutelar.cargo.cbo.descricao
    } 
    if(itemHistoricoMatricula?.estagiario?.cargo?.cbo?.descricao?:null){
      cbo = itemHistoricoMatricula.estagiario.cargo.cbo.descricao
    }
    
    //CBO - Específicos para CBO de funcionários com cargo comissionado
    if(itemHistoricoMatricula?.funcionario?.cargoComissionado?.cbo?.descricao?:null){
      cboComissionado = itemHistoricoMatricula.funcionario.cargoComissionado.cbo.descricao
    }
    if(itemHistoricoMatricula?.conselheiroTutelar?.cargoComissionado?.cbo?.descricao?:null){
      cboComissionado = itemHistoricoMatricula.conselheiroTutelar.cargoComissionado.cbo.descricao
    }
    
    //busca dados quando solicitada quebra
    fonteNivelSalarial = Dados.pessoal.v2.nivelSalarial;
    
    numeroNivel = fonteNivelSalarial.busca(criterio: "id = ${itemHistoricoMatricula.funcionario.nivelSalarial.id}",campos: "camposAdicionais(padrao(i_niveis))").find()?.camposAdicionais?.padrao?.i_niveis?:''
    
    //quebraNivelSalarial = itemHistoricoMatricula.funcionario.nivelSalarial.descricao ? (numeroNivel + " " + itemHistoricoMatricula.funcionario.nivelSalarial.descricao) : 'Não informado'
    organogramaNome = itemHistoricoMatricula.organograma.descricao
    organogramaId = itemHistoricoMatricula.organograma.id
    
    funcionalDescricao = itemHistoricoMatricula.grupoFuncional?.descricao ?: 'Não informado'
    funcionalId = itemHistoricoMatricula.grupoFuncional?.id ?: ''
    
    objOrganograma = itemHistoricoMatricula.organograma
    
    cargoDescricao = itemHistoricoMatricula.funcionario.cargo.descricao
    cargoId = itemHistoricoMatricula.funcionario.cargo.id
    
    vinculoEmpregaticio = itemHistoricoMatricula.funcionario.vinculoEmpregaticio.descricao
    vinculoEmpregaticioId = itemHistoricoMatricula.funcionario.vinculoEmpregaticio.id
    
    lotacaoFisica = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.descricao}[0]) ?: 'Sem lotação principal'
    lotacaoFisicaId = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":matriculaId]).collect {it.lotacaoFisica.id}[0]) ?: 'Sem lotação principal'
    
    
    if(itemHistoricoMatricula.isConselheiroTutelar){
      cargoDescricao = itemHistoricoMatricula.conselheiroTutelar.cargo.descricao
    }
    if(itemHistoricoMatricula.tipo == 'ESTAGIARIO'){
      cargoDescricao = itemHistoricoMatricula.estagiario.cargo.descricao
    }
    
    if(parametros.cargo.selecionados.size() > 0) {
      if(!cargosSelecao.contains(String.valueOf(cargoDescricao))) {
        continue
      }
    }
    
    quebraDescricao = ""
    quebraCodigo = ""
    
    if(quebra == 'organogramaNivel3'){
      quebraDescricao = 'Organograma: ' + organogramaId + " " + organogramaNome
      quebraCodigo = organogramaId
    }else if(quebra == 'secretaria') {
      quebraDescricao = UtilParam.retornaDescricaoQuebraSecretaria(objOrganograma)
      quebraCodigo = ''
    }else if(quebra == 'cargo') {
      quebraDescricao = 'Cargo: ' + cargoDescricao
      quebraCodigo = cargoId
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
    //salario = "R\$ " + itemHistoricoMatricula.rendimentoMensal.toString().replace(".",",")
    
    dadosEnvio = [ 
      codigoMatricula: itemlistaMat.codigoMatricula,
      pessoaNome: itemlistaMat.pessoaNome,
      situacao: dadosHistMat.situacao ?: itemlistaMat.situacao,
      cpf: formataCpfCnpj(dadosPessoaFisica.find{ numCpf -> (numCpf.id == pessoaIdBusca)}?.cpf ?: "Não informado"),
      cargoEfetivoFuncionario: dadosHistMat.funcionario.cargo.descricao?:dadosMatriculas.find{cargo -> (cargo.id == matriculaId && cargo.funcionario.cargo.tipo.classificacao == 'EFETIVO')}?.funcionario?.cargo?.descricao?:"Não informado",
      cargoComissionadoFuncionario: dadosHistoricoMatricula.find{cargoComissionado -> (cargoComissionado.id == histMatId && cargoComissionado.funcionario.cargoComissionado.tipo.classificacao == 'COMISSIONADO')}?.funcionario?.cargoComissionado?.descricao?:"Não informado",
      vinculoEmpregaticio: itemHistoricoMatricula.funcionario.vinculoEmpregaticio.descricao,
      dtAdmissao: itemHistoricoMatricula.dataInicioContrato?.format("dd/MM/yyyy"),
      dtPosse: itemHistoricoMatricula.funcionario.dataPosse?.format("dd/MM/yyyy"),
      nivelSalarial: itemHistoricoMatricula.funcionario.nivelSalarial.descricao,
      salario: formataSalario(itemHistoricoMatricula.rendimentoMensal),
      dtNascimento: itemHistoricoMatricula.pessoa.dataNascimento?.format("dd/MM/yyyy"),
      dataBase: itemHistoricoMatricula.funcionario.dataBase.format("dd/MM/yyyy"),
      classeReferencia: itemHistoricoMatricula.funcionario.classeReferencia.classe + " - " + itemHistoricoMatricula.funcionario.classeReferencia.referencia,
      numeroRgIdentidade: dadosPessoaFisica.find{numRg -> (numRg.id == pessoaIdBusca)}?.numeroRgIdentidade?:"Não informado",
      pis: dadosPessoaFisica.find{numPis -> (numPis.id == pessoaIdBusca)}?.numeroPisPasep?:"Não informado",
      //cargoTemporario: itemHistoricoMatricula.funcionario.vinculoEmpregaticio.vinculoTemporario ? dadosHistMat.funcionario.cargo.descricao : "",
      dataRescisao: (itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy") == "01/01/1800") ? "-" : itemHistoricoMatricula.rescisao.data.format("dd/MM/yyyy"),
      sexo: Caracteres.capitaliza(itemlistaMat.sexo),
      cbo: Caracteres.capitaliza(cbo),
      cboComissionado: Caracteres.capitaliza(cbo),
      //eSocial: Caracteres.capitaliza(itemlistaMat.eSocial),
      dependenteIrrf: quantidadeFilhoMatricula(pessoaIdBusca),
      quebraDescricao: quebraDescricao,
      quebraCodigo: quebraCodigo,
      ordenacao: ordenacao,
      lotacaoFisica: lotacaoFisica,
      organograma: organogramaNome,
      motivoRescisao: motivoRescisao
    ]
    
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

imprimir mapDados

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
    case 'cboComissionado': titulo = 'CBO Comissionado';break;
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