utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  inscritosEmExerciciosAnterioresNP: Esquema.numero,
  inscritosEm31DezembroNP: Esquema.numero,
  liquidadosNP: Esquema.numero,
  pagosNP: Esquema.numero,
  canceladosNP: Esquema.numero,
  inscritosEmExerciciosAnterioresP: Esquema.numero,
  inscritosEm31DezembroP: Esquema.numero,
  pagosP: Esquema.numero,
  canceladosP: Esquema.numero,
  numeroElemento: Esquema.caracter,
  descricaoElemento: Esquema.caracter,
  nivelElemento: Esquema.caracter,
  inscritosEmExerciciosAnterioresNPIntra: Esquema.numero,
  inscritosEm31DezembroNPIntra: Esquema.numero,
  liquidadosNPIntra: Esquema.numero,
  pagosNPIntra: Esquema.numero,
  canceladosNPIntra: Esquema.numero,
  inscritosEmExerciciosAnterioresPIntra: Esquema.numero,
  inscritosEm31DezembroPIntra: Esquema.numero,
  canceladosPIntra: Esquema.numero,
  pagosPIntra: Esquema.numero, 
  quebra: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio = parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)			

anexoIG = importar('componente.dca.anexo.ig_2025');
listaDadosAnexoIG = anexoIG.dadosAnexoIG(p_exercicio,p_consolidado,p_entidadeId);

percorrer(listaDadosAnexoIG){ dadosAnexoIG ->

  se(dadosAnexoIG.numeroSubFuncao == "000") { continuar(); }

  fonte.inserirLinha([
    entidadeId: dadosAnexoIG.entidadeId,
  	numeroFuncao: dadosAnexoIG.numeroFuncao,
  	descricaoFuncao: dadosAnexoIG.descricaoFuncao,
  	numeroSubfuncao: dadosAnexoIG.numeroSubFuncao,
  	descricaoSubFuncao: dadosAnexoIG.descricaoSubFuncao,
    inscritosEmExerciciosAnterioresNP: dadosAnexoIG.inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: dadosAnexoIG.inscritosEm31DezembroNP,
    liquidadosNP: dadosAnexoIG.liquidadosNP,
    pagosNP: dadosAnexoIG.pagosNP,
    canceladosNP: dadosAnexoIG.canceladosNP,
    inscritosEmExerciciosAnterioresP: dadosAnexoIG.inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: dadosAnexoIG.inscritosEm31DezembroP,
    pagosP: dadosAnexoIG.pagosP,
    canceladosP: dadosAnexoIG.canceladosP,
    inscritosEmExerciciosAnterioresNPIntra: dadosAnexoIG.inscritosEmExerciciosAnterioresNPIntra,
  	inscritosEm31DezembroNPIntra: dadosAnexoIG.inscritosEm31DezembroNPIntra,
  	liquidadosNPIntra: dadosAnexoIG.liquidadosNPIntra,
  	pagosNPIntra: dadosAnexoIG.pagosNPIntra,
  	canceladosNPIntra: dadosAnexoIG.canceladosNPIntra,
  	inscritosEmExerciciosAnterioresPIntra: dadosAnexoIG.inscritosEmExerciciosAnterioresPIntra,
  	inscritosEm31DezembroPIntra: dadosAnexoIG.inscritosEm31DezembroPIntra,
  	canceladosPIntra: dadosAnexoIG.canceladosPIntra,
  	pagosPIntra: dadosAnexoIG.pagosPIntra,
    quebra: "1",
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
   ]);
}

retornar fonte;