		//ALTERADA REGRA CAMPO A.12 - TIPO DE OPERAÇÃO DA CONTA, CONSIDERA TIPO SOMENTE SE BANCO = 341.
dadosPacotes   = Dados.contabilidade.v1.pacotesPagamentos
dadosVinculoLiq= Dados.contabilidade.v1.pagamentosVinculosLiquidacoes
dadosvencEmp   = Dados.contabilidade.v1.vencimentos
dadosRemessas  = Dados.contabilidade.v1.configuracoes.remessasBancarias
dadosPagEmp    = Dados.contabilidade.v1.documentosPagamentos.empenhos
dadosAnlPagEmp = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos
dadosPagSubEmp = Dados.contabilidade.v1.documentosPagamentos.subempenhos
dadosPagDespex = Dados.contabilidade.v1.documentosPagamentos.despesasExtras
dadosAnlDespex = Dados.contabilidade.v1.anulacoes.documentosPagamentos.despesasExtras
dadosEndereco  = Dados.contabilidade.v1.enderecos
dadosEntidades = Dados.suite.licenciamento.v1.entidades
dadosContas    = Dados.contabilidade.v1.contasBancariasEntidades
dadosDevolucaoReceita = Dados.contabilidade.v1.documentosPagamentos.devolucoesReceitas

def SET_GERA_DEV_REC = true
def GERA_PAGTO_EMPENHO = true
def GERA_PAGTO_SUBEMPENHO = true
def GERA_PAGTO_DESPESA_EXTRA = true

mapaRegistros  = [:]
listaLote      = [] 

configuracaoId = parametros.configuracaoId
pacoteId       = parametros.pacoteId
hoje           = Datas.hoje()

/* Função que retira caracteres especiais
****************************************/
def constante = [
    zero : "0",
    espaco : " ",
    arquivo : [
        banco : "341"
    ]
]

def repeat = { value,x ->
    return value.multiply(x)
}

retirarCaracteres = { texto -> 
  texto = texto.expressao(~/[à|á|ã]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[á|ã|à|â|ª]/).substituirPor("a")  
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|Ê]/).substituirPor("E")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô|º|°]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")  
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|.|~|:|;|)|(|%|~\-|]/).substituirPor(" ")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/  /).substituirPor(" "); 
  retornar texto
}



/* Função que define o tamanho dos campos
****************************************/
defineTamanho = { variavelTam, tamMaximo ->
  tamanhoIni =  Caracteres.tamanho(variavelTam + "");
  se (tamanhoIni > tamMaximo){
    tamanhoFim = tamMaximo
  }senao{
    tamanhoFim = tamanhoIni
  }
  retornar tamanhoIni;
};
  

// === Helper para garantir 240 colunas por registro ===
ajusta240 = { linha ->
  tam = defineTamanho(linha, 240)
  se (tam < 240) { retornar linha + (Caracteres.repetir(' ', 240 - tam)) }
  se (tam > 240) { retornar Caracteres.esquerda(linha, 240) }
  retornar linha
}

/* Lendo dados do pacote (informação comum a todos os documentos do pacote)
*************************/

camposConfig = "id,entidade.id,entidade.cnpj,contaBancariaEntidade.conta.agencia.numeroAgencia, contaBancariaEntidade.conta.agencia.digitoAgencia,contaBancariaEntidade.conta.numero,contaBancariaEntidade.conta.digito,entidade.nome, numero,contaBancariaEntidade.id, contaBancariaEntidade.conta.tipo,data,camposAdicionais.padrao.dataAgendamento,camposAdicionais.padrao.motivoA32";

criteriosConfig = "id = $pacoteId";

dataAgendamento  = '';
motivoA32        = '';
dataEfetivacaoPg = '';

percorrer(dadosPacotes.busca(campos:camposConfig, criterio: criteriosConfig )) {
//   imprimir " => Fonte 1"
  pCnpjEntidade       = item.entidade.cnpj;
  pAgenciaEntidade    = item.contaBancariaEntidade.conta.agencia.numeroAgencia;
  pDigAgenciaEntidade = item.contaBancariaEntidade.conta.agencia.digitoAgencia;
  pContaEntidade      = item.contaBancariaEntidade.conta.numero;
  pDigContaEntidade   = item.contaBancariaEntidade.conta.digito;  
  pNomeEntidade       = retirarCaracteres(item.entidade.nome.maiusculo);   
  pIdEntidade         = item.entidade.id;
  pNumeroPacote       = item.numero.toString();
  pContaBancariaId    = item.contaBancariaEntidade.id;
  pTipoContaEntidade  = item.contaBancariaEntidade.conta.tipo;
  dataPagamento       = item.data;
  dataAgendamento     = item.camposAdicionais.padrao?.dataAgendamento?:nulo;
  motivoA32           = item.camposAdicionais.padrao.motivoA32.valor; 
  
  se (dataAgendamento == nulo){
    dataEfetivacaoPg = dataPagamento
  }senao{
    dataEfetivacaoPg = dataAgendamento
  }
  
  //Seta variáveis com "" caso estejam nulas
  se (!pCnpjEntidade)        {pCnpjEntidade         = "" }  
  se (!pAgenciaEntidade)     {pAgenciaEntidade      = "" }  
  se (!pDigAgenciaEntidade)  {pDigAgenciaEntidade   = " "} //Já seta vazio para exibição
  se (!pContaEntidade)       {pContaEntidade        = "" }
  se (!pDigContaEntidade)    {pDigContaEntidade     = " "} //Já seta vazio para exibição
  se (!pNomeEntidade)        {pNomeEntidade         = "" }  
  se (!pNumeroPacote)        {pNumeroPacote         = "" }  
  se (!pTipoContaEntidade)   {pTipoContaEntidade    = "" }
  
  pContaEntidade = pContaEntidade.expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("")
   
}

/* Lendo campos adicionais da conta bancária da entidade
******************************************************/
percorrer(dadosContas.busca(campos:"camposAdicionais.padrao.convenio, camposAdicionais.padrao.codCompromisso,camposAdicionais.padrao.paramTransmissao", criterio: "id = $pContaBancariaId")) {
//   imprimir " => Fonte 2"
  codConvenioBanco = item.camposAdicionais.padrao.convenio;
  parTransmissao   = item.camposAdicionais.padrao.paramTransmissao;
  codCompromisso   = item.camposAdicionais.padrao.codCompromisso;
  
  se (!codConvenioBanco){codConvenioBanco = ""}
  se (!parTransmissao)  {parTransmissao   = ""}
  se (!codCompromisso)  {codCompromisso   = ""}
  
}

/*  Registro “HEADER” de Arquivo - “0”  
**************************************/

contHeaderArquivo = "";

//1. 001 à 003 - Código do banco
contHeaderArquivo += '341';  

//2. 004 à 007 - Lote de serviço
contHeaderArquivo += (Caracteres.repetir('0', 4));

//3. 008 à 008 - Código de registro
contHeaderArquivo += '0';          

//4. 009 à 017 - Filler
contHeaderArquivo += (Caracteres.repetir(' ', 6));
contHeaderArquivo += '080';   
//5. 018 à 018 - Tipo de inscrição: 2-PJ
contHeaderArquivo += '2';                                          

//6. 019 à 032 - Número de inscrição: CNPJ
contHeaderArquivo += pCnpjEntidade; 

//7. 033 à 052 - Código convênio banco - Campo adicional no cadastro da conta
contHeaderArquivo += (Caracteres.repetir(' ', 20));

//8. 053 à 053 - Parâmetro de Transmissão - Campo adicional no cadastro da conta
//contHeaderArquivo += '0';

//9. 041 à 041 - Ambiente cliente (T-Teste, P-Produção)
//10. 042 à 042 - Ambiente Caixa
//11. 043 à 045 - Origem aplicativo
//12. 046 à 049 - Número de versão
//13. 050 à 052 - Filler
//contHeaderArquivo += ('P    0000   ');  

//14. 053 à 057 - Agência da conta corrente entidade
se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
contHeaderArquivo += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade);

//15. 058 à 058 - DV da agência entidade
//se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
//contHeaderArquivo += ((Caracteres.repetir('0', 1 - defineTamanho(pDigAgenciaEntidade,1))) + pDigAgenciaEntidade);
contHeaderArquivo += (Caracteres.repetir(' ', 1));

//16. 059 à 070 - Número da conta corrente entidade
contHeaderArquivo += ('0000000');
se (defineTamanho(pContaEntidade,5) > 5){pContaEntidade = Caracteres.esquerda(pContaEntidade, 5)}
contHeaderArquivo += ((Caracteres.repetir('0',5 - defineTamanho(pContaEntidade,4))) + pContaEntidade);

// 071 a 071
contHeaderArquivo += (Caracteres.repetir(' ',1));

//17. 072 à 072 - DV da conta entidade
se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
contHeaderArquivo += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1))));

//18. 072 à 072 - DV da agência/conta 
//contHeaderArquivo += " ";

//19. 073 à 102 - Nome da empresa
se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
contHeaderArquivo += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30))));

//20. 103 à 132 - Nome do banco. Fixo ITAU
contHeaderArquivo += 'BANCO ITAU S/A';  
contHeaderArquivo += (Caracteres.repetir(' ',16));
//21. 133 à 142 - Filler
contHeaderArquivo += (Caracteres.repetir(' ', 10));

//22. 143 à 143 - Código da remessa(1)/retorno(2)
contHeaderArquivo += '1';  

//23. 144 à 151 - Data da geração do arquivo
contHeaderArquivo += (Datas.hoje().formatar('ddMMyyyy')); 

//24. 152 à 157 - Hora da geração do arquivo
contHeaderArquivo += (Datas.hoje().formatar('kkmmss')); 

//25. 158 à 163 - Número sequencial do arquivo TES-3437
numeroSequencial = dataPagamento.formatar('yy');

contHeaderArquivo += numeroSequencial;
se (defineTamanho(pNumeroPacote,4) > 4){pNumeroPacote = Caracteres.esquerda(pNumeroPacote, 4)}
contHeaderArquivo += ((Caracteres.repetir('0', 4 - defineTamanho(pNumeroPacote,4))) + pNumeroPacote);

//26. 164 à 166 - Versão leiaute arquivo
contHeaderArquivo += '040';  

//27. 167 à 171 - Densidade de gravação
contHeaderArquivo += '00000';  

//28. 172 à 191 - Reservado do banco
contHeaderArquivo += (Caracteres.repetir(' ', 20)); 

//29. 192 à 211 - Reservado da empresa
contHeaderArquivo += (Caracteres.repetir(' ', 20)); 

//30. 212 à 222 - Uso exclusivo da FEBRABAN
contHeaderArquivo += (Caracteres.repetir(' ', 11));  

//31. 223 à 225 - Identificação de cobrança
contHeaderArquivo += (Caracteres.repetir(' ', 3)); 

//32. 226 à 228 - Uso exclusivo das VAN
contHeaderArquivo += '   '; 

//33. 229 à 230 - Tipo de serviço
contHeaderArquivo += (Caracteres.repetir(' ', 2));

//34. 231 à 240 - Ocorrência cobrança sem papel
contHeaderArquivo += (Caracteres.repetir(' ',10));

arquivo = Arquivo.novo('OB'+ pNumeroPacote + "_" /*+ hoje.formatar('yyyy-MM-dd_kk-mm')*/+ '.txt', 'txt' ,[encoding:'UTF-8', lineSeparator:'Windows']);

arquivo.escrever(ajusta240(contHeaderArquivo));
arquivo.novaLinha();

/*  *************************************
Fim do Registro “HEADER” de Arquivo - “0”  */


/* Lendo itens de pagamento de empenhos   
***************************************/
loteServico = 0;

if(GERA_PAGTO_EMPENHO){
    camposConfig    = "documentoPagamento.numeroCadastro.numero, pacote.id, documentoPagamento.valor, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.tipo, documentoPagamento.documento.credor.tipo, documentoPagamento.codigoBarras, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,contaBancariaCredor.conta.banco.numeroBanco,contaBancariaCredor.conta.agencia.numeroAgencia,contaBancariaCredor.conta.agencia.digitoAgencia,contaBancariaCredor.conta.numero,contaBancariaCredor.conta.digito,documentoPagamento.documento.credor.nome,documentoPagamento.id, documentoPagamento.documento.credor.id,documentoPagamento.identificadorContabil";
    criteriosConfig = "pacote.id = $pacoteId";

    pEmpValor   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    loteServico = 0;
    contaLinhaLote = 0;
    nroSeq      = 0;
    nroDocEmpre = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    pAnulValor = 0;
    percorrer(dadosPagEmp.busca(campos:camposConfig, criterio: criteriosConfig )) { pagEmp ->
    //   imprimir " => Fonte 3"
    idPagamento           = pagEmp.documentoPagamento.id;
    identificadorContabil = pagEmp.documentoPagamento.identificadorContabil;
    pEmpValor             = pagEmp.documentoPagamento.valor;
    numeroPagamento       = pagEmp.documentoPagamento.numeroCadastro.numero
    anulacaoTotal         = 'N'
    
        
    percorrer(dadosAnlPagEmp.busca(campos:"pagamento.id, anulacao.valor", criterio: "pagamento.id = $identificadorContabil")) { anulPagEmp ->
    //   imprimir " => Fonte 4"
    pAnulValor  = anulPagEmp.anulacao.valor;
    pagtoId   = anulPagEmp.pagamento.id;

    se (identificadorContabil == pagtoId){
        pEmpValor   = pEmpValor - pAnulValor;

        se (pEmpValor == 0){anulacaoTotal = 'S'}
    }
    }   
    
    se (anulacaoTotal == 'S'){continuar()}

    numBanco      = pagEmp.contaBancariaCredor.conta.banco.numeroBanco;
    tipoCC        = pagEmp.contaBancariaCredor.conta.tipo;
    ehTed         = 'N';
    tipoCredor    = pagEmp.documentoPagamento.documento.credor.tipo;
    cnpj          = pagEmp.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
    cpf           = pagEmp.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
    idCredor      = pagEmp.documentoPagamento.documento.credor.id;
    codBarra      = pagEmp.documentoPagamento.codigoBarras;
    contHeaderLote  = ""
    agrupaMapa      = ""
    idPagamento     = idPagamento;
    se (!numBanco){numBanco=0}
    se (!tipoCC){tipoCC=""}
    percorrer(Dados.contabilidade.v1.credores.busca(campos: "id, tipo, credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza(numero,descricao)", criterio: "id = $idCredor")){ credor ->
        //   imprimir " => Fonte 5"
        numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
        descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao;
    }
    
    /* Identifica o agrupamento que definirá header de lote e detalhes do arquivo
    *****************************************************************************/ 
    
    se (pEmpValor >= 0){
        ehTed ='S'
    }senao{
        ehTed = 'N'
    }
    se (numBanco != '341'){
        se (ehTed == 'S'){
        formaLanc  = '41';
        agrupaMapa = 'TED';
        }senao{
        formaLanc  = '03'; 
        agrupaMapa = 'DOC';
        }
    }senao{
        se (tipoCC != "CORRENTE"){
        formaLanc  = '05';
        agrupaMapa = 'POU';
        }senao{
        formaLanc = '01';
        agrupaMapa = 'COR';
        }
    }
    
    /* Caso ainda não exista o registro do lote em questão, gera a linha e em seguida envia estes dados gerados para o mapa  
    ***********************************************************************************************************************/ 
    tipoRegistro     = 'Lote';
    credor       = 0;
    
    agrupador = [
        agrupaMapa   : agrupaMapa,
        pacoteId     : pacoteId,
        tipoRegistro : tipoRegistro
        // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
    ];

agrupadorAux = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pacoteId,
    tipoRegistro : tipoRegistro,
    docId        : idPagamento  // chave única por documento
];
    mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
    
    se(!mapaRegistros[agrupador]){

    se (anulacaoTotal == 'N'){
        
        loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor  
        
        //1. 001 à 003 - Código do banco
        contHeaderLote += '341';     
        
        //2. 004 à 007 - Lote de serviço
        contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(loteServico,4)))+loteServico);
        
        //3. 008 à 008 - Código de registro
        contHeaderLote += '1';     
        
        //4. 009 à 009 - Tipo de operação
        contHeaderLote += 'C'; //pagamento     
        
        //5. 010 à 011 - Tipo de serviço
        contHeaderLote += '20'; //PENDENTE if (segmento = 'K' ,'98','20')
        
        //6. 012 à 013 - Forma de lançamento
        contHeaderLote += formaLanc;
        
        //7. 014 à 016 - Versão do leiaute do lote  
        contHeaderLote += '040'; //padrão FEBRABAN ITAU
        
        //8. 017 à 017 - Filler
        contHeaderLote += ' ';  
        
        //9.  018  018  9(001)  Tipo de inscrição 
        contHeaderLote += '2';
        
        //10.  019  032  9(014)  Número da inscrição   
        contHeaderLote += pCnpjEntidade;
        
        //11.  033  038  9(006)  Código Convênio no Banco 
       // contHeaderLote += ((Caracteres.repetir('0', 6 - defineTamanho(codConvenioBanco,6))) + codConvenioBanco) 
          
       //033 ao 052 
        contHeaderLote += (Caracteres.repetir(' ', 20));
        
        //12.  039  040  9(002)  Tipo de Compromisso 
       // contHeaderLote += '01'//PENDENTE if (segmento='K','03',right('00' + string( tipo_compromisso ) , 2))  
        
        //13.  041  044  9(004)  Código do compromisso - Campo adicional no cadastro da conta
       // contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(codCompromisso,4))) + codCompromisso)
        
        //14.  045  046  X(002)  Parâmetro de transmissão - Campo adicional no cadastro da conta
       // contHeaderLote += ((Caracteres.repetir('0', 2 - defineTamanho(parTransmissao,2))) + parTransmissao) 
        
        //15.  047  052  X(006)  Filler 
    //    contHeaderLote += '      '
        
        //16.  053  057  9(005)  Agencia da Conta Corrente 
        se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade);
            
        //17.  058  058  X(001)  DV da Agência 
      //  se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
       // contHeaderLote += (pDigAgenciaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigAgenciaEntidade,1))));
        contHeaderLote += (Caracteres.repetir(' ',1));
      
        //18.  059  070  9(012)  Número da Conta Corrente (de 59 a 62 operação e de 63 a 70 num da conta)
        contHeaderLote += ('0000000');
        se (defineTamanho(pContaEntidade,5) > 5){pContaEntidade = Caracteres.esquerda(pContaEntidade, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(pContaEntidade,5))) + pContaEntidade);
      
        // 071 a 071
         contHeaderLote += (Caracteres.repetir(' ',1));
      
      
      
         //19.  072  072  X(001)  DV da Conta Corrente 
         se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
         contHeaderLote += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1))));
      
        ///20.  072  072  X(001)  Dígito da Agência/Conta
        //contHeaderLote += " "
        
        //21.  073  102  X(030)  Nome da Empresa 
        se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
        contHeaderLote += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30))))
        
        //22.  103  142  X(040)  Mensagem de Aviso 1 
        contHeaderLote += (Caracteres.repetir(' ', 40)) 
        
        /*Lendo dados da entidade
        ***************************/
        
        camposConfigEntidade    = "id, endereco,numero,complemento,municipio.nome,cep,municipio.estado.uf";
        criteriosConfigEntidade = "id = $pIdEntidade";
        
        percorrer(dadosEntidades.busca(campos:camposConfigEntidade, criterio: criteriosConfigEntidade )) { dadosEntidade ->
        //   imprimir " => Fonte 6"
        endereco    = retirarCaracteres(dadosEntidade.endereco.maiusculo);
        complemento = retirarCaracteres(dadosEntidade.complemento.maiusculo);
        municipio   = retirarCaracteres(dadosEntidade.municipio.nome.maiusculo);
        
        //23.  143  172  X(030)  Logradouro 
        se (defineTamanho(endereco,30) > 30){endereco = Caracteres.esquerda(endereco, 30)}
        contHeaderLote += (endereco + (Caracteres.repetir(' ', 30 - defineTamanho(endereco,30))))
        
        //24.  173  177  9(005)  Número no local 
        numero = dadosEntidade.numero;
        se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)
                
        //25.  178  192  X(015)  Complemento 
        se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
        contHeaderLote += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))
        
        //26.  193  212  X(020)  Cidade 
        se (defineTamanho(municipio,20) > 20){municipio = Caracteres.esquerda(municipio, 20)}
        contHeaderLote += (municipio + (Caracteres.repetir(' ', 20 - defineTamanho(municipio,20))))
        
        //27.  213  217  9(005)  CEP
        //28.  218  220  X(003)  Complemento CEP
        cepEntidade = 0;
        cepEntidade = dadosEntidade.cep;
        se (cepEntidade == 0){
        contHeaderLote += "00000   ";
        }senao{
            contHeaderLote += (Caracteres.esquerda(cepEntidade,8) + (Caracteres.repetir('0', 8 - defineTamanho(cepEntidade,8))));
        }
        
        //29.  221  222  X(002)  Sigla do Estado 
        contHeaderLote += (dadosEntidade.municipio.estado.uf + (Caracteres.repetir(' ', 2 - defineTamanho(dadosEntidade.municipio.estado.uf,2))))
        
        //30.  223  230  X(008)  Uso exclusivo FEBRABAN 
        contHeaderLote += "        "   
        
        //31.  231  240  X(010)  Ocorrências     
        contHeaderLote += "          "
        }        

        listaItensLote = []
        itensLote = [];


        mapaRegistrosLote[agrupadorAux] = [ valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;

        // criação do mapa principal
        mapaRegistros[agrupador] = [
        listaLote : contHeaderLote,
        loteServico : loteServico,
        trailerLote : "",
        valorTotalLote: 0.0,
        contadorLote : 0,
        
        
        nsr : 0,nsr : 0,registrosLote : mapaRegistrosLote ,
        ]; 
            nroSeq = 0;
        } // se empenho não está totalmente anulado
    } // se existe mapa


    // ao sair desse if teremos a certeza de que existe um registro dentro do mapa para aquele agrupamento!!!
    // caso já exista um registro para a chave agrupador dentro do mapa principal, vamos verificar se existe algum registro para o mapa auxiliar responsável por agrupar os registros por credor e conta.
    se(!mapaRegistros[agrupador].registrosLote[agrupadorAux]){
        itensLote = [];
        mapaRegistros[agrupador].registrosLote[agrupadorAux] = [ valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
    }

    conteudoArquivoA = "";
    conteudoArquivoB = "";
    conteudoArquivoJ = "";
    nroSeq = 0;
    
    /* Envia dados de detalhe A
    ***************************/   
    nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
    nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
    contaLinhaLote = contaLinhaLote + 1 
    
    se (codBarra == ""){
        
        tipoRegistro = 'DetA';
        
        //1. 001 à 003 - Código do banco
        conteudoArquivoA += '341';     
        
        //2. 004 à 007 - Lote de serviço
        conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico)                    
        
        //3. 008 à 008 - Código de registro
        conteudoArquivoA += '3';     
        
//4. 009 à 013 - Número Sequencial do Registro
mapaRegistros[agrupador].nsr = (mapaRegistros[agrupador].nsr ?: 0) + 1
def nroSeqAux = "" + mapaRegistros[agrupador].nsr
conteudoArquivoA += (Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux, 5))) + nroSeqAux
//5. 014 à 014 - Código do segmento
        conteudoArquivoA += 'A';       
        
        //6. 015 à 015 - Tipo de movimento (0-Inclusão e 9-Exclusão)
        conteudoArquivoA +='0';      
        
        //7. 016 à 017 - Código instrução movimento
        conteudoArquivoA +='00';    
        
        //A.08 - 18 à 20 - Câmara de Compensação 
        se ((formaLanc=='03')|| (formaLanc=='01')){conteudoArquivoA +='000'}senao{conteudoArquivoA +='000'}   
            
        //A.09 - 21 à 23 - Código Banco de Destino - código do Banco do favorecido. 
        codBancoFavorecido = pagEmp.contaBancariaCredor.conta.banco.numeroBanco;
        conteudoArquivoA +=((Caracteres.repetir('0', 3 - defineTamanho(codBancoFavorecido,3)))+codBancoFavorecido)  
            
        //A.10 - 24 à 28 - Código da Agência de Destino - código da Agência do favorecido. 
        numeroAgenciaCredor = pagEmp.contaBancariaCredor.conta.agencia.numeroAgencia;
        se (defineTamanho(numeroAgenciaCredor,5) > 5){numeroAgenciaCredor = Caracteres.esquerda(numeroAgenciaCredor, 5)}
        conteudoArquivoA += ((Caracteres.repetir('0', 5 - defineTamanho(numeroAgenciaCredor,5))) + numeroAgenciaCredor)
        
        //A.11  -  29 à 29 - DV  Agência  de  Destino  -  preencher  com  o  dígito  verificador  da  Agência  do  favorecido. 
        digitoAgenciaCredor = pagEmp.contaBancariaCredor.conta.agencia.digitoAgencia;
        se (defineTamanho(digitoAgenciaCredor,1) > 1){digitoAgenciaCredor = Caracteres.esquerda(digitoAgenciaCredor, 1)}
        conteudoArquivoA += (digitoAgenciaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoAgenciaCredor,1))));

        //A.12 - 30 à 41 - Conta Corrente Destino (de 30 a 33 operação da conta e de 34 a 41 número da conta)
        se (codBancoFavorecido != '999'){
        tipoCC = "00";
        }senao{
        
        se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]==false){
            se (tipoCC == "CORRENTE"){
            se (tipoCredor == "JURIDICA"){
                tipoCC = "03";
            }senao{
                tipoCC = "01";}
            }
            // ver o tipo 002 – Conta Simples de Pessoa Física;
            se (tipoCC == "POUPANCA"){
            se (tipoCredor == "JURIDICA"){
                tipoCC = "22";
            }senao{
                tipoCC = "13";}
            }
        }
        
        se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]){
            tipoCC = "06";
        }
        }        
        
        
    /* falta implementar demais tipos da tabela:
    001 – Conta Corrente de Pessoa Física; ok
    002 – Conta Simples de Pessoa Física; 
    003 – Conta Corrente de Pessoa Jurídica; ok
    006 – Entidades Públicas; ok
    007 – Depósitos Instituições Financeiras;
    013 – Poupança de Pessoa Física; ok
    022 – Poupança de Pessoa Jurídica; ok
    028 – Poupança de Crédito Imobiliário;
    043 – Depósitos Lotéricos.
    */
        
        //@TES-6837: Adequado para que sejam gerados todos os número da Conta do Credor
        //conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(tipoCC,4))) + tipoCC)
        
        numConta = pagEmp.contaBancariaCredor.conta.numero;
        se(numConta.expressao(~/0|1|2|3|4|5|6|7|8|9/).encontrouPadrao() == true){
            numConta = numConta;
            }senao{
            numConta = 0;
            }
        /*se (defineTamanho(numConta,8) > 8){numConta = Caracteres.esquerda(numConta, 8)}
        conteudoArquivoA += ((Caracteres.repetir('0', 8 - defineTamanho(numConta,8))) + numConta)*/
        se (defineTamanho(numConta,12) > 12){numConta = Caracteres.direita(numConta, 12)}
        conteudoArquivoA += ((Caracteres.repetir('0', 12 - defineTamanho(numConta,12))) + numConta)
         
        // 42 à 42
        conteudoArquivoA +=' ';
      
        //A.13  -  43 à 43 - DV  Conta  Destino  -  preencher  com  o  dígito  verificador  da  conta corrente  do  favorecido.  Para banco  for diferente de 341 e não houver DV, preencher com espaços.
        digitoContaCredor = pagEmp.contaBancariaCredor.conta.digito;
        se (defineTamanho(digitoContaCredor,1) > 1){digitoContaCredor = Caracteres.esquerda(digitoContaCredor, 1)}
        conteudoArquivoA += (digitoContaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoContaCredor,1))));

        //A.14 - 43 à 43 - DV Agência/Conta Destino - preencher com espaço. Retornado com espaço. 
        //conteudoArquivoA +=' ';  
        
        //A.15 - 44 à 73 - Nome do terceiro - favorecido. Retornado conforme recebido. 
        credorNome = retirarCaracteres(pagEmp.documentoPagamento.documento.credor.nome.maiusculo);
            
        se (defineTamanho(credorNome,30) > 30){credorNome = Caracteres.esquerda(credorNome, 30)}
        conteudoArquivoA += (credorNome + (Caracteres.repetir(' ', 30 - defineTamanho(credorNome,30))))
        
        //A.16 - 74 à 79 - Número do Documento Atribuído pela Empresa - número do agendamento atribuído pela empresa. Este número deverá evoluir de 1 em 1 para cada registro dentro do arquivo.
        /*se (defineTamanho(nroDocEmpre,6) > 6){nroDocEmpre = Caracteres.esquerda(nroDocEmpre, 6)}
        conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(nroDocEmpre,6))) + nroDocEmpre)    */
        //se (defineTamanho(numeroPagamento,6) > 6){numeroPagamento = Caracteres.esquerda(numeroPagamento, 6)}
        //conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(numeroPagamento,6))) + numeroPagamento)
          conteudoArquivoA += (Caracteres.repetir(' ', 6));   
      
      
        //A.17 - 80 à 93 - Filler - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA += (Caracteres.repetir(' ', 13))    
        
        //A.18 - 94 à 94 - Tipo de conta –Finalidade TED
       // se (agrupaMapa == 'POU'){conteudoArquivoA += '2'}senao{conteudoArquivoA += '1'}
        conteudoArquivoA += (Caracteres.repetir(' ', 1))  
      
        //A.19 - 95 à 101 - Data de vencimento - preencher com a data de vencimento do agendamento (DDMMAAAA)
        conteudoArquivoA += dataEfetivacaoPg.formatar('ddMMyyyy');
        
        //A.20 - 102 à 341 - Tipo de Moeda, preencher: “BRL” – Real; 
        conteudoArquivoA +='REA';  
                
        //A.21.  -  105 à 119 - Quantidade  de  Moeda-informar  a  quantidade  de  moeda  a  ser  convertida  para  os  tipos  USD,  UFR  e  TRD, para moeda BRL preencher zeros. Retornado conforme recebido. 
        conteudoArquivoA +='000000000000000';  
        
        //A.22  -  120 à 134 - Valor  do  Lançamento  -  informar  o  valor  do  lançamento  quando  tipo  de  moeda  BRL. 
        
        valor_emp         = Numeros.arredonda(pEmpValor, 2);
        // atualiza o valor total do lote      
        se(mapaRegistros[agrupador]){
            mapaRegistros[agrupador] << [
            valorTotalLote : mapaRegistros[agrupador].valorTotalLote  + valor_emp
            ]
        }
        // atualiza o valor total agrupado por credor e conta
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux]){
            mapaRegistros[agrupador].registrosLote[agrupadorAux] <<[ valorTotalCredorConta : mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta  + valor_emp ]
        }

        //valor_empSemPonto =  (""+valor_emp).substituir(".", ""); 
        valor_empSemPonto =  (""+mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta ).substituir(".", ""); 

        valor_totalSemPonto = (""+valorTotalLote).substituir(".", "");   
        
        conteudoArquivoA +=((Caracteres.repetir('0', 15 - defineTamanho(valor_empSemPonto,15)))+valor_empSemPonto);
        
        //A.23 - 135 à 143 - Número Documento Banco - preencher com zeros. Retornado com zeros. 
        conteudoArquivoA += (Caracteres.repetir(' ', 9));      
        
        //A.24 - 144 à 146 - Filler - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA +='   ';    
        
        //A.25 - 147 à 148 - Quantidade de Parcelas - preencher com a quantidade de parcelas a ser efetuado o pagamento, para pagamento único preencher com “01”
        conteudoArquivoA +='  ';   
        
        //A.26 - 149 à 149 - Indicador de Bloqueio, indica se as parcelas posteriores deverão ser efetivadas ou não.
        conteudoArquivoA +=' ';     
        
        //A.27 - 150 à 150 - Indicador Forma de Parcelamento, preencher: 
        conteudoArquivoA +=' ';   
        
        //A.28 - 151 à 152 - Período ou dia de vencimento, preencher com número desejado para o tratamento do Indicador da Forma de Parcelamento
        //fonte data vencimnto hoje.formatar('yyyy-MM-dd_kk-mm')
       //conteudoArquivoA += dataPagamento.formatar('dd');
        conteudoArquivoA +='  ';  
        //Datas.dia(dataPagamento);
        
        //A.29 - 153 à 154 - Número Parcela - Quando parcela única informar “00”. Retornado conforme recebido. 
        conteudoArquivoA += '  ';  
        
        //A.30 - 155 à 162 - Data da efetivação - na remessa deve ser preenchido com zeros. Retornado com a data efetiva do lançamento.
        conteudoArquivoA += '00000000';  
        
        //A.31  -  163 à 177 - Valor  Real  Efetivado  -  na  remessa  deve  ser  preenchidos  com  zeros.  Retornado  com  o  valor  efetivamente debitado/creditado. 
        conteudoArquivoA += '000000000000000';   
        
        //A.32 - 178 à 198 - Informação 2 - preencher com espaços. 
        /*Indica o motivo da transferência de recursos para contas de órgãos públicos. Conforme TAC/Decreto 7.507/2011
        Caso o motivo não for informado em campo adicional, então será gerado fixo "CONFORME ORDEM DE PAGAMENTO"
            Mínimo 20 posições */
        /*
        motivoCompletoA32 = "";
        
        se(motivoA32 == "01"){motivoCompletoA32 = "01 - Remuneração Magistério"}
        se(motivoA32 == "02"){motivoCompletoA32 = "02 - Obrigações Patronais Magistério"}
        se(motivoA32 == "03"){motivoCompletoA32 = "03 - Remuneração Pessoal Técnico Adminis"}    
        se(motivoA32 == "04"){motivoCompletoA32 = "04 - Obrigações Patronais Pessoais"}    
        se(motivoA32 == "50"){motivoCompletoA32 = "50 - Aplicação em Poupança"}    
        se(motivoA32 == "90"){motivoCompletoA32 = "90 - Migração Saldo Portaria 3992-FNS"}    
        se(motivoA32 == "93"){motivoCompletoA32 = "93 - Transferência Município Sem Gestão Plena"}    
        se(motivoA32 == "94"){motivoCompletoA32 = "94 - Folha Pagamento SUS"}        
        se(motivoA32 == "95"){motivoCompletoA32 = "95 - Pagamento Prestador Municipal"}        
        se(motivoA32 == "96"){motivoCompletoA32 = "96 - Pagamento Prestador Estadual"}        
        se(motivoA32 == "97"){motivoCompletoA32 = "97 - Pagamento Instituição Ensino"}        
        se(motivoA32 == "98"){motivoCompletoA32 = "98 - Transferência Tributos Retidos"}        
        se(motivoA32 == "99"){motivoCompletoA32 = "99 - Outros Pagamentos PJ Pública"}            
        
        se(motivoCompletoA32 == ""){
        motivoCompletoA32 = 'CONFORME ORDEM DE PAGAMENTO'
        } 
        
        conteudoArquivoA += (motivoCompletoA32 + (Caracteres.repetir(' ', 40 - defineTamanho(motivoCompletoA32,40))))
        */
         conteudoArquivoA += (Caracteres.repetir(' ',20));    
       // 199 à 230 - CPF/CNPJ
         
      se (tipoCredor == "JURIDICA"){  
            conteudoArquivoA += '000000';
              conteudoArquivoA += ((Caracteres.repetir('0', 14 - defineTamanho(cnpj,14)))+cnpj);     
        }senao{
            conteudoArquivoA += '000000000';
            conteudoArquivoA += ((Caracteres.repetir('0', 11 - defineTamanho(cpf,11)))+cpf);
        }
      
  
      
        //A.33 - 219 à 220 - Finalidade DOC – preencher: 
      conteudoArquivoA += (Caracteres.repetir(' ',2));   
      
      // 221 à 225 
       conteudoArquivoA += '00010';
       //se (agrupaMapa == 'DOC'){conteudoArquivoA += '01'}senao{conteudoArquivoA += '00'};
            
      //A.34 - 226 à 230 - Uso FEBRABAN - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA += (Caracteres.repetir(' ',5));   
        
        //A.35 - 231 à 231 - Aviso ao Favorecido - preencher conforme tabela P006. Retornado conforme recebido. 
       conteudoArquivoA += '0';    
        
        //A.36 - 232 à 242 - Ocorrências - preencher com espaços. Retornado conforme Tabela G059. 
       conteudoArquivoA += (Caracteres.repetir(' ',10));          
        
      // ------
     //   tipoRegistro = 'DetA';
        
        /* Envia dados de detalhe B
        ***************************/   
  //      tipoRegistro = 'DetB';
  //      contaLinhaLote = contaLinhaLote + 1
     //   nroSeq      = nroSeq      + 1
        
        //B.01 - Código do Banco = “341” 
    //    conteudoArquivoB += '341';  
        
        //B.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
     //   conteudoArquivoB += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
        
        //B.03 - Código do Registro = “3”.
     //   conteudoArquivoB += '3';   

        //imprimir mapaRegistros[agrupador]

        //B.04 - NSR - Número seqüencial do registro - este número deverá evoluir de 1 em 1 para cada registro dentro do lote de serviço.
       /* se(mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB == 0){
            nroSeqAux = "";
            nroSeqAux = ((mapaRegistros[agrupador].contadorLote + 1) + "");
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
            contadorAux = 0; 
            contadorAux = mapaRegistros[agrupador].contadorLote;
            mapaRegistros[agrupador] << [ contadorLote : mapaRegistros[agrupador].contadorLote + 1];
            mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ contadorRegistroB : contadorAux + 1];
        }senao{
            nroSeqAux = "";
            nroSeqAux = (mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB + "");
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
        }*/
        
        //B.05 - Código do segmento - “B”.
      //  conteudoArquivoB += 'B';  
        
        //B.06 - Uso FEBRABAN - preencher com espaços.
       // conteudoArquivoB += '   '; 
        
        //B.07 - Tipo de inscrição - Retornado conforme recebido. “1” = quando CPF (pessoa física) “2” = quando CNPJ (pessoa jurídica) 
        //B.08 - Número de inscrição CPF ou CNPJ
       /* se (tipoCredor == "JURIDICA"){  
            conteudoArquivoB += '2';
            conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cnpj,14)))+cnpj);     
        }senao{
            conteudoArquivoB += '1';
            conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cpf,14)))+cpf);
        }*/
        
        /* Buscando dados de endereço do credor
        *********************************************************/
        /*
        camposConfigCredor    = "credor.id, logradouro.nome, numero, complemento, bairro.nome, municipio(nome,uf), cep";
        criteriosConfigCredor = "credor.id = $idCredor";
        logradouro  = "";
        numero = 0;
        complemento  = "";
        bairro  = "";
        cidade  = "";
        uf  = "";
        cep = "";
        
        percorrer(dadosEndereco.busca(campos:camposConfigCredor, criterio: criteriosConfigCredor )) { dadosCredor ->
            // imprimir " => Fonte 7"
            logradouro  = retirarCaracteres(dadosCredor.logradouro.nome.maiusculo);
            numero      = dadosCredor.numero.maiusculo;
            complemento = retirarCaracteres(dadosCredor.complemento.maiusculo);
            bairro      = retirarCaracteres(dadosCredor.bairro.nome.maiusculo);
            cidade      = retirarCaracteres(dadosCredor.municipio.nome.maiusculo);
            uf          = dadosCredor.municipio.uf.maiusculo;
            cep         = dadosCredor.cep;
        }*/
        
        //B.09 - Logradouro - preencher com o nome da Rua, Avenida, Alameda. Retornado conforme recebido. 
       // se (defineTamanho(logradouro,30) > 30){logradouro = Caracteres.esquerda(logradouro, 30)}
      //  conteudoArquivoB += (logradouro + (Caracteres.repetir(' ', 30 - defineTamanho(logradouro,30))))
        
        //B.10 - Número no local - preencher com número do endereço. Retornado conforme recebido. 
     //   se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
     //   conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)
                
        //B.11 - Complemento - preencher com o complemento do endereço. Retornado conforme recebido.
     //   se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
    //    conteudoArquivoB += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))
      
        //B.12 - Bairro - preencher com o bairro do endereço. Retornado conforme recebido. 
     //   se (defineTamanho(bairro,15) > 15){bairro = Caracteres.esquerda(bairro, 15)}
     //   conteudoArquivoB += (bairro + (Caracteres.repetir(' ', 15 - defineTamanho(bairro,15))))
        
        //B.13 - Cidade - preencher com cidade do endereço. Retornado conforme recebido. 
      //  se (defineTamanho(cidade,20) > 20){cidade = Caracteres.esquerda(cidade, 20)}
     //   conteudoArquivoB += (cidade + (Caracteres.repetir(' ', 20 - defineTamanho(cidade,20))))
       
        //B.14 - CEP - Código de Endereçamento Postal. Retornado conforme recebido. 
        //B.15 - Complemento CEP - complemento do Código de Endereçamento Postal. Retornado conforme recebido. 
        //cepCredor = Caracteres.esquerda(cep,5);
      //  cepCredorCompl = Caracteres.direita(cep,3);
      //  conteudoArquivoB += (Caracteres.esquerda(cepCredor,5) + (Caracteres.repetir('0', 5 - defineTamanho(cepCredor,5))));
     //   conteudoArquivoB += (Caracteres.esquerda(cepCredorCompl,3) + (Caracteres.repetir(' ', 3 - defineTamanho(cepCredorCompl,3))));
        
        //B.16 - Sigla do Estado - Código da UF. Retornado conforme recebido. 
        //conteudoArquivoB += (Caracteres.esquerda(uf,2) + (Caracteres.repetir(' ', 2 - defineTamanho(uf,2)))); 
        
        //B.17 - Data de vencimento - preencher com a data de vencimento do agendamento para parcela única ou com a data de vencimento da primeira parcela, para agendamentos parcelados
        //conteudoArquivoB += dataEfetivacaoPg.formatar('ddMMyyyy');

        //B.18 - Valor do Documento - preencher com zeros. Retornado com zeros. 
        //conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.19 - Valor do Abatimento - preencher com zeros. Retornado com zeros. 
        //conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.20 - Valor do Desconto - preencher com zeros. Retornado com zeros. 
        //conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.21 - Valor da Mora - preencher com zeros. Retornado com zeros. 
        //conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.22 - Valor da Multa - preencher com zeros. Retornado com zeros. 
       // conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.23 - Código Documento Favorecido - preencher com espaços. Quando o campo 1.06 for “10” – OP, preencher com o nº do favorecido.  Nos demais casos, preencher com espaços. Retornado com espaços. 
       // codDoctoFavorecido = (Caracteres.repetir(' ', 15)) /* ---->>campo 1.06 nunca será 10*/
      //  conteudoArquivoB += codDoctoFavorecido;
        
        //B.24 - Uso da FEBRABAN - preencher com espaço. Retornado com espaços.   
      //  conteudoArquivoB += '               ';
      
       // tipoRegistro = 'DetB';
    
      }
           
        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
      /*
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
        }*/
        
        
        /* Envia dados do registro 'TRAILLER' de lote 5
        ***************************/   
        conteudoArquivo5 = ""
        
        //5.01 - Código do Banco = “341” 
        conteudoArquivo5 += '341';  
        
        //5.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
        conteudoArquivo5 += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
        
        //5.03 - Código do Registro = “5”.
        conteudoArquivo5 += '5';   
        
        //5.04 - Uso exclusivo FEBRABAN - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 9)); 
        
        //5.05 - Quantidade de registros no lote
        contadorLote = (mapaRegistros[agrupador].nsr ?: 0) + 2;
        conteudoArquivo5 += ((Caracteres.repetir('0', 6 - defineTamanho(contadorLote,6)))+contadorLote);
        
        //5.06 - Somatório dos valores 
        valorTrailerLoteAux = "";
        valorTrailerLoteAux = (mapaRegistros[agrupador].valorTotalLote + "").substituir(".","");
        conteudoArquivo5 +=((Caracteres.repetir('0', 18 - defineTamanho(valorTrailerLoteAux,18)))+valorTrailerLoteAux);
        
        //5.07 - Somatório qtde moedas
        conteudoArquivo5 += (Caracteres.repetir('0', 18));
        
        //5.08 - Número aviso débito
        conteudoArquivo5 += (Caracteres.repetir('0', 6));
        
        //5.09 - Uso exclusivo FEBRABAN 2 - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 165));
        
        //5.10 - Ocorrências
        conteudoArquivo5 += (Caracteres.repetir(' ', 10)); // 10 ajustar
        
        //tipoRegistro     = 'Reg5';        
        
        // atualizando o mapa já existente como trailler do lote em questão;
        mapaRegistros[agrupador] << [
        trailerLote : ajusta240(conteudoArquivo5)
        ];
        nroSeq = 0;
        //contaLinhaLote = 0;

    } // fim do percorrer pagEmp
}


/* Lendo itens de pagamento de subempenhos   
***************************************/
if(GERA_PAGTO_SUBEMPENHO){
    camposConfig    = "documentoPagamento.numeroCadastro.numero, pacote.id, documentoPagamento.valor, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.tipo, documentoPagamento.documento.credor.tipo, documentoPagamento.codigoBarras, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,contaBancariaCredor.conta.banco.numeroBanco,contaBancariaCredor.conta.agencia.numeroAgencia,contaBancariaCredor.conta.agencia.digitoAgencia,contaBancariaCredor.conta.numero,contaBancariaCredor.conta.digito,documentoPagamento.documento.credor.nome,documentoPagamento.id, documentoPagamento.documento.credor.id,documentoPagamento.identificadorContabil";
    criteriosConfig = "pacote.id = $pacoteId";

    pEmpValor   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    se (!loteServico){loteServico = 0;}
    contaLinhaLote = 0;
    nroSeq      = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    pAnulValor = 0;

    percorrer(dadosPagSubEmp.busca(campos:camposConfig, criterio: criteriosConfig )) { pagSubEmp ->
    //   imprimir " => Fonte 8"
    
    idPagamento           = pagSubEmp.documentoPagamento.id;
    identificadorContabil = pagSubEmp.documentoPagamento.identificadorContabil;
    pEmpValor             = pagSubEmp.documentoPagamento.valor;
    numeroPagamento       = pagSubEmp.documentoPagamento.numeroCadastro.numero;
    anulacaoTotal = 'N'
    //   imprimir " numero " + numeroPagamento
    
    percorrer(dadosAnlPagEmp.busca(campos:"pagamento.id, anulacao.valor", criterio: "pagamento.id = $identificadorContabil")) { anulPagEmp ->
    //   imprimir " => Fonte 9"
    pAnulValor  = anulPagEmp.anulacao.valor;
    pagtoId     = anulPagEmp.pagamento.id;

    se (identificadorContabil == pagtoId){
        pEmpValor   = pEmpValor - pAnulValor;

        se (pEmpValor == 0){anulacaoTotal = 'S'}
    }
    }   
    
    se (anulacaoTotal == 'S'){continuar()}

    numBanco      = pagSubEmp.contaBancariaCredor.conta.banco.numeroBanco;
    tipoCC        = pagSubEmp.contaBancariaCredor.conta.tipo;
    ehTed         = 'N';
    tipoCredor    = pagSubEmp.documentoPagamento.documento.credor.tipo;
    cnpj          = pagSubEmp.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
    cpf           = pagSubEmp.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
    idCredor      = pagSubEmp.documentoPagamento.documento.credor.id;
    codBarra      = pagSubEmp.documentoPagamento.codigoBarras;
    
    contHeaderLote  = ""
    agrupaMapa      = ""
    idPagamento     = idPagamento;
    
    se (!numBanco){numBanco=0}
    se (!tipoCC){tipoCC=""}
    
    percorrer(Dados.contabilidade.v1.credores.busca(campos: "id, tipo, credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza(numero,descricao)", criterio: "id = $idCredor")){ credor ->
        // imprimir " => Fonte 10"
        numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
        descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao;
    }
   
    /* Identifica o agrupamento que definirá header de lote e detalhes do arquivo
    *****************************************************************************/ 
    
    se (pEmpValor >= 3000){
        ehTed ='S'
    }senao{
        ehTed = 'N'
    }
    se (numBanco != '341'){
        se (ehTed == 'S'){
        formaLanc  = '41';
        agrupaMapa = 'TED';
        }senao{
        formaLanc  = '03'; 
        agrupaMapa = 'DOC';
        }
    }senao{
        se (tipoCC != "CORRENTE"){
        formaLanc  = '05';
        agrupaMapa = 'POU';
        }senao{
        formaLanc = '01';
        agrupaMapa = 'COR';
        }
    }
    
    /* Caso ainda não exista o registro do lote em questão, gera a linha e em seguida envia estes dados gerados para o mapa  
    ***********************************************************************************************************************/ 
    tipoRegistro     = 'Lote';
    credor       = 0;
    
    agrupador = [
        agrupaMapa   : agrupaMapa,
        pacoteId     : pacoteId,
        tipoRegistro : tipoRegistro
        // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
    ];

agrupadorAux = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pacoteId,
    tipoRegistro : tipoRegistro,
    docId        : idPagamento
];
    mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
    
    se(!mapaRegistros[agrupador]){

    se (anulacaoTotal == 'N'){
        
        loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor  
        
        //1. 001 à 003 - Código do banco
        contHeaderLote += '341';     
        
        //2. 004 à 007 - Lote de serviço
        contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(loteServico,4)))+loteServico);
        
        //3. 008 à 008 - Código de registro
        contHeaderLote += '1';     
        
        //4. 009 à 009 - Tipo de operação
        contHeaderLote += 'C'; //pagamento     
        
        //5. 010 à 011 - Tipo de serviço
        contHeaderLote += '20'; //PENDENTE if (segmento = 'K' ,'98','20')
        
        //6. 012 à 013 - Forma de lançamento
        contHeaderLote += formaLanc;
        
        //7. 014 à 016 - Versão do leiaute do lote  
        contHeaderLote += '041'; //padrão FEBRABAN Caixa
        
        //8. 017 à 017 - Filler
        contHeaderLote += ' ';  
        
        //9.  018  018  9(001)  Tipo de inscrição 
        contHeaderLote += '2';
        
        //10.  019  032  9(014)  Número da inscrição   
        contHeaderLote += pCnpjEntidade;
        
        //11.  033  038  9(006)  Código Convênio no Banco 
        contHeaderLote += ((Caracteres.repetir('0', 6 - defineTamanho(codConvenioBanco,6))) + codConvenioBanco) 
        
        //12.  039  040  9(002)  Tipo de Compromisso 
        contHeaderLote += '01'//PENDENTE if (segmento='K','03',right('00' + string( tipo_compromisso ) , 2))  
        
        //13.  041  044  9(004)  Código do compromisso - Campo adicional no cadastro da conta
        contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(codCompromisso,4))) + codCompromisso)
        
        //14.  045  046  X(002)  Parâmetro de transmissão - Campo adicional no cadastro da conta
        contHeaderLote += ((Caracteres.repetir('0', 2 - defineTamanho(parTransmissao,2))) + parTransmissao) 
        
        //15.  047  052  X(006)  Filler 
        contHeaderLote += '      '
        
        //16.  053  057  9(005)  Agencia da Conta Corrente 
        se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade);
            
        //17.  058  058  X(001)  DV da Agência 
        se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
        contHeaderLote += (pDigAgenciaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigAgenciaEntidade,1))));
        
        //18.  059  070  9(012)  Número da Conta Corrente (de 59 a 62 operação e de 63 a 70 num da conta)
        contHeaderLote += ('0006');
        se (defineTamanho(pContaEntidade,8) > 8){pContaEntidade = Caracteres.esquerda(pContaEntidade, 8)}
        contHeaderLote += ((Caracteres.repetir('0', 8 - defineTamanho(pContaEntidade,8))) + pContaEntidade);
                
        //19.  071  071  X(001)  DV da Conta Corrente 
        se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
        contHeaderLote += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1))));
        
        //20.  072  072  X(001)  Dígito da Agência/Conta
        contHeaderLote += " "
        
        //21.  073  102  X(030)  Nome da Empresa 
        se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
        contHeaderLote += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30))))
        
        //22.  103  142  X(040)  Mensagem de Aviso 1 
        contHeaderLote += (Caracteres.repetir(' ', 40)) 
        
        /*Lendo dados da entidade
        ***************************/
        
        camposConfigEntidade    = "id, endereco,numero,complemento,municipio.nome,cep,municipio.estado.uf";
        criteriosConfigEntidade = "id = $pIdEntidade";
        
        percorrer(dadosEntidades.busca(campos:camposConfigEntidade, criterio: criteriosConfigEntidade )) { dadosEntidade ->
        //   imprimir " => Fonte 11"
        endereco    = retirarCaracteres(dadosEntidade.endereco.maiusculo);
        complemento = retirarCaracteres(dadosEntidade.complemento.maiusculo);
        municipio   = retirarCaracteres(dadosEntidade.municipio.nome.maiusculo);
        
        //23.  143  172  X(030)  Logradouro 
        se (defineTamanho(endereco,30) > 30){endereco = Caracteres.esquerda(endereco, 30)}
        contHeaderLote += (endereco + (Caracteres.repetir(' ', 30 - defineTamanho(endereco,30))))
        
        //24.  173  177  9(005)  Número no local 
        numero = dadosEntidade.numero;
        se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)
                
        //25.  178  192  X(015)  Complemento 
        se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
        contHeaderLote += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))
        
        //26.  193  212  X(020)  Cidade 
        se (defineTamanho(municipio,20) > 20){municipio = Caracteres.esquerda(municipio, 20)}
        contHeaderLote += (municipio + (Caracteres.repetir(' ', 20 - defineTamanho(municipio,20))))
        
        //27.  213  217  9(005)  CEP
        //28.  218  220  X(003)  Complemento CEP
        cepEntidade = 0;
        cepEntidade = dadosEntidade.cep;
        se (cepEntidade == 0){
        contHeaderLote += "00000   ";
        }senao{
            contHeaderLote += (Caracteres.esquerda(cepEntidade,8) + (Caracteres.repetir('0', 8 - defineTamanho(cepEntidade,8))));
        }
        
        //29.  221  222  X(002)  Sigla do Estado 
        contHeaderLote += (dadosEntidade.municipio.estado.uf + (Caracteres.repetir(' ', 2 - defineTamanho(dadosEntidade.municipio.estado.uf,2))))
        
        //30.  223  230  X(008)  Uso exclusivo FEBRABAN 
        contHeaderLote += "        "   
        
        //31.  231  240  X(010)  Ocorrências     
        contHeaderLote += "         "
        }        

        listaItensLote = []
        itensLote = [];


        mapaRegistrosLote[agrupadorAux] = [ valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;

        // criação do mapa principal
        mapaRegistros[agrupador] = [
        listaLote : contHeaderLote,
        loteServico : loteServico,
        trailerLote : "",
        valorTotalLote: 0.0,
        contadorLote : 0,
        
        
        nsr : 0,nsr : 0,registrosLote : mapaRegistrosLote ,
        ]; 
            nroSeq = 0;
        } // se empenho não está totalmente anulado
    } // se existe mapa


    // ao sair desse if teremos a certeza de que existe um registro dentro do mapa para aquele agrupamento!!!
    // caso já exista um registro para a chave agrupador dentro do mapa principal, vamos verificar se existe algum registro para o mapa auxiliar responsável por agrupar os registros por credor e conta.
    se(!mapaRegistros[agrupador].registrosLote[agrupadorAux]){
        itensLote = [];
        mapaRegistros[agrupador].registrosLote[agrupadorAux] = [ valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
    }

    conteudoArquivoA = "";
    conteudoArquivoB = "";
    conteudoArquivoJ = "";
    nroSeq = 0;
    
    /* Envia dados de detalhe A
    ***************************/   
    nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
    nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
    contaLinhaLote = contaLinhaLote + 1 
    
    se (codBarra == ""){
        
        tipoRegistro = 'DetA';
        
        //1. 001 à 003 - Código do banco
        conteudoArquivoA += '341';     
        
        //2. 004 à 007 - Lote de serviço
        conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico)                    
        
        //3. 008 à 008 - Código de registro
        conteudoArquivoA += '3';     
        
//4. 009 à 013 - Número Sequencial do Registro
mapaRegistros[agrupador].nsr = (mapaRegistros[agrupador].nsr ?: 0) + 1
nroSeqAux = "" + mapaRegistros[agrupador].nsr
conteudoArquivoA += (Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux, 5))) + nroSeqAux

//5. 014 à 014 - Código do segmento
        conteudoArquivoA += 'A';       
        
        //6. 015 à 015 - Tipo de movimento (0-Inclusão e 9-Exclusão)
        conteudoArquivoA +='0';      
        
        //7. 016 à 017 - Código instrução movimento
        conteudoArquivoA +='00';    
        
        //A.08 - 18 à 20 - Câmara de Compensação 
        se ((formaLanc=='03')|| (formaLanc=='01')){conteudoArquivoA +='700'}senao{conteudoArquivoA +='018'}   
            
        //A.09 - 21 à 23 - Código Banco de Destino - código do Banco do favorecido. 
        codBancoFavorecido = pagSubEmp.contaBancariaCredor.conta.banco.numeroBanco;
        conteudoArquivoA +=((Caracteres.repetir('0', 3 - defineTamanho(codBancoFavorecido,3)))+codBancoFavorecido)  
            
        //A.10 - 24 à 28 - Código da Agência de Destino - código da Agência do favorecido. 
        numeroAgenciaCredor = pagSubEmp.contaBancariaCredor.conta.agencia.numeroAgencia;
        se (defineTamanho(numeroAgenciaCredor,5) > 5){numeroAgenciaCredor = Caracteres.esquerda(numeroAgenciaCredor, 5)}
        conteudoArquivoA += ((Caracteres.repetir('0', 5 - defineTamanho(numeroAgenciaCredor,5))) + numeroAgenciaCredor)
        
        //A.11  -  29 à 29 - DV  Agência  de  Destino  -  preencher  com  o  dígito  verificador  da  Agência  do  favorecido. 
        digitoAgenciaCredor = pagSubEmp.contaBancariaCredor.conta.agencia.digitoAgencia;
        se (defineTamanho(digitoAgenciaCredor,1) > 1){digitoAgenciaCredor = Caracteres.esquerda(digitoAgenciaCredor, 1)}
        conteudoArquivoA += (digitoAgenciaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoAgenciaCredor,1))));

        //A.12 - 30 à 41 - Conta Corrente Destino (de 30 a 33 operação da conta e de 34 a 41 número da conta)
        se (codBancoFavorecido != '341'){
        tipoCC = "00";
        }senao{

        se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]==false){
            se (tipoCC == "CORRENTE"){
            se (tipoCredor == "JURIDICA"){
                tipoCC = "03";
            }senao{
                tipoCC = "01";}
            }
            // ver o tipo 002 – Conta Simples de Pessoa Física;
            se (tipoCC == "POUPANCA"){
            se (tipoCredor == "JURIDICA"){
                tipoCC = "22";
            }senao{
                    tipoCC = "13";}
            }
        }
        
        se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]){
            tipoCC = "06";
        }
        }
        
    /* falta implementar demais tipos da tabela:
    001 – Conta Corrente de Pessoa Física; ok
    002 – Conta Simples de Pessoa Física; 
    003 – Conta Corrente de Pessoa Jurídica; ok
    006 – Entidades Públicas; ok
    007 – Depósitos Instituições Financeiras;
    013 – Poupança de Pessoa Física; ok
    022 – Poupança de Pessoa Jurídica; ok
    028 – Poupança de Crédito Imobiliário;
    043 – Depósitos Lotéricos.
    */
        //@TES-6837: Adequado para que sejam gerados todos os número da Conta do Credor
        //conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(tipoCC,4))) + tipoCC) 
        
        numConta = pagSubEmp.contaBancariaCredor.conta.numero;
        se(numConta.expressao(~/0|1|2|3|4|5|6|7|8|9/).encontrouPadrao() == true){
            numConta = numConta;
            }senao{
            numConta = 0;
            }
        /*se (defineTamanho(numConta,8) > 8){numConta = Caracteres.esquerda(numConta, 8)}
        conteudoArquivoA += ((Caracteres.repetir('0', 8 - defineTamanho(numConta,8))) + numConta)*/
        se (defineTamanho(numConta,12) > 12){numConta = Caracteres.direita(numConta, 12)}
        conteudoArquivoA += ((Caracteres.repetir('0', 12 - defineTamanho(numConta,12))) + numConta)
                
        //A.13  -  42 à 42 - DV  Conta  Destino  -  preencher  com  o  dígito  verificador  da  conta corrente  do  favorecido.  Quando  o  banco  for diferente de 341 e não houver DV, preencher com espaços.
        digitoContaCredor = pagSubEmp.contaBancariaCredor.conta.digito;
        se (defineTamanho(digitoContaCredor,1) > 1){digitoContaCredor = Caracteres.esquerda(digitoContaCredor, 1)}
        conteudoArquivoA += (digitoContaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoContaCredor,1))));

        //A.14 - 43 à 43 - DV Agência/Conta Destino - preencher com espaço. Retornado com espaço. 
        conteudoArquivoA +=' ';  
        
        //A.15 - 44 à 73 - Nome do terceiro - favorecido. Retornado conforme recebido. 
        credorNome = retirarCaracteres(pagSubEmp.documentoPagamento.documento.credor.nome.maiusculo);
            
        se (defineTamanho(credorNome,30) > 30){credorNome = Caracteres.esquerda(credorNome, 30)}
        conteudoArquivoA += (credorNome + (Caracteres.repetir(' ', 30 - defineTamanho(credorNome,30))))
        
        //A.16 - 74 à 79 - Número do Documento Atribuído pela Empresa - número do agendamento atribuído pela empresa. Este número deverá evoluir de 1 em 1 para cada registro dentro do arquivo.
        /*se (defineTamanho(nroDocEmpre,6) > 6){nroDocEmpre = Caracteres.esquerda(nroDocEmpre, 6)}
        conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(nroDocEmpre,6))) + nroDocEmpre)*/
        se (defineTamanho(numeroPagamento,6) > 6){numeroPagamento = Caracteres.esquerda(numeroPagamento, 6)}
        conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(numeroPagamento,6))) + numeroPagamento)    
                
        //A.17 - 80 à 92 - Filler - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA += (Caracteres.repetir(' ', 13))    
        
        //A.18 - 93 à 93 - Tipo de conta –Finalidade TED
        se (agrupaMapa == 'POU'){conteudoArquivoA += '2'}senao{conteudoArquivoA += '1'}
        
        //A.19 - 94 à 101 - Data de vencimento - preencher com a data de vencimento do agendamento (DDMMAAAA)
        conteudoArquivoA += dataEfetivacaoPg.formatar('ddMMyyyy');

        
        //A.20 - 102 à 341 - Tipo de Moeda, preencher: “BRL” – Real; 
        conteudoArquivoA +='REA';  
                
        //A.21.  -  105 à 119 - Quantidade  de  Moeda  -  informar  a  quantidade  de  moeda  a  ser  convertida  para  os  tipos  USD,  UFR  e  TRD, quando moeda BRL preencher com zeros. Retornado conforme recebido. 
        conteudoArquivoA +='000000000000000';  
        
        //A.22  -  120 à 134 - Valor  do  Lançamento  -  informar  o  valor  do  lançamento  quando  tipo  de  moeda  BRL. 
        
        valor_emp         = Numeros.arredonda(pEmpValor, 2);
        // atualiza o valor total do lote      
        se(mapaRegistros[agrupador]){
            mapaRegistros[agrupador] << [
            valorTotalLote : mapaRegistros[agrupador].valorTotalLote  + valor_emp
            ]
        }
        // atualiza o valor total agrupado por credor e conta
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux]){
            mapaRegistros[agrupador].registrosLote[agrupadorAux] <<[ valorTotalCredorConta : mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta  + valor_emp ]
        }

        //valor_empSemPonto =  (""+valor_emp).substituir(".", ""); 
        valor_empSemPonto =  (""+mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta ).substituir(".", ""); 

        valor_totalSemPonto = (""+valorTotalLote).substituir(".", "");   
        
        conteudoArquivoA +=((Caracteres.repetir('0', 15 - defineTamanho(valor_empSemPonto,15)))+valor_empSemPonto);
        
        //A.23 - 135 à 143 - Número Documento Banco - preencher com zeros. Retornado com zeros. 
        conteudoArquivoA +='000000000';    
        
        //A.24 - 144 à 146 - Filler - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA +='   ';    
        
        //A.25 - 147 à 148 - Quantidade de Parcelas - preencher com a quantidade de parcelas a ser efetuado o pagamento, para pagamento único preencher com “01”
        conteudoArquivoA +='01';   
        
        //A.26 - 149 à 149 - Indicador de Bloqueio, indica se as parcelas posteriores deverão ser efetivadas ou não.
        conteudoArquivoA +='N';     
        
        //A.27 - 150 à 150 - Indicador Forma de Parcelamento, preencher: 
        conteudoArquivoA +='1';   
        
        //A.28 - 151 à 152 - Período ou dia de vencimento, preencher com número desejado para o tratamento do Indicador da Forma de Parcelamento
        //fonte data vencimnto hoje.formatar('yyyy-MM-dd_kk-mm')
        conteudoArquivoA += dataPagamento.formatar('dd');
        //Datas.dia(dataPagamento);
        
        //A.29 - 153 à 154 - Número Parcela - Quando parcela única informar “00”. Retornado conforme recebido. 
        conteudoArquivoA += '00';  
        
        //A.30 - 155 à 162 - Data da efetivação - na remessa deve ser preenchido com zeros. Retornado com a data efetiva do lançamento.
        conteudoArquivoA += '00000000';  
        
        //A.31  -  163 à 177 - Valor  Real  Efetivado  -  na  remessa  deve  ser  preenchidos  com  zeros.  Retornado  com  o  valor  efetivamente debitado/creditado. 
        conteudoArquivoA += '000000000000000';   
        
        //A.32 - 178 à 217 - Informação 2 - preencher com espaços. 
        /*Indica o motivo da transferência de recursos para contas de órgãos públicos. Conforme TAC/Decreto 7.507/2011
        Caso o motivo não for informado em campo adicional, então será gerado fixo "CONFORME ORDEM DE PAGAMENTO"
            Mínimo 20 posições */
        
        motivoCompletoA32 = "";
        
        se(motivoA32 == "01"){motivoCompletoA32 = "01 - Remuneração Magistério"}
        se(motivoA32 == "02"){motivoCompletoA32 = "02 - Obrigações Patronais Magistério"}
        se(motivoA32 == "03"){motivoCompletoA32 = "03 - Remuneração Pessoal Técnico Adminis"}    
        se(motivoA32 == "04"){motivoCompletoA32 = "04 - Obrigações Patronais Pessoais"}    
        se(motivoA32 == "50"){motivoCompletoA32 = "50 - Aplicação em Poupança"}    
        se(motivoA32 == "90"){motivoCompletoA32 = "90 - Migração Saldo Portaria 3992-FNS"}    
        se(motivoA32 == "93"){motivoCompletoA32 = "93 - Transferência Município Sem Gestão Plena"}    
        se(motivoA32 == "94"){motivoCompletoA32 = "94 - Folha Pagamento SUS"}        
        se(motivoA32 == "95"){motivoCompletoA32 = "95 - Pagamento Prestador Municipal"}        
        se(motivoA32 == "96"){motivoCompletoA32 = "96 - Pagamento Prestador Estadual"}        
        se(motivoA32 == "97"){motivoCompletoA32 = "97 - Pagamento Instituição Ensino"}        
        se(motivoA32 == "98"){motivoCompletoA32 = "98 - Transferência Tributos Retidos"}        
        se(motivoA32 == "99"){motivoCompletoA32 = "99 - Outros Pagamentos PJ Pública"}            
        
        se(motivoCompletoA32 == ""){
        motivoCompletoA32 = 'CONFORME ORDEM DE PAGAMENTO'
        } 
        conteudoArquivoA += (motivoCompletoA32 + (Caracteres.repetir(' ', 40 - defineTamanho(motivoCompletoA32,40)))) 
        
        //A.33 - 218 à 219 - Finalidade DOC – preencher: 
        se (agrupaMapa == 'DOC'){conteudoArquivoA += '01'}senao{conteudoArquivoA += '00'};
            
            //A.34 - 220 à 229 - Uso FEBRABAN - preencher com espaços. Retornado com espaços. 
            conteudoArquivoA += '          '; 
        
        //A.35 - 230 à 230 - Aviso ao Favorecido - preencher conforme tabela P006. Retornado conforme recebido. 
        conteudoArquivoA += '0';    
        
        //A.36 - 231 à 240 - Ocorrências - preencher com espaços. Retornado conforme Tabela G059. 
        conteudoArquivoA += '          ';         
        
        
        tipoRegistro = 'DetA';
        
        /* Envia dados de detalhe B
        ***************************/   
        tipoRegistro = 'DetB';
        contaLinhaLote = contaLinhaLote + 1
        nroSeq      = nroSeq      + 1
        
        //B.01 - Código do Banco = “341” 
        conteudoArquivoB += '341';  
        
        //B.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
        conteudoArquivoB += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
        
        //B.03 - Código do Registro = “3”.
        conteudoArquivoB += '3';   

        //imprimir mapaRegistros[agrupador]

        //B.04 - NSR - Número seqüencial do registro - este número deverá evoluir de 1 em 1 para cada registro dentro do lote de serviço.
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB == 0){
            nroSeqAux = "";
            nroSeqAux = ((mapaRegistros[agrupador].contadorLote + 1) + "");
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
            contadorAux = 0; 
            contadorAux = mapaRegistros[agrupador].contadorLote;
            mapaRegistros[agrupador] << [ contadorLote : mapaRegistros[agrupador].contadorLote + 1];
            mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ contadorRegistroB : contadorAux + 1];
        }senao{
            nroSeqAux = "";
            nroSeqAux = (mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB + "");
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
        }
        
        //B.05 - Código do segmento - “B”.
        conteudoArquivoB += 'B';  
        
        //B.06 - Uso FEBRABAN - preencher com espaços.
        conteudoArquivoB += '   '; 
        
        //B.07 - Tipo de inscrição - Retornado conforme recebido. “1” = quando CPF (pessoa física) “2” = quando CNPJ (pessoa jurídica) 
        //B.08 - Número de inscrição CPF ou CNPJ
        se (tipoCredor == "JURIDICA"){  
            conteudoArquivoB += '2';
            conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cnpj,14)))+cnpj);     
        }senao{
            conteudoArquivoB += '1';
            conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cpf,14)))+cpf);
        }
        
        /* Buscando dados de endereço do credor
        *********************************************************/
        
        camposConfigCredor    = "credor.id, logradouro.nome, numero, complemento, bairro.nome, municipio(nome,uf), cep";
        criteriosConfigCredor = "credor.id = $idCredor";
        logradouro  = "";
        numero = 0;
        complemento  = "";
        bairro  = "";
        cidade  = "";
        uf  = "";
        cep = "";
        
        percorrer(dadosEndereco.busca(campos:camposConfigCredor, criterio: criteriosConfigCredor )) { dadosCredor ->
            // imprimir " => Fonte 12"
            logradouro  = retirarCaracteres(dadosCredor.logradouro.nome.maiusculo);
            numero      = dadosCredor.numero.maiusculo;
            complemento = retirarCaracteres(dadosCredor.complemento.maiusculo);
            bairro      = retirarCaracteres(dadosCredor.bairro.nome.maiusculo);
            cidade      = retirarCaracteres(dadosCredor.municipio.nome.maiusculo);
            uf          = dadosCredor.municipio.uf.maiusculo;
            cep         = dadosCredor.cep;
        }
        
        //B.09 - Logradouro - preencher com o nome da Rua, Avenida, Alameda. Retornado conforme recebido. 
        se (defineTamanho(logradouro,30) > 30){logradouro = Caracteres.esquerda(logradouro, 30)}
        conteudoArquivoB += (logradouro + (Caracteres.repetir(' ', 30 - defineTamanho(logradouro,30))))
        
        //B.10 - Número no local - preencher com número do endereço. Retornado conforme recebido. 
        se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
        conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)
                
        //B.11 - Complemento - preencher com o complemento do endereço. Retornado conforme recebido.
        se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
        conteudoArquivoB += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))
        
        //B.12 - Bairro - preencher com o bairro do endereço. Retornado conforme recebido. 
        se (defineTamanho(bairro,15) > 15){bairro = Caracteres.esquerda(bairro, 15)}
        conteudoArquivoB += (bairro + (Caracteres.repetir(' ', 15 - defineTamanho(bairro,15))))
        
        //B.13 - Cidade - preencher com cidade do endereço. Retornado conforme recebido. 
        se (defineTamanho(cidade,20) > 20){cidade = Caracteres.esquerda(cidade, 20)}
        conteudoArquivoB += (cidade + (Caracteres.repetir(' ', 20 - defineTamanho(cidade,20))))
        
        //B.14 - CEP - Código de Endereçamento Postal. Retornado conforme recebido. 
        //B.15 - Complemento CEP - complemento do Código de Endereçamento Postal. Retornado conforme recebido. 
        cepCredor = Caracteres.esquerda(cep,5);
        cepCredorCompl = Caracteres.direita(cep,3);
        conteudoArquivoB += (Caracteres.esquerda(cepCredor,5) + (Caracteres.repetir('0', 5 - defineTamanho(cepCredor,5))));
        conteudoArquivoB += (Caracteres.esquerda(cepCredorCompl,3) + (Caracteres.repetir(' ', 3 - defineTamanho(cepCredorCompl,3))));
        
        //B.16 - Sigla do Estado - Código da UF. Retornado conforme recebido. 
        conteudoArquivoB += (Caracteres.esquerda(uf,2) + (Caracteres.repetir(' ', 2 - defineTamanho(uf,2)))); 
        
        //B.17 - Data de vencimento - preencher com a data de vencimento do agendamento para parcela única ou com a data de vencimento da primeira parcela, para agendamentos parcelados
        conteudoArquivoB += dataEfetivacaoPg.formatar('ddMMyyyy');


        //B.18 - Valor do Documento - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.19 - Valor do Abatimento - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.20 - Valor do Desconto - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.21 - Valor da Mora - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.22 - Valor da Multa - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.23 - Código Documento Favorecido - preencher com espaços. Quando o campo 1.06 for “10” – OP, preencher com o nº do favorecido.  Nos demais casos, preencher com espaços. Retornado com espaços. 
        codDoctoFavorecido = (Caracteres.repetir(' ', 15)) /* ---->>campo 1.06 nunca será 10*/
        conteudoArquivoB += codDoctoFavorecido;
        
        //B.24 - Uso da FEBRABAN - preencher com espaço. Retornado com espaços.   
        conteudoArquivoB += '               ';
        
        tipoRegistro = 'DetB';
    
        }
            
        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
        }
        
        
        /* Envia dados do registro 'TRAILLER' de lote 5
        ***************************/   
        conteudoArquivo5 = ""
        
        //5.01 - Código do Banco = “341” 
        conteudoArquivo5 += '341';  
        
        //5.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
        conteudoArquivo5 += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
        
        //5.03 - Código do Registro = “5”.
        conteudoArquivo5 += '5';   
        
        //5.04 - Uso exclusivo FEBRABAN - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 9)); 
        
        //5.05 - Quantidade de registros no lote
        contadorLote = (mapaRegistros[agrupador].nsr ?: 0) + 2;
        conteudoArquivo5 += ((Caracteres.repetir('0', 6 - defineTamanho(contadorLote,6)))+contadorLote);
        
        //5.06 - Somatório dos valores 
        valorTrailerLoteAux = "";
        valorTrailerLoteAux = (mapaRegistros[agrupador].valorTotalLote + "").substituir(".","");
        conteudoArquivo5 +=((Caracteres.repetir('0', 18 - defineTamanho(valorTrailerLoteAux,18)))+valorTrailerLoteAux);
        
        //5.07 - Somatório qtde moedas
        conteudoArquivo5 += (Caracteres.repetir('0', 18));
        
        //5.08 - Número aviso débito
        conteudoArquivo5 += (Caracteres.repetir('0', 6));
        
        //5.09 - Uso exclusivo FEBRABAN 2 - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 165));
        
        //5.10 - Ocorrências
        conteudoArquivo5 += (Caracteres.repetir(' ', 10)); // 10 ajustar
        
        //tipoRegistro     = 'Reg5';        
        
        // atualizando o mapa já existente como trailler do lote em questão;
        mapaRegistros[agrupador] << [
        trailerLote : ajusta240(conteudoArquivo5)
        ];
        nroSeq = 0;
        //contaLinhaLote = 0;

    } // fim do percorrer pagSubEmp
}


/* Lendo itens de pagamento de despesa extra   
***************************************/
if(GERA_PAGTO_DESPESA_EXTRA){
    camposConfig    = "documentoPagamento.numeroCadastro.numero, id, pacote.id, documentoPagamento.valor, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.tipo, documentoPagamento.documento.credor.tipo, documentoPagamento.codigoBarras, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,contaBancariaCredor.conta.banco.numeroBanco,contaBancariaCredor.conta.agencia.numeroAgencia,contaBancariaCredor.conta.agencia.digitoAgencia,contaBancariaCredor.conta.numero,contaBancariaCredor.conta.digito,documentoPagamento.documento.credor.nome,documentoPagamento.id, contaBancariaCredor.credor.id";
    criteriosConfig = "pacote.id = $pacoteId";

    pDespexValor   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    se (!loteServico){loteServico = 0;}
    contaLinhaLote = 0;
    nroSeq      = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    pAnulValor = 0;
    ehAnulada = 'N';

    percorrer(dadosPagDespex.busca(campos:camposConfig, criterio: criteriosConfig )) { pagDespex ->
    //   imprimir " => Fonte 18"
    idDespex        = pagDespex.id;
    pDespexValor    = pagDespex.documentoPagamento.valor;
    numeroPagamento = pagDespex.documentoPagamento.numeroCadastro.numero
    
    ehAnulada = 'N'
    
    percorrer(dadosAnlDespex.busca(campos:"documentoPagamentoDespesaExtra.pacote.id, documentoPagamentoDespesaExtra.id", criterio: "documentoPagamentoDespesaExtra.pacote.id = $pacoteId and documentoPagamentoDespesaExtra.id = $idDespex")) { anulDespex ->
        // imprimir " => Fonte 19"
        idAnlDespex = anulDespex.documentoPagamentoDespesaExtra.id;
        se (idAnlDespex == idDespex){
        ehAnulada = 'S';
        }
    } 
    
    se (ehAnulada == 'S'){continuar()}
    
    numBanco    = pagDespex.contaBancariaCredor.conta.banco.numeroBanco;
    
    tipoCC      = pagDespex.contaBancariaCredor.conta.tipo;
    ehTed       = 'N';
    tipoCredor  = pagDespex.documentoPagamento.documento.credor.tipo;
    cnpj        = pagDespex.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
    cpf         = pagDespex.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
    idPagamento = pagDespex.documentoPagamento.id;
    idCredor    = pagDespex.contaBancariaCredor.credor.id;
    codBarra    = pagDespex.documentoPagamento.codigoBarras;
    
    contHeaderLote  = ""
    agrupaMapa      = ""
    idPagamento     = idPagamento;
    
    se (!numBanco){numBanco=0}
    se (!tipoCC){tipoCC=""}
    
    percorrer(Dados.contabilidade.v1.credores.busca(campos: "id, tipo, credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza(numero,descricao)", criterio: "id = $idCredor")){ credor ->
        //  imprimir " => Fonte 20"
        numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
        descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao; 
    }
    /* Identifica o agrupamento que definirá header de lote e detalhes do arquivo
    *****************************************************************************/ 
    
    se (pDespexValor >= 0){
        ehTed ='S'
    }senao{
        ehTed = 'N'
    }
    se (numBanco != '341'){
        se (ehTed == 'S'){
        formaLanc  = '41';
        agrupaMapa = 'TED';
        }senao{
        formaLanc  = '03'; 
        agrupaMapa = 'DOC';
        }
    }senao{
        se (tipoCC != "CORRENTE"){
        formaLanc  = '05';
        agrupaMapa = 'POU';
        }senao{
        formaLanc = '01';
        agrupaMapa = 'COR';
        }
    }
    
    /* Caso ainda não exista o registro do lote em questão, gera a linha e em seguida envia estes dados gerados para o mapa  
    ***********************************************************************************************************************/ 
    tipoRegistro     = 'Lote';
    credor       = 0;
    
    agrupador = [
        agrupaMapa   : agrupaMapa,
        pacoteId     : pacoteId,
        tipoRegistro : tipoRegistro
        // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
    ];

    agrupadorAux = [
        agrupaMapa   : agrupaMapa,
        pacoteId     : pacoteId,
        tipoRegistro : tipoRegistro,
        credor       : idCredor,
        numeroContaCredor : pagDespex.contaBancariaCredor.conta.numero,
        digitoContaCredor :  pagDespex.contaBancariaCredor.conta.digito  
    ];
    mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
    
    se(!mapaRegistros[agrupador]){
        se (ehAnulada = 'N'){
    
        loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor  
        
        //1. 001 à 003 - Código do banco
        contHeaderLote += '341';     
        
        //2. 004 à 007 - Lote de serviço
        contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(loteServico,4)))+loteServico);
        
        //3. 008 à 008 - Código de registro
        contHeaderLote += '1';     
        
        //4. 009 à 009 - Tipo de operação
        contHeaderLote += 'C'; //pagamento     
        
        //5. 010 à 011 - Tipo de serviço
        contHeaderLote += '20'; //PENDENTE if (segmento = 'K' ,'98','20')
        
        //6. 012 à 013 - Forma de lançamento
        contHeaderLote += formaLanc;
        
        //7. 014 à 016 - Versão do leiaute do lote  
        contHeaderLote += '040'; //padrão FEBRABAN Caixa
        
        //8. 017 à 017 - Filler
        contHeaderLote += ' ';  
        
        //9.  018  018  9(001)  Tipo de inscrição 
        contHeaderLote += '2';
        
        //10.  019  032  9(014)  Número da inscrição   
        contHeaderLote += pCnpjEntidade;
        
        //11.  033  038  9(006)  Código Convênio no Banco 
        contHeaderLote += ((Caracteres.repetir(' ', 6 - defineTamanho(codConvenioBanco,6))) + codConvenioBanco) 
        
        //12.  039  040  9(002)  Tipo de Compromisso 
        contHeaderLote += '  '//PENDENTE if (segmento='K','03',right('00' + string( tipo_compromisso ) , 2))  
        
        //13.  041  044  9(004)  Código do compromisso - Campo adicional no cadastro da conta
        contHeaderLote += ((Caracteres.repetir(' ', 4 - defineTamanho(codCompromisso,4))) + codCompromisso)
        
        //14.  045  046  X(002)  Parâmetro de transmissão - Campo adicional no cadastro da conta
        contHeaderLote += ((Caracteres.repetir(' ', 2 - defineTamanho(parTransmissao,2))) + parTransmissao) 
        
        //15.  047  052  X(006)  Filler 
        contHeaderLote += '      '
        
        //16.  053  057  9(005)  Agencia da Conta Corrente 
        se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade);
            
        //17.  058  058  X(001)  DV da Agência 
        se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
        contHeaderLote += (pDigAgenciaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigAgenciaEntidade,1))));
        
        //18.  059  070  9(012)  Número da Conta Corrente (de 59 a 62 operação e de 63 a 70 num da conta)
        contHeaderLote += ('0000');
        se (defineTamanho(pContaEntidade,8) > 8){pContaEntidade = Caracteres.esquerda(pContaEntidade, 8)}
        contHeaderLote += ((Caracteres.repetir('0', 8 - defineTamanho(pContaEntidade,8))) + pContaEntidade);
            
        //19.  071  071  X(001)  DV da Conta Corrente 
     
         contHeaderLote += " "
        //20.  072  072  X(001)  Dígito da Agência/Conta
        se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
        contHeaderLote += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1))));
        
        //21.  073  102  X(030)  Nome da Empresa 
        se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
        contHeaderLote += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30))))
        
        //22.  103  142  X(040)  Mensagem de Aviso 1 
        contHeaderLote += (Caracteres.repetir(' ', 40)) 
        
        /*Lendo dados da entidade
        ***************************/

        camposConfigEntidade    = "id, endereco,numero,complemento,municipio.nome,cep,municipio.estado.uf";
        criteriosConfigEntidade = "id = $pIdEntidade";
        
        percorrer(dadosEntidades.busca(campos:camposConfigEntidade, criterio: criteriosConfigEntidade )) { dadosEntidade ->
        //   imprimir " => Fonte 21"
        endereco    = retirarCaracteres(dadosEntidade.endereco.maiusculo);
        complemento = retirarCaracteres(dadosEntidade.complemento.maiusculo);
        municipio   = retirarCaracteres(dadosEntidade.municipio.nome.maiusculo);

        //23.  143  172  X(030)  Logradouro 
        se (defineTamanho(endereco,30) > 30){endereco = Caracteres.esquerda(endereco, 30)}
        contHeaderLote += (endereco + (Caracteres.repetir(' ', 30 - defineTamanho(endereco,30))))
        
        //24.  173  177  9(005)  Número no local 
        numero = dadosEntidade.numero;
        se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
        contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)
        
        //25.  178  192  X(015)  Complemento 
        se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
        contHeaderLote += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))

        //26.  193  212  X(020)  Cidade 
        se (defineTamanho(municipio,20) > 20){municipio = Caracteres.esquerda(municipio, 20)}
        contHeaderLote += (municipio + (Caracteres.repetir(' ', 20 - defineTamanho(municipio,20))))

        //27.  213  217  9(005)  CEP
        //28.  218  220  X(003)  Complemento CEP
        cepEntidade = 0;
        cepEntidade = dadosEntidade.cep;
        se (cepEntidade == 0){
            contHeaderLote += "00000   ";
        }senao{
            contHeaderLote += (Caracteres.esquerda(cepEntidade,8) + (Caracteres.repetir('0', 8 - defineTamanho(cepEntidade,8))));
        }
        
        //29.  221  222  X(002)  Sigla do Estado 
        contHeaderLote += (dadosEntidade.municipio.estado.uf + (Caracteres.repetir(' ', 2 - defineTamanho(dadosEntidade.municipio.estado.uf,2))))
        
        //30.  223  230  X(008)  Uso exclusivo FEBRABAN 
        contHeaderLote += "        "   
        
        //31.  231  240  X(010)  Ocorrências     
        contHeaderLote += "          "
        
        } //percorrer dados entiddade

        listaItensLote = []
        itensLote = [];


        mapaRegistrosLote[agrupadorAux] = [valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;

        // criação do mapa principal
        mapaRegistros[agrupador] = [
        listaLote : contHeaderLote,
        loteServico : loteServico,
        trailerLote : "",
        valorTotalLote: 0.0,
        contadorLote : 0,
        
        
        nsr : 0,nsr : 0,registrosLote : mapaRegistrosLote ,
        ]; 
            nroSeq = 0;
        } // se despex não está anulada
    }   //se ainda não existe o mapa

    // ao sair desse if teremos a certeza de que existe um registro dentro do mapa para aquele agrupamento!!!
    // caso o já exista um registro para a chave agrupador dentro do mapa principal, vamos verificar se existe algum registro para o mapa auxiliar responsável por agrupar os registros por credor e conta.
    se(!mapaRegistros[agrupador].registrosLote[agrupadorAux]){
        itensLote = [];
        mapaRegistros[agrupador].registrosLote[agrupadorAux] = [ valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
    }
    
    conteudoArquivoA = "";
    conteudoArquivoB = "";
    conteudoArquivoJ = "";
    nroSeq = 0;
    
    /* Envia dados de detalhe A
    ***************************/   
    nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
    nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
    contaLinhaLote = contaLinhaLote + 1 
    
    se (codBarra == ""){
        tipoRegistro = 'DetA';
        
        //1. 001 à 003 - Código do banco
        conteudoArquivoA += '341';     
        
        //2. 004 à 007 - Lote de serviço
        conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico)                    
        
        //3. 008 à 008 - Código de registro
        conteudoArquivoA += '3';     
        
//4. 009 à 013 - Número Sequencial do Registro
mapaRegistros[agrupador].nsr = (mapaRegistros[agrupador].nsr ?: 0) + 1
def nroSeqAux = "" + mapaRegistros[agrupador].nsr
conteudoArquivoA += (Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux, 5))) + nroSeqAux

//5. 014 à 014 - Código do segmento
        conteudoArquivoA += 'A';       
        
        //6. 015 à 015 - Tipo de movimento (0-Inclusão e 9-Exclusão)
        conteudoArquivoA +='0';      
        
        //7. 016 à 017 - Código instrução movimento
        conteudoArquivoA +='00';    
        
        //A.08 - 18 à 20 - Câmara de Compensação, preencher:   “018” – Finalidade TED  “700” – Finalidade DOC e OP  “000” – Crédito em Conta  “888” – Boleted/ISPB 
        se ((formaLanc=='03')|| (formaLanc=='01')){conteudoArquivoA +='700'}senao{conteudoArquivoA +='000'} 
            
        //A.09 - 21 à 23 - Código Banco de Destino - código do Banco do favorecido. 
        codBancoFavorecido = pagDespex.contaBancariaCredor.conta.banco.numeroBanco;
        conteudoArquivoA +=((Caracteres.repetir('0', 3 - defineTamanho(codBancoFavorecido,3)))+codBancoFavorecido)  
        
        //A.10 - 24 à 28 - Código da Agência de Destino - código da Agência do favorecido. 
        numeroAgenciaCredor = pagDespex.contaBancariaCredor.conta.agencia.numeroAgencia;
        se (defineTamanho(numeroAgenciaCredor,5) > 5){numeroAgenciaCredor = Caracteres.esquerda(numeroAgenciaCredor, 5)}
        conteudoArquivoA += ((Caracteres.repetir('0', 5 - defineTamanho(numeroAgenciaCredor,5))) + numeroAgenciaCredor)
        
        //A.11  -  29 à 29 - DV  Agência  de  Destino  -  preencher  com  o  dígito  verificador  da  Agência  do  favorecido.
        digitoAgenciaCredor = '';
        digitoAgenciaCredor = pagDespex.contaBancariaCredor.conta.agencia.digitoAgencia;
        se (defineTamanho(digitoAgenciaCredor,1) > 1){digitoAgenciaCredor = Caracteres.esquerda(digitoAgenciaCredor, 1)}
        conteudoArquivoA += (digitoAgenciaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoAgenciaCredor,1))));
            
        //A.12 - 30 à 41 - Conta Corrente Destino (de 30 a 33 operação da conta e de 34 a 41 número da conta)
        se (codBancoFavorecido != '999'){
        tipoCC = "00";
        }senao{  
        se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]==false){
            se (tipoCC == "CORRENTE"){
            se (tipoCredor == "JURIDICA"){
                tipoCC = "03";
            }senao{
                tipoCC = "01";
            }
            }
            // ver o tipo 002 – Conta Simples de Pessoa Física;
            se (tipoCC == "POUPANCA"){
            se (tipoCredor == "JURIDICA"){
                tipoCC = "22";
            }senao{
                tipoCC = "13";
            }
            }
        }
        
        se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]){
            tipoCC = "06";
        }
        }
        
    /* falta implementar demais tipos da tabela:
    001 – Conta Corrente de Pessoa Física;
    002 – Conta Simples de Pessoa Física;
    003 – Conta Corrente de Pessoa Jurídica;
    006 – Entidades Públicas;
    007 – Depósitos Instituições Financeiras;
    013 – Poupança de Pessoa Física;
    022 – Poupança de Pessoa Jurídica;
    028 – Poupança de Crédito Imobiliário;
    043 – Depósitos Lotéricos.
    */
        
        //@TES-6837: Adequado para que sejam gerados todos os número da Conta do Credor
        //conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(tipoCC,4))) + tipoCC) 
        
        numConta = pagDespex.contaBancariaCredor.conta.numero;
        se(numConta.expressao(~/0|1|2|3|4|5|6|7|8|9/).encontrouPadrao() == true){
            numConta = numConta;
            }senao{
            numConta = 0;
            }
        /*se (defineTamanho(numConta,8) > 8){numConta = Caracteres.esquerda(numConta, 8)}
        conteudoArquivoA += ((Caracteres.repetir('0', 8 - defineTamanho(numConta,8))) + numConta)*/
        se (defineTamanho(numConta,12) > 12){numConta = Caracteres.direita(numConta, 12)}
        conteudoArquivoA += ((Caracteres.repetir('0', 12 - defineTamanho(numConta,12))) + numConta)
                
        //A.13  -  42 à 42  Destino - preencher com espaço. Retornado com espaço. 
        conteudoArquivoA +=' ';  
       
        
        //A.14 - 43 à 43 - DV Agência/Conta
        digitoContaCredor = '';
        digitoContaCredor = pagDespex.contaBancariaCredor.conta.digito;
        se (defineTamanho(digitoContaCredor,1) > 1){digitoContaCredor = Caracteres.esquerda(digitoContaCredor, 1)}
        conteudoArquivoA += (digitoContaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoContaCredor,1))));   
        
        //A.15 - 44 à 73 - Nome do terceiro - favorecido. Retornado conforme recebido. 
        credorNome = retirarCaracteres(pagDespex.documentoPagamento.documento.credor.nome.maiusculo);
        
        se (defineTamanho(credorNome,30) > 30){credorNome = Caracteres.esquerda(credorNome, 30)}
        conteudoArquivoA += (credorNome + (Caracteres.repetir(' ', 30 - defineTamanho(credorNome,30))))

        //A.16 - 74 à 79 - Número do Documento Atribuído pela Empresa - número do agendamento atribuído pela empresa. Este número deverá evoluir de 1 em 1 para cada registro dentro do arquivo.
        /*se (defineTamanho(nroDocEmpre,6) > 6){nroDocEmpre = Caracteres.esquerda(nroDocEmpre, 6)}
        conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(nroDocEmpre,6))) + nroDocEmpre)*/
        //se (defineTamanho(numeroPagamento,6) > 6){numeroPagamento = Caracteres.esquerda(numeroPagamento, 6)}
       // conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(numeroPagamento,6))) + numeroPagamento)
        conteudoArquivoA += (Caracteres.repetir(' ', 6));  
        
        //A.17 - 80 à 92 - Filler - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA += (Caracteres.repetir(' ', 13));   
        
        //A.18 - 93 à 93 - Tipo de conta –Finalidade TED
        //se (agrupaMapa == 'POU'){conteudoArquivoA += '2'}senao{conteudoArquivoA += '1'}
        conteudoArquivoA += (Caracteres.repetir(' ', 1));  
        //A.19 - 94 à 101 - Data de vencimento - preencher com a data de vencimento do agendamento (DDMMAAAA)
        conteudoArquivoA += dataEfetivacaoPg.formatar('ddMMyyyy');

        
        //A.20 - 102 à 341 - Tipo de Moeda, preencher: “BRL” – Real; 
        conteudoArquivoA +='REA';  
                
        //A.21.  -  105 à 119 - Quantidade  de  Moeda  -  informar  a  quantidade  de  moeda  a  ser  convertida  para  os  tipos  USD,  UFR  e  TRD, quando moeda BRL preencher com zeros. Retornado conforme recebido. 
        conteudoArquivoA += (Caracteres.repetir('0', 15)); 
        
        //A.22  -  120 à 134 - Valor  do  Lançamento  -  informar  o  valor  do  lançamento  quando  tipo  de  moeda  BRL. 
        
        pDespexValor  = Numeros.arredonda(pDespexValor, 2);
        // atualiza o valor total do lote      
        se(mapaRegistros[agrupador]){
            mapaRegistros[agrupador] << [
            valorTotalLote : mapaRegistros[agrupador].valorTotalLote  + pDespexValor
            ]
        }
        // atualiza o valor total agrupado por credor e conta
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux]){
            mapaRegistros[agrupador].registrosLote[agrupadorAux] <<[ valorTotalCredorConta : mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta  + pDespexValor ]
        }

        //valor_empSemPonto =  (""+valor_emp).substituir(".", ""); 
        valor_empSemPonto =  (""+mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta ).substituir(".", ""); 

        valor_totalSemPonto = (""+valorTotalLote).substituir(".", "");   
        
        conteudoArquivoA +=((Caracteres.repetir('0', 15 - defineTamanho(valor_empSemPonto,15)))+valor_empSemPonto);
        
        //A.23 - 135 à 143 - Número Documento Banco - preencher com zeros. Retornado com zeros. 
        conteudoArquivoA +='         ';    
        
        //A.24 - 144 à 146 - Filler - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA +='   ';    
        
        //A.25 - 147 à 148 - Quantidade de Parcelas - preencher com a quantidade de parcelas a ser efetuado o pagamento, para pagamento único preencher com “01”
        conteudoArquivoA +='  ';   
        
        //A.26 - 149 à 149 - Indicador de Bloqueio, indica se as parcelas posteriores deverão ser efetivadas ou não.
        conteudoArquivoA +=' ';     
        
        //A.27 - 150 à 150 - Indicador Forma de Parcelamento, preencher: 
        conteudoArquivoA +=' ';   
        
        //A.28 - 151 à 152 - Período ou dia de vencimento, preencher com número desejado para o tratamento do Indicador da Forma de Parcelamento
        //fonte data vencimnto hoje.formatar('yyyy-MM-dd_kk-mm')
        //conteudoArquivoA += dataPagamento.formatar('dd');
        conteudoArquivoA +='  ';  
        //A.29 - 153 à 154 - Número Parcela - Quando parcela única informar “00”. Retornado conforme recebido. 
        conteudoArquivoA += '  ';  
        
        //A.30 - 155 à 162 - Data da efetivação - na remessa deve ser preenchido com zeros. Retornado com a data efetiva do lançamento.
        conteudoArquivoA += '00000000';  
        
        //A.31  -  163 à 177 - Valor  Real  Efetivado  -  na  remessa  deve  ser  preenchidos  com  zeros.  Retornado  com  o  valor  efetivamente debitado/creditado. 
        conteudoArquivoA += (Caracteres.repetir('0', 15));   
        
        //A.32 - 178 à 217 - Informação 2 - preencher com espaços. 
        /*Indica o motivo da transferência de recursos para contas de órgãos públicos. Conforme TAC/Decreto 7.507/2011
        Caso o motivo não for informado em campo adicional, então será gerado fixo "CONFORME ORDEM DE PAGAMENTO"
            Mínimo 20 posições */    
        /*
        motivoCompletoA32 = "";
        
        se(motivoA32 == "01"){motivoCompletoA32 = "01 - Remuneração Magistério"}
        se(motivoA32 == "02"){motivoCompletoA32 = "02 - Obrigações Patronais Magistério"}
        se(motivoA32 == "03"){motivoCompletoA32 = "03 - Remuneração Pessoal Técnico Adminis"}    
        se(motivoA32 == "04"){motivoCompletoA32 = "04 - Obrigações Patronais Pessoais"}    
        se(motivoA32 == "50"){motivoCompletoA32 = "50 - Aplicação em Poupança"}    
        se(motivoA32 == "90"){motivoCompletoA32 = "90 - Migração Saldo Portaria 3992-FNS"}    
        se(motivoA32 == "93"){motivoCompletoA32 = "93 - Transferência Município Sem Gestão Plena"}    
        se(motivoA32 == "94"){motivoCompletoA32 = "94 - Folha Pagamento SUS"}        
        se(motivoA32 == "95"){motivoCompletoA32 = "95 - Pagamento Prestador Municipal"}        
        se(motivoA32 == "96"){motivoCompletoA32 = "96 - Pagamento Prestador Estadual"}        
        se(motivoA32 == "97"){motivoCompletoA32 = "97 - Pagamento Instituição Ensino"}        
        se(motivoA32 == "98"){motivoCompletoA32 = "98 - Transferência Tributos Retidos"}        
        se(motivoA32 == "99"){motivoCompletoA32 = "99 - Outros Pagamentos PJ Pública"}            
        
        se(motivoCompletoA32 == ""){
        motivoCompletoA32 = 'CONFORME ORDEM DE PAGAMENTO'
        } 
        conteudoArquivoA += (motivoCompletoA32 + (Caracteres.repetir(' ', 40 - defineTamanho(motivoCompletoA32,40))))   
        */
        conteudoArquivoA += (Caracteres.repetir(' ', 20)); 
      
      // 199 à 218 - CPF/CNPJ
         
      se (tipoCredor == "JURIDICA"){  
            conteudoArquivoA += '000000';
              conteudoArquivoA += ((Caracteres.repetir('0', 14 - defineTamanho(cnpj,14)))+cnpj);     
        }senao{
            conteudoArquivoA += '000000000';
            conteudoArquivoA += ((Caracteres.repetir('0', 11 - defineTamanho(cpf,11)))+cpf);
        }
      
     
        //A.33 - 219 à 220 - Finalidade DOC – preencher: 
        se (agrupaMapa == 'DOC'){conteudoArquivoA += '  '}senao{conteudoArquivoA += '  '};
         conteudoArquivoA += '00010';    
        //A.34 - 221 à 229 - Uso FEBRABAN - preencher com espaços. Retornado com espaços. 
        conteudoArquivoA += '     '; 
        
        //A.35 - 230 à 230 - Aviso ao Favorecido - preencher conforme tabela P006. Retornado conforme recebido. 
        conteudoArquivoA += '0';    
        
        //A.36 - 231 à 240 - Ocorrências - preencher com espaços. Retornado conforme Tabela G059. 
        conteudoArquivoA += '          ';         
        
        
        tipoRegistro = 'DetA';
        
        /* Envia dados de detalhe B
        ***************************/   
      
        tipoRegistro = 'DetB';
        contaLinhaLote = contaLinhaLote + 1
        nroSeq      = nroSeq      + 1
        
        //B.01 - Código do Banco = “341” 
        conteudoArquivoB += '341';  
        
        //B.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
        conteudoArquivoB += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
        
        //B.03 - Código do Registro = “3”.
        conteudoArquivoB += '3';   
        
        //B.04 - NSR - Número seqüencial do registro - este número deverá evoluir de 1 em 1 para cada registro dentro do lote de serviço.
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB == 0){
            nroSeqAux = "";
            nroSeqAux = ((mapaRegistros[agrupador].contadorLote + 1) + "");
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
            contadorAux = 0; 
            contadorAux = mapaRegistros[agrupador].contadorLote;
            mapaRegistros[agrupador] << [ contadorLote : mapaRegistros[agrupador].contadorLote + 1];
            mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ contadorRegistroB : contadorAux + 1];
        }senao{
            nroSeqAux = "";
            nroSeqAux = (mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB + "");
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
        }
        
        //B.05 - Código do segmento - “B”.
        conteudoArquivoB += 'B';  
        
        //B.06 - Uso FEBRABAN - preencher com espaços.
        conteudoArquivoB += '   '; 
        
        //B.07 - Tipo de inscrição - Retornado conforme recebido. “1” = quando CPF (pessoa física) “2” = quando CNPJ (pessoa jurídica) 
        //B.08 - Número de inscrição CPF ou CNPJ
        se (tipoCredor == "JURIDICA"){  
            conteudoArquivoB += '2';
            conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cnpj,14)))+cnpj);     
        }senao{
            conteudoArquivoB += '1';
            conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cpf,14)))+cpf);
        }
        
        /* Buscando dados de endereço do credor
            *********************************************************/
        
        camposConfigCredor    = "credor.id, logradouro.nome, numero, complemento, bairro.nome, municipio(nome,uf), cep";
        criteriosConfigCredor = "credor.id = $idCredor";
        logradouro  = "";
        numero = 0;
        complemento  = "";
        bairro  = "";
        cidade  = "";
        uf  = "";
        cep = "";
        
        percorrer(dadosEndereco.busca(campos:camposConfigCredor, criterio: criteriosConfigCredor )) { dadosCredor ->
            // imprimir " => Fonte 22"
            logradouro  = retirarCaracteres(dadosCredor.logradouro.nome.maiusculo);
            numero      = dadosCredor.numero.maiusculo;
            complemento = retirarCaracteres(dadosCredor.complemento.maiusculo);
            bairro      = retirarCaracteres(dadosCredor.bairro.nome.maiusculo);
            cidade      = retirarCaracteres(dadosCredor.municipio.nome.maiusculo);
            uf          = dadosCredor.municipio.uf.maiusculo;
            cep         = dadosCredor.cep;
        }
        
        //B.09 - Logradouro - preencher com o nome da Rua, Avenida, Alameda. Retornado conforme recebido. 
        se (defineTamanho(logradouro,30) > 30){logradouro = Caracteres.esquerda(logradouro, 30)}
        conteudoArquivoB += (logradouro + (Caracteres.repetir(' ', 30 - defineTamanho(logradouro,30))))
        
        //B.10 - Número no local - preencher com número do endereço. Retornado conforme recebido. 
        se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
        conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)
                
        //B.11 - Complemento - preencher com o complemento do endereço. Retornado conforme recebido.
        se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
        conteudoArquivoB += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))
        
        //B.12 - Bairro - preencher com o bairro do endereço. Retornado conforme recebido. 
        se (defineTamanho(bairro,15) > 15){bairro = Caracteres.esquerda(bairro, 15)}
        conteudoArquivoB += (bairro + (Caracteres.repetir(' ', 15 - defineTamanho(bairro,15))))
        
        //B.13 - Cidade - preencher com cidade do endereço. Retornado conforme recebido. 
        se (defineTamanho(cidade,20) > 20){cidade = Caracteres.esquerda(cidade, 20)}
        conteudoArquivoB += (cidade + (Caracteres.repetir(' ', 20 - defineTamanho(cidade,20))))
        
        //B.14 - CEP - Código de Endereçamento Postal. Retornado conforme recebido. 
        //B.15 - Complemento CEP - complemento do Código de Endereçamento Postal. Retornado conforme recebido. 
        cepCredor = Caracteres.esquerda(cep,5);
        cepCredorCompl = Caracteres.direita(cep,3);
        conteudoArquivoB += (Caracteres.esquerda(cepCredor,5) + (Caracteres.repetir('0', 5 - defineTamanho(cepCredor,5))));
        conteudoArquivoB += (Caracteres.esquerda(cepCredorCompl,3) + (Caracteres.repetir(' ', 3 - defineTamanho(cepCredorCompl,3))));
        
        //B.16 - Sigla do Estado - Código da UF. Retornado conforme recebido. 
        conteudoArquivoB += (Caracteres.esquerda(uf,2) + (Caracteres.repetir(' ', 2 - defineTamanho(uf,2)))); 
        
        //B.17 - Data de vencimento - preencher com a data de vencimento do agendamento para parcela única ou com a data de vencimento da primeira parcela, para agendamentos parcelados
        conteudoArquivoB += dataEfetivacaoPg.formatar('ddMMyyyy');
        
        //B.18 - Valor do Documento - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.19 - Valor do Abatimento - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.20 - Valor do Desconto - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.21 - Valor da Mora - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.22 - Valor da Multa - preencher com zeros. Retornado com zeros. 
        conteudoArquivoB += (Caracteres.repetir('0', 15));
        
        //B.23 - Código Documento Favorecido - preencher com espaços. Quando o campo 1.06 for “10” – OP, preencher com o nº do favorecido.  Nos demais casos, preencher com espaços. Retornado com espaços. 
        codDoctoFavorecido = (Caracteres.repetir(' ', 15)); /* ---->>campo 1.06 nunca será 10*/
        conteudoArquivoB += codDoctoFavorecido;
        
        //B.24 - Uso da FEBRABAN - preencher com espaço. Retornado com espaços.   
        conteudoArquivoB += '               ';
        
        tipoRegistro = 'DetB';
    }//se cod barra 

        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
       /*
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
        }*/
        
        
        /* Envia dados do registro 'TRAILLER' de lote 5
        ***************************/   
        conteudoArquivo5 = ""
    //    contaLinhaLote = contaLinhaLote + 1 // fazer contador de registros por lote
        //5.01 - Código do Banco = “341” 
        conteudoArquivo5 += '341';  
        //5.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
        conteudoArquivo5 += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
        //5.03 - Código do Registro = “5”.
        conteudoArquivo5 += '5';   
        //5.04 - Uso exclusivo FEBRABAN - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 9)); 
        
        //5.05 - Quantidade de registros no lote
        contadorLote = (mapaRegistros[agrupador].nsr ?: 0) + 2;
        conteudoArquivo5 += ((Caracteres.repetir('0', 6 - defineTamanho(contadorLote,6)))+contadorLote);
        
        //5.06 - Somatório dos valores 
        valorTrailerLoteAux = "";
        valorTrailerLoteAux = (mapaRegistros[agrupador].valorTotalLote + "").substituir(".","");
        conteudoArquivo5 +=((Caracteres.repetir('0', 18 - defineTamanho(valorTrailerLoteAux,18)))+valorTrailerLoteAux);
        
        //5.07 - Somatório qtde moedas
        conteudoArquivo5 += (Caracteres.repetir('0', 18));

        //5.08 - Número aviso débito
        conteudoArquivo5 += (Caracteres.repetir(' ', 6));
        
        //5.09 - Uso exclusivo FEBRABAN 2 - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 165));
        
        //5.10 - Ocorrências
        conteudoArquivo5 += (Caracteres.repetir(' ', 10)); // 10 ajustar
        
        //tipoRegistro     = 'Reg5';        
        
        // atualizando o mapa já existente como trailler do lote em questão;
        mapaRegistros[agrupador] << [
        trailerLote : ajusta240(conteudoArquivo5)
        ];
        nroSeq = 0;
        //contaLinhaLote = 0;
    } // fim do percorrer pagDespex


}

se(SET_GERA_DEV_REC){ // gera ou não gera devolução da receita.. DEBUG
    // imprimir " >> Geração da Devolução da Receita"
    // Lendo itens de pagamento de devolução da receita   
    //incluido consulta da field contaBancariaCredor.credor.id
    field  = "contaBancariaCredor.credor.id,pacote(id, numero, descricao, data), documentoPagamento(numeroCadastro(numero), valor, documento(credor(tipo,nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), id)), codigoBarras, id), id, contaBancariaCredor(conta(banco(numeroBanco), tipo, agencia(numeroAgencia, digitoAgencia), numero, digito))";
    filter = "pacote.id = $pacoteId";
    percorrer(dadosDevolucaoReceita.busca(campos:field, criterio: filter )) {  pagDevReceita -> 
        // imprimir " => Fonte 23"
        // imprimir "pagDevReceita >> ".concat(String.valueOf(pagDevReceita))
        // vlDevReceita   = 0;
        valorTotalLote = 0.00;
        numBanco    = 0;
        tipoCC      = ''
        ehTed       = '';
        tipoCredor  = ''
        cnpj        = ''
        cpf         = ''
        
        se(!loteServico){loteServico = 0;}
        contaLinhaLote = 0;
        nroSeq      = 0;
        valor_empSemPonto= 0;
        valor_totalSemPonto = 0;
        pAnulValor = 0;
        ehAnulada = 'N';
        idDevReceita = pagDevReceita.id;
        vlDevReceita = pagDevReceita?.documentoPagamento?.valor?:0.00;
        numeroPagamento = pagDevReceita.documentoPagamento.numeroCadastro.numero
        // percorrer(dadosAnlDespex.busca(campos:"documentoPagamentoDespesaExtra.pacote.id, documentoPagamentoDespesaExtra.id", criterio: "documentoPagamentoDespesaExtra.pacote.id = $pacoteId and documentoPagamentoDespesaExtra.id = $idDespex")) { anulDespex ->
        //     idAnlDespex = anulDespex.documentoPagamentoDespesaExtra.id;
        //     se (idAnlDespex == idDespex){
        //         ehAnulada = 'S';
        //     }
        // } 
    
        se(ehAnulada == 'S'){continuar();}
        numBanco    = pagDevReceita?.contaBancariaCredor?.conta?.banco?.numeroBanco?:0;
        tipoCC      = pagDevReceita?.contaBancariaCredor?.conta?.tipo?:"";
        ehTed       = 'N';
        tipoCredor  = pagDevReceita.documentoPagamento.documento.credor.tipo;
        cnpj        = pagDevReceita.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
        cpf         = pagDevReceita.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
        idPagamento = pagDevReceita.documentoPagamento.id;
        idCredor    = pagDevReceita.contaBancariaCredor.credor.id;
        codBarra    = pagDevReceita.documentoPagamento.codigoBarras;
        contHeaderLote  = ""
        agrupaMapa      = ""
        idPagamento     = idPagamento;
        // se (!numBanco){numBanco=0}
        // se (!tipoCC){tipoCC=""}
        percorrer(Dados.contabilidade.v1.credores.busca(campos: "id, tipo, credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza(numero,descricao)", criterio: "id = $idCredor")){ credor ->
            // imprimir " => Fonte 24"
            // imprimir "credor >> ".concat(String.valueOf(credor))
            numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
            descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao; 
        }
        //   Identifica o agrupamento que definirá header de lote e detalhes do arquivo
        ehTed = (vlDevReceita >= 3000) ? 'S' : 'N'
        se (numBanco != '341'){
            se (ehTed == 'S'){
                formaLanc  = '41';
                agrupaMapa = 'TED';
            }senao{
                formaLanc  = '03'; 
                agrupaMapa = 'DOC';
            }
        }senao{
            se (tipoCC != "CORRENTE"){
                formaLanc  = '05';
                agrupaMapa = 'POU';
            }senao{
                formaLanc = '01';
                agrupaMapa = 'COR';
            }
        }
        //   Caso ainda não exista o registro do lote em questão, gera a linha e em seguida envia estes dados gerados para o mapa  
        tipoRegistro     = 'Lote';
        credor       = 0;
        agrupador = [
            agrupaMapa   : agrupaMapa,
            pacoteId     : pacoteId,
            tipoRegistro : tipoRegistro
            // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
        ];
        agrupadorAux = [
            agrupaMapa   : agrupaMapa,
            pacoteId     : pacoteId,
            tipoRegistro : tipoRegistro,
            credor       : idCredor,
            numeroContaCredor : pagDevReceita.contaBancariaCredor.conta.numero,
            digitoContaCredor :  pagDevReceita.contaBancariaCredor.conta.digito  
        ];
        mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
    
        se(!mapaRegistros[agrupador]){
            se (ehAnulada = 'N'){
                loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor  
                contHeaderLote += '341';     //1. 001 à 003 - Código do banco
                contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(loteServico,4)))+loteServico);//2. 004 à 007 - Lote de serviço
                contHeaderLote += '1';     //3. 008 à 008 - Código de registro
                contHeaderLote += 'C'; //pagamento //4. 009 à 009 - Tipo de operação
                contHeaderLote += '20'; //PENDENTE if (segmento = 'K' ,'98','20') //5. 010 à 011 - Tipo de serviço
                contHeaderLote += formaLanc; //6. 012 à 013 - Forma de lançamento
                contHeaderLote += '041'; //padrão FEBRABAN Caixa //7. 014 à 016 - Versão do leiaute do lote  
                contHeaderLote += ' ';  //8. 017 à 017 - Filler
                contHeaderLote += '2'; //9.  018  018  9(001)  Tipo de inscrição 
                contHeaderLote += pCnpjEntidade; //10.  019  032  9(014)  Número da inscrição   
                contHeaderLote += ((Caracteres.repetir('0', 6 - defineTamanho(codConvenioBanco,6))) + codConvenioBanco) //11.  033  038  9(006)  Código Convênio no Banco 
                contHeaderLote += '01'//PENDENTE if (segmento='K','03',right('00' + string( tipo_compromisso ) , 2))  //12.  039  040  9(002)  Tipo de Compromisso 
                contHeaderLote += ((Caracteres.repetir('0', 4 - defineTamanho(codCompromisso,4))) + codCompromisso) //13.  041  044  9(004)  Código do compromisso - Campo adicional no cadastro da conta
                contHeaderLote += ((Caracteres.repetir('0', 2 - defineTamanho(parTransmissao,2))) + parTransmissao)  //14.  045  046  X(002)  Parâmetro de transmissão - Campo adicional no cadastro da conta
                // contHeaderLote += '      ' //15.  047  052  X(006)  Filler 
                contHeaderLote += " ".multiply(6) //15.  047  052  X(006)  Filler 
                se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
                contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade);//16.  053  057  9(005)  Agencia da Conta Corrente 
                se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
                contHeaderLote += (pDigAgenciaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigAgenciaEntidade,1)))); //17.  058  058  X(001)  DV da Agência 
                contHeaderLote += ('0006'); //18.  059  070  9(012)  Número da Conta Corrente (de 59 a 62 operação e de 63 a 70 num da conta)
                se (defineTamanho(pContaEntidade,8) > 8){pContaEntidade = Caracteres.esquerda(pContaEntidade, 8)}
                contHeaderLote += ((Caracteres.repetir('0', 8 - defineTamanho(pContaEntidade,8))) + pContaEntidade);
                se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
                contHeaderLote += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1))));//19.  071  071  X(001)  DV da Conta Corrente 
                contHeaderLote += " "//20.  072  072  X(001)  Dígito da Agência/Conta
                se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
                contHeaderLote += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30))))//21.  073  102  X(030)  Nome da Empresa 
                contHeaderLote += (Caracteres.repetir(' ', 40)) //22.  103  142  X(040)  Mensagem de Aviso 1 
            
                // Lendo dados da entidade
                camposConfigEntidade    = "id, endereco,numero,complemento,municipio.nome,cep,municipio.estado.uf";
                criteriosConfigEntidade = "id = $pIdEntidade";
                percorrer(dadosEntidades.busca(campos:camposConfigEntidade, criterio: criteriosConfigEntidade)){ dadosEntidade ->
                    // imprimir " => Fonte 25"
                    // imprimir "dadosEntidade >> ".concat(String.valueOf(dadosEntidade))
                    endereco    = retirarCaracteres(dadosEntidade.endereco.maiusculo);
                    complemento = retirarCaracteres(dadosEntidade.complemento.maiusculo);
                    municipio   = retirarCaracteres(dadosEntidade.municipio.nome.maiusculo);
                    se (defineTamanho(endereco,30) > 30){endereco = Caracteres.esquerda(endereco, 30)}
                    contHeaderLote += (endereco + (Caracteres.repetir(' ', 30 - defineTamanho(endereco,30))))//23.  143  172  X(030)  Logradouro 
                    numero = dadosEntidade.numero;//24.  173  177  9(005)  Número no local 
                    se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
                    contHeaderLote += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)//24.  173  177  9(005)  Número no local 
                    se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
                    contHeaderLote += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))//25.  178  192  X(015)  Complemento 
                    se (defineTamanho(municipio,20) > 20){municipio = Caracteres.esquerda(municipio, 20)}
                    contHeaderLote += (municipio + (Caracteres.repetir(' ', 20 - defineTamanho(municipio,20))))//26.  193  212  X(020)  Cidade 
                    cepEntidade = 0;//27.  213  217  9(005)  CEP
                    cepEntidade = dadosEntidade.cep;//28.  218  220  X(003)  Complemento CEP
                    contHeaderLote += (cepEntidade == 0) ? "00000   " : (Caracteres.esquerda(cepEntidade,8) + (Caracteres.repetir('0', 8 - defineTamanho(cepEntidade,8))))
                    contHeaderLote += (dadosEntidade.municipio.estado.uf + (Caracteres.repetir(' ', 2 - defineTamanho(dadosEntidade.municipio.estado.uf,2))))//29.  221  222  X(002)  Sigla do Estado 
                    contHeaderLote += " ".multiply(8)  //30.  223  230  X(008)  Uso exclusivo FEBRABAN  
                    // contHeaderLote += "        "  //30.  223  230  X(008)  Uso exclusivo FEBRABAN  
                    contHeaderLote += " ".multiply(10) //31.  231  240  X(010)  Ocorrências
                } //percorrer dados entiddade
                listaItensLote = []
                itensLote = [];
                mapaRegistrosLote[agrupadorAux] = [valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
                mapaRegistros[agrupador] = [// criação do mapa principal
                    listaLote : contHeaderLote,
                    loteServico : loteServico,
                    trailerLote : "",
                    valorTotalLote: 0.0,
                    contadorLote : 0,
                    
        
        nsr : 0,nsr : 0,registrosLote : mapaRegistrosLote ,
                ]; 
                nroSeq = 0;
            } // se despex não está anulada
        }   //se ainda não existe o mapa

        // ao sair desse if teremos a certeza de que existe um registro dentro do mapa para aquele agrupamento!!!
        // caso o já exista um registro para a chave agrupador dentro do mapa principal, vamos verificar se existe algum registro para o mapa auxiliar responsável por agrupar os registros por credor e conta.
        se(!mapaRegistros[agrupador].registrosLote[agrupadorAux]){
            itensLote = [];
            mapaRegistros[agrupador].registrosLote[agrupadorAux] = [ valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
        }
        conteudoArquivoA = "";
        conteudoArquivoB = "";
        conteudoArquivoJ = "";
        nroSeq = 0;

        //Envia dados de detalhe A
        nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
        nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
        contaLinhaLote = contaLinhaLote + 1 
    
        se (codBarra == ""){
            // imprimir "DetA"
            tipoRegistro = 'DetA';
            conteudoArquivoA += '341'; //1. 001 à 003 - Código do banco
            conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico) //2. 004 à 007 - Lote de serviço
            conteudoArquivoA += '3'; //3. 008 à 008 - Código de registro
            se(mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroA == 0){ //4. 009 à 013 - Número Sequencial do Registro
        mapaRegistros[agrupador].nsr = (mapaRegistros[agrupador].nsr ?: 0) + 1
        nroSeqAux = "" + mapaRegistros[agrupador].nsr
        conteudoArquivoA += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux)

//5. 014 à 014 - Código do segmento
            conteudoArquivoA +='0'; //6. 015 à 015 - Tipo de movimento (0-Inclusão e 9-Exclusão)
            conteudoArquivoA +='00'; //7. 016 à 017 - Código instrução movimento    
            se ((formaLanc=='03')|| (formaLanc=='01')){conteudoArquivoA +='700'}senao{conteudoArquivoA +='018'} //A.08 - 18 à 20 - Câmara de Compensação, preencher:   “018” – Finalidade TED  “700” – Finalidade DOC e OP  “000” – Crédito em Conta  “888” – Boleted/ISPB 
            codBancoFavorecido = pagDevReceita.contaBancariaCredor.conta.banco.numeroBanco;
            conteudoArquivoA +=((Caracteres.repetir('0', 3 - defineTamanho(codBancoFavorecido,3)))+codBancoFavorecido)  //A.09 - 21 à 23 - Código Banco de Destino - código do Banco do favorecido. 
            numeroAgenciaCredor = pagDevReceita.contaBancariaCredor.conta.agencia.numeroAgencia;
            se (defineTamanho(numeroAgenciaCredor,5) > 5){numeroAgenciaCredor = Caracteres.esquerda(numeroAgenciaCredor, 5)}
            conteudoArquivoA += ((Caracteres.repetir('0', 5 - defineTamanho(numeroAgenciaCredor,5))) + numeroAgenciaCredor)//A.10 - 24 à 28 - Código da Agência de Destino - código da Agência do favorecido. 
            digitoAgenciaCredor = '';
            digitoAgenciaCredor = pagDevReceita.contaBancariaCredor.conta.agencia.digitoAgencia;
            se (defineTamanho(digitoAgenciaCredor,1) > 1){digitoAgenciaCredor = Caracteres.esquerda(digitoAgenciaCredor, 1)}
            conteudoArquivoA += (digitoAgenciaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoAgenciaCredor,1)))); //A.11  -  29 à 29 - DV  Agência  de  Destino  -  preencher  com  o  dígito  verificador  da  Agência  do  favorecido.
            se (codBancoFavorecido != '341'){//A.12 - 30 à 41 - Conta Corrente Destino (de 30 a 33 operação da conta e de 34 a 41 número da conta)
                tipoCC = "00";
            }senao{  
                se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]==false){
                    se (tipoCC == "CORRENTE"){
                        se (tipoCredor == "JURIDICA"){
                            tipoCC = "03";
                        }senao{
                            tipoCC = "01";
                        }   
                    }
                    se (tipoCC == "POUPANCA"){// ver o tipo 002 – Conta Simples de Pessoa Física;
                        se (tipoCredor == "JURIDICA"){
                            tipoCC = "22";
                        }senao{
                            tipoCC = "13";
                        }
                    }
                }
                se (numeroNatureza in ["1015","1023","1031","3410","1058","1066","1074","1082","1341","1112","1120","1139","1147","1155","1163","1171","1180","1198","1201","1210","1228","1236","1244","1252","1260","1279"]){
                    tipoCC = "06";
                }
            }
            // falta implementar demais tipos da tabela:
            // 001 – Conta Corrente de Pessoa Física;
            // 002 – Conta Simples de Pessoa Física;
            // 003 – Conta Corrente de Pessoa Jurídica;
            // 006 – Entidades Públicas;
            // 007 – Depósitos Instituições Financeiras;
            // 013 – Poupança de Pessoa Física;
            // 022 – Poupança de Pessoa Jurídica;
            // 028 – Poupança de Crédito Imobiliário;
            // 043 – Depósitos Lotéricos.    
            //@TES-6837: Adequado para que sejam gerados todos os número da Conta do Credor
            //conteudoArquivoA += ((Caracteres.repetir('0', 4 - defineTamanho(tipoCC,4))) + tipoCC) 
            numConta = pagDevReceita.contaBancariaCredor.conta.numero;
            se(numConta.expressao(~/0|1|2|3|4|5|6|7|8|9/).encontrouPadrao() == true){
                numConta = numConta;
            }senao{
                numConta = 0;
            }
            //   se (defineTamanho(numConta,8) > 8){numConta = Caracteres.esquerda(numConta, 8)}
            //   conteudoArquivoA += ((Caracteres.repetir('0', 8 - defineTamanho(numConta,8))) + numConta)
            se (defineTamanho(numConta,12) > 12){numConta = Caracteres.direita(numConta, 12)}
            conteudoArquivoA += ((Caracteres.repetir('0', 12 - defineTamanho(numConta,12))) + numConta)
            digitoContaCredor = '';
            digitoContaCredor = pagDevReceita.contaBancariaCredor.conta.digito;
            se (defineTamanho(digitoContaCredor,1) > 1){digitoContaCredor = Caracteres.esquerda(digitoContaCredor, 1)}
            conteudoArquivoA += (digitoContaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoContaCredor,1))));   //A.13  -  42 à 42 - DV  Conta  Destino  -  preencher  com  o  dígito  verificador  da  conta corrente  do  favorecido.  Quando  o  banco  for diferente de 341 e não houver DV, preencher com espaços.
            conteudoArquivoA +=' ';  //A.14 - 43 à 43 - DV Agência/Conta Destino - preencher com espaço. Retornado com espaço. 
            credorNome = retirarCaracteres(pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo);//A.15 - 44 à 73 - Nome do terceiro - favorecido. Retornado conforme recebido. 
            se (defineTamanho(credorNome,30) > 30){credorNome = Caracteres.esquerda(credorNome, 30)}
            conteudoArquivoA += (credorNome + (Caracteres.repetir(' ', 30 - defineTamanho(credorNome,30))))      
            //   se (defineTamanho(nroDocEmpre,6) > 6){nroDocEmpre = Caracteres.esquerda(nroDocEmpre, 6)}
            //   conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(nroDocEmpre,6))) + nroDocEmpre)
            se (defineTamanho(numeroPagamento,6) > 6){numeroPagamento = Caracteres.esquerda(numeroPagamento, 6)}
            conteudoArquivoA += ((Caracteres.repetir('0', 6 - defineTamanho(numeroPagamento,6))) + numeroPagamento)//A.16 - 74 à 79 - Número do Documento Atribuído pela Empresa - número do agendamento atribuído pela empresa. Este número deverá evoluir de 1 em 1 para cada registro dentro do arquivo.
            conteudoArquivoA += (Caracteres.repetir(' ', 13));//A.17 - 80 à 92 - Filler - preencher com espaços. Retornado com espaços. 
            se (agrupaMapa == 'POU'){conteudoArquivoA += '2'}senao{conteudoArquivoA += '1'}//A.18 - 93 à 93 - Tipo de conta –Finalidade TED
            conteudoArquivoA += dataEfetivacaoPg.formatar('ddMMyyyy');//A.19 - 94 à 101 - Data de vencimento - preencher com a data de vencimento do agendamento (DDMMAAAA)
            conteudoArquivoA +='BRL';  //A.20 - 102 à 341 - Tipo de Moeda, preencher: “BRL” – Real;       
            conteudoArquivoA += (Caracteres.repetir('0', 15)); //A.21.  -  105 à 119 - Quantidade  de  Moeda  -  informar  a  quantidade  de  moeda  a  ser  convertida  para  os  tipos  USD,  UFR  e  TRD, quando moeda BRL preencher com zeros. Retornado conforme recebido. 
            vlDevReceita  = Numeros.arredonda(vlDevReceita, 2);//A.22  -  120 à 134 - Valor  do  Lançamento  -  informar  o  valor  do  lançamento  quando  tipo  de  moeda  BRL. 
            se(mapaRegistros[agrupador]){// atualiza o valor total do lote  
                mapaRegistros[agrupador] << [
                 valorTotalLote : mapaRegistros[agrupador].valorTotalLote  + vlDevReceita
                ]
            }
            se(mapaRegistros[agrupador].registrosLote[agrupadorAux]){// atualiza o valor total agrupado por credor e conta
                mapaRegistros[agrupador].registrosLote[agrupadorAux] <<[ valorTotalCredorConta : mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta  + vlDevReceita ]
            }

            //valor_empSemPonto =  (""+valor_emp).substituir(".", ""); 
            valor_empSemPonto =  (""+mapaRegistros[agrupador].registrosLote[agrupadorAux].valorTotalCredorConta ).substituir(".", ""); 
            valor_totalSemPonto = (""+valorTotalLote).substituir(".", "");   
            conteudoArquivoA +=((Caracteres.repetir('0', 15 - defineTamanho(valor_empSemPonto,15)))+valor_empSemPonto); 
            conteudoArquivoA += '000000000';    //A.23 - 135 à 143 - Número Documento Banco - preencher com zeros. Retornado com zeros. 
            conteudoArquivoA += " ".multiply(3);    //A.24 - 144 à 146 - Filler - preencher com espaços. Retornado com espaços. 
            conteudoArquivoA +='01';   //A.25 - 147 à 148 - Quantidade de Parcelas - preencher com a quantidade de parcelas a ser efetuado o pagamento, para pagamento único preencher com “01”
            conteudoArquivoA +='N';     //A.26 - 149 à 149 - Indicador de Bloqueio, indica se as parcelas posteriores deverão ser efetivadas ou não.
            conteudoArquivoA +='1';   //A.27 - 150 à 150 - Indicador Forma de Parcelamento, preencher: 
            //fonte data vencimnto hoje.formatar('yyyy-MM-dd_kk-mm')
            conteudoArquivoA += dataPagamento.formatar('dd');//A.28 - 151 à 152 - Período ou dia de vencimento, preencher com número desejado para o tratamento do Indicador da Forma de Parcelamento
            conteudoArquivoA += '00';  //A.29 - 153 à 154 - Número Parcela - Quando parcela única informar “00”. Retornado conforme recebido. 
            conteudoArquivoA += '00000000';  //A.30 - 155 à 162 - Data da efetivação - na remessa deve ser preenchido com zeros. Retornado com a data efetiva do lançamento.
            conteudoArquivoA += (Caracteres.repetir('0', 15));   //A.31  -  163 à 177 - Valor  Real  Efetivado  -  na  remessa  deve  ser  preenchidos  com  zeros.  Retornado  com  o  valor  efetivamente debitado/creditado. 
        
            
            //   Indica o motivo da transferência de recursos para contas de órgãos públicos. Conforme TAC/Decreto 7.507/2011
            //   Caso o motivo não for informado em campo adicional, então será gerado fixo "CONFORME ORDEM DE PAGAMENTO"
            //   Mínimo 20 posições    
            // motivoCompletoA32 = repeatSpace(40) //A.32 - 178 à 217 - Informação 2 - preencher com espaços. 
            motivoCompletoA32 = "" //A.32 - 178 à 217 - Informação 2 - preencher com espaços. 
            se(motivoA32 == "01"){motivoCompletoA32 = "01 - Remuneração Magistério"}
            se(motivoA32 == "02"){motivoCompletoA32 = "02 - Obrigações Patronais Magistério"}
            se(motivoA32 == "03"){motivoCompletoA32 = "03 - Remuneração Pessoal Técnico Adminis"}    
            se(motivoA32 == "04"){motivoCompletoA32 = "04 - Obrigações Patronais Pessoais"}    
            se(motivoA32 == "50"){motivoCompletoA32 = "50 - Aplicação em Poupança"}    
            se(motivoA32 == "90"){motivoCompletoA32 = "90 - Migração Saldo Portaria 3992-FNS"}    
            se(motivoA32 == "93"){motivoCompletoA32 = "93 - Transferência Município Sem Gestão Plena"}    
            se(motivoA32 == "94"){motivoCompletoA32 = "94 - Folha Pagamento SUS"}        
            se(motivoA32 == "95"){motivoCompletoA32 = "95 - Pagamento Prestador Municipal"}        
            se(motivoA32 == "96"){motivoCompletoA32 = "96 - Pagamento Prestador Estadual"}        
            se(motivoA32 == "97"){motivoCompletoA32 = "97 - Pagamento Instituição Ensino"}        
            se(motivoA32 == "98"){motivoCompletoA32 = "98 - Transferência Tributos Retidos"}        
            se(motivoA32 == "99"){motivoCompletoA32 = "99 - Outros Pagamentos PJ Pública"}            
            se(motivoCompletoA32 == ""){
                motivoCompletoA32 = 'CONFORME ORDEM DE PAGAMENTO'
            } 
            conteudoArquivoA += (motivoCompletoA32 + (Caracteres.repetir(' ', 40 - defineTamanho(motivoCompletoA32,40))))   
            se (agrupaMapa == 'DOC'){conteudoArquivoA += '01'}senao{conteudoArquivoA += '00'};//A.33 - 218 à 219 - Finalidade DOC – preencher: 
            conteudoArquivoA += " ".multiply(10); //A.34 - 220 à 229 - Uso FEBRABAN - preencher com espaços. Retornado com espaços. 
            conteudoArquivoA += '0'; //A.35 - 230 à 230 - Aviso ao Favorecido - preencher conforme tabela P006. Retornado conforme recebido. 
            conteudoArquivoA += " ".multiply(10);//A.36 - 231 à 240 - Ocorrências - preencher com espaços. Retornado conforme Tabela G059. 
            tipoRegistro = 'DetA';
        
            //   Envia dados de detalhe B
            // imprimir  'DetB';
            tipoRegistro = 'DetB';
            contaLinhaLote = contaLinhaLote + 1
            nroSeq      = nroSeq      + 1
            conteudoArquivoB += '341';  //B.01 - Código do Banco = “341” 
            conteudoArquivoB += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);//B.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
            conteudoArquivoB += '3';   //B.03 - Código do Registro = “3”.
            se(mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB == 0){//B.04 - NSR - Número seqüencial do registro - este número deverá evoluir de 1 em 1 para cada registro dentro do lote de serviço.
                nroSeqAux = "";
                nroSeqAux = ((mapaRegistros[agrupador].contadorLote + 1) + "");
                conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
                contadorAux = 0; 
                contadorAux = mapaRegistros[agrupador].contadorLote;
                mapaRegistros[agrupador] << [ contadorLote : mapaRegistros[agrupador].contadorLote + 1];
                mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ contadorRegistroB : contadorAux + 1];
            }senao{
                nroSeqAux = "";
                nroSeqAux = (mapaRegistros[agrupador].registrosLote[agrupadorAux].contadorRegistroB + "");
                conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
            }
            conteudoArquivoB += 'B';  //B.05 - Código do segmento - “B”.
            conteudoArquivoB += " ".multiply(3); //B.06 - Uso FEBRABAN - preencher com espaços.
            se (tipoCredor == "JURIDICA"){  //B.07 - Tipo de inscrição - Retornado conforme recebido. “1” = quando CPF (pessoa física) “2” = quando CNPJ (pessoa jurídica) 
                conteudoArquivoB += '2';
                conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cnpj,14)))+cnpj);     
            }senao{//B.08 - Número de inscrição CPF ou CNPJ
                conteudoArquivoB += '1';
                conteudoArquivoB += ((Caracteres.repetir('0', 14 - defineTamanho(cpf,14)))+cpf);
            }
        
            //   Buscando dados de endereço do credor
            camposConfigCredor    = "credor.id, logradouro.nome, numero, complemento, bairro.nome, municipio(nome,uf), cep";
            criteriosConfigCredor = "credor.id = $idCredor";
            logradouro  = "";
            numero = 0;
            complemento  = "";
            bairro  = "";
            cidade  = "";
            uf  = "";
            cep = "";
            percorrer(dadosEndereco.busca(campos:camposConfigCredor, criterio: criteriosConfigCredor )) { dadosCredor ->
                // imprimir " => Fonte 26"
                logradouro  = retirarCaracteres(dadosCredor.logradouro.nome.maiusculo);
                numero      = dadosCredor.numero.maiusculo;
                complemento = retirarCaracteres(dadosCredor.complemento.maiusculo);
                bairro      = retirarCaracteres(dadosCredor.bairro.nome.maiusculo);
                cidade      = retirarCaracteres(dadosCredor.municipio.nome.maiusculo);
                uf          = dadosCredor.municipio.uf.maiusculo;
                cep         = dadosCredor.cep;
            }
            se (defineTamanho(logradouro,30) > 30){logradouro = Caracteres.esquerda(logradouro, 30)}
            conteudoArquivoB += (logradouro + (Caracteres.repetir(' ', 30 - defineTamanho(logradouro,30))))//B.09 - Logradouro - preencher com o nome da Rua, Avenida, Alameda. Retornado conforme recebido. 
            se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
            conteudoArquivoB += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero)//B.10 - Número no local - preencher com número do endereço. Retornado conforme recebido.       
            se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
            conteudoArquivoB += (complemento + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15))))//B.11 - Complemento - preencher com o complemento do endereço. Retornado conforme recebido.
            se (defineTamanho(bairro,15) > 15){bairro = Caracteres.esquerda(bairro, 15)}
            conteudoArquivoB += (bairro + (Caracteres.repetir(' ', 15 - defineTamanho(bairro,15))))//B.12 - Bairro - preencher com o bairro do endereço. Retornado conforme recebido. 
            se (defineTamanho(cidade,20) > 20){cidade = Caracteres.esquerda(cidade, 20)}
            conteudoArquivoB += (cidade + (Caracteres.repetir(' ', 20 - defineTamanho(cidade,20))))//B.13 - Cidade - preencher com cidade do endereço. Retornado conforme recebido. 
            cepCredor = Caracteres.esquerda(cep,5);//B.14 - CEP - Código de Endereçamento Postal. Retornado conforme recebido. 
            cepCredorCompl = Caracteres.direita(cep,3);//B.15 - Complemento CEP - complemento do Código de Endereçamento Postal. Retornado conforme recebido. 
            conteudoArquivoB += (Caracteres.esquerda(cepCredor,5) + (Caracteres.repetir('0', 5 - defineTamanho(cepCredor,5))));
            conteudoArquivoB += (Caracteres.esquerda(cepCredorCompl,3) + (Caracteres.repetir(' ', 3 - defineTamanho(cepCredorCompl,3))));
            conteudoArquivoB += (Caracteres.esquerda(uf,2) + (Caracteres.repetir(' ', 2 - defineTamanho(uf,2)))); //B.16 - Sigla do Estado - Código da UF. Retornado conforme recebido. 
            conteudoArquivoB += dataEfetivacaoPg.formatar('ddMMyyyy');//B.17 - Data de vencimento - preencher com a data de vencimento do agendamento para parcela única ou com a data de vencimento da primeira parcela, para agendamentos parcelados
            conteudoArquivoB += (Caracteres.repetir('0', 15));//B.18 - Valor do Documento - preencher com zeros. Retornado com zeros. 
            conteudoArquivoB += (Caracteres.repetir('0', 15));//B.19 - Valor do Abatimento - preencher com zeros. Retornado com zeros. 
            conteudoArquivoB += (Caracteres.repetir('0', 15));//B.20 - Valor do Desconto - preencher com zeros. Retornado com zeros. 
            conteudoArquivoB += (Caracteres.repetir('0', 15));//B.21 - Valor da Mora - preencher com zeros. Retornado com zeros. 
            conteudoArquivoB += (Caracteres.repetir('0', 15));//B.22 - Valor da Multa - preencher com zeros. Retornado com zeros. 
            codDoctoFavorecido = (Caracteres.repetir(' ', 15)); /* ---->>campo 1.06 nunca será 10*/
            conteudoArquivoB += codDoctoFavorecido;//B.23 - Código Documento Favorecido - preencher com espaços. Quando o campo 1.06 for “10” – OP, preencher com o nº do favorecido.  Nos demais casos, preencher com espaços. Retornado com espaços. 
            conteudoArquivoB += " ".multiply(15);//B.24 - Uso da FEBRABAN - preencher com espaço. Retornado com espaços.   
            tipoRegistro = 'DetB';
        }//se cod barra 
        mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
        se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
          mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
        }

        // Envia dados do registro 'TRAILLER' de lote 5
        conteudoArquivo5 = ""
        //contaLinhaLote = contaLinhaLote + 1 // fazer contador de registros por lote
        conteudoArquivo5 += constante.arquivo.banco;  //5.01 - Código do Banco = “341” 
        conteudoArquivo5 += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);//5.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
        conteudoArquivo5 += '5';   //5.03 - Código do Registro = “5”.
        conteudoArquivo5 += (Caracteres.repetir(' ', 9)); //5.04 - Uso exclusivo FEBRABAN - preencher com espaços.
        contadorLote = (mapaRegistros[agrupador].nsr ?: 0) + 2;
        conteudoArquivo5 += ((Caracteres.repetir('0', 6 - defineTamanho(contadorLote,6)))+contadorLote);//5.05 - Quantidade de registros no lote
        valorTrailerLoteAux = "";
        valorTrailerLoteAux = (mapaRegistros[agrupador].valorTotalLote + "").substituir(".","");
        conteudoArquivo5 +=((Caracteres.repetir('0', 18 - defineTamanho(valorTrailerLoteAux,18)))+valorTrailerLoteAux);//5.06 - Somatório dos valores 
        conteudoArquivo5 += (Caracteres.repetir('0', 18));//5.07 - Somatório qtde moedas
        conteudoArquivo5 += (Caracteres.repetir('0', 6));//5.08 - Número aviso débito
        conteudoArquivo5 += (Caracteres.repetir(' ', 165));//5.09 - Uso exclusivo FEBRABAN 2 - preencher com espaços.
        conteudoArquivo5 += (Caracteres.repetir(' ', 10)); // 10 ajustar //5.10 - Ocorrências
        //tipoRegistro     = 'Reg5';        
        mapaRegistros[agrupador] << [ // atualizando o mapa já existente como trailler do lote em questão;
            trailerLote : ajusta240(conteudoArquivo5)
        ];
        nroSeq = 0;
        //contaLinhaLote = 0;
    } // fim do percorrer pagDevReceita
}


// Buscando dados de devolução da receita



contaLinha = 0;

mapaRegistros.each{ agrupadores,linhas -> 
arquivo.escrever(ajusta240(linhas.listaLote));
arquivo.novaLinha();
//imprimir linhas.listaLote;
contaLinha++
linhas.registrosLote.each{ grupo,itens -> 
    // registro A
    se(itens.detalheRegistroA != nulo){arquivo.escrever(ajusta240(itens.detalheRegistroA)); contaLinha++; arquivo.novaLinha();}
    // registro B
    se(itens.detalheRegistroB != nulo){arquivo.escrever(ajusta240(itens.detalheRegistroB)); contaLinha++; arquivo.novaLinha();}
    // registro J
    se(itens.detalheRegistroJ != nulo){arquivo.escrever(ajusta240(itens.detalheRegistroJ)); contaLinha++; arquivo.novaLinha();}
    /* imprimir itens.detalheRegistroA;
    imprimir itens.detalheRegistroB;
    imprimir itens.detalheRegistroJ;*/
    }
    // imprimir linhas.trailerLote
    arquivo.escrever(linhas.trailerLote)
    contaLinha++;
    arquivo.novaLinha();
}

//   Envia dados do registro 'TRAILLER' de arquivo 9  
conteudoArquivo9 = '341';//9.01 - Código do Banco = “341” 
conteudoArquivo9 += '9999';//9.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
conteudoArquivo9 += '9';   //9.03 - Código do Registro = “9”.
conteudoArquivo9 += (Caracteres.repetir(' ', 9)); //9.04 - Uso exclusivo FEBRABAN - preencher com espaços.
conteudoArquivo9 += ((Caracteres.repetir('0', 6 - defineTamanho(loteServico,6)))+loteServico);//9.05 - Quantidade de lotes no arquivo
//  conteudoArquivoB += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico);
contaLinha = contaLinha+2;
conteudoArquivo9 += ((Caracteres.repetir('0', 6 - defineTamanho(contaLinha,6)))+contaLinha); //9.06 - Quantidade de registros no arquivo
conteudoArquivo9 += (Caracteres.repetir('0', 6)) //9.07 - Quantidade de contas para conciliação
conteudoArquivo9 += (Caracteres.repetir(' ', 207)) //9.08 - Uso exclusivo FEBRABAN 2 - preencher com espaços.
arquivo.escrever(ajusta240(conteudoArquivo9));
}
retornar Resultado.arquivo(arquivo)

