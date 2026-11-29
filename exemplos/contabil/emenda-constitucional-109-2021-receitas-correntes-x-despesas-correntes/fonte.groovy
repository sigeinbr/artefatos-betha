utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  descMes1: Esquema.caracter,
  descMes2: Esquema.caracter,
  descMes3: Esquema.caracter,
  descMes4: Esquema.caracter,
  descMes5: Esquema.caracter,
  descMes6: Esquema.caracter,
  descMes7: Esquema.caracter,
  descMes8: Esquema.caracter,
  descMes9: Esquema.caracter,
  descMes10: Esquema.caracter,
  descMes11: Esquema.caracter,
  descMes12: Esquema.caracter,
  descMes13: Esquema.caracter,
  especificacao: Esquema.caracter,
  nivel: Esquema.caracter,
  tipo: Esquema.caracter,
  valorMes1: Esquema.numero,
  valorMes2: Esquema.numero,
  valorMes3: Esquema.numero,
  valorMes4: Esquema.numero,
  valorMes5: Esquema.numero,
  valorMes6: Esquema.numero,
  valorMes7: Esquema.numero,
  valorMes8: Esquema.numero,
  valorMes9: Esquema.numero,
  valorMes10: Esquema.numero,
  valorMes11: Esquema.numero,
  valorMes12: Esquema.numero,
  valorMes13: Esquema.numero,
  total: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter])
]

fonte = Dados.dinamico.v2.novo(esquema);

exercicio = parametros.p_exercicio?.valor?:nulo;
consolidado = parametros.p_consolidado?.selecionado?.valor?:nulo;
entidades = parametros.p_entidades?.selecionados?.valor?:[];
mes = parametros.p_mes?.selecionado?.valor?:nulo;
detalharMes = parametros.p_detalharMes?.selecionado?.valor?:"S";
nivel = parametros.p_nivel?.selecionado?.valor?:1;
categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:"TODOS";
assinatura = parametros.p_assinatura?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

se(consolidado == "S"){
  fonteEntidades = Dados.suite.licenciamento.v1.entidades;
  percorrer(fonteEntidades.busca(campos:"id",criterio: "id > 0")){ e ->
    entidades << e.id
  }
}

componente = importar "componente.emenda.constitucional";
dados = componente.getDados(exercicio: exercicio, entidades: entidades, mes: mes, nivel: nivel, categoriaRecurso: categoriaRecurso)

// ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

dados.each { a, b ->
  for(it in b.listaDados){
    fonte.inserirLinha([
      especificacao: it.especificacao,
      nivel: it.nivel,
      tipo: it.tipo,
      valorMes1: it.valorMes1,
      valorMes2: it.valorMes2,
      valorMes3: it.valorMes3,
      valorMes4: it.valorMes4,
      valorMes5: it.valorMes5,
      valorMes6: it.valorMes6,
      valorMes7: it.valorMes7,
      valorMes8: it.valorMes8,
      valorMes9: it.valorMes9,
      valorMes10: it.valorMes10,
      valorMes11: it.valorMes11,
      valorMes12: it.valorMes12,
      valorMes13: it.valorMes13,
      total: it.total,
      descMes1: b.descMes1,
      descMes2: b.descMes2,
      descMes3: b.descMes3,
      descMes4: b.descMes4,
      descMes5: b.descMes5,
      descMes6: b.descMes6,
      descMes7: b.descMes7,
      descMes8: b.descMes8,
      descMes9: b.descMes9,
      descMes10: b.descMes10,
      descMes11: b.descMes11,
      descMes12: b.descMes12,
      descMes13: b.descMes13,
      siaficIdentificacao: siaficIdentificacao,
      listaAssinaturas: listaAssinaturas
    ]);
  }
}

retornar fonte