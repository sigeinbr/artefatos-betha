// DESENVOLVIDO POR: JOSÉ VITOR -- DATA:23/01/2019

// COMPONENTES
utilitarios = Scripts.util_tesouraria_cloud_custom.importar();

// INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  dataPagamento : Esquema.caracter,
  numeroPagamento : Esquema.caracter,
  tipoEmpenho: Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  anoProcesso : Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  descricaoOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  descricaoUnidade: Esquema.caracter,
  numeroFuncional: Esquema.caracter,
  descricaoFuncional: Esquema.caracter, 
  numeroAcao: Esquema.caracter,
  descricaoAcao: Esquema.caracter,
  numeroNatureza: Esquema.caracter,
  descricaoNatureza : Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  numeroDespesa : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  tipoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  telefoneCredor : Esquema.caracter,
  bancoNumeroCredor : Esquema.caracter,
  bancoNomeCredor : Esquema.caracter,
  agenciaNumeroCredor : Esquema.caracter,
  agenciaDigitoCredor : Esquema.caracter,
  agenciaNomeCredor : Esquema.caracter,
  contaNumeroCredor : Esquema.caracter,
  contaDigitoCredor : Esquema.caracter,
  especificacao : Esquema.caracter,
  bancoNumeroEntidade : Esquema.caracter,
  bancoNomeEntidade : Esquema.caracter,
  agenciaNumeroEntidade : Esquema.caracter,
  agenciaDigitoEntidade : Esquema.caracter,
  agenciaNomeEntidade : Esquema.caracter,
  contaNumeroEntidade : Esquema.caracter,
  contaDigitoEntidade : Esquema.caracter,
  transacao : Esquema.caracter,
  numeroDocumento : Esquema.caracter,
  valorPagamentoTotal : Esquema.numero,
  listaValoresLiq : Esquema.lista(
    Esquema.objeto([
      numeroLiquidacao : Esquema.caracter,
      valorLiquidacao : Esquema.numero,
      valorPagLiqAnt : Esquema.numero,
      valorAnlLiq : Esquema.numero,
      valorPagamento : Esquema.numero,
      valorRetLiq : Esquema.numero
    ])),
  listaRecursosPagamento : Esquema.lista(
    Esquema.objeto([
      numeroRecurso: Esquema.caracter,
      descricaoRecurso: Esquema.caracter,
      valorRecurso: Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
];
// FONTE DINAMICA
fonte = Dados.dinamico.v2.novo(esquema);

// PARÂMETROS
listaIdsPagamentos = parametros.id.selecionados.valor;
entidade = parametros.entidade?.valor?:nulo;
exercicio = parametros.exercicio?.valor?:0;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $exercicio", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
assinatura = parametros.assinatura?.valor?:"Pagamento";
numeroPagamento = parametros.numeroPagamento?.selecionados?.valor?:nulo;

// MAPAS / LISTAS / VARIAVEIS / CONFIGs
mapaEnderecos = [:];
mapaTelefones = [:];
listaValoresLiq = [];
numEmpenho = "";
valorEmpenho = 0.0;
valorOrdem = 0.0;
valorPagamentoTotal = 0.0;
exercicioAux = "";
entidadeAux = "";

// INICIO DA VERIFICAÇÃO SE É AMBIENTE OU NÃO
ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(listaIdsPagamentos[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(numeroPagamento == nulo || exercicio == 0 || entidade == nulo){
    ehValido = false;
  }senao{
    numeroPagamento = numeroPagamento.unique();
    numeroPagamento	= numeroPagamento.join(",");
  }
}senao{
  listaIdsPagamentos = listaIdsPagamentos.join(",");
}

// INICIO DA FONTE DE ENDERECOS
enderecos = Dados.contabilidade.v1.enderecos
camposEndereco = "municipio.nome,municipio.uf,municipio.estado.nome,logradouro.nome,logradouro.cep,bairro.nome,numero,credor.id,cep"
enderecos = enderecos.busca(campos: camposEndereco);

// INICIO DO PERCORRER DE ENDERECOS
percorrer(enderecos){ endereco -> 
  chaveEnderecos = [
    credorID : endereco.credor.id
  ];
  mapaEnderecos[chaveEnderecos] = [
    enderecoCredor : endereco.logradouro.nome,
    cidadeCredor : endereco.municipio.nome,
    ufCredor : endereco.municipio.uf
  ];
}

// INICIO DA FONTE DE TELEFONES
telefones = Dados.contabilidade.v1.telefones;
camposTelefones = "numero, credor.id, tipo";
criteriosTelefones = "principal = true";
telefones = telefones.busca(campos:camposTelefones, criterio: criteriosTelefones);

// INICIO DO PERCORRER DE TELEFONES
percorrer(telefones){ telefone ->         
  chaveTelefones = [
    credorID : telefone.credor.id
  ];
  mapaTelefones[chaveTelefones] = [
    telefone : telefone.numero,
    telefoneTipo : telefone.tipo
  ];
}

// INICIO DA FONTE DE RECURSOS.PAGAMENTOS
se(ehValido){
  pagEmp = Dados.contabilidade.v1.recursos.pagamentos;
  
  camposPagEmp = "pagamento(id, data, valorTotalPagamento, numeroCadastro.numero, exercicio.ano, entidade.id)";
  camposPagEmp += ", pagamento.empenho(tipo, numeroCadastro.numero, identificador, exercicio.ano)";
  camposPagEmp += ", pagamento.empenho.despesa.organograma.organogramaPai(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.organograma(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.programa(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.funcao(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.subfuncao(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.acao(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.natureza(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.recursoVinculo.recurso(numero, descricao)";
  camposPagEmp += ", pagamento.empenho.despesa.numero";
  camposPagEmp += ", pagamento.empenho.credor(id, nome, tipo)";
  camposPagEmp += ", pagamento.empenho.credor.credorFisica.pessoaFisica.cpf";
  camposPagEmp += ", pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj";
  camposPagEmp += ", pagamento.empenho.diaria.credor(id, nome, tipo)";
  camposPagEmp += ", pagamento.empenho.diaria.credor.credorFisica.pessoaFisica.cpf";
  camposPagEmp += ", pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj";
  camposPagEmp += ", pagamento.empenho.precatorio.credor(id, nome, tipo)";
  camposPagEmp += ", pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf";
  camposPagEmp += ", pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj";
  camposPagEmp += ", pagamento.empenho.divida.credor(id, nome, tipo)";
  camposPagEmp += ", pagamento.empenho.divida.credor.credorFisica.pessoaFisica.cpf";
  camposPagEmp += ", pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj";
  camposPagEmp += ", pagamento.baixa.contaBancariaCredor.conta.banco(numeroBanco, nome)";
  camposPagEmp += ", pagamento.baixa.contaBancariaCredor.conta.agencia(numeroAgencia, digitoAgencia, nome)";
  camposPagEmp += ", pagamento.baixa.contaBancariaCredor.conta(numero, digito)";
  camposPagEmp += ", pagamento.empenho.especificacao";
  camposPagEmp += ", pagamento.baixa.contaBancariaEntidade.conta.banco(numeroBanco, nome)";
  camposPagEmp += ", pagamento.baixa.contaBancariaEntidade.conta.agencia(numeroAgencia, digitoAgencia, nome)";
  camposPagEmp += ", pagamento.baixa.contaBancariaEntidade.conta(numero, digito)";
  camposPagEmp += ", pagamento.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao, pagamento.baixa.numeroDocumento";
  camposPagEmp += ", recursoVinculo.recurso.numero, recursoVinculo.recurso.descricao, recursoVinculo.valor";
  
  se(!ehAmbienteSistema){
    criterioPagEmp = "pagamento.exercicio.ano = $exercicio and pagamento.numeroCadastro.numero in ($numeroPagamento) and pagamento.entidade.id = $entidade";
  }senao{
    criterioPagEmp = "pagamento.id in ($listaIdsPagamentos)";
  }
  ordenacaoPagEmp = "pagamento.entidade.id, pagamento.exercicio.ano, pagamento.numeroCadastro.numero";
  pagEmp = pagEmp.busca(campos: camposPagEmp, criterio: criterioPagEmp, ordenacao:ordenacaoPagEmp);
  
  //INICIO DO PERCORRER DA FONTE RECURSOS.PAGAMENTOS
  percorrer(pagEmp){ pagEmp ->
    exercicioAux = pagEmp.pagamento.exercicio.ano
    entidadeAux = pagEmp.pagamento.entidade.id;
    numeroPagamentoAux = pagEmp.pagamento.numeroCadastro.numero;
    dataPagamentoAux = pagEmp.pagamento.data.formatar("yyyy-MM-dd");
    idPagamentoAux = pagEmp.pagamento.id;
    
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
    
    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
        idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          
          // pegando as formatações das mascaras de configurações do sistema
          marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
    marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
    
    // DADOS DA DOTAÇÃO 
    dataPagamento		= pagEmp.pagamento.data.formatar("dd/MM/yyyy");
    numeroPagamento		= pagEmp.pagamento.numeroCadastro.numero + "/" + pagEmp.pagamento.exercicio.ano;
    tipoEmpenho 		= pagEmp.pagamento.empenho.tipo;
    numeroEmpenho		= pagEmp.pagamento.empenho.numeroCadastro.numero + "/" + pagEmp.pagamento.empenho.exercicio.ano;
    numeroOrgao 		= utilitarios.formatarCampo(marcaraOrganograma, pagEmp.pagamento.empenho.despesa.organograma.organogramaPai.numero);
    descricaoOrgao 		= pagEmp.pagamento.empenho.despesa.organograma.organogramaPai.descricao;
    numeroUnidade 		= utilitarios.formatarCampo(marcaraOrganograma, pagEmp.pagamento.empenho.despesa.organograma.numero);
    descricaoUnidade	= pagEmp.pagamento.empenho.despesa.organograma.descricao;
    numeroFuncional 	= pagEmp.pagamento.empenho.despesa.funcao.numero + "." + pagEmp.pagamento.empenho.despesa.subfuncao.numero + "." + pagEmp.pagamento.empenho.despesa.programa.numero; 
    descricaoFuncional 	= pagEmp.pagamento.empenho.despesa.programa.descricao;
    numeroAcao 			= pagEmp.pagamento.empenho.despesa.acao.numero;
    descricaoAcao 		= pagEmp.pagamento.empenho.despesa.acao.descricao;
    numeroNatureza		= utilitarios.formatarCampo(marcaraNaturezaDespesa, pagEmp.pagamento.empenho.despesa.natureza.numero);
    descricaoNatureza 	= pagEmp.pagamento.empenho.despesa.natureza.descricao;
    numeroRecurso	    = utilitarios.formatarCampo(marcaraRecurso, pagEmp.pagamento.empenho.recursoVinculo.recurso.numero);
    descricaoRecurso 	= pagEmp.pagamento.empenho.recursoVinculo.recurso.descricao;

    // DADOS DO CREDOR
    se(pagEmp.pagamento.empenho.identificador in ["FOLHA","CREDOR", "CONVENIO", "ADIANTAMENTO", "PROCESSO", "CONTRATO"]){
      idCredor = pagEmp.pagamento.empenho.credor.id;
      nomeCredor = pagEmp.pagamento.empenho.credor.nome;
      tipoCredor = pagEmp.pagamento.empenho.credor.tipo;
      cpfCnpjCredor = pagEmp.pagamento.empenho.credor.credorFisica?.pessoaFisica?.cpf?:pagEmp.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
    }senao{
      se(pagEmp.pagamento.empenho.identificador in ["DIARIA"]){
        idCredor = pagEmp.pagamento.empenho.diaria.credor.id;
        nomeCredor = pagEmp.pagamento.empenho.diaria.credor.nome;
        tipoCredor = pagEmp.pagamento.empenho.diaria.credor.tipo;
        cpfCnpjCredor = pagEmp.pagamento.empenho.diaria.credor.credorFisica?.pessoaFisica?.cpf?:pagEmp.pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj;
      }senao{
        se(pagEmp.pagamento.empenho.identificador in ["PRECATORIO"]){
          idCredor = pagEmp.pagamento.empenho.precatorio.credor.id;
          nomeCredor = pagEmp.pagamento.empenho.precatorio.credor.nome;
          tipoCredor = pagEmp.pagamento.empenho.precatorio.credor.tipo;
          cpfCnpjCredor = pagEmp.pagamento.empenho.precatorio.credor.credorFisica?.pessoaFisica?.cpf?:pagEmp.pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;  
        }senao{
          se(pagEmp.pagamento.empenho.identificador in ["DIVIDA"]){
            idCredor = pagEmp.pagamento.empenho.divida.credor.id;
            nomeCredor = pagEmp.pagamento.empenho.divida.credor.nome;
            tipoCredor = pagEmp.pagamento.empenho.divida.credor.tipo;
            cpfCnpjCredor = pagEmp.pagamento.empenho.divida.credor.credorFisica?.pessoaFisica?.cpf?:pagEmp.pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;        
          }
        }
      }
    }

    enderecoCredor = mapaEnderecos[[credorID:idCredor]]?.enderecoCredor?:"";
    cidadeCredor = mapaEnderecos[[credorID:idCredor]]?.cidadeCredor?:"";
    ufCredor = mapaEnderecos[[credorID:idCredor]]?.ufCredor?:"";
    telefoneCredor = utilitarios.formatacoesUtilitarias("TELEFONE", mapaTelefones[[credorID:idCredor]]?.telefone?:""); 
    
    // DADOS BANCARIOS CREDOR 
    bancoNumeroCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.banco.numeroBanco;
    bancoNomeCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.banco.nome;
    agenciaNumeroCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.agencia.numeroAgencia;
    agenciaDigitoCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.agencia.digitoAgencia;
    agenciaNomeCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.agencia.nome;
    contaNumeroCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.numero;
    contaDigitoCredor = pagEmp.pagamento.baixa.contaBancariaCredor.conta.digito;
    
    // DADOS BANCARIOS ENTIDADE 
    bancoNumeroEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco;
    bancoNomeEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.banco.nome;
    agenciaNumeroEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia;
    agenciaDigitoEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia;
    agenciaNomeEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.agencia.nome; 
    contaNumeroEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.numero; 
    contaDigitoEntidade = pagEmp.pagamento.baixa.contaBancariaEntidade.conta.digito;
    
    // DADOS DA BAIXA
    especificacao = pagEmp.pagamento.empenho.especificacao;
    transacao = pagEmp.pagamento.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
    numeroDocumento = pagEmp.pagamento.baixa.numeroDocumento;
    
    numeroDespesa = pagEmp.pagamento.empenho.despesa.numero;
    
    // DADOS DO RECURSO
    listaRecursosPagamento = [];
    listaRecursosPagamento << [
      numeroRecurso : pagEmp.recursoVinculo.recurso.numero,
      descricaoRecurso : pagEmp.recursoVinculo.recurso.descricao,
      valorRecurso : pagEmp.recursoVinculo.valor
    ];
    
    // INICIO DA FONTE DE ASSINATURAS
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
    
    // INICIO DO PERCORRER DE ASSINATURAS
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
    
    //INICIO DA FONTE DE PAGAMENTOS VINCULOS LIQUIDACOES
    pagLiq = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
    camposPagLiq = "valor, liquidacao.empenho.camposAdicionais.padrao(processo_desp, ano_processo_desp)";
    camposPagLiq += ", liquidacao.camposAdicionais.padrao(processo_desp, ano_processo_desp)";
    camposPagLiq += ", liquidacao(id, data, valor, numeroCadastro.numero, exercicio.ano)";
    
    se(!ehAmbienteSistema){
      criterioPagLiq = "pagamento.id = $idPagamentoAux";
    }senao{
      criterioPagLiq = "pagamento.id in ($listaIdsPagamentos)";
    }
    imprimir "Criterio PagLiq(339): " + criterioPagLiq
    pagLiq = pagLiq.busca(campos: camposPagLiq, criterio: criterioPagLiq);
    
    //INICIO DO PERCORRER DE DA FONTE PAGAMENTOS VINCULOS LIQUIDACOES
    percorrer(pagLiq){ pagLiq ->
      idLiquidacaoAux = pagLiq.liquidacao.id;
      dataLiquidacaoAux = pagLiq.liquidacao.data.formatar("yyyy-MM-dd");
      
      valorLiquidacao = pagLiq.liquidacao.valor;
      numeroProcesso = pagLiq.liquidacao?.camposAdicionais?.padrao?.processo_desp?:pagLiq.liquidacao?.empenho?.camposAdicionais?.padrao?.processo_desp?:"";
      anoProcesso = pagLiq.liquidacao?.camposAdicionais?.padrao?.ano_processo_desp?:pagLiq.liquidacao?.empenho?.camposAdicionais?.padrao?.ano_processo_desp?:"";
      
      //INICIO DA FONTE PARA PAGAMENTOS DE LIQUIDACOES ANTERIORES
      pagLiqAnt = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes; 
      camposPagLiqAnt = "pagamento.id, valor";
      se(!ehAmbienteSistema){
        criterioPagLiqAnt = "liquidacao.id = $idLiquidacaoAux and entidade.id = $entidade and pagamento.data <= $dataPagamentoAux and (pagamento.numeroCadastro.numero < $numeroPagamentoAux and pagamento.exercicio.ano = $exercicio or pagamento.exercicio.ano < $exercicio)";
      }senao{
        criterioPagLiqAnt = "liquidacao.id = $idLiquidacaoAux and pagamento.data <= $dataPagamentoAux and (pagamento.numeroCadastro.numero < $numeroPagamentoAux and pagamento.exercicio.ano = $exercicioAux or pagamento.exercicio.ano < $exercicioAux)";
      }
      imprimir "Criterio PagLiqAnt (355): " + criterioPagLiqAnt;
      pagLiqAnt = pagLiqAnt.busca(campos:camposPagLiqAnt, criterio:criterioPagLiqAnt);
      
      valorPagLiqAnt = 0;
      percorrer(pagLiqAnt){ pagLiqAnt ->
        valorPagLiqAnt = pagLiqAnt.valor;
      }
      
      //INICIO DA FONTE PARA ANULACOES DE LIQUIDACOES
      anlLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
      camposAnlLiquidacoes = "liquidacao.empenho.numeroCadastro.numero, anulacao(data, valor)";
      criteriosAnlLiquidacoes = "liquidacao.id = $idLiquidacaoAux and anulacao.data < $dataPagamentoAux";
      anlLiquidacoes = anlLiquidacoes.busca(campos:camposAnlLiquidacoes, criterio: criteriosAnlLiquidacoes);
      
      valorAnlLiq = 0;
      percorrer(anlLiquidacoes){ anlLiquidacao -> 
        valorAnlLiq = anlLiquidacao.anulacao.valor;    
      }
      
      //INICIO DA FONTE PARA RETENCOES DE LIQUIDACOES
      retLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
      camposRetLiquidacoes = "retencaoVinculo.valor";
      criteriosRetLiquidacoes = "liquidacao.id = $idLiquidacaoAux";
      retLiquidacoes = retLiquidacoes.busca(campos:camposRetLiquidacoes, criterio: criteriosRetLiquidacoes);
      
      valorRetLiq = 0;
      percorrer(retLiquidacoes){ retLiquidacao -> 
        valorRetLiq += retLiquidacao.retencaoVinculo.valor;    
      }
      
      valorPagamento = pagLiq.valor;
      
      listaValoresLiq << [
        numeroLiquidacao : pagLiq.liquidacao.numeroCadastro.numero + "/" + pagLiq.liquidacao.exercicio.ano,
        valorLiquidacao : valorLiquidacao,
        valorPagLiqAnt : valorPagLiqAnt,
        valorAnlLiq : valorAnlLiq,
        valorPagamento : valorPagamento,
        valorRetLiq : valorRetLiq
      ]
    }
    
    valorPagamentoTotal += pagEmp.pagamento.valorTotalPagamento;
    
    
    fonte.inserirLinha(
      dataPagamento : dataPagamento,
      numeroPagamento : numeroPagamento,
      tipoEmpenho : tipoEmpenho,
      numeroEmpenho : numeroEmpenho,
      numeroProcesso : numeroProcesso,
      anoProcesso : anoProcesso,
      numeroOrgao : numeroOrgao,
      descricaoOrgao : descricaoOrgao, 
      numeroUnidade : numeroUnidade,
      descricaoUnidade : descricaoUnidade,
      numeroFuncional : numeroFuncional,
      descricaoFuncional : descricaoFuncional, 
      numeroAcao : numeroAcao,
      descricaoAcao : descricaoAcao,
      numeroNatureza : numeroNatureza,
      descricaoNatureza : descricaoNatureza,
      numeroRecurso : numeroRecurso,
      descricaoRecurso : descricaoRecurso,
      numeroDespesa : numeroDespesa,
      valorPagamento : valorPagamento,
      nomeCredor : nomeCredor,
      tipoCredor : tipoCredor,
      cpfCnpjCredor : cpfCnpjCredor,
      enderecoCredor : enderecoCredor,
      cidadeCredor : cidadeCredor,
      ufCredor : ufCredor,
      telefoneCredor : telefoneCredor,
      bancoNumeroCredor : bancoNumeroCredor,
      bancoNomeCredor : bancoNomeCredor,
      agenciaNumeroCredor : agenciaNumeroCredor,
      agenciaDigitoCredor : agenciaDigitoCredor,
      agenciaNomeCredor : agenciaNomeCredor,
      contaNumeroCredor : contaNumeroCredor,
      contaDigitoCredor : contaDigitoCredor,
      especificacao : especificacao,
      bancoNumeroEntidade : bancoNumeroEntidade,
      bancoNomeEntidade : bancoNomeEntidade,
      agenciaNumeroEntidade : agenciaNumeroEntidade,
      agenciaDigitoEntidade : agenciaDigitoEntidade,
      agenciaNomeEntidade : agenciaNomeEntidade,
      contaNumeroEntidade : contaNumeroEntidade,
      contaDigitoEntidade : contaDigitoEntidade,
      transacao : transacao,
      numeroDocumento : numeroDocumento,
      valorPagamentoTotal : valorPagamentoTotal,
      listaValoresLiq : listaValoresLiq,
      listaRecursosPagamento : listaRecursosPagamento,
      listaAssinaturas : listaAssinaturas,
    );  
  } 
}
retornar fonte;