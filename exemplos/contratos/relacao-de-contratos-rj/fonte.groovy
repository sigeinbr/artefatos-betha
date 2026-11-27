/* OBS:
Verificar Tipos de Aditivos
Componente de Formatações não existe no Contratos
Vigencia 01/01/1800 Ocultar?
*/
esquema = [
  tipoInstrumento: Esquema.caracter,
  numeroAno: Esquema.caracter,
  fornecedor: Esquema.caracter,
  dataAssinatura: Esquema.data,
  vigencia: Esquema.data,
  valor: Esquema.numero,
  acrescimos: Esquema.numero,
  supressoes: Esquema.numero,
  executado: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataIni = parametros.dataIni.valor.formatar('yyyy-MM-dd');
dataFim = parametros.dataFim.valor.formatar('yyyy-MM-dd');
entidade = parametros.entidade.selecionados.valor?:nulo;
fornecedor = parametros.fornecedor.selecionados.valor?:nulo;
tipoInstrumento = parametros.tipoInstrumento.selecionados.valor?:nulo;
vigente = parametros.vigente.selecionado.valor?:'S';

se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
}
se(fornecedor){
  fornecedor = ("" + fornecedor).expressao(~/[\[\]]/).substituirPor("");
}
se(tipoInstrumento){
  tipoInstrumento = ("" + tipoInstrumento).expressao(~/[\[\]]/).substituirPor("");
}

//Variáveis
mapaContratacoes = [:];
idsContratacoes = "0";

//Busca das contratações
camposContratacoes = "entidade(id, nome), tipoInstrumento(descricao), sequencial, ano, fornecedor(pessoa(cpfCnpj, nome)), dataAssinatura, dataFimVigencia, valorOriginal";
criterioContratacoes = "dataAssinatura >= $dataIni and dataAssinatura <= $dataFim";
se(entidade){
  criterioContratacoes += " and entidade.id in ($entidade)";
}
se(fornecedor){
  criterioContratacoes += " and fornecedor.id in ($fornecedor)"
}
se(tipoInstrumento){
  criterioContratacoes += " and tipoInstrumento.id in ($tipoInstrumento)"
}

imprimir "Critérios contratações -> $criterioContratacoes";
fonteContratacoes = Dados.contratos.v1.contratacoes;
dadosContratacoes = fonteContratacoes.busca(criterio: criterioContratacoes, campos: camposContratacoes,
                                            ordenacao: "entidade.id, ano, sequencial");
percorrer (dadosContratacoes) { cnt ->
  idsContratacoes += ", $cnt.id";
  numeroAno = cnt.sequencial+"/";
  numeroAno += cnt.ano?:cnt.dataAssinatura.ano;
  chaveContratacoes = [
    entidade: cnt.entidade.id,
    tipoInstrumento: cnt.tipoInstrumento.descricao,
    numeroAno: numeroAno,
    fornecedor: cnt.fornecedor.pessoa.cpfCnpj+" "+cnt.fornecedor.pessoa.nome,
    dataAssinatura: cnt.dataAssinatura
  ];
  mapaContratacoes[chaveContratacoes] = [
    vigencia: cnt.dataFimVigencia,
    valor: cnt.valorOriginal,
    acrescimos: 0,
    supressoes: 0,
    executado: 0,
  ];
}

//Busca dos aditivos(acrescimos e supressoes)
camposAditivos = "dataFinalNova, dataAditivo, tipoAditivo(classificacao), valorAditivo, contratacao(entidade(id), tipoInstrumento(descricao), sequencial, ano, fornecedor(pessoa(cpfCnpj, nome)), dataAssinatura)";
criteriosAditivos = "contratacao.id in ($idsContratacoes)";
fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
dadosAditivos = fonteAditivos.busca(criterio: criteriosAditivos, campos: camposAditivos, ordenacao: "dataFinalNova asc")

percorrer (dadosAditivos) { adt ->
  numeroAno = adt.contratacao.sequencial+"/";
  numeroAno += adt.contratacao.ano?:adt.contratacao.dataAssinatura.ano;
  chaveAditivo = [
    entidade: adt.contratacao.entidade.id,
    tipoInstrumento: adt.contratacao.tipoInstrumento.descricao,
    numeroAno: numeroAno,
    fornecedor: adt.contratacao.fornecedor.pessoa.cpfCnpj+" "+adt.contratacao.fornecedor.pessoa.nome,
    dataAssinatura: adt.contratacao.dataAssinatura
  ];
  se(mapaContratacoes[chaveAditivo]){
    mapaContratacoes[chaveAditivo] << [
      dataAditivo: adt.dataAditivo,
      dataFinalAditivo: adt.dataFinalNova
    ];
    se(adt.tipoAditivo.classificacao=='ACRESCIMO'||adt.tipoAditivo.classificacao=='PRAZO_ACRESCIMO'){
      mapaContratacoes[chaveAditivo].acrescimos += adt.valorAditivo;
    }senao{
      se(adt.tipoAditivo.classificacao=='SUPRESSAO'||adt.tipoAditivo.classificacao=='PRAZO_SUPRESSAO'){
        mapaContratacoes[chaveAditivo].supressoes += adt.valorAditivo;
      }
    }
  }
}
//Busca das solicitações(valor executado)
camposSolicitacoes = "contratacao(sequencial, ano, dataAssinatura, entidade(id), tipoInstrumento(descricao), fornecedor(pessoa(cpfCnpj, nome))), vlTotalSolFornec";
fonteSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento;
dadosSolicitacoesFornecimento = fonteSolicitacoesFornecimento.busca(criterio: "contratacao.id in ($idsContratacoes)", campos: camposSolicitacoes)

percorrer (dadosSolicitacoesFornecimento) { slt ->
  numeroAno = slt.contratacao.sequencial+"/";
  numeroAno += slt.contratacao.ano?:slt.contratacao.dataAssinatura.ano;
  chaveSolicitacoes = [
    entidade: slt.contratacao.entidade.id,
    tipoInstrumento: slt.contratacao.tipoInstrumento.descricao,
    numeroAno: numeroAno,
    fornecedor: slt.contratacao.fornecedor.pessoa.cpfCnpj+" "+slt.contratacao.fornecedor.pessoa.nome,
    dataAssinatura: slt.contratacao.dataAssinatura
  ];
  mapaContratacoes[chaveSolicitacoes].executado += slt.vlTotalSolFornec;
}
//Compara com o parâmetro vigente e insere na fonte os que estão vigentes de acordo com o período
mapaContratacoes.each{ k, v ->
  maiorDataVigencia = v.vigencia > v.dataAditivo?v.vigencia:v.dataAditivo;
  maiorDataVigencia = maiorDataVigencia==Datas.data(1800,1,1)?nulo:maiorDataVigencia;
  //maiorDataAssinatura = v.vigencia > v.dataAditivo?v.vigencia:v.dataAditivo
  se((vigente == 'S' && (maiorDataVigencia > Datas.hoje())) || vigente == 'N'){//Se vigente=s e data Final entre período ou vigente=n
    fonte.inserirLinha([
      tipoInstrumento: k.tipoInstrumento,
      numeroAno: k.numeroAno,
      fornecedor: k.fornecedor,
      dataAssinatura: k.dataAssinatura,
      vigencia: maiorDataVigencia,
      valor: v.valor,
      acrescimos: v.acrescimos,
      supressoes: v.supressoes,
      executado: v.executado,
    ]);
  }
}
retornar fonte;