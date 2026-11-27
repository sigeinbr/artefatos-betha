esquema = [
  entidade: Esquema.caracter,
  numeroAnoProcesso: Esquema.caracter,
  numeroAta: Esquema.caracter,
  anoAta: Esquema.caracter,
  objeto: Esquema.caracter,
  fornecedor: Esquema.caracter,
  dataAssinatura: Esquema.data,
  vigencia: Esquema.data,
  qtdItens: Esquema.numero,
  valorAta: Esquema.numero,
  saldo: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataReferencia = parametros.dataReferencia.valor.formatar('yyyy-MM-dd');
entidade = parametros.entidade.selecionados.valor?:nulo;
fornecedor = parametros.fornecedor.selecionados.valor?:nulo;
desconsiderarSemSaldo = parametros.desconsiderarSemSaldo.selecionado.valor?:'S';

se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
}
se(fornecedor){
  fornecedor = ("" + fornecedor).expressao(~/[\[\]]/).substituirPor("");
}

//Variáveis
mapaAtas = [:];
nProcessos = "0"
anoProcessos = "0"

//Busca das atas
criterioAtas = "dataAssinatura < $dataReferencia and dataVencimento > $dataReferencia";
se(entidade){
  criterioAtas += " and entidade.id in ($entidade)";
}
se(fornecedor){
  criterioAtas += " and fornecedor.id in ($fornecedor)"
}
imprimir "criterioAtas -> $criterioAtas"
camposAtas = "id, processoAdministrativo(numeroProcesso, dataProcesso), numeroAta, quantidadeItens, dataAta, objeto, fornecedor(pessoa(cpfCnpj, nome)), dataAssinatura, dataVencimento, entidade(id, nome), valorTotalItens"

fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
dadosAtasregistropreco = fonteAtasregistropreco.busca(criterio: criterioAtas, campos: camposAtas)

percorrer (dadosAtasregistropreco) { ata ->
  nProcessos += ", " + ata.processoAdministrativo.numeroProcesso
  anoProcessos += ", "+ ata.processoAdministrativo.dataProcesso.ano
  
  chaveAtas = [
    ataNumero: ata.numeroAta,
    ataAno: ata.dataAta.ano,
    entidadeId: ata.entidade.id
  ];
  mapaAtas[chaveAtas] = [
    entidade: ata.entidade.nome,
    numeroAnoProcesso: ata.processoAdministrativo.numeroProcesso+"/"+ ata.processoAdministrativo.dataProcesso.ano,
    objeto: ata.objeto,
    fornecedor: ata.fornecedor.pessoa.cpfCnpj+" "+ata.fornecedor.pessoa.nome,
    dataAssinatura: ata.dataAssinatura,
    vigencia: ata.dataVencimento,
    qtdItens: ata.quantidadeItens,
    valorAta: ata.valorTotalItens,
    saldo: ata.valorTotalItens
  ];
}
//Busca dos itens das contratacoes(algumas não tem o valor preenchido, por isto é necessário buscar dos itens)
fonteItens = Dados.contratos.v1.contratacoes.itens;
criterioItens = "contratacao.numeroProcesso in ($nProcessos) and contratacao.anoProcesso in ($anoProcessos)"

se(fornecedor){
  criterioItens += " and contratacao.fornecedor.id in ($fornecedor)"
}
imprimir "criterioItens -> $criterioItens"
dadosItens = fonteItens.busca(criterio: criterioItens,campos: "valorTotal, contratacao(ataRegistroPreco(numeroAta, dataAta), entidadePA(id))")

percorrer (dadosItens) { cnt ->
  se(entidade && !(cnt.contratacao.entidadePA.id in (entidade))){
    continuar();
  }
  chaveAtas = [
    ataNumero: cnt.contratacao.ataRegistroPreco.numeroAta,
    ataAno: cnt.contratacao.ataRegistroPreco.dataAta.ano,
    entidadeId: cnt.contratacao.entidadePA.id
  ];
  se(mapaAtas[chaveAtas]){
    mapaAtas[chaveAtas].saldo-= cnt.valorTotal
  }
}

mapaAtas.each{ k,v ->
  imprimir "$k->$v"
  //Desconsidera caso seja selecionado o parametro de ignorar saldo zerado
  se(desconsiderarSemSaldo=='S' && v.saldo==0){
    continuar();
  }
  fonte.inserirLinha([
    entidade: v.entidade,
    numeroAnoProcesso: v.numeroAnoProcesso,
    numeroAta: k.ataNumero,
    anoAta: k.ataAno,
    objeto: v.objeto,
    fornecedor: v.fornecedor,
    dataAssinatura: v.dataAssinatura,
    vigencia: v.vigencia,
    qtdItens: v.qtdItens,
    valorAta: v.valorAta,
    saldo: v.saldo,    
  ]);
}
retornar fonte;