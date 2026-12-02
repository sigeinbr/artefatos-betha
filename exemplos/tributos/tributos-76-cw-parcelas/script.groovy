// Definição do contexto
idServico = 76;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/parcelas/salvar';
MAX = 100;

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdParcelas = Dados.cidadaoweb.v1.parcelasCw;
fdParcelasReceitas = Dados.cidadaoweb.v1.parcelasReceitasCw;
fdMoeda = Dados.cidadaoweb.v1.moedasCw;

// Configuração da integração
config = fdConfig.busca();
configDisponivel = "N";
configAuth = nulo;

percorrer(config)  {
    configDisponivel = item.disponivel;
    configAuth = item.autorizacao;
}

se(configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
    imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível."; 
} senao {

    // Controle de integração
    controle = fdControle.busca(criterio:"servico = " + idServico);
    controleId = nulo;
    dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
    
    percorrer(controle) {
        controleId = item.id;
        dhUltimoRegistro = item.dhUltimaIntegracao;
        se(dhUltimoRegistro == nulo) {
            dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
        }
    }
  
  	// Consulta na fonte de dados e montagem dos lotes
  dados = fdParcelas.busca(criterio: "dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao");
  
  quantidadeRegistros = dados.size();
  
  imprimir "quantidadeRegistros -> $quantidadeRegistros";
  
  loteVazio = true;
  lote = [];
  receitaPai = nulo;
  codReceitaPai = nulo;
  codOrig = nulo;
  codOrigPai = nulo;
  subReceitas = nulo;
  moeda = nulo;
  
  percorrer(fdMoeda.busca(criterio:"corrente = 'S'")){
		moeda = [codMoeda: item.id,
                 corrente: item.corrente,
                 nome: item.nome,
                 sigla: item.sigla];
  }
  dados.eachWithIndex { dado, index ->
    loteVazio = false;
    dhUltimoRegistro = dado.dhOperacao
	
	codReceitaPai = dado.receita.idPai?:nulo;
    codOrig = dado.receita.codReceita?:nulo;
    codOrigPai = dado.receita.codReceitaPai?:nulo;
	
	//popula a Receita pai (
	receitaPai = [codReceita: dado.receita.id,
				  codReceitaPai: codReceitaPai,
				  codOrig: codOrig,
				  codOrigPai: codOrigPai,
				  nome: dado.receita.descricao,
				  abreviatura: dado.receita.abreviatura,
				  tipoReceita: dado.receita.tipoCadastro,
				  impTaxa: dado.receita.classificacao	
				 ];
				 
	//subReceitas
	subReceitas = [];
    percorrer(fdParcelasReceitas.busca(criterio:"iParcela = " + dado.id)){
		//receita	
		receita = [codReceita: item.subReceita.id,
				   codReceitaPai: item.subReceita.idPai?:nulo,
				   codOrig: item.subReceita.codReceita?:nulo,
				   codOrigPai: item.subReceita.codReceitaPai?:nulo,
				   nome: item.subReceita.descricao,
				   abreviatura: item.subReceita.abreviatura,
				   tipoReceita: item.subReceita.tipoCadastro,
				   impTaxa: item.subReceita.classificacao	
				  ];
				  
    	subReceita = [ 
					  subReceita: receita,
					  dividir: item.dividir,
					  vlDesconto: item.vlDesconto					  
        			 ];
      
      	subReceitas << subReceita;
    }
	
    
    registro = [token: dado.id,
                iAnos: dado.iAno,
				iConfigs: dado.iConfig,
				iParcelas: dado.iParcela,				
				nomeParc: dado.nomeParc,
				unica: dado.unica,
				dtVencto: dado.dtVencto.format("yyyy-MM-dd"),
				vlDesconto: 0,
				vlMultiplicador: 1,
				vlDivisor: 1,
				ordemImpressao: dado.ordemImpressao,
				codCompetencia: dado.codCompetencia,
				descCompetencia: dado.descCompetencia,
				receita: receitaPai?:nulo,
				receitas: subReceitas?:nulo,
				moeda: moeda?:nulo
				];
  
    lote << registro;
    se((index > 0 && index % MAX == 0) || quantidadeRegistros <= index + 1) {
      servico = Http.servico(urlServico);
      servico.cabecalho('Content-Type', 'application/json');
      servico.cabecalho('Authorization', 'Basic ' + configAuth);
      
      resposta = servico.POST(lote, Http.JSON);
      sucesso = false;
      se(resposta.ehJson()) {
        json = resposta.json();
        sucesso = json.success;
      }
      
      se(sucesso) {
        controleAtualizado = [id: controleId,
                              servico: idServico,
                              dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")];
        fdControle.atualiza(conteudo: controleAtualizado);
        
        imprimir 'Integração realizada com sucesso.';
        imprimir 'Controle: ' + controleAtualizado;
        imprimir 'Resposta: ' + resposta.conteudo();
        lote = [];
      } senao {    
        imprimir 'Falha ao realizar a integração [status: ' + resposta.codigo() + '].';
        imprimir 'Resposta: ' + resposta.conteudo();
      } 
  	}
  }
  
 // Integração dos dados
  se(loteVazio) {
    imprimir "Não foram encontrados dados para envio."; 
  }
}