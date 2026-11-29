utilitarios = importar "utilitarios_contabil_cloud";

esquema = [
  exercicio : Esquema.caracter,
  periodo : Esquema.caracter,
  numeroperiodo : Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
            						 cpf: Esquema.caracter,
							         funcao: Esquema.caracter,
							         complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
codigoAssinatura = parametros.assinatura.selecionado?.valor?:"";
exercicio = parametros.exercicio.valor;
periodo = parametros.periodo.selecionado.valor;
numeroperiodo = parametros.numeroperiodo.valor;

/*ASSINATURAS*/
listaAssinaturas = [];
if(codigoAssinatura != ""){
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: contextoExecucao.idEntidade);
}

fonte.inserirLinha([
  exercicio: exercicio,
  periodo: periodo,
  numeroperiodo: numeroperiodo,
  listaAssinaturas: listaAssinaturas
]);

 retornar fonte;