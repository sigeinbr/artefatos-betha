// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// criando esquema
esquema = [
	tipoEmpenho : Esquema.caracter,
	numeroOrgao : Esquema.caracter,
	descricaoOrgao : Esquema.caracter,
	numeroUnidade : Esquema.caracter,
	descricaoUnidade : Esquema.caracter,
	numeroFuncional : Esquema.caracter,
	descricaoFuncional : Esquema.caracter,
	numeroProjAtiv : Esquema.caracter,
	descricaoProjAtiv : Esquema.caracter,
	numeroNaturezaDespesa : Esquema.caracter,
	descricaoNaturezaDespesa : Esquema.caracter,
	numeroRecurso : Esquema.caracter,
	descricaoRecurso : Esquema.caracter,
	numeroEmpenho : Esquema.caracter,
	valorEmpenho : Esquema.numero,
	valorAnulacaoEmpenho : Esquema.numero,
	totalA : Esquema.numero,
	numeroEmLiquidacao : Esquema.caracter,
	dataEmLiquidacao : Esquema.data,
	valorEmLiquidacao : Esquema.numero,
	valorAnulacaoEmLiquidacao : Esquema.numero,
	valorEmLiquidacoesAnteriores : Esquema.numero,
	totalB : Esquema.numero,
	totalAB : Esquema.numero,
	nomeCredor : Esquema.caracter,
	enderecoCredor : Esquema.caracter,
	cpfCnpjCredor : Esquema.caracter,
	cidadeCredor : Esquema.caracter,
	ufCredor : Esquema.caracter,
	banco : Esquema.caracter,
	agencia : Esquema.caracter,
	conta : Esquema.caracter,
	tipoConta : Esquema.caracter,
	telefone :  Esquema.caracter,
	inscricaoEstadualCredor : Esquema.caracter,
	especificacaoEmliquidacao : Esquema.caracter,
	fonteRecursoEmpenho : Esquema.caracter,
	valorGeral : Esquema.caracter,
	fundamentoLegal : Esquema.caracter,
	modalidadeLicitacao : Esquema.caracter,
	contrato : Esquema.caracter,
	numeroContrato : Esquema.caracter,
	numeroAnoContrato : Esquema.caracter,
    siaficIdentificacao: Esquema.caracter,
    listaAssinaturas: Esquema.lista(
                  Esquema.objeto([
                          nome: Esquema.caracter,
                          cpf: Esquema.caracter,
                          funcao: Esquema.caracter,
                          complemento: Esquema.caracter
                  ]))
  ];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
numerosEmLiquidacao = parametros.numerosEmLiquidacao.selecionados.valor;

numerosEmLiquidacao = utilitarios.numeracaoDocumentosLotes(numerosEmLiquidacao);

listaIdsEmLiquidacao = [];
listaIdsEmpenhos   = []; 

def listaAssinaturas = [] 
def p_assinatura_fonte = null 

/*Parametros do Relatório*/
exercicio = parametros.exercicio?.valor?:nulo;
entidade  = parametros.entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;
	se (entidade != nulo) {
		entidade = Caracteres.esquerda(""+entidade,500)
		entidade = Caracteres.substituir(entidade,"]", "");
		entidade = Caracteres.substituir(entidade,"[", "");
	}
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;


listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

/*CRIANDO A CHAMADA DE EM LIQUIDACOES*/

fonteEmLiquidacao = Dados.contabilidade.v1.emliquidacoesEmpenhos 
camposEmLiquidacao  = "id,entidade.id,entidade.nome,exercicio.ano,valor,data,numeroCadastro.numero,";
camposEmLiquidacao += "empenho(id,valor,data,tipo,identificador,especificacao, exercicio(ano)),empenho.numeroCadastro.numero,empenho.natureza(numero,descricao),";
camposEmLiquidacao += "empenho.despesa.programa(numero,descricao),empenho.despesa.acao(numero,descricao),empenho.despesa.organograma(numero,descricao),";
camposEmLiquidacao += "empenho.despesa.organograma.organogramaPai(numero,descricao),empenho.despesa.funcao(numero,descricao),empenho.despesa.subfuncao(numero,descricao),";
camposEmLiquidacao += "empenho.recursoVinculo.recurso(numero,descricao,tipo),";
camposEmLiquidacao += "empenho.credor(id,nome,tipo,inscricaoEstadual),empenho.credor.credorFisica.pessoaFisica(rg,cpf),empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
camposEmLiquidacao += "empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposEmLiquidacao += "empenho.divida.credor(id,nome,tipo,inscricaoEstadual),empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposEmLiquidacao += "empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
camposEmLiquidacao += "empenho.processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposEmLiquidacao += "empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposEmLiquidacao += "empenho.contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto)";

criterioEmLiquidacoes = "$numerosEmLiquidacao and exercicio.ano = $exercicio and entidade.id in ($entidade)";

fonteEmLiquidacao = fonteEmLiquidacao.busca(campos: camposEmLiquidacao,
										criterio: criterioEmLiquidacoes);
// pegando todos os ids de Em liquidações com base nos numeros informados no parâmetros numero da em liquidação
percorrer(fonteEmLiquidacao){ 	
  listaIdsEmLiquidacao << item.id;
  listaIdsEmpenhos   << item.empenho.id;

}

idsEmLiquidacaoGlobal = ("" + listaIdsEmLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
idsEmpenhosGlobal   = ("" + listaIdsEmpenhos.unique()).substituir("[","").substituir("]",""); // ids de empenhos que serão utilizados em nosso relatório;

se(idsEmLiquidacaoGlobal == nulo || idsEmLiquidacaoGlobal == ""){
idsEmLiquidacaoGlobal = 0;
idsEmpenhosGlobal = 0;
}

/*FIM DA CRIAÇÃO;*/

/*	CAMPOS PARA O RELATÓRIO*/

// CAMPOS AUXILIARES 
idCredor = "";

// PRIMEIRO BLOCO DE INFORMAÇÕES
tipoEmpenho = "";
numeroOrgao = "";
descricaoOrgao   = "";
numeroUnidade    = "";
descricaoUnidade = "";
numeroFuncional  = "";
descricaoFuncional = "";
numeroProjAtiv     = "";
descricaoProjAtiv  = "";
numeroNaturezaDespesa    = "";
descricaoNaturezaDespesa = "";
numeroRecurso    = "";
descricaoRecurso = "";

// SEGUNDO BLOCO DE INFORMAÇÕES
numeroEmpenho = "";
valorEmpenho  = 0.0;
valorAnulacaoEmpenho = 0.0;
totalA = 0.0;

numeroEmLiquidacao  = "";
dataEmLiquidacao   = Datas.data(exercicio,1,1);
valorEmLiquidacao  = 0.0;
valorAnulacaoEmLiquidacao    = 0.0;
valorEmLiquidacoesAnteriores = 0.0;
totalB = 0.0;

totalAB = 0.0;

// TERCEIRO BLOCO DE INFORMAÇÕES
nomeCredor     = "";
enderecoCredor = "";
cpfCnpjCredor  = "";
cidadeCredor   = "";
ufCredor       = "";
inscricaoEstadualCredor = "";
banco     = "";
agencia   = "";
conta     = "";
tipoConta = "";

telefone  = "";

// QUARTO BLOCO DE INFORMAÇÕES
especificacaoEmLiquidacao = "";
fonteRecursoEmpenho     = "";
valorGeral  = "";

// QUINTO BLOCO DE INFORMAÇÕES
fundamentoLegal     = "";
modalidadeLicitacao = "";
contrato          = "";
numeroContrato    = "";
numeroAnoContrato = "";

/*
FIM
*/
totalAnulacao = 0.0;
mapaAnulacaoEmpenho  = [:];
mapaAnulacaoEmLiquidacao = [:];


/*
BUSCANDO DADOS DAS ANULAÇÕES
*/
// ANULAÇÃO DE EMPENHO
fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
camposAnulacaoEmpenho   = "anulacao.valor,empenho.id";
criterioAnulacaoEmpenho = "empenho.id in ($idsEmpenhosGlobal)"
fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(campos:camposAnulacaoEmpenho,criterio:criterioAnulacaoEmpenho);
// percorrendo a fonte de anulações
percorrer(fonteAnulacaoEmpenho){ anulaEmpenhos -> 
	chave = [id: ""+anulaEmpenhos.empenho.id];

	se(mapaAnulacaoEmpenho[chave]){
		mapaAnulacaoEmpenho[chave] << [
			totalAnulacao : mapaAnulacaoEmpenho[chave].totalAnulacao + Numeros.arredonda(anulaEmpenhos.anulacao.valor,2)

		]
	}senao{
		mapaAnulacaoEmpenho[chave] = [
			totalAnulacao : anulaEmpenhos.anulacao.valor
		]
	}
}

// ANULAÇÃO DE LIQUIDACAO
fonteAnulacaoEmLiquidacao    = Dados.contabilidade.v1.anulacoes.emliquidacoesEmpenhos ;
camposAnulacaoEmLiquidacao   = "anulacao.valor,emLiquidacao.id";
criterioAnulacaoEmLiquidacao = "emLiquidacao.id in ($idsEmLiquidacaoGlobal)";

fonteAnulacaoEmLiquidacao = fonteAnulacaoEmLiquidacao.busca(campos:camposAnulacaoEmLiquidacao,criterio:criterioAnulacaoEmLiquidacao);
// percorrendo a fonte de anulações
percorrer(fonteAnulacaoEmLiquidacao){ anulaEmLiquidacao -> 

	chave = [id: ""+anulaEmLiquidacao.emLiquidacao.id];
	
	se(mapaAnulacaoEmLiquidacao[chave]){
		mapaAnulacaoEmLiquidacao[chave] << [
			totalAnulacao : mapaAnulacaoEmLiquidacao[chave].totalAnulacao + Numeros.arredonda(anulaEmLiquidacao.anulacao.valor,2)
		]
	}senao{
		mapaAnulacaoEmLiquidacao[chave] = [
			totalAnulacao : Numeros.arredonda(anulaEmLiquidacao.anulacao.valor,2)
		]
	}
}
/*FIM DAS ANULAÇÕES*/

/*UTILIZANDO OS COMPONENTES PARA ACHAR A FORMATAÇÃO DOS CAMPOS*/

exercicioAux = "";
// fazendo isso apenas para pegar o exercicio de uma liquidação, tento esse exercicio vamos conseguir utilizar os componentes de formatação;
percorrer(fonteEmLiquidacao){l -> 
	exercicioAux = l.exercicio.ano;
	parar();
}

se((""+exercicioAux).tamanho == 0){
	exercicioAux = Datas.ano(Datas.hoje());
}

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// pegando as formatações das mascaras de configurações do sistema
marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
										
/*FIM DOS COMPONENTES*/
									
percorrer(fonteEmLiquidacao){ emliquidacao -> 
	
	// VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
	idCredor = "";
	se(emliquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
		idCredor   = emliquidacao.empenho.credor.id;
		nomeCredor = emliquidacao.empenho.credor.nome;
		se(emliquidacao.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = emliquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = emliquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
	}senao{
		se(emliquidacao.empenho.identificador in ["DIARIA"]){
			idCredor   = emliquidacao.empenho.diaria.credor.id;
			nomeCredor = emliquidacao.empenho.diaria.credor.nome;
			se(emliquidacao.empenho.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = emliquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = emliquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}		
		}senao{
			se(emliquidacao.empenho.identificador in ["PRECATORIO"]){
				idCredor   = emliquidacao.empenho.precatorio.credor.id;
				nomeCredor = emliquidacao.empenho.precatorio.credor.nome;
				se(emliquidacao.empenho.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = emliquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = emliquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}		
			}senao{
				se(emliquidacao.empenho.identificador in ["DIVIDA"]){
					idCredor   = emliquidacao.empenho.divida.credor.id;
					nomeCredor = emliquidacao.empenho.divida.credor.nome;
					se(emliquidacao.empenho.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = emliquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = emliquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}					
				}
			}
		}
	}
	
  idEntidade = emliquidacao.entidade.id
  empenhoId = emliquidacao.empenho.id
  emLiquidacaoId = emliquidacao.id
  emLiquidacaoData = emliquidacao.data.format("yyyy-MM-dd")
  
	// PRIMEIRO BLOCO DE INFORMAÇÕES
	tipoEmpenho = emliquidacao.empenho.tipo;
	numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,emliquidacao.empenho.despesa.organograma.organogramaPai.numero);
	descricaoOrgao = emliquidacao.empenho.despesa.organograma.organogramaPai.descricao.maiusculo;
	numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,emliquidacao.empenho.despesa.organograma.numero);
	descricaoUnidade = emliquidacao.empenho.despesa.organograma.descricao.maiusculo;
	numeroFuncional  =  emliquidacao.empenho.despesa.funcao.numero + "."  + emliquidacao.empenho.despesa.subfuncao.numero + "." + emliquidacao.empenho.despesa.programa.numero;
	descricaoFuncional = emliquidacao.empenho.despesa.programa.descricao;
	numeroProjAtiv     = emliquidacao.empenho.despesa.acao.numero;
	descricaoProjAtiv  = emliquidacao.empenho.despesa.acao.descricao.maiusculo;
	numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,emliquidacao.empenho.natureza.numero);
	descricaoNaturezaDespesa = emliquidacao.empenho.natureza.descricao.maiusculo;
	numeroRecurso    = utilitarios.formatarCampo(marcaraRecurso,emliquidacao.empenho.recursoVinculo.recurso.numero);
	descricaoRecurso = emliquidacao.empenho.recursoVinculo.recurso.descricao.maiusculo;
  	especificacaoEmliquidacao	= "";
  	especificacaoEmliquidacao = emliquidacao.empenho.especificacao;
   
	// SEGUNDO BLOCO DE INFORMAÇÕES
	numeroEmpenho = (emliquidacao.empenho.numeroCadastro.numero + "/" + emliquidacao.empenho.exercicio.ano);
	valorEmpenho  = Numeros.arredonda(emliquidacao.empenho.valor,2);
	chave = [id: ""+emliquidacao.empenho.id]
	se(mapaAnulacaoEmpenho[chave]){
		valorAnulacaoEmpenho = mapaAnulacaoEmpenho[chave].totalAnulacao;  // acha os valores das anluações de empenho do mapa 
	}senao{
		valorAnulacaoEmpenho = 0.0;
	}
	
	numeroEmLiquidacao  = (emliquidacao.numeroCadastro.numero + "/" + emliquidacao.exercicio.ano);
	dataEmLiquidacao   = emliquidacao.data;
	valorEmLiquidacoesAnteriores = getValorAnteriorEmLiquidacao(idEntidade, empenhoId, emLiquidacaoId, emLiquidacaoData);
	valorEmLiquidacao = Numeros.arredonda(emliquidacao.valor,2);
	chave = [id: ""+emliquidacao.id];
	se(mapaAnulacaoEmLiquidacao[chave]){
		valorAnulacaoEmLiquidacao = mapaAnulacaoEmLiquidacao[chave].totalAnulacao;// acha os valores das anluações de liquidacao do mapa 
	}senao{
		valorAnulacaoEmLiquidacao = 0.0;
	}
	
	totalA  = (valorEmpenho - valorAnulacaoEmpenho);
	totalB  = ((valorEmLiquidacoesAnteriores + valorEmLiquidacao) - valorAnulacaoEmLiquidacao);
	totalAB = (totalA - totalB);
	
	// TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
	se((idCredor+"").tamanho > 0){
		fonteEndereco    = Dados.contabilidade.v1.enderecos;
		camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
		criterioEndereco = "credor.id = $idCredor"
		
		fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
		percorrer(fonteEndereco){ enderecos ->
			enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
			cidadeCredor   = enderecos.municipio.nome;
			ufCredor       = enderecos.municipio.estado.uf;
				parar();
		} 


		fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
		camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
		criterioContaCredor = "credor.id = $idCredor and padrao = true"
		
		fonteContaCredor = fonteContaCredor.busca(campos:camposContaCredor, criterio:criterioContaCredor);
		percorrer(fonteContaCredor){ contaCredor ->
			banco     = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
			agencia   = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome);
			conta     = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
			tipoConta = contaCredor.conta.tipo;

			se(tipoConta == "CORRENTE") {
			   tipoConta = "Corrente"
			} senao{
				se (tipoConta == "POUPANCA") {
					tipoConta = "Poupança"
				}senao{
					se (tipoConta == "SALARIO") {
						tipoConta = "Salário"
						}
				}
			}
			parar();
		} 

		fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
		camposTelefoneCredor   = "tipo,numero,principal,credor.id"
		criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"

		fonteTelefoneCredor = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor);
		mapaTelefones       = [:];
		relacaoTelefones    = "";

		percorrer(fonteTelefoneCredor){ telefoneCredor ->
		chave = [id: ""+telefoneCredor.credor.id];
			
		relacaoTelefones = telefoneCredor.numero;

			se(mapaTelefones[chave]){
				mapaTelefones[chave] = [ telefone : relacaoTelefones ]
				}senao{
					mapaTelefones[chave] = [ telefone : relacaoTelefones ]
					parar()
				}
			relacaoTelefones = "";

		}

		chave = [id: ""+idCredor];
		se(mapaTelefones[chave]){
			telefone = mapaTelefones[chave].telefone;
		} senao{
			telefone ="";
		}

		se (telefone != ""){
			telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
		}

	} // FIM TERCEIRO BLOCO DE INFORMACOES
	
	// QUARTO BLOCO DE INFORMAÇÕES
	//especificacaoEmLiquidacao = liquidacao.especificacao;
  	  
	se(emliquidacao.empenho.recursoVinculo.recurso.tipo == "ORDINARIO"){
		fonteRecursoEmpenho = "Ordinário"
	}senao{
		fonteRecursoEmpenho = "Vinculado"
	}
	

    totalRetencao = 0.0;
	liquidoPagar = (totalB - totalRetencao)
	
	// DADOS DO CONTRATOS
	se(emliquidacao.empenho.identificador != "CONTRATO"){
		contrato = emliquidacao.empenho.processoAdministrativo.numeroContratacao + "/" + emliquidacao.empenho.processoAdministrativo.anoContratacao;
		se(contrato == "0/0"){contrato = "";}
		modalidadeLicitacao = emliquidacao.empenho.processoAdministrativo.modalidade;
		numeroContrato      = emliquidacao.empenho.processoAdministrativo.numeroProcesso  + "/" + emliquidacao.empenho.processoAdministrativo.anoProcesso;
		se(numeroContrato == "0/0"){numeroContrato = "";}

		numeroAnoContrato = emliquidacao.empenho.processoAdministrativo.contrato.numeroContratacao  + "/" + emliquidacao.empenho.processoAdministrativo.contrato.anoContratacao;
		se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}

		fundamentoLegal = "";
	}senao{
		contrato = "";
		se(contrato == "0/0"){contrato = "";}
		modalidadeLicitacao = "";
		numeroContrato      = "";
		numeroAnoContrato   = emliquidacao.empenho.contrato.numeroContratacao + "/" + emliquidacao.empenho.contrato.anoContratacao;
		fundamentoLegal     = "";			
	}
	 

/*imprimir "----------------------------"	 
imprimir "tipoEmpenho: $tipoEmpenho"
imprimir "numeroOrgao: $numeroOrgao"
imprimir "descricaoOrgao: $descricaoOrgao"
imprimir "numeroUnidade: $numeroUnidade"
imprimir "descricaoUnidade: $descricaoUnidade"
imprimir "numeroFuncional: $numeroFuncional"
imprimir "descricaoFuncional: $descricaoFuncional"
imprimir "numeroProjAtiv: $numeroProjAtiv"
imprimir "descricaoProjAtiv: $descricaoProjAtiv"
imprimir "numeroNaturezaDespesa: $numeroNaturezaDespesa"
imprimir "descricaoNaturezaDespesa: $descricaoNaturezaDespesa"
imprimir "numeroRecurso: $numeroRecurso"
imprimir "descricaoRecurso: $descricaoRecurso"
imprimir "numeroEmpenho: $numeroEmpenho"
imprimir "valorEmpenho: $valorEmpenho"
imprimir "valorAnulacaoEmpenho: $valorAnulacaoEmpenho"
imprimir "totalA: $totalA"
imprimir "numeroEmLiquidacao: $numeroEmLiquidacao"
imprimir "dataEmLiquidacao: $dataEmLiquidacao"
imprimir "valorEmLiquidacao: $valorEmLiquidacao"
imprimir "valorAnulacaoEmLiquidacao: $valorAnulacaoEmLiquidacao"
imprimir "valorEmLiquidacoesAnteriores: $valorEmLiquidacoesAnteriores"
imprimir "totalB: $totalB"
imprimir "totalAB: $totalAB" 
imprimir "nomeCredor: $nomeCredor" 
imprimir "enderecoCredor: $enderecoCredor"
imprimir "cpfCnpjCredor: $cpfCnpjCredor" 
imprimir "cidadeCredor: $cidadeCredor" 
imprimir "ufCredor: $ufCredor" 

imprimir "banco: $banco"
imprimir "agencia: $agencia"
imprimir "conta: $conta"
imprimir "tipoConta: $tipoConta"
imprimir "telefone: $telefone"

imprimir "inscricaoEstadualCredor: $inscricaoEstadualCredor" 
imprimir "especificacaoEmLiquidacao: $especificacaoEmliquidacao"
imprimir "fonteRecursoEmpenho: $fonteRecursoEmpenho"
imprimir "valorGeral: $valorGeral"
imprimir "fundamentoLegal: $fundamentoLegal"
imprimir "modalidadeLicitacao: $modalidadeLicitacao" 
imprimir "contrato: $contrato" 
imprimir "numeroContrato: $numeroContrato"
imprimir "numeroAnoContrato: $numeroAnoContrato"
imprimir "totalRetencao: $totalRetencao"
imprimir "liquidoPagar: $liquidoPagar"
imprimir "----------------------------"
*/
	
	// inserindo linha dentro da fonte dinamica
	fonte.inserirLinha([
			tipoEmpenho : tipoEmpenho,
			numeroOrgao : numeroOrgao,
			descricaoOrgao : descricaoOrgao,
			numeroUnidade : numeroUnidade,
			descricaoUnidade : descricaoUnidade,
			numeroFuncional : numeroFuncional,
			descricaoFuncional : descricaoFuncional,
			numeroProjAtiv : numeroProjAtiv,
			descricaoProjAtiv : descricaoProjAtiv,
			numeroNaturezaDespesa : numeroNaturezaDespesa,
			descricaoNaturezaDespesa : descricaoNaturezaDespesa,
			numeroRecurso : numeroRecurso,
			descricaoRecurso : descricaoRecurso,
			numeroEmpenho : numeroEmpenho,
			valorEmpenho : valorEmpenho,
			valorAnulacaoEmpenho : valorAnulacaoEmpenho,
			totalA : totalA,
			numeroEmLiquidacao  : numeroEmLiquidacao,
			dataEmLiquidacao : dataEmLiquidacao,
			valorEmLiquidacao : valorEmLiquidacao,
			valorAnulacaoEmLiquidacao : valorAnulacaoEmLiquidacao,
			valorEmLiquidacoesAnteriores : valorEmLiquidacoesAnteriores,
			totalB : totalB,
			totalAB : totalAB,
			nomeCredor : nomeCredor,
			enderecoCredor : enderecoCredor,
			cpfCnpjCredor : cpfCnpjCredor,
			cidadeCredor : cidadeCredor,
			ufCredor : ufCredor,
			banco :banco,
			agencia : agencia,
			conta : conta,
			tipoConta : tipoConta,
			telefone : telefone,
			inscricaoEstadualCredor : inscricaoEstadualCredor,
			especificacaoEmliquidacao : especificacaoEmliquidacao,
			fonteRecursoEmpenho : fonteRecursoEmpenho,
			valorGeral : valorGeral,
			fundamentoLegal : fundamentoLegal,
			modalidadeLicitacao : modalidadeLicitacao,
			contrato : contrato,
			numeroContrato : numeroContrato,
			numeroAnoContrato : numeroAnoContrato,
    		listaAssinaturas : listaAssinaturas,
            siaficIdentificacao : siaficIdentificacao
	]);	
}


def getValorAnteriorEmLiquidacao(idEntidade, idEmpenho, idEmLiquidacao, dataEmLiquidacao){

  fonteEmliquidacoesEmpenhos = Dados.contabilidade.v1.emliquidacoesEmpenhos;
  fonteEmliquidacoesEmpenhosAnulacoes = Dados.contabilidade.v1.anulacoes.emliquidacoesEmpenhos;

  valorAnterior = 0.0
  listEmLiq = []
  
  filtroEmliquidacoesEmpenhos = "entidade.id = $idEntidade and empenho.id = $idEmpenho and id != $idEmLiquidacao and data <= $dataEmLiquidacao"

  dadosEmLiquidacaoAnterior = fonteEmliquidacoesEmpenhos.busca(campos: "id, data, valor", criterio: filtroEmliquidacoesEmpenhos).each{ itemEmLiquidacao ->
    valorAnterior += itemEmLiquidacao.valor
    listEmLiq << itemEmLiquidacao.id
  }

  filtroEmliquidacoesEmpenhos = ""
  if(listEmLiq.size() > 0){

    filtroEmliquidacoesEmpenhos = "anulacao.entidade.id = $idEntidade and emLiquidacao.id in (${listEmLiq.join(', ')})"

    dadosEmliquidacoesEmpenhosAnulado = fonteEmliquidacoesEmpenhosAnulacoes.busca(campos: "anulacao.valor", criterio: filtroEmliquidacoesEmpenhos).each{ itemEmliquidacoesEmpenhos ->
      valorAnterior -= itemEmliquidacoesEmpenhos.anulacao.valor
    }
  
  }

  retornar valorAnterior  
}

// retornar fonte de dados
retornar fonte