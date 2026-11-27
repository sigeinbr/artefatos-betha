esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  tipoInstrumento: Esquema.caracter,
  numeroAno: Esquema.caracter,
  sequencial: Esquema.caracter,
  fornecedor: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  dataFinalNova: Esquema.caracter,
  valorAditivo: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataIni = parametros.dataIni.valor.formatar('yyyy-MM-dd');
dataFim = parametros.dataFim.valor.formatar('yyyy-MM-dd');
entidade = parametros.entidade.selecionados.valor?:nulo;
fornecedor = parametros.fornecedor.selecionados.valor?:nulo;
tipoInstrumento = parametros.tipoInstrumento.selecionados.valor?:nulo;
contratacoes = parametros.contratacoes.selecionados.valor?:nulo;
se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
}
se(fornecedor){
  fornecedor = ("" + fornecedor).expressao(~/[\[\]]/).substituirPor("");
}
se(tipoInstrumento){
  tipoInstrumento = ("" + tipoInstrumento).expressao(~/[\[\]]/).substituirPor("");
}
se(contratacoes){
  contratacoes = ("" + contratacoes).expressao(~/[\[\]]/).substituirPor("");
}

//Variáveis
idsContratos = "0";

//Busca das contratações para filtro(dataAssinatura e tipoInstrumento.id)
criterioContratos = "1=1";
se(entidade){
  criterioContratos += " and entidade.id in ($entidade)";
}
se(fornecedor){
  criterioContratos += " and fornecedor.id in ($fornecedor)"
}
se(tipoInstrumento){
  criterioContratos += " and tipoInstrumento.id in ($tipoInstrumento)"
}
se(contratacoes){
  criterioContratos += " and sequencial in ($contratacoes)"
}

fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(criterio: criterioContratos, campos: "id")

percorrer (dadosContratacoes) { cnt ->
  idsContratos += ", $cnt.id";
}

//Busca dos aditivos
criterioContratos = "";
camposAditivos = "sequencial, entidade(id, nome), contratacao(tipoInstrumento.descricao, sequencial, ano, dataAssinatura, fornecedor(pessoa(cpfCnpj, nome))), dataAditivo, dataFinalNova, valorAditivo";
fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
dadosAditivos = fonteAditivos.busca(criterio: "contratacao.id in ($idsContratos) and dataAditivo >= $dataIni and dataAditivo <= $dataFim",
                                    campos: camposAditivos, ordenacao: "contratacao.ano, contratacao.sequencial, sequencial");
percorrer (dadosAditivos) { adt ->
  dataFinalNova = adt.dataFinalNova.formatar("dd/MM/yyyy")=="01/01/1800"?nulo:adt.dataFinalNova.formatar("dd/MM/yyyy")
  numeroAno = adt.contratacao.sequencial+"/";
  numeroAno += adt.contratacao?.ano?:adt.contratacao.dataAssinatura.ano;
  fonte.inserirLinha([
    entidadeId: adt.entidade.id,
    entidadeNome: adt.entidade.nome,
    tipoInstrumento: adt.contratacao.tipoInstrumento.descricao,
    sequencial: adt.sequencial,
    numeroAno: numeroAno,
    fornecedor: adt.contratacao.fornecedor.pessoa.cpfCnpj+" "+ adt.contratacao.fornecedor.pessoa.nome,
    dataAssinatura: adt.dataAditivo.formatar("dd/MM/yyyy"),
    dataFinalNova: dataFinalNova,
    valorAditivo: adt.valorAditivo
  ]);
}

retornar fonte;