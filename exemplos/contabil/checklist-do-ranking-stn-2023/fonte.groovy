utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  dimensao: Esquema.caracter,
  codigo: Esquema.caracter,
  descricao: Esquema.caracter,
  atende: Esquema.caracter,
  evidencia: Esquema.lista(Esquema.objeto([chave: Esquema.caracter,
                                           valor: Esquema.caracter])),
  evidenciaCSV: Esquema.caracter,
  nota: Esquema.caracter,
  posicao: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter]))
]

fonte = Dados.dinamico.v2.novo(esquema);

exercicio = parametros.p_exercicio?.valor?:nulo;
codigo = parametros.p_codigo?.selecionados?.valor?:nulo;
atende = parametros.p_atende?.selecionados?.valor?:nulo;
mes = parametros.p_mes?.selecionado?.valor?:nulo;
dimensao = parametros.p_dimensao?.selecionados?.valor?:["1","2"];
desconsiderar = parametros.p_desconsiderar?.selecionados?.valor?:nulo;
arquivo = parametros.p_arquivo?.valor?:nulo;
assinatura = parametros.p_assinatura?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

componente = importar "componente.ranking.stn_2023";
mapDados = componente.getDados(exercicio: exercicio, codigo: codigo, mes: mes, dimensao: dimensao, desconsiderar: desconsiderar, arquivo: arquivo);

// ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

for(dados in mapDados){

  if(atende != null && atende.contains(dados.value.atende) == false){ continue; }

  fonte.inserirLinha([
    dimensao: dados.value.dimensao,
    codigo: dados.key.codigo,
    descricao: dados.value.descricao,
    atende: dados.value.atende,
    evidencia: dados.value.evidencia,
    evidenciaCSV: dados.value.evidenciaCSV,
    nota: dados.value.nota,
    posicao: dados.value.posicao,
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas
  ]);
}

retornar fonte