utilitarios = Scripts.utilitarios_contabil_cloud.importar()
siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  exerci			: Esquema.caracter,
  periodo			: Esquema.caracter,
  licitacao 		: Esquema.caracter,
  lista			: Esquema.lista(Esquema.objeto([
    contrato		: Esquema.caracter,
    fornecedor  	: Esquema.caracter,
    dataAssinatura : Esquema.caracter,
    valorContrato	: Esquema.numero
  ])),
  dataLicitacao 	: Esquema.caracter,
  objeto 			: Esquema.caracter,
  valor			: Esquema.numero,
  dataInicial		: Esquema.caracter,
  dataFinal		: Esquema.caracter,
  dataAtual		: Esquema.caracter,
  
  listaAssinaturas : Esquema.lista(
    Esquema.objeto([ 
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter 
    ]))
]

dataBase = Dados.dinamico.v2.novo(esquema);

entidade 	= parametros.entidade.selecionado.valor
dataInicial	= parametros.dataInicial.valor.format("yyyy-MM-dd")
dataFinal	= parametros.dataFinal.valor.format("yyyy-MM-dd")
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;
periodo = parametros.dataInicial.valor.nomeMes +" à "+ parametros.dataFinal.valor.nomeMes
exerci = parametros.dataFinal.valor.format("yyyy")


listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
novaDi = dataInicial + "T00:00:00" 
novaDf = dataFinal + "T00:00:00"

idProc = []
mapaProc = [:]

Dados.compras.v1.processosAdministrativos.atosFinais.busca(
  criterio: "entidade.id = $entidade and tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' and dhAto >= $novaDi and dhAto <= $novaDf  ", 
  campos: "processoAdministrativo(id), dhAto, processoAdministrativo.numeroProcesso").each { itemHom ->
  imprimir itemHom
  idProc << itemHom.processoAdministrativo.id
  mapaProc[itemHom.processoAdministrativo.id] = [datah: itemHom.dhAto]
}

idProc = Caracteres.substituir(""+idProc, "[","")
idProc = Caracteres.substituir(""+idProc, "]","")
imprimir idProc
if(idProc){
  Dados.compras.v1.processosAdministrativos.busca(
    criterio : "entidade.id = $entidade and formaContratacao.tipoContratacao = 'LICITACAO' and id in ($idProc)",
    campos : "id, formaContratacao.registroPreco,formaContratacao.processoAdministrativo.formaContratacao.anoSequencial, formaContratacao.processoAdministrativo.formaContratacao.numeroSequencial,numeroProcesso, anoProtocolo, objeto, dataProcesso, valorTotalItens, dataProcesso, formaContratacao.numeroSequencial, formaContratacao.anoSequencial"
  ).each{ proc ->
    dataProcesso = proc.dataProcesso
    
    //arrumar
    /*

*/
    licitacao 		= proc.formaContratacao.numeroSequencial + "/" + proc.formaContratacao.anoSequencial
    /*proc.formaContratacao.processoAdministrativo.formaContratacao.numeroSequencial + "/" + proc.formaContratacao.processoAdministrativo.formaContratacao.anoSequencial*/
    imprimir "Licitação: "+licitacao
    numeroProcesso 	= proc.numeroProcesso
    anoProcesso 	= proc.dataProcesso.formatar("yyyy")
    dataProcesso		= proc.dataProcesso.formatar("dd/MM/yyyy")
    objeto 			= proc.objeto
    valor				= proc.valorTotalItens 
    dataAtual = Datas.hoje()
    
    contrato = ""
    fornecedor = ""
    dataAssinatura = ""
    listaCont = []
    
    //and tipoInstrumento.classificacao = 'CONTRATO'
    Dados.contratos.v1.contratacoes.busca(
      criterio : "anoProcesso = $anoProcesso and numeroProcesso = $numeroProcesso and entidade.id = $entidade ",
      campos : "processoAdministrativo.numeroProcesso, processoAdministrativo.dataProcesso, tipoInstrumento.classificacao, ataRegistroPreco.numeroAta, ataRegistroPreco.dataAta, processoAdministrativo.registroPreco, dataAssinatura, numeroTermo, fornecedor.pessoa.nome, ano, valorSolFornec"
    ).each{ cont ->
      
      se(cont.processoAdministrativo.registroPreco){
        contrato = cont.ataRegistroPreco.numeroAta+"/"+cont.ataRegistroPreco.dataAta.formatar("yyyy")
      }senao{
        contrato 			= cont.numeroTermo + "/" + cont.ano
      }
      se(cont.tipoInstrumento.classificacao == "SEM_TERMO"){
        contrato = cont.processoAdministrativo.numeroProcesso+"/"+cont.processoAdministrativo.dataProcesso.formatar("yyyy")
      }
      
      fornecedor 		= cont.fornecedor.pessoa.nome
      dataAssinatura 	= cont.dataAssinatura.formatar("dd/MM/yyyy")
      listaCont		<< [contrato: contrato, fornecedor: fornecedor, dataAssinatura: dataAssinatura, valorContrato: cont.valorSolFornec]
    }
    
    imprimir listaCont
    dataBase.inserirLinha(
      exerci		: exerci,
      periodo    	: periodo,
      licitacao     : licitacao,
      lista			: listaCont,
      dataLicitacao	: mapaProc[proc.id].datah.format("dd/MM/yyyy"),
      objeto 	    : objeto,
      valor	        : valor,
      dataInicial   : dataInicial.format("dd/MM/yyyy"),
      dataFinal     : dataFinal.format("dd/MM/yyyy"),
      dataAtual     : dataAtual.format("dd/MM/yyyy"),
      listaAssinaturas: listaAssinaturas
    )
    imprimir dataBase
  }  
}

return dataBase