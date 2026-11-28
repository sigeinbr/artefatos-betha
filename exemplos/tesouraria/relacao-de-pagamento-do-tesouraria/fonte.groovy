utilitarios = Scripts.utilitarios_tesouraria_cloud.importar();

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
  idPacote:                  Esquema.inteiro,
  idCredor:                  Esquema.inteiro,
  bancoEntidade:             Esquema.caracter,
  agenciaEntidade:           Esquema.caracter,
  contaCorrenteEntidade:     Esquema.caracter,
  contadorRegistrosPacote:   Esquema.inteiro,
  valorTotalPacote:          Esquema.numero,
  dataPacotePagamento:       Esquema.caracter,
  numeroPacotePagamentos:    Esquema.inteiro,
  credorNome:                Esquema.caracter,
  exercicioDocumento:        Esquema.inteiro,
  numeroDocumento:           Esquema.inteiro,
  tipoDocumento:             Esquema.caracter,
  numeroDocumentoFormatado:  Esquema.caracter,
  numeroDocumentoPagamento:  Esquema.inteiro,
  dataDocumento:             Esquema.caracter,
  valorDocumentoPagamento:   Esquema.numero,
  valorAnulacaoDocumentoPagamento: Esquema.numero,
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
ordenar = parametros?.ordenar?.selecionado?.valor ?: "credorNome";
ehAmbienteSistema      = true;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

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
dadosAnulacaoPagEmp    = Dados.contabilidade.v1.anulacoes.documentosPagamentos.empenhos
dadosAnulacaoPagSub    = Dados.contabilidade.v1.anulacoes.documentosPagamentos.subempenhos
dadosAnulacaoPagDespex = Dados.contabilidade.v1.anulacoes.documentosPagamentos.despesasExtras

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
    dataPagamentoUnformat= item.data;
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
      dataPacotePagamentoUnformat: dataPagamentoUnformat,
      transacaoFinanceira:    transacaoFinanceira,
      descricaoPacote:        descricaoPacote
    ]
  }
  
  // convertendo a lista de pacotes auxiliar para uma string de ids separada por virgula
  idsPacotesAux = idsPacotesAux.sort{it};
  idsPacotesAux = idsPacotesAux.join(",");
}

se(idsPacotesAux.empty){ gerarConteudoRelatorio = false };
  
  
  se(gerarConteudoRelatorio){
    
    criterioRegex = ['PAG','NOTA','TODAS']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                          						           ehAmbienteSistema, 
       											                     ordemAcertividadeAssinatura,
                                                 criterioRegex)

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
    camposConfig    += "documentoPagamento.documento(numero,tipoDocumento,idOrigem,numeroSubdocumento,data),"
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
      
      valorAnulacaoPagamento = 0;
      dadosAnulacaoPagEmp.busca(criterio: "documentoPagamentoEmpenho.id = ${pagEmp.id}", campos: "id, anulacao(valor)").each { itemAnulacaoEmpenhos ->
        valorAnulacaoPagamento += itemAnulacaoEmpenhos.anulacao.valor
      }
      
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagEmp.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote:               pacoteAux.idPacote,
          cnpjEntidade:           pacoteAux.cnpjEntidade,
          bancoEntidade:          pacoteAux.bancoEntidade,
          agenciaContaEntidade:   pacoteAux.agenciaContaEntidade,
          contaEntidade:          pacoteAux.contaEntidade,
          nomeEntidade:           pacoteAux.nomeEntidade,
          idEntidade:             pacoteAux.idEntidade,
          numeroPacotePagamentos: pacoteAux.numeroPacotePagamentos,
          idContaEntidade:        pacoteAux.idContaEntidade,
          tipoContaEntidade:      pacoteAux.tipoContaEntidade,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          idCredor:               pagEmp.documentoPagamento.documento.credor.id,
          idDocumento:            pagEmp.documentoPagamento.id
        ];
      transacaoFinanceira = pacoteAux.transacaoFinanceira 
      descricaoPacote     = pacoteAux.descricaoPacote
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
      
      if((transacaoFinanceira != "ORDEM_BANCARIA")&&(transacaoFinanceira != "DINHEIRO")){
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
          idCredor:                  pagEmp.documentoPagamento.documento.credor.id,
          credorNome:                pagEmp.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote:                  pagEmp.pacote.id,
          exercicioDocumento:        pagEmp.documentoPagamento.documento.exercicio.ano,
          numeroDocumento:           pagEmp.documentoPagamento.documento.numero,
          tipoDocumento:             pagEmp.documentoPagamento.documento.tipoDocumento,
          idOrigem:                  pagEmp.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado:  "$pagEmp.documentoPagamento.documento.numero/" + (pagEmp.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagEmp.documentoPagamento.numeroCadastro.numero,
          dataDocumento:             pagEmp.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort:         pagEmp.documentoPagamento.documento.data,
          valorDocumentoPagamento:   pagEmp.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoPagamento,
          dataPacotePagamento:       pacoteAux.dataPacotePagamento,
          dataRegistro:              pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:               "",
          numeroUnidade:             "",
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          transacaoFinanceira:       transacaoFinanceira,
          descricaoPacote:           descricaoPacote,
          credorCnpjCpf:             formatarCpfCnpj(pagEmp.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:          listaAssinaturas,
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:    (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote:           (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagEmp.documentoPagamento.valorBaixa),
          idCredor:                   (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagEmp.documentoPagamento.documento.credor.id),
          credorNome:                 pagEmp.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote:                   pagEmp.pacote.id,
          exercicioDocumento:         pagEmp.documentoPagamento.documento.exercicio.ano,
          numeroDocumento:            pagEmp.documentoPagamento.documento.numero,
          tipoDocumento:              "EMPENHO", //pagEmp.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:   "$pagEmp.documentoPagamento.documento.numero/" + (pagEmp.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:   pagEmp.documentoPagamento.numeroCadastro.numero,
          dataDocumento:              pagEmp.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort:          pagEmp.documentoPagamento.documento.data,
          valorDocumentoPagamento:    pagEmp.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoPagamento,
          dataPacotePagamento:        pacoteAux.dataPacotePagamento,
          dataRegistro:               pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:                "",
          numeroUnidade:              "",
          bancoCredor:                bancoCredor,
          agenciaCredor:              agenciaCredor,
          contaCredor:                contaCredor,
          transacaoFinanceira:        transacaoFinanceira,
          descricaoPacote:            descricaoPacote,
          credorCnpjCpf:              formatarCpfCnpj(pagEmp.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:           listaAssinaturas,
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
    camposConfig    += "documentoPagamento.documento(numero,tipoDocumento,idOrigem,numeroSubdocumento,data),"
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
      imprimir "pagSub:" + pagSub
      idCredor = pagSub.documentoPagamento.documento.credor.id;
      
      valorAnulacaoPagamentoSub = 0;
      dadosAnulacaoPagSub.busca(criterio: "documentoPagamentoSubempenho.id = ${pagSub.id}", campos: "id, anulacao(valor)").each { itemAnulacaoSubEmpenhos ->
        valorAnulacaoPagamentoSub += itemAnulacaoSubEmpenhos.anulacao.valor
      }
      
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagSub.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote:               pacoteAux.idPacote,
          cnpjEntidade:           pacoteAux.cnpjEntidade,
          bancoEntidade:          pacoteAux.bancoEntidade,
          agenciaContaEntidade:   pacoteAux.agenciaContaEntidade,
          contaEntidade:          pacoteAux.contaEntidade,
          nomeEntidade:           pacoteAux.nomeEntidade,
          idEntidade:             pacoteAux.idEntidade,
          numeroPacotePagamentos: pacoteAux.numeroPacotePagamentos,
          idContaEntidade:        pacoteAux.idContaEntidade,
          tipoContaEntidade:      pacoteAux.tipoContaEntidade,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          idCredor:               pagSub.documentoPagamento.documento.credor.id,
          idDocumento:            pagSub.documentoPagamento.id
        ];
      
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
      
      if((transacaoFinanceira != "ORDEM_BANCARIA")&&(transacaoFinanceira != "DINHEIRO")){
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
          valorTotalPacote :        pagSub.documentoPagamento.valorBaixa,
          idCredor :                pagSub.documentoPagamento.documento.credor.id,
          credorNome :              pagSub.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                pagSub.pacote.id,
          exercicioDocumento :      pagSub.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :         pagSub.documentoPagamento.documento.numero,
          tipoDocumento :           pagSub.documentoPagamento.documento.tipoDocumento,
          idOrigem :                pagSub.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado: "$pagSub.documentoPagamento.documento.numero/" + (pagSub.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento: pagSub.documentoPagamento.numeroCadastro.numero,
          dataDocumento :           pagSub.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort:        pagSub.documentoPagamento.documento.data,
          valorDocumentoPagamento:  pagSub.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoPagamentoSub,
          dataPacotePagamento:      pacoteAux.dataPacotePagamento,
          dataRegistro:             pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:              "",
          numeroUnidade:            "",
          bancoCredor:              bancoCredor,
          agenciaCredor:            agenciaCredor,
          contaCredor:              contaCredor,
          transacaoFinanceira:      transacaoFinanceira,
          descricaoPacote:          descricaoPacote,
          credorCnpjCpf :           formatarCpfCnpj(pagSub.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:         listaAssinaturas,
        ]
      }senao{
        //aux = [];
        //aux = mapaPacotesPagamentos[chavePacotePagamento].registrosPacotePagamento
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote: (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :       (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagSub.documentoPagamento.valorBaixa),
          idCredor :               (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagSub.documentoPagamento.documento.credor.id),
          credorNome :             pagSub.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :               pagSub.pacote.id,
          exercicioDocumento :     pagSub.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :        pagSub.documentoPagamento.documento.numero,
          tipoDocumento :          pagSub.documentoPagamento.documento.tipoDocumento,
          idOrigem :               pagSub.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado: "$pagSub.documentoPagamento.documento.numero/" + (pagSub.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagSub.documentoPagamento.numeroCadastro.numero,
          dataDocumento :          pagSub.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort:       pagSub.documentoPagamento.documento.data,
          valorDocumentoPagamento: pagSub.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoPagamentoSub,
          dataPacotePagamento:     pacoteAux.dataPacotePagamento,
          dataRegistro:            pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:             "",
          numeroUnidade:           "",
          bancoCredor:             bancoCredor,
          agenciaCredor:           agenciaCredor,
          contaCredor:             contaCredor,
          transacaoFinanceira:     transacaoFinanceira,
          descricaoPacote:         descricaoPacote,
          credorCnpjCpf :          formatarCpfCnpj(pagSub.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:        listaAssinaturas,
        ]
        
      }
      
    }   
    
    
    
    /*
DADOS DA DESPESA EXTRA
*/
    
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
    camposConfig += "documentoPagamento.documento(numero,tipoDocumento,idOrigem,numeroSubdocumento,data),documentoPagamento.valorBaixa,"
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
      imprimir "pagDespex:" + pagDespex
      
      valorAnulacaoPagDespex = 0;
      dadosAnulacaoPagDespex.busca(criterio: "documentoPagamentoDespesaExtra.id = ${pagDespex.id}", campos: "id, anulacao(valor)").each { itemAnulacaoPagDespex ->
        valorAnulacaoPagDespex += itemAnulacaoPagDespex.anulacao.valor
      }
      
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
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagDespex.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote :               pacoteAux.idPacote,
          cnpjEntidade :           pacoteAux.cnpjEntidade,
          bancoEntidade :          pacoteAux.bancoEntidade,
          agenciaContaEntidade:    pacoteAux.agenciaContaEntidade,
          contaEntidade :          pacoteAux.contaEntidade,
          nomeEntidade :           pacoteAux.nomeEntidade,
          idEntidade :             pacoteAux.idEntidade,
          numeroPacotePagamentos : pacoteAux.numeroPacotePagamentos,
          idContaEntidade :        pacoteAux.idContaEntidade,
          tipoContaEntidade :      pacoteAux.tipoContaEntidade,
          dataPacotePagamento :    pacoteAux.dataPacotePagamento,
          idCredor:                idCredor,
          idDocumento:             pagDespex.documentoPagamento.id
        ];
      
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
      
      if((transacaoFinanceira != "ORDEM_BANCARIA")&&(transacaoFinanceira != "DINHEIRO")){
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
          idCredor :                 pagDespex.documentoPagamento.documento.credor.id,
          credorNome :               pagDespex.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                 pagDespex.pacote.id,
          exercicioDocumento :       pagDespex.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :          pagDespex.documentoPagamento.documento.numero,
          tipoDocumento :            pagDespex.documentoPagamento.documento.tipoDocumento,
          idOrigem :                 pagDespex.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado: "$pagDespex.documentoPagamento.documento.numero/" + (pagDespex.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagDespex.documentoPagamento.numeroCadastro.numero,
          dataDocumento :            pagDespex.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort :        pagDespex.documentoPagamento.documento.data,
          valorDocumentoPagamento:   pagDespex.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoPagDespex,
          dataPacotePagamento:       pacoteAux.dataPacotePagamento,
          dataRegistro:              pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:               "",
          numeroUnidade:             "",
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          transacaoFinanceira:       transacaoFinanceira,
          descricaoPacote:           descricaoPacote,
          credorCnpjCpf :            formatarCpfCnpj(pagDespex.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:          listaAssinaturas,
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:(mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :      (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagDespex.documentoPagamento.valorBaixa),
          idCredor :              (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagDespex.documentoPagamento.documento.credor.id),
          credorNome :            pagDespex.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :              pagDespex.pacote.id,
          exercicioDocumento :    pagDespex.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :       pagDespex.documentoPagamento.documento.numero,
          tipoDocumento :         pagDespex.documentoPagamento.documento.tipoDocumento,
          idOrigem :              pagDespex.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado:"$pagDespex.documentoPagamento.documento.numero/" + (pagDespex.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagDespex.documentoPagamento.numeroCadastro.numero,
          dataDocumento :         pagDespex.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort :            pagDespex.documentoPagamento.documento.data,
          valorDocumentoPagamento:pagDespex.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoPagDespex,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          dataRegistro:           pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:            "",
          numeroUnidade:          "",
          bancoCredor:            bancoCredor,
          agenciaCredor:          agenciaCredor,
          contaCredor:            contaCredor,
          transacaoFinanceira:    transacaoFinanceira,
          descricaoPacote:        descricaoPacote,
          credorCnpjCpf :         formatarCpfCnpj(pagDespex.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:       listaAssinaturas,
        ]
        
      }  
    } // fim do percorrer pagDespex
    
    
    camposConfig  = "pacote(id, numero, descricao, data),"
    camposConfig  += "documentoPagamento(numeroCadastro(numero),valor,valorBaixa,exercicio.ano, documento(exercicio.ano,data,idOrigem,credor(tipo,nome, credorFisica(pessoaFisica(cpf), credor(nome)), credorJuridica(pessoaJuridica(cnpj)), id)), codigoBarras, id), id, contaBancariaCredor(conta(banco(numeroBanco,nome), tipo, agencia(nome,numeroAgencia, digitoAgencia), numero, digito)),";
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
      valorAnulacaoDevReceita = 0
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
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagDevReceita.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote :               pacoteAux.idPacote,
          cnpjEntidade :           pacoteAux.cnpjEntidade,
          bancoEntidade :          pacoteAux.bancoEntidade,
          agenciaContaEntidade:    pacoteAux.agenciaContaEntidade,
          contaEntidade :          pacoteAux.contaEntidade,
          nomeEntidade :           pacoteAux.nomeEntidade,
          idEntidade :             pacoteAux.idEntidade,
          numeroPacotePagamentos : pacoteAux.numeroPacotePagamentos,
          idContaEntidade :        pacoteAux.idContaEntidade,
          tipoContaEntidade :      pacoteAux.tipoContaEntidade,
          dataPacotePagamento :    pacoteAux.dataPacotePagamento,
          idCredor:                idCredor,
          idDocumento:             pagDevReceita.documentoPagamento.id
        ];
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
      
      if((transacaoFinanceira != "ORDEM_BANCARIA")&&(transacaoFinanceira != "DINHEIRO")){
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
          idCredor :                 pagDevReceita.documentoPagamento.documento.credor.id,
          credorNome :               pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                 pagDevReceita.pacote.id,
          exercicioDocumento :       pagDevReceita.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :          pagDevReceita.documentoPagamento.numeroCadastro.numero,
          // tipoDocumento :            pagDevReceita.documentoPagamento.documento.tipoDocumento, // não está vindo na fonte de dados
          tipoDocumento :            "DEVOLUCAO_RECEITA", // não está vindo na fonte de dados
          idOrigem :                 pagDevReceita.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado:  "$pagDevReceita.documentoPagamento.numeroCadastro.numero/" + (pagDevReceita.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagDevReceita.documentoPagamento.numeroCadastro.numero,
          dataDocumento :            pagDevReceita.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort :        pagDevReceita.documentoPagamento.documento.data,
          valorDocumentoPagamento:   pagDevReceita.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoDevReceita,
          dataPacotePagamento:       pacoteAux.dataPacotePagamento,
          dataRegistro:              pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:               "",
          numeroUnidade:             "",
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          transacaoFinanceira:       transacaoFinanceira,
          descricaoPacote:           descricaoPacote,
          credorCnpjCpf :            formatarCpfCnpj(pagDevReceita.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:          listaAssinaturas,
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:  (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :        (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagDevReceita.documentoPagamento.valorBaixa),
          idCredor :                (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagDevReceita.documentoPagamento.documento.credor.id),
          credorNome :              pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                pagDevReceita.pacote.id,
          exercicioDocumento :      pagDevReceita.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :         pagDevReceita.documentoPagamento.numeroCadastro.numero,
          // tipoDocumento :         pagDevReceita.documentoPagamento.documento.tipoDocumento,
          tipoDocumento :           "DEVOLUCAO_RECEITA", // não está vindo na fonte de dados
          idOrigem :                pagDevReceita.documentoPagamento.documento.idOrigem,
          numeroDocumentoFormatado: "$pagDevReceita.documentoPagamento.numeroCadastro.numero/" + (pagDevReceita.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento: pagDevReceita.documentoPagamento.numeroCadastro.numero,
          dataDocumento :           pagDevReceita.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          dataDocumentoSort :       pagDevReceita.documentoPagamento.documento.data,
          valorDocumentoPagamento:  pagDevReceita.documentoPagamento.valorBaixa,
          valorAnulacaoDocumentoPagamento: valorAnulacaoDevReceita,
          dataPacotePagamento:      pacoteAux.dataPacotePagamento,
          dataRegistro:             pacoteAux.dataPacotePagamentoUnformat,
          numeroOrgao:              "",
          numeroUnidade:            "",
          bancoCredor:              bancoCredor,
          agenciaCredor:            agenciaCredor,
          contaCredor:              contaCredor,
          transacaoFinanceira:      transacaoFinanceira,
          descricaoPacote:          descricaoPacote,
          credorCnpjCpf :           formatarCpfCnpj(pagDevReceita.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          listaAssinaturas:         listaAssinaturas,
        ]
        
      }  
    } // fim do percorrer pagDevReceita


    if(ehAmbienteSistema){

      for(map in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento in ["EMPENHO"] }.collect{ it.value.idOrigem }.unique().collate(50)) {
        fonteEmpenho = Dados.contabilidade.v1.empenhos;
        camposEmpenho = "id, despesa.organograma.numero, despesa.organograma.organogramaPai.numero";
        criterioEmpenho = "id in (${map.join(',')})";
        dadosEmpenho = fonteEmpenho.busca(campos: camposEmpenho, criterio: criterioEmpenho)
        for(itE in dadosEmpenho){
          for(itMP in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento == "EMPENHO" && it.value.idOrigem == itE.id }) {
            mapaPacotesPagamentos[itMP.key] << [ numeroOrgao: itE.despesa.organograma.organogramaPai.numero,
                                                 numeroUnidade: itE.despesa.organograma.numero ]
          }
        }
      }

      for(map in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento in ["SUBEMPENHO"] }.collect{ it.value.idOrigem }.unique().collate(50)) {
        fonteSubempenhos = Dados.contabilidade.v1.subempenhos;
        camposSubempenhos = "id, empenho.despesa.organograma.numero, empenho.despesa.organograma.organogramaPai.numero";
        criterioSubempenhos = "id in (${map.join(',')})";
        dadosSubempenhos = fonteSubempenhos.busca(campos: camposSubempenhos, criterio: criterioSubempenhos)
        for(itSE in dadosSubempenhos){
          for(itMSE in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento == "SUBEMPENHO" && it.value.idOrigem == itSE.id }) {
            mapaPacotesPagamentos[itMSE.key] << [ numeroOrgao: itSE.empenho.despesa.organograma.organogramaPai.numero,
                                                  numeroUnidade: itSE.empenho.despesa.organograma.numero ]
          }
        }
      }

      for(map in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento in ["DESPESA_EXTRA"] }.collect{ it.value.idOrigem }.unique().collate(50)) {
        fonteDespesasExtras = Dados.contabilidade.v1.classificacoesDespesasExtras;
        camposDespesasExtras = "id, despesaExtra.id, organogramaOrigem.numero, organogramaOrigem.organogramaPai.numero";
        criterioDespesasExtras = "despesaExtra.id in (${map.join(',')})";
        dadosDespesasExtras = fonteDespesasExtras.busca(campos: camposDespesasExtras, criterio: criterioDespesasExtras)
        for(itDE in dadosDespesasExtras){
          for(itMDE in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento == "DESPESA_EXTRA" && it.value.idOrigem == itDE.despesaExtra.id }) {
            mapaPacotesPagamentos[itMDE.key] << [ numeroOrgao: itDE.organogramaOrigem.organogramaPai.numero,
                                                  numeroUnidade: itDE.organogramaOrigem.numero ]
          }
        }
      }

      for(map in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento in ["DEVOLUCAO_RECEITA"] }.collect{ it.value.idOrigem }.unique().collate(50)) {
        fonteDevolucoes = Dados.contabilidade.v1.receitasDevolucoes;
        camposDevolucoes = "devolucao.id, receita.organograma.numero, receita.organograma.organogramaPai.numero"
        filtroDevolucoes = "devolucao.id in (${map.join(',')})";
        dadosDevolucoes = fonteDevolucoes.busca(campos: camposDevolucoes, criterio: filtroDevolucoes)
        for(itDR in dadosDevolucoes){
          for(itMDR in mapaPacotesPagamentos.findAll{ it.value.tipoDocumento == "DEVOLUCAO_RECEITA" && it.value.idOrigem == itDR.devolucao.id }) {
            mapaPacotesPagamentos[itMDR.key] << [ numeroOrgao: itDR.receita.organograma.organogramaPai.numero,
                                                  numeroUnidade: itDR.receita.organograma.numero ]
          }
        }
      }

    }


    def mapaOrdenado = mapaPacotesPagamentos.entrySet().sort { a, b -> 
      (a.value.get('idPacote') <=> b.value.get('idPacote') ?:
       a.value.get('dataPacotePagamento') <=> b.value.get('dataPacotePagamento')) ?:
      
      (ordenar == "dataEmissao" ? 
       (a.value.get('dataDocumentoSort') <=> b.value.get('dataDocumentoSort')) :
       ordenar == "numeroDocumento" ? 
       (a.value.get('exercicioDocumento') <=> b.value.get('exercicioDocumento') ?:
        a.value.get('numeroDocumento') <=> b.value.get('numeroDocumento')) :
       ordenar == "credorNome" ? 
       a.value.get('credorNome') <=> b.value.get('credorNome') : 0)
    }.collectEntries { [(it.key): it.value] }
    
    // GERANDO DADOS PARA A FONTE DINÂMICA
    mapaOrdenado.each { chave, valor ->
      
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      
      se(!gerarConteudoRelatorio){
        parar();
      }
      
      if(ehAmbienteSistema){
        utilitarios.defineAssinatura(valor, ordemAcertividadeAssinatura)
      }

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
        valorAnulacaoDocumentoPagamento: valor.valorAnulacaoDocumentoPagamento,
        dataPacotePagamento:       valor.dataPacotePagamento,
        bancoCredor:               valor.bancoCredor,
        agenciaCredor:             valor.agenciaCredor,
        contaCredor:               valor.contaCredor,
        credorCnpjCpf:             valor.credorCnpjCpf,
        transacaoFinanceira:       valor.transacaoFinanceira,
        descricaoPacote:           valor.descricaoPacote,
        listaAssinaturas :         valor.listaAssinaturas
      ]);  
    }
  }
retornar fonteDinamica
