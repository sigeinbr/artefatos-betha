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

mapaRegistros  = [:]
listaLote      = [] 

configuracaoId = parametros.configuracaoId.valor
pacoteId       = parametros.pacotesIds.selecionados.valor.join(',')
listaPacoteId  = pacoteId.dividir(/,/).toList().collect { it.trim() }

// println configuracaoId
// println listaPacoteId
hoje           = Datas.hoje()


// Defininco constantes para desenvolvimento do arquivo, para não colocar numeros fixos mais fim atributos de um objeto
// TODO : Vericicar se os dados de entidade, nome,cnpj não podem ser considerados como a entidade logada ? ai conseguimos pegar pelo contextoExecucao.idEntidade
// e ai colocamos isso no objeto constante, que denifi escopos fixos para o arquivo 

def constante = [ 
  zero : "0",
  espaco : " ",
  dataHora : Datas.hoje(),
  data : Datas.hoje().formatar('ddMMyyyy'),
  hora : Datas.hoje().formatar('kkmmss'),
  moeda : 'BRL',
  arquivo : [
    banco : "001",
    estrutura : [
      header : "0",
      headerLote : "1",
      registerIniLote : "2",
      segmentosLote : "3",
      registerFimLote : "4",
      trailerLote : "5",
      trailer : "9"
    ],
    segmento : [
      a : "A",
      b : "B",
      h : "H",
      k : "K",
      j : "J"
    ],
    tipo : [
      remessa : "1" ,
      retorno : "2"
    ],
    versao : "030"
  ],
  direcao : [
    esquerdo : "E",
    direito : "D"
  ]
]


// função parecida com o repetir.. porem adaptada para os arquivos.
//@value = valor 
//@x = quantidade de vezes(x) que vai se repetir aquele valor
def repeat = { value,x ->
  return value.multiply(x)
}

//@content = conteudo da variavel queremos concatenar
//@value = valor que vamos concatenar ex : zeros, espaço ou qualquer outro valor
//@size = tamanho maximo do arquivo
//@direction = direção da concatenação :  "E" - Esquerda / "D" - Direita
addConcat = {content,size,value,direction -> 
  // imprimir " >> Fuction addConcat"
  // imprimir " >> $content,$value,$direction"
  dif = (size - content.tamanho())
  content = (content.tamanho() > size) ? content.esquerda(size) : content // valida o tamanho do conteudo x o tamanho que pode se renviado no arquivo
  if(dif > 0){
    if(direction == "E"){
      content = String.valueOf(value).multiply(dif).concat(content)
    }else{ // "D" - direta
      content = content.concat(String.valueOf(value).multiply(dif))
    }
  }
  return content
}


// Função que retira caracteres especiais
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
  
  /* Lendo dados do pacote (informação comum a todos os documentos do pacote)
*************************/
  
  camposConfig = "id,entidade.id,entidade.cnpj,contaBancariaEntidade.conta.agencia.numeroAgencia, contaBancariaEntidade.conta.agencia.digitoAgencia,contaBancariaEntidade.conta.numero,contaBancariaEntidade.conta.digito,entidade.nome, numero,contaBancariaEntidade.id, contaBancariaEntidade.conta.tipo,data,camposAdicionais.padrao.dataAgendamento,camposAdicionais.padrao(motivoA32,finalidade_outros_bancos,finalidades_excepcionais)";
criteriosConfig  = "id in ($pacoteId)"; // TES: pacoteId pode ter mais de um id separado por vírgula
dataAgendamento  = '';
motivoA32        = '';
dataEfetivacaoPg = '';
// TES: dataPagamento/dataEfetivacaoPg/motivoA32 são atributos por pacote (não da conta),
// então precisam ser guardados por pacote para uso correto quando o arquivo reúne mais de um.
mapaDadosPacote  = [:];

percorrer(dadosPacotes.busca(campos:camposConfig, criterio: criteriosConfig )) {
  //   imprimir "Dados Pacote >> ".concat(String.valueOf(item))
  pCnpjEntidade       = item.entidade.cnpj;
  pAgenciaEntidade    = item.contaBancariaEntidade.conta.agencia.numeroAgencia;
  pDigAgenciaEntidade = item.contaBancariaEntidade.conta.agencia.digitoAgencia.maiusculo;
  pContaEntidade      = item.contaBancariaEntidade.conta.numero;
  pDigContaEntidade   = item.contaBancariaEntidade.conta.digito.maiusculo;  
  pNomeEntidade       = retirarCaracteres(item.entidade.nome.maiusculo);   
  pIdEntidade         = item.entidade.id;
  pNumeroPacote       = item.numero;
  pContaBancariaId    = item.contaBancariaEntidade.id;
  pTipoContaEntidade  = item.contaBancariaEntidade.conta.tipo;
  dataPagamento       = item.data;
  dataAgendamento     = item.camposAdicionais.padrao?.dataAgendamento?:nulo;
  
  //* @TES-19246: Altrerada geração do campo A.32, conforme novas regras definidas
  motivoA32 = "  ";
  if(item?.camposAdicionais?.padrao?.motivoA32?.valor?:"" != "") {
    motivoA32 = item.camposAdicionais.padrao.motivoA32.valor;
  }else if(item?.camposAdicionais?.padrao?.finalidade_outros_bancos?.valor?:"" != "") {
    motivoA32 = item.camposAdicionais.padrao.finalidade_outros_bancos.valor;
  }else if(item?.camposAdicionais?.padrao?.finalidades_excepcionais?.valor?:"" != "") {
    motivoA32 = item.camposAdicionais.padrao.finalidades_excepcionais.valor;
  }
  
  se (dataAgendamento == nulo){
    dataEfetivacaoPg = dataPagamento
  }senao{
    dataEfetivacaoPg = dataAgendamento
  }
  
  mapaDadosPacote[item.id] = [
    dataPagamento    : dataPagamento,
    dataEfetivacaoPg : dataEfetivacaoPg,
    motivoA32        : motivoA32
  ];
  
  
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

// Lendo campos adicionais da conta bancária da entidade
percorrer(dadosContas.busca(campos:"camposAdicionais.padrao.convenio, camposAdicionais.padrao.codCompromisso,camposAdicionais.padrao.paramTransmissao", criterio: "id = $pContaBancariaId")) {
  codConvenioBanco = item.camposAdicionais.padrao.convenio;
  parTransmissao   = item.camposAdicionais.padrao.paramTransmissao;
  codCompromisso   = item.camposAdicionais.padrao.codCompromisso;
  se (!codConvenioBanco){codConvenioBanco = ""}
  se (!parTransmissao)  {parTransmissao   = ""}
  se (!codCompromisso)  {codCompromisso   = ""}
}

/* ======================================================================
* Funções reutilizáveis de montagem do arquivo CNAB 240 (header de lote,
* detalhe A, detalhe B e trailer de lote). Usadas pelos 4 blocos de
* documento (empenhos, subempenhos, despesas extras e devolução de
* receita) para evitar duplicação de código. Qualquer ajuste de layout
* desses registros deve ser feito aqui, em um único lugar.
* ====================================================================== */

// Monta o header de lote ("1") + bloco de endereço da entidade (campos 1 a 27).
// Usa os dados comuns do arquivo (pCnpjEntidade, codConvenioBanco, pAgenciaEntidade,
// pDigAgenciaEntidade, pContaEntidade, pDigContaEntidade, pNomeEntidade, pIdEntidade),
// já lidos uma única vez no início do script.
//
// bugCepZeroDevolucaoReceita: TES - preserva um bug conhecido que já existia hoje
// apenas no fluxo de devolução de receita: quando a entidade não tem CEP cadastrado
// (cepEntidade == 0), o código monta um trecho extra inválido (chama .tamanho()/
// .esquerda() em cima do número 0) antes de concatenar "00000   ", descasando os
// campos seguintes daquela linha. Decisão (2026-09-10): manter como está e só
// documentar, para avaliação futura - não corrigir sem confirmação.
montaHeaderLote = { loteServicoParam, formaLancParam, bugCepZeroDevolucaoReceita = false ->
  cont = "";
  cont += '001'; //1. 001 à 003 - Código do banco
  cont += ((Caracteres.repetir('0', 4 - defineTamanho(loteServicoParam,4)))+loteServicoParam); //2. 004 à 007 - Lote de serviço
  cont += '1'; //3. 008 à 008 - Código de registro
  cont += 'C'; //4. 009 à 009 - Tipo de operação (pagamento)
  cont += '20'; //5. 010 à 011 - Tipo de serviço
  cont += formaLancParam; //6. 012 à 013 - Forma de lançamento
  cont += '020'; //7. 014 à 016 - Versão do leiaute do lote (padrão FEBRABAN Caixa)
  cont += ' '; //8. 017 à 017 - Filler
  cont += '2'; //9. 018 à 018 - Tipo de inscrição
  cont += pCnpjEntidade; //10. 019 à 032 - Número da inscrição
  //11. 033 à 052 - Grupo Código Convênio no Banco
  cont += ((Caracteres.repetir('0', 9 - defineTamanho(codConvenioBanco,9))) + codConvenioBanco);
  cont += ('0126       ');
  se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
  cont += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade); //12. Agência da Conta Corrente
  se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
  cont += (pDigAgenciaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigAgenciaEntidade,1)))); //13. DV da Agência
  se (defineTamanho(pContaEntidade,12) > 12){pContaEntidade = Caracteres.esquerda(pContaEntidade, 12)}
  cont += ((Caracteres.repetir('0', 12 - defineTamanho(pContaEntidade,12))) + pContaEntidade); //14. Número da Conta Corrente
  se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
  cont += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1)))); //15. DV da Conta Corrente
  cont += " "; //16. Dígito da Agência/Conta
  se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
  cont += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30)))); //17. Nome da Empresa
  cont += (Caracteres.repetir(' ', 40)); //18. Mensagem de Aviso 1
  
  // Lendo dados de endereço da entidade
  camposConfigEntidadeLote    = "id, endereco,numero,complemento,municipio.nome,cep,municipio.estado.uf";
  criteriosConfigEntidadeLote = "id = $pIdEntidade";
  percorrer(dadosEntidades.busca(campos:camposConfigEntidadeLote, criterio: criteriosConfigEntidadeLote )) { dadosEntidade ->
    endereco    = retirarCaracteres(dadosEntidade.endereco.maiusculo);
    complemento = retirarCaracteres(dadosEntidade.complemento.maiusculo);
    municipio   = retirarCaracteres(dadosEntidade.municipio.nome.maiusculo);
    se (defineTamanho(endereco,30) > 30){endereco = Caracteres.esquerda(endereco, 30)}
    cont += ((endereco) + (Caracteres.repetir(' ', 30 - defineTamanho(endereco,30)))); //19. Logradouro
    numero = dadosEntidade.numero;
    se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
    cont += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero); //20. Número no local
    se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
    cont += ((complemento) + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15)))); //21. Complemento
    se (defineTamanho(municipio,20) > 20){municipio = Caracteres.esquerda(municipio, 20)}
    cont += ((municipio) + (Caracteres.repetir(' ', 20 - defineTamanho(municipio,20)))); //22. Cidade
    //23/24. CEP + Complemento CEP
    cepEntidade = 0;
    cepEntidade = dadosEntidade.cep;
    se (cepEntidade == 0){
      se (bugCepZeroDevolucaoReceita) {
        // TES: ver observação de bug conhecido no comentário da função, acima.
        cont += (cepEntidade.tamanho() > 8) ? cepEntidade.esquerda(8) : addConcat(cepEntidade,8,constante.espaco,constante.direcao.direito);
      }
      cont += "00000   ";
    }senao{
      cont += (Caracteres.esquerda(cepEntidade,8) + (Caracteres.repetir('0', 8 - defineTamanho(cepEntidade,8))));
    }
    cont += (dadosEntidade.municipio.estado.uf + (Caracteres.repetir(' ', 2 - defineTamanho(dadosEntidade.municipio.estado.uf,2)))); //25. Sigla do Estado
    cont += "        "; //26. Uso exclusivo FEBRABAN
    cont += "          "; //27. Ocorrências
  }
  retornar cont;
};
  
  // Busca e formata os dados de endereço do credor, usados no registro B (campos B.09 a B.16).
  //
  // aplicarLimpezaUfCepLegado: TES - hoje só o fluxo de subempenho aplica retirarCaracteres()
  // em uf/cep (nos outros 3 tipos de documento isso não é feito). Mantido como parâmetro só
  // para não mudar esse comportamento sem avaliação prévia - avaliar se vale padronizar.
  buscaEnderecoCredor = { idCredorParam, aplicarLimpezaUfCepLegado = false ->
    camposConfigCredorFn    = "credor.id, logradouro.nome, numero, complemento, bairro.nome, municipio(nome,uf), cep";
    criteriosConfigCredorFn = "credor.id = $idCredorParam";
    enderecoCredor = [ logradouro: "", numero: 0, complemento: "", bairro: "", cidade: "", uf: "", cep: "" ];
    percorrer(dadosEndereco.busca(campos:camposConfigCredorFn, criterio: criteriosConfigCredorFn )) { dadosCredor ->
      enderecoCredor.logradouro  = retirarCaracteres(dadosCredor.logradouro.nome.maiusculo);
      enderecoCredor.numero      = retirarCaracteres(dadosCredor.numero.maiusculo);
      enderecoCredor.complemento = retirarCaracteres(dadosCredor.complemento.maiusculo);
      enderecoCredor.bairro      = retirarCaracteres(dadosCredor.bairro.nome.maiusculo);
      enderecoCredor.cidade      = retirarCaracteres(dadosCredor.municipio.nome.maiusculo);
      se (aplicarLimpezaUfCepLegado) {
        enderecoCredor.uf  = retirarCaracteres(dadosCredor.municipio.uf.maiusculo);
        enderecoCredor.cep = retirarCaracteres(dadosCredor.cep);
      }senao{
        enderecoCredor.uf  = dadosCredor.municipio.uf.maiusculo;
        enderecoCredor.cep = dadosCredor.cep;
      }
    }
    retornar enderecoCredor;
  };
    
    // Monta o registro de Detalhe A (campos A.01 a A.30). Além do texto, atualiza os
    // totais do lote e do agrupamento credor+conta em mapaRegistros (mesmo comportamento
    // que já existia inline em cada bloco de documento).
    //
    // Parâmetros esperados em p: agrupador, agrupadorAux, numBanco, numeroAgenciaCredor,
    // digitoAgenciaCredor (já com/sem .maiusculo, conforme o tipo de documento chamador),
    // numConta (já limpo pela regex do tipo de documento chamador), digitoContaCredor,
    // credorNome, dataEfetivacaoPg, motivoA32, valor.
    montaDetalheA = { p ->
      cont = "";
      cont += '001'; //1. Código do banco
      cont += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[p.agrupador].loteServico,4)))+mapaRegistros[p.agrupador].loteServico); //2. Lote de serviço
      cont += '3'; //3. Código de registro
      //4. Número Sequencial do Registro
      se(mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux].contadorRegistroA == 0){
        nroSeqAux = ((mapaRegistros[p.agrupador].contadorLote + 1) + "");
        cont += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
        contadorAux = mapaRegistros[p.agrupador].contadorLote;
        mapaRegistros[p.agrupador] << [ contadorLote : mapaRegistros[p.agrupador].contadorLote + 1];
        mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux] << [ contadorRegistroA : contadorAux + 1];
      }senao{
        nroSeqAux = (mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux].contadorRegistroA + "");
        cont += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
      }
      cont += 'A'; //5. Código do segmento
      cont += '0'; //6. Tipo de movimento
      cont += '00'; //7. Código instrução movimento
      se (p.numBanco != '001'){ //A.08 - Câmara de Compensação
        cont += '018';
      }senao{
        cont += '000';
      }
      cont += ((Caracteres.repetir('0', 3 - defineTamanho(p.numBanco,3)))+p.numBanco); //A.09 - Código Banco de Destino
      numeroAgenciaCredor = p.numeroAgenciaCredor;
      se (defineTamanho(numeroAgenciaCredor,5) > 5){numeroAgenciaCredor = Caracteres.esquerda(numeroAgenciaCredor, 5)}
      cont += ((Caracteres.repetir('0', 5 - defineTamanho(numeroAgenciaCredor,5))) + numeroAgenciaCredor); //A.10 - Agência de Destino
      digitoAgenciaCredor = p.digitoAgenciaCredor;
      se (defineTamanho(digitoAgenciaCredor,1) > 1){digitoAgenciaCredor = Caracteres.esquerda(digitoAgenciaCredor, 1)}
      cont += (digitoAgenciaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoAgenciaCredor,1)))); //A.11 - DV Agência de Destino
      numConta = p.numConta;
      se(numConta.expressao(~/0|1|2|3|4|5|6|7|8|9/).encontrouPadrao() == true){
        numConta = numConta;
      }senao{
        numConta = 0;
      }
      se (defineTamanho(numConta,12) > 12){numConta = Caracteres.esquerda(numConta, 12)}
      cont += ((Caracteres.repetir('0', 12 - defineTamanho(numConta,12))) + numConta); //A.12 - Conta Corrente Destino
      digitoContaCredor = p.digitoContaCredor;
      se (defineTamanho(digitoContaCredor,1) > 1){digitoContaCredor = Caracteres.esquerda(digitoContaCredor, 1)}
      cont += (digitoContaCredor + (Caracteres.repetir(' ', 1 - defineTamanho(digitoContaCredor,1)))); //A.13 - DV Conta Destino
      cont += ' '; //A.14 - DV Agência/Conta Destino
      credorNome = p.credorNome;
      se (defineTamanho(credorNome,30) > 30){credorNome = Caracteres.esquerda(credorNome, 30)}
      cont += ((credorNome) + (Caracteres.repetir(' ', 30 - defineTamanho(credorNome,30)))); //A.15 - Nome do terceiro
      cont += (Caracteres.repetir(' ', 20)); //A.16 - Número do Documento Atribuído pela Empresa
      cont += p.dataEfetivacaoPg.formatar('ddMMyyyy'); //A.17 - Data de vencimento
      cont += 'BRL'; //A.18 - Tipo de Moeda
      cont += '000000000000000'; //A.19 - Quantidade de Moeda
      //A.20 - Valor do Lançamento (também atualiza os totais do lote/agrupamento)
      valorDoc = Numeros.arredonda(p.valor, 2);
      se(mapaRegistros[p.agrupador]){
        mapaRegistros[p.agrupador] << [
          valorTotalLote : mapaRegistros[p.agrupador].valorTotalLote + valorDoc
        ]
      }
      se(mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux]){
        mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux] <<[ valorTotalCredorConta : mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux].valorTotalCredorConta + valorDoc ]
      }
      valorSemPonto = (""+mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux].valorTotalCredorConta).substituir(".", "");
      cont += ((Caracteres.repetir('0', 15 - defineTamanho(valorSemPonto,15)))+valorSemPonto);
      cont += Caracteres.repetir(' ', 20); //A.21 - Número Documento Banco
      cont += Caracteres.repetir('0', 8); //A.22 - Data real da efetivação
      cont += Caracteres.repetir('0', 15); //A.23 - Valor Real Efetivado
      cont += (Caracteres.repetir(' ', 40)); //A.24 - Informação 2
      cont += (Caracteres.repetir(' ', 7)); //A.25/A.26 - Finalidade DOC/TED
      cont += p.motivoA32; //A.27 - Complemento da Finalidade pagamento
      cont += '   '; //A.28 - Uso FEBRABAN
      cont += '0'; //A.29 - Aviso ao Favorecido
      cont += '          '; //A.30 - Ocorrências
      retornar cont;
    };
      
      // Monta o registro de Detalhe B (campos B.01 a B.26).
      //
      // Parâmetros esperados em p: agrupador, agrupadorAux, tipoCredor, cnpj, cpf, idCredor,
      // dataEfetivacaoPg, aplicarLimpezaUfCepLegado (repassado para buscaEnderecoCredor).
      montaDetalheB = { p ->
        cont = "";
        cont += '001'; //B.01 - Código do Banco
        cont += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[p.agrupador].loteServico,4)))+mapaRegistros[p.agrupador].loteServico); //B.02 - Lote de serviço
        cont += '3'; //B.03 - Código do Registro
        //B.04 - NSR
        se(mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux].contadorRegistroB == 0){
          nroSeqAux = ((mapaRegistros[p.agrupador].contadorLote + 1) + "");
          cont += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
          contadorAux = mapaRegistros[p.agrupador].contadorLote;
          mapaRegistros[p.agrupador] << [ contadorLote : mapaRegistros[p.agrupador].contadorLote + 1];
          mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux] << [ contadorRegistroB : contadorAux + 1];
        }senao{
          nroSeqAux = (mapaRegistros[p.agrupador].registrosLote[p.agrupadorAux].contadorRegistroB + "");
          cont += ((Caracteres.repetir('0', 5 - defineTamanho(nroSeqAux,5)))+nroSeqAux);
        }
        cont += 'B'; //B.05 - Código do segmento
        cont += '   '; //B.06 - Uso FEBRABAN
        //B.07/B.08 - Tipo/Número de inscrição
        se (p.tipoCredor == "JURIDICA"){
          cont += '2';
          cont += ((Caracteres.repetir('0', 14 - defineTamanho(p.cnpj,14)))+p.cnpj);
        }senao{
          cont += '1';
          cont += ((Caracteres.repetir('0', 14 - defineTamanho(p.cpf,14)))+p.cpf);
        }
        
        end = buscaEnderecoCredor(p.idCredor, p.aplicarLimpezaUfCepLegado?:false);
        logradouro = end.logradouro;
        se (defineTamanho(logradouro,30) > 30){logradouro = Caracteres.esquerda(logradouro, 30)}
        cont += ((logradouro) + (Caracteres.repetir(' ', 30 - defineTamanho(logradouro,30)))); //B.09 - Logradouro
        numero = end.numero;
        se (defineTamanho(numero,5) > 5){numero = Caracteres.esquerda(numero, 5)}
        cont += ((Caracteres.repetir('0', 5 - defineTamanho(numero,5))) + numero); //B.10 - Número no local
        complemento = end.complemento;
        se (defineTamanho(complemento,15) > 15){complemento = Caracteres.esquerda(complemento, 15)}
        cont += ((complemento) + (Caracteres.repetir(' ', 15 - defineTamanho(complemento,15)))); //B.11 - Complemento
        bairro = end.bairro;
        se (defineTamanho(bairro,15) > 15){bairro = Caracteres.esquerda(bairro, 15)}
        cont += ((bairro) + (Caracteres.repetir(' ', 15 - defineTamanho(bairro,15)))); //B.12 - Bairro
        cidade = end.cidade;
        se (defineTamanho(cidade,20) > 20){cidade = Caracteres.esquerda(cidade, 20)}
        cont += ((cidade) + (Caracteres.repetir(' ', 20 - defineTamanho(cidade,20)))); //B.13 - Cidade
        cepCredor = Caracteres.esquerda(end.cep,5);
        cepCredorCompl = Caracteres.direita(end.cep,3);
        cont += (Caracteres.esquerda(cepCredor,5) + (Caracteres.repetir('0', 5 - defineTamanho(cepCredor,5)))); //B.14 - CEP
        cont += (Caracteres.esquerda(cepCredorCompl,3) + (Caracteres.repetir(' ', 3 - defineTamanho(cepCredorCompl,3)))); //B.15 - Complemento CEP
        uf = end.uf;
        cont += (Caracteres.esquerda(uf,2) + (Caracteres.repetir(' ', 2 - defineTamanho(uf,2)))); //B.16 - Sigla do Estado
        cont += p.dataEfetivacaoPg.formatar('ddMMyyyy'); //B.17 - Data de vencimento
        cont += (Caracteres.repetir('0', 15)); //B.18 - Valor do Documento
        cont += (Caracteres.repetir('0', 15)); //B.19 - Valor do Abatimento
        cont += (Caracteres.repetir('0', 15)); //B.20 - Valor do Desconto
        cont += (Caracteres.repetir('0', 15)); //B.21 - Valor da Mora
        cont += (Caracteres.repetir('0', 15)); //B.22 - Valor da Multa
        cont += (Caracteres.repetir(' ', 15)); //B.23 - Código Documento Favorecido
        cont += (Caracteres.repetir('0', 15)); //B.24/B.25/B.26
        retornar cont;
      };
        
        // Monta o registro TRAILER de lote ("5") - soma de registros e valores do lote.
        //
        // avisoDebitoComEspaco: TES - hoje o campo 5.08 (Número aviso débito) é preenchido
        // com zeros em empenho/subempenho, mas com espaços em branco em despesa extra e
        // devolução de receita. Mantido como parâmetro para não mudar esse comportamento
        // sem avaliação prévia - avaliar se vale padronizar (provavelmente para zeros).
        montaTrailerLote = { agrupador, avisoDebitoComEspaco = false ->
          cont = "";
          cont += '001'; //5.01 - Código do Banco
          cont += ((Caracteres.repetir('0', 4 - defineTamanho(mapaRegistros[agrupador].loteServico,4)))+mapaRegistros[agrupador].loteServico); //5.02 - Lote de serviço
          cont += '5'; //5.03 - Código do Registro
          cont += (Caracteres.repetir(' ', 9)); //5.04 - Uso exclusivo FEBRABAN
          contadorLoteFinal = mapaRegistros[agrupador].contadorLote + 2;
          cont += ((Caracteres.repetir('0', 6 - defineTamanho(contadorLoteFinal,6)))+contadorLoteFinal); //5.05 - Quantidade de registros no lote
          valorTrailerLoteAux = (mapaRegistros[agrupador].valorTotalLote + "").substituir(".","");
          cont += ((Caracteres.repetir('0', 18 - defineTamanho(valorTrailerLoteAux,18)))+valorTrailerLoteAux); //5.06 - Somatório dos valores
          cont += (Caracteres.repetir('0', 18)); //5.07 - Somatório qtde moedas
          se (avisoDebitoComEspaco) {
            cont += (Caracteres.repetir(' ', 6)); //5.08 - Número aviso débito (ver observação acima)
          }senao{
            cont += (Caracteres.repetir('0', 6)); //5.08 - Número aviso débito
          }
          cont += (Caracteres.repetir(' ', 165)); //5.09 - Uso exclusivo FEBRABAN 2
          cont += (Caracteres.repetir(' ', 10)); //5.10 - Ocorrências
          retornar cont;
        };
          
          // Registro “HEADER” de Arquivo - “0”
          
          contHeaderArquivo = "";
contHeaderArquivo += '001';  //1. 001 à 003 - Código do banco
contHeaderArquivo += (Caracteres.repetir('0', 4));//2. 004 à 007 - Lote de serviço
contHeaderArquivo += '0'; //3. 008 à 008 - Código de registro
contHeaderArquivo += (Caracteres.repetir(' ', 9));//4. 009 à 017 - Filler
contHeaderArquivo += '2';//5. 018 à 018 - Tipo de inscrição: 2-PJ
contHeaderArquivo += pCnpjEntidade; //6. 019 à 032 - Número de inscrição: CNPJ
contHeaderArquivo += ((Caracteres.repetir('0', 9 - defineTamanho(codConvenioBanco,9))) + codConvenioBanco); //7.BB1. 033 à 041 - Código convênio banco - Campo adicional no cadastro da conta
//7.BB2. 042 à 045 - Código
//7.BB3. 046 à 050 - Código
//7.BB4. 051 à 052 - Código
contHeaderArquivo += ('0126       ');
se (defineTamanho(pAgenciaEntidade,5) > 5){pAgenciaEntidade = Caracteres.esquerda(pAgenciaEntidade, 5)}
contHeaderArquivo += ((Caracteres.repetir('0', 5 - defineTamanho(pAgenciaEntidade,5))) + pAgenciaEntidade);//8. 053 à 057 - Agência da conta corrente entidade
se (defineTamanho(pDigAgenciaEntidade,1) > 1){pDigAgenciaEntidade = Caracteres.esquerda(pDigAgenciaEntidade, 1)}
contHeaderArquivo += (pDigAgenciaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigAgenciaEntidade,1))));//9. 058 à 058 - DV da agência entidade
se (defineTamanho(pContaEntidade,12) > 12){pContaEntidade = Caracteres.esquerda(pContaEntidade, 12)}
contHeaderArquivo += ((Caracteres.repetir('0', 12 - defineTamanho(pContaEntidade,12))) + pContaEntidade);//10. 059 à 070 - Número da conta corrente entidade
se (defineTamanho(pDigContaEntidade,1) > 1){pDigContaEntidade = Caracteres.esquerda(pDigContaEntidade, 1)}
contHeaderArquivo += (pDigContaEntidade + (Caracteres.repetir(' ', 1 - defineTamanho(pDigContaEntidade,1))));//11. 071 à 071 - DV da conta entidade
contHeaderArquivo += ' ';//12. 072 à 072 - DV da agência/conta 
se (defineTamanho(pNomeEntidade,30) > 30){pNomeEntidade = Caracteres.esquerda(pNomeEntidade, 30)}
contHeaderArquivo += (pNomeEntidade + (Caracteres.repetir(' ', 30 - defineTamanho(pNomeEntidade,30))));//13. 073 à 102 - Nome da empresa
contHeaderArquivo += 'BANCO DO BRASIL               ';//14. 103 à 132 - Nome do banco. Fixo
//contHeaderArquivo += (Caracteres.repetir(' ', 10));//15. 133 à 142 - Filler
contHeaderArquivo += repeat(constante.espaco,10) //15. 133 à 142 - Filler
contHeaderArquivo += '1';  //16. 143 à 143 - Código da remessa(1)/retorno(2)
contHeaderArquivo += (Datas.hoje().formatar('ddMMyyyy')); //17. 144 à 151 - Data da geração do arquivo
contHeaderArquivo += (Datas.hoje().formatar('kkmmss')); //18. 152 à 157 - Hora da geração do arquivo
// 19. 158 à 163 - Número sequencial do arquivo (identificador da geração)
// Como o arquivo agora pode reunir mais de um pacote (um lote por pacote), não é
// mais possível usar o número de um único pacote como identificador. Passa-se a
// usar um identificador da própria geração: data (dia+mês) + conta bancária,
// já que todos os pacotes do arquivo pertencem à mesma conta.
identificadorGeracaoData  = hoje.formatar('ddMM'); // 4 dígitos: dia e mês da geração do arquivo
identificadorGeracaoConta = Caracteres.direita(pContaEntidade, 2);
se (defineTamanho(identificadorGeracaoConta,2) > 2){identificadorGeracaoConta = Caracteres.esquerda(identificadorGeracaoConta, 2)}
identificadorGeracaoConta = ((Caracteres.repetir('0', 2 - defineTamanho(identificadorGeracaoConta,2))) + identificadorGeracaoConta);
contHeaderArquivo += (identificadorGeracaoData + identificadorGeracaoConta);
contHeaderArquivo += '030';  //20. 164 à 166 - Versão leiaute arquivo
contHeaderArquivo += '00000';  //21. 167 à 171 - Densidade de gravação
contHeaderArquivo += (Caracteres.repetir(' ', 20)); //22. 172 à 191 - Reservado do banco
contHeaderArquivo += (Caracteres.repetir(' ', 20)); //23. 192 à 211 - Reservado da empresa
contHeaderArquivo += (Caracteres.repetir(' ', 11));  //24. 212 à 222 - Uso exclusivo da FEBRABAN
contHeaderArquivo += (Caracteres.repetir(' ', 3)); //25. 223 à 225 - Identificação de cobrança
contHeaderArquivo += '000'; //26. 226 à 228 - Uso exclusivo das VAN
contHeaderArquivo += (Caracteres.repetir(' ', 2));//27. 229 à 230 - Tipo de serviço
contHeaderArquivo += (Caracteres.repetir(' ', 10));//28. 231 à 240 - Ocorrência cobrança sem papel

// Nome do arquivo: quando há mais de um pacote, o número do pacote deixa de fazer sentido
// como identificador (o arquivo passa a conter vários), então usa-se o número da conta
// bancária no lugar - único, pois todos os pacotes recebidos pertencem à mesma conta.
arquivo = Arquivo.novo('pagamentos_'+ pContaEntidade + "_" + hoje.formatar('yyyy-MM-dd_kk-mm')+ '.rem')
arquivo.escrever(contHeaderArquivo);
arquivo.novaLinha();

// Fim do Registro “HEADER” de Arquivo - “0”

// Lendo itens de pagamento de empenhos   
camposConfig    = "pacote.id, documentoPagamento.valor, documentoPagamento.valorBaixa, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.tipo, documentoPagamento.documento.credor.tipo, documentoPagamento.codigoBarras, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,contaBancariaCredor.conta.banco.numeroBanco,contaBancariaCredor.conta.agencia.numeroAgencia,contaBancariaCredor.conta.agencia.digitoAgencia,contaBancariaCredor.conta.numero,contaBancariaCredor.conta.digito,documentoPagamento.documento.credor.nome,documentoPagamento.id, documentoPagamento.documento.credor.id,documentoPagamento.identificadorContabil";
criteriosConfig = "pacote.id in ($pacoteId)"; // TES: pacoteId pode ter mais de um id separado por vírgula

pEmpValor   = 0;
valorTotalLote = 0;
numBanco    = 0;
tipoCC      = ''
ehTed       = 'S';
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
  pPacoteAtual  = pagEmp.pacote.id; // TES: cada pacote da lista vira um lote separado no arquivo
  dadosPacoteAtual = mapaDadosPacote[pPacoteAtual]; // TES: dataPagamento/dataEfetivacaoPg/motivoA32 são do pacote do documento, não de um pacote global
  dataPagamento    = dadosPacoteAtual.dataPagamento;
  dataEfetivacaoPg = dadosPacoteAtual.dataEfetivacaoPg;
  motivoA32        = dadosPacoteAtual.motivoA32;
  idPagamento   = pagEmp.documentoPagamento.id;
  identificadorContabil = pagEmp.documentoPagamento.identificadorContabil;
  pEmpValor     = pagEmp.documentoPagamento.valorBaixa; // @TES-10525
  anulacaoTotal = 'N'
  
  //* @TES-20813: a anulação só afeta a geração da remessa quando a data da anulação for
  //* igual (ou anterior) à data do pagamento/baixa (dataPagamento, do pacote).
  //* - Anulação com data igual à do pagamento/baixa: aplica a anulação normalmente -
  //*   anulação total não gera nenhum registro da baixa (continuar() abaixo); anulação
  //*   parcial gera apenas o saldo (pEmpValor já reduzido) com os demais dados do credor.
  //* - Anulação com data POSTERIOR à do pagamento/baixa: a remessa já foi gerada e
  //*   enviada no dia do pagamento, então, por ordem cronológica, a anulação ainda não
  //*   existia - o documento deve ser gerado sem qualquer exceção (valor integral), por
  //*   isso a anulação é ignorada aqui (não decrementa pEmpValor nem marca anulacaoTotal).
  percorrer(dadosAnlPagEmp.busca(campos:"pagamento.id, anulacao.valor, anulacao.data, valorAnulacaoBaixa", criterio: "pagamento.id = $identificadorContabil")) { anulPagEmp ->
    pAnulValor    = anulPagEmp.valorAnulacaoBaixa; // @TES-20813: campo correto para o valor anulado desta baixa (anulacao.valorBaixa não existe na entidade Anulacao)
    pagtoId       = anulPagEmp.pagamento.id;
    dataAnulacao  = anulPagEmp.anulacao.data;
    se (identificadorContabil == pagtoId && dataAnulacao <= dataPagamento){
      pEmpValor   = pEmpValor - pAnulValor;
      se (pEmpValor == 0){anulacaoTotal = 'S'}
    }
  }
  
  se (anulacaoTotal == 'S'){continuar()}
  
  numBanco      = pagEmp.contaBancariaCredor.conta.banco.numeroBanco;
  tipoCC        = pagEmp.contaBancariaCredor.conta.tipo;
  ehTed         = 'S';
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
    numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
    descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao;
    
  }
  
  // Identifica o agrupamento que definirá header de lote e detalhes do arquivo
  se (numBanco != '001'){
    formaLanc  = '03';
    agrupaMapa = 'TED';
  }senao{
    se (tipoCC != "CORRENTE"){
      formaLanc  = '05';
      agrupaMapa = 'POU';
    }senao{
      formaLanc = '01';
      agrupaMapa = 'COR';
    }
  }
  // Caso ainda não exista o registro do lote em questão, gera a linha e em seguida envia estes dados gerados para o mapa  
  tipoRegistro     = 'Lote';
  credor       = 0;
  agrupador = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro
    // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
  ];
  
  agrupadorAux = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro,
    credor       : idCredor,
    idPagamento  : idPagamento, // TES: individual por liquidações - cada pagamento vira um detalhe A/B próprio, sem agrupar por credor+conta
    numeroContaCredor : pagEmp.contaBancariaCredor.conta.numero,
    digitoContaCredor :  pagEmp.contaBancariaCredor.conta.digito
  ];
  mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
  
  se(!mapaRegistros[agrupador]){ 
    se (anulacaoTotal = 'N'){
      loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor
      contHeaderLote = montaHeaderLote(loteServico, formaLanc);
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
        registrosLote : mapaRegistrosLote ,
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
  
  // Envia dados de detalhe A
  nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
  nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
  contaLinhaLote = contaLinhaLote + 1 
  se (codBarra == ""){
    tipoRegistro = 'DetA';
    conteudoArquivoA = montaDetalheA([
      agrupador           : agrupador,
      agrupadorAux        : agrupadorAux,
      numBanco            : numBanco,
      numeroAgenciaCredor : pagEmp.contaBancariaCredor.conta.agencia.numeroAgencia,
      digitoAgenciaCredor : pagEmp.contaBancariaCredor.conta.agencia.digitoAgencia.maiusculo,
      digitoContaCredor   : pagEmp.contaBancariaCredor.conta.digito.maiusculo,
      // TES: empenho usa esta regex (mais restrita que [^0-9], usada nos outros 3 tipos) para limpar a conta do credor - ver observação para avaliar padronização
      numConta            : pagEmp.contaBancariaCredor.conta.numero.expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor(""),
      credorNome          : retirarCaracteres(pagEmp.documentoPagamento.documento.credor.nome.maiusculo),
      dataEfetivacaoPg    : dataEfetivacaoPg,
      motivoA32           : motivoA32,
      valor               : pEmpValor
    ]);
    tipoRegistro = 'DetB';
    contaLinhaLote = contaLinhaLote + 1
    nroSeq      = nroSeq      + 1
    conteudoArquivoB = montaDetalheB([
      agrupador                : agrupador,
      agrupadorAux             : agrupadorAux,
      tipoCredor               : tipoCredor,
      cnpj                     : cnpj,
      cpf                      : cpf,
      idCredor                 : idCredor,
      dataEfetivacaoPg         : dataEfetivacaoPg,
      aplicarLimpezaUfCepLegado: false // TES: só subempenho aplica essa limpeza extra - ver observação
    ]);
  }
  
  mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
  se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
    mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
  }
  // Envia dados do registro 'TRAILLER' de lote 5
  mapaRegistros[agrupador] << [
    trailerLote : montaTrailerLote(agrupador)
  ];
  nroSeq = 0;
  //contaLinhaLote = 0;
} // fim do percorrer pagEmp

// Lendo itens de pagamento de subempenhos   


camposConfig    = "pacote.id, documentoPagamento.valor, documentoPagamento.valorBaixa, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.tipo, documentoPagamento.documento.credor.tipo, documentoPagamento.codigoBarras, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,contaBancariaCredor.conta.banco.numeroBanco,contaBancariaCredor.conta.agencia.numeroAgencia,contaBancariaCredor.conta.agencia.digitoAgencia,contaBancariaCredor.conta.numero,contaBancariaCredor.conta.digito,documentoPagamento.documento.credor.nome,documentoPagamento.id, documentoPagamento.documento.credor.id,documentoPagamento.identificadorContabil";
criteriosConfig = "pacote.id in ($pacoteId)"; // TES: pacoteId pode ter mais de um id separado por vírgula
pEmpValor   = 0;
valorTotalLote = 0;
numBanco    = 0;
tipoCC      = ''
ehTed       = 'S';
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
  pPacoteAtual  = pagSubEmp.pacote.id; // TES: cada pacote da lista vira um lote separado no arquivo
  dadosPacoteAtual = mapaDadosPacote[pPacoteAtual]; // TES: dataPagamento/dataEfetivacaoPg/motivoA32 são do pacote do documento, não de um pacote global
  dataPagamento    = dadosPacoteAtual.dataPagamento;
  dataEfetivacaoPg = dadosPacoteAtual.dataEfetivacaoPg;
  motivoA32        = dadosPacoteAtual.motivoA32;
  idPagamento   = pagSubEmp.documentoPagamento.id;
  identificadorContabil = pagSubEmp.documentoPagamento.identificadorContabil;
  pEmpValor     = pagSubEmp.documentoPagamento.valorBaixa;
  anulacaoTotal = 'N'
  
  //* @TES-20813: mesma regra aplicada ao bloco de empenhos - a anulação só afeta a
  //* geração da remessa quando a data da anulação for igual (ou anterior) à data do
  //* pagamento/baixa (dataPagamento, do pacote). Anulação com data POSTERIOR ao
  //* pagamento/baixa é ignorada aqui, pois a remessa já foi gerada/enviada no dia do
  //* pagamento e, por ordem cronológica, a anulação ainda não existia.
  percorrer(dadosAnlPagEmp.busca(campos:"pagamento.id, anulacao.valor, anulacao.data, valorAnulacaoBaixa", criterio: "pagamento.id = $identificadorContabil")) { anulPagEmp ->
    pAnulValor    = anulPagEmp.valorAnulacaoBaixa; // @TES-20813: campo correto para o valor anulado desta baixa (anulacao.valorBaixa não existe na entidade Anulacao)
    pagtoId       = anulPagEmp.pagamento.id;
    dataAnulacao  = anulPagEmp.anulacao.data;
    
    se (identificadorContabil == pagtoId && dataAnulacao <= dataPagamento){
      pEmpValor   = pEmpValor - pAnulValor;
      se (pEmpValor == 0){anulacaoTotal = 'S'}
    }
  }
  se (anulacaoTotal == 'S'){continuar()}
  numBanco      = pagSubEmp.contaBancariaCredor.conta.banco.numeroBanco;
  tipoCC        = pagSubEmp.contaBancariaCredor.conta.tipo;
  ehTed         = 'S';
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
    numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
    descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao;
  }
  // Identifica o agrupamento que definirá header de lote e detalhes do arquivo
  se (numBanco != '001'){
    formaLanc  = '03';
    agrupaMapa = 'TED';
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
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro
    // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
  ];
  agrupadorAux = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro,
    credor       : idCredor,
    idPagamento  : idPagamento, // TES: individual por liquidações - cada pagamento vira um detalhe A/B próprio, sem agrupar por credor+conta
    numeroContaCredor : pagSubEmp.contaBancariaCredor.conta.numero,
    digitoContaCredor :  pagSubEmp.contaBancariaCredor.conta.digito
  ];
  mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
  se(!mapaRegistros[agrupador]){
    se(anulacaoTotal == 'N'){
      loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor
      contHeaderLote = montaHeaderLote(loteServico, formaLanc);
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
        registrosLote : mapaRegistrosLote ,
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
  //   Envia dados de detalhe A
  nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
  nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
  contaLinhaLote = contaLinhaLote + 1 
  se(codBarra == ""){
    tipoRegistro = 'DetA';
    conteudoArquivoA = montaDetalheA([
      agrupador           : agrupador,
      agrupadorAux        : agrupadorAux,
      numBanco            : numBanco,
      numeroAgenciaCredor : pagSubEmp.contaBancariaCredor.conta.agencia.numeroAgencia,
      // TES: subempenho não aplica .maiusculo aqui (os outros 3 tipos aplicam) - ver observação para avaliar padronização
      digitoAgenciaCredor : pagSubEmp.contaBancariaCredor.conta.agencia.digitoAgencia,
      digitoContaCredor   : pagSubEmp.contaBancariaCredor.conta.digito.maiusculo,
      numConta            : pagSubEmp.contaBancariaCredor.conta.numero.expressao(~/[^0-9]/).substituirPor(""),
      credorNome          : retirarCaracteres(pagSubEmp.documentoPagamento.documento.credor.nome.maiusculo),
      dataEfetivacaoPg    : dataEfetivacaoPg,
      motivoA32           : motivoA32,
      valor               : pEmpValor
    ]);
    tipoRegistro = 'DetB';
    contaLinhaLote = contaLinhaLote + 1
    nroSeq      = nroSeq      + 1
    conteudoArquivoB = montaDetalheB([
      agrupador                : agrupador,
      agrupadorAux             : agrupadorAux,
      tipoCredor               : tipoCredor,
      cnpj                     : cnpj,
      cpf                      : cpf,
      idCredor                 : idCredor,
      dataEfetivacaoPg         : dataEfetivacaoPg,
      aplicarLimpezaUfCepLegado: true // TES: só subempenho aplica essa limpeza extra em uf/cep - ver observação
    ]);
  }
  mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
  se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
    mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
  }
  // Envia dados do registro 'TRAILLER' de lote 5
  mapaRegistros[agrupador] << [
    trailerLote : montaTrailerLote(agrupador)
  ];
  nroSeq = 0;
  //contaLinhaLote = 0;
} // fim do percorrer pagSubEmp

// Lendo itens de pagamento de despesa extra   
// TODO : Despesas Extras 
camposConfig    = "id, pacote.id, documentoPagamento.valor, documentoPagamento.valorBaixa, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.tipo, documentoPagamento.documento.credor.tipo, documentoPagamento.codigoBarras, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,contaBancariaCredor.conta.banco.numeroBanco,contaBancariaCredor.conta.agencia.numeroAgencia,contaBancariaCredor.conta.agencia.digitoAgencia,contaBancariaCredor.conta.numero,contaBancariaCredor.conta.digito,documentoPagamento.documento.credor.nome,documentoPagamento.id, contaBancariaCredor.credor.id";
criteriosConfig = "pacote.id in ($pacoteId)"; // TES: pacoteId pode ter mais de um id separado por vírgula

pDespexValor   = 0;
valorTotalLote = 0;
numBanco    = 0;
tipoCC      = ''
ehTed       = 'S';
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
  
  pPacoteAtual = pagDespex.pacote.id; // TES: cada pacote da lista vira um lote separado no arquivo
  dadosPacoteAtual = mapaDadosPacote[pPacoteAtual]; // TES: dataEfetivacaoPg/motivoA32 são do pacote do documento, não de um pacote global
  dataEfetivacaoPg = dadosPacoteAtual.dataEfetivacaoPg;
  motivoA32        = dadosPacoteAtual.motivoA32;
  idDespex = pagDespex.id;
  pDespexValor= pagDespex.documentoPagamento.valorBaixa;
  ehAnulada = 'N'
  percorrer(dadosAnlDespex.busca(campos:"documentoPagamentoDespesaExtra.pacote.id, documentoPagamentoDespesaExtra.id", criterio: "documentoPagamentoDespesaExtra.pacote.id in ($pacoteId) and documentoPagamentoDespesaExtra.id = $idDespex")) { anulDespex ->
    idAnlDespex = anulDespex.documentoPagamentoDespesaExtra.id;
    se (idAnlDespex == idDespex){
      ehAnulada = 'S';
    }
  } 
  se (ehAnulada == 'S'){continuar();}
  numBanco    = pagDespex?.contaBancariaCredor?.conta?.banco?.numeroBanco?:0;
  tipoCC      = pagDespex?.contaBancariaCredor?.conta?.tipo?:"";
  ehTed       = 'N';
  tipoCredor  = pagDespex.documentoPagamento.documento.credor.tipo;
  cnpj        = pagDespex.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
  cpf         = pagDespex.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
  idPagamento = pagDespex.documentoPagamento.id;
  idCredor    = pagDespex.contaBancariaCredor.credor.id;
  codBarra    = pagDespex.documentoPagamento.codigoBarras?:"";
  se(codBarra != "") {
    continuar()
  }
  contHeaderLote  = ""
  agrupaMapa      = ""
  idPagamento     = idPagamento;
  percorrer (Dados.contabilidade.v1.credores.busca(campos: "id, tipo, credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza(numero,descricao)", criterio: "id = $idCredor")){ credor ->
    numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
    descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao; 
  }
  //Identifica o agrupamento que definirá header de lote e detalhes do arquivo
  ehTed = (pDespexValor >= 5000) ? 'S' : 'N'
  se (numBanco != '001'){
    // se (ehTed == 'S'){
    //   formaLanc  = '03';
    //   agrupaMapa = 'TED';
    // }senao{
    formaLanc  = '03'; 
    agrupaMapa = 'DOC';
    //}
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
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro
    // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
  ];
  
  agrupadorAux = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro,
    credor       : idCredor,
    idPagamento  : idPagamento, // TES: individual por liquidações - cada pagamento vira um detalhe A/B próprio, sem agrupar por credor+conta
    numeroContaCredor : pagDespex.contaBancariaCredor.conta.numero,
    digitoContaCredor :  pagDespex.contaBancariaCredor.conta.digito
  ];
  mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
  se(!mapaRegistros[agrupador]){
    se (ehAnulada == 'N'){
      loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor
      contHeaderLote = montaHeaderLote(loteServico, formaLanc);
      listaItensLote = []
      itensLote = [];
      mapaRegistrosLote[agrupadorAux] = [valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
      mapaRegistros[agrupador] = [// criação do mapa principal
        listaLote : contHeaderLote,
        loteServico : loteServico,
        trailerLote : "",
        valorTotalLote: 0.0,
        contadorLote : 0,
        registrosLote : mapaRegistrosLote ,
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
  
  //   Envia dados de detalhe A
  nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
  nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
  contaLinhaLote = contaLinhaLote + 1 
  se (codBarra == ""){
    tipoRegistro = 'DetA';
    conteudoArquivoA = montaDetalheA([
      agrupador           : agrupador,
      agrupadorAux        : agrupadorAux,
      numBanco            : numBanco,
      numeroAgenciaCredor : pagDespex.contaBancariaCredor.conta.agencia.numeroAgencia,
      digitoAgenciaCredor : pagDespex.contaBancariaCredor.conta.agencia.digitoAgencia.maiusculo,
      digitoContaCredor   : pagDespex.contaBancariaCredor.conta.digito.maiusculo,
      numConta            : pagDespex.contaBancariaCredor.conta.numero.expressao(~/[^0-9]/).substituirPor(""),
      credorNome          : retirarCaracteres(pagDespex.documentoPagamento.documento.credor.nome.maiusculo),
      dataEfetivacaoPg    : dataEfetivacaoPg,
      motivoA32           : motivoA32,
      valor               : pDespexValor
    ]);
    tipoRegistro = 'DetB';
    contaLinhaLote = contaLinhaLote + 1
    nroSeq      = nroSeq      + 1
    conteudoArquivoB = montaDetalheB([
      agrupador                : agrupador,
      agrupadorAux             : agrupadorAux,
      tipoCredor               : tipoCredor,
      cnpj                     : cnpj,
      cpf                      : cpf,
      idCredor                 : idCredor,
      dataEfetivacaoPg         : dataEfetivacaoPg,
      aplicarLimpezaUfCepLegado: false
    ]);
  }//se cod barra
  mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
  se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
    mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
  }
  //  Envia dados do registro 'TRAILLER' de lote 5
  mapaRegistros[agrupador] << [// atualizando o mapa já existente como trailler do lote em questão;
    trailerLote : montaTrailerLote(agrupador, true) // TES: despesa extra preenche o campo 5.08 com espaço, não zero - ver observação na função
  ];
  nroSeq = 0;
  //contaLinhaLote = 0;
} // fim do percorrer pagDespex

// TODO : Devolução da Receita

field  = "pacote(id, numero, descricao, data), documentoPagamento(numeroCadastro(numero), valor, documento(credor(tipo,nome, credorFisica(pessoaFisica(cpf), credor(nome)), credorJuridica(pessoaJuridica(cnpj)), id)), codigoBarras, id), id, contaBancariaCredor(conta(banco(numeroBanco), tipo, agencia(numeroAgencia, digitoAgencia), numero, digito))";
filter = "pacote.id in ($pacoteId)"; // TES: pacoteId pode ter mais de um id separado por vírgula
percorrer(dadosDevolucaoReceita.busca(campos:field, criterio: filter )) {  pagDevReceita -> 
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
  pPacoteAtual = pagDevReceita.pacote.id; // TES: cada pacote da lista vira um lote separado no arquivo
  dadosPacoteAtual = mapaDadosPacote[pPacoteAtual]; // TES: dataEfetivacaoPg/motivoA32 são do pacote do documento, não de um pacote global
  dataEfetivacaoPg = dadosPacoteAtual.dataEfetivacaoPg;
  motivoA32        = dadosPacoteAtual.motivoA32;
  idDevReceita = pagDevReceita.id;
  vlDevReceita = pagDevReceita?.documentoPagamento?.valor?:0.00;
  numeroPagamento = pagDevReceita.documentoPagamento.numeroCadastro.numero
  // percorrer(dadosAnlDespex.busca(campos:"documentoPagamentoDespesaExtra.pacote.id, documentoPagamentoDespesaExtra.id", criterio: "documentoPagamentoDespesaExtra.pacote.id in ($pacoteId) and documentoPagamentoDespesaExtra.id = $idDespex")) { anulDespex ->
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
  percorrer (Dados.contabilidade.v1.credores.busca(campos: "id, tipo, credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza(numero,descricao)", criterio: "id = $idCredor")){ credor ->
    numeroNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero;
    descricaoNatureza = credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao; 
  }
  //Identifica o agrupamento que definirá header de lote e detalhes do arquivo
  ehTed = (vlDevReceita >= 5000) ? 'S' : 'N'
  se (numBanco != '001'){
    // se (ehTed == 'S'){
    //   formaLanc  = '03';
    //   agrupaMapa = 'TED';
    // }senao{
    formaLanc  = '03'; 
    agrupaMapa = 'DOC';
    //}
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
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro
    // no futuro aqui terá que ser criado um campo a mais para diferenciar os header's de lotes.
  ];
  
  agrupadorAux = [
    agrupaMapa   : agrupaMapa,
    pacoteId     : pPacoteAtual,
    tipoRegistro : tipoRegistro,
    credor       : idCredor,
    idPagamento  : idPagamento, // TES: individual por liquidações - cada pagamento vira um detalhe A/B próprio, sem agrupar por credor+conta
    numeroContaCredor : pagDevReceita.contaBancariaCredor.conta.numero,
    digitoContaCredor :  pagDevReceita.contaBancariaCredor.conta.digito
  ];
  mapaRegistrosLote = [:]; // crio novamente o mapa zerado para verificação
  se(!mapaRegistros[agrupador]){
    se (ehAnulada == 'N'){
      loteServico = loteServico + 1; //incrementa por lote, todas as linhas do lote recebem mesmo valor
      // TES: bugCepZeroDevolucaoReceita=true preserva o bug conhecido do CEP nesta origem - ver observação na função montaHeaderLote
      contHeaderLote = montaHeaderLote(loteServico, formaLanc, true);
      listaItensLote = []
      itensLote = [];
      mapaRegistrosLote[agrupadorAux] = [valorTotalCredorConta: 0.0,contadorRegistroA: 0 , contadorRegistroB: 0 , contadorRegistroJ : 0 , detalheRegistroA : nulo , detalheRegistroB : nulo , detalheRegistroJ : nulo ] ;
      mapaRegistros[agrupador] = [// criação do mapa principal
        listaLote : contHeaderLote,
        loteServico : loteServico,
        trailerLote : "",
        valorTotalLote: 0.0,
        contadorLote : 0,
        registrosLote : mapaRegistrosLote ,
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
  
  //   Envia dados de detalhe A
  nroSeq      = nroSeq      + 1   //esse sequencial é zerado a cada novo lote
  nroDocEmpre = nroDocEmpre + 1   //esse sequencial nunca é zerado
  contaLinhaLote = contaLinhaLote + 1 
  se (codBarra == ""){
    tipoRegistro = 'DetA';
    conteudoArquivoA = montaDetalheA([
      agrupador           : agrupador,
      agrupadorAux        : agrupadorAux,
      numBanco            : numBanco,
      numeroAgenciaCredor : pagDevReceita.contaBancariaCredor.conta.agencia.numeroAgencia,
      digitoAgenciaCredor : pagDevReceita.contaBancariaCredor.conta.agencia.digitoAgencia.maiusculo,
      digitoContaCredor   : pagDevReceita.contaBancariaCredor.conta.digito.maiusculo,
      numConta            : pagDevReceita.contaBancariaCredor.conta.numero.expressao(~/[^0-9]/).substituirPor(""),
      credorNome          : retirarCaracteres(pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo),
      dataEfetivacaoPg    : dataEfetivacaoPg,
      motivoA32           : motivoA32,
      valor               : vlDevReceita
    ]);
    tipoRegistro = 'DetB';
    contaLinhaLote = contaLinhaLote + 1
    nroSeq      = nroSeq      + 1
    conteudoArquivoB = montaDetalheB([
      agrupador                : agrupador,
      agrupadorAux             : agrupadorAux,
      tipoCredor               : tipoCredor,
      cnpj                     : cnpj,
      cpf                      : cpf,
      idCredor                 : idCredor,
      dataEfetivacaoPg         : dataEfetivacaoPg,
      aplicarLimpezaUfCepLegado: false
    ]);
  }//se cod barra
  mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroA : conteudoArquivoA ] ;
  se(mapaRegistros[agrupador].registrosLote[agrupadorAux].conteudoArquivoB == nulo){
    mapaRegistros[agrupador].registrosLote[agrupadorAux] << [ detalheRegistroB : conteudoArquivoB ] ;
  }
  
  //  Envia dados do registro 'TRAILLER' de lote 5
  mapaRegistros[agrupador] << [// atualizando o mapa já existente como trailler do lote em questão;
    trailerLote : montaTrailerLote(agrupador, true) // TES: devolução de receita também preenche o campo 5.08 com espaço, não zero - ver observação na função
  ];
  nroSeq = 0;
  //contaLinhaLote = 0;
} // fim do percorrer pagDevReceita


contaLinha = 0;
mapaRegistros.each{ agrupadores,linhas -> 
  arquivo.escrever(linhas.listaLote);
  arquivo.novaLinha();
  //imprimir linhas.listaLote;
  contaLinha++
    linhas.registrosLote.each{ grupo,itens -> 
      se(itens.detalheRegistroA != nulo){arquivo.escrever(itens.detalheRegistroA); contaLinha++; arquivo.novaLinha();}// registro A
      se(itens.detalheRegistroB != nulo){arquivo.escrever(itens.detalheRegistroB); contaLinha++; arquivo.novaLinha();}// registro B
      se(itens.detalheRegistroJ != nulo){arquivo.escrever(itens.detalheRegistroJ); contaLinha++; arquivo.novaLinha();}// registro J
      // imprimir itens.detalheRegistroA;
      // imprimir itens.detalheRegistroB;
      // imprimir itens.detalheRegistroJ;
    }
  // imprimir linhas.trailerLote
  arquivo.escrever(linhas.trailerLote)
  contaLinha++;
  arquivo.novaLinha();
}

// Envia dados do registro 'TRAILLER' de arquivo 9

conteudoArquivo9 = '001';//9.01 - Código do Banco 
conteudoArquivo9 += '9999';//9.02 - Lote de serviço - este número deverá ser o mesmo do “HEADER” de Lote. 
conteudoArquivo9 += '9'; //9.03 - Código do Registro = “9”.
conteudoArquivo9 += (Caracteres.repetir(' ', 9)); //9.04 - Uso exclusivo FEBRABAN - preencher com espaços.
conteudoArquivo9 += ((Caracteres.repetir('0', 6 - defineTamanho(loteServico,6)))+loteServico);//9.05 - Quantidade de lotes no arquivo
contaLinha = contaLinha+2;
conteudoArquivo9 += ((Caracteres.repetir('0', 6 - defineTamanho(contaLinha,6)))+contaLinha); //9.06 - Quantidade de registros no arquivo
conteudoArquivo9 += (Caracteres.repetir('0', 6)) //9.07 - Quantidade de contas para conciliação
conteudoArquivo9 += (Caracteres.repetir(' ', 205)) //9.08 - Uso exclusivo FEBRABAN 2 - preencher com espaços.
arquivo.escrever(conteudoArquivo9);   
Resultado.arquivo(arquivo);