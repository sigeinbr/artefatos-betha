esquema = [
  codigoMatricula: Esquema.caracter,
  nomeMatricula: Esquema.caracter,
  ocorrencia: Esquema.caracter,
  dataAcidente: Esquema.caracter,
  horasTrabalhadasAntes: Esquema.caracter,
  tipoAcidente: Esquema.caracter,
  agenteCausador: Esquema.caracter,
  situacaoGeradora: Esquema.caracter,
  tipoLocalAcidente: Esquema.caracter,
  obito: Esquema.caracter,
  atendimentosMedicos: Esquema.objeto([
    dataHora: Esquema.caracter,
    inicioAtestado: Esquema.caracter,
    fimAtestado: Esquema.caracter,
    lesao: Esquema.caracter,
    houveInternacao: Esquema.caracter,
  ]),
  cats: Esquema.objeto([
    codigo: Esquema.caracter,
    dataEmissao: Esquema.caracter,
    numeroCat: Esquema.caracter,
    iniciativaCat: Esquema.caracter,
    obito: Esquema.caracter,
    dataObto: Esquema.caracter,
  ]),
  
  estatisticasTipoOcorrencia: Esquema.objeto([
    qtd: Esquema.inteiro,
    qtdFormat: Esquema.caracter,
    descricao: Esquema.caracter,
  ]),
  
  estatisticasTipoLocal: Esquema.objeto([
    qtd: Esquema.inteiro,
    qtdFormat: Esquema.caracter,
    descricao: Esquema.caracter,
  ]),
  
  estatisticasQtdMensal: Esquema.objeto([
    qtd: Esquema.inteiro,
    qtdFormat: Esquema.caracter,
    mes: Esquema.caracter,
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema);
fonteAcidenteTrabalho = Dados.rh.v1.acidenteTrabalho;
fonteAtestados = Dados.rh.v1.atestados;
fonteCats = Dados.rh.v1.cats;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;


pDataInicial = parametros.pDataInicial.valor?.format("yyyy-MM-dd'T'hh:MM:ss")
pDataFinal = parametros.pDataFinal.valor?.format("yyyy-MM-dd'T'hh:MM:ss")
pMatricula = parametros.pMatricula.selecionados?.valor
pTipoOcorrencia = parametros.pTipoOcorrencia.selecionados?.valor
pTipoCat = parametros.pTipoCat.selecionados?.valor
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados?.valor

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

criterioAcidente = "id > 0"

if(pDataInicial){
  criterioAcidente += " and dataOcorrencia >= '$pDataInicial'"
}

if(pDataFinal){
  criterioAcidente += " and dataOcorrencia <= '$pDataFinal'"
}

if(pMatricula){
  criterioAcidente += " and matricula.id in (${pMatricula.join(', ')})"
}

if(pTipoOcorrencia){
  criterioAcidente += " and ocorrencia in ('${pTipoOcorrencia.join("', '")}')"
}

mapAcidentes = [:]
mapCats = [:]


mapEstatisticasTipoOcorrencia = [
  'ACIDENTE_TIPICO' : [qtd: 0, qtdFormat: 0, descricao: "Acidente Típico"],
  'ACIDENTE_TRAJETO' : [qtd: 0, qtdFormat: 0, descricao: "Acidente de Trajeto"],
  'DOENCA_PROFISSIONAL' : [qtd: 0, qtdFormat: 0, descricao: "Doença Profissional"],
]


mapEstatisticasTipoLocal = [
  'ESTABELECIMENTO_EMPREGADOR' : [qtd: 0, qtdFormat: 0, descricao: "Estabelecimento do empregador no Brasil"],
  'ESTABELECIMENTO_TERCEIROS' : [qtd: 0, qtdFormat: 0, descricao: "Estabelecimento de terceiros"],
  'VIA_PUBLICA' : [qtd: 0, qtdFormat: 0, descricao: "Via Pública"],
  'AREA_RURAL' : [qtd: 0, qtdFormat: 0, descricao: "Área Rural"],
  'EMBARCACAO' : [qtd: 0, qtdFormat: 0, descricao: "Embarcação"],
  'OUTROS' : [qtd: 0, qtdFormat: 0, descricao: "Outros"],
  'ESTABELECIMENTO_EMPREGADOR_EXTERIOR' : [qtd: 0, qtdFormat: 0, descricao: "Estabelecimento do empregador no exterior"],
]


mapEstatisticasQtdMensal = [
  1: [qtd: 0, qtdFormat: 0, mes: "Janeiro"],
  2: [qtd: 0, qtdFormat: 0, mes: "Fevereiro"],
  3: [qtd: 0, qtdFormat: 0, mes: "Março"],
  4: [qtd: 0, qtdFormat: 0, mes: "Abril"],
  5: [qtd: 0, qtdFormat: 0, mes: "Maio"],
  6: [qtd: 0, qtdFormat: 0, mes: "Junho"],
  7: [qtd: 0, qtdFormat: 0, mes: "Julho"],
  8: [qtd: 0, qtdFormat: 0, mes: "Agosto"],
  9: [qtd: 0, qtdFormat: 0, mes: "Setembro"],
  10: [qtd: 0, qtdFormat: 0, mes: "Outubro"],
  11: [qtd: 0, qtdFormat: 0, mes: "Novembro"],
  12: [qtd: 0, qtdFormat: 0, mes: "Dezembro"],
]

dadosAcidenteTrabalho = fonteAcidenteTrabalho.busca(criterio: criterioAcidente, campos: "id, matricula(id), ocorrencia, dataOcorrencia, horasTrabalhadasAntesAcidente, tipoAcidente(codigo, descricao, resumo), agenteCausador(descricao), situacaoGeradora(descricao), tipoLocalAcidente, atendimentosMedico(dataHora, atestado(id), diagnostico(lesao(descricao), internacao))", parametros: param).collect{it}


idsMatriculas = dadosAcidenteTrabalho.matricula.id

idsMatriculas.collate(100).each{ idMat ->
  
  mapMatriculas = fonteMatriculas.busca(criterio: "id in (${idMat.join(', ')})", campos: "id, pessoa(nome, id), codigoMatricula(numero, contrato)").collectEntries{
    [
      (it.id):[
        nome: getNomeSocial(it.pessoa.id)?:it.pessoa.nome, 
        matricula: it.codigoMatricula.numero + (it.codigoMatricula.contrato ? "/" + it.codigoMatricula.contrato : "")
      ]
    ]
  }
  
  criterioCat = "acidenteTrabalho.matricula.id in (${idMat.join(', ')})"
  
  if(pTipoCat){
    criterioCat += " and tipoCat in ('${pTipoCat.join("', '")}')"
  }
  
  mapCats = fonteCats.busca(criterio: criterioCat, campos: "acidenteTrabalho(id), codigo, dataEmissao, numeroCat, iniciativaCat, obito, dataObto").collectEntries{
    [
      (it.acidenteTrabalho.id):[
        codigo: it.codigo,
        dataEmissao: it.dataEmissao.format("dd/MM/yyyy"),
        numeroCat: it.numeroCat,
        iniciativaCat: it.iniciativaCat ? it.$iniciativaCat.get("descricao") : "",
        obito: it.obito ? "Sim" : "Não",
        dataObto: it.dataObto.ano != 1800 ? it.dataObto.format("dd/MM/yyyy") : "",
      ]
    ]
  }
}

dadosAcidenteTrabalho.each{ itemAcidenteTrabalho ->
  
  chave = itemAcidenteTrabalho.id
  
  if(pTipoCat && !mapCats[itemAcidenteTrabalho.id]){
    return
  }
  
  mapAcidentes[chave] = [
    codigoMatricula: mapMatriculas[itemAcidenteTrabalho.matricula.id].matricula,
    nomeMatricula: mapMatriculas[itemAcidenteTrabalho.matricula.id].nome,
    ocorrencia: itemAcidenteTrabalho.$ocorrencia.descricao,
    dataAcidente: itemAcidenteTrabalho.dataOcorrencia.format("dd/MM/yyyy hh:MM:ss"),
    horasTrabalhadasAntes: !itemAcidenteTrabalho.horasTrabalhadasAntesAcidente ? "00:00" : itemAcidenteTrabalho.horasTrabalhadasAntesAcidente.substring(0, 2) + ":" + itemAcidenteTrabalho.horasTrabalhadasAntesAcidente.substring(2), 
    tipoAcidente: itemAcidenteTrabalho.tipoAcidente.codigo ? (itemAcidenteTrabalho.tipoAcidente.codigo + " - " + itemAcidenteTrabalho.tipoAcidente.resumo) : "Não informado",
    agenteCausador: itemAcidenteTrabalho.agenteCausador.descricao ?: "Não informado",
    situacaoGeradora: itemAcidenteTrabalho.situacaoGeradora.descricao ?: "Não informado",
    tipoLocalAcidente: itemAcidenteTrabalho.$tipoLocalAcidente.descricao,
    atendimentosMedicos: [],
    obito: mapCats[itemAcidenteTrabalho.id]?.obito ?: "Não",
    cats: mapCats[itemAcidenteTrabalho.id] ? [mapCats[itemAcidenteTrabalho.id]] : [],
    
    estatisticasTipoOcorrencia: [],
    estatisticasTipoLocal: [],
    estatisticasQtdMensal: [],
  ]
  
  itemAcidenteTrabalho.atendimentosMedico.each{ atendimento ->
    
    dadosAtestado = getAtestado(atendimento.atestado.id)
    
    mapAcidentes[chave]['atendimentosMedicos'] << [
      dataHora: atendimento.dataHora.format("dd/MM/yyyy hh:MM:ss"),
      inicioAtestado: dadosAtestado.dataInicial,
      fimAtestado: dadosAtestado.dataFinal,
      lesao: atendimento.diagnostico.lesao.descricao,
      houveInternacao: atendimento.diagnostico.internacao ? "Sim" : "Não"
    ]
  }

  mapEstatisticasQtdMensal[itemAcidenteTrabalho.dataOcorrencia.mes]['qtd'] += 1
  mapEstatisticasQtdMensal[itemAcidenteTrabalho.dataOcorrencia.mes]['qtdFormat'] = mapEstatisticasQtdMensal[itemAcidenteTrabalho.dataOcorrencia.mes].qtd.toString()
  
  mapEstatisticasTipoOcorrencia[itemAcidenteTrabalho.ocorrencia]['qtd'] += 1
  mapEstatisticasTipoOcorrencia[itemAcidenteTrabalho.ocorrencia]['qtdFormat'] = mapEstatisticasTipoOcorrencia[itemAcidenteTrabalho.ocorrencia].qtd.toString()
  
  mapEstatisticasTipoLocal[itemAcidenteTrabalho.tipoLocalAcidente]['qtd'] += 1
  mapEstatisticasTipoLocal[itemAcidenteTrabalho.tipoLocalAcidente]['qtdFormat'] = mapEstatisticasTipoLocal[itemAcidenteTrabalho.tipoLocalAcidente].qtd.toString()
  
}

//Funções reservadas
def getAtestado(id){
  atestado = []
  dadosAtestados = fonteAtestados.busca(criterio: "id = $id",campos: "inicioAtestado, fimAtestado, retornoTrabalho").each{ itemAtestados ->
    atestado = [
      dataInicial: itemAtestados.inicioAtestado.format("dd/MM/yyyy"),
      dataFinal: itemAtestados.fimAtestado.format("dd/MM/yyyy")
    ]
  }
  
  return atestado
}

//imprimir mapAcidentes

imprimir mapEstatisticasTipoOcorrencia
imprimir mapEstatisticasQtdMensal
imprimir mapEstatisticasQtdMensal

mapAcidentes.each{ chave, valor ->
  
  valor.estatisticasTipoOcorrencia = mapEstatisticasTipoOcorrencia.values()
  valor.estatisticasQtdMensal = mapEstatisticasQtdMensal.values()
  valor.estatisticasTipoLocal = mapEstatisticasTipoLocal.values()
  
  imprimir valor.cats
  
  fonte.inserirLinha(valor)
}

retornar fonte;

def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}