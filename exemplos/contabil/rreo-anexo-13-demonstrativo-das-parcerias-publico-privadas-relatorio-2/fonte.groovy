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
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

fonte.inserirLinha([
  exercicio: exercicio,
  periodo: periodo,
  numeroperiodo: numeroperiodo,
  listaAssinaturas: listaAssinaturas
]);

 retornar fonte;