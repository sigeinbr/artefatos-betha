//Atualizado em 09/09/2022 com base no DEV-456 por Pedro Correa

// funcaoFormatar

formatarCpfCnpj = { tipo,cnpjCpf -> 
  numeroFormatado = ""
  se(tipo == 'FISICA'){
    numeroFormatado += cnpjCpf.esquerda(3) + ".";
    numeroFormatado += cnpjCpf.subTexto(3,3) + ".";
    numeroFormatado += cnpjCpf.subTexto(6,3) + "-";
    numeroFormatado += cnpjCpf.subTexto(9,2) 
  }senao{
    numeroFormatado += cnpjCpf.esquerda(2) + ".";
    numeroFormatado += cnpjCpf.subTexto(2,3) + ".";
    numeroFormatado += cnpjCpf.subTexto(5,3) + "/";
    numeroFormatado += cnpjCpf.subTexto(8,4)  + "-";
    numeroFormatado += cnpjCpf.subTexto(12,2);
  }
  
  retornar numeroFormatado
}

retirarCaracteres = { texto -> 
  texto = texto.expressao(~/[à|á|ã]/).substituirPor("a")
  .expressao(~/[Á|Ã|À]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
  retornar texto
}

// CRIANDO O ESQUEMA DA FONTE DE DADOS DINAMICA E CRIANDO A FONTE DINAMICA
esquema = [
  idPacote:                      Esquema.inteiro,
  idCredor:                      Esquema.inteiro,
  bancoEntidade:                 Esquema.caracter,
  agenciaEntidade:               Esquema.caracter,
  contaCorrenteEntidade:         Esquema.caracter,
  contadorRegistrosPacote:       Esquema.inteiro,
  valorTotalPacote:              Esquema.numero,
  dataPacotePagamento:           Esquema.caracter,
  numeroPacotePagamentos:        Esquema.inteiro,
  credorNome:                Esquema.caracter,
  exercicioDocumento:        Esquema.inteiro,
  numeroDocumento:           Esquema.inteiro,
  tipoDocumento:             Esquema.caracter,
  numeroDocumentoFormatado:  Esquema.caracter,
  numeroDocumentoPagamento:  Esquema.inteiro,
  dataDocumento:             Esquema.caracter,
  valorDocumentoPagamento:   Esquema.numero,
  dataPacotePagamento:       Esquema.caracter,
  bancoCredor:               Esquema.caracter,
  agenciaCredor:             Esquema.caracter,
  contaCredor:               Esquema.caracter,
  credorCnpjCpf:             Esquema.caracter ,
  transacaoFinanceira:       Esquema.caracter ,
  descricaoPacote:           Esquema.caracter ,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome:        Esquema.caracter,
      cpf:         Esquema.caracter,
      funcao:      Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];


fonteDinamica = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS RELATÓRIO*/
gerarConteudoRelatorio = true;
entidades              = parametros.entidade?.valor?:nulo;
dataInicio             = parametros.dataInicio?.valor?:nulo;
dataFim                = parametros.dataFim?.valor?:nulo;
pacotesPagamentos      = parametros.pacotes?.valor?:nulo;
p_assinatura           = parametros.p_assinatura.valor?:nulo;
idsPacotes             = parametros.id.selecionados.valor;
ehAmbienteSistema      = true;

// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(idsPacotes[0]) == 0){
  ehAmbienteSistema = false; // informo que o relatório  não será emitido pelo ambiente;
}senao{
  idsPacotes = idsPacotes.join(",");
}



/*  FIM PARAMETROS  */

/*FONTE DE DADOS*/

dadosPacotes   = Dados.contabilidade.v1.pacotesPagamentos
dadosVinculoLiq= Dados.contabilidade.v1.pagamentosVinculosLiquidacoes
dadosvencEmp   = Dados.contabilidade.v1.vencimentos
dadosPagEmp    = Dados.contabilidade.v1.documentosPagamentos.empenhos
dadosPagSub    = Dados.contabilidade.v1.documentosPagamentos.subempenhos
dadosPagDespex = Dados.contabilidade.v1.documentosPagamentos.despesasExtras
dadosEndereco  = Dados.contabilidade.v1.enderecos
dadosEntidades = Dados.suite.licenciamento.v1.entidades
dadosContas    = Dados.contabilidade.v1.contasBancariasEntidades
dadosDevolucaoReceita = Dados.contabilidade.v1.documentosPagamentos.devolucoesReceitas

mapaRegistros  = [:]

//VERIFICA OS DADOS DO PACOTE DE PAGAMENTO
camposConfig  = "id,numero,data,descricao,";
camposConfig += "entidade(id,cnpj,nome),"; 
camposConfig += "contaBancariaEntidade(id,descricao),";
camposConfig += "contaBancariaEntidade.conta.banco(nome,numeroBanco),";
camposConfig += "contaBancariaEntidade.conta.agencia(numeroAgencia,digitoAgencia,nome),";
camposConfig += "contaBancariaEntidade.conta(numero,digito,tipo),";
camposConfig += "transacaoFinanceiraExercicio.transacaoFinanceira.tipo";


se(ehAmbienteSistema == true){
  criteriosConfig = "id in ($idsPacotes)";
}senao{
  criteriosConfig = "";
  se(entidades != nulo){ criteriosConfig+= "entidade.id = $entidades"}
  se(pacotesPagamentos != nulo){
    se(criteriosConfig != ""){criteriosConfig+=  " and "}
    criteriosConfig += "numero in ($pacotesPagamentos)";
  }
  se(dataInicio != nulo && dataFim != nulo){
    se(criteriosConfig != ""){criteriosConfig+=  " and "}
    dataInicio = dataInicio.formatar('yyyy-MM-dd');
    dataFim = dataFim.formatar('yyyy-MM-dd');
    criteriosConfig += "data >= $dataInicio and data <= $dataFim";
  }
  se(criteriosConfig == ""){
    gerarConteudoRelatorio = false
  }    
}
imprimir criteriosConfig
entidadeAux = ""
idsPacotesAux = [] ; // lista auxiliar contendo os ids dos pacotes de pagamentos;

se(gerarConteudoRelatorio){ // vamos gerar dados apenas se tivermos os dados dos parametros corretamente 
  
  dadosPacotesPagamento = []; // lista para guardar os dados do pacote;
  percorrer(dadosPacotes.busca(campos:camposConfig, criterio: criteriosConfig )){
    idsPacotesAux << item.id;
    entidadeAux = item.entidade.id; 
    
    pCnpjEntidade        = item.entidade.cnpj;
    pAgenciaEntidade     = item.contaBancariaEntidade.conta.agencia.numeroAgencia;
    pDigAgenciaEntidade  = item.contaBancariaEntidade.conta.agencia?.digitoAgencia?:nulo;
    pNomeAgenciaEntidade = item.contaBancariaEntidade.conta.agencia?.nome?:nulo;
    pContaEntidade       = item.contaBancariaEntidade.conta?.numero?:nulo;
    pDigContaEntidade    = item.contaBancariaEntidade.conta?.digito?:nulo;  
    pNomeEntidade        = item.entidade.nome;   
    pIdEntidade          = item.entidade.id;
    pNumeroPacote        = item.numero;
    pContaBancariaId     = item.contaBancariaEntidade.id;
    pTipoContaEntidade   = item.contaBancariaEntidade.conta?.tipo?:nulo;
    dataPagamento        = item.data.formatar('dd/MM/yyyy');
    pDescricaoConta      = item.contaBancariaEntidade?.descricao?:nulo;
    pBanco               = "$item.contaBancariaEntidade.conta.banco.numeroBanco - " + item.contaBancariaEntidade.conta.banco.nome
    transacaoFinanceira  = item.transacaoFinanceiraExercicio.transacaoFinanceira.tipo
    descricaoPacote      = item.descricao
    
    se(pDigAgenciaEntidade != nulo){ pAgenciaEntidade += " - $pDigAgenciaEntidade"; }
    se(pNomeAgenciaEntidade != nulo){ pAgenciaEntidade += " | $pNomeAgenciaEntidade |"; }
    se(pDigContaEntidade != nulo){pContaEntidade += " - $pDigContaEntidade"}
    se(pDescricaoConta != nulo){ pContaEntidade += " | $pDescricaoConta |" }
    
    //Seta variáveis com "" caso estejam nulas
    se (!pCnpjEntidade)        {pCnpjEntidade         = "" }  
    se (!pAgenciaEntidade)     {pAgenciaEntidade      = "" }  
    se (!pDigAgenciaEntidade)  {pDigAgenciaEntidade   = " "} //Já seta vazio para exibição
    se (!pContaEntidade)       {pContaEntidade        = "" }
    se (!pDigContaEntidade)    {pDigContaEntidade     = " "} //Já seta vazio para exibição
    se (!pNomeEntidade)        {pNomeEntidade         = "" }  
    se (!pNumeroPacote)        {pNumeroPacote         = "" }  
    se (!pTipoContaEntidade)   {pTipoContaEntidade    = "" }
    
    pNomeEntidade = pNomeEntidade
    idCredor = 0;
    
    dadosPacotesPagamento << [
      idPacote:               item.id,
      cnpjEntidade:           pCnpjEntidade,
      bancoEntidade:          pBanco,
      agenciaContaEntidade:   pAgenciaEntidade,
      contaEntidade:          pContaEntidade,
      nomeEntidade:           pNomeEntidade,
      idEntidade:             pIdEntidade,
      numeroPacotePagamentos: pNumeroPacote,
      idContaEntidade:        pContaBancariaId,
      tipoContaEntidade:      pTipoContaEntidade,
      dataPacotePagamento:    dataPagamento,
      transacaoFinanceira:    transacaoFinanceira,
      descricaoPacote:        descricaoPacote
    ]
  }
  
  // convertendo a lista de pacotes auxiliar para uma string de ids separada por virgula
  idsPacotesAux = idsPacotesAux.sort{it};
  idsPacotesAux = idsPacotesAux.join(",");
  
  //ASSINATURAS
  
  p_assinatura = nulo;
  assinaturaAux = nulo;
  
  
  // primeiro tentamos achar uma assinatura que atenda as condições abaixo
  se(entidades == nulo){ 
    criterioAssinatura = "entidade.id = $entidadeAux";
    se((entidadeAux == nulo)||entidadeAux == "" ){gerarConteudoRelatorio = false} 
  }senao{
    criterioAssinatura = "entidade.id = $entidades";
  }
  
  
  se(gerarConteudoRelatorio){
    
    percorrer(Dados.contabilidade.v1.assinatura.busca(campos:"grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio: criterioAssinatura)){
      // pega a primeira assinatura que ele achar para essa entidade;
      se(assinaturaAux == nulo ){assinaturaAux = item.grupoConfiguracaoAssinatura.id}
      // tenta achar alguma configuração com descrição de notas
      se(item.grupoConfiguracaoAssinatura.descricao.expressao(~/Nota/).encontrouPadrao() == true || 
         item.grupoConfiguracaoAssinatura.descricao.expressao(~/NOTA/).encontrouPadrao() == true || 
         item.grupoConfiguracaoAssinatura.descricao.expressao(~/Emp/).encontrouPadrao()  == true || 
         item.grupoConfiguracaoAssinatura.descricao.expressao(~/EMP/).encontrouPadrao()  == true){
        p_assinatura = item.grupoConfiguracaoAssinatura.id;
      }
    }
    
    listaAssinaturas = [];
    se (p_assinatura != nulo){
      se(entidades == nulo){ 
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinatura and entidade.id = $entidadeAux";
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinatura and entidade.id = $entidades";
      }
    }senao{
      se (assinaturaAux != nulo){
        se(entidades == nulo){ 
          criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinaturaAux and entidade.id = $entidadeAux";
        }senao{
          criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinaturaAux and entidade.id = $entidades";
        }
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0"
      }
    }
    
    // Caso o relatório seja emitido pela tela ou o parâmetro 'assinaturas' deixado nulo,
    // procura um grupo de assinaturas chamado 'Ordem Bancária' automaticamente.
    se(!parametros.p_assinatura.valor?:nulo){
      se(entidades == nulo){ 
        criteriosAssinantes = "grupoConfiguracaoAssinatura.descricao like 'Relação de Pagamentos%' and entidade.id = $entidadeAux";
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.descricao like 'Relação de Pagamentos%' and entidade.id = $entidades";
      }  
    }senao {
      se(entidades == nulo){ 
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $parametros.p_assinatura.valor and entidade.id = $entidadeAux";
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $parametros.p_assinatura.valor and entidade.id = $entidades";
      }      
    }
    
    fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
    camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
    ordenacaoAssinatura = "assinante.ordem asc"
    fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura,
                                                 criterio: criteriosAssinantes,
                                                 ordenacao: ordenacaoAssinatura);
    listaAssinaturas = [] 
    nome         = "";
    cpf              = "";
    funcao           = "";
    complemento      = "";
    
    percorrer(fonteAssinaturas){ assinatura ->         
      
      nome        = assinatura.assinante.nome;
      cpf         =  assinatura.assinante.cpfFormatado;
      funcao      = assinatura.assinante.funcao;
      complemento =  assinatura.assinante.complemento;
      
      listaAssinaturas << [
        nome:        assinatura.assinante.nome,
        cpf:         assinatura.assinante.cpfFormatado,
        funcao:      assinatura.assinante.funcao, 
        complemento: assinatura.assinante.complemento
      ];
      
    }
    /*FIM DAS ASSINATURAS*/
  }
}
se(idsPacotesAux.empty){ gerarConteudoRelatorio = false };
  
  
  se(gerarConteudoRelatorio){
    
    // DADOS DO PAGAMENTO DE EMPENHO
    
    camposConfig    = "pacote(id,numero,descricao)," 
    camposConfig    += "contaBancariaCredor.conta.banco(numeroBanco,nome)," 
    camposConfig    += "contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome),"
    camposConfig    += "contaBancariaCredor.conta(numero,digito,tipo),"
    camposConfig    += "documentoPagamento.documento.credor(nome,tipo),"
    camposConfig    += "documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposConfig    += "documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,"
    camposConfig    += "contaBancariaCredor.credor.id, documentoPagamento.documento.credor.id,"
    camposConfig    += "documentoPagamento(id,valor,codigoBarras,valorBaixa),"
    camposConfig    += "documentoPagamento.numeroCadastro.numero,"
    camposConfig    += "documentoPagamento.documento.exercicio.ano,"
    camposConfig    += "documentoPagamento.documento(numero,tipoDocumento,numeroSubdocumento,data),"
    camposConfig    += "contaBancariaEntidade.conta.banco.nome,contaBancariaEntidade.conta.agencia.numeroAgencia,"
    camposConfig    += "contaBancariaEntidade.conta.agencia.digitoAgencia,contaBancariaEntidade.conta.numero,contaBancariaEntidade.conta.digito"
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)"
    
    pEmpValor           = 0;
    valorTotalLote      = 0;
    numBanco            = 0;
    tipoCC              = ''
    ehTed               = '';
    tipoCredor          = ''
    cnpj                = ''
    cpf                 = ''
    loteServico         = 0;
    contaLinhaLote      = 0;
    nroSeq              = 0;
    nroDocEmpre         = 0;
    valor_empSemPonto   = 0;
    valor_totalSemPonto = 0;
    
    mapaPacotesPagamentos = [:];
    chavePacotePagamento  = [];
    
    
    percorrer(dadosPagEmp.busca(campos:camposConfig, criterio: criteriosConfig )){ pagEmp ->
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAuxEmp = dadosPacotesPagamento.find { item -> item.idPacote == pagEmp.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote:               pacoteAuxEmp.idPacote,
          cnpjEntidade:           pacoteAuxEmp.cnpjEntidade,
          bancoEntidade:          pacoteAuxEmp.bancoEntidade,
          agenciaContaEntidade:   pacoteAuxEmp.agenciaContaEntidade,
          contaEntidade:          pacoteAuxEmp.contaEntidade,
          nomeEntidade:           pacoteAuxEmp.nomeEntidade,
          idEntidade:             pacoteAuxEmp.idEntidade,
          numeroPacotePagamentos: pacoteAuxEmp.numeroPacotePagamentos,
          idContaEntidade:        pacoteAuxEmp.idContaEntidade,
          tipoContaEntidade:      pacoteAuxEmp.tipoContaEntidade,
          dataPacotePagamento:    pacoteAuxEmp.dataPacotePagamento,
          idCredor:				  pagEmp.documentoPagamento.documento.credor.id,
          idDocumento:		  	  pagEmp.documentoPagamento.id
        ];
      transacaoFinanceiraEmp = pacoteAuxEmp.transacaoFinanceira 
      descricaoPacoteEmp     = pacoteAuxEmp.descricaoPacote
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      
      // montando o banco referen a conta do credor
      bancoCredor += "$pagEmp.contaBancariaCredor.conta.banco.numeroBanco - " + pagEmp.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagEmp.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagEmp.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagEmp.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagEmp.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
        se(pagEmp.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagEmp.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }
      }
      // montando a conta do credor
      se(pagEmp.contaBancariaCredor.conta.numero){
        contaCredor += pagEmp.contaBancariaCredor.conta.numero;
        se(pagEmp.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagEmp.contaBancariaCredor.conta.digito";
        }
      }
      
      bancoItemPagamento   = pagEmp.contaBancariaEntidade.conta.banco.nome
      
      if(pagEmp.contaBancariaEntidade.conta.agencia.digitoAgencia){
        agenciaItemPagamento = pagEmp.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + pagEmp.contaBancariaEntidade.conta.agencia.digitoAgencia
      }else{
        agenciaItemPagamento = pagEmp.contaBancariaEntidade.conta.agencia.numeroAgencia 
      }
      contaItemPagamento   = pagEmp.contaBancariaEntidade.conta.numero + "-" +  pagEmp.contaBancariaEntidade.conta.digito
      
      if((transacaoFinanceiraEmp != "ORDEM_BANCARIA")&&(transacaoFinanceiraEmp != "DINHEIRO")){
        bancoCredor   = bancoItemPagamento
        agenciaCredor = agenciaItemPagamento
        contaCredor   = contaItemPagamento
      }
      
      cnpjCpfCredor = pagEmp.documentoPagamento.documento.credor.credorJuridica?.pessoaJuridica?.cnpj?:pagEmp.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote:          pagEmp.documentoPagamento.valorBaixa,
          idCredor:         		 pagEmp.documentoPagamento.documento.credor.id,
          credorNome:                pagEmp.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote:                  pagEmp.pacote.id,
          exercicioDocumento:        pagEmp.documentoPagamento.documento.exercicio.ano,
          numeroDocumento:           pagEmp.documentoPagamento.documento.numero,
          tipoDocumento:             pagEmp.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:  "$pagEmp.documentoPagamento.documento.numero/" + (pagEmp.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagEmp.documentoPagamento.numeroCadastro.numero,
          dataDocumento:             pagEmp.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:   pagEmp.documentoPagamento.valorBaixa,
          dataPacotePagamento:       pacoteAuxEmp.dataPacotePagamento,
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          transacaoFinanceira:       transacaoFinanceiraEmp,
          descricaoPacote:           descricaoPacoteEmp,
          credorCnpjCpf:             formatarCpfCnpj(pagEmp.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:  (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote:         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagEmp.documentoPagamento.valorBaixa),
          idCredor:         (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagEmp.documentoPagamento.documento.credor.id),
          credorNome:                pagEmp.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote:                   pagEmp.pacote.id,
          exercicioDocumento:         pagEmp.documentoPagamento.documento.exercicio.ano,
          numeroDocumento:            pagEmp.documentoPagamento.documento.numero,
          tipoDocumento:              "EMPENHO", //pagEmp.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:   "$pagEmp.documentoPagamento.documento.numero/" + (pagEmp.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:   pagEmp.documentoPagamento.numeroCadastro.numero,
          dataDocumento :             pagEmp.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:    pagEmp.documentoPagamento.valorBaixa,
          dataPacotePagamento:        pacoteAuxEmp.dataPacotePagamento,
          bancoCredor:                bancoCredor,
          agenciaCredor:              agenciaCredor,
          contaCredor:                contaCredor,
          transacaoFinanceira:        transacaoFinanceiraEmp,
          descricaoPacote:            descricaoPacoteEmp,
          credorCnpjCpf:              formatarCpfCnpj(pagEmp.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }
      
    }   
    
    // DADOS DO PAGAMENTO DE SUBEMPENHO
    
    camposConfig    = "pacote(id,numero,descricao)," 
    camposConfig    += "contaBancariaCredor.conta.banco(numeroBanco,nome)," 
    camposConfig    += "contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome),"
    camposConfig    += "contaBancariaCredor.conta(numero,digito,tipo),"
    camposConfig    += "documentoPagamento.documento.credor(nome,tipo),"
    camposConfig    += "documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposConfig    += "documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,"
    camposConfig    += "contaBancariaCredor.credor.id, documentoPagamento.documento.credor.id,"
    camposConfig    += "documentoPagamento(id,valor,codigoBarras,valorBaixa),"
    camposConfig    += "documentoPagamento.numeroCadastro.numero,"
    camposConfig    += "documentoPagamento.documento.exercicio.ano,"
    camposConfig    += "documentoPagamento.documento(numero,tipoDocumento,numeroSubdocumento,data),"
    camposConfig    += "contaBancariaEntidade.conta.banco.nome,contaBancariaEntidade.conta.agencia.numeroAgencia,"
    camposConfig    += "contaBancariaEntidade.conta.agencia.digitoAgencia,contaBancariaEntidade.conta.numero,contaBancariaEntidade.conta.digito"
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)"
    
    pEmpValor      = 0;
    valorTotalLote = 0;
    numBanco       = 0;
    tipoCC         = ''
    ehTed          = '';
    tipoCredor     = ''
    cnpj           = ''
    cpf            = ''
    loteServico    = 0;
    contaLinhaLote = 0;
    nroSeq         = 0;
    nroDocEmpre    = 0;
    valor_empSemPonto   = 0;
    valor_totalSemPonto = 0;
    
    percorrer(dadosPagSub.busca(campos:camposConfig, criterio: criteriosConfig )){ pagSub ->
      idCredor = pagSub.documentoPagamento.documento.credor.id;
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAuxSub = dadosPacotesPagamento.find { item -> item.idPacote == pagSub.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote:               pacoteAuxSub.idPacote,
          cnpjEntidade:           pacoteAuxSub.cnpjEntidade,
          bancoEntidade:          pacoteAuxSub.bancoEntidade,
          agenciaContaEntidade:   pacoteAuxSub.agenciaContaEntidade,
          contaEntidade:          pacoteAuxSub.contaEntidade,
          nomeEntidade:           pacoteAuxSub.nomeEntidade,
          idEntidade:             pacoteAuxSub.idEntidade,
          numeroPacotePagamentos: pacoteAuxSub.numeroPacotePagamentos,
          idContaEntidade:        pacoteAuxSub.idContaEntidade,
          tipoContaEntidade:      pacoteAuxSub.tipoContaEntidade,
          dataPacotePagamento:    pacoteAuxSub.dataPacotePagamento,
          idCredor:				  pagSub.documentoPagamento.documento.credor.id,
          idDocumento:		  	  pagSub.documentoPagamento.id
        ];
      
      transacaoFinanceiraSub = pacoteAuxSub.transacaoFinanceira 
      descricaoPacoteSub     = pacoteAuxSub.descricaoPacote
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      
      // montando o banco referen a conta do credor
      bancoCredor += "$pagSub.contaBancariaCredor.conta.banco.numeroBanco - " + pagSub.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagSub.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagSub.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagSub.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagSub.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
        se(pagSub.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagSub.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }
      }
      // montando a conta do credor
      se(pagSub.contaBancariaCredor.conta.numero){
        contaCredor += pagSub.contaBancariaCredor.conta.numero;
        se(pagSub.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagSub.contaBancariaCredor.conta.digito";
        }
      }
      
      bancoItemPagamento   = pagSub.contaBancariaEntidade.conta.banco.nome
      if(pagSub.contaBancariaEntidade.conta.agencia.digitoAgencia){
        agenciaItemPagamento = pagSub.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + pagSub.contaBancariaEntidade.conta.agencia.digitoAgencia
      }else{
        agenciaItemPagamento = pagSub.contaBancariaEntidade.conta.agencia.numeroAgencia 
      }
      contaItemPagamento   = pagSub.contaBancariaEntidade.conta.numero + "-" +  pagSub.contaBancariaEntidade.conta.digito
      
      if((transacaoFinanceiraSub != "ORDEM_BANCARIA")&&(transacaoFinanceiraSub != "DINHEIRO")){
        bancoCredor   = bancoItemPagamento
        agenciaCredor = agenciaItemPagamento
        contaCredor   = contaItemPagamento
      }     
      
      cnpjCpfCredor = pagSub.documentoPagamento.documento.credor.credorJuridica?.pessoaJuridica?.cnpj?:pagSub.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote :         pagSub.documentoPagamento.valorBaixa,
          idCredor :           pagSub.documentoPagamento.documento.credor.id,
          credorNome :              pagSub.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                pagSub.pacote.id,
          exercicioDocumento :      pagSub.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :         pagSub.documentoPagamento.documento.numero,
          tipoDocumento :           pagSub.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado: "$pagSub.documentoPagamento.documento.numero/" + (pagSub.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento: pagSub.documentoPagamento.numeroCadastro.numero,
          dataDocumento :           pagSub.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:  pagSub.documentoPagamento.valorBaixa,
          dataPacotePagamento:      pacoteAuxSub.dataPacotePagamento,
          bancoCredor:              bancoCredor,
          agenciaCredor:            agenciaCredor,
          contaCredor:              contaCredor,
          transacaoFinanceira:      transacaoFinanceiraSub,
          descricaoPacote:          descricaoPacoteSub,
          credorCnpjCpf :           formatarCpfCnpj(pagSub.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }senao{
        //aux = [];
        //aux = mapaPacotesPagamentos[chavePacotePagamento].registrosPacotePagamento
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:   (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagSub.documentoPagamento.valorBaixa),
          idCredor :         (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagSub.documentoPagamento.documento.credor.id),
          credorNome :            pagSub.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :               pagSub.pacote.id,
          exercicioDocumento :     pagSub.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :        pagSub.documentoPagamento.documento.numero,
          tipoDocumento :          pagSub.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado: "$pagSub.documentoPagamento.documento.numero/" + (pagSub.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagSub.documentoPagamento.numeroCadastro.numero,
          dataDocumento :          pagSub.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento: pagSub.documentoPagamento.valorBaixa,
          dataPacotePagamento:     pacoteAuxSub.dataPacotePagamento,
          bancoCredor:             bancoCredor,
          agenciaCredor:           agenciaCredor,
          contaCredor:             contaCredor,
          transacaoFinanceira:     transacaoFinanceiraSub,
          descricaoPacote:         descricaoPacoteSub,
          credorCnpjCpf :          formatarCpfCnpj(pagSub.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }
      
    }   
    
    /*DADOS DA DESPESA EXTRA*/
    
    camposConfig  = "pacote.id,"
    camposConfig += "documentoPagamento(valor,codigoBarras,id),"
    camposConfig += "documentoPagamento.documento.credor(nome,tipo),"
    camposConfig += "documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposConfig += "documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,"
    camposConfig += "contaBancariaCredor.credor.id, documentoPagamento.documento.credor.id, "
    camposConfig += "contaBancariaCredor.conta.tipo,"
    camposConfig += "contaBancariaCredor.conta.banco(numeroBanco,nome),"
    camposConfig += "contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome),"
    camposConfig += "contaBancariaCredor.conta(numero,digito),"
    camposConfig += "documentoPagamento.documento.numero,documentoPagamento.documento.exercicio.ano,"
    camposConfig += "documentoPagamento.documento.data,"
    camposConfig += "documentoPagamento.documento(numero,tipoDocumento,numeroSubdocumento,data),documentoPagamento.valorBaixa,"
    camposConfig += "contaBancariaEntidade.conta.banco.nome,contaBancariaEntidade.conta.agencia.numeroAgencia,"
    camposConfig += "contaBancariaEntidade.conta.agencia.digitoAgencia,contaBancariaEntidade.conta.numero,contaBancariaEntidade.conta.digito"
    
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)";
    
    pDespexValor   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    contaLinhaLote = 0;
    nroSeq      = 0;
    nroDocEmpre = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    
    
    percorrer(dadosPagDespex.busca(campos:camposConfig, criterio: criteriosConfig )) { pagDespex ->
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      se(!gerarConteudoRelatorio){parar();}
      
      pDespexValor   = pagDespex.documentoPagamento.valorBaixa;
      numBanco    = pagDespex.contaBancariaCredor.conta.banco.numeroBanco;
      tipoCC      = pagDespex.contaBancariaCredor.conta.tipo;
      ehTed       = 'N';
      tipoCredor  = pagDespex.documentoPagamento.documento.credor.tipo;
      cnpj        = pagDespex.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
      cpf         = pagDespex.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
      IdPagamento = pagDespex.documentoPagamento.id;
      idCredor    = pagDespex.documentoPagamento.documento.credor.id; //pagDespex.contaBancariaCredor.credor.id;
      codBarra    = pagDespex.documentoPagamento.codigoBarras;
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAuxDespex = dadosPacotesPagamento.find { item -> item.idPacote == pagDespex.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote :               pacoteAuxDespex.idPacote,
          cnpjEntidade :           pacoteAuxDespex.cnpjEntidade,
          bancoEntidade :          pacoteAuxDespex.bancoEntidade,
          agenciaContaEntidade:    pacoteAuxDespex.agenciaContaEntidade,
          contaEntidade :          pacoteAuxDespex.contaEntidade,
          nomeEntidade :           pacoteAuxDespex.nomeEntidade,
          idEntidade :             pacoteAuxDespex.idEntidade,
          numeroPacotePagamentos : pacoteAuxDespex.numeroPacotePagamentos,
          idContaEntidade :        pacoteAuxDespex.idContaEntidade,
          tipoContaEntidade :      pacoteAuxDespex.tipoContaEntidade,
          dataPacotePagamento :    pacoteAuxDespex.dataPacotePagamento,
          idCredor:				   idCredor,
          idDocumento:		  	   pagDespex.documentoPagamento.id
        ];
      
      transacaoFinanceiraDespex = pacoteAuxDespex.transacaoFinanceira 
      descricaoPacoteDespex     = pacoteAuxDespex.descricaoPacote
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      // montando o banco referen a conta do credor
      bancoCredor += "$pagDespex.contaBancariaCredor.conta.banco.numeroBanco - " + pagDespex.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagDespex.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagDespex.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagDespex.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagDespex.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
        se(pagDespex.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagDespex.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }
      }
      // montando a conta do credor
      se(pagDespex.contaBancariaCredor.conta.numero){
        contaCredor += pagDespex.contaBancariaCredor.conta.numero;
        se(pagDespex.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagDespex.contaBancariaCredor.conta.digito";
        }
      }
      
      bancoItemPagamento   = pagDespex.contaBancariaEntidade.conta.banco.nome
      if(pagDespex.contaBancariaEntidade.conta.agencia.digitoAgencia){
        agenciaItemPagamento = pagDespex.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + pagDespex.contaBancariaEntidade.conta.agencia.digitoAgencia
      }else{
        agenciaItemPagamento = pagDespex.contaBancariaEntidade.conta.agencia.numeroAgencia 
      }
      contaItemPagamento   = pagDespex.contaBancariaEntidade.conta.numero + "-" +  pagDespex.contaBancariaEntidade.conta.digito
      
      if((transacaoFinanceiraDespex != "ORDEM_BANCARIA")&&(transacaoFinanceiraDespex != "DINHEIRO")){
        bancoCredor   = bancoItemPagamento
        agenciaCredor = agenciaItemPagamento
        contaCredor   = contaItemPagamento
      }      
      
      cnpjCpfCredor = pagDespex.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj?:pagDespex.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      registrosPagamentos = [];
      
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote :         pagDespex.documentoPagamento.valorBaixa,
          idCredor :           pagDespex.documentoPagamento.documento.credor.id,
          credorNome :               pagDespex.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                 pagDespex.pacote.id,
          exercicioDocumento :       pagDespex.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :          pagDespex.documentoPagamento.documento.numero,
          tipoDocumento :            pagDespex.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado: "$pagDespex.documentoPagamento.documento.numero/" + (pagDespex.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagDespex.documentoPagamento.numeroCadastro.numero,
          dataDocumento :            pagDespex.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:   pagDespex.documentoPagamento.valorBaixa,
          dataPacotePagamento:       pacoteAuxDespex.dataPacotePagamento,
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          transacaoFinanceira:       transacaoFinanceiraDespex,
          descricaoPacote:           descricaoPacoteDespex,
          credorCnpjCpf :            formatarCpfCnpj(pagDespex.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:   (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagDespex.documentoPagamento.valorBaixa),
          idCredor :               (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagDespex.documentoPagamento.documento.credor.id),
          credorNome :            pagDespex.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :              pagDespex.pacote.id,
          exercicioDocumento :    pagDespex.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :       pagDespex.documentoPagamento.documento.numero,
          tipoDocumento :         pagDespex.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:"$pagDespex.documentoPagamento.documento.numero/" + (pagDespex.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagDespex.documentoPagamento.numeroCadastro.numero,
          dataDocumento :         pagDespex.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:pagDespex.documentoPagamento.valorBaixa,
          dataPacotePagamento:    pacoteAuxDespex.dataPacotePagamento,
          bancoCredor:            bancoCredor,
          agenciaCredor:          agenciaCredor,
          contaCredor:            contaCredor,
          transacaoFinanceira:    transacaoFinanceiraDespex,
          descricaoPacote:        descricaoPacoteDespex,
          credorCnpjCpf :         formatarCpfCnpj(pagDespex.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }  
    } // fim do percorrer pagDespex
    
    
    camposConfig  = "pacote(id, numero, descricao, data),"
    camposConfig  += "documentoPagamento(numeroCadastro(numero),valor,valorBaixa,exercicio.ano, documento(exercicio.ano,data,credor(tipo,nome, credorFisica(pessoaFisica(cpf), credor(nome)), credorJuridica(pessoaJuridica(cnpj)), id)), codigoBarras, id), id, contaBancariaCredor(conta(banco(numeroBanco,nome), tipo, agencia(nome,numeroAgencia, digitoAgencia), numero, digito)),";
    camposConfig += "contaBancariaEntidade.conta.banco.nome,contaBancariaEntidade.conta.agencia.numeroAgencia,"
    camposConfig += "contaBancariaEntidade.conta.agencia.digitoAgencia,contaBancariaEntidade.conta.numero,contaBancariaEntidade.conta.digito"
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)";
    
    vlDevReceita   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    contaLinhaLote = 0;
    nroSeq      = 0;
    nroDocEmpre = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    imprimir "criteriosConfig: $criteriosConfig"
    percorrer(dadosDevolucaoReceita.busca(campos:camposConfig, criterio: criteriosConfig )) { pagDevReceita ->
      imprimir "pagDevReceita: " + pagDevReceita
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      se(!gerarConteudoRelatorio){parar();}
      vlDevReceita = pagDevReceita?.documentoPagamento?.valor?:0.00;
      numBanco    = pagDevReceita?.contaBancariaCredor?.conta?.banco?.numeroBanco?:0;
      tipoCC      = pagDevReceita?.contaBancariaCredor?.conta?.tipo?:"";
      ehTed       = 'N';
      tipoCredor  = pagDevReceita.documentoPagamento.documento.credor.tipo;
      cnpj        = pagDevReceita.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
      cpf         = pagDevReceita.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
      idPagamento = pagDevReceita.documentoPagamento.id;
      idCredor    = pagDevReceita.contaBancariaCredor.credor.id;
      codBarra    = pagDevReceita.documentoPagamento.codigoBarras;      
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAuxDevReceita = dadosPacotesPagamento.find { item -> item.idPacote == pagDevReceita.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote :               pacoteAuxDevReceita.idPacote,
          cnpjEntidade :           pacoteAuxDevReceita.cnpjEntidade,
          bancoEntidade :          pacoteAuxDevReceita.bancoEntidade,
          agenciaContaEntidade:    pacoteAuxDevReceita.agenciaContaEntidade,
          contaEntidade :          pacoteAuxDevReceita.contaEntidade,
          nomeEntidade :           pacoteAuxDevReceita.nomeEntidade,
          idEntidade :             pacoteAuxDevReceita.idEntidade,
          numeroPacotePagamentos : pacoteAuxDevReceita.numeroPacotePagamentos,
          idContaEntidade :        pacoteAuxDevReceita.idContaEntidade,
          tipoContaEntidade :      pacoteAuxDevReceita.tipoContaEntidade,
          dataPacotePagamento :    pacoteAuxDevReceita.dataPacotePagamento,
          idCredor:				   idCredor,
          idDocumento:		  	 pagDevReceita.documentoPagamento.id
        ];
      transacaoFinanceiraDevReceita = pacoteAuxDevReceita.transacaoFinanceira 
      descricaoPacoteDevReceita    = pacoteAuxDevReceita.descricaoPacote
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      // montando o banco referen a conta do credor
      bancoCredor += "$pagDevReceita.contaBancariaCredor.conta.banco.numeroBanco - " + pagDevReceita.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagDevReceita.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagDevReceita.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagDevReceita.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagDevReceita.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
        se(pagDevReceita.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagDevReceita.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }
      }
      // montando a conta do credor
      se(pagDevReceita.contaBancariaCredor.conta.numero){
        contaCredor += pagDevReceita.contaBancariaCredor.conta.numero;
        se(pagDevReceita.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagDevReceita.contaBancariaCredor.conta.digito";
        }
      }
      
      bancoItemPagamento   = pagDevReceita.contaBancariaEntidade.conta.banco.nome
      if(pagDevReceita.contaBancariaEntidade.conta.agencia.digitoAgencia){
        agenciaItemPagamento = pagDevReceita.contaBancariaEntidade.conta.agencia.numeroAgencia + "-" + pagDevReceita.contaBancariaEntidade.conta.agencia.digitoAgencia
      }else{
        agenciaItemPagamento = pagDevReceita.contaBancariaEntidade.conta.agencia.numeroAgencia 
      }
      contaItemPagamento   = pagDevReceita.contaBancariaEntidade.conta.numero + "-" +  pagDevReceita.contaBancariaEntidade.conta.digito
      
      if((transacaoFinanceiraDevReceita != "ORDEM_BANCARIA")&&(transacaoFinanceiraDevReceita != "DINHEIRO")){
        bancoCredor   = bancoItemPagamento
        agenciaCredor = agenciaItemPagamento
        contaCredor   = contaItemPagamento
      }      
      
      cnpjCpfCredor = pagDevReceita.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj?:pagDevReceita.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      registrosPagamentos = [];
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote :         pagDevReceita.documentoPagamento.valorBaixa,
          idCredor :           pagDevReceita.documentoPagamento.documento.credor.id,
          credorNome :               pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                 pagDevReceita.pacote.id,
          exercicioDocumento :       pagDevReceita.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :          pagDevReceita.documentoPagamento.numeroCadastro.numero,
          // tipoDocumento :            pagDevReceita.documentoPagamento.documento.tipoDocumento, // não está vindo na fonte de dados
          tipoDocumento :            "DEVOLUCAO_RECEITA", // não está vindo na fonte de dados
          numeroDocumentoFormatado: "$pagDevReceita.documentoPagamento.numeroCadastro.numero/" + (pagDevReceita.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagDevReceita.documentoPagamento.numeroCadastro.numero,
          dataDocumento :            pagDevReceita.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:   pagDevReceita.documentoPagamento.valorBaixa,
          dataPacotePagamento:       pacoteAuxDevReceita.dataPacotePagamento,
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          transacaoFinanceira:       transacaoFinanceiraDevReceita,
          descricaoPacote:           descricaoPacoteDevReceita,
          credorCnpjCpf :            formatarCpfCnpj(pagDevReceita.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:   (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagDevReceita.documentoPagamento.valorBaixa),
          idCredor :               (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagDevReceita.documentoPagamento.documento.credor.id),
          credorNome :            pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :              pagDevReceita.pacote.id,
          exercicioDocumento :    pagDevReceita.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :       pagDevReceita.documentoPagamento.numeroCadastro.numero,
          // tipoDocumento :         pagDevReceita.documentoPagamento.documento.tipoDocumento,
          tipoDocumento :            "DEVOLUCAO_RECEITA", // não está vindo na fonte de dados
          numeroDocumentoFormatado:"$pagDevReceita.documentoPagamento.numeroCadastro.numero/" + (pagDevReceita.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagDevReceita.documentoPagamento.numeroCadastro.numero,
          dataDocumento :         pagDevReceita.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:pagDevReceita.documentoPagamento.valorBaixa,
          dataPacotePagamento:    pacoteAuxDevReceita.dataPacotePagamento,
          bancoCredor:            bancoCredor,
          agenciaCredor:          agenciaCredor,
          contaCredor:            contaCredor,
          transacaoFinanceira:       transacaoFinanceiraDevReceita,
          descricaoPacote:           descricaoPacoteDevReceita,
          credorCnpjCpf :         formatarCpfCnpj(pagDevReceita.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }  
    } // fim do percorrer pagDevReceita
    
    
    imprimir  mapaPacotesPagamentos
    // GERANDO DADOS PARA A FONTE DINAMICA  
    
    mapaPacotesPagamentos.each { chave,valor ->
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      
      se(!gerarConteudoRelatorio){
        
        parar();
      }

      imprimir "948 mapa => descricaoPacote: $valor.descricaoPacote -- $chave.numeroPacotePagamentos"
      
      fonteDinamica.inserirLinha([
        idPacote:                  chave.idPacote,
        bancoEntidade :            chave.bancoEntidade,
        agenciaEntidade :          chave.agenciaContaEntidade,
        contaCorrenteEntidade:     chave.contaEntidade,
        contadorRegistrosPacote:   valor.contadorRegistrosPacote,
        valorTotalPacote :         valor.valorTotalPacote,
        idCredor :                 chave.idCredor,
        dataPacotePagamento :      chave.dataPacotePagamento,
        numeroPacotePagamentos :   chave.numeroPacotePagamentos,
        credorNome:                valor.credorNome,
        exercicioDocumento:        valor.exercicioDocumento,
        numeroDocumento:           valor.numeroDocumento,
        tipoDocumento:             valor.tipoDocumento,
        numeroDocumentoFormatado:  valor.numeroDocumentoFormatado,
        numeroDocumentoPagamento:  valor.numeroDocumentoPagamento,
        dataDocumento:             valor.dataDocumento,
        valorDocumentoPagamento:   valor.valorDocumentoPagamento,
        dataPacotePagamento:       valor.dataPacotePagamento,
        bancoCredor:               valor.bancoCredor,
        agenciaCredor:             valor.agenciaCredor,
        contaCredor:               valor.contaCredor,
        credorCnpjCpf:             valor.credorCnpjCpf,
        transacaoFinanceira:       valor.transacaoFinanceira,
        descricaoPacote:           valor.descricaoPacote,
        listaAssinaturas :         listaAssinaturas
      ]);  
    }
  }
retornar fonteDinamica