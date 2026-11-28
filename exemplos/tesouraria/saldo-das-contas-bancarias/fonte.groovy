esquema =[
  	tipoAplicacao:	Esquema.caracter,
	descricao:      Esquema.caracter,
  	banco:			Esquema.caracter,
  	agencia:		Esquema.caracter,
  	ageciaDigito:   Esquema.caracter,
  	conta:          Esquema.caracter,
  	contaDigito:    Esquema.caracter,
    idConta:        Esquema.inteiro,
    saldoAnterior:  Esquema.numero,
    saldoEntrada:   Esquema.numero,
    saldoSaida:     Esquema.numero,
    saldoAtual:     Esquema.numero,
  	classificacao:	Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

//recebendo parâmetros
p_dataIni = parametros.p_dataIni?.valor?:null
p_dataFim = parametros.p_dataFim?.valor?:null
p_dataIni = p_dataIni.formatar('yyyy-MM-dd')
p_dataFim = p_dataFim.formatar('yyyy-MM-dd')
p_tipoAplicacao = parametros.p_tipoAplicacao.selecionado?.valor?:null

//fonte de dados
fonteRecurso = Dados.contabilidade.v1.saldoBancario.tipoAplicacao;
fonteContasBancariasEntidades = Dados.contabilidade.v1.contasBancariasEntidades;

//consultando classificação das contas bancárias
dadosContasBancariasEntidades = fonteContasBancariasEntidades.busca(campos: "classificacao.descricao, conta.id")

//consultando saldo das contas bancárias
saldoAnterior = 0;
saldoEntrada = 0;
saldoSaida = 0;
saldoAtual = 0;
listaContas = [];
descricao = ""
idConta = 0;
agencia = "";
conta = "";
ageciaDigito = "";
contaDigito = "";
classificacao = "";

camposConta =  "contaBancariaEntidade.id, contaBancariaEntidade.descricao, contaBancariaEntidade.conta.banco.nome, "
camposConta += "contaBancariaEntidade.conta.agencia.numeroAgencia, contaBancariaEntidade.conta.agencia.digitoAgencia, "
camposConta += "contaBancariaEntidade.conta.numero, contaBancariaEntidade.conta.digito, tipoAplicacao.descricao, "
camposConta += "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, contaBancariaEntidade.conta.id"

if(p_tipoAplicacao){
	dadosRecurso = fonteRecurso.busca(campos: camposConta, parametros:["dataInicial":p_dataIni,"dataFinal":p_dataFim]).findAll{it.tipoAplicacao.descricao == p_tipoAplicacao}.each{
		listaContas << [id: it.contaBancariaEntidade.conta.id]
	}
}else{
	dadosRecurso = fonteRecurso.busca(campos: camposConta, parametros:["dataInicial":p_dataIni,"dataFinal":p_dataFim]).each{
		listaContas << [id: it.contaBancariaEntidade.conta.id]
	}
}

listaContas = listaContas.unique()

for(lista in listaContas){
  	dadosRecurso.findAll{it.contaBancariaEntidade.conta.id == lista.id}.each{
      	idConta		  =  it.contaBancariaEntidade.conta.id
      	tipoAplicacao =  it.tipoAplicacao.descricao
      	descricao     =  it.contaBancariaEntidade.descricao
      	banco		  =  it.contaBancariaEntidade.conta.banco.nome
    	agencia		  =	 it.contaBancariaEntidade.conta.agencia.numeroAgencia 
      	ageciaDigito  =	 it.contaBancariaEntidade.conta.agencia.digitoAgencia
      	conta         =	 it.contaBancariaEntidade.conta.numero
      	contaDigito	  =	 it.contaBancariaEntidade.conta.digito
      	saldoAnterior += it.saldoAnterior
		saldoEntrada  += it.saldoEntrada
		saldoSaida    += it.saldoSaida
		saldoAtual    += it.saldoAtual
  	}
  	
  	dadosContasBancariasEntidades.findAll{it.conta.id == lista.id}.each{
    	classificacao = it.classificacao.descricao?:'*SEM CLASSIFICAÇÃO*'
    }  
  	
  	fonte.inserirLinha(
      	idConta:       idConta,
      	tipoAplicacao: tipoAplicacao,
  		descricao:     descricao,
      	banco:		   banco,
      	agencia:       agencia,
      	ageciaDigito:  ageciaDigito,
  		conta:         conta,
      	contaDigito:   contaDigito,
      	saldoAnterior: saldoAnterior,
      	saldoEntrada:  saldoEntrada,
      	saldoSaida:    saldoSaida,
      	saldoAtual:    saldoAtual,
      	classificacao: classificacao
      	
    )
  	
  	//log
  	println	"id: "+idConta   
  	println "tipoAplicacao: "+tipoAplicacao
  	println "classificacao: "+classificacao
  	println	"descricao: "+descricao  
  	println "banco: "+banco
    println "agencia: "+agencia       
    println "ageciaDigito: "+ageciaDigito  
  	println	"conta: "+conta         
    println "contaDigito: "+contaDigito   
    println "saldoAnterior: "+saldoAnterior 
    println "saldoEntrada: "+saldoEntrada  
    println "saldoSaida: "+saldoSaida    
    println "saldoAtual: "+saldoAtual 
  	println "-------------------------"	
  	
  	//zerando variáveis
  	saldoAnterior = 0;
	saldoEntrada = 0;
	saldoSaida = 0;
	saldoAtual = 0;
	listaContas = [];
	descricao = "";
  	banco = "";
	idConta = 0;
	agencia = "";
	conta = "";
	ageciaDigito = "";
	contaDigito = "";
  	classificacao = "";
}



return fonte

