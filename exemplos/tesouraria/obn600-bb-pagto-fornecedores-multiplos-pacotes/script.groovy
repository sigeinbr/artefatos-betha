//! criada a variavel para fazer testas dentro das entidades dos clientes
//! quando tiver true ele vai alimentar a fonte de dados que controla o sequencial, quando false não alimenta
def fonteCSV = true 

//Configurar Token de integração conforme novas diretrizar:
//https://studio.ajuda.betha.cloud/extensoes/scripts/novidades/2024/dezembro/
//Nome da variável de ambiente: CHAVE_INTEGRACAO

dadosPagDespExtras = Dados.contabilidade.v1.documentosPagamentos.despesasExtras;
dadosPagEmp        = Dados.contabilidade.v1.documentosPagamentos.empenhos;
dadosEndereco      = Dados.contabilidade.v1.enderecos;
dadosEmpenho       = Dados.contabilidade.v1.empenhos;
dadosContaEntidade = Dados.contabilidade.v1.contasBancariasEntidades;



arquivo = Arquivo.novo('encoding.zip', 'zip')

ansi = Arquivo.novo('ansi.txt', 'txt', [encoding: 'windows-1252', lineSeparator: 'Windows']);

//configuracaoId = parametros.configuracaoId
pacoteId = parametros.pacotesIds.selecionados.valor.join(',')
ehTeste = Variavel.arquivoTesteObn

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

limparTexto = { texto ->
  retornar texto.replaceAll(/[^A-Za-zÀ-ÿ0-9 ,.\-\/]/, "")
}

defineCodBancario = { seq, cod ->
  zeros = "";
  qtdZeros = 11 - (seq + cod).length();
  
  if (qtdZeros > 0) {
    zeros = ("0".multiply(qtdZeros))
  }

  return seq + zeros + cod;
}

nroSeq = 0;
nroSeq += 1;
idContaBancariaEntidade = 0;
contratoObn = "";

database = contextoExecucao.idDatabase
token = Variavel.CHAVE_INTEGRACAO

if(!Variavel.CHAVE_INTEGRACAO){
  suspender "Variável 'CHAVE_INTEGRACAO' não configurada! Acesse as variáveis de ambiente e realize a configuração."
}

percorrer(dadosPagEmp.busca(campos:"contaBancariaEntidade.id, pacote(exercicio(ano), numero)", criterio: "pacote.id in ($pacoteId)" )){ dadosHeader ->
  idContaBancariaEntidade= dadosHeader.contaBancariaEntidade.id;
  exercicio = dadosHeader.pacote.exercicio.ano
  //numeroPacote = dadosHeader.pacote.numero
  percorrer (dadosContaEntidade.busca(campos: "camposAdicionais(padrao(contratoObn600))", criterio: "id = $idContaBancariaEntidade")) { dadosContaHeader ->
    contratoObn = dadosContaHeader.camposAdicionais.padrao.contratoObn600.toString();
  }
}

if(contratoObn == ""){
  percorrer(dadosPagDespExtras.busca(campos:"contaBancariaEntidade.id, pacote(exercicio(ano), numero)", criterio: "pacote.id in ($pacoteId)" )){ dadosHeader ->
    idContaBancariaEntidade= dadosHeader.contaBancariaEntidade.id;
    exercicio = dadosHeader.pacote.exercicio.ano
    //numeroPacote = dadosHeader.pacote.numero
    percorrer (dadosContaEntidade.busca(campos: "camposAdicionais(padrao(contratoObn600))", criterio: "id = $idContaBancariaEntidade")) { dadosContaHeader ->
      contratoObn = dadosContaHeader.camposAdicionais.padrao.contratoObn600.toString();
    }
  }
}

fontePacotesPagamentos = Dados.contabilidade.v1.pacotesPagamentos;
ultimoPacoteEntidade = fontePacotesPagamentos.busca(ordenacao: "numero desc", criterio: "exercicio.ano = $exercicio", campos: "numero", parametros: [limit:1]).collect{it.numero}[0]

imprimir 'Último Pacote Entidades Database: ' + ultimoPacoteEntidade

ultimoSequencial = 0
param = []

fonteSequencialRemessaBancaria = Dados.contabilidade.v1.fonteAdicionalSequencialRemessaBancaria;

dadosSequencialRemessaBancaria = fonteSequencialRemessaBancaria.busca(campos: "database, sequencial, exercicio", parametros:["exercicio":exercicio]).each{ itemSequencialRemessaBancaria ->
  ultimoSequencial = itemSequencialRemessaBancaria.sequencial
}

if(ultimoSequencial == 0){
  dadosSequencialRemessaBancaria = fonteSequencialRemessaBancaria.busca(campos: "database, sequencial, exercicio", parametros:["exercicio":exercicio - 1]).each{ itemSequencialRemessaBancaria ->
    ultimoSequencial = itemSequencialRemessaBancaria.sequencial
  }
}

if(ultimoSequencial == 0){
  
  sequencialNovo = ultimoPacoteEntidade + 1
  
  montaCSVFonte(sequencialNovo, database, exercicio)
  
  imprimir "Não possui dados de sequencial... Gerando novo sequencial a partir do número de maior pacote da entidade!"
  if(fonteCSV){
    alimentaFonteCSV()
  }
  
}else{
  imprimir "Último sequencial encontrado: $ultimoSequencial"
  sequencialNovo = ultimoSequencial.toInteger() + 1
  
  montaCSVFonte(sequencialNovo, database, exercicio)
  if(fonteCSV){
    alimentaFonteCSV()
  }  
  imprimir "Novo sequencial gerado para arquivo OBN: $sequencialNovo"
}

numeroRemessa = sequencialNovo

contHeaderArquivo = "";
contHeaderArquivo += Caracteres.repetir('0',35);
contHeaderArquivo += Datas.hoje().formatar('ddMMyyyy');
contHeaderArquivo += Datas.hoje().formatar('kkmm');

//numeroRemessa = '00002'
se (defineTamanho(numeroRemessa,5)>5){numeroRemessa = Caracteres.esquerda(numeroRemessa,5)};
  contHeaderArquivo += Caracteres.repetir('0',5 - defineTamanho(numeroRemessa,5)) + numeroRemessa;

// contHeaderArquivo += '10E001'; //!@TES-18481
contHeaderArquivo += '10B001';
se (defineTamanho(contratoObn,9)>9){contratoObn = Caracteres.esquerda(contratoObn,9)};
  contHeaderArquivo += Caracteres.repetir('0',9 - defineTamanho(contratoObn,9)) + contratoObn;
contHeaderArquivo += Caracteres.repetir(' ',51);
se (!ehTeste || ehTeste == 0 || retirarCaracteres(ehTeste.maiusculo) == 'N' || retirarCaracteres(ehTeste.maiusculo) == 'NAO'){
  contHeaderArquivo += Caracteres.repetir(' ',5)
}senao{contHeaderArquivo += 'TESTE'};
  
  contHeaderArquivo += Caracteres.repetir(' ',220);
contHeaderArquivo += Caracteres.repetir('0',7-defineTamanho(nroSeq.toString(),7)) + nroSeq ;


//imprimir contHeaderArquivo
ansi.escrever(contHeaderArquivo);
ansi.novaLinha();

camposConfig    = "id, contaBancariaEntidade.conta(digito,agencia.numeroAgencia,agencia.digitoAgencia,banco.numeroBanco), contaBancariaEntidade.id, pacote.numero, pacote.data, documentoPagamento.valor, contaBancariaCredor.conta.banco.numeroBanco, contaBancariaCredor.conta.agencia.numeroAgencia, contaBancariaCredor.conta.agencia.digitoAgencia, contaBancariaCredor.conta(numero,digito), documentoPagamento.documento.credor.nome, documentoPagamento.documento.credor.id, documentoPagamento.documento.credor.tipo, documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf, documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj, contaBancariaEntidade.conta.numero, pacote.camposAdicionais.padrao(finalidadeFundebObn600,motivoA32,finalidade_outros_bancos,finalidades_excepcionais),documentoPagamento.numeroCadastro.numero,documentoPagamento.documento.numero,documentoPagamento.documento.exercicio.ano,documentoPagamento.valorBaixa"
criteriosConfig = "pacote.id in ($pacoteId)";

totalValOB = 0;
totalValOBSemPonto ="";
totalSequencial = nroSeq;
seqEmp = 0;

//Função chamada enviando a fonte de dados para alimentar as informações no arquivo
buscaDadosDocumentos(dadosPagEmp)
buscaDadosDocumentos(dadosPagDespExtras)

//Função para alimentar os dados de Empenhos e Despesas Extras
def buscaDadosDocumentos(fonteDados){
  
  percorrer(fonteDados.busca(campos:camposConfig, criterio: criteriosConfig, ordenacao = "documentoPagamento.documento.numero, documentoPagamento.documento.exercicio.ano asc" )){ dadosEmp ->
    registroTipo = "2";
    agenciaUG = "";
    dvAgenciaUG = ""; 
    codigoUG = "";  
    codigoRelacao = "";
    codigoOrdemBancaria = "";
    dataReferencia = "";
    codigoOperacao = "";
    indicadorPag = "";
    valorOrdem = "";
    bancoCredor = "";
    agenciaCredor = "";
    digAgenciaCredor = "";
    contaCredor = "";
    nomeCredor = "";
    endCredor = "";
    municipioCredor = "";
    codGRU = "";
    cepCredor = "";
    ufCredor = "";
    idMunicipio = "";
    obsOB = "";
    indicadorTipoPag = "";
    tipoFav ="";
    codFav = "";
    prefAgencia = "";
    contaConvenio = "";
    finalidadePag = "";
    codRetorno = "";
    numSeqDetAux ="";
    idContaBancaria = "";
    
    //Variável utilizada para compor o campo "codigoOrdemBancária" de um cliente específico
    numeroEmp = Caracteres.repetir('0',5 - defineTamanho(dadosEmp.documentoPagamento.documento.numero,5)) + dadosEmp.documentoPagamento.documento.numero              
    numeroEmp = dadosEmp.documentoPagamento.documento.exercicio.ano.toString() + numeroEmp.toString()       
    
    agenciaUG = dadosEmp.contaBancariaEntidade.conta.agencia.numeroAgencia;
    dvAgenciaUG = dadosEmp.contaBancariaEntidade.conta.agencia.digitoAgencia;
    bancoUG = dadosEmp.contaBancariaEntidade.conta.banco.numeroBanco; 
    idContaBancaria = dadosEmp.contaBancariaEntidade.id;
    //Percorrer dados bancários da entidade para pegar o campo adicional codigoUgBanco
    percorrer (dadosContaEntidade.busca(campos: "camposAdicionais.padrao.ugObn600", criterio: "id = $idContaBancaria")){ dadosContaBancaria ->
      codigoUG = dadosContaBancaria.camposAdicionais.padrao.ugObn600;
    };
      
    codigoOrdemBancaria = dadosEmp.documentoPagamento.numeroCadastro.numero;//numeroEmp dadosEmp.pacote.numero;
    dataReferencia = dadosEmp.pacote.data.formatar('ddMMyyyy');
    //codigoRelacao = dadosEmp.documentoPagamento.numeroCadastro.numero;
    codigoRelacao = dadosEmp.documentoPagamento.documento.exercicio.ano.toString().substring(2) + dadosEmp.pacote.numero //codigoOrdemBancaria;
    
    empenhoId = dadosEmp.id;
    camposEmpenho = "despesa.natureza.numero"
    criteriosEmpenho = "id = $empenhoId"
    percorrer (dadosEmpenho.busca(campos: camposEmpenho, criterio: criteriosEmpenho)){item->    
      indicadorPag = item.despesa.natureza.numero;
      indicadorPag = Caracteres.esquerda(indicadorPag,2);
    }  
    
    se (indicadorPag == 31){
      indicadorPag = "1"}senao{
      indicadorPag = "0"};
      
      
      valorOrdem = Numeros.arredonda(dadosEmp.documentoPagamento.valorBaixa,2);
    valorOrdemSemPonto = (""+valorOrdem).substituir(".","");
    bancoCredor = dadosEmp.contaBancariaCredor.conta.banco.numeroBanco;
    agenciaCredor = dadosEmp.contaBancariaCredor.conta.agencia.numeroAgencia;
    digAgenciaCredor = dadosEmp.contaBancariaCredor.conta.agencia.digitoAgencia;
    contaCredor = dadosEmp.contaBancariaCredor.conta.numero;
    digitoContaCredor = dadosEmp.contaBancariaCredor.conta.digito;
    nomeCredor = retirarCaracteres(dadosEmp.documentoPagamento.documento.credor.nome.maiusculo);
    nomeCredor = limparTexto(nomeCredor);
    
    idCredor = dadosEmp.documentoPagamento.documento.credor.id;
    // Buscando dados de endereço do credor
    camposConfigCredor    = "credor.id, logradouro.nome, numero, complemento, bairro.nome, municipio(nome,uf,id), cep";
    criteriosConfigCredor = "credor.id = $idCredor";
    logradouro  = "";
    numero = 0;
    complemento  = "";
    bairro  = "";
    cidade  = "";
    uf  = "";
    cep = "";
    percorrer(dadosEndereco.busca(campos:camposConfigCredor, criterio: criteriosConfigCredor )) { dadosEnd ->
      endCredor = retirarCaracteres(dadosEnd.logradouro.nome.maiusculo);
      endCredor = limparTexto(endCredor);
      municipioCredor = retirarCaracteres(dadosEnd.municipio.nome.maiusculo);
      municipioCredor = limparTexto(municipioCredor);
      cepCredor = dadosEnd.cep;
      ufCredor = dadosEnd.municipio.uf.maiusculo;
      idMunicipio = dadosEnd.municipio.id;
      se (!ufCredor || ufCredor == ""){
        fonteMunicipios = Dados.contabilidade.v1.enderecos.municipios;
        dadosMunicipios = fonteMunicipios.busca(campos: "uf", criterio: "id = $idMunicipio")
        percorrer (dadosMunicipios) { itemMunicipios ->
          ufCredor = itemMunicipios.uf;
        }
      }
    }
    
    codGRU = "";
    obsOB = "";
    indicadorTipoPag = "0";
    
    tipoFav = dadosEmp.documentoPagamento.documento.credor.tipo;
    se (tipoFav == 'FISICA'){
      tipoFav = '2';
      codFav = dadosEmp.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf + "   " 
    }senao{
      se (tipoFav =='JURIDICA'){
        tipoFav ='1'
        codFav = dadosEmp.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
      }senao{
        tipoFav = '5';
        codFav = dadosEmp.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
      }
    }
    
    agenciaEnt = dadosEmp.contaBancariaEntidade.conta.agencia.numeroAgencia;
    prefAgencia = dadosEmp.contaBancariaEntidade.conta.agencia.digitoAgencia;
    digitoContaConv = dadosEmp.contaBancariaEntidade.conta.digito;
    contaConvenio = dadosEmp.contaBancariaEntidade.conta.numero;

    //* @TES-19246: Altrerada geração do campo A.32, conforme novas regras definidas
    finalidadePag = (dadosEmp?.pacote?.camposAdicionais?.padrao?.motivoA32?.valor?: dadosEmp?.pacote?.camposAdicionais?.padrao?.finalidade_outros_bancos?.valor?: dadosEmp?.pacote?.camposAdicionais?.padrao?.finalidades_excepcionais?.valor?: "").toString();

    codRetorno = "00";
    nroSeq += 1;
    numSeqDetAux = ""+nroSeq
    
    se (bancoCredor != bancoUG) {
      codigoOperacao = 31;
    }senao{ 
      se (bancoCredor == bancoUG){
        codigoOperacao = 32;
      }senao{codigoOperacao = 38}
    }
    
    
    
    //Informações necessárias para preenchimento do Trailer do arquivo.
    //* @TES-20922: Campo 321-337 do Trailer só soma OBs cujo registro de detalhamento é tipo 3, 4 ou 5 (Obs. (2) do Manual OBN600). Para registroTipo 2 o campo deve ficar zerado.
    //* @TES-20952: Comentada condição do registroTipo, pois passou a apresentar erro de importação no aplicativo do BB, diferente do que ocorre no validador do proprio BB.
    //se (registroTipo == '3' || registroTipo == '4' || registroTipo == '5') {
      totalValOB = totalValOB + valorOrdem;
    //}
    totalSequencial = totalSequencial + nroSeq;
    
    conteudoTipo2 = "";
    conteudoTipo2 += registroTipo;
    //Digito verificador da agência bancaria da UG/Gestão emitente 002 006 [5]
    se (defineTamanho(agenciaUG,4)>4){agenciaUG = Caracteres.esquerda(agenciaUG,4)};
      conteudoTipo2 += Caracteres.repetir('0',4 - defineTamanho(agenciaUG,4)) + agenciaUG;
    se (defineTamanho(dvAgenciaUG,1)>1){dvAgenciaUG = Caracteres.esquerda(dvAgenciaUG,1)};
      conteudoTipo2 += Caracteres.repetir('0',1 - defineTamanho(dvAgenciaUG,1)) + dvAgenciaUG;
    //Código da UG/Gestão  emitente da OB 007 017 [11]
    se (!codigoUG){codigoUG = '00000000000'}
    se (defineTamanho(codigoUG,11)>11){codigoUG = Caracteres.esquerda(codigoUG,11)};
      conteudoTipo2 += Caracteres.repetir('0',11- defineTamanho(codigoUG,11)) + codigoUG;
    //Código da relação (RE) na qual consta a OB 018 028 [11]
    se (defineTamanho(codigoRelacao,11,)>11){codigoRelacao = "RE"+ Caracteres.esquerda(codigoRelacao,9)};
      conteudoTipo2 += "RE"+ Caracteres.repetir('0',9 - defineTamanho(codigoRelacao,9)) +codigoRelacao;
    //Código da Ordem Bancaria
    seqEmp = Caracteres.repetir('0',2 - defineTamanho(nroSeq.toString(),2)) + nroSeq.toString() 
      conteudoTipo2 += defineCodBancario(seqEmp,codigoOrdemBancaria) 
    //Data Referência 040 047 [8]
    conteudoTipo2 += dataReferencia; 
    //Espaços em branco 048 051 [4]
    conteudoTipo2 += Caracteres.repetir(' ',4);
    
    //Código operação 052 053 [2]
    conteudoTipo2 += ""+codigoOperacao; 
    //Indicador de pagamento e pessoal 054 054 [1]
    conteudoTipo2 += ""+indicadorPag; 
    //Preenchimento com zeros 055 063 [9]
    conteudoTipo2 += Caracteres.repetir('0',9);
    se (defineTamanho(valorOrdemSemPonto,17)>17){valorOrdemSemPonto = Caracteres.esquerda(valorOrdem,17)};
      conteudoTipo2 += (Caracteres.repetir('0',17 - defineTamanho(valorOrdemSemPonto,17)) + valorOrdemSemPonto);
    //Código do banco favorecido 081 083 [3]
    se (defineTamanho(bancoCredor,3)>3){bancoCredor = Caracteres.esquerda(bancoCredor,3)};
      conteudoTipo2 += Caracteres.repetir('0',3 - defineTamanho(bancoCredor,3)) + bancoCredor;
    //Agência bancaria do favorecido 084 087 [4]
    se (defineTamanho(agenciaCredor,4)>4){agenciaCredor = Caracteres.esquerda(agenciaCredor,4)};
      conteudoTipo2 += Caracteres.repetir('0',4 - defineTamanho(agenciaCredor,4)) + agenciaCredor;
    //Dígito verificador da agência bancaria favorecido 088 088 [1]
    se (!digAgenciaCredor){digAgenciaCredor = '0'};
      conteudoTipo2 += digAgenciaCredor; 
    //Conta do favorecido 089 098 [10]
    se (defineTamanho(contaCredor,9)>9){contaCredor = Caracteres.esquerda(contaCredor,9)};
      conteudoTipo2 += Caracteres.repetir('0',9 - defineTamanho(contaCredor,9)) + contaCredor;
    se (defineTamanho(digitoContaCredor,1)>1){digitoContaCredor = Caracteres.esquerda(digitoContaCredor,1)};
      conteudoTipo2 += Caracteres.repetir('0',1 - defineTamanho(digitoContaCredor,1)) + digitoContaCredor;
    //Nome Favorecido 099 143 [45] 
    se (defineTamanho(nomeCredor,45) > 45){nomeCredor = Caracteres.esquerda(nomeCredor, 45)}
    conteudoTipo2 += (nomeCredor + (Caracteres.repetir(' ', 45 - defineTamanho(nomeCredor,45))));
    //Endereço do favorecido 144 208 [65]
    se (defineTamanho(endCredor,65) > 65){endCredor = Caracteres.esquerda(endCredor,65)};
      conteudoTipo2 += endCredor + Caracteres.repetir(' ',65 - defineTamanho(endCredor,65));
    //Município do favorecido 209 236 [28]
    se (defineTamanho(municipioCredor,28)>28){municipioCredor = Caracteres.esquerda(municipioCredor,28)};
      conteudoTipo2 += municipioCredor + Caracteres.repetir(' ',28 - defineTamanho(municipioCredor,28));
    //Código GRU 237 253 [17]
    se (defineTamanho(codGRU,17)>17){codGru = Caracteres.esquerda(codGRU,17)};
      conteudoTipo2 += Caracteres.repetir(' ', 17 - defineTamanho(codGRU,17)) + codGRU;
    //CEP do favorecido 254 261 [8]                                  
    se (defineTamanho(cepCredor,8)>8){cepCredor = Caracteres.esquerda(cepCredor,8)};
      conteudoTipo2 += Caracteres.repetir('0',8 - defineTamanho(cepCredor,8)) + cepCredor;
    //UF do favorecido 262 263 [2]
    se (!ufCredor){ufCredor = Caracteres.repetir(' ',2)};
      conteudoTipo2 += ufCredor;
    //Observação da OB 264 303 [40]    
    se (defineTamanho(obsOB,40)>40){obsOB = Caracteres.esquerda(obsOB,40)};                                     
      conteudoTipo2 += obsOB + Caracteres.repetir(' ',40 - defineTamanho(obsOB,40));
    //Indicador do tipo de pagamento 304 304 [1]
    conteudoTipo2 += indicadorTipoPag;
    //Tipo favorecido 305 305 [1]
    conteudoTipo2 += tipoFav;
    //CPF/CNPF do favorecido 306 319 [14] 
    conteudoTipo2 += codFav + Caracteres.repetir(' ',14 - defineTamanho(codFav,14));
    //Prefixo da agencia/DV para débito/ EXCLUSIVO PARA OB DE CONVENIOS/ 320 324 [5]
    se (defineTamanho(agenciaEnt,4)>4){agenciaEnt = Caracteres.esquerda(agenciaEnt,4)};
      conteudoTipo2 += Caracteres.repetir('0',4 - defineTamanho(agenciaEnt,4)) + agenciaEnt;
    se (defineTamanho(prefAgencia,1)>1){prefAgencia = Caracteres.esquerda(prefAgencia,1)};
      conteudoTipo2 += Caracteres.repetir('0',1 - defineTamanho(prefAgencia,1)) + prefAgencia;
    //Número conta/DV do convènio/ EXCLUSIVO PARA OB DE CONVENIOS 325 334 [10]
    se (defineTamanho(contaConvenio,9)>9){contaConvenio = Caracteres.esquerda(contaConvenio,9)};
      conteudoTipo2 += Caracteres.repetir('0',9 - defineTamanho(contaConvenio,9)) + contaConvenio;
    se (defineTamanho(digitoContaConv,1)>1){digitoContaConv = Caracteres.esquerda(digitoContaConv,1)};
      conteudoTipo2 += Caracteres.repetir('0',1 - defineTamanho(digitoContaConv,1)) + digitoContaConv;
    //Finalidade do pagamento - Fundef 335 337 [3]
    
    se (!finalidadePag){ finalidadePag = '000'}
    se (defineTamanho(finalidadePag,3)>3){finalidadePag = Caracteres.esquerda(finalidadePag,3)};
      conteudoTipo2 += Caracteres.repetir('0',3 - defineTamanho(finalidadePag,3)) + finalidadePag; 
    //Espaços em branco 338 341 [4]
    conteudoTipo2 += Caracteres.repetir(' ',4);
    //Código de retorno da operação 342 343 [2]
    se (defineTamanho(codRetorno,2)>2){codRetorno = Caracteres.esquerda(codRetorno,2)};
      conteudoTipo2 += Caracteres.repetir('0', 2 - defineTamanho(codRetorno,2)) + codRetorno;
    //Número sequencial no arquivo, consecutivo 344 350 [7]
    se (defineTamanho(numSeqDetAux,7)>7){numSeqDetAux = Caracteres.esquerda(numSeqDetAux,7)};
      conteudoTipo2 += Caracteres.repetir("0",7 - defineTamanho(numSeqDetAux,7)) + numSeqDetAux;
    
    imprimir 'Conteúdo Arquivo Remessa: ' + conteudoTipo2
    ansi.escrever(conteudoTipo2);
    ansi.novaLinha();
  }
}

totalValOBSemPonto = (""+totalValOB).substituir(".","");

contTrailerArquivo = "";
contTrailerArquivo += Caracteres.repetir("9",35);
contTrailerArquivo += Caracteres.repetir(" ",285);
se (defineTamanho(totalValOBSemPonto,17)>17){totalValOBSemPonto = Caracteres.esquerda(totalValOBSemPonto,17)};
  contTrailerArquivo += Caracteres.repetir("0",17 - defineTamanho(totalValOBSemPonto,17)) + totalValOBSemPonto;
se (defineTamanho(totalSequencial,13)>13){totalValOB = Caracteres.esquerda(totalSequencial,13)};
  contTrailerArquivo += Caracteres.repetir("0",13 - defineTamanho(totalSequencial,13)) + totalSequencial;

ansi.escrever(contTrailerArquivo);
ansi.novaLinha();

def alimentaFonteCSV(){
  parametro = "{ \"exercicio\" : $param.exercicio }"
  url = "https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/fonteAdicionalSequencialRemessaBancaria/dados" // url da fonte de dados 
  
  // criando o serviço rest client
  servico = Http.servico(url)
  .chaveIntegracao(param.token)
  //.cabecalho('Authorization',param.token)
  // criação do formulario multi part para envio
  formulario = servico.criarFormularioMultipart()
  .parametro("dados", param.arquivo, Http.TEXTO) // Arquivo CSV gerado anteriormente
  .parametro("parametros", parametro, Http.JSON) // JSON gerado na mesma Closure
  // enviando os dados
  resposta  = formulario.POST()
  
  imprimir 'Resposta POST: ' + resposta
}

def montaCSVFonte(sequencialNovo, database, exercicio){
  
  imprimir 'Token: ' + token
  imprimir 'Database: ' + database
  imprimir 'Exercício: ' + exercicio
  imprimir 'Sequencial: ' + sequencialNovo
  
  csv = Arquivo.novo('sequencialRemessaBancaria','csv'); //Criando arquivo CSV
  csv.escrever("sequencial,database,exercicio"); //Escrevendo cabeçalho CSV
  csv.novaLinha()
  
  conteudo = ""
  conteudo = conteudo.concat("${sequencialNovo}").concat(",")
  conteudo = conteudo.concat("${database}").concat(",")
  conteudo = conteudo.concat("${exercicio}")
  
  imprimir 'conteudo: ' + conteudo
  
  csv.escrever(conteudo) //Escrevendo conteúdo CSV
  
  param = [
    token: token,
    exercicio: exercicio,
    arquivo: csv, 
  ]
}


arquivo.adicionar(ansi)

Resultado.arquivo(arquivo);