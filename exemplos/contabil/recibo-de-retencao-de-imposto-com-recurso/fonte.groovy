// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// array de assinturas
listaAssinaturas = [];
// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
  listaAssinaturas = []
  // verifica se temos assintura no parâmetro
  if (codigoAssinatura != null){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
  }else{
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
  }
  //  imprimir "criteriosAssinantes : " + criteriosAssinantes
  // acessa fonte de assintura
  camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
  ordenacaoAssinantes = "assinante.ordem asc";
  assinantes = Dados.contabilidade
  .v1
  .assinatura
  .busca(criterio: criteriosAssinantes,
         campos: camposAssinantes,
         ordenacao: ordenacaoAssinantes);
  
  for(a in assinantes) {
    listaAssinaturas << [
      nome: a.assinante.nome,
      cpf: a.assinante.cpfFormatado,
      funcao: a.assinante.funcao,
      complemento: a.assinante.complemento
    ];
  }
  imprimir "listaAssinaturas 1 : " + listaAssinaturas
  return listaAssinaturas
}

// criando esquema
esquema = [
  entidadeNome 	     	   : Esquema.caracter,  
  entidadeCnpj 			   : Esquema.caracter,  
  liquidacaoData 		   : Esquema.caracter,
  liquidacaoValor 		   : Esquema.numero,
  liquidacaoNumero 		   : Esquema.caracter,
  idCredor    			   : Esquema.caracter,
  nomeCredor 			   : Esquema.caracter,
  cpfCnpjCredor			   : Esquema.caracter,
  tipoCredor 			   : Esquema.caracter,  
  valorRetencao 		   : Esquema.numero,
  especificacaoEmp		   : Esquema.caracter,
  inscricaoMunicipalCredor : Esquema.caracter,
  descricaoRetencao 	   : Esquema.caracter,
  exercicioAno  		   : Esquema.inteiro,
  descRecurso 		 	   : Esquema.caracter,
  numRecurso			   : Esquema.caracter,
  listaComprovantes 	   : Esquema.lista(
    Esquema.objeto([
      comprovante : Esquema.caracter
    ])),   
  mes : Esquema.caracter,
  aliquota : Esquema.numero,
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

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
entidade  = parametros.entidade.selecionado?.valor?:nulo; 
marcador  = parametros.marcador.selecionados.valor?:nulo;
retencao  = parametros.retencao.valor?:nulo; 
numeroOrdem = parametros.numeroOrdem.selecionados.valor;
//imprimir "Marcador: " + marcador

se(numeroOrdem){
  numeroOrdem = utilitarios.numeracaoDocumentosLotesLiquidacao(numeroOrdem);
}
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
imprimir "codigoAssinatura : $codigoAssinatura"

listaAssinaturas = geraAssinatura(codigoAssinatura)  // chama função que gera a assintura dos relatórios
imprimir "Assinaturas : " + listaAssinaturas

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);


entidadeNome = "";  
entidadeCnpj = "";
liquidacaoValor = 0;
liquidacaoNumero = "";
idCredor = "";
nomeCredor = "";
cpfCnpjCredor = "";
tipoCredor = ""; 
valorRetencao  = 0;
especificacaoEmp = "";
inscricaoMunicipalCredor = "";
descricaoRetencao = "";
exercicioAno = 0;
comprovante = "";
mes = "";
aliquota = 0;
descRecurso = "";	   
numRecurso = ""; 
liquidacaoData = nulo;
listaComprovantes = [];

/* CRIANDO A CHAMADA DE RETENCOES DE LIQUIDACOES */
fonteRetencao = Dados.contabilidade.v1.retencoes.liquidacoes  
camposRetencao = "id, liquidacao(id,data,valor), liquidacao.entidade(nome,cnpj,uf), liquidacao.exercicio.ano, ";
camposRetencao += "retencaoVinculo(id,valor), liquidacao.numeroCadastro.numero, liquidacao.empenho(especificacao,identificador), ";  
camposRetencao += "retencaoVinculo.retencaoExercicio.retencao.descricao, liquidacao.empenho.credor(id, nome, inscricaoMunicipal, tipo), ";
camposRetencao += "liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj,"
camposRetencao += "liquidacao.empenho.divida.credor(id,nome,tipo),liquidacao.empenho.despesa.marcadores, liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj, liquidacao.empenho.diaria.credor(id,tipo, nome), liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj, liquidacao.empenho.precatorio.credor(id,nome,tipo), liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj, ";
camposRetencao += "liquidacao.empenho.recursoVinculo.recurso.descricao,liquidacao.empenho.recursoVinculo.recurso.numero,liquidacao.empenho.marcadores"

criterioRetencao = "liquidacao.entidade.id = $entidade"
criterioRetencao += " and liquidacao.exercicio.ano = $exercicio"

se(retencao){
  criterioRetencao += " and retencaoVinculo.retencaoExercicio.retencao.id in ($retencao)"
}

if (numeroOrdem){
  criterioRetencao += " and $numeroOrdem";
}

// pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
percorrer(fonteRetencao.busca(campos: camposRetencao, criterio: criterioRetencao)){retencao -> 
  se(marcador){
    imprimir "dentro marcaedor"
    percorrer(marcador){ itemMarcador ->
      imprimir itemMarcador + " - " + retencao.liquidacao.empenho.marcadores
      se(itemMarcador == retencao.liquidacao.empenho.marcadores){
        entidadeNome = retencao.liquidacao.entidade.nome;
        entidadeCnpj = retencao.liquidacao.entidade.cnpj;
        entidadeCnpj = utilitarios.formatacoesUtilitarias("CNPJ",entidadeCnpj);
        idLiquidacao = retencao.liquidacao.id;
        liquidacaoData = retencao.liquidacao.data;
        mesAux = liquidacaoData.format("MM");
        liquidacaoData = liquidacaoData.formatar('dd/MM/yyyy');
        liquidacaoValor = retencao.liquidacao.valor;
        liquidacaoNumero = retencao.liquidacao.numeroCadastro.numero;
        valorRetencao = retencao.retencaoVinculo.valor;
        especificacaoEmp = retencao.liquidacao.empenho.especificacao;
        inscricaoMunicipalCredor = retencao.liquidacao.empenho.credor.inscricaoMunicipal;
        descricaoRetencao = retencao.retencaoVinculo.retencaoExercicio.retencao.descricao;
        exercicioAno = retencao.liquidacao.exercicio.ano;
        descRecurso   = retencao.liquidacao.empenho.recursoVinculo.recurso.descricao
        numRecurso   = retencao.liquidacao.empenho.recursoVinculo.recurso.numero
        imprimir "Marcadores: " + retencao.liquidacao.empenho.marcadores
        imprimir "Recurso descrição: " + retencao.liquidacao.empenho.recursoVinculo.recurso.descricao
        imprimir "Recurso numero: " + retencao.liquidacao.empenho.recursoVinculo.recurso.numero
        
        se(retencao.liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
          idCredor   = retencao.liquidacao.empenho.credor.id;
          nomeCredor = retencao.liquidacao.empenho.credor.nome;
          se(retencao.liquidacao.empenho.credor.tipo == "FISICA"){ 
            cpfCnpjCredor = retencao.liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; 
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
            tipoCredor = "CPF";
          }senao{ 
            cpfCnpjCredor = retencao.liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj; 
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
            tipoCredor = "CNPJ";
          }
        }senao{
          se(retencao.liquidacao.empenho.identificador in ["DIARIA"]){
            idCredor   = retencao.liquidacao.empenho.diaria.credor.id;
            nomeCredor = retencao.liquidacao.empenho.diaria.credor.nome;
            se(retencao.liquidacao.empenho.diaria.credor.tipo == "FISICA"){ 
              cpfCnpjCredor = retencao.liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; 
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
              tipoCredor = "CPF";
            }senao{ 
              cpfCnpjCredor = retencao.liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; 
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
              tipoCredor = "CNPJ";
            }   
          }senao{
            se(retencao.liquidacao.empenho.identificador in ["PRECATORIO"]){
              idCredor   = retencao.liquidacao.empenho.precatorio.credor.id;
              nomeCredor = retencao.liquidacao.empenho.precatorio.credor.nome;
              se(retencao.liquidacao.empenho.precatorio.credor.tipo == "FISICA"){ 
                cpfCnpjCredor = retencao.liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; 
                cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
                tipoCredor = "CPF";
              }senao{ 
                cpfCnpjCredor = retencao.liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; 
                cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                tipoCredor = "CNPJ";
              }   
            }senao{
              se(retencao.liquidacao.empenho.identificador in ["DIVIDA"]){
                idCredor   = retencao.liquidacao.empenho.divida.credor.id;
                nomeCredor = retencao.liquidacao.empenho.divida.credor.nome;
                se(retencao.liquidacao.empenho.divida.credor.tipo == "FISICA"){
                  cpfCnpjCredor = retencao.liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf; 
                  cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
                  tipoCredor = "CPF";
                }senao{ 
                  cpfCnpjCredor = retencao.liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; 
                  cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                  tipoCredor = "CNPJ";
                }          
              }
            }
          }
        }
        
        se (mesAux == "01"){mes = "Janeiro"}
        se (mesAux == "02"){mes = "Fevereiro"}
        se (mesAux == "03"){mes = "Março"}
        se (mesAux == "04"){mes = "Abril"}
        se (mesAux == "05"){mes = "Maio"}
        se (mesAux == "06"){mes = "Junho"}
        se (mesAux == "07"){mes = "Julho"}
        se (mesAux == "08"){mes = "Agosto"}
        se (mesAux == "09"){mes = "Setembro"}
        se (mesAux == "10"){mes = "Outubro"}
        se (mesAux == "11"){mes = "Novembro"}
        se (mesAux == "12"){mes = "Dezembro"}
        
     
        percorrer(Dados.contabilidade.v1.comprovantesLiquidacoes.busca(campos: "comprovanteVinculo.comprovante.numero,liquidacao.id", criterio: "liquidacao.id = $idLiquidacao")){comprovantes ->
          listaComprovantes << [comprovante: comprovantes.comprovanteVinculo.comprovante.numero]
        }
      }
    } 
  }senao{
    imprimir "dentro else"
    entidadeNome = retencao.liquidacao.entidade.nome;
    entidadeCnpj = retencao.liquidacao.entidade.cnpj;
    entidadeCnpj = utilitarios.formatacoesUtilitarias("CNPJ",entidadeCnpj);
    idLiquidacao = retencao.liquidacao.id;
    liquidacaoData = retencao.liquidacao.data;
    mesAux = liquidacaoData.format("MM");
    liquidacaoData = liquidacaoData.formatar('dd/MM/yyyy');
    liquidacaoValor = retencao.liquidacao.valor;
    liquidacaoNumero = retencao.liquidacao.numeroCadastro.numero;
    valorRetencao = retencao.retencaoVinculo.valor;
    especificacaoEmp = retencao.liquidacao.empenho.especificacao;
    inscricaoMunicipalCredor = retencao.liquidacao.empenho.credor.inscricaoMunicipal;
    descricaoRetencao = retencao.retencaoVinculo.retencaoExercicio.retencao.descricao;
    exercicioAno = retencao.liquidacao.exercicio.ano;
    descRecurso   = retencao.liquidacao.empenho.recursoVinculo.recurso.descricao
    numRecurso   = retencao.liquidacao.empenho.recursoVinculo.recurso.numero
    imprimir "Marcadores: " + retencao.liquidacao.empenho.marcadores
    imprimir "Recurso descrição: " + retencao.liquidacao.empenho.recursoVinculo.recurso.descricao
    imprimir "Recurso numero: " + retencao.liquidacao.empenho.recursoVinculo.recurso.numero
    
    se(retencao.liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
      idCredor   = retencao.liquidacao.empenho.credor.id;
      nomeCredor = retencao.liquidacao.empenho.credor.nome;
      se(retencao.liquidacao.empenho.credor.tipo == "FISICA"){ 
        cpfCnpjCredor = retencao.liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; 
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
        tipoCredor = "CPF";
      }senao{ 
        cpfCnpjCredor = retencao.liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj; 
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
        tipoCredor = "CNPJ";
      }
    }senao{
      se(retencao.liquidacao.empenho.identificador in ["DIARIA"]){
        idCredor   = retencao.liquidacao.empenho.diaria.credor.id;
        nomeCredor = retencao.liquidacao.empenho.diaria.credor.nome;
        se(retencao.liquidacao.empenho.diaria.credor.tipo == "FISICA"){ 
          cpfCnpjCredor = retencao.liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; 
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
          tipoCredor = "CPF";
        }senao{ 
          cpfCnpjCredor = retencao.liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; 
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
          tipoCredor = "CNPJ";
        }   
      }senao{
        se(retencao.liquidacao.empenho.identificador in ["PRECATORIO"]){
          idCredor   = retencao.liquidacao.empenho.precatorio.credor.id;
          nomeCredor = retencao.liquidacao.empenho.precatorio.credor.nome;
          se(retencao.liquidacao.empenho.precatorio.credor.tipo == "FISICA"){ 
            cpfCnpjCredor = retencao.liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; 
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
            tipoCredor = "CPF";
          }senao{ 
            cpfCnpjCredor = retencao.liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; 
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
            tipoCredor = "CNPJ";
          }   
        }senao{
          se(retencao.liquidacao.empenho.identificador in ["DIVIDA"]){
            idCredor   = retencao.liquidacao.empenho.divida.credor.id;
            nomeCredor = retencao.liquidacao.empenho.divida.credor.nome;
            se(retencao.liquidacao.empenho.divida.credor.tipo == "FISICA"){
              cpfCnpjCredor = retencao.liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf; 
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
              tipoCredor = "CPF";
            }senao{ 
              cpfCnpjCredor = retencao.liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; 
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
              tipoCredor = "CNPJ";
            }          
          }
        }
      }
    }
    
    se (mesAux == "01"){mes = "Janeiro"}
    se (mesAux == "02"){mes = "Fevereiro"}
    se (mesAux == "03"){mes = "Março"}
    se (mesAux == "04"){mes = "Abril"}
    se (mesAux == "05"){mes = "Maio"}
    se (mesAux == "06"){mes = "Junho"}
    se (mesAux == "07"){mes = "Julho"}
    se (mesAux == "08"){mes = "Agosto"}
    se (mesAux == "09"){mes = "Setembro"}
    se (mesAux == "10"){mes = "Outubro"}
    se (mesAux == "11"){mes = "Novembro"}
    se (mesAux == "12"){mes = "Dezembro"}
    
    percorrer(Dados.contabilidade.v1.comprovantesLiquidacoes.busca(campos: "comprovanteVinculo.comprovante.numero,liquidacao.id", criterio: "liquidacao.id = $idLiquidacao")){comprovantes ->
      listaComprovantes << [comprovante: comprovantes.comprovanteVinculo.comprovante.numero]
    }
  }
   aliquota = (valorRetencao / liquidacaoValor);
   fonte.inserirLinha([
    entidadeNome 			 : entidadeNome,  
    entidadeCnpj 			 : entidadeCnpj,  
    liquidacaoData 		 	 : liquidacaoData,
    liquidacaoValor 		 : liquidacaoValor,
    liquidacaoNumero		 : liquidacaoNumero,
    valorRetencao 			 : valorRetencao,
    especificacaoEmp 		 : especificacaoEmp,
    inscricaoMunicipalCredor : inscricaoMunicipalCredor,
    descricaoRetencao 	 	 : descricaoRetencao,
    exercicioAno 			 : exercicioAno,
    nomeCredor 				 : nomeCredor,
    cpfCnpjCredor 		  	 : cpfCnpjCredor,
    tipoCredor				 : tipoCredor,
    listaComprovantes		 : listaComprovantes,
    mes						 : mes,
    aliquota				 : aliquota,
    descRecurso 			 : descRecurso,	   
	numRecurso 				 : numRecurso,
    listaAssinaturas		 : listaAssinaturas
  ]); 
}

// retornar fonte de dados
retornar fonte