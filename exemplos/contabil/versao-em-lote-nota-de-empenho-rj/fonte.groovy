// ALTERADO POR RODRIGO EUSTÁQUIO - DATA: 30/04/2024 -> ADEQUAÇÃO PARA NOVO SIGFIS 2024
// ALTERADO POR PEDRO.CORREA EM 28/01/2024 PARA UTILIZAR A MESMA REGRA QUE O Nota de Empenho - Modelo com assinaturas maiores USA PARA PEGAR AS ASSINATURAS, Conforme o ticket 45266
// Alterado por Pedro Correa em 12/08/2025 - adicionado o campo de número de processo do SEI conforme pedido pelo ticket 53844
// Alterado por Daniel Ditz em 15/12/2025 - ajustado o padrao de emissao, caso seja pelo ambiente de empenho vai emitir especificacao do material, ticket 58481 
// Alterado por Pedro Correa em 21/01/2025 - baseado no ticket 61745, os itens da solicitação estavam sendo buscados se baseando em número mas não tem ano
// Alterado por Pedro Correa em 05/02/2026 - baseado no ticket 62476, adicionado campo de e-mail do credor
// Alterado por Pedro Correa em 16/04/2026 - baseado no ticket 63966, exibindo local de entrega da solicitação mesmo quando a solciitação não tem ata ainda
// Alterado por Pedro Correa em 20/05/2026 - baseado no ticket 65752, ao buscar os itens da solicitação de fornecimento não estava sendo informado a entidade
// Customizado por Pedro Correa em 03/08/2026 - baseado no ticket 67499, trazer uma única lista de assinaturas no fim do relatório e trazer um quadro com os empenhos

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
  emailCredor : Esquema.caracter,
  processoDespesa : Esquema.caracter,
  processoCompra : Esquema.caracter,
  modalidade : Esquema.caracter,
  fundamento : Esquema.caracter,
  contrato : Esquema.caracter,
  aditivo : Esquema.caracter,
  tipoJustifLicitacao : Esquema.caracter,
  textoJustLicitacao : Esquema.caracter,
  tipoJustifContrato : Esquema.caracter,
  textoJustContrato : Esquema.caracter,
  programa: Esquema.caracter,
  descricaoPrograma: Esquema.caracter,
  
  numeroSolicitacao : Esquema.caracter,
  anoSolicitacao : Esquema.caracter,
  dataSolicitacao : Esquema.caracter,
  nmrContrato : Esquema.caracter,
  anoContrato : Esquema.caracter,
  dataFim : Esquema.caracter,
  nmrAta : Esquema.caracter,
  validadeAta : Esquema.caracter,
  prazoEntrega : Esquema.caracter,
  localEntrega : Esquema.caracter,
  
  temVinculacao: Esquema.caracter,
  atoJuridico: Esquema.caracter,
  justifAusenciaAtoJuridico: Esquema.caracter,
  instrumentoPrevio: Esquema.caracter,
  justifAusenciainstrumentoPrevio: Esquema.caracter,
  

  exibeItens: Esquema.caracter,
  porSolicitacao: Esquema.caracter,
  listaItens: Esquema.lista(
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
  totalListaItens: Esquema.caracter,
  
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      qtdAssinaturas: Esquema.caracter,
      
      nome1: Esquema.caracter,
      cpf1: Esquema.caracter,
      funcao1: Esquema.caracter,
      
      complemento1: Esquema.caracter,
      nome2: Esquema.caracter,
      cpf2: Esquema.caracter,
      
      funcao2: Esquema.caracter,
      complemento2: Esquema.caracter,
      nome3: Esquema.caracter,
      
      cpf3: Esquema.caracter,
      funcao3: Esquema.caracter,
      complemento3: Esquema.caracter,
      
      nome4: Esquema.caracter,
      cpf4: Esquema.caracter,
      funcao4: Esquema.caracter,
      complemento4: Esquema.caracter
    ])),
  	listaResumo: Esquema.lista(
      Esquema.objeto([
        unidade: Esquema.caracter,
        empenho: Esquema.caracter,
        valorEmpenho: Esquema.numero
      ])
    )
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/
listaIdsEmpenhos = parametros.id.selecionados.valor;
numerosEmpenhos = parametros.numerosEmpenhos?.selecionados?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo;
exibeItens = parametros.exibeItens?.selecionado?.valor?:"sim"
exibeEspecificacao = parametros.exibeEspecificacao?.selecionado?.valor?:"não"

ordemAcertividadeAssinatura = [:]
listaAssinaturas = []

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
  fonteEmpenhos = Dados.contabilidade.v1.empenhos
  fonteContratos = Dados.contratos.v1.contratacoes
  fonteProcAdmin = Dados.compras.v1.processosAdministrativos
  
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
  camposEmpenhos += "processoAdministrativo(numeroProcesso, anoProcesso, contrato(numeroContratacao,anoContratacao,numeroSolicitacaoFornecimento,anoSolicitacaoFornecimento, entidade.id)),"
  camposEmpenhos += "contrato(id, contratacaoId, numeroContratacao, anoContratacao, codigoObra, descricaoObra, idTipoObjeto, tipoObjeto, descricaoTipoObjeto),";
  camposEmpenhos += "camposAdicionais.padrao(processo_desp, ano_processo_desp, processo_compra, modalidade, fundamento, tipo_justif_licitacao, tipo_justif_contrato, texto_just_licitacao, texto_just_contrato, contrato, aditivo),";
  camposEmpenhos += "camposAdicionais.padrao(numeroAtoJuridicoTCE, codigoTipoAtoJuridico, codigoUnidGestoraAtoJurid, justAtoJuridico),"
  camposEmpenhos += "camposAdicionais.padrao(numeroInstrumentoPrevTCE, codigoTipoInstrumentoPrev, codigoUnidGestoraInstPrev, justInstrumentoPrevio, processo_desp_SEI)"
  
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
  programa = "";
  descricaoPrograma  = "";
  
  // SEGUNDO BLOCO DE INFORMAÇÕES - EMPENHO
  numeroEmpenho          = "";
  dataEmpenho            = "";
  especificacaoEmpenho   = "";
  valorEmpenho           = 0.0;
  valorDotacaoAtualizada = 0.0;
  numeroProcesso         = "";
  anoProcesso            = "";
  numeroSolicitacao      = "";
  anoSolicitacao         = "";
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - CREDOR
  idCredor       = "";
  nomeCredor     = "";
  enderecoCredor = "";
  cpfCnpjCredor  = "";
  cidadeCredor   = "";
  ufCredor       = "";
  telefoneCredor = "";
  emailCredor 	 = "";
  
  // QUARTO BLOCO DE INFORMAÇÕES - CAMPOS ADICIONAIS
  processoDespesa     = "";
  processoCompra      = "";
  fundamento          = "";
  modalidade          = "";
  tipoJustifLicitacao = "";
  tipoJustifContrato  = "";
  contrato            = "";
  aditivo             = "";
  
  // BLOCO DO TCE/RJ
  temVinculacao = "nao"
  atoJuridico = ""
  justifAusenciaAtoJuridico = ""
  instrumentoPrevio = ""
  justifAusenciainstrumentoPrevio = ""
  
  // BLOCO DA PÁGINA FINAL
  listaFonte = []
  listaResumo = []
  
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
  
  // LISTA DE ASSINANTES
  criterioRegex = ['^EMPENHO']
  imprimir "assinatura: $assinatura"
  listaAssinaturas = utilitarios.getAssinatura(assinatura, true, ordemAcertividadeAssinatura, criterioRegex)
  
  // DADOS DO EMPENHO
  percorrer(fonteEmpenhos){	empenhos -> 
    dataFormatada = empenhos.data.formatar("yyyy-MM-dd");
    
    // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
    idCredor = "";
    se(empenhos.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO", "FOLHA", "DIARIA"]){
      idCredor   = empenhos.credor.id;
      nomeCredor = empenhos.credor.nome;
      se(empenhos.credor.tipo == "FISICA"){
        cpfCnpjCredor = empenhos.credor.credorFisica.pessoaFisica.cpf;
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      }senao{
        cpfCnpjCredor = empenhos.credor.credorJuridica.pessoaJuridica.cnpj;
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      }
    }senao{
      se(empenhos.identificador in ["PRECATORIO"]){
        idCredor   = empenhos.precatorio.credor.id;
        nomeCredor = empenhos.precatorio.credor.nome;
        se(empenhos.precatorio.credor.tipo == "FISICA"){
          cpfCnpjCredor = empenhos.precatorio.credor.credorFisica.pessoaFisica.cpf;
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
        }senao{
          cpfCnpjCredor = empenhos.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
        }		
      }senao{
        se(empenhos.identificador in ["DIVIDA"]){
          idCredor   = empenhos.divida.credor.id;
          nomeCredor = empenhos.divida.credor.nome;
          se(empenhos.divida.credor.tipo == "FISICA"){
            cpfCnpjCredor = empenhos.divida.credor.credorFisica.pessoaFisica.cpf;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
          }senao{
            cpfCnpjCredor = empenhos.divida.credor.credorJuridica.pessoaJuridica.cnpj;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
          }					
        }
      }
    }
    
    camposEmpenhos += "despesa.funcao(numero,descricao),"
  camposEmpenhos += "despesa.subfuncao(numero,descricao),";
    
    // PRIMEIRO BLOCO DE INFORMAÇÕES
    identificador			 = empenhos.identificador;
    tipoEmpenho              = empenhos.tipo;
    processoDespesa          = ""+empenhos.camposAdicionais?.padrao?.processo_desp?:"";
    processoDespesa          += "/"+empenhos.camposAdicionais?.padrao?.ano_processo_desp?:"";
    processoDespesa		     = empenhos.camposAdicionais?.padrao?.processo_desp_SEI?:processoDespesa
    numeroOrgao              = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.organogramaPai.numero);
    descricaoOrgao           = empenhos.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade            = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.numero);
    descricaoUnidade         = empenhos.despesa.organograma.descricao.maiusculo;
    numeroFuncional          =  ("" + empenhos.despesa.funcao.numero).padLeft(2, '0') + "."  + ("" + empenhos.despesa.subfuncao.numero).padLeft(3, '0');
    descricaoFuncional       = empenhos.despesa.funcao.descricao + " / " + empenhos.despesa.subfuncao.descricao;
    programa                 = ("" + empenhos.despesa.programa.numero).padLeft(4, '0');
    descricaoPrograma        = empenhos.despesa.programa.descricao;
    numeroProjAtiv           = empenhos.despesa.acao.numero;
    descricaoProjAtiv        = empenhos.despesa.acao.descricao.maiusculo;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenhos.natureza.numero);
    descricaoNaturezaDespesa = empenhos.natureza.descricao.maiusculo;
    numeroRecurso            = utilitarios.formatarCampo(marcaraRecurso,empenhos.recursoVinculo.recurso.numero);
    descricaoRecurso         = empenhos.recursoVinculo.recurso.descricao.maiusculo;
    numeroDespesa 			 = empenhos.despesa.numero;
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroEmpenho          = (empenhos.numeroCadastro.numero + "/" + empenhos.exercicio.ano);
    dataEmpenho            = empenhos.data;
    especificacaoEmpenho   = empenhos.especificacao;
    valorEmpenho           = Numeros.arredonda(empenhos.valor,2);
    numeroProcesso         = empenhos.processoAdministrativo?.numeroProcesso;
    anoProcesso            = empenhos.processoAdministrativo?.anoProcesso;
    numeroSolicitacao      = empenhos.processoAdministrativo?.contrato?.numeroSolicitacaoFornecimento;
    anoSolicitacao         = empenhos.processoAdministrativo?.contrato?.anoSolicitacaoFornecimento;
    
    // TERCEIRO BLOCO DE INFORMAÇÕES - CREDOR
    se(idCredor != ""){
      //PEGANDO ENDEREÇO DO CREDOR
      fonteEndereco    = Dados.contabilidade.v1.enderecos;
      camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf), bairro.nome"
      criterioEndereco = "credor.id = $idCredor and (principal = true or principal is null)"
      enderecos      = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco, primeiro: true);
      
      enderecoCredor = "";
      se(enderecos?.logradouro?.nome != nulo){
        enderecoCredor = (enderecos?.logradouro?.nome);
      }
      se (enderecos.numero != nulo){
        enderecoCredor += ", " + enderecos?.numero?:'';
      }
      se(enderecos?.bairro?.nome != nulo){
        enderecoCredor += " - " + enderecos?.bairro?.nome?:'';
      }
      cidadeCredor   = enderecos?.municipio?.nome?:'';
      ufCredor       = enderecos?.municipio?.estado?.uf?:'';
      
      //PEGANDO TELEFONE DO CREDOR
      fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
      camposTelefoneCredor   = "tipo,numero,principal,credor.id"
      criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
      
      telefones = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor, primeiro:true);
      telefoneCredor = telefones?.numero?:"";
      se (telefoneCredor != ""){
        telefoneCredor = utilitarios.formatacoesUtilitarias("TELEFONE", telefoneCredor) 
      }
      
      //PEGANDO E-MAIL DO CREDOR
      fonteEmailCredor = Dados.contabilidade.v1.emails;
      criterioEmailCredor = "credor.id = $idCredor and (principal = true or principal is null)"
      email = fonteEmailCredor.busca(campos: "email", criterio:criterioEmailCredor, primeiro:true);
      emailCredor = email?.email?:"";
    } 
    
    // QUARTO BLOCO DE INFORMAÇÕES
    processoCompra       = empenhos.camposAdicionais?.padrao?.processo_compra?:"";
    modalidade           = empenhos.camposAdicionais?.padrao?.modalidade?.descricao?.maiusculo?:"";
    fundamento           = empenhos.camposAdicionais?.padrao?.fundamento?.descricao?.maiusculo?:"";
    tipoJustifLicitacao  = empenhos.camposAdicionais?.padrao?.tipo_justif_licitacao?.descricao?.maiusculo?:"";
    tipoJustifContrato   = empenhos.camposAdicionais?.padrao?.tipo_justif_contrato?.descricao?.maiusculo?:"";
    textoJustLicitacao   = empenhos.camposAdicionais?.padrao?.texto_just_licitacao?:"";
    textoJustContrato    = empenhos.camposAdicionais?.padrao?.texto_just_contrato?:"";
    contrato             = empenhos.camposAdicionais?.padrao?.contrato?:"";
    aditivo              = empenhos.camposAdicionais?.padrao?.aditivo?:"";
    
    // INÍCIO BLOCO DO TCE/RJ
    dadosContratos = null
    dadosProcAdmin = null
    
    se (!(identificador in ['FOLHA','DIVIDA','DIARIA']) &&
        !(empenhos.natureza.numero.subTexto(1,1) in ["1","2","5","6"]) &&
        !(empenhos.natureza.numero.subTexto(4,2) in [
      "01","03","04","06","07","08","10","11","12","13","14","15","16","17","18","19","20","21","22","23","24","25","26","27","28","29","41","42","43",
      "45","46","47","48","49","53","54","55","56","57","58","59","65","70","71","72","73","74","75","76","77","81","91","93","94","95","96","97","98"
    ])) {
      temVinculacao = "sim"
      
      cpfCnpj = empenhos.credor?.credorFisica?.pessoaFisica?.cpf ?: empenhos.credor?.credorJuridica?.pessoaJuridica?.cnpj ?: ""
      
      se (empenhos.processoAdministrativo != nulo) {
        // Verificando se existe número e tipo de ato jurídico no contrato vinculado
        criterioContratos = "numeroProcesso = $empenhos.processoAdministrativo.numeroProcesso and anoProcesso = $empenhos.processoAdministrativo.anoProcesso and fornecedor.pessoa.cpfCnpj = '$cpfCnpj' and entidade.id = $empenhos.entidade.id"
        camposContratos   = "camposAdicionais(padrao(codigoTipoAtoJuridico, numeroAtoJuridicoTCE))"
        dadosContratos    = fonteContratos.busca(criterio: criterioContratos, campos: camposContratos, primeiro: true)
        
        // Verificando se existe número e tipo de instrumento prévio no processo vinculado
        criterioProcAdmin = "numeroProcesso = $empenhos.processoAdministrativo.numeroProcesso and parametroExercicio.exercicio = $empenhos.processoAdministrativo.anoProcesso and entidade.id = $empenhos.entidade.id"
        camposProcAdmin   = "camposAdicionais(padrao(codigoTipoInstrumentoPrev, numeroInstrumentoPrevTCE))"
        dadosProcAdmin    = fonteProcAdmin.busca(criterio: criterioProcAdmin, campos: camposProcAdmin, primeiro: true)
      }
    }
    
    NumeroAtoJuridicoTCE   = dadosContratos?.camposAdicionais?.padrao?.numeroAtoJuridicoTCE ?: empenhos.camposAdicionais?.padrao?.numeroAtoJuridicoTCE ?: ""
    CodigoTipoAtoJuridico  = dadosContratos?.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao ?: empenhos.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao ?: ""
    
    NumeroInstrumentoPrevioTCE  = dadosProcAdmin?.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE ?: empenhos.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE ?: ""
    CodigoTipoInstrumentoPrevio = dadosProcAdmin?.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao ?: empenhos.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao ?: ""
    
    // -> Verificando ato jurídico
    atoJuridico = ""
    se (NumeroAtoJuridicoTCE != "" && CodigoTipoAtoJuridico != "") {
      atoJuridico = "$NumeroAtoJuridicoTCE - $CodigoTipoAtoJuridico"
    }
    justifAusenciaAtoJuridico = empenhos.camposAdicionais?.padrao?.justAtoJuridico?.descricao?:""
    
    // -> Verificando instrumento prévio
    instrumentoPrevio = ""
    se (NumeroInstrumentoPrevioTCE != "" && CodigoTipoInstrumentoPrevio != "") {
      instrumentoPrevio = "$NumeroInstrumentoPrevioTCE - $CodigoTipoInstrumentoPrevio"
    }
    justifAusenciainstrumentoPrevio = empenhos.camposAdicionais?.padrao?.justInstrumentoPrevio?.descricao?:""
    // FIM BLOCO DO TCE/RJ
    
    //BUSCANDO OS ITENS DO EMPENHO
    porSolicitacao = "nao"
    nmrContrato = "";
    anoContrato = "";
    objContrato = "";
    nmrAta = "";
    validadeAta = "";
    prazoEntrega = "";
    localEntrega = "";
    dataSolicitacao  = "";
    dataFim = "";
    listaItens = []
    
    se (exibeItens == "sim"){
      // Verificando se são itens pela solicitação de fornecimento
      fonteItensSolicitacao = Dados.contratos.v1.solicitacoesFornecimento.itens;
      filtroItensSolicitacao = "solicitacaoFornecimento.contratacao.numeroProcesso = $numeroProcesso and solicitacaoFornecimento.contratacao.anoProcesso = $anoProcesso and solicitacaoFornecimento.numero = $numeroSolicitacao and solicitacaoFornecimento.parametroExercicio.exercicio = $anoSolicitacao and entidade.id = $empenhos.processoAdministrativo.contrato.entidade.id"
      dadosItensSolicitacao = fonteItensSolicitacao.busca(
        criterio: filtroItensSolicitacao,
        campos: "solicitacaoFornecimento(numero, dataSolicitacao, localEntrega(descricao), prazoEntrega(descricao),contratacao(processoAdministrativo(localEntrega(descricao), prazoEntrega(descricao)),ataRegistroPreco(numeroAta, dataVencimento))),contratacaoItem(numero,marca(descricao)), material(descricaoCompleta, codigoMaterial), quantidade, valorTotal, valorUnitario, especificacao(descricaoCompleta, codigoEspecificacao), material.unidadeMedida(simbolo)"
      )
      
      se (dadosItensSolicitacao.size() > 0) {
        porSolicitacao = "sim"
        percorrer (dadosItensSolicitacao) { itemItens ->
          nmrAta         = itemItens.solicitacaoFornecimento?.contratacao?.ataRegistroPreco?.numeroAta?:"";
          validadeAta    = itemItens.solicitacaoFornecimento?.contratacao?.ataRegistroPreco?.dataVencimento.formatar("dd/MM/yyyy")?:"";
          prazoEntrega   = itemItens.solicitacaoFornecimento?.prazoEntrega?.descricao?:"";
          localEntrega = itemItens.solicitacaoFornecimento?.localEntrega?.descricao?:"";
          dataSolicitacao = itemItens.solicitacaoFornecimento?.dataSolicitacao.formatar("dd/MM/yyyy")?:"";
          
          listaItens << [
            codigo: [itemItens.material.codigoMaterial,itemItens.especificacao.codigoEspecificacao].join("-"),
            itemDescricao: exibeEspecificacao == "sim" ? itemItens.especificacao.descricaoCompleta : itemItens.material.descricaoCompleta,
            itemValorUni: itemItens.valorUnitario,
            itemNumero: itemItens.contratacaoItem.numero,
            itemValorTotal: itemItens.valorTotal,
            itemQuantidade: itemItens.quantidade,
            marca: itemItens.contratacaoItem?.marca?.descricao?:"",
            unidadeMedida: itemItens.material.unidadeMedida.simbolo
          ];
        }
      } senao {
        // Itens do próprio empenho
        fonteEmpenhoItem = Dados.contabilidade.v1.empenhoItem;      
        filtroEmpenhoItem = "empenho.id = $empenhos.id" 
        dadosEmpenhoItem = fonteEmpenhoItem.busca(
          criterio: filtroEmpenhoItem,
          campos: "descricao, valorUnitario, valorTotal, numero, quantidade,especificacao"
        )
        
        percorrer (dadosEmpenhoItem) { itemEmpenhoItem ->
          listaItens << [
            codigo: "",
            itemDescricao: itemEmpenhoItem.descricao + "-" + itemEmpenhoItem.especificacao,
            itemValorUni: itemEmpenhoItem.valorUnitario,
            itemNumero: itemEmpenhoItem.numero, 
            itemValorTotal: itemEmpenhoItem.valorTotal,
            itemQuantidade: itemEmpenhoItem.quantidade,
            marca: "",
            unidadeMedida: ""
          ];
        }
      }
    }
    
    totalListaItens = ""+listaItens.size
    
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
    
    //TOTAL EMPENHADO
    fonteSaldo = Dados.contabilidade.v1.empenhos;
    campos = "numeroCadastro.numero, valor";
    criterio = "entidade.id = $empenhos.entidade.id and exercicio.ano = $empenhos.exercicio.ano and data <= $dataFormatada and despesa.id = $empenhos.despesa.id and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id and numeroCadastro.numero < $empenhos.numeroCadastro.numero";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_empenhos = 0.0;
    percorrer(fonteSaldo){ empenho ->
      total_empenhos += empenho.valor;
    }
    
    //TOTAL ANULACAO EMPENHO
    fonteSaldo = Dados.contabilidade.v1.anulacoes.empenhos;
    campos = "anulacao.valor, numeroCadastro.numero";
    criterio = "empenho.entidade.id = $empenhos.entidade.id and empenho.exercicio.ano = $empenhos.exercicio.ano and anulacao.data < $dataFormatada and empenho.despesa.id = $empenhos.despesa.id and empenho.recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_anl_empenhos = 0.0;
    percorrer(fonteSaldo){ anlEmpenhos ->
      total_anl_empenhos += anlEmpenhos.anulacao.valor;
    }
    
    // ALTERAÇÕES
    fonteSaldo = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
    campos = "recursoVinculo.valor, creditoOrcamentario.dataSancao, creditoOrcamentario.situacao, creditoOrcamentario.id";
    criterio = "creditoOrcamentario.despesa.entidade.id = $empenhos.entidade.id and creditoOrcamentario.exercicio.ano = $empenhos.exercicio.ano and ";
    criterio += "creditoOrcamentario.despesa.id = $empenhos.despesa.id and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id"
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_alteracoes = 0.0;  
    percorrer(fonteSaldo){ alteracao ->
      situacao = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(
        criterio: "creditoOrcamentario.id = $alteracao.creditoOrcamentario.id",
        campos: "propostaOrcamentaria.situacao",
        primeiro:true
      ).propostaOrcamentaria?.situacao?:"";
      
      se(alteracao.creditoOrcamentario.dataSancao <= empenhos.data && situacao == "SANCIONADA"){
        total_alteracoes += alteracao.recursoVinculo.valor;
      }
    }
    
    //ORIGENS
    fonteSaldo = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    campos = "recursoVinculo.valor, origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao, origemCreditoOrcamentarioVinculo.creditoOrcamentario.situacao, origemCreditoOrcamentarioVinculo.creditoOrcamentario.id";
    criterio = "origemCreditoOrcamentarioVinculo.despesa.entidade.id = $empenhos.entidade.id and origemCreditoOrcamentarioVinculo.despesa.loa.exercicio.ano = $empenhos.exercicio.ano and ";
    criterio += "origemCreditoOrcamentarioVinculo.despesa.id = $empenhos.despesa.id and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id"
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_origens = 0.0;
    percorrer(fonteSaldo){ origens ->
      situacao = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(
        criterio: "creditoOrcamentario.id = $origens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id",
        campos: "propostaOrcamentaria.situacao",
        primeiro:true
      ).propostaOrcamentaria?.situacao?:"";
      
      se(origens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao <= empenhos.data && situacao == "SANCIONADA"){
        total_origens += origens.recursoVinculo.valor;
      }
    }
    
    //BLOQUEIOS
    fonteSaldo = Dados.contabilidade.v1.recursos.bloqueios;
    campos = "recursoVinculo.valor, bloqueio.data";
    criterio = "bloqueio.despesa.numero = $empenhos.despesa.id and bloqueio.entidade.id = $empenhos.entidade.id and bloqueio.exercicio.ano = $empenhos.exercicio.ano and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id and bloqueio.data < $dataFormatada";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_bloqueios = 0.0;    
    percorrer(fonteSaldo){ blq ->
      total_bloqueios += blq.recursoVinculo.valor;
    }
    
    //DESBLOQUEIOS
    fonteSaldo = Dados.contabilidade.v1.recursos.desbloqueios;
    campos = "recursoVinculo.valor, desbloqueio.data";
    criterio = "desbloqueio.bloqueio.despesa.numero = $empenhos.despesa.id and desbloqueio.entidade.id = $empenhos.entidade.id and desbloqueio.exercicio.ano = $empenhos.exercicio.ano and recursoVinculo.recurso.id = $empenhos.recursoVinculo.recurso.id and desbloqueio.data < $dataFormatada";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_desbloqueios = 0.0;   
    percorrer(fonteSaldo){ blq ->
      total_desbloqueios += blq.recursoVinculo.valor;
    }
    
    saldoDotacao = dotacao_inicial - total_empenhos + total_anl_empenhos + total_alteracoes - total_origens - total_bloqueios + total_desbloqueios
    
    imprimir "ordemAcertividadeAssinatura: ${JSON.escrever(ordemAcertividadeAssinatura)}"
    // assinaturas
    se(assinatura == null){
      se(ordemAcertividadeAssinatura['^EMPENHO'].collect{it.organograma}.unique().join("") == ""){
        listaAssinaturas = ordemAcertividadeAssinatura['^EMPENHO'].findAll{
          it.dataInicial <= dataEmpenho && (it.dataFinal.formatar('yyyy-MM-dd') == '1800-01-01' || it.dataFinal >= dataEmpenho)
        }.sort{it.dataInicial}.reverse()[0]?.assinaturas?:[]
      }senao{
        listaAssinaturas = ordemAcertividadeAssinatura['^EMPENHO'].findAll{
          it.dataInicial <= dataEmpenho && (it.dataFinal.formatar('yyyy-MM-dd') == '1800-01-01' || it.dataFinal >= dataEmpenho) && (it.organograma == numeroOrgao.replace(".","") || it.organograma == numeroUnidade.replace(".",""))
        }.sort{it.dataInicial}.reverse()[0]?.assinaturas?:[]
      }
    }senao{
      se(ordemAcertividadeAssinatura["CONFIGURACAO"]?:false){
        listaAssinaturas = ordemAcertividadeAssinatura["CONFIGURACAO"]?.get(0)?.assinaturas?:[]
      }
    }
    
    listaAssinaturas = listaAssinaturas.collate(4).collect{[
      qtdAssinaturas: it.size().toString(),
      
      nome1: it[0]?.nome?:"",
      cpf1: it[0]?.cpf?:"",
      funcao1: it[0]?.funcao?:"",
      complemento1: it[0]?.complemento?:"",
      
      nome2: it[1]?.nome?:"",
      cpf2: it[1]?.cpf?:"",
      funcao2: it[1]?.funcao?:"",
      complemento2: it[1]?.complemento?:"",
      
      nome3: it[2]?.nome?:"",
      cpf3: it[2]?.cpf?:"",
      funcao3: it[2]?.funcao?:"",
      complemento3: it[2]?.complemento?:"",
      
      nome4: it[3]?.nome?:"",
      cpf4: it[3]?.cpf?:"",
      funcao4: it[3]?.funcao?:"",
      complemento4: it[3]?.complemento?:""
    ]}
    
    linha = [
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
      programa : programa,
      descricaoPrograma  : descricaoPrograma,
      valorDotacaoAtualizada : saldoDotacao,
      nomeCredor : nomeCredor,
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
      tipoJustifLicitacao : tipoJustifLicitacao,
      textoJustLicitacao : textoJustLicitacao,
      tipoJustifContrato : tipoJustifContrato,
      textoJustContrato : textoJustContrato,
      numeroSolicitacao : numeroSolicitacao,
      anoSolicitacao : anoSolicitacao,
      dataSolicitacao : dataSolicitacao,
      nmrContrato : nmrContrato,
      anoContrato : anoContrato,
      dataFim : dataFim,
      nmrAta : nmrAta,
      validadeAta : validadeAta == "01/01/1800" ? "" : validadeAta,
      prazoEntrega : prazoEntrega,
      localEntrega : localEntrega,
      temVinculacao: temVinculacao,
      atoJuridico: atoJuridico,
      justifAusenciaAtoJuridico: justifAusenciaAtoJuridico,
      instrumentoPrevio: instrumentoPrevio,
      justifAusenciainstrumentoPrevio: justifAusenciainstrumentoPrevio,
      exibeItens: exibeItens,
      porSolicitacao: porSolicitacao,
      listaItens: listaItens,
      totalListaItens: totalListaItens,
      listaAssinaturas : listaAssinaturas,
      listaResumo : []
    ]
    
    listaFonte << linha
  }
  
  listaResumo = listaFonte.collect{[
    unidade: it.numeroUnidade+" - "+it.descricaoUnidade,
    empenho: it.numeroEmpenho,
    valorEmpenho: it.valorEmpenho
  ]}
  
  listaFonte.each{ l ->
    l.listaResumo = listaResumo
    l.listaAssinaturas = listaFonte.collect{it.listaAssinaturas}.flatten().unique()
    
    // inserindo linha dentro da fonte dinamica
    fonte.inserirLinha(l);	
  }
}

// retornar fonte de dados
retornar fonte