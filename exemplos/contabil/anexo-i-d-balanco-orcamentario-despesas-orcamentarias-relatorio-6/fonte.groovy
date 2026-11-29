utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();
 
esquema = [
  entidadeId: Esquema.caracter,
  numeroElemento: Esquema.caracter,
  descricaoElemento: Esquema.caracter,
  nivelElemento: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  restosNaoProcessados: Esquema.numero,
  restosProcessados: Esquema.numero,
  quebra: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter]))
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId = parametros.p_entidadeId.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
    										 ordemAcertividadeAssinatura,
                                             criterioRegex)							

if(p_entidadeId != nulo){
  p_entidadeId = p_entidadeId.dividir(~/,/)
}

anexoID = importar('componente.dca.anexo.id_2024');
listaDadosAnexoID = anexoID.dadosAnexoID(p_entidadeId, p_exercicio);

percorrer(listaDadosAnexoID){ dadosAnexoID ->

  fonte.inserirLinha([ 
    numeroElemento: dadosAnexoID.numeroElemento,
    descricaoElemento: dadosAnexoID.descricaoElemento,
    nivelElemento: dadosAnexoID.nivelElemento,
    valorEmpenhado: dadosAnexoID.valorEmpenhado,
    valorLiquidado: dadosAnexoID.valorLiquidado,
    valorPago: dadosAnexoID.valorPago,
    restosNaoProcessados: dadosAnexoID.restosNaoProcessados,
    restosProcessados: dadosAnexoID.restosProcessados,
    quebra: "1",
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas 
  ]);

}

retornar fonte;