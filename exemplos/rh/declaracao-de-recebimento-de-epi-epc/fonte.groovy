esquema = [
  id: Esquema.inteiro,
  idMatricula: Esquema.inteiro,
  nome: Esquema.caracter,
  numeroMatricula: Esquema.caracter,
  tipo: Esquema.caracter,
  descricao: Esquema.caracter,
  quantidade: Esquema.caracter,
  dataRecebimento: Esquema.caracter,
  dataValidade: Esquema.caracter,
  dataTroca: Esquema.caracter,
  realizouCurso: Esquema.caracter,
  observacao: Esquema.caracter,
  dataDevolucao: Esquema.caracter,
  certificadoAprovacao: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteEpi = Dados.rh.v1.controleEntregaEpi;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteControleEntregaEpi = Dados.rh.v1.controleEntregaEpi;


pData = parametros.pData.valor.format("yyyy-MM-dd")
pMatriculas = parametros.pMatriculas.selecionados
pSelecao = parametros.pSelecao.selecionados

criterioEpi = ""

criterioEpi = "dataEntrega = $pData"

if (pMatriculas) {
  criterioEpi += " and matricula.id in (${pMatriculas.join(', ')})"
}

selecao = ""
if (pSelecao) {
  selecao = "id in (${pSelecao.join(', ')})"
  imprimir "Seleção Acançada: " + selecao
}

imprimir "criterioEpi: " + criterioEpi

fonteEpi.busca(campos: "equipamentos(solicitacaoEquipamentoProtecao(certificadoAprovacao)), dataEntrega, realizouCurso, observacao, matricula(id)", criterio: criterioEpi, parametros: [selecaoAvancada: selecao]).each{ itemEpi ->
  //imprimir itemEpi
  
  matricula = fonteMatriculas.busca(criterio: "id = $itemEpi.matricula.id", campos: "pessoa(nome, id), codigoMatricula(numero)").collectEntries {[numero: it.codigoMatricula.numero, nome: it.pessoa.nome]}
  
  itemEpi.equipamentos.each{ equipamentoEPI ->
    imprimir equipamentoEPI
    
    registro = [
      certificadoAprovacao: equipamentoEPI.solicitacaoEquipamentoProtecao?.certificadoAprovacao ?: "Não Informado",
      //certificadoAprovacao: itemEpi.equipamentos?.solicitacaoEquipamentoProtecao?.certificadoAprovacao,
      id: itemEpi.id,
      idMatricula: itemEpi.matricula.id,
      nome: getNomeSocial(matricula.nome) ?: matricula.nome,
      numeroMatricula: matricula.numero,
      tipo: getTipo(equipamentoEPI.solicitacaoEquipamentoProtecao.equipamentoProtecao.tipo),
      descricao: equipamentoEPI.solicitacaoEquipamentoProtecao.equipamentoProtecao.descricao,
      quantidade: equipamentoEPI.quantidade,
      dataRecebimento: itemEpi.dataEntrega.format("dd/MM/yyyy"),
      dataValidade: equipamentoEPI.solicitacaoEquipamentoProtecao.dataValidade.format("dd/MM/yyyy"),
      dataTroca: equipamentoEPI.dataProximaTroca.format("dd/MM/yyyy"),
      realizouCurso: itemEpi.realizouCurso? "Sim" : "Não",
      observacao: itemEpi.observacao,
      dataDevolucao: equipamentoEPI.dataDevolucao.format("dd/MM/yyyy"),
    ]
    imprimir "71" + registro
    fonte.inserirLinha(registro)
  }
}

retornar fonte

def getTipo(pTipo) {
  switch(pTipo) {
    case "INDIVIDUAL":
    return "EPI";
    break;
    case "COLETIVO":
    return "EPC";
    break;
    case "OUTRO":
    return "Outros";
    break
    default:
      return ""
    break
  }
}
def getNomeSocial(nome){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "nome = '${nome}'", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}