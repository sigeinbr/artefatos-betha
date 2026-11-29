utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  nomeCredor : Esquema.caracter,
  valor : Esquema.numero,
  numeroEmpenho : Esquema.inteiro,
  finalidade : Esquema.caracter,
  dataAdiantamento : Esquema.data,
  dataPrestacao : Esquema.data, 
  relatoriosDinamicos : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

exercicio = parametros.exercicio.valor
mes = parametros.mes.selecionado.valor
mes = Integer.valueOf(mes)
opcao = parametros.opcao.selecionado.valor
//entidadesLista = parametros.entidadesLista.valor
entidade  = parametros.entidade?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
consolidado =   parametros.consolidado.selecionado.valor;

nomeCredor = nulo
valor = nulo
numeroEmpenho = nulo
finalidade = nulo

//Entidades
listaEntidades =[];

se ((consolidado =='S') || ((consolidado =='N') && (entidade == nulo))) {
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id")){ e->
    listaEntidades << e.id
  }
}senao{
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id",criterio: "id in ($entidade)")){ e->
    listaEntidades << e.id
  }
}
listaEntidadesLimpa = "";
listaEntidadesLimpa = listaEntidades;
listaEntidadesLimpa = Caracteres.esquerda(""+listaEntidadesLimpa,500)
listaEntidadesLimpa = Caracteres.substituir(listaEntidadesLimpa,"]", "");
listaEntidadesLimpa = Caracteres.substituir(listaEntidadesLimpa,"[", "");

// LISTA ASSINATURAS

def listaAssinaturas = [] 
listaAssinaturas = [] 
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


// imprimir "listaAssinaturas: $listaAssinaturas"


adiantamento = Dados.contabilidade.v1.empenhosIdentificadoresAdiantamentos 
prestacao = Dados.contabilidade.v1.prestacoesContasAdiantamentos


finalidade = "Pela Transf. de Recursos Finaceiros"


camposPrestacao = "id,valor,dataPrestacao,adiantamento.pagamento.empenho.credor.nome,adiantamento.pagamento.empenho.data,adiantamento.pagamento.empenho.especificacao,adiantamento.pagamento.empenho.numeroCadastro.numero,adiantamento.pagamento.empenho.id"
camposAdiantamento = "credor.nome,valor,numeroCadastro.numero,data"


percorrer (adiantamento.busca(criterio:"exercicio.ano = $exercicio and entidade.id in($listaEntidadesLimpa)",campos:camposAdiantamento)){ adi ->
  idEmpenho = adi.id
  dataPrestacao = nulo
  mesAdiantamento = Datas.mes(adi.data)  
  imprimir mes + " " + mesAdiantamento
  se (mes == mesAdiantamento ){
    
    
    percorrer (prestacao.busca(criterio:"adiantamento.pagamento.empenho.id = $idEmpenho", campos:camposPrestacao )) { ad -> 
      
      dataPrestacao = ad.dataPrestacao
      imprimir "prestacao: " + ad.dataPrestacao.formatar('yyyy-MM-dd')
      imprimir "id Prestao: " + ad.adiantamento.pagamento.empenho.id
      
    }
    
    nomeCredor = adi.credor.nome
    valor = adi.valor
    numeroEmpenho = adi.numeroCadastro.numero
    dataAdiantamento = adi.data
    imprimir "entidade: " + adi.entidade.id
    imprimir adi.id
    imprimir adi.credor.nome
    imprimir adi.valor
    imprimir adi.numeroCadastro.numero
    imprimir finalidade
    imprimir adi.data.formatar('yyyy-MM-dd')
    imprimir "mes: "   + Datas.mes(adi.data)
    imprimir "--------------"
    
    
    fonte.inserirLinha([
      nomeCredor : nomeCredor,
      valor : valor,
      numeroEmpenho : numeroEmpenho,
      finalidade : finalidade,
      dataAdiantamento : dataAdiantamento,
      dataPrestacao : dataPrestacao,
      listaAssinaturas : listaAssinaturas,
      relatoriosDinamicos : "",
      siaficIdentificacao: siaficIdentificacao
    ]);
    
  }
  
}




retornar fonte;

