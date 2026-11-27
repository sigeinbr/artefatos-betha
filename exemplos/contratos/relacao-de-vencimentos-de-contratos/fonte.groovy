p_entidades 	= parametros.p_entidades.selecionados.valor.join(", ");
p_antecedencia  = parametros.p_antecedencia.selecionado.valor;
dataAtual 		= Datas.hoje().format("yyyy-MM-dd");
listaResultado	= [];

se(p_antecedencia == "HOJE"  ) { dataLimite = Datas.hoje(); }
se(p_antecedencia == "SEMANA") { dataLimite = (Datas.hoje() + 7.dias);}
se(p_antecedencia == "MES"   ) { dataLimite = (Datas.hoje() + 1.mes);}

esquema = [
    idContratacao: Esquema.caracter,
    sequencial: Esquema.caracter,
    contratacao: Esquema.caracter,
    aditivo: Esquema.caracter,
    fornecedor: Esquema.caracter,
    dataFinalVigencia: Esquema.data
];

fonte = Dados.dinamico.v2.novo(esquema);

dadosContratacoes = Dados.contratos.v1
.contratacoes
.busca(criterio: "entidade.id in ($p_entidades) and dataFimVigencia >= $dataAtual and dataFimVigencia <= ${dataLimite.format("yyyy-MM-dd")}", 
       campos: "dataFimVigencia, numeroTermo, ano, sequencial, fornecedor(pessoa(cpfCnpj, nome))");

percorrer (dadosContratacoes) { c ->
  idContratacao = c.id;
  aditivo = "";
  
  aditivos = Dados.contratos.v1
  .contratacoes.aditivos
  .busca(criterio: "contratacao.id = $idContratacao and tipoAditivo.classificacao in ('PRAZO', 'PRAZO_ACRESCIMO')", 
         campos: "sequencial, dataFinalNova, tipoAditivo(classificacao)");
  
  dadosAditivo = aditivos.max {it.dataFinalNova} ? aditivos.max {it.dataFinalNova} : nulo;
  aditivo = dadosAditivo?.sequencial?:"";
  se(dadosAditivo && dadosAditivo.dataFinalNova > dataLimite) { continuar(); }
  
  listaResultado << [
    idContratacao: "" + idContratacao,
    sequencial: "" + c.sequencial,
    contratacao: "$c.numeroTermo/$c.ano" == "0/0" ? "Sem Termo" : "$c.numeroTermo/$c.ano",
    aditivo: "" + aditivo,
    fornecedor: c.fornecedor.pessoa.nome,
    dataFinalVigencia: dadosAditivo?.dataFinalNova ? dadosAditivo.dataFinalNova : c.dataFimVigencia
  ];
}

dadosAditivos = Dados.contratos.v1
.contratacoes.aditivos
.busca(criterio: "entidade.id in ($p_entidades) and dataFinalNova >= $dataAtual and dataFinalNova <= ${dataLimite.format("yyyy-MM-dd")}", 
       campos: "sequencial, dataFinalNova, contratacao(id, sequencial, numeroTermo, ano, fornecedor.pessoa.nome)");

percorrer(dadosAditivos){ a ->
  listaResultado << [
    idContratacao: "" + a.contratacao.id,
    sequencial: "" + a.contratacao.sequencial,
    contratacao: "$a.contratacao.numeroTermo/$a.contratacao.ano" == "0/0" ? "Sem Termo" : "$a.contratacao.numeroTermo/$a.contratacao.ano",
    aditivo: "" + a.sequencial,
    fornecedor: a.contratacao.fornecedor.pessoa.nome,
    dataFinalVigencia: a.dataFinalNova
  ];  
}

percorrer(listaResultado){
 fonte.inserirLinha(item);
}

retornar fonte;