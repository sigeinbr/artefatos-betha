//Este script deve ter por obrigação o parâmetro idExecucaoFiscal -> Caracter

imprimir '- Mapeando Fontes de Dados'; 

//Informações de Configuração da Integração com TJ
fonteConfigExecucoesFiscais = Dados.procuradoria.v1.configExecucoesFiscais;

//Informações do Cadastro do Processo
fonteExecucoesFiscais = Dados.procuradoria.v1.execucoesFiscais; //(id,idPeticao,anoPeticao,idTribunal,idComarca,idVara,idExecutado,idAdvogado,idExequente,idProcurador,idArea,idAssunto,idClasse,valorCausa)//
fonteExecucoesFiscaisMov = Dados.procuradoria.v1.execucoesFiscaisMov;
fonteCompetencias = Dados.procuradoria.v1.competencias; //(codigo)
fonteComarcas = Dados.procuradoria.v1.comarcas; //(codigo)
fonteAreasAssuntos = Dados.procuradoria.v1.areasAssuntos; //(codigo)
fonteClasses = Dados.procuradoria.v1.classes; //(codigo)

//Informações das Pessoas do Processo(Executado)
fontePessoas = Dados.procuradoria.v1.pessoas; //(TipoPessoa, Cpf ou CNPJ,Nome)
fontePessoasEnderecos = Dados.procuradoria.v1.pessoasEnderecos; //(idBairro,CEP,Complemento,idLogradouro,idMunicipio,numero)
fonteBairros = Dados.procuradoria.v1.bairros; //(nome)
fonteLogradouros = Dados.procuradoria.v1.logradouros; //(nome)
fonteMunicipios = Dados.procuradoria.v1.municipios; //(nome, uf)
fonteEstados = Dados.procuradoria.v1.estados; //(idPaises)
fontePais = Dados.procuradoria.v1.paises; //sigla

//Informações das Dividas que Compoem a Execução
fonteExecucoesFiscaisDividas = Dados.procuradoria.v1.execucoesFiscaisDividas; //(idDivida)
//Informações da CDA e Petições
fonteDocumentosDividaScript = Dados.procuradoria.v1.documentosDividaScript; //(dtEmissao,idDocumento,tipoDocumento,valorTributo,valorCorrecao,ValorJuro,valorMulta,dividaInscricao,dividaDtInsc)
documento = Dados.procuradoria.v1.documentosDividaScript;
fonteTipoAnexo = Dados.procuradoria.v1.tiposDocumentoDigital;
fonteExecucoesFiscaisAnexos = Dados.procuradoria.v1.execucoesFiscaisAnexos;

//Informações da Dívida (cadastro)
fonteDividas = Dados.procuradoria.v1.dividas;

imprimir '- Iniciando parâmetros e variáveis'

//Recebe o id das execuções fiscais
idExecucao = parametros.idExecucaoFiscal;

//Variaveis
protocoloEproc = '';
xml = '';
idProcuradorConfig = 0;

/*********************** Busca os códigos padrões das Movimentações ***********************/
/********************************** das Execuções Fiscais *********************************/
imprimir '- Buscando tipo de movimentação padrão'
fonteTiposMovimentacoes = Dados.procuradoria.v1.tiposMovimentacoes;

codMovSucesso = 0;
codMovInconsistencia = 0;

//Busca código da movimentação Ajuizamento Realizado com Sucesso
contador = 0;
criterioMovSucesso = Criterio.onde('padrao').igual('SIM')
.e('descricao').igual('Ajuizamento Realizado com Sucesso');
movimentacaoSucesso = fonteTiposMovimentacoes.buscar(criterio: criterioMovSucesso, ordenacao: "id");
percorrer (movimentacaoSucesso) { tipoMovimentacao ->
  se (contador > 0) {
    parar();
  }  
  codMovSucesso = tipoMovimentacao.id;  
  contador++;
}

//Busca código da movimentação Ajuizamento Não Realizado - Inconsistência
contador = 0;
criterioMovInconsistencia = Criterio.onde('padrao').igual('SIM')
.e('descricao').igual('Ajuizamento Não Realizado - Inconsistência');
movimentacaoInconsistencia = fonteTiposMovimentacoes.buscar(criterio: criterioMovInconsistencia, ordenacao: "id");
percorrer (movimentacaoInconsistencia) { tipoMovimentacao ->
  se (contador > 0) {
    parar();
  }
  codMovInconsistencia = tipoMovimentacao.id;
  contador++;
}

/*********************** Busca as Configurações de Integração com o TJ ***********************/
/*********************** Busca a URL, Usuário e Senha ***********************/

//Busca configuração da execução fiscal
criterioConfig = Criterio.onde('url').naoEhNulo()
.e('usuario').naoEhNulo()
.e('senha').naoEhNulo();

dadosConfigExecucoesFiscais = fonteConfigExecucoesFiscais.buscar(criterio: criterioConfig);

se (dadosConfigExecucoesFiscais != nulo && dadosConfigExecucoesFiscais != ''){
  percorrer (dadosConfigExecucoesFiscais) { configExecucaoFiscal ->
    urlIntegracao = configExecucaoFiscal.url;
    usuarioIntegracao = configExecucaoFiscal.usuario;
    senhaIntegracao = configExecucaoFiscal.senha;
    imprimir usuarioIntegracao;
    imprimir senhaIntegracao
    
  }
} senao {
  suspender "As informações para integração com o Tribunal de Justiça estão incompletas, verifique a tela de Configurações das Execuções Fiscais. A integração com o Tribunal de Justiça foi abortada!";  
}

data = Datas.hoje().formatar('yyyy-MM-dd');
imprimir data;
senha = data + senhaIntegracao;
senhaeproc = Hash.padraoSHA256().codifica(senha).texto()

/*********************** Busca os Dados da Execução Fiscal ***********************/
//Buscando execuções fiscais
dadosExecucoesFiscais = fonteExecucoesFiscais.buscar(criterio: "id = " + idExecucao + " and processo is null", ordenacao: "id");
percorrer (dadosExecucoesFiscais) { execucaoFiscal ->
  imprimir "";
  imprimir "- Realizando integração da Execução Fiscal " + execucaoFiscal.codigoExecucao + " (ID: " + execucaoFiscal.id + ")";
  idExecucaoFiscal = execucaoFiscal.id;
  data = Datas.hoje();
  valorCausa = "${execucaoFiscal.valorCausa}";
  
  processoExistente = execucaoFiscal.processo;
  
  //Dados da competência
  codigoCompetencia = 0;
  dadosCompetencias = fonteCompetencias.buscar(criterio:"idVara = " + execucaoFiscal.idVara);
  percorrer (dadosCompetencias) { competencia ->
    codigoCompetencia = competencia.codigo;
  }
  
  //Dados da comarca
  foro = 0;
  dadosComarcas = fonteComarcas.buscar(criterio:"id = " + execucaoFiscal.idComarca);
  percorrer (dadosComarcas) { comarca ->
    foro = "${comarca.codigo}";
    se (foro.tamanho() == 2) {
      foro = foro = (Caracteres.repetir("0", 4 - foro.tamanho())) + foro;
      imprimir 'foro'+foro;  
    }
  } 
  
  //Dados da classe
  codigoClasse = 0;
  dadosClasses = fonteClasses.buscar(criterio:"id = " + execucaoFiscal.idClasse);
  percorrer (dadosClasses) { classe ->
    codigoClasse = classe.codigo;
  }
  
  //Dados do assunto
  codigoAssunto = '';
  dadosAreasAssuntos = fonteAreasAssuntos.buscar(criterio:"id = " + execucaoFiscal.idAssunto);
  percorrer (dadosAreasAssuntos) { assunto ->
    codigoAssunto = assunto.codigo;
  }
  
  //Dados do Procurador
  
  idProcurador = '';   
  dadosExecucao = fonteExecucoesFiscais.buscar(criterio:"codigoExecucao = " + execucaoFiscal.codigoExecucao + " and processo is null");  
  percorrer (dadosExecucao) { execucao ->
    idProcurador = execucao.idProcurador;  
  }  
  
  se(idProcurador == null || idProcurador == 0){
    idProcurador = idProcuradorConfig;
  }  
  
  cpfProcurador = '';
  dadosProcurador = fontePessoas.buscar(criterio:"id = " + execucaoFiscal.idProcurador);
  percorrer (dadosProcurador) { procurador ->
    cpfProcurador = procurador.cpfCnpj;
  }
  
  
  se(cpfProcurador == '' || cpfProcurador == null){
    suspender('O CPF do Procurador é obrigatório!')
  } 
  
  //Dados Executado
  TipoPessoaExecutado = '';
  NumeroDocumentoExecutado = '';
  NomePessoaExecutado = '';
  TipoDocExecutado = '';
  
  dadosExecutado = fontePessoas.buscar(criterio:"id = " + execucaoFiscal.idExecutado);
  percorrer (dadosExecutado) { executado ->
    TipoPessoaExecutado = Caracteres.minusculo(executado.tipoPessoa);
    NumeroDocumentoExecutado = executado.cpfCnpj;
    NomePessoaExecutado = executado.nome;
    NomePessoaExecutado = NomePessoaExecutado.expressao(~/['|{|}|[|]|<|>|#|(|)|"]/).substituirPor("");
    NomePessoaExecutado = NomePessoaExecutado.replace('[Espólio] ','');
    NomePessoaExecutado = NomePessoaExecutado.replace('[Espolio] ','');
    NomePessoaExecutado = NomePessoaExecutado.replace('[espolio] ','');
    NomePessoaExecutado = NomePessoaExecutado.replace('[ESPÓLIO] ','');
    NomePessoaExecutado = NomePessoaExecutado.replace('[ESPOLIO] ','');
    
    //NomePessoaExecutado = nome.replace('[Espólio]','');
    imprimir NomePessoaExecutado;
    
    //Valida se CPF/CNPJ do Executado foi encontrado
    movimentacaoErro = [];
    se (NumeroDocumentoExecutado.tamanho() == 0) {
      comentarioErro = "Deve ser informado um CPF/CNPJ válido no cadastro do executado " + NomePessoaExecutado;
      
      movimentacaoErro = [idExecucaoFiscal: idExecucaoFiscal,
                          idTipoMovimento: codMovInconsistencia,
                          comentario: comentarioErro];
      
      imprimir '*** Atenção: verificar Execução Fiscal ' + idExecucaoFiscal + '. ' + comentarioErro;
      
      fonteExecucoesFiscaisMov.inclui(conteudo: movimentacaoErro);
      suspender comentarioErro;
    }
  }
  
  //Busca endereço do Executado
  CEPExecutado = '';
  ComplementoExecutado = '';
  NumeroEnderecoExecutado = '';
  UFExecutado = '';
  BairroExecutado = '';
  MunicipioExecutado = '';
  LogradouroExecutado = '';
  SiglaPaisExecutado = '';
  
  dadosExecutadoEnderecos = fontePessoasEnderecos.buscar(criterio:"idPessoa = " + execucaoFiscal.idExecutado);
  percorrer (dadosExecutadoEnderecos) { executadoEndereco ->
    CEPExecutado = executadoEndereco.cep;
    ComplementoExecutado = executadoEndereco.complemento;
    ComplementoExecutado = ComplementoExecutado.expressao(~/['|{|}|[|]|<|>|#|(|)|"]/).substituirPor("");
    NumeroEnderecoExecutado = executadoEndereco.numero;
    
    //Busca nome do bairro do executado
    dadosExecutadoBairro = fonteBairros.buscar(criterio:"id = " + executadoEndereco.idBairro);
    percorrer (dadosExecutadoBairro) { bairroEndExecutado ->
      BairroExecutado = bairroEndExecutado.nome;
      BairroExecutado = BairroExecutado.expressao(~/['|{|}|[|]|<|>|#|(|)|"]/).substituirPor("");
    }
    
    //Busca nome do logradouro do executado
    dadosExecutadoLogradouro = fonteLogradouros.buscar(criterio:"id = " + executadoEndereco.idLogradouro);
    percorrer (dadosExecutadoLogradouro) { logradouroEndExecutado ->
      LogradouroExecutado = logradouroEndExecutado.nome;
      LogradouroExecutado = LogradouroExecutado.expressao(~/['|{|}|[|]|<|>|#|(|)|"]/).substituirPor("");
    }
    
    //Busca nome do município do executado
    dadosExecutadoMunicipio = fonteMunicipios.buscar(criterio:"id = " + executadoEndereco.idMunicipio);
    percorrer (dadosExecutadoMunicipio) { municipioEndExecutado ->
      MunicipioExecutado = municipioEndExecutado.nome;      
      UFExecutado = municipioEndExecutado.uf;      
    }
    
    //Busca Sigla do País do executado
    dadosExecutadoEstado = fonteEstados.buscar(criterio:"id = " + executadoEndereco.idEstado);
    percorrer (dadosExecutadoEstado) { estadoEndExecutado ->
      dadosExecutadoPais = fontePais.buscar(criterio:"id = " + estadoEndExecutado.idPaises);
      percorrer (dadosExecutadoPais) { paisEndExecutado ->
        SiglaPaisExecutado = paisEndExecutado.sigla2C;
      }
    }
  }
  
  //Dados Exequente
  TipoPessoaExequente = '';
  NumeroDocumentoExequente = '';
  NomePessoaExequente = '';
  TipoDocExequente = '';
  
  dadosExequente= fontePessoas.buscar(criterio:"id = " + execucaoFiscal.idExequente);
  percorrer (dadosExequente) { exequente ->
    TipoPessoaExequente = Caracteres.minusculo(exequente.tipoPessoa)
    NumeroDocumentoExequente = exequente.cpfCnpj;
    NomePessoaExequente = exequente.nome;
    NomePessoaExequente = NomePessoaExequente.expressao(~/['|{|}|[|]|<|>|#|(|)|"]/).substituirPor("");
    
    //Valida se CPF/CNPJ do Exequente foi encontrado
    movimentacaoErro = [];
    se (NumeroDocumentoExequente.tamanho() == 0) {
      comentarioErro = "Deve ser informado um CPF/CNPJ válido no cadastro do exequente " + NomePessoaExequente;
      
      movimentacaoErro = [idExecucaoFiscal: idExecucaoFiscal,
                          idTipoMovimento: codMovInconsistencia,
                          comentario: comentarioErro];
      
      imprimir '*** Atenção: verificar Execução Fiscal ' + idExecucaoFiscal + '. ' + comentarioErro;
      
      fonteExecucoesFiscaisMov.inclui(conteudo: movimentacaoErro);
      suspender comentarioErro;
    }
  }
  
  //Busca endereço do Exequente
  CEPExequente = '';
  ComplementoExequente = '';
  NumeroEnderecoExequente = '';
  UFExequente = '';
  BairroExequente = '';
  MunicipioExequente = '';
  LogradouroExequente = '';
  SiglaPaisExequente = '';
  
  dadosExequenteEnderecos = fontePessoasEnderecos.buscar(criterio:"idPessoa = " + execucaoFiscal.idExequente);
  percorrer (dadosExequenteEnderecos) { exequenteEndereco ->
    CEPExequente = exequenteEndereco.cep;
    ComplementoExequente = exequenteEndereco.complemento;
    NumeroEnderecoExequente = exequenteEndereco.numero;
    
    //Busca nome do bairro do Exequente
    dadosExequenteBairro = fonteBairros.buscar(criterio:"id = " + exequenteEndereco.idBairro);
    percorrer (dadosExequenteBairro) { bairroEndExequente ->
      BairroExequente = bairroEndExequente.nome;
    }
    
    //Busca nome do logradouro do Exequente
    dadosExequenteLogradouro = fonteLogradouros.buscar(criterio:"id = " + exequenteEndereco.idLogradouro);
    percorrer (dadosExequenteLogradouro) { logradouroEndExequente ->
      LogradouroExequente = logradouroEndExequente.nome;
      LogradouroExequente = LogradouroExequente.expressao(~/['|{|}|[|]|<|>|#|(|)|"]/).substituirPor("");
    }
    
    //Busca nome do município do Exequente
    dadosExequenteMunicipio = fonteMunicipios.buscar(criterio:"id = " + exequenteEndereco.idMunicipio);
    percorrer (dadosExequenteMunicipio) { municipioEndExequente ->
      MunicipioExequente = municipioEndExequente.nome;
      UFExequente = municipioEndExequente.uf;    
    }
    
    //Busca Sigla do País do Exequente
    dadosExequenteEstado = fonteEstados.buscar(criterio:"id = " + exequenteEndereco.idEstado);
    percorrer (dadosExequenteEstado) { estadoEndExequente ->
      dadosExequentePais = fontePais.buscar(criterio:"id = " + estadoEndExequente.idPaises);
      percorrer (dadosExequentePais) { paisEndExequente ->
        SiglaPaisExequente = paisEndExequente.sigla2C;
      }
    }
  }
  
  /********************* Busca dados das dívidas vinculadas à execução fiscal ***************/
  imprimir ' * Busca dados das dívidas vinculadas à execução fiscal'
  
  listaCdas = [];
  countItemsListaCda = 0;
  
  dadosExecucoesFiscaisDividas = fonteExecucoesFiscaisDividas.buscar(criterio:"idExecucaoFiscal = " + idExecucaoFiscal);
  percorrer (dadosExecucoesFiscaisDividas) { execucoesFiscaisDividas ->
    DataEmissao = '';
    DataAtualizacao = '';
    NumeroCDA = '';
    CodDivida = '';
    AnoCDA = '';
    InscricaoDivida = '';
    DataInscricaoDiv = '';
    CreditoDivida = '';
    
    criterioCDA = Criterio.onde('idDivida').igual(execucoesFiscaisDividas.idDivida)
    .e('tipoDocumento').igual('C')
    .e('dtCanc').ehNulo()
    .e('documentoEmitido').igual('S');
    
    //Busca dados da CDA vinculada à dívida
    dadosCDA = fonteDocumentosDividaScript.buscar(criterio: criterioCDA, ordenacao: "idDivida");       
    
    percorrer (dadosCDA) { cdaDivida ->
      countItemsListaCda += 1;
      
      
      listaCdas << [CodDivida: cdaDivida.idDivida,
                    DataEmissao:cdaDivida.dtEmissao,
                    DataAtualizacao: cdaDivida.dtEmissao,
                    NumeroCDA: cdaDivida.idDocumento,
                    AnoCDA: cdaDivida.anoDocumento,
                    InscricaoDivida: cdaDivida.dividaInscricao,
                    DataInscricaoDiv: cdaDivida.dividaDtInsc,
                    valorTotal: cdaDivida.valorTotal,
                    cod_refer:cdaDivida.referenteCodigo,
                    tipo_refer: cdaDivida.referenteTipo,
                    CreditoDivida: cdaDivida.dividaCredito];
    }        
  }  
  listaCdas = listaCdas.sort{a,b-> b.NumeroCDA<=>a.NumeroCDA};
    //Informações dos Documentos PDF CDA
    
    xml = "<ser:entregarManifestacaoProcessual>\n" +
    "	<tip:idManifestante>"+usuarioIntegracao+"</tip:idManifestante>\n" +
    "	<tip:senhaManifestante>"+senhaeproc+"</tip:senhaManifestante>\n" +       
    "	<tip:dadosBasicos numero='00000000000000000000' competencia='"+codigoCompetencia+"' classeProcessual='"+codigoClasse+"' codigoLocalidade='"+foro+"' nivelSigilo='0' dataAjuizamento=''>\n" +  
    "		<int:polo polo='AT'>\n" +
    "			<int:parte>\n" +
    "       		<int:pessoa nome='"+NomePessoaExequente.substituir("&", "&amp;")+"' numeroDocumentoPrincipal='"+Caracteres.maiusculo(NumeroDocumentoExequente)+"' tipoPessoa='"+TipoPessoaExequente+"'>\n" +
    "					<int:endereco cep='"+CEPExequente+"'>\n" +
    "           			<int:logradouro>"+LogradouroExequente.substituir("&", "&amp;")+"</int:logradouro>\n" +
    "                   	<int:numero>"+NumeroEnderecoExequente+"</int:numero>\n" +
    "                   	<int:complemento>"+ComplementoExequente.substituir("&", "&amp;")+"</int:complemento>\n" +
    "                   	<int:bairro>"+BairroExequente+"</int:bairro>\n" +
    "                   	<int:cidade>"+MunicipioExequente+"</int:cidade>\n" +
    "                   	<int:estado>"+UFExequente+"</int:estado>\n" +
    "                   	<int:pais>"+SiglaPaisExequente+"</int:pais>\n" +
    "	               </int:endereco>\n" +
    "   	    	</int:pessoa>\n" + 
    "			</int:parte>\n" +
    "		</int:polo>\n" +  
    "		<int:polo polo='PA'>\n" +
    "   		<int:parte>\n" +
    "				<int:pessoa nome='"+NomePessoaExecutado.substituir("&", "&amp;")+"' numeroDocumentoPrincipal='"+Caracteres.maiusculo(NumeroDocumentoExecutado)+"' tipoPessoa='"+TipoPessoaExecutado+"'>\n" +                        
    "					<int:endereco cep='"+CEPExecutado+"'>\n" +
    "               		<int:logradouro>"+LogradouroExecutado.substituir("&", "&amp;")+"</int:logradouro>\n" +
    "               		<int:numero>"+NumeroEnderecoExecutado+"</int:numero>\n" +
    "               		<int:complemento>"+ComplementoExecutado.substituir("&", "&amp;")+"</int:complemento>\n" +
    "						<int:bairro>"+BairroExecutado.substituir("&", "&amp;")+"</int:bairro>\n" +
    "                   	<int:cidade>"+MunicipioExecutado+"</int:cidade>\n" +
    "                   	<int:estado>"+UFExecutado+"</int:estado>\n" +
    "                   	<int:pais>"+SiglaPaisExecutado+"</int:pais>\n" +
    "					</int:endereco>\n" +
    "				</int:pessoa>\n" +
    "			</int:parte>\n" +
    "		</int:polo>\n" +  
    "		<int:assunto principal='true'>\n" + 
    "			<int:codigoNacional>"+codigoAssunto+"</int:codigoNacional>\n" + 
    "		</int:assunto>\n" + "		<int:valorCausa>"+valorCausa+"</int:valorCausa>\n";
  
  // Informações das CDAs
  infoCdas = "<int:outroParametro nome='ListaCDA' valor= '&lt;ListaCDA&gt;";
  
  validador = '0';
  valorAtualizadoCda = 0;
  nroCda = '';
  currentIndex = 0;  
  
  imprimir listaCdas;
  
  // Monta a tag da lista de CDAs e busca o valor atualizado na data atual de cada uma.
  percorrer(listaCdas) {
    currentIndex += 1;
    codCreditoTrib = '';
    dadosIPTU_CDA = '';
    
    // Controla se deve ser adicionado informações da CDA atual ou deve esperar o próximo loop dentro do percorrer.
    isAdicionarInfo = false;
    
    //Armazena o valor atualizado da dívida até a presente data
    divida = [id: item.CodDivida];
    dividaCalculada = fonteDividas.calcularValorAtualizado(conteudo: divida);
    valorAtualizadoCda = dividaCalculada.valorAtualizadoDataAtual;  
    
    nroCda = "${item.NumeroCDA}" + "${item.AnoCDA}";
    CreditoDivida = Caracteres.maiusculo(item.CreditoDivida);
    
    // Verifica o Tipo de Receita e aplica o código de receita interno exigido pelo TJRJ.    
    
    se (CreditoDivida.contains("IPTU")||CreditoDivida.contains("IMPOSTO PREDIAL E TERRITORIAL URBANO")||CreditoDivida.contains("PREDIAL TERRITORIAL")||CreditoDivida.contains("IMPOSTO PREDIAL")||CreditoDivida.contains("PREDIAL E TERRITORIAL")){
      codCreditoTrib = 1;
      dadosIptu = retornaDadosIptu(item.cod_refer);
      
      
      dadosIPTU_CDA = "&lt;IPTU_Inscricao&gt;"+limpaTextoXml(dadosIptu.IPTU_Inscricao) + "&lt;/IPTU_Inscricao&gt;" + 
        "&lt;IPTU_CEP&gt;"+limpaTextoXml(dadosIptu.IPTU_CEP) + "&lt;/IPTU_CEP&gt;" +
        "&lt;IPTU_Logradouro&gt;"+limpaTextoXml(dadosIptu.IPTU_Logradouro) + "&lt;/IPTU_Logradouro&gt;" +
        "&lt;IPTU_NumLogradouro&gt;"+limpaTextoXml(dadosIptu.IPTU_NumLogradouro) + "&lt;/IPTU_NumLogradouro&gt;" +
        "&lt;IPTU_Bairro&gt;"+limpaTextoXml(dadosIptu.IPTU_Bairro) + "&lt;/IPTU_Bairro&gt;" +
        "&lt;IPTU_Complemento&gt;"+limpaTextoXml(dadosIptu.IPTU_Complemento) + "&lt;/IPTU_Complemento&gt;" +
        "&lt;IPTU_CodPais&gt;"+dadosIptu.IPTU_CodPais + "&lt;/IPTU_CodPais&gt;" +
        "&lt;IPTU_SiglaUF&gt;"+dadosIptu.IPTU_SiglaUF + "&lt;/IPTU_SiglaUF&gt;";
      
    }; 
      se (CreditoDivida.contains("ISSQN")||CreditoDivida.contains("ISQN")||CreditoDivida.contains("I.S.Q.N.")||CreditoDivida.contains("ISS")||CreditoDivida.contains("IMPOSTO SOBRE SERVIÇO DE QUALQUER NATUREZA")||CreditoDivida.contains("ISS")||CreditoDivida.contains("IMPOSTO SOBRE SERVICO")||CreditoDivida.contains("IMPOSTO SOBRE SERVIÇO")){ 
        codCreditoTrib = 10
      };
        se (CreditoDivida.contains("ITBI")||CreditoDivida.contains("IMPOSTO DE TRANSMISSÃO DE BENS")||CreditoDivida.contains("IMPOSTO DE TRANSMISSAO DE BENS")||CreditoDivida.contains("BENS INTER-VIVOS")){  
          codCreditoTrib = 5
        };
          se (CreditoDivida.contains("MULTA")||CreditoDivida.contains("MULTAS")||CreditoDivida.contains("AUTO INFRACAO")||CreditoDivida.contains("AUTO DE INFRACAO")||CreditoDivida.contains("AUTOS DE INFRACOES")){ 
            codCreditoTrib = 3
          }; 
            se (CreditoDivida.contains("TX")||CreditoDivida.contains("TAXA")||CreditoDivida.contains("TAXAS")||CreditoDivida.contains("TXS")){
              codCreditoTrib = 6
            };
              
              se (CreditoDivida.contains("MELHORIA")){
                codCreditoTrib = 28
              };
                
                se (codCreditoTrib == ''){
                  codCreditoTrib = 32
                };
                  
                  
                  // Caso tenha chego no último registro da lista de CDAs.
                  se (currentIndex == countItemsListaCda) {
                    isAdicionarInfo = true;
                  } senao {            
                    proximaCda = listaCdas[currentIndex];    
                    
                    proximaNroCda = "${proximaCda.NumeroCDA}" + "${proximaCda.AnoCDA}";
                    
                    // Caso a próxima CDA ser diferente da atual, é necessário concluir a somatória dos valores atualizados para esta CDA e então adicionar as informações na tag.
                    if (nroCda != proximaNroCda) {
                      isAdicionarInfo = true;
                    }
                  }
    
    // Adiciona informações da CDA na tag de ListaCDA quando necessário.
    se (isAdicionarInfo) {
      infoCdas = infoCdas + "&lt;CDA&gt;&lt;NumeroCDA&gt;" + 
        nroCda + "&lt;/NumeroCDA&gt;&lt;NumeroProcessoAdm&gt;" + 
        nroCda + "&lt;/NumeroProcessoAdm&gt;&lt;CodigoTributoFiscal&gt;" + 
        codCreditoTrib + "&lt;/CodigoTributoFiscal&gt;"; 
      

      se(codCreditoTrib == 1){
        infoCdas = infoCdas + dadosIPTU_CDA;
           }
      
      infoCdas = infoCdas+"&lt;ValorCda&gt;"+valorAtualizadoCda + "&lt;/ValorCda&gt;&lt;DataApuracaoValorCDA&gt;" +          
        Datas.hoje().formatar("yyyyMMddhhmmss") + "&lt;/DataApuracaoValorCDA&gt;&lt;/CDA&gt;";
      
      valorAtualizadoCda = 0;
    }
  }
  
  // XML recebe a tag de 'outroParametro' com as informações das CDAs.
  xml = xml + infoCdas + "&lt;/ListaCDA&gt;'/>\n</tip:dadosBasicos>\n";
  validador = '0';
  
  // Percorre novamente a lista de CDAs, porém desta vez gerando/anexando o base64 delas.
  percorrer(listaCdas) {
    cda = item;
    
    percorrer(fonteDocumentosDividaScript.buscar(criterio:"idDivida=" + cda.CodDivida + " and tipoDocumento = 'C' and dtCanc is null and documentoEmitido = 'S'")) {
      docDivida = item;
      nroAnoCda = "${docDivida.idDocumento}" + "${docDivida.anoDocumento}";
      
      se (nroAnoCda != validador) {
        resposta = Http.servico(docDivida.documento).GET();
        arquivobase64Cda = (BaseCodec.padrao64().codifica(resposta.arquivo()).texto());
        
        xml = xml + "<tip:documento tipoDocumento='100' mimetype='application/pdf' " + 
          "descricao='Certidão de Dívida Ativa' tipoDocumentoLocal='14'>\n " +
          "<int:conteudo>" + arquivobase64Cda + "</int:conteudo>\n" +
          " 		<int:assinatura>\n" +  
          " 			<int:signatarioLogin identificador='"+cpfProcurador+"'/>\n" + 
          " 		</int:assinatura>\n" +  
          " </tip:documento>\n";                 
      }
      
      validador = "${docDivida.idDocumento}" + "${docDivida.anoDocumento}";
    }
  }
  
  nroPeticao = '';
  idPeticaoInicial = ''; 
  
  // Busca as informações da petição inicial e gera o Base 64 do mesmo.
  percorrer(fonteDocumentosDividaScript.buscar(criterio:"idDivida=" + listaCdas[0].CodDivida + " and tipoDocumento = 'P' and dtCanc is null and documentoEmitido = 'S'" )) {
    docPeticao = item;
    idPeticaoInicial = item.id;
    resposta = Http.servico(docPeticao.documento).GET();
    arquivobase64Peticao = (BaseCodec.padrao64().codifica(resposta.arquivo()).texto());
    
    nroPeticao = "${docPeticao.idDocumento}" + "${docPeticao.anoDocumento}";
    
    xml = xml + "	<tip:documento tipoDocumento='1' mimetype='application/pdf' descricao='Petição Inicial' tipoDocumentoLocal='14'>\n" +
      "	<int:conteudo>"+arquivobase64Peticao+"</int:conteudo>\n" +
      " 		<int:assinatura>\n" +  
      " 			<int:signatarioLogin identificador='"+cpfProcurador+"'/>\n" + 
      " 		</int:assinatura>\n" +      
      "	</tip:documento>\n";
  }
  
  // Busca as informações dos anexos da Petição Inicial e gera o Base 64 do mesmo.
  percorrer(fonteExecucoesFiscaisAnexos.buscar(criterio:"tipoDocumento='" + docPeticao.tipoDocumento +"' and anoDocumento = " + docPeticao.anoDocumento +" and idDocumento = " + docPeticao.idDocumento)) {
    docAnexo = item;
    tipoDocumento = item.tipoDocumento;
    tipoArquivo = item.tipoArquivo;
    codigoTJ = '';
    
    //Buscar as informações de tipo de documento digital dos anexos informado.
    
    percorrer(fonteTipoAnexo.buscar(criterio:"id = "+item.idTipoDocDigital)){
      tipoAnexo = item;
      descricao = item.descricao;
      codigoTJ = item.codigoTJ;      
    }
    
    se(codigoTJ == ''){
      suspender('O tipo do documento digital anexo é obrigatório!')
    }
    
    
    resposta = Http.servico(docAnexo.arquivo).GET();
    arquivobase64Anexo = (BaseCodec.padrao64().codifica(resposta.arquivo()).texto());    
    
    xml = xml + "	<tip:documento tipoDocumento='"+codigoTJ+"' mimetype='application/pdf' descricao='"+descricao+"' tipoDocumentoLocal='14'>\n" +
      "	<int:conteudo>"+arquivobase64Anexo+"</int:conteudo>\n" +
      " 		<int:assinatura>\n" +  
      " 			<int:signatarioLogin identificador='"+cpfProcurador+"'/>\n" + 
      " 		</int:assinatura>\n" +      
      "	</tip:documento>\n";
        
  }   
  
  // Envia o identificador da petição inicial, para validar que a mesma não seja ajuizada mais de uma vez.
  xml = xml + "<int:parametros nome='CodigoControleExterno' valor='${nroPeticao}'/>";
  
  // Fecha o XML de envio.
  xml = xml + "<tip:dataEnvio></tip:dataEnvio>\n</ser:entregarManifestacaoProcessual>";
  
  // imprimir xml;
  
  imprimir ' * Enviando XML ao EPROC'
  
  servico = Soap.servico(urlIntegracao,
                         "http://www.cnj.jus.br/servico-intercomunicacao-2.2.2/", "ser")
  
  retorno = servico.mensagem()
  .namespace("http://www.cnj.jus.br/tipos-servico-intercomunicacao-2.2.2", "tip")
  .namespace("http://www.cnj.jus.br/intercomunicacao-2.2.2", "int")
  .corpo(xml)
  .executar(); 

  
  // [AJUSTE 2026-12-15] Lê o envelope SOAP inteiro da resposta. Antes o script pulava um número fixo de linhas
  // (6 ou 1) e lia uma só; quando a resposta vinha em outro formato sobrava texto vazio e a leitura do XML
  // falhava com "Unexpected EOF in prolog at [1,0]".
  imprimir ' * Buscando XML no arquivo retornado'
  conteudoTotal = "${retorno.conteudo()}".toString();
  conteudoRet = extraiEnvelope(conteudoTotal);
  
  se (conteudoRet == '') {
    imprimir ' -> Resposta do EPROC: ' + conteudoTotal;
    suspender 'O EPROC respondeu sem um XML válido. Antes de reenviar, confira no EPROC se o processo já foi distribuído. Resposta recebida: ' + resumeTexto(conteudoTotal);
  }
  
  sucesso = '';
  protocolorecebimento = '';
  mensagem = '';
  protocolo = '';
  chave = '';
  advertencia = '';
  erroSoap = '';
  descAdvertencia = '';
  datahora = '';
  
  xml = Arquivo.ler(conteudoRet, 'xml');
  percorrer(enquanto: { xml.contemProximo() }){
    xml.proximo()
    se (xml.nome() == 'sucesso' && xml.contemValor()){
      sucesso = xml.valor()
      se (sucesso == 'true') {
        sucesso = 'Sim'
      } senao {
        sucesso = 'Não'
      }
    }  
    se (xml.nome() == 'mensagem' && xml.contemValor()){
      mensagem = xml.valor()
    }
    se (xml.nome() == 'faultstring' && xml.contemValor()){
      erroSoap = xml.valor()
    }
    se (xml.nome() == 'protocoloRecebimento' && xml.contemValor()){
      protocolorecebimento = xml.valor()
    }
    se (xml.nome() == 'dataOperacao' && xml.contemValor()){
      datahora = xml.valor()
    }
    
    nomeAttr = '';
    
    se (xml.nome() == 'parametro'){
      se (xml.tipo() == 'INICIO_ELEMENTO'){      
        nomeAttr = xml.atributo('nome');
        se ( nomeAttr.toString() == 'numeroProcesso'){
          se (xml.contemAtributo('valor')) {         
          		protocolo = xml.atributo('valor');          
        imprimir 'Aqui'
          }
        }
        
       se (nomeAttr.toString() == 'chave'){
        se (xml.contemAtributo('valor')) {
          chave = xml.atributo('valor');
            imprimir 'Atributo Chave'
        }
        }
        
        se (nomeAttr.toString() == "advertencias"){
          se (xml.contemAtributo('valor')) {
            advertencia = "${xml.atributo('valor')}".toString();
          } senao {
            advertencia = '';
          }
        }
      }
    }
  }
  
  //Sem a tag <sucesso> não há como saber o resultado do ajuizamento: interrompe sem gravar nada
  se (sucesso == '') {
    imprimir ' -> Resposta do EPROC: ' + conteudoTotal;
    suspender 'O EPROC não informou o resultado do ajuizamento. Antes de reenviar, confira no EPROC se o processo já foi distribuído. ' + (erroSoap != '' ? 'Erro: ' + erroSoap : 'Resposta recebida: ' + resumeTexto(conteudoTotal));
  }
  
  //Trata informação da Advertência
  // [AJUSTE 2026-12-15] A advertência pode vir em uma linha só, vazia ou sem XML; isso não pode impedir a
  // gravação do número do processo já distribuído.
  descAdvertencia = trataAdvertencia(advertencia);
  
  //Exibe informações retornados pelo EPROC
  imprimir ' * Retorno:';
  imprimir ' -> Sucesso: ' + sucesso;
  imprimir ' -> Protocolo recebimento: ' + protocolorecebimento;
  imprimir ' -> Mensagem: ' + mensagem;
  imprimir ' -> Protocolo: ' + protocolo;
  imprimir ' -> Data/Hora: ' + datahora;
  imprimir ' -> Advertência: ' + descAdvertencia;
  
  /************************* Lançar Movimentação com o Resultado do *************************/
  /*************************** Ajuizamento no Cadastro do Processo **************************/
  imprimir ' * Lançando Movimentação com o Resultado do Ajuizamento no Cadastro do Processo';
  
  //Busca informações da Execução Fiscal
  dadosExecucao = fonteExecucoesFiscais.buscar(criterio:"id = " + idExecucaoFiscal);
  percorrer (dadosExecucao) { execucaoFiscalOr ->
    idExecucao = 0L;
    comentario = '';
    movimentacao = [];
    execucao = [];
    protocolo = Caracteres.removeEspacos("${protocolo}");
    
    idExecucao = execucaoFiscalOr.id;
    
    imprimir ' * Gerando movimentação da Execução Fiscal ' + execucaoFiscalOr.codigoExecucao + ' (ID: ' + idExecucao + ')';
    
    se (sucesso == 'Sim') {
      execucao = [id: idExecucao,
                  processo: protocolo,
                  sistemaEnvio: 'EPROC',
                  msgForum: mensagem];
      
      imprimir ' -> Processo: ' + execucao;
      fonteExecucoesFiscais.atualiza(conteudo: execucao);
      
      comentario = 'Nº do Processo: '+ protocolo + '\n' +
        'Nº Protocolo: '+ protocolorecebimento + '\n' +
        'Data e Hora do Protocolo: ' + datahora + '\n' +
        'Mensagem: ' + mensagem + '\n' + descAdvertencia;
      
      movimentacao = [idExecucaoFiscal: idExecucao,
                      idTipoMovimento: codMovSucesso,
                      protocolo: protocolo,
                      comentario: comentario];
      
      //Seta a Petição Inicial como já enviada
      percorrer(fonteDocumentosDividaScript.buscar(criterio:"id = " + idPeticaoInicial)) {
        docContext = item;
        percorrer(fonteDocumentosDividaScript.buscar(criterio:"tipoDocumento = '" + docContext.tipoDocumento + "' and idDocumento = " + docContext.idDocumento +" and anoDocumento = "+docContext.anoDocumento)) {
          dContext = item;
          doc = [id: dContext.id, documentoEnviado: "S"];
          fonteDocumentosDividaScript.atualiza(conteudo: doc);
        }
      }
      
      imprimir ' -> Movimentação: ' + movimentacao; 
      
    }     
    
    
    se (sucesso == 'Não') {
      comentario = 'Nº da Tentativa de Protocolo: '+ protocolorecebimento + '\n' +
        'Data e Hora da Tentativa de Protocolo: ' + datahora + '\n' +
        'Mensagem de Erro: ' + mensagem + '\n' + descAdvertencia;
      
      movimentacao = [idExecucaoFiscal: idExecucao,
                      idTipoMovimento: codMovInconsistencia,
                      comentario: comentario];
      //Seta a Petição Inicial como não enviada somente se o processo ainda não está informado;
      se(processoExistente == null || processoExistente == ''){
        percorrer(fonteDocumentosDividaScript.buscar(criterio:"id = " + idPeticaoInicial)) {
          docContext = item;
          percorrer(fonteDocumentosDividaScript.buscar(criterio:"tipoDocumento = '" + docContext.tipoDocumento + "' and idDocumento = " + docContext.idDocumento +" and anoDocumento = "+docContext.anoDocumento)) {
            dContext = item;
            doc = [id: dContext.id, documentoEnviado: "I"];
            fonteDocumentosDividaScript.atualiza(conteudo: doc);
          }
        }
      }  
      
    }    
    
    imprimir ' -> Movimentação: ' + movimentacao;
    fonteExecucoesFiscaisMov.inclui(conteudo: movimentacao);
  }
  
  
}




def retornaDadosIptu(idImovel){
  fonteReferentes = Dados.procuradoria.v1.referentes;
  filtroReferentes = "codigoReferente = "+idImovel+" and tipoReferente = 'I'";
  // [AJUSTE 2026-12-15] Começa vazio para não reaproveitar o endereço da CDA anterior
  enderecoIPTU = [IPTU_CodPais:'1', IPTU_SiglaUF:'RJ'];
  dadosReferentes = fonteReferentes.buscar(criterio: filtroReferentes)
  percorrer (dadosReferentes) { itemReferentes ->
    
    esquemaLogradouro = retornaNomeLogradouro(itemReferentes.idLogradouro);
    enderecoIPTU = [
      
      IPTU_CEP:esquemaLogradouro.cepLogradouro,
      IPTU_Inscricao:itemReferentes.inscrImobiliaria ,
      IPTU_Logradouro:esquemaLogradouro.nomeLogradouro ,
      IPTU_NumLogradouro:itemReferentes.numero ,
      IPTU_Bairro:retornaNomeBairro(itemReferentes.idBairro),
      IPTU_Complemento:itemReferentes.complemento ,
      IPTU_CodPais:'1' ,
      IPTU_SiglaUF:'RJ'
    ]   
    
  }
  
  return enderecoIPTU;
  
}

def retornaNomeBairro(idBairro){
  
  nomeBairro='';  
  fonteBairros = Dados.procuradoria.v2.bairros;  
  filtroBairros = "id = "+idBairro;  
  dadosBairros = fonteBairros.buscar(criterio: filtroBairros)  
  percorrer (dadosBairros) { itemBairros ->
    nomeBairro=itemBairros.nome;
  }
  return nomeBairro;
  
}

def retornaNomeLogradouro(idLogradouro){  
  dadosCep_Logradouro=[nomeLogradouro:'',cepLogradouro:''];  
  fonteLogradouro = Dados.procuradoria.v2.logradouros;  
  filtroLogradouro = "id = "+idLogradouro;
  
  dadosLogradouro = fonteLogradouro.buscar(criterio: filtroLogradouro)

  percorrer (dadosLogradouro) { itemLogradouro ->

    dadosCep_Logradouro.nomeLogradouro = itemLogradouro.nome;
    se(itemLogradouro.cep != null && itemLogradouro.cep.tamanho()>0){
      dadosCep_Logradouro.cepLogradouro = itemLogradouro.cep;       
    }
    
    
  }
  return dadosCep_Logradouro;
}

// [AJUSTE 2026-12-15] Devolve só o envelope SOAP da resposta (sem cabeçalhos multipart), ou '' se não houver.
def extraiEnvelope(texto){
  envelope = '';
  posNome = texto.indexOf('Envelope');
  se (posNome > 0) {
    inicio = texto.substring(0, posNome).lastIndexOf('<');
    posFim = texto.lastIndexOf('Envelope>');
    se (inicio >= 0 && posFim > posNome) {
      envelope = texto.substring(inicio, posFim + 9);
    }
  }
  return envelope;
}

// [AJUSTE 2026-12-15] Extrai o texto da advertência; se não for um XML legível, devolve o texto recebido.
def trataAdvertencia(textoRecebido){
  descricaoAdv = '';
  textoAdv = textoRecebido.trim();
  posProlog = textoAdv.indexOf('?>');
  se (posProlog >= 0) {
    textoAdv = textoAdv.substring(posProlog + 2).trim();
  }
  se (textoAdv != '') {
    tentar {
      xmlAdvertencia = Arquivo.ler(textoAdv, 'xml');
      percorrer(enquanto: { xmlAdvertencia.contemProximo() }){
        xmlAdvertencia.proximo()
        se (xmlAdvertencia.nome() == 'value' && xmlAdvertencia.contemValor()){
          descricaoAdv = 'Advertência: ' + xmlAdvertencia.valor()
        }
      }
    } tratar {
      descricaoAdv = 'Advertência: ' + textoAdv;
    }
  }
  return descricaoAdv;
}

// [AJUSTE 2026-12-15] Texto do endereço do IPTU: nulo vira vazio e saem os caracteres que quebram o XML.
def limpaTextoXml(valor){
  textoLimpo = '';
  se (valor != null) {
    textoLimpo = "${valor}".toString().expressao(~/['"<>&]/).substituirPor("");
  }
  return textoLimpo.trim();
}

// [AJUSTE 2026-12-15] Limita o texto mostrado na mensagem de erro.
def resumeTexto(texto){
  resumo = texto;
  se (texto.length() > 1000) {
    resumo = texto.substring(0, 1000) + '...';
  }
  return resumo;
}
// 2026-12-15