utilitarios = importar('utilitarios_contabil_cloud');
utilitarios_esfinge = importar('ctb.utilitarios.esfinge');
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  layout: Esquema.caracter,
  tipodado: Esquema.caracter,
  sequencia: Esquema.numero,           
  codigoTce: Esquema.caracter,
  documento: Esquema.caracter,
  dataHoraEnvio: Esquema.caracter,
  dataReg: Esquema.caracter,
  numero: Esquema.caracter,
  status: Esquema.caracter,
  valor: Esquema.numero,
  siaficIdentificacao: Esquema.caracter 
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parametros Gerais
assunto = parametros.assunto.selecionados.valor
situacao = parametros.situacao.selecionados.valor
dataini = parametros.dataini.valor
datafin = parametros.datafin.valor.format('yyyy-MM-dd') 
exercicio = parametros.exercicio.valor

params = [
  entidadeId: contextoExecucao.idEntidade,
  dataInicial: dataini,
  dataFinal: datafin,
  assunto: assunto,
  exercicio: exercicio
]

//Busca dos dados cadastrados na entidade no periodo selecionado 
mapaOrigem = utilitarios_esfinge.getDados(params)

for (itemDados in mapaOrigem.sort{ a, b -> a.key.layout <=> b.key.layout }) {
  if(itemDados.value.status in situacao){
    fonte.inserirLinha([
      layout: itemDados.value.layout,
      tipodado: itemDados.value.tipodado,
      sequencia: itemDados.value.sequencia,
      codigoTce: itemDados.value.codigoTce,
      status: itemDados.value.status,
      documento: itemDados.value.documento,
      dataHoraEnvio: itemDados.value.dataHoraEnvio ? itemDados.value.dataHoraEnvio.format('dd/MM/yyyy') : "",
      dataReg: itemDados.value.dataReg.format('dd/MM/yyyy'),
      numero: itemDados.value.numero,
      valor: Numeros.arredonda(itemDados.value.valor, 2),
      siaficIdentificacao: siaficIdentificacao
    ])
  }
}

retornar fonte