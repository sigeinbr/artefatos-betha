dadosSIGFIS = importar "util_sigfis_dados_2026"

//esquema
esquema = [
  Entidade: Esquema.caracter,
  CodigoUnidadeGestora: Esquema.caracter,
  Competencia: Esquema.caracter,
  DataAlteracao: Esquema.caracter,
  CodigoItemReceita: Esquema.caracter,
  TipoAtualizacao: Esquema.caracter,
  Valor: Esquema.numero,
  Lei: Esquema.caracter,
  Decreto: Esquema.caracter,
  FonteRecursos: Esquema.caracter,
  Deducao: Esquema.caracter,
  Concomitante: Esquema.caracter,
  listaCodigoItemReceita: Esquema.lista(
    Esquema.objeto([
      CodigoItemReceita: Esquema.caracter,
      ValorTotal: Esquema.numero
    ])
  ),
  listaTipoAtualizacao: Esquema.lista(
    Esquema.objeto([
      TipoAtualizacao: Esquema.caracter,
      ValorTotal: Esquema.numero
    ])
  )
]

fonte = Dados.dinamico.v2.novo(esquema)

//parametros
p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.selecionado?.valor?:nulo
p_mes = parametros.p_mes.selecionado.valor.toInteger()

lista_entidade = []
mapaCodigoItemReceita = [:]
mapaTipoAtualizacao = [:]

se(p_entidade?:false){
  fonteEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id, nome", criterio:"id = $p_entidade")
  lista_entidade = fonteEntidades.collect{it}
}senao{
  fonteEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id, nome")
  lista_entidade = fonteEntidades.collect{it}
}

//busca dados
percorrer(lista_entidade){ent ->
  dados = dadosSIGFIS.getRemessaAlteracaoOrcamentariaReceita(p_exercicio, ent.id, p_mes, 0)
  
  dados.each{ k,iraor ->
    TipoAtualizacao = iraor.TipoAtualizacao
    
    se (TipoAtualizacao == "2"){
      iraor.Valor = iraor.Valor * -1
    }
    
    switch(TipoAtualizacao){
      case "1" : TipoAtualizacao = "1 - Acréscimo"; break;
      case "2" : TipoAtualizacao = "2 - Redução"; break;
    }
    
    se(mapaCodigoItemReceita[iraor.CodigoItemReceita]?:false){
      mapaCodigoItemReceita[iraor.CodigoItemReceita].ValorTotal += iraor.Valor
    }senao{
      mapaCodigoItemReceita[iraor.CodigoItemReceita] = [
        CodigoItemReceita: iraor.CodigoItemReceita,
        ValorTotal: iraor.Valor
      ]
    }
    
    se(mapaTipoAtualizacao[TipoAtualizacao]?:false){  
      mapaTipoAtualizacao[TipoAtualizacao].ValorTotal += iraor.Valor
    }senao{
      mapaTipoAtualizacao[TipoAtualizacao] = [
        TipoAtualizacao: TipoAtualizacao,
        ValorTotal: iraor.Valor
      ]
    }
    
    imprimir TipoAtualizacao
    
    
    fonte.inserirLinha(
      Entidade: ent.nome,
      CodigoUnidadeGestora: iraor.CodigoUnidadeGestora,
      Competencia: Date.parse("yyyyMM", iraor.Competencia).format("MM/yyyy"),
      DataAlteracao: Date.parse("yyyy-MM-dd", iraor.DataAlteracao).format("dd/MM/yyyy"),
      CodigoItemReceita: iraor.CodigoItemReceita,
      TipoAtualizacao: TipoAtualizacao,
      Valor: iraor.Valor,
      Lei: iraor.Lei,
      Decreto: iraor.Decreto,
      FonteRecursos: iraor.FonteRecursos,
      Deducao: iraor.Deducao,
      Concomitante: iraor.Concomitante ? "Sim" : "Não"
    )
  }
}

fonte.inserirLinha(
  Entidade: "zzzzz",
  CodigoUnidadeGestora: 0,
  Competencia: "",
  DataAlteracao: "",
  CodigoItemReceita: "",
  TipoAtualizacao: "",
  Valor: 0,
  Lei: "",
  Decreto: "",
  FonteRecursos: "",
  Deducao: "",
  Concomitante: "",
  listaCodigoItemReceita: mapaCodigoItemReceita.collect{it.value},
  listaTipoAtualizacao: mapaTipoAtualizacao.collect{it.value}
)

retornar fonte