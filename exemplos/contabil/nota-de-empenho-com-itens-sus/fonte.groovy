// Atualizado por Gabriel Teixeira - SIGEIN - 09/06/2022
// Atualizado por Pedro Correa - SIGEIN - 02/10/2023 - CONFORME TICKETs 25917 e 26075

// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// criando esquema
esquema = [
  identificador : Esquema.caracter,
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
  numeroDespesa : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  dataEmpenho : Esquema.data,
  especificacaoEmpenho : Esquema.caracter,
  valorEmpenho : Esquema.numero,
  valorDotacaoAtualizada : Esquema.numero,
  nomeCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  telefoneCredor :  Esquema.caracter,
  emailCredor :  Esquema.caracter,
  BancoNumeroCredor :  Esquema.caracter,
  BancoNomeCredor :  Esquema.caracter,
  BancoAgenciaNumeroCredor :  Esquema.caracter,
  ContaNumeroCredor :  Esquema.caracter,
  processoDespesa : Esquema.caracter,
  processoCompra : Esquema.caracter,
  modalidade : Esquema.caracter,
  fundamento : Esquema.caracter,
  contrato : Esquema.caracter,
  aditivo : Esquema.caracter,
  dataSolicitacao : Esquema.caracter,
  numeroSolicitacao : Esquema.caracter,
  anoSolicitacao : Esquema.caracter,
  marcadores : Esquema.caracter,
  nmrAta : Esquema.caracter,
  validadeAta : Esquema.caracter,
  prazoEntrega : Esquema.caracter,
  unidadeEntrega : Esquema.caracter,
  listaItens : Esquema.lista(
    Esquema.objeto([
      itemDescricao: Esquema.caracter,
      itemValorUni: Esquema.numero,
      itemNumero: Esquema.caracter,
      itemValorTotal: Esquema.numero,
      itemQuantidade: Esquema.numero,
      codigo: Esquema.caracter,
      marca: Esquema.caracter,
      unidadeMedida: Esquema.caracter
    ])),
  totalListaItens: Esquema.numero,
  tipoJustifLicitacao : Esquema.caracter,
  textoJustLicitacao : Esquema.caracter,
  tipoJustifContrato : Esquema.caracter,
  textoJustContrato : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  observacao: Esquema.caracter
];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/
listaIdsEmpenhos = parametros.id.selecionados.valor;
numerosEmpenhos = parametros.numerosEmpenhos?.selecionados?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:"Empenho";
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo;
assinatura = assinatura == "Empenho"?"'Empenho', 'EMPENHO'": "'$assinatura'"
p_especificacao = parametros.p_especificacao?.valor?:nulo;
//imprimir assinatura;

ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(numerosEmpenhos == nulo || exercicio == nulo || entidade == nulo){
    ehValido = false;
  }senao{
    numerosEmpenhos = numerosEmpenhos.unique();
    numerosEmpenhos	= numerosEmpenhos.join(",");
  }
}senao{
  listaIdsEmpenhos = listaIdsEmpenhos.join(",");
}

/*
CRIANDO A CHAMADA DE EMPENHOS
*/

se(ehValido){
  
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;  
  camposEmpenhos  = "entidade.id,entidade.nome,";
  camposEmpenhos += "exercicio.ano,";
  camposEmpenhos += "id,valor,data,tipo,identificador,especificacao,";
  camposEmpenhos += "numeroCadastro.numero,"
  camposEmpenhos += "natureza(numero,descricao),";
  camposEmpenhos += "despesa(id, metaFinanceira, numero),"
  camposEmpenhos += "despesa.programa(numero,descricao),"
  camposEmpenhos += "despesa.acao(numero,descricao),"
  camposEmpenhos += "despesa.organograma(numero,descricao),";
  camposEmpenhos += "despesa.organograma.organogramaPai(numero,descricao),"
  camposEmpenhos += "despesa.funcao(numero,descricao),"
  camposEmpenhos += "despesa.subfuncao(numero,descricao),";
  camposEmpenhos += "recursoVinculo.recurso(id,numero,descricao,tipo),";
  camposEmpenhos += "credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "contaBancariaCredor(conta(banco(nome, numeroBanco), agencia(numeroAgencia, digitoAgencia), numero, digito)),"
  camposEmpenhos += "credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "precatorio.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "divida.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "divida.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "divida.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposEmpenhos += "diaria.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "processoAdministrativo(id, processoId, numeroProcesso, anoProcesso, formaContratacao, numeroContratacao, numeroChamadaPublicaContratacao, anoContratacao, tipoContratacao, modalidade),";
  camposEmpenhos += "processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
  camposEmpenhos += "contrato(id, contratacaoId, numeroContratacao, anoContratacao, codigoObra, descricaoObra, idTipoObjeto, tipoObjeto, descricaoTipoObjeto),";
  camposEmpenhos += "camposAdicionais.padrao.processo_desp, camposAdicionais.padrao.ano_processo_desp, camposAdicionais.padrao.processo_compra, camposAdicionais.padrao.modalidade, camposAdicionais.padrao.fundamento, camposAdicionais.padrao.tipo_justif_licitacao, camposAdicionais.padrao.tipo_justif_contrato, camposAdicionais.padrao.texto_just_licitacao, camposAdicionais.padrao.texto_just_contrato, camposAdicionais.padrao.contrato, camposAdicionais.padrao.aditivo,";
  camposEmpenhos += "processoAdministrativo.contrato.numeroSolicitacaoFornecimento,";
  camposEmpenhos += "processoAdministrativo.contrato.anoSolicitacaoFornecimento, ";
  camposEmpenhos += "processoAdministrativo.numeroProcesso, ";
  camposEmpenhos += "marcadores,";
  camposEmpenhos += "processoAdministrativo.anoProcesso";
  
  se(!ehAmbienteSistema){
    criterioEmpenhos = "numeroCadastro.numero in ($numerosEmpenhos) and exercicio.ano = $exercicio and entidade.id = $entidade";
  }senao{
    criterioEmpenhos = "id in ($listaIdsEmpenhos)";
    
  }
  
  listaIdsEmpenhosAux = [] ;
  listaIdsDespesasAux = [] ;
  exercicioAux = "";
  entidadeAux = "";
  
  dadosEmpenhosAux=[:];
  
  
  primeiroEmpenho = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: criterioEmpenhos, primeiro: true);
  exercicioAux    = primeiroEmpenho.exercicio.ano
  entidadeAux     = primeiroEmpenho.entidade.id;
  fonteEmpenhos   = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: criterioEmpenhos);
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES - DOTAÇÃO
  identificador = "";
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
  numeroDespesa = "";
  numeroSolicitacao = "";
  
  // SEGUNDO BLOCO DE INFORMAÇÕES - EMPENHO
  numeroEmpenho          = "";
  dataEmpenho            = "";
  especificacaoEmpenho   = "";
  valorEmpenho           = 0.0;
  valorDotacaoAtualizada = 0.0;
  numeroProcesso      = "";
  anoProcesso         = "";
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - CREDOR
  idCredor       = "";
  nomeCredor     = "";
  BancoNumeroCredor  = "";
  BancoNomeCredor  = "";
  BancoAgenciaNumeroCredor  = "";
  ContaNumeroCredor  = "";
  enderecoCredor = "";
  cpfCnpjCredor  = "";
  cidadeCredor   = "";
  ufCredor       = "";
  telefoneCredor = "";
  emailCredor = "";
  
  // QUARTO BLOCO DE INFORMAÇÕES - CAMPOS ADICIONAIS
  processoDespesa     = "";
  processoCompra      = "";
  fundamento          = "";
  modalidade          = "";
  tipoJustifLicitacao = "";
  tipoJustifContrato  = "";
  contrato            = "";
  aditivo             = "";
  
  // pegando os parametros orçamentários do exercicio
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
  
  // pegando os ids das configurações do exercicio retornada pelo componente anterior
  idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
      idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
        
        // pegando as formatações das mascaras de configurações do sistema
        marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
  marcaraOrganograma 	 = utilitarios.formatacaoMascara(idOrganograma);
  marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  
  
  
  // DADOS DO EMPENHO
  percorrer(fonteEmpenhos){	empenhos -> 
    dataFormatada = empenhos.data.formatar("yyyy-MM-dd");
    
    // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
    idCredor = "";
    se(empenhos.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO", "FOLHA"]){
      idCredor   = empenhos.credor.id;
      nomeCredor = empenhos.credor.nome;
      BancoNumeroCredor = empenhos.contaBancariaCredor.conta.banco.numeroBanco;
      BancoNomeCredor = empenhos.contaBancariaCredor.conta.banco.nome;
      BancoAgenciaNumeroCredor = "$empenhos.contaBancariaCredor.conta.agencia.numeroAgencia-$empenhos.contaBancariaCredor.conta.agencia.digitoAgencia";
      ContaNumeroCredor = empenhos.contaBancariaCredor.conta.numero;
      se(empenhos.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
    }senao{
      se(empenhos.identificador in ["DIARIA"]){
        idCredor   = empenhos.diaria.credor.id;
        nomeCredor = empenhos.diaria.credor.nome;
        nomeCredor = empenhos.credor.nome;
        BancoNumeroCredor = empenhos.contaBancariaCredor.conta.banco.numeroBanco;
        BancoNomeCredor = empenhos.contaBancariaCredor.conta.banco.nome;
        BancoAgenciaNumeroCredor = "$empenhos.contaBancariaCredor.conta.agencia.numeroAgencia-$empenhos.contaBancariaCredor.conta.agencia.digitoAgencia";
        ContaNumeroCredor = empenhos.contaBancariaCredor.conta.numero;
        se(empenhos.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}		
      }senao{
        se(empenhos.identificador in ["PRECATORIO"]){
          idCredor   = empenhos.precatorio.credor.id;
          nomeCredor = empenhos.precatorio.credor.nome;
          nomeCredor = empenhos.credor.nome;
          BancoNumeroCredor = empenhos.contaBancariaCredor.conta.banco.numeroBanco;
          BancoNomeCredor = empenhos.contaBancariaCredor.conta.banco.nome;
          BancoAgenciaNumeroCredor = "$empenhos.contaBancariaCredor.conta.agencia.numeroAgencia-$empenhos.contaBancariaCredor.conta.agencia.digitoAgencia";
          ContaNumeroCredor = empenhos.contaBancariaCredor.conta.numero;
          se(empenhos.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}		
        }senao{
          se(empenhos.identificador in ["DIVIDA"]){
            idCredor   = empenhos.divida.credor.id;
            nomeCredor = empenhos.divida.credor.nome;
            nomeCredor = empenhos.credor.nome;
            BancoNumeroCredor = empenhos.contaBancariaCredor.conta.banco.numeroBanco;
            BancoNomeCredor = empenhos.contaBancariaCredor.conta.banco.nome;
            BancoAgenciaNumeroCredor = "$empenhos.contaBancariaCredor.conta.agencia.numeroAgencia-$empenhos.contaBancariaCredor.conta.agencia.digitoAgencia";
            ContaNumeroCredor = empenhos.contaBancariaCredor.conta.numero;
            se(empenhos.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = empenhos.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}					
          }
        }
      } 
    }
    
    // PRIMEIRO BLOCO DE INFORMAÇÕES
    identificador			 = empenhos.identificador;
    tipoEmpenho              = empenhos.tipo;
    numeroOrgao              = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.organogramaPai.numero);
    descricaoOrgao           = empenhos.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade            = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.numero);
    descricaoUnidade         = empenhos.despesa.organograma.descricao.maiusculo;
    numeroFuncional          = empenhos.despesa.funcao.numero + "."  + empenhos.despesa.subfuncao.numero + "." + empenhos.despesa.programa.numero;
    descricaoFuncional       = empenhos.despesa.programa.descricao;
    numeroProjAtiv           = empenhos.despesa.acao.numero;
    descricaoProjAtiv        = empenhos.despesa.acao.descricao.maiusculo;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenhos.natureza.numero);
    descricaoNaturezaDespesa = empenhos.natureza.descricao.maiusculo;
    numeroRecurso            = utilitarios.formatarCampo(marcaraRecurso,empenhos.recursoVinculo.recurso.numero);
    descricaoRecurso         = empenhos.recursoVinculo.recurso.descricao.maiusculo;
    numeroDespesa 			 = empenhos.despesa.numero;
    marcadores               = empenhos.marcadores;
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroProcesso         = empenhos.processoAdministrativo.numeroProcesso;
    anoProcesso            = empenhos.processoAdministrativo.anoProcesso;
    numeroEmpenho          = (empenhos.numeroCadastro.numero + "/" + empenhos.exercicio.ano);
    dataEmpenho            = empenhos.data;
    especificacaoEmpenho   = empenhos.especificacao;
    valorEmpenho           = Numeros.arredonda(empenhos.valor,2);
    numeroSolicitacao      = empenhos.processoAdministrativo.contrato.numeroSolicitacaoFornecimento;
    anoSolicitacao         = empenhos.processoAdministrativo.contrato.anoSolicitacaoFornecimento;
    
    // TERCEIRO BLOCO DE INFORMAÇÕES - CREDOR
    se(idCredor != ""){
      fonteEndereco    = Dados.contabilidade.v1.enderecos;
      camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf), bairro.nome"
      criterioEndereco = "credor.id = $idCredor"
      
      enderecos      = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco, primeiro: true);
      //imprimir enderecos;
      enderecoCredor = "";
      se(enderecos?.logradouro?.nome != nulo){
        enderecoCredor = (enderecos?.logradouro?.nome);
      }
      se(enderecos?.bairro?.nome != nulo){
        enderecoCredor += ", " + enderecos?.bairro?.nome?:'';
      }
      se (enderecos.numero != nulo){
        enderecoCredor += " - " + enderecos?.numero?:'';
      }
      cidadeCredor   = enderecos?.municipio?.nome?:'';
      ufCredor       = enderecos?.municipio?.estado?.uf?:'';
      
      fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
      camposTelefoneCredor   = "tipo,numero,principal,credor.id"
      criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
      
      telefones = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor, primeiro: true);
      telefoneCredor = telefones?.numero?:"";
      se (telefoneCredor != ""){
        telefoneCredor = utilitarios.formatacoesUtilitarias("TELEFONE", telefoneCredor) 
      }
    } 
    
    fonteEmails = Dados.contabilidade.v1.emails;
    camposEmailCredor   = "email,principal,credor.id"
    criterioEmailCredor = "credor.id = $idCredor and (principal = true or principal is null)"
    emails = fonteEmails.busca(campos:camposEmailCredor, criterio:criterioEmailCredor, primeiro: true);
    emailCredor = emails?.email?:"";
    
    // QUARTO BLOCO DE INFORMAÇÕES
    processoDespesa = ""+empenhos.camposAdicionais?.padrao?.processo_desp?:"";
    processoDespesa += "/"+empenhos.camposAdicionais?.padrao?.ano_processo_desp?:"";
    processoCompra = empenhos.camposAdicionais?.padrao?.processo_compra?:"";
    modalidade = empenhos.camposAdicionais.padrao?.modalidade?.descricao?.maiusculo?:"";
    fundamento = empenhos.camposAdicionais.padrao?.fundamento?.descricao?.maiusculo?:"";
    tipoJustifLicitacao = empenhos.camposAdicionais?.padrao?.tipo_justif_licitacao?.descricao?.maiusculo?:"";
    tipoJustifContrato = empenhos.camposAdicionais?.padrao?.tipo_justif_contrato?.descricao?.maiusculo?:"";
    textoJustLicitacao = empenhos.camposAdicionais?.padrao?.texto_just_licitacao?:"";
    textoJustContrato = empenhos.camposAdicionais?.padrao?.texto_just_contrato?:"";
    contrato = empenhos.camposAdicionais?.padrao?.contrato?:"";
    aditivo = empenhos.camposAdicionais?.padrao?.aditivo?:"";
    
    //PEGANDO OBSERVAÇÃO DA SOLICITAÇÃO DE COMPRAS
    //criterio_observacao = "numero = $numeroSolicitacao and ano = $anoSolicitacao"
    //observacao_compras = Dados.compras.v1.solicitacoes.busca(campos: "observacao", criterio:criterio_observacao, primeiro:true)?.observacao?:""
    // ALTERAÇÃO PAUSADA, PARECE QUE ELES VÃO REVER A FORMA COMO ELES CADASTRAM A INFORMAÇÃO QUE ELES QUEREM, ENTÃO TALVEZ ESSA INFORMAÇÃO VENHA DA SOLICITAÇÃO DE EMPENHO
    
    
    //INICIO SALDO DOTACAO
    fonteSaldo = Dados.contabilidade.v1.loa.recursosDespesas;
    campos = "despesa.numero, detalhe.valor";
    criterio = "despesa.entidade.id = $empenhos.entidade.id and exercicio.ano = $empenhos.exercicio.ano and ";
    criterio += "despesa.id = $empenhos.despesa.id and detalhe.recurso.id = $empenhos.recursoVinculo.recurso.id";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    dotacao_inicial = 0.0;
    percorrer(fonteSaldo){ despesas ->
      dotacao_inicial += despesas.detalhe.valor;
    }
    //imprimir "dotacao_inicial: $dotacao_inicial";
    
    //TOTAL EMPENHADO
    fonteSaldo = Dados.contabilidade.v1.empenhos;
    campos = "numeroCadastro.numero, valor";
    criterio = "entidade.id = $empenhos.entidade.id and exercicio.ano = $empenhos.exercicio.ano and data <= $dataFormatada and despesa.id = $empenhos.despesa.id and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id and numeroCadastro.numero < $empenhos.numeroCadastro.numero";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_empenhos = 0.0;
    percorrer(fonteSaldo){ empenho ->
      total_empenhos += empenho.valor;
      //imprimir "numero empenho: $empenho.numeroCadastro.numero; valor Empenho: $empenho.valor;";
    }
    //imprimir "total empenhos: $total_empenhos";
    
    //TOTAL ANULACAO EMPENHO
    fonteSaldo = Dados.contabilidade.v1.anulacoes.empenhos;
    campos = "anulacao.valor, numeroCadastro.numero";
    criterio = "empenho.entidade.id = $empenhos.entidade.id and empenho.exercicio.ano = $empenhos.exercicio.ano and anulacao.data < $dataFormatada and empenho.despesa.id = $empenhos.despesa.id and empenho.recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_anl_empenhos = 0.0;
    percorrer(fonteSaldo){ anlEmpenhos ->
      total_anl_empenhos += anlEmpenhos.anulacao.valor;
      //imprimir "numero anl empenho: $anlEmpenhos.numeroCadastro.numero; valor anulacao Empenho: $anlEmpenhos.anulacao.valor; ";
    }
    //imprimir "total anl empenhos: $total_anl_empenhos";
    
    // ALTERAÇÕES
    fonteSaldo = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
    campos = "recursoVinculo.valor, creditoOrcamentario.dataSancao, creditoOrcamentario.situacao, creditoOrcamentario.id";
    criterio = "creditoOrcamentario.despesa.entidade.id = $empenhos.entidade.id and creditoOrcamentario.exercicio.ano = $empenhos.exercicio.ano and ";
    criterio += "creditoOrcamentario.despesa.id = $empenhos.despesa.id and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id"
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_alteracoes = 0.0;  
    percorrer(fonteSaldo){ alteracao ->
      situacao = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(criterio: "creditoOrcamentario.id = $alteracao.creditoOrcamentario.id", campos: "propostaOrcamentaria.situacao", primeiro:true).propostaOrcamentaria?.situacao?:"";
      //imprimir "Situação: $situacao";
      //imprimir "Alteração: $alteracao";
      se(alteracao.creditoOrcamentario.dataSancao <= empenhos.data && situacao == "SANCIONADA"){
        total_alteracoes += alteracao.recursoVinculo.valor;
      }
    }
    //imprimir "total alteracoes: $total_alteracoes";
    
    //ORIGENS
    fonteSaldo = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    campos = "recursoVinculo.valor, origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao, origemCreditoOrcamentarioVinculo.creditoOrcamentario.situacao, origemCreditoOrcamentarioVinculo.creditoOrcamentario.id";
    criterio = "origemCreditoOrcamentarioVinculo.despesa.entidade.id = $empenhos.entidade.id and origemCreditoOrcamentarioVinculo.despesa.loa.exercicio.ano = $empenhos.exercicio.ano and ";
    criterio += "origemCreditoOrcamentarioVinculo.despesa.id = $empenhos.despesa.id and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id"
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_origens = 0.0;
    percorrer(fonteSaldo){ origens ->
      situacao = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(criterio: "creditoOrcamentario.id = $origens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id", campos: "propostaOrcamentaria.situacao", primeiro:true).propostaOrcamentaria?.situacao?:"";
      //imprimir "origens: $origens;"
      se(origens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao <= empenhos.data && situacao == "SANCIONADA"){
        total_origens += origens.recursoVinculo.valor;
      }
    }
    //imprimir "total origens: $total_origens";
    
    //BLOQUEIOS
    fonteSaldo = Dados.contabilidade.v1.recursos.bloqueios;
    campos = "recursoVinculo.valor, bloqueio.data";
    criterio = "bloqueio.despesa.numero = $empenhos.despesa.id and bloqueio.entidade.id = $empenhos.entidade.id and bloqueio.exercicio.ano = $empenhos.exercicio.ano and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id and bloqueio.data < $dataFormatada";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_bloqueios = 0.0;    
    percorrer(fonteSaldo){ blq ->
      total_bloqueios += blq.recursoVinculo.valor;
      //imprimir "IDBLOQ: $blq.bloqueio.id; VALOR BLOQUEIO: $blq.recursoVinculo.valor";
    }
    //imprimir "total bloqueio: $total_bloqueios;";
    
    //DESBLOQUEIOS
    fonteSaldo = Dados.contabilidade.v1.recursos.desbloqueios;
    campos = "recursoVinculo.valor, desbloqueio.data";
    criterio = "desbloqueio.bloqueio.despesa.numero = $empenhos.despesa.id and desbloqueio.entidade.id = $empenhos.entidade.id and desbloqueio.exercicio.ano = $empenhos.exercicio.ano and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id and desbloqueio.data < $dataFormatada";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_desbloqueios = 0.0;   
    percorrer(fonteSaldo){ blq ->
      total_desbloqueios += blq.recursoVinculo.valor;
      //imprimir "id bloqueio: $blq.desbloqueio.id; valor desbloqueio: $blq.recursoVinculo.valor";
    }
    //imprimir "total desbloqueio: $total_desbloqueios;";
    
    saldoDotacao = dotacao_inicial - total_empenhos + total_anl_empenhos + total_alteracoes - total_origens - total_bloqueios + total_desbloqueios
    //imprimir "Saldo dotação: $saldoDotacao";
    
    // BUSCANDO OS ITENS DO EMPENHO
    nmrAta = "";
    validadeAta = "";
    prazoEntrega = "";
    unidadeEntrega = "";
    dataSolicitacao = "";
    listaItens = []
    
    fonteEmpenhoItem = Dados.contabilidade.v1.empenhoItem;      
    filtroEmpenhoItem = "empenho.id = $empenhos.id " 
    dadosEmpenhoItem = fonteEmpenhoItem.busca(criterio: filtroEmpenhoItem,campos: "descricao, valorUnitario, valorTotal, numero, quantidade,especificacao")
    percorrer (dadosEmpenhoItem) { itemEmpenhoItem ->
      imprimir "itemEmpenhoItem: $itemEmpenhoItem"
              numeroitem = itemEmpenhoItem.numero
//and solicitacaoFornecimento.parametroExercicio.exercicio = $anoSolicitacao 
      imprimir "entrou no item do empenho"
      fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
      filtroItens = "solicitacaoFornecimento.contratacao.numeroProcesso = $numeroProcesso and solicitacaoFornecimento.contratacao.anoProcesso = $anoProcesso and solicitacaoFornecimento.numero = $numeroSolicitacao and numero = ${numeroitem} "
      imprimir "filtroItens: $filtroItens"
      dadosItens = fonteItens.busca(criterio: filtroItens,campos: "solicitacaoFornecimento(numero, dataSolicitacao, localEntrega(descricao), prazoEntrega(descricao),contratacao(processoAdministrativo(localEntrega(descricao), prazoEntrega(descricao)),ataRegistroPreco(numeroAta, dataVencimento))),contratacaoItem(numero,marca(descricao)), material(descricaoCompleta, codigoMaterial), quantidade, valorTotal, valorUnitario, especificacao(descricaoCompleta, codigoEspecificacao), material.unidadeMedida(simbolo)")
      percorrer (dadosItens) { itemItens ->
       imprimir "itemItens: $itemItens"
       // imprimir "itemItens: ${JSON.escrever(itemItens)}"
        nmrAta = itemItens.solicitacaoFornecimento?.contratacao?.ataRegistroPreco?.numeroAta?:"";
        validadeAta = itemItens.solicitacaoFornecimento?.contratacao?.ataRegistroPreco?.dataVencimento.formatar("dd/MM/yyyy")?:"";
        prazoEntrega = itemItens.solicitacaoFornecimento?.prazoEntrega?.descricao?:"";
        unidadeEntrega = itemItens.solicitacaoFornecimento?.localEntrega?.descricao?:"";
        dataSolicitacao = itemItens.solicitacaoFornecimento?.dataSolicitacao.formatar("dd/MM/yyyy")?:"";
        listaItens << [
          itemDescricao: itemEmpenhoItem.descricao + "-" + itemEmpenhoItem.especificacao,
          itemValorUni: itemEmpenhoItem.valorUnitario,
          itemNumero: itemEmpenhoItem.numero, 
          itemValorTotal: itemEmpenhoItem.valorTotal,
          itemQuantidade: itemEmpenhoItem.quantidade,
          codigo: [itemItens.material.codigoMaterial,itemItens.especificacao.codigoEspecificacao].join("-"),
          marca: itemItens.contratacaoItem?.marca?.descricao?:"",
          unidadeMedida: itemItens.material.unidadeMedida.simbolo,
        ]; 
      }
      imprimir "entrou no item da solicitação"
      //BUSCANDO OS ITENS DA SOLICITAÇÃO DE FORNECIMENTO
    }
    imprimir "listaItens: $listaItens"
    //Assinaturas
    fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
    camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
    criteriosAssinantes = "entidade.id = $entidadeAux and grupoConfiguracaoAssinatura.descricao in ($assinatura)";
    ordenacaoAssinatura = "assinante.ordem asc"
    fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
    listaAssinaturas    = [] 
    nome                = "";
    cpf                 = "";
    funcao              = "";
    complemento         = "";
    
    percorrer(fonteAssinaturas){ assinatura ->         
      nome = assinatura.assinante.nome;
      cpf =  assinatura.assinante.cpfFormatado;
      funcao = assinatura.assinante.funcao;
      complemento =  assinatura.assinante.complemento;
      //imprimir "NOME: $nome -> CPF: $cpf -> FUNCAO: $funcao -> COMPLEMENTO: $complemento";      	
      listaAssinaturas << [
        nome: assinatura.assinante.nome,
        cpf: assinatura.assinante.cpfFormatado,
        funcao: assinatura.assinante.funcao, 
        complemento: assinatura.assinante.complemento
      ];
    }
    totalListaItens = listaItens.size
    // inserindo linha dentro da fonte dinamica
    fonte.inserirLinha([
      identificador : identificador,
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
      numeroDespesa : numeroDespesa,
      descricaoRecurso : descricaoRecurso,
      numeroEmpenho : numeroEmpenho,
      dataEmpenho : dataEmpenho,
      especificacaoEmpenho : especificacaoEmpenho,
      valorEmpenho : valorEmpenho,
      valorDotacaoAtualizada : saldoDotacao,
      nomeCredor : nomeCredor,
      BancoNumeroCredor : BancoNumeroCredor,
      BancoNomeCredor : BancoNomeCredor,
      BancoAgenciaNumeroCredor : BancoAgenciaNumeroCredor,
      ContaNumeroCredor : ContaNumeroCredor,
      enderecoCredor : enderecoCredor,
      cpfCnpjCredor : cpfCnpjCredor,
      cidadeCredor : cidadeCredor,
      ufCredor : ufCredor,
      telefoneCredor : telefoneCredor,
      emailCredor : emailCredor,
      processoDespesa : processoDespesa,
      processoCompra : processoCompra,
      modalidade : modalidade,
      fundamento : fundamento, 
      contrato : contrato,
      aditivo : aditivo,
      nmrAta : nmrAta,
      validadeAta : validadeAta == "01/01/1800" ? "" : validadeAta,
      prazoEntrega : prazoEntrega,
      unidadeEntrega : unidadeEntrega,	
      tipoJustifLicitacao : tipoJustifLicitacao,
      textoJustLicitacao : textoJustLicitacao,
      tipoJustifContrato : tipoJustifContrato,
      textoJustContrato : textoJustContrato,
      listaAssinaturas : listaAssinaturas,
      listaItens : listaItens,
      totalListaItens : totalListaItens,
      numeroSolicitacao : numeroSolicitacao,
      anoSolicitacao : anoSolicitacao,
      dataSolicitacao : dataSolicitacao,
      marcadores : marcadores,
      //observacao : observacao
    ]);	
  }
}
// retornar fonte de dados
retornar fonte