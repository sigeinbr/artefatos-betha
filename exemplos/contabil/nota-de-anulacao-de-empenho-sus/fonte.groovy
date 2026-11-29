//Editado por José Vitor - 22/03/2019 - CI-61913
//Editado por Gabriel José - 15/07/2020 - Reset de variáveis no loop e ordenação

// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// criando esquema
esquema = [
  numeroAnulacaoEmpenho : Esquema.caracter,
  dataAnulacaoEmpenho : Esquema.caracter,
  valorAnulacaoEmpenho : Esquema.numero,
  motivoAnulacaoEmpenho : Esquema.caracter,
  
  valorEmpenho : Esquema.numero,
  valorLiquidacaoAnt : Esquema.numero,
  valorAnlEmpenhoAnt : Esquema.numero,
  valorAnlLiquidacao : Esquema.numero,
  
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
  
  nomeCredor : Esquema.caracter, 
  emailCredor : Esquema.caracter, 
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  telefoneCredor :  Esquema.caracter,
  processoDespesa : Esquema.caracter,
  exercProcesso : Esquema.caracter,
  processoCompra : Esquema.caracter,
  modalidade : Esquema.caracter,
  fundamento : Esquema.caracter,
  contrato : Esquema.caracter,
  aditivo : Esquema.caracter,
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
    ]))
];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/
listaIdsAnulacoes = parametros.id.selecionados.valor;
numerosAnulacaoEmpenhos = parametros.numerosAnulacaoEmpenhos?.selecionados?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:"Empenho";
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo;

ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(listaIdsAnulacoes[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(numerosAnulacaoEmpenhos == nulo || exercicio == nulo || entidade == nulo){
    ehValido = false;
    suspender("É necessário preencher os parâmetros numero da anulação, exercício e entidade")
  }senao{
    numerosAnulacaoEmpenhos = numerosAnulacaoEmpenhos.unique();
    numerosAnulacaoEmpenhos	= numerosAnulacaoEmpenhos.join(",");
  }
}senao{
  listaIdsAnulacoes = listaIdsAnulacoes.join(",");
}
saldoliquidacaoAnt = 0.0;
/*
CRIANDO A CHAMADA DE EMPENHOS
*/
se(ehValido){
  //ANULACOES DE EMPENHO
  fonteAnlEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;  
  camposAnlEmpenhos = "anulacao(id, data, valor, motivo, exercicio.ano, entidade.id), numeroCadastro.numero,";
  camposAnlEmpenhos += "empenho(entidade.id,entidade.nome,exercicio.ano),";
  camposAnlEmpenhos += "empenho(id,valor,data,tipo,identificador,especificacao),";
  camposAnlEmpenhos += "empenho.numeroCadastro.numero,"
  camposAnlEmpenhos += "empenho.natureza(numero,descricao),";
  camposAnlEmpenhos += "empenho.despesa(id, metaFinanceira, numero),"
  camposAnlEmpenhos += "empenho.despesa.programa(numero,descricao),"
  camposAnlEmpenhos += "empenho.despesa.acao(numero,descricao),"
  camposAnlEmpenhos += "empenho.despesa.organograma(numero,descricao),";
  camposAnlEmpenhos += "empenho.despesa.organograma.organogramaPai(numero,descricao),"
  camposAnlEmpenhos += "empenho.despesa.funcao(numero,descricao),"
  camposAnlEmpenhos += "empenho.despesa.subfuncao(numero,descricao),";
  camposAnlEmpenhos += "empenho.recursoVinculo.recurso(id,numero,descricao,tipo),";
  camposAnlEmpenhos += "empenho.credor(id,nome,tipo,inscricaoEstadual),"
  camposAnlEmpenhos += "empenho.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposAnlEmpenhos += "empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposAnlEmpenhos += "empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),"
  camposAnlEmpenhos += "empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposAnlEmpenhos += "empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposAnlEmpenhos += "empenho.divida.credor(id,nome,tipo,inscricaoEstadual),"
  camposAnlEmpenhos += "empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposAnlEmpenhos += "empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposAnlEmpenhos += "empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),"
  camposAnlEmpenhos += "empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposAnlEmpenhos += "empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposAnlEmpenhos += "empenho.processoAdministrativo(id, processoId, numeroProcesso, anoProcesso, formaContratacao, numeroContratacao, numeroChamadaPublicaContratacao, anoContratacao, tipoContratacao, modalidade),";
  camposAnlEmpenhos += "empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
  camposAnlEmpenhos += "empenho.contrato(id, contratacaoId, numeroContratacao, anoContratacao, codigoObra, descricaoObra, idTipoObjeto, tipoObjeto, descricaoTipoObjeto),";
  camposAnlEmpenhos += "empenho(camposAdicionais.padrao.processo_desp, camposAdicionais.padrao.ano_processo_desp, camposAdicionais.padrao.processo_compra, camposAdicionais.padrao.modalidade, camposAdicionais.padrao.fundamento, camposAdicionais.padrao.tipo_justif_licitacao, camposAdicionais.padrao.tipo_justif_contrato, camposAdicionais.padrao.texto_just_licitacao, camposAdicionais.padrao.texto_just_contrato, camposAdicionais.padrao.contrato, camposAdicionais.padrao.aditivo)";
  
  se(!ehAmbienteSistema){
    criterioAnlEmpenhos = "numeroCadastro.numero in ($numerosAnulacaoEmpenhos) and anulacao.exercicio.ano = $exercicio and empenho.entidade.id = $entidade";
  }senao{
    criterioAnlEmpenhos = "anulacao.id in ($listaIdsAnulacoes)";
  }
  imprimir "criterioAnlEmpenhos: $criterioAnlEmpenhos"
  
  listaIdsEmpenhosAux = [] ;
  listaIdsDespesasAux = [] ;
  exercicioAux = "";
  entidadeAux = "";
  
  dadosEmpenhosAux=[:];
  
  primeiroEmpenho 	= fonteAnlEmpenhos.busca(campos: camposAnlEmpenhos, criterio: criterioAnlEmpenhos, primeiro: true);
  se(!primeiroEmpenho){
    suspender("Nenhuma anulação foi encontrada com os parâmetros fornecidos")
  }
  exercicioAux    	= primeiroEmpenho.anulacao.exercicio.ano
  entidadeAux     	= primeiroEmpenho.empenho.entidade.id;
  fonteAnlEmpenhos  = fonteAnlEmpenhos.busca(campos: camposAnlEmpenhos, criterio: criterioAnlEmpenhos, ordenacao: "empenho.exercicio.ano, empenho.numeroCadastro.numero, anulacao.exercicio.ano, numeroCadastro.numero");
  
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
  
  // fonte de assinaturas
  fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
  camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
  criteriosAssinantes = "entidade.id = $entidadeAux and grupoConfiguracaoAssinatura.descricao = '$assinatura'";
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
  listaAssinaturas    = [] 
  nome                = "";
  cpf                 = "";
  funcao              = "";
  complemento         = "";
  
  imprimir "criteriosAssinantes: $criteriosAssinantes"
  // lista de assinantes
  imprimir "começando assinaturas"
  percorrer(fonteAssinaturas){ assinatura ->         
    nome = assinatura.assinante.nome;
    cpf =  assinatura.assinante.cpfFormatado;
    funcao = assinatura.assinante.funcao;
    complemento =  assinatura.assinante.complemento;
    imprimir "NOME: $nome -> CPF: $cpf -> FUNCAO: $funcao -> COMPLEMENTO: $complemento";      	
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ];
  }
  // DADOS DO EMPENHO
  percorrer(fonteAnlEmpenhos){ anlEmpenho -> 
    /* RESET DAS VARIAVEIS */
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
    
    //BLOCO DE INFORMAÇÕES - ANULACAO DE EMPENHO
    numeroAnulacaoEmpenho = "";
    dataAnulacaoEmpenho   = "";
    valorAnulacaoEmpenho  = "";
    motivoAnulacaoEmpenho = "";
    
    // SEGUNDO BLOCO DE INFORMAÇÕES - EMPENHO
    numeroEmpenho          = "";
    dataEmpenho            = "";
    especificacaoEmpenho   = "";
    valorEmpenho           = 0.0;
    valorLiquidacaoAnt 	 = 0.0;
    valorAnlEmpenhoAnt 	 = 0.0;
    valorAnlLiquidacao 	 = 0.0;
    
    // TERCEIRO BLOCO DE INFORMAÇÕES - CREDOR
    idCredor       = "";
    nomeCredor     = "";
    enderecoCredor = "";
    cpfCnpjCredor  = "";
    cidadeCredor   = "";
    ufCredor       = "";
    telefoneCredor = "";
    emailCredor    = "";
    
    // QUARTO BLOCO DE INFORMAÇÕES - CAMPOS ADICIONAIS
    processoDespesa     = "";
    processoCompra      = "";
    fundamento          = "";
    modalidade          = "";
    tipoJustifLicitacao = "";
    tipoJustifContrato  = "";
    contrato            = "";
    aditivo             = "";
    
    vDataAnulacao = anlEmpenho.anulacao.data.formatar("yyyy-MM-dd");
    vIdEmpenho = anlEmpenho.empenho.id;
    vNumeroAnulacao = anlEmpenho.numeroCadastro.numero;
    vAnoAnulacao = anlEmpenho.anulacao.exercicio.ano;
    vEntidadeId = anlEmpenho.anulacao.entidade.id;
    
    // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
    empenhos = anlEmpenho.empenho;
    idCredor = "";
    se(anlEmpenho.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO"]){
      idCredor   = anlEmpenho.empenho.credor.id;
      nomeCredor = anlEmpenho.empenho.credor.nome;
      se(anlEmpenho.empenho.credor.tipo == "FISICA"){ 
        cpfCnpjCredor = anlEmpenho.empenho.credor.credorFisica.pessoaFisica.cpf; 
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
      }senao{ 
        cpfCnpjCredor = anlEmpenho.empenho.credor.credorJuridica.pessoaJuridica.cnpj; 
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      }
    }senao{
      se(anlEmpenho.empenho.identificador in ["DIARIA"]){
        idCredor   = anlEmpenho.empenho.diaria.credor.id;
        nomeCredor = anlEmpenho.empenho.diaria.credor.nome;
        se(anlEmpenho.empenho.diaria.credor.tipo == "FISICA"){
          cpfCnpjCredor = anlEmpenho.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; 
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
        }senao{ 
          cpfCnpjCredor = anlEmpenho.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; 
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
        }		
      }senao{
        se(anlEmpenho.empenho.identificador in ["PRECATORIO"]){
          idCredor   = anlEmpenho.empenho.precatorio.credor.id;
          nomeCredor = anlEmpenho.empenho.precatorio.credor.nome;
          se(anlEmpenho.empenho.precatorio.credor.tipo == "FISICA"){ 
            cpfCnpjCredor = anlEmpenho.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; 
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
          }senao{ 
            cpfCnpjCredor = anlEmpenho.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; 
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
          }		
        }senao{
          se(anlEmpenho.empenho.identificador in ["DIVIDA"]){
            idCredor   = anlEmpenho.empenho.divida.credor.id;
            nomeCredor = anlEmpenho.empenho.divida.credor.nome;
            se(anlEmpenho.empenho.divida.credor.tipo == "FISICA"){ 
              cpfCnpjCredor = anlEmpenho.empenho.divida.credor.credorFisica.pessoaFisica.cpf; 
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
            }senao{ 
              cpfCnpjCredor = anlEmpenho.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; 
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
            }					
          }
        }
      }
    }
    
    // PRIMEIRO BLOCO DE INFORMAÇÕES
    identificador			 = anlEmpenho.empenho.identificador;
    tipoEmpenho              = anlEmpenho.empenho.tipo;
    numeroOrgao              = utilitarios.formatarCampo(marcaraOrganograma, anlEmpenho.empenho.despesa.organograma.organogramaPai.numero);
    descricaoOrgao           = anlEmpenho.empenho.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade            = utilitarios.formatarCampo(marcaraOrganograma, anlEmpenho.empenho.despesa.organograma.numero);
    descricaoUnidade         = anlEmpenho.empenho.despesa.organograma.descricao.maiusculo;
    numeroFuncional          = anlEmpenho.empenho.despesa.funcao.numero + "."  + anlEmpenho.empenho.despesa.subfuncao.numero + "." + anlEmpenho.empenho.despesa.programa.numero;
    descricaoFuncional       = anlEmpenho.empenho.despesa.programa.descricao;
    numeroProjAtiv           = anlEmpenho.empenho.despesa.acao.numero;
    descricaoProjAtiv        = anlEmpenho.empenho.despesa.acao.descricao.maiusculo;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa, anlEmpenho.empenho.natureza.numero);
    descricaoNaturezaDespesa = anlEmpenho.empenho.natureza.descricao.maiusculo;
    numeroRecurso            = utilitarios.formatarCampo(marcaraRecurso, anlEmpenho.empenho.recursoVinculo.recurso.numero);
    descricaoRecurso         = anlEmpenho.empenho.recursoVinculo.recurso.descricao.maiusculo;
    numeroDespesa 			 = anlEmpenho.empenho.despesa.numero;
    processoDespesa          = anlEmpenho.empenho.processoAdministrativo.numeroProcesso?:"";
    processoDespesa         += "/"+anlEmpenho.empenho.processoAdministrativo.anoProcesso?:"";
    
    //BLOCO DE INFORMACOES - ANULACAO EMPENHOS
    numeroAnulacaoEmpenho = (anlEmpenho.numeroCadastro.numero + "/" + anlEmpenho.anulacao.exercicio.ano);
    dataAnulacaoEmpenho   = anlEmpenho.anulacao.data.formatar("dd/MM/yyyy");
    valorAnulacaoEmpenho  = anlEmpenho.anulacao.valor;
    motivoAnulacaoEmpenho = anlEmpenho.anulacao.motivo;
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroEmpenho          = (anlEmpenho.empenho.numeroCadastro.numero + "/" + anlEmpenho.empenho.exercicio.ano);
    dataEmpenho            = anlEmpenho.empenho.data;
    especificacaoEmpenho   = anlEmpenho.empenho.especificacao;
    valorEmpenho           = anlEmpenho.empenho.valor;
    imprimir "ValorEmp: $valorEmpenho";
    
    //FONTE ANULACOES EMPENHOS
    anlEmpenhosAnt = Dados.contabilidade.v1.anulacoes.empenhos;
    camposAnlEmpenhosAnt = "anulacao(id, valor)";
    criteriosAnlEmpenhosAnt = "empenho.id = $vIdEmpenho and anulacao.data <= $vDataAnulacao and anulacao.entidade.id = $vEntidadeId and (numeroCadastro.numero < $vNumeroAnulacao and anulacao.exercicio.ano = $vAnoAnulacao or anulacao.exercicio.ano < $vAnoAnulacao)";
    anlEmpenhosAnt = anlEmpenhosAnt.busca(campos:camposAnlEmpenhosAnt, criterio: criteriosAnlEmpenhosAnt);
    percorrer(anlEmpenhosAnt){ anlEmpenhoAnt -> 
      valorAnlEmpenhoAnt += anlEmpenhoAnt.anulacao.valor;
      imprimir "AnlEmpAnt: $valorAnlEmpenhoAnt";
    }
    
    //FONTE LIQUIDACOES ANTERIORES
    liquidacoesAnt = Dados.contabilidade.v1.liquidacoesEmpenhos;
    camposLiquidacoesAnt = "valor";
    criteriosLiquidacoesAnt = "data <= $vDataAnulacao and empenho.id = $vIdEmpenho";
    liquidacoesAnt = liquidacoesAnt.busca(campos:camposLiquidacoesAnt, criterio: criteriosLiquidacoesAnt);
    percorrer(liquidacoesAnt){ liquidacoesAnt ->   
      valorLiquidacaoAnt += liquidacoesAnt.valor;
      imprimir "LiqAnt: $valorLiquidacaoAnt";
    }
    
    //FONTE ANULACAO DE LIQUIDACOES
    anlLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    camposAnlLiquidacoes = "liquidacao.empenho.numeroCadastro.numero, anulacao(data, valor)";
    criteriosAnlLiquidacoes = "anulacao.data <= $vDataAnulacao and liquidacao.empenho.id = $vIdEmpenho";
    anlLiquidacoes = anlLiquidacoes.busca(campos: camposAnlLiquidacoes, criterio: criteriosAnlLiquidacoes);
    
    percorrer(anlLiquidacoes){ anlLiquidacao ->         
      valorAnlLiquidacao += anlLiquidacao.anulacao.valor;
      imprimir "AnlLiqAnt: $valorAnlLiquidacao";
    }
    
    // TERCEIRO BLOCO DE INFORMAÇÕES - CREDOR
    se(idCredor != ""){
      fonteEndereco    = Dados.contabilidade.v1.enderecos;
      camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
      criterioEndereco = "credor.id = $idCredor"
      
      enderecos      = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco, primeiro: true);
      imprimir enderecos;
      enderecoCredor = "";
      se(enderecos?.logradouro?.nome != nulo){
        enderecoCredor = (enderecos?.logradouro?.nome);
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
      
      fonteEmails = Dados.contabilidade.v1.emails;
      
      filtroEmails = "credor.id = $idCredor"
      
      dadosEmails = fonteEmails.busca(criterio: filtroEmails,campos: "email, descricao, principal, credor(id, nome)")
      
      percorrer (dadosEmails) { itemEmails ->
        emailCredor = itemEmails?.email?:"";
        imprimir emailCredor  
      }
    } 
    
    // QUARTO BLOCO DE INFORMAÇÕES
    processoCompra = anlEmpenho.empenho.camposAdicionais?.padrao?.processo_compra?:"";
    modalidade = anlEmpenho.empenho.camposAdicionais.padrao?.modalidade?.descricao?.maiusculo?:"";
    fundamento = anlEmpenho.empenho.camposAdicionais.padrao?.fundamento?.descricao?.maiusculo?:"";
    tipoJustifLicitacao = anlEmpenho.empenho.camposAdicionais?.padrao?.tipo_justif_licitacao?.descricao?.maiusculo?:"";
    tipoJustifContrato = anlEmpenho.empenho.camposAdicionais?.padrao?.tipo_justif_contrato?.descricao?.maiusculo?:"";
    textoJustLicitacao = anlEmpenho.empenho.camposAdicionais?.padrao?.texto_just_licitacao?:"";
    textoJustContrato = anlEmpenho.empenho.camposAdicionais?.padrao?.texto_just_contrato?:"";
    contrato = anlEmpenho.empenho.camposAdicionais?.padrao?.contrato?:"";
    aditivo = anlEmpenho.empenho.camposAdicionais?.padrao?.aditivo?:"";
    
    
    
    // inserindo linha dentro da fonte dinamica
    fonte.inserirLinha([
      numeroAnulacaoEmpenho : numeroAnulacaoEmpenho,
      dataAnulacaoEmpenho : dataAnulacaoEmpenho,
      valorAnulacaoEmpenho : valorAnulacaoEmpenho,
      motivoAnulacaoEmpenho : motivoAnulacaoEmpenho,
      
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
      valorAnlEmpenhoAnt : valorAnlEmpenhoAnt,
      valorLiquidacaoAnt : valorLiquidacaoAnt,
      valorAnlLiquidacao : valorAnlLiquidacao,
      nomeCredor : nomeCredor,
      emailCredor : emailCredor,
      enderecoCredor : enderecoCredor,
      cpfCnpjCredor : cpfCnpjCredor,
      cidadeCredor : cidadeCredor,
      ufCredor : ufCredor,
      telefoneCredor : telefoneCredor,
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
      listaAssinaturas : listaAssinaturas,
    ]);
  }
}
// retornar fonte de dados
retornar fonte