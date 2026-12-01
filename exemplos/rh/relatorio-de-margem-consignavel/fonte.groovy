esquema = [
  numeroMatricula: Esquema.caracter,
  nomePessoa:  Esquema.caracter,
  competenciaCalculo:  Esquema.caracter,
  dataMargem:  Esquema.caracter,
  valorMargem:  Esquema.numero,
  dataValidade:  Esquema.caracter,
  configuracaoMargemConsignavel:  Esquema.caracter,
  eventos:  Esquema.lista(Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter,
    tipo: Esquema.caracter,
    valor: Esquema.numero
  ]))
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteMargemConsignavel = Dados.rh.v1.margemConsignavel;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

//Parâmetros
pCompetencia = parametros.pCompetencia?.valor?:nulo
pMatriculas = parametros.pMatriculas?.selecionados?.valor?:nulo
pSelecaoAvancada = parametros.pSelecaoAvancada?.selecionados?.valor?:nulo

//Critérios
criterioMargemConsignavel = ""
criterioMatriculas = ""
criterioMargemConsignavelAux = ""

//Campos
camposMargemConsignavel = "competenciaMargem, dataMargem, dataValidade, valorMargem, id, eventos(evento(tipo, descricao, codigo, id), id, valor), matricula(id, codigoMatriculaFormatado, tipo), configuracaoMargemConsignavel(id, descricao, percentual)"

//Variáveis
mapMatriculas = [:]
listaEventos = []

if(pCompetencia){
  criterioMargemConsignavel += "competenciaMargem = '$pCompetencia'"
}

if(pMatriculas){
  criterioMatriculas += "id in (${pMatriculas.join(',')})"
}

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

listaIdsMatriculas = fonteMatriculas.busca(criterio: criterioMatriculas, campos: "id, pessoa(nome, id)", parametros: param).collect{ it.id }

dadosMatriculas = fonteMatriculas.busca(criterio: criterioMatriculas, campos: "id, pessoa(nome)", parametros: param)

for(itemMatriculas in dadosMatriculas){
  chave = itemMatriculas.id
  
  mapMatriculas[chave] = [itemMatriculas.pessoa.nome]
}

if(criterioMargemConsignavel != ""){
  criterioMargemConsignavel += " and "
}
for(itemLista in listaIdsMatriculas.collate(100)){
  
  criterioMargemConsignavelAux = criterioMargemConsignavel
  
  criterioMargemConsignavelAux += " matricula.id in (${itemLista.join(',')})"
  
  dadosMargemConsignavel = fonteMargemConsignavel.busca(campos: camposMargemConsignavel, criterio: criterioMargemConsignavelAux) 
  
  for(itemMargemConsignavel in dadosMargemConsignavel){
    
    mes = itemMargemConsignavel.competenciaMargem.toString().split("-")[1]
    ano = itemMargemConsignavel.competenciaMargem.toString().split("-")[0]    
    competencia = mes+"/"+ano
         
    for(itemEventos in itemMargemConsignavel.eventos){
      listaEventos << [
        codigo: itemEventos.evento.codigo,
        descricao: itemEventos.evento.descricao,
        tipo: itemEventos.evento.tipo,
        valor: itemEventos.valor
      ]
    }
    
    linha = [
      numeroMatricula: itemMargemConsignavel.matricula.codigoMatriculaFormatado,
      nomePessoa: getNomeSocial(mapMatriculas[itemMargemConsignavel.matricula.id][0]) ?: mapMatriculas[itemMargemConsignavel.matricula.id][0],
      competenciaCalculo: competencia,
      dataMargem: itemMargemConsignavel.dataMargem.format("dd/MM/yyyy"),
      valorMargem: itemMargemConsignavel.valorMargem,
      dataValidade: itemMargemConsignavel.dataValidade.format("dd/MM/yyyy"),
      configuracaoMargemConsignavel: itemMargemConsignavel.configuracaoMargemConsignavel.descricao,
      eventos: listaEventos,
    ]
    imprimir linha
    fonte.inserirLinha(linha)
  } 
}      

retornar fonte

def getNomeSocial(nomePessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "nome = '${nomePessoa}'", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}