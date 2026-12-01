esquema = [
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  competencia: Esquema.caracter,
  ato: Esquema.caracter,
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  cargo: Esquema.caracter,
  vinculo: Esquema.caracter,  
  descricaoFuncao: Esquema.caracter,     
  dataInicial: Esquema.caracter,
  dataFinal: Esquema.caracter,
  dias: Esquema.caracter  
]

fonte = Dados.dinamico.v2.novo(esquema)

//Parâmetros
pCompetencia = parametros.pCompetencia.valor
pSelecaoAvancada = parametros.pSelecaoAvancada?.selecionados?.valor?:nulo
pMatricula = parametros.pMatricula.selecionados?.valor?:nulo

//Variáveis
registro = [:]
dias = 0

//Fontes
fonteFuncaoGratificada = Dados.rh.v1.funcaoGratificada;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

//Campos
camposFuncoesGratificadas = "id, funcao(id, descricao), id, dataInicial, dataFinal, atoInicial(tipo, numeroOficial), atoFinal(tipo, numeroOficial)"

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

criterioMatricula = ""
if(pMatricula){
  criterioMatricula = "id in (${pMatricula.join(',')})"
}

dadosMatriculas = fonteMatriculas.busca(parametros: param, campos: "id, codigoMatricula(numero), pessoa(nome, id), organograma(numero, descricao), atoContrato(numeroOficial), funcionario(vinculoEmpregaticio(descricao), cargo(descricao))", criterio: criterioMatricula)

dadosMatriculas.each{ itemMatriculas ->
  
  chave = itemMatriculas.id
  
  dadosFuncaoGratificada = fonteFuncaoGratificada.busca(campos: camposFuncoesGratificadas, criterio: "funcionario.id = $itemMatriculas.id")
  
  dadosFuncaoGratificada.each{ itemFuncaoGratificada ->      
    compInicial = itemFuncaoGratificada.dataInicial.format("yyyy-MM")+"-01"
    
    if(itemFuncaoGratificada.dataFinal.format("yyyy-MM-dd") != "1800-01-01"){ 
      dias = Datas.diferencaDias(itemFuncaoGratificada.dataInicial, itemFuncaoGratificada.dataFinal)    
      compFinal = itemFuncaoGratificada.dataFinal.format("yyyy-MM")+"-01"
    } else {
      dias = Datas.diferencaDias(itemFuncaoGratificada.dataInicial, Datas.hoje())
      compFinal = Datas.hoje().format("yyyy-MM")+"-01"
    }
    
    pCompetenciaAux = pCompetencia.toString()+"-01"
    
    compInicialDate = Date.parse("yyy-MM-dd", compInicial)
    compFinalDate = Date.parse("yyy-MM-dd", compFinal)  
    pCompetenciaDate = Date.parse("yyyy-MM-dd" ,pCompetenciaAux)        
    
    if(pCompetenciaDate >= compInicialDate && pCompetenciaDate <= compFinalDate){                                 
      
      if(registro[chave]){
        registro[chave] << [
          matricula: itemMatriculas.codigoMatricula.numero,
          nome: getNomeSocial(itemMatriculas.pessoa.id)?:itemMatriculas.pessoa.nome,
          competencia: pCompetenciaDate.format("MM/yyyy"),                 
          descricaoFuncao: itemFuncaoGratificada.funcao.descricao,                
          dataInicial: itemFuncaoGratificada.dataInicial.format("dd/MM/yyyy"),
          dataFinal: itemFuncaoGratificada.dataFinal.format("dd/MM/yyyy"),
          dias: dias,
          ato: itemMatriculas.atoContrato.numeroOficial,
          numOrganograma: itemMatriculas.organograma.numero,
          descOrganograma: itemMatriculas.organograma.descricao,
          cargo: itemMatriculas.funcionario.cargo.descricao,
          vinculo: itemMatriculas.funcionario.vinculoEmpregaticio.descricao
        ]
      } else {
        registro[chave] = [
          matricula: itemMatriculas.codigoMatricula.numero,
          nome: getNomeSocial(itemMatriculas.pessoa.id)?:itemMatriculas.pessoa.nome,
          competencia: pCompetenciaDate.format("MM/yyyy"),                 
          descricaoFuncao: itemFuncaoGratificada.funcao.descricao,                
          dataInicial: itemFuncaoGratificada.dataInicial.format("dd/MM/yyyy"),
          dataFinal: itemFuncaoGratificada.dataFinal.format("dd/MM/yyyy"),
          dias: dias,
          ato: itemMatriculas.atoContrato.numeroOficial,
          numOrganograma: itemMatriculas.organograma.numero,
          descOrganograma: itemMatriculas.organograma.descricao,
          cargo: itemMatriculas.funcionario.cargo.descricao,
          vinculo: itemMatriculas.funcionario.vinculoEmpregaticio.descricao
        ]  
      }                   
    }    
  }
}

registro = registro.sort{ a, b -> a.value.get('descricaoFuncao') <=> b.value.get('descricaoFuncao') ?: a.value.get('matricula') <=> b.value.get('matricula')}

registro.each{ chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte
def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}