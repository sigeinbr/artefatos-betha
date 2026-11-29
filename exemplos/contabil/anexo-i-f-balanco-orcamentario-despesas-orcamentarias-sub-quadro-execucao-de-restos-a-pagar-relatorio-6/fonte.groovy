utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  entidadeId: Esquema.caracter,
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
  quebra: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId = parametros.p_entidadeId.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

if(p_entidadeId != nulo){
  p_entidadeId = p_entidadeId.dividir(~/,/)
}

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

anexoIF = importar('componente.dca.anexo.if_2024');
listaDadosAnexoIF = anexoIF.dadosAnexoIF(p_exercicio,p_consolidado,p_entidadeId);

percorrer(listaDadosAnexoIF){ dadosAnexoIF ->

  fonte.inserirLinha([
    entidadeId: dadosAnexoIF.entidadeId,
    numeroElemento: dadosAnexoIF.numeroElemento,
    descricaoElemento: dadosAnexoIF.descricaoElemento,
    nivelElemento: dadosAnexoIF.nivelElemento,
    inscritosEmExerciciosAnterioresNP: dadosAnexoIF.inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: dadosAnexoIF.inscritosEm31DezembroNP,
    liquidadosNP: dadosAnexoIF.liquidadosNP,
    pagosNP: dadosAnexoIF.pagosNP,
    canceladosNP: dadosAnexoIF.canceladosNP,
    inscritosEmExerciciosAnterioresP: dadosAnexoIF.inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: dadosAnexoIF.inscritosEm31DezembroP,
    pagosP: dadosAnexoIF.pagosP,
    canceladosP: dadosAnexoIF.canceladosP,
    quebra: "1",
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas
  ]);
}

retornar fonte;