// Definição do contexto
idServico  = 18;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/itbis/salvar';
MAX = 10;

//Configuração das fontes de dados
fdConfig       = Dados.cidadaoweb.v1.configIntegracoes;
fdControle     = Dados.cidadaoweb.v1.controleIntegracoes;
fdItbis        = Dados.cidadaoweb.v1.itbisCw;
fdImoveisCw    = Dados.cidadaoweb.v1.imoveisCw;
fdMotivos 	   = Dados.cidadaoweb.v1.motivosCw;
fdItbisImoveis = Dados.cidadaoweb.v1.itbisImoveisCw;
fdCartorios    = Dados.tributos.v2.cartorios;

// Configuração da integração
config 			 = fdConfig.busca(primeiro: true);
configDisponivel = config?.disponivel;
configAuth 		 = config?.autorizacao;

totalEnviado = 0;

enviarLote = { lote, controleIdParam, dhUltimoRegistroParam ->
  servico = Http.servico(urlServico);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('Authorization', 'Basic ' + configAuth);

  resposta = servico.POST(lote, Http.JSON);
  sucesso  = false;

  se (resposta.ehJson()) {
    json    = resposta.json();
    sucesso = json.success;
  }

  se (sucesso) {
    controleAtualizado = [
      id                : controleIdParam,
      servico           : idServico,
      dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")
    ];
    controle = fdControle.atualiza(conteudo: controleAtualizado);

    imprimir 'Integração realizada com sucesso.';
    imprimir 'Controle: ' + controleAtualizado;
    imprimir 'Resposta: ' + resposta.conteudo();

    se (controleId == nulo || controleId == 0){
        controle         = fdControle.busca(criterio: "servico = " + idServico);
    
        percorrer(controle) {
          controleId       = item.id;
        }     
    }      
  } senao {
    imprimir '-------------------lote com erro----------------------------------';
    imprimir lote;
    imprimir '-------------------lote com erro----------------------------------';
    imprimir 'Falha ao realizar a integração [status: ' + resposta.codigo() + '].';
    imprimir 'Resposta: ' + resposta.conteudo();
  }
  servico.close();
}

se (configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {
  
  // Controle de integração
  controle         = fdControle.busca(criterio: "servico = " + idServico);
  controleId       = nulo;
  dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
  
  percorrer(controle) {
    controleId       = item.id;
    dhUltimoRegistro = item.dhUltimaIntegracao;
    se (dhUltimoRegistro == nulo) {
      dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
    }
    se (dhUltimoRegistro > Datas.hoje()) {
      dhUltimoRegistro = Datas.hoje();
    }
  }
  
  imprimir "Enviando registros a partir de $dhUltimoRegistro";
  
  // Consulta na fonte de dados e montagem dos lotes
  dados = fdItbis.busca(criterio: "dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao,id");
  
  loteVazio = true;
  lote 		= [];
  
  percorrer(dados) { dado, index ->
  	loteVazio        = false;
    dhUltimoRegistro = dado.dhOperacao;
    imoveisItbis 	 = [];
    situacao 		 = nulo;
    desativado 		 = nulo;
    tipoPessoa 		 = nulo;
    Cartorio 		 = nulo;
    Motivo 			 = nulo;
    idMotivos 		 = nulo;
    cpf				 = nulo;
    cnpj			 = nulo; 
    percAVista 		 = nulo;
    percOutros 		 = nulo;
    percFinanciado   = nulo;
    dtArrematacao 	 = nulo;
    Responsavel 	 = nulo;    
    
    //Começa montando os dados dos imóveis do Itbi
    dadosImoveis = fdItbisImoveis.busca(criterio: "idTransfImoveis = " + dado.id, ordenacao: "dhOperacao, id");
    
    percorrer(dadosImoveis) { dadoImovel ->     
      
      Comprador  = nulo;
      Vendedor 	 = nulo;
      imovelItbi = nulo;
      codImovel  = nulo;      
      
      dadosImoveisCw = fdImoveisCw.busca(criterio: "id = " + dadoImovel.idImoveis);
      
      percorrer (dadosImoveisCw) { itemImoveisCw ->        
        codImovel = itemImoveisCw.idImovel;      
      }      
                  
      se (idMotivos == nulo){
      	idMotivos 	   = dadoImovel.idMotivos;
        percAVista 	   = dadoImovel.percAVista;
        percOutros     = dadoImovel.percOutros;
        percFinanciado = dadoImovel.percFinanciado;
        dtArrematacao  = dadoImovel.dtArrematacao.format("yyyy-MM-dd");
        
 		se (dtArrematacao == '1800-01-01'){
        	dtArrematacao = nulo;
        }

        dadosMotivos = fdMotivos.busca(criterio: "id = " + idMotivos);
        
        percorrer(dadosMotivos) { dadoMotivo ->
          Motivo = [codMotivo : dadoMotivo.id,
                    descricao : dadoMotivo.descricao,
                    tipo      : dadoMotivo.tipo
          ];        
        } 
                           
        se(dadoImovel.idCartorios != nulo && dadoImovel.idCartorios > 0){
          dadosCartorio = fdCartorios.busca(criterio: "id = " + dadoImovel.idCartorios);
          
          percorrer(dadosCartorio) { dadoCartorio ->
                                    
            tipoPessoa = dadoCartorio.tipoPessoa.valor.esquerda(1)
            situacao   = dadoCartorio.situacao;              
              
            se (tipoPessoa == 'J') {
              cnpj = dadoCartorio.cpfCnpj;
            }senao{
           	  cpf  = dadoCartorio.cpfCnpj;
            }
                                    
            se (situacao.valor == 'DESATIVADO'){
              desativado = 'S';
            }senao{
              desativado = 'N';
            }
            
            Cartorio = [
                cnpj      : cnpj ?: nulo, 
                cpf       : cpf  ?: nulo,
                desativado: desativado,
                iPessoas  : dadoCartorio.codigo,
                nome      : dadoCartorio.nome,
                tipoPessoa: tipoPessoa 
            ];
          }
        }
      }
          

      Comprador = [
          iPessoas  : dadoImovel.pessoaComprador.idPessoas,
          nome      : dadoImovel.pessoaComprador.nome,
          tipoPessoa: dadoImovel.pessoaComprador.tipoPessoa,
          cpf       : dadoImovel.pessoaComprador.cpf        ?: nulo,
          cnpj      : dadoImovel.pessoaComprador.cnpj       ?: nulo,
          desativado: dadoImovel.pessoaComprador.desativado ?: nulo
      ];
      
      Vendedor = [
          iPessoas  : dadoImovel.pessoaVendedor.idPessoas,
          nome      : dadoImovel.pessoaVendedor.nome,
          tipoPessoa: dadoImovel.pessoaVendedor.tipoPessoa,
          cpf       : dadoImovel.pessoaVendedor.cpf        ?: nulo,
          cnpj      : dadoImovel.pessoaVendedor.cnpj       ?: nulo,
          desativado: dadoImovel.pessoaVendedor.desativado ?: nulo
      ];
      
      imovelItbi = [
      	areaConstrucao: dadoImovel.vlAreaConstruida,
        areaTerr      : dadoImovel.vlAreaTerreno,
        compradorDto  : Comprador,
        iImoveis      : codImovel,
        inscricaoIncra: dadoImovel.inscricaoIncra ?: nulo,
        percVendido   : dadoImovel.percVenda,
        vendedorDto   : Vendedor,
        vlCons        : dadoImovel.vlVenalConstruidoUnidade,
        vlDeclarado   : dadoImovel.vlDeclarado,
        vlFinanc      : dadoImovel.vlFinanciado,
        vlOutros      : dadoImovel.vlOutros,
        vlTerr        : dadoImovel.vlVenalTerritorialUnidade,
        valorAvista   : dadoImovel.vlVendaAVista
      ];
      
      imoveisItbis << imovelItbi;
    }
    
    se (dado.pessoa.id > 0 && dado.pessoa != nulo) {
      Responsavel = [
        iPessoas  : dado.pessoa.idPessoas,
        nome      : dado.pessoa.nome,
        tipoPessoa: dado.pessoa.tipoPessoa,
        cpf       : dado.pessoa.cpf        ?: nulo,
        cnpj      : dado.pessoa.cnpj       ?: nulo,
        desativado: dado.pessoa.desativado ?: nulo
      ];
    }
        
    
    registro = [
    token 		  : dado.id,
    iItbis        : dado.id,
    codOrig       : dado.idTransfImoveis,
    iAnos 		  : dado.ano,
    responsavelDto: Responsavel     ?: nulo,
    aliqFinanc 	  : percFinanciado,
    aliqNormal    : percAVista,
    aliqOutra     : percOutros,
    cartorioDto   : Cartorio,
    itbiRural     : dado.rural,
    processo      : dado.processo   ?: nulo,
    comentario    : dado.comentario ?: nulo,
    situacao      : dado.situacao,
    isento	      : dado.isento		?: nulo,
    imoveis 	  : imoveisItbis,
    dtArremate    : dtArrematacao   ?: nulo,
    motivoDto 	  : Motivo,
    cartorioDto   : Cartorio 
    ];

    lote << registro;
    imprimir "Registro: $index - Id: $dado.id";

    se (index > 0 && index % MAX == 0) {
      enviarLote(lote, controleId, dhUltimoRegistro);
      totalEnviado += lote.size();
      lote = [];
    }
  }

  enviarLote(lote, controleId, dhUltimoRegistro);
  totalEnviado += lote.size();

  imprimir "Quantidade total de registros enviados ao CW: " + totalEnviado;

  // Integração dos dados
  se (loteVazio) {
    imprimir "Não foram encontrados dados para envio.";
  }
}
