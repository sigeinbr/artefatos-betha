
def getRecursos = { exercicio = "", tipoKey = "" ->

  def mapRecursos = [:];

  fonteRecursos = Dados.contabilidade.v1.recursos;
  camposRecursos = "id, numero, descricao, tipo, nivel, superavitFinanceiro, recursoSuperavitFinanceiro.numero, recursoSuperavitFinanceiroAutomatico, marcadores";
  filtroRecursos = (exercicio ? "configuracao.exercicios = $exercicio" : "configuracao.emUso = true")

  dadosRecursos = fonteRecursos.busca(campos: camposRecursos,
                                      criterio: filtroRecursos)

  for(recurso in dadosRecursos) {

    key = (tipoKey == "numero" ? recurso.numero : recurso.id );

    if(!mapRecursos[key]){
      mapRecursos[key] = [ numero: recurso.numero,
                           descricao: recurso.descricao,
                           numeroSF: recurso.recursoSuperavitFinanceiro.numero,
                           tipo: recurso.tipo,
                           nivel: recurso.nivel,
                           marcadores: recurso.marcadores,
                           superavitFinanceiro: recurso.superavitFinanceiro,
                           recursoSuperavitFinanceiroAutomatico: recurso.recursoSuperavitFinanceiroAutomatico ]
    }

  }

  return mapRecursos
}


def getRecursosSF = { exercicio = "" ->

  def mapRecursosSF = [:];

  fonteRecursos = Dados.contabilidade.v1.recursos;
  camposRecursos = "id, numero, descricao, tipo, marcadores, superavitFinanceiro, recursoSuperavitFinanceiro(id,numero,descricao,marcadores)"
  camposRecursos += ", configuracao(id,emUso)"
  filtroRecursos = (exercicio ? "configuracao.exercicios = $exercicio" : "configuracao.emUso = true")

  dadosRecursos = fonteRecursos.busca(campos: camposRecursos,
                                      criterio: filtroRecursos)

  for(itRec in dadosRecursos) {

    if(itRec.recursoSuperavitFinanceiro.id > 0) {
      if(!mapRecursosSF[itRec.recursoSuperavitFinanceiro.id]) {
        mapRecursosSF[itRec.recursoSuperavitFinanceiro.id] = [ numero: itRec.numero,
                                                               descricao: itRec.descricao,
                                                               tipo: itRec.tipo,
                                                               nivel: itRec.nivel,
                                                               marcadores: itRec.marcadores,
                                                               numeroSF: itRec.recursoSuperavitFinanceiro.numero,
                                                               descricaoSF: itRec.recursoSuperavitFinanceiro.descricao,
                                                               tipoSF: itRec.recursoSuperavitFinanceiro.tipo,
                                                               nivelSF: itRec.recursoSuperavitFinanceiro.nivel,
                                                               marcadoresSF: itRec.recursoSuperavitFinanceiro.marcadores ]
      }
    }

  }

  return mapRecursosSF
}


def getContasBancarias = { entidade = "", idContaEntidade = "" ->

  def mapContasBancarias = [:];

  fonteContasBancarias = Dados.contabilidade.v1.contasBancariasEntidades;
  camposContasBancarias = "id, descricao, conta(id,numero,digito), conta.banco(id,nome,numeroBanco), conta.agencia(id,nome,numeroAgencia,digitoAgencia)";
  filtroContasBancarias = "entidade.id = $entidade"

  if(idContaEntidade) {
    filtroContasBancarias += " and id in ($idContaEntidade)"
  }

  dadosContasBancariasEntidades = fonteContasBancarias.busca(campos: camposContasBancarias,
                                                             criterio: filtroContasBancarias)

  for(ctbe in dadosContasBancariasEntidades) {

    if(!mapContasBancarias[ctbe.id]){
      mapContasBancarias[ctbe.id] = [ descricao: ctbe.descricao,
                                      idConta: ctbe.conta.id,
                                      numeroConta: ctbe.conta.numero,
                                      digitoConta: ctbe.conta.digito,
                                      idBanco: ctbe.conta.banco.id,
                                      nomeBanco: ctbe.conta.banco.nome,
                                      numeroBanco: ctbe.conta.banco.numeroBanco,
                                      idAgencia: ctbe.conta.agencia.id,
                                      nomeAgencia: ctbe.conta.agencia.nome,
                                      numeroAgencia: ctbe.conta.agencia.numeroAgencia,
                                      digitoAgencia: ctbe.conta.agencia.digitoAgencia ]
    }

  }

  return mapContasBancarias
}


def getNaturezasReceita = { exercicio = "" ->

  def mapNaturezasReceita = [:];

  fonteNaturezasReceita = Dados.contabilidade.v1.naturezasReceitas;
  camposNaturezasReceita = "id, numero, descricao, tipo, nivel, marcadores";
  filtroNaturezasReceita = (exercicio ? "configuracao.exercicios = $exercicio" : "configuracao.id is not null")

  dadosNaturezasReceita = fonteNaturezasReceita.busca(campos: camposNaturezasReceita,
                                                      criterio: filtroNaturezasReceita)

  for(receita in dadosNaturezasReceita) {

    if(!mapNaturezasReceita[receita.id]){
      mapNaturezasReceita[receita.id] = [ numero: receita.numero,
                                          descricao: receita.descricao,
                                          nivel: receita.nivel,
                                          tipo: receita.tipo,
                                          marcadores: receita.marcadores ]
    }

  }

  return mapNaturezasReceita
}


def getNaturezasDespesa = { exercicio = "" ->

  def mapNaturezasDespesa = [:];

  fonteNaturezasDespesa = Dados.contabilidade.v1.naturezasDespesas;
  camposNaturezasDespesa = "id, numero, descricao, tipo, nivel, marcadores";
  filtroNaturezasDespesa = (exercicio ? "configuracao.exercicios = $exercicio" : "configuracao.id is not null");

  dadosNaturezasDespesa = fonteNaturezasDespesa.busca(campos: camposNaturezasDespesa,
                                                      criterio: filtroNaturezasDespesa)

  for(despesa in dadosNaturezasDespesa) {

    if(!mapNaturezasDespesa[despesa.id]){
      mapNaturezasDespesa[despesa.id] = [ numero: despesa.numero,
                                          descricao: despesa.descricao,
                                          nivel: despesa.nivel,
                                          tipo: despesa.tipo,
                                          marcadores: despesa.marcadores ]
    }

  }

  return mapNaturezasDespesa
}


def getNaturezasDespesaNiveis = { exercicio ->

  def mapNaturezasDespesa = [:];

  fonteNaturezasDespesas = Dados.contabilidade.v1.naturezasDespesas;
  camposNaturezasDespesas = "id,numero,tipo,nivel,descricao,"
  camposNaturezasDespesas += "naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao),"
  camposNaturezasDespesas += "naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai(id,numero,tipo,nivel,descricao)"

  filtroNaturezasDespesas = "configuracao.exercicios = $exercicio"

  dadosNaturezasDespesas = fonteNaturezasDespesas.busca(campos: camposNaturezasDespesas,
                                                        criterio: filtroNaturezasDespesas)

  for(natureza in dadosNaturezasDespesas) {

    naturezaNivel1 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel2 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel3 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel4 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel5 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel6 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel7 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel8 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel9 = [ tipo: "", numero: "", descricao: "" ]
    naturezaNivel10 = [ tipo: "", numero: "", descricao: "" ]

    switch(natureza.nivel){
      case 1:
        naturezaNivel1 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]
      break;
      case 2:
        naturezaNivel2 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }
      break;
      case 3:
        naturezaNivel3 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 4:
        naturezaNivel4 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 5:
        naturezaNivel5 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 6:
        naturezaNivel6 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 7:
        naturezaNivel7 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 8:
        naturezaNivel8 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 7){
          naturezaNivel7 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      
        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 9:
        naturezaNivel9 = [ tipo: natureza.tipo,
                           numero: natureza.numero,
                           descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 8){
          naturezaNivel8 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 7){
          naturezaNivel7 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 7){
          naturezaNivel7 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
      case 10:
        naturezaNivel10 = [ tipo: natureza.tipo,
                            numero: natureza.numero,
                            descricao: natureza.descricao ]

        if(natureza.naturezaDespesaPai.nivel == 9){
          naturezaNivel9 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 8){
          naturezaNivel8 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 7){
          naturezaNivel7 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 8){
          naturezaNivel8 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 7){
          naturezaNivel7 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 7){
          naturezaNivel7 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 6){
          naturezaNivel6 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 5){
          naturezaNivel5 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 4){
          naturezaNivel4 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 3){
          naturezaNivel3 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 2){
          naturezaNivel2 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }else if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }

        if(natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.nivel == 1){
          naturezaNivel1 = [ tipo: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.tipo,
                             numero: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.numero,
                             descricao: natureza.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.naturezaDespesaPai.descricao ]
        }
      break;
    }

    mapNaturezasDespesa[natureza.id] = [ nivel: natureza.nivel,
                                         numero: natureza.numero,
                                         descricao: natureza.descricao,
                                         naturezaNivel1: naturezaNivel1,
                                         naturezaNivel2: naturezaNivel2,
                                         naturezaNivel3: naturezaNivel3,
                                         naturezaNivel4: naturezaNivel4,
                                         naturezaNivel5: naturezaNivel5,
                                         naturezaNivel6: naturezaNivel6,
                                         naturezaNivel7: naturezaNivel7,
                                         naturezaNivel8: naturezaNivel8,
                                         naturezaNivel9: naturezaNivel9,
                                         naturezaNivel10: naturezaNivel10 ];

  }

  return mapNaturezasDespesa
}


def getFuncao = { exercicio ->

  def mapFuncao = [:];

  fonteFuncao = Dados.contabilidade.v1.funcao;
  camposFuncao = "id, numero, descricao";
  filtroFuncao = "configuracao.exercicios = $exercicio"

  dadosFuncao = fonteFuncao.busca(campos: camposFuncao,
                                  criterio: filtroFuncao)

  for(funcao in dadosFuncao) {

    if(!mapFuncao[funcao.id]){
      mapFuncao[funcao.id] = [ numero: funcao.numero,
                               descricao: funcao.descricao ]
    }

  }

  return mapFuncao
}


def getSubFuncao = { exercicio ->

  def mapSubFuncao = [:];

  fonteSubFuncao = Dados.contabilidade.v1.subfuncao;
  camposSubFuncao = "id, numero, descricao";
  filtroSubFuncao = "configuracao.exercicios = $exercicio"

  dadosSubFuncao = fonteSubFuncao.busca(campos: camposSubFuncao,
                                        criterio: filtroSubFuncao)

  for(subFuncao in dadosSubFuncao) {

    if(!mapSubFuncao[subFuncao.id]){
      mapSubFuncao[subFuncao.id] = [ numero: subFuncao.numero,
                                     descricao: subFuncao.descricao ]
    }

  }

  return mapSubFuncao
}


def getDespesas = { exercicio = "" ->

  def mapDespesas = [:];

  fonteDespesa = Dados.contabilidade.v1.despesaOrcamentaria;
  camposDespesa = "id, numero, tipo, situacao, marcadores, entidade(id,nome), loa.exercicio.ano, ";
  camposDespesa += "natureza(id,numero,descricao), funcao(id,numero,descricao), subfuncao(id,numero,descricao), acao(id,tipo,numero,descricao), programa(id,numero,descricao), ";
  camposDespesa += "organograma(id,numero,descricao), organograma.tipoAdministracao.tipo, organograma.organogramaPai(id,numero,descricao), ";
  camposDespesa += "loa(id,situacao), loa.ldo(id,situacao), loa.ppa(id,situacao), loa.ppa.quadrienio(inicio,fim)";

  filtroDespesa = "situacao not in ('EM_EXCLUSAO','EXCLUIDA')";

  if(exercicio){
    filtroDespesa += " and parametroOrcamentario.exercicio.ano = $exercicio"
  }

  dadosDespesas = fonteDespesa.busca(campos: camposDespesa,
                                     criterio: filtroDespesa)

  for(despesa in dadosDespesas) {

    if(!mapDespesas[despesa.id]){
      mapDespesas[despesa.id] = [ numero: despesa.numero,
                                  tipo: despesa.tipo,
                                  situacao: despesa.situacao,
                                  exercicio: despesa.loa.exercicio.ano,
                                  marcadores: despesa.marcadores,
                                  idEntidade: despesa.entidade.id,
                                  nomeEntidade: despesa.entidade.nome,
                                  idNatureza: despesa.natureza.id,
                                  numeroNatureza: despesa.natureza.numero,
                                  descricaoNatureza: despesa.natureza.descricao,
                                  idFuncao: despesa.funcao.id,
                                  numeroFuncao: despesa.funcao.numero,
                                  descricaoFuncao: despesa.funcao.descricao,
                                  idSubfuncao: despesa.subfuncao.id,
                                  numeroSubfuncao: despesa.subfuncao.numero,
                                  descricaoSubfuncao: despesa.subfuncao.descricao,
                                  idAcao: despesa.acao.id,
                                  tipoAcao: despesa.acao.tipo,
                                  numeroAcao: despesa.acao.numero,
                                  descricaoAcao: despesa.acao.descricao,
                                  idPrograma: despesa.programa.id,
                                  numeroPrograma: despesa.programa.numero,
                                  descricaoPrograma: despesa.programa.descricao,
                                  organogramaId: despesa.organograma.id,
                                  organogramaNumero: despesa.organograma.numero,
                                  organogramaDescricao: despesa.organograma.descricao,
                                  organogramaTipoAdministracao: despesa.organograma.tipoAdministracao.tipo,
                                  organogramaPaiId: despesa.organograma.organogramaPai.id,
                                  organogramaPaiNumero: despesa.organograma.organogramaPai.numero,
                                  organogramaPaiDescricao: despesa.organograma.organogramaPai.descricao,
                                  idLoa: despesa.loa.id,
                                  situacaoLoa: despesa.loa.situacao,
                                  idLdo: despesa.loa.ldo.id,
                                  situacaoLdo: despesa.loa.ldo.situacao,
                                  idPpa: despesa.loa.ppa.id,
                                  situacaoPpa: despesa.loa.ppa.situacao,
                                  inicioPpaQuadrienio: despesa.loa.ppa.quadrienio.inicio,
                                  fimPpaQuadrienio: despesa.loa.ppa.quadrienio.fim ]

    }

  }

  return mapDespesas
}


def getRecursosNiveis = { exercicio ->

  def mapNiveisRecursos = [:];

  fonteNiveisRecursos = Dados.contabilidade.v1.niveisRecursos;
  camposNiveisRecursos = "id, nivel, descricao, digitos, separador, "
  camposNiveisRecursos += "configuracao(id,descricao,nivelMinimo,emUso)"

  filtroNiveisRecursos = "configuracao.ano = ${exercicio}"

  dadosNiveisRecursos = fonteNiveisRecursos.busca(campos: camposNiveisRecursos,
                                                  criterio: filtroNiveisRecursos,
                                                  ordenacao: "nivel asc")

  for(itNR in dadosNiveisRecursos) {

    digitosNivelAnterior = (mapNiveisRecursos[itNR.nivel -1]?.digitosAteNivel?:0);

    mapNiveisRecursos[itNR.nivel] = [ nivel: itNR.nivel,
                                      digitos: itNR.digitos,
                                      digitosAteNivel: (digitosNivelAnterior + itNR.digitos),
                                      descricao: itNR.descricao ]

  }

  return mapNiveisRecursos
}


Scripts.exportar(
  getRecursos: getRecursos,
  getRecursosSF: getRecursosSF,
  getContasBancarias: getContasBancarias,
  getNaturezasReceita: getNaturezasReceita,
  getNaturezasDespesa: getNaturezasDespesa,
  getNaturezasDespesaNiveis: getNaturezasDespesaNiveis,
  getFuncao: getFuncao,
  getSubFuncao: getSubFuncao,
  getDespesas: getDespesas,
  getRecursosNiveis: getRecursosNiveis
)
