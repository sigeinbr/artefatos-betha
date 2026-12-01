UtilParam = importar("utilitario_parametro")

esquema = [
  planejamento: Esquema.caracter,
  periodoPlanejamento: Esquema.caracter,
  cargaHoraria: Esquema.caracter,
  local: Esquema.caracter,
  quantidadeVagas: Esquema.numero,
  totalVagasDisponiveis: Esquema.numero,
  dataEncerramento: Esquema.caracter,
  observacao: Esquema.caracter,
  curso: Esquema.caracter, 
  responsavel: Esquema.caracter,
  cronogramas: Esquema.lista(Esquema.objeto([
    instrutor: Esquema.caracter,
    data: Esquema.caracter,
    horaInicial: Esquema.caracter, 
    horaFinal: Esquema.caracter,  
    conteudo: Esquema.caracter
  ])),
  participantes: Esquema.lista(Esquema.objeto([
    frequencia: Esquema.caracter,
    nota: Esquema.numero,
    certificado: Esquema.caracter,
    observacao: Esquema.caracter,
    nome: Esquema.caracter
  ])),
  cargos: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

fonteCurso = Dados.rh.v1.curso;
fontePlanejamentoCurso = Dados.rh.v1.planejamentoCurso;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteCargos = Dados.rh.v1.cargos;


// Parâmetros //
pPlanejamentoCurso = parametros.pPlanejamentoCurso.selecionados
pCurso = parametros.pCurso.selecionados
pCompetencia = parametros.pCompetencia?.valor
pCargosAssociados = parametros.pCargosAssociados.selecionado?.valor

// Filtros //
filtroPlanejamentoCurso = "id > 0"

if(pCurso){
  filtroPlanejamentoCurso += " and curso.id in (${pCurso.join(',')})"
}

if(pPlanejamentoCurso){
  filtroPlanejamentoCurso += " and id in (${pPlanejamentoCurso.join(',')})"
}

if(pCompetencia){
  fimCompetencia = UtilParam.retornaInicioFimMes(pCompetencia).fim
  inicioCompetencia = UtilParam.retornaInicioFimMes(pCompetencia).inicio
  filtroPlanejamentoCurso += " and (dataFinal >= ${inicioCompetencia.formatar('yyyy-MM-dd')} and dataInicial <= ${fimCompetencia.formatar('yyyy-MM-dd')})"
}

mapaCargos = [:]
mapaPlanejamento = [:]

// Buscar cargos associados //
if (pCargosAssociados == 'SIM') {
  fonteCargos.busca(campos: "cursos(id, tipoCurso, descricao), id, descricao").each { itemCargo ->
    if (itemCargo.cursos) {
      chave = itemCargo.cursos.id
      if (!mapaCargos[chave]) {
        mapaCargos[chave] = [
          [descricao: itemCargo.descricao]
        ]
      } else {
        mapaCargos[chave] << [
          descricao: itemCargo.descricao
        ]
      }
    }
  }
}



dadosPlanejamentoCurso = fontePlanejamentoCurso.busca(criterio: filtroPlanejamentoCurso,campos: "curso(instituicaoEnsino(id, cnpj, razaoSocial, nomeFantasia, tipo, numeroAns), id, descricao, cursoInterno, frequenciaMinima), responsavel(id, tipo), id, descricao, dataInicial, dataFinal, local, cargaHoraria, quantidadeVagas, gerarCertificado, dataEncerramento, observacao, totalVagasDisponiveis, ultimasVagas, situacao, participantes(matricula(id, tipo), pessoaFisica(id, nome, dataNascimento, cpf, sexo), id, frequencia, nota, certificado, observacao), cronogramas(instrutor(id, nome, dataNascimento, cpf, sexo), id, data, horaInicial, horaFinal, conteudo)")

percorrer (dadosPlanejamentoCurso) { itemPlanejamentoCurso ->
  
  // Cronogramas  
  listaCronogramas = []
  itemPlanejamentoCurso.cronogramas.each { cronogramas -> 
    listaCronogramas << [
      instrutor: cronogramas.instrutor.nome,
      data: cronogramas.data.formatar('dd/MM/yyyy'),
      horaInicial: "${cronogramas.horaInicial}",
      horaFinal: "${cronogramas.horaFinal}",
      conteudo: cronogramas.conteudo ?: "Não informado"
    ]
  }
  
  // Participantes
  listaParticipantes = []
  itemPlanejamentoCurso.participantes.each{ participantes ->
    listaParticipantes << [
      frequencia: participantes.frequencia ?: "Não informado",
      nota:participantes.nota ?: 0,
      certificado: participantes.certificado,
      observacao: participantes.observacao ?: "Não informado",
      nome: participantes.pessoaFisica.nome
    ]
  }
  
  // Cargos
  listaCargos = []
  chave = [itemPlanejamentoCurso.curso.id] // Transformar em lista
  listaCargos = (mapaCargos[chave] ?: []).unique { it.descricao }
  
  
  
  chave = [
    idPlanejamento: itemPlanejamentoCurso.id,
    idCurso: itemPlanejamentoCurso.curso.id
  ]
  
  if(!mapaPlanejamento[chave]){
    mapaPlanejamento[chave] = [
      planejamento: itemPlanejamentoCurso.descricao,
      periodoPlanejamento: "${itemPlanejamentoCurso.dataInicial.formatar('dd/MM/yyyy')} - ${itemPlanejamentoCurso.dataFinal.formatar('dd/MM/yyyy')}",
      cargaHoraria: itemPlanejamentoCurso.cargaHoraria ?: "0",
      local: itemPlanejamentoCurso.local ?: "Não informado",
      quantidadeVagas: itemPlanejamentoCurso.quantidadeVagas ?: 0, 
      totalVagasDisponiveis: itemPlanejamentoCurso.totalVagasDisponiveis ?: 0,
      dataEncerramento: itemPlanejamentoCurso.dataEncerramento.formatar('dd/MM/yyyy'),
      observacao: itemPlanejamentoCurso.observacao ?: nulo,
      curso: itemPlanejamentoCurso.curso.descricao ?: "Não informado",
      responsavel: buscarResponsavel(itemPlanejamentoCurso.responsavel.id) ?: "Não informado", 
      cronogramas: listaCronogramas,
      participantes: listaParticipantes,
      cargos: listaCargos 
    ]
  }
}

mapaPlanejamento.each { k, v ->
  imprimir v
  fonte.inserirLinha(v)
  
}

retornar fonte



// FUNÇÕES //
def buscarResponsavel(idMatricula){
  
  nomePessoa = fonteMatriculas.busca(criterio: "id = ${idMatricula}",campos: "pessoa(nome)").collect { it -> it.pessoa.nome }.join(',') ?: "Não informado"
  
  retornar nomePessoa
}






