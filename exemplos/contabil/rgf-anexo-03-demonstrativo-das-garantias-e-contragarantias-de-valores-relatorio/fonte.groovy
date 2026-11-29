utilitarios = Scripts.utilitarios_contabil_cloud.importar();

/*DEFINIÇÃO DA FONTE DE DADOS DINÂMICA*/
esquema = [ exercicio : Esquema.caracter,
			periodo : Esquema.caracter,
			numeroperiodo : Esquema.caracter,
    		listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
codigoAssinatura = parametros.assinatura.selecionado?.valor;
exercicio = parametros.exercicio.valor;
periodo = parametros.periodo.selecionado.valor;
numeroperiodo = parametros.numeroperiodo.valor;
//suspender "$periodo"

// LISTA ASSINATURAS
    listaAssinaturas = [];
    listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: contextoExecucao.idEntidade)
//imprimir "listaAssinaturas: $listaAssinaturas"

fonte.inserirLinha([
    exercicio : exercicio,
	periodo : periodo,
	numeroperiodo: numeroperiodo,
    listaAssinaturas: listaAssinaturas
]);

retornar fonte;