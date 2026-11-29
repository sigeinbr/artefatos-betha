// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// esquema da fonte dinamica

esquema = [ numAnulacao: Esquema.caracter,
           anoAnulacao: Esquema.caracter,
           dataAnulacao: Esquema.caracter,
           valorAnulacao: Esquema.numero,
           valorAnulacaoAnt: Esquema.numero,
           motivoAnulacao: Esquema.caracter,
           valorOrdem: Esquema.numero,
           valorOrdemAnt: Esquema.numero,
           totalPagoEmpenho: Esquema.numero,
           numOrgao: Esquema.caracter,
           orgao: Esquema.caracter,
           numPrograma: Esquema.caracter,
           programa: Esquema.caracter,
           numAcao: Esquema.caracter,
           acao: Esquema.caracter,
           numNatureza: Esquema.caracter,
           natureza: Esquema.caracter,
           numRecurso: Esquema.caracter,
           recurso: Esquema.caracter,
           numFuncao: Esquema.caracter,
           numSubfuncao: Esquema.caracter,
           numEmpenho: Esquema.caracter,
           valorEmpenho: Esquema.numero,
           valorAnulaEmpenho: Esquema.numero,
           numOrdem: Esquema.caracter,
           anoOrdem: Esquema.caracter,
           dataPagamento: Esquema.caracter,
           totalOrdemRet: Esquema.numero,
           totalRetencoesLiquidacao: Esquema.numero,
           valorAnulaOrdem: Esquema.numero,
           totalEmpAnula: Esquema.numero,
           cpfCnpjCredor: Esquema.caracter,
           descricaoCpfCnpjCredor: Esquema.caracter,
           nomeCredor: Esquema.caracter,
           tipoCredor: Esquema.caracter,
           inscricaoEstadualCredor: Esquema.caracter,
           saldoAB: Esquema.numero,
           cidadeCredor: Esquema.caracter,
           bairroCredor: Esquema.caracter,
           enderecoCredor: Esquema.caracter,
           cepCredor: Esquema.caracter,
           numeroCredor: Esquema.caracter,
           ufCredor: Esquema.caracter,
           contaNumero: Esquema.caracter,
           contaDigito: Esquema.caracter,
           agenciaNumero: Esquema.caracter,
           agenciaDigito: Esquema.caracter,
           bancoNumero: Esquema.caracter,
           bancoNome: Esquema.caracter,
           especificacaoEmpenho: Esquema.caracter,
           listaRetencoes: Esquema.lista(Esquema.objeto([ descricao: Esquema.caracter,
                                                         valor: Esquema.numero ])),
           listaRetencoesPag: Esquema.lista(Esquema.objeto([ descricao: Esquema.caracter,
                                                            valor: Esquema.numero ])),
           tipoRecursoEmpenho: Esquema.caracter,
           listaRecursosPagamento: Esquema.lista(Esquema.objeto([ numeroRecurso: Esquema.caracter,
                                                                 descricaoRecurso: Esquema.caracter,
                                                                 valorRecurso: Esquema.numero ])),
           
           contaGeral: Esquema.caracter,
           bancoGeral: Esquema.caracter,
           numeroDocumentoBaixa: Esquema.caracter,
           valorBaixa: Esquema.numero,
           numFuncional: Esquema.caracter,
           organogramaPaiNum: Esquema.caracter,
           organogramaPaiNome: Esquema.caracter,
           cnpjEntidade: Esquema.caracter,
           listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                           cpf: Esquema.caracter,
                                                           funcao: Esquema.caracter,
                                                           complemento: Esquema.caracter ])) ];
// criando a fonte dinamica

fonte = Dados.dinamico.v2.novo(esquema);

// fim do esquema

//Parametros
numEmpenho = "";
valorEmpenho = 0.0;
valorOrdem = 0.0;

listaIdsEmpenhos = parametros.idAnlPagamento.selecionados.valor;
entidade = parametros.entidade?.selecionado?.valor?:nulo;
exercicio = parametros.exercicio?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;
numeroAnulacao = parametros.numeroAnulacao?.selecionados?.valor?:nulo;
dataIni = parametros.data?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;


if(mostraLog){
  imprimir "-----INICIO DOS PARAMETROS-----"
  imprimir "listaIdsEmpenhos: $listaIdsEmpenhos | entidade: $entidade | exercicio: $exercicio | codigoAssinatura: $codigoAssinatura | numeroAnulacao: $numeroAnulacao | dataIni: $dataIni | dataFim: $dataFim |"
  imprimir "-----FIM DOS PARAMETROS-----"
}


if(numeroAnulacao == nulo && (dataIni == nulo || dataFim == nulo) && Integer.valueOf(listaIdsEmpenhos[0]) == 0 ){
  suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou o número de uma ou mais Anulações de pagamento!");
}

ehAnulacao = { idAnul ->
  return dadosPagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(primeiro:true,criterio: "anulacao.id = ${idAnul.split(',')[0]}",campos: "id")?.id?:null
}

ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.  
  // verifica se os parâmeros estão preenchidos.
  
  //if(numerosEmpenhos == nulo || exercicio == nulo || entidade == nulo){
  if((numeroAnulacao == nulo && exercicio == nulo && entidade == nulo ) && ((dataIni == null || dataIni == nulo) || (dataFim == null || dataFim == nulo))){ 
    ehValido = false;
  }
}else{
  listaIdsEmpenhos = listaIdsEmpenhos.join(",");
}

if(mostraLog){ imprimir "ehValido: $ehValido | ehAmbienteSistema: $ehAmbienteSistema" }


if(ehValido){
  
  exercicioAux = "";
  entidadeAux = "";
  listaIdsPagamento = [];
  listaIdsAnulacaoPagamento = [];
  dados = [];
  
  
  
  /* INICIO DA ANULAÇÃO DE PAGAMENTO */
  fonteAnulacaoPagamento = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
  camposAnulacaoPagamento = "id, valorAnulacaoBaixa, proprietario, restoPagar, valorTotalRetencao, numeroCadastro.numero, anulacao(id,data,valor,motivo),anulacao.entidade.id,"
  camposAnulacaoPagamento += " pagamento.id, anulacao.entidade(id,nome), anulacao.exercicio.ano, baixa(contaBancariaEntidade(conta(digito, numero, banco(numeroBanco, nome))))";
    
  if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
    if(numeroAnulacao != nulo){
      numeroAnulacaoPagamento = utilitarios.numeracaoDocumentosLotes(numeroAnulacao)
      criterioAnulacaoPagamento = "$numeroAnulacaoPagamento"
    }else{
      dataIni = dataIni.formatar('yyyy-MM-dd')
      dataFim = dataFim.formatar('yyyy-MM-dd')
      criterioAnulacaoPagamento = "(anulacao.data >= $dataIni and anulacao.data <= $dataFim)"
    }
    if(exercicio != nulo){
      criterioAnulacaoPagamento += " and anulacao.exercicio.ano = $exercicio"
    }
    if(entidade != nulo){
      criterioAnulacaoPagamento += " and anulacao.entidade.id in ($entidade)"
    }
  }else{
    // criterioAnulacaoPagamento = "pagamento.id in ($listaIdsEmpenhos)";
    //criterioAnulacaoPagamento = "anulacao.id in ($listaIdsEmpenhos)";
    if(ehAnulacao(listaIdsEmpenhos)){    
      criterioAnulacaoPagamento = "anulacao.id in ($listaIdsEmpenhos)";
    }else{
      criterioAnulacaoPagamento = "pagamento.id in ($listaIdsEmpenhos)";
    }
  }
  
  
  if(mostraLog){ imprimir "criterioAnulacaoPagamento: $criterioAnulacaoPagamento" }
  
  
  // OBTENDO OS PARAMETROS ORCAMENTARIOS
  dadosAnulacaoPagamento = fonteAnulacaoPagamento.busca(campos: camposAnulacaoPagamento,
                                                        criterio: criterioAnulacaoPagamento );
  
  percorrer(dadosAnulacaoPagamento){ anlPagamento ->
    
    exercicioAux = anlPagamento.anulacao.exercicio.ano;
    entidadeAux = anlPagamento.anulacao.entidade.id
    if (!entidade){entidade = anlPagamento.anulacao.entidade.id }
    
    //exercicioAux = fonteAnulacaoPagamento.busca(campos:"anulacao.exercicio.ano", criterio: "id in (348882,348879)", primeiro:true)
    
    if(mostraLog){ imprimir "exercicioAux: $exercicioAux" }
    
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
    
    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
        idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          
          // pegando as formatações das mascaras de configurações do sistema
          marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    
    marcaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
    marcaraRecurso = utilitarios.formatacaoMascara(idRecurso);
    
    // @CON-144260 - contaGeral e bancoGeral agora são calculados por anulação no percorrer abaixo
    
    parar();
  }
  // FIM DOS PARAMETROS ORCAMENTARIOS
  
  percorrer(dadosAnulacaoPagamento){ anlPgto ->
    
    listaIdsPagamento = [];
    
    if(mostraLog){ imprimir "anlPgto: $anlPgto" }
    
    valorOrdem = 0.0;
    valorAnulacaoAnt = 0.0;
    
    numAnulacao    = anlPgto.numeroCadastro.numero;
    anoAnulacao    = anlPgto.anulacao.exercicio.ano;
    dataAnulacao   = anlPgto.anulacao.data;
    dataRegistro   = anlPgto.anulacao.data;
    valorAnulacao  = anlPgto.anulacao.valor;
    motivoAnulacao = anlPgto.anulacao.motivo;
    
    // @CON-144260 - contaGeral e bancoGeral vêm da baixa de CADA anulação
    // (antes eram lidos só do 1º registro da busca, o que trazia a conta errada na emissão por período)
    contaGeral = "";
    bancoGeral = "";
    contaBaixa = anlPgto.baixa?.contaBancariaEntidade?.conta;
    if(contaBaixa?.numero){
      contaGeral = "" + contaBaixa.numero;
      if(contaBaixa.digito){
        contaGeral += " - $contaBaixa.digito";
      }
    }
    if(contaBaixa?.banco?.nome){
      bancoGeral = "$contaBaixa.banco.numeroBanco - $contaBaixa.banco.nome";
    }
    
    
    fontePagamentos = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
    
    camposFonte = "pagamento.empenho.despesa.organograma(numero,descricao), pagamento.empenho.despesa.organograma.organogramaPai(numero,descricao),"
    camposFonte += " pagamento.empenho.despesa.funcao.numero, pagamento.empenho.despesa.subfuncao.numero, pagamento.empenho.despesa.programa(numero,descricao),"
    camposFonte += " pagamento.empenho.despesa.acao(numero,descricao), pagamento.empenho.despesa.natureza(numero,descricao), pagamento.empenho.recursoVinculo.recurso(numero,descricao),"
    camposFonte += " pagamento.numeroCadastro.numero, pagamento.exercicio.ano, pagamento.entidade(id,nome,cnpj), pagamento(id,data), liquidacao(id,especificacao),"
    camposFonte += " valor, pagamento.empenho(id,valor,especificacao), pagamento.empenho.numeroCadastro.numero, pagamento.empenho.credor(id,nome,tipo,inscricaoEstadual),"
    camposFonte += " pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj, pagamento.empenho.credor.credorFisica.pessoaFisica(rg,cpf),"
    camposFonte += " pagamento.empenho.recursoVinculo.recurso.tipo, pagamento.baixa.contaBancariaEntidade.conta(numero,digito),"
    camposFonte += " pagamento.baixa.contaBancariaEntidade.conta.banco(numeroBanco,nome), pagamento.baixa.contaBancariaCredor.conta.numero,"
    camposFonte += " pagamento.baixa.contaBancariaCredor.conta.banco(numeroBanco,nome), pagamento.baixa(numeroDocumento,valor),"
    camposFonte += " pagamento.empenho.identificador, pagamento.empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),"
    camposFonte += " pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf), pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposFonte += " pagamento.empenho.divida.credor(id,nome,tipo,inscricaoEstadual), pagamento.empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),"
    camposFonte += " pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj, pagamento.empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),"
    camposFonte += " pagamento.empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf), pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposFonte += " pagamento.empenho.recursoVinculoDetalhamento.recurso(tipo,descricao,numero)";
    
    criterioFonte = "pagamento.entidade.id = $entidade and pagamento.id in ($anlPgto.pagamento.id)"
    
    ordenacaoFonte = "pagamento.entidade.id, pagamento.exercicio.ano, pagamento.numeroCadastro.numero";
    
    if(mostraLog){ imprimir "criterioFontePagamentoVinculo: $criterioFonte" }
    
    dadosPagamentos = fontePagamentos.busca(campos: camposFonte,
                                            criterio: criterioFonte,
                                            ordenacao: ordenacaoFonte )
    percorrer(dadosPagamentos){ pgtosEmpenho ->
      
      exercicioAux = pgtosEmpenho.pagamento.exercicio.ano;
      entidadeAux  = pgtosEmpenho.pagamento.entidade.id;
      
      // PEGANDO DADOS DO PAGAMENTO
      idEmpenho            = pgtosEmpenho.pagamento.empenho.id;
      idPagamento          = pgtosEmpenho.pagamento.id;
      organogramaPaiNome   = pgtosEmpenho.pagamento.empenho.despesa.organograma.organogramaPai.descricao;
      orgao                = pgtosEmpenho.pagamento.empenho.despesa.organograma.descricao;
      programa             = pgtosEmpenho.pagamento.empenho.despesa.programa.descricao;
      acao                 = pgtosEmpenho.pagamento.empenho.despesa.acao.descricao;
      natureza             = pgtosEmpenho.pagamento.empenho.despesa.natureza.descricao;
      recurso              = pgtosEmpenho.pagamento?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?:pgtosEmpenho.pagamento.empenho.recursoVinculo.recurso.descricao;
      numOrgao             = utilitarios.formatarCampo(marcaraOrganograma,pgtosEmpenho.pagamento.empenho.despesa.organograma.numero);
      organogramaPaiNum    = utilitarios.formatarCampo(marcaraOrganograma,pgtosEmpenho.pagamento.empenho.despesa.organograma.organogramaPai.numero);
      numeroOrgao          = pgtosEmpenho.pagamento.empenho.despesa.organograma.numero;
      numeroUnidade        = pgtosEmpenho.pagamento.empenho.despesa.organograma.organogramaPai.numero;
      numPrograma          = pgtosEmpenho.pagamento.empenho.despesa.programa.numero;
      numAcao              = pgtosEmpenho.pagamento.empenho.despesa.acao.numero;
      numNatureza          = utilitarios.formatarCampo(marcaraNaturezaDespesa,pgtosEmpenho.pagamento.empenho.despesa.natureza.numero);
      numRecurso           = pgtosEmpenho.pagamento?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(marcaraRecurso,pgtosEmpenho.pagamento.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(marcaraRecurso,pgtosEmpenho.pagamento.empenho.recursoVinculo.recurso.numero);
      numFuncao            = pgtosEmpenho.pagamento.empenho.despesa.funcao.numero;
      numSubfuncao         = pgtosEmpenho.pagamento.empenho.despesa.subfuncao.numero;
      numEmpenho           = ""+pgtosEmpenho.pagamento.empenho.numeroCadastro.numero;
      valorEmpenho         = Numeros.arredonda(pgtosEmpenho.pagamento.empenho.valor,2);
      valorOrdem           = Numeros.arredonda(pgtosEmpenho.pagamento.baixa.valor,2);
      dataPagamento        = pgtosEmpenho.pagamento.data;
      numOrdem             = ""+pgtosEmpenho.pagamento.numeroCadastro.numero;
      anoOrdem             = "" + pgtosEmpenho.pagamento.exercicio.ano;
      // idCredor          = pgtosEmpenho.pagamento.empenho.credor.id;
      // nomeCredor        = pgtosEmpenho.pagamento.empenho.credor.nome;
      tipoCredor           = pgtosEmpenho.pagamento.empenho.credor.tipo;
      tipoRecursoEmpenho   = pgtosEmpenho.pagamento.empenho?.recursoVinculoDetalhamento?.recurso?.tipo?:pgtosEmpenho.pagamento.empenho.recursoVinculo.recurso.tipo;
      numeroDocumentoBaixa = pgtosEmpenho.pagamento.baixa.numeroDocumento;
      valorBaixa           = pgtosEmpenho.pagamento.baixa.valor;
      numFuncional         = numFuncao + "." + numSubfuncao + "." + numAcao;
      cnpjEntidade         = utilitarios.formatacoesUtilitarias("CNPJ",pgtosEmpenho.pagamento.entidade.cnpj);
      
      // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
      idCredor = "";
      
      if(mostraLog){ /* imprimir pgtosEmpenho.pagamento.empenho.identificador*/ }
      
      if(pgtosEmpenho.pagamento.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
        idCredor = pgtosEmpenho.pagamento.empenho.credor.id;
        nomeCredor = pgtosEmpenho.pagamento.empenho.credor.nome;
        if(pgtosEmpenho.pagamento.empenho.credor.tipo == "FISICA"){
          cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf;
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
          descricaoCpfCnpjCredor = "CPF.:";
        }else{ cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
              descricaoCpfCnpjCredor = "CNPJ.:";
             }
        
      }else{
        if(pgtosEmpenho.pagamento.empenho.identificador in ["DIARIA"]){
          idCredor = pgtosEmpenho.pagamento.empenho.diaria.credor.id;
          nomeCredor = pgtosEmpenho.pagamento.empenho.diaria.credor.nome;
          
          if(pgtosEmpenho.pagamento.empenho.diaria.credor.tipo == "FISICA"){
            cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.diaria.credor.credorFisica.pessoaFisica.cpf;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
            descricaoCpfCnpjCredor = "CPF.:";
          }else{ cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj;
                cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                descricaoCpfCnpjCredor = "CNPJ.:";
               }
          
        }else{
          if(pgtosEmpenho.pagamento.empenho.identificador in ["PRECATORIO"]){
            idCredor = pgtosEmpenho.pagamento.empenho.precatorio.credor.id;
            nomeCredor = pgtosEmpenho.pagamento.empenho.precatorio.credor.nome;
            
            if(pgtosEmpenho.pagamento.empenho.precatorio.credor.tipo == "FISICA"){
              cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf;
              cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
              descricaoCpfCnpjCredor = "CPF.:";
            }else{ cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;
                  cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                  descricaoCpfCnpjCredor = "CNPJ.:";
                 }
            
          }else{
            if(pgtosEmpenho.pagamento.empenho.identificador in ["DIVIDA"]){
              idCredor = pgtosEmpenho.pagamento.empenho.divida.credor.id;
              nomeCredor = pgtosEmpenho.pagamento.empenho.divida.credor.nome;
              
              if(pgtosEmpenho.pagamento.empenho.divida.credor.tipo == "FISICA"){
                cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.divida.credor.credorFisica.pessoaFisica.cpf;
                cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
                descricaoCpfCnpjCredor = "CPF.:";
              }else{ cpfCnpjCredor = pgtosEmpenho.pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;
                    cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                    descricaoCpfCnpjCredor = "CNPJ.:";
                   }
            }
          }
        }
      }
      // FIM DA CONDICAO DOS CREDORES
      
      if(mostraLog){ /* imprimir "$idCredor >> $nomeCredor >> $cpfCnpjCredor" */ }
      
      // tipo do recurso do empenho
      if(tipoRecursoEmpenho == "ORDINARIO"){
        tipoRecursoEmpenho = "Ordinário";
      }else{
        tipoRecursoEmpenho = "Vinculado";
      }
      // inscricao estadual
      if(pgtosEmpenho.pagamento.empenho.credor.inscricaoEstadual){
        inscricaoEstadualCredor = "S/ Dados"
      }else{
        inscricaoEstadualCredor = pgtosEmpenho.pagamento.empenho.credor.inscricaoEstadual;
      }
      
      especificacaoEmpenho = "" + pgtosEmpenho.pagamento.empenho.especificacao;
      
      // ANULACOES ANTERIORES
      fonteAnulaPgtosAnt = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
      camposAnulaPgtosAnt = "pagamento.id, valorAnulacaoBaixa";
      criterioAnulaPgtosAnt = "pagamento.id = $pgtosEmpenho.pagamento.id and anulacao.data < " + dataAnulacao.formatar("yyyy-MM-dd");
      
      if(mostraLog){ imprimir "criterioAnulaPgtosAnt: $criterioAnulaPgtosAnt" }
      
      dadosAnulaPgtosAnt = fonteAnulaPgtosAnt.busca(campos: camposAnulaPgtosAnt,
                                                    criterio: criterioAnulaPgtosAnt )
      
      valorAnulaOrdem = 0.0;
      // PERCORRENDO ANULACOES DE PAGAMENTO
      percorrer(dadosAnulaPgtosAnt){ anulaPgtosAnt ->
        
        valorAnulacaoAnt = Numeros.arredonda((valorAnulacaoAnt + anulaPgtosAnt.valorAnulacaoBaixa),2);
        
      }
      // FIM DAS ANULACOES ANTERIORES
      
      // PAGAMENTOS ANTERIORES
      valorOrdemAnt    = 0.0;
      totalPagoEmpenho = 0.0;
      
      fontePgtos = Dados.contabilidade.v1.pagamentosEmpenhos;
      camposPgtos = "id, data, proprietario, restoPagar, valorTotalPagamento, valorTotalRetencao"
      criterioPgtos = "empenho.id = $pgtosEmpenho.pagamento.empenho.id and data < " + dataPagamento.formatar("yyyy-MM-dd");
      
      if(mostraLog){ imprimir "criterioPgtos: $criterioPgtos" }
      
      dadosPgtos = fontePgtos.busca(campos: camposPgtos,
                                    criterio: criterioPgtos )
      
      percorrer(dadosPgtos) { pgtos ->
        
        valorOrdemAnt = Numeros.arredonda((valorOrdemAnt + pgtos.valorTotalPagamento),2);
        
      }
      // FIM PAGAMENTOS ANTERIORES
      
      totalPagoEmpenho = (valorOrdem + valorOrdemAnt)
      
      
      // PERCORRENDO ANULAÇÕES DE EMPENHO
      fonteAnlEmpenho = Dados.contabilidade.v1.anulacoes.empenhos;
      camposAnlEmpenho = "empenho.id, anulacao.valor";
      criterioAnlEmpenho = "empenho.id = $pgtosEmpenho.pagamento.empenho.id";
      valorAnulaEmpenho = 0.0;
      
      if(mostraLog) { imprimir "criterioAnlEmpenho: $criterioAnlEmpenho" }
      
      dadosAnlEmpenho = fonteAnlEmpenho.busca(campos: camposAnlEmpenho,
                                              criterio: criterioAnlEmpenho )
      
      percorrer(dadosAnlEmpenho){ anlEmpenho ->
        
        valorAnulaEmpenho = valorAnulaEmpenho + Numeros.arredonda(anlEmpenho.anulacao.valor,2);
        
      }
      // FIM DAS ANULAÇÕES DE EMPENHOS
      
      // total do empenho - anulação
      totalEmpAnula = Numeros.arredonda((valorEmpenho - valorAnulaEmpenho),2);
      
      // PERCORRENDO RETENCOES DAS LIQUIDAÇÕES 
      fonteRetencaoLiq = Dados.contabilidade.v1.retencoes.liquidacoes;
      camposRetencaoLiq = "liquidacao.id, retencaoVinculo.valor, retencaoVinculo.retencaoExercicio.retencao.descricao";
      criterioRetencaoLiq = "liquidacao.id = $pgtosEmpenho.liquidacao.id";
      
      totalRetencoesLiquidacao = 0.0;
      // cria lista de retencoes
      listaRetencoes = [];
      
      if(mostraLog) { imprimir "criterioRetencaoLiq: $criterioRetencaoLiq" }
      
      dadosRetencaoLiq = fonteRetencaoLiq.busca(campos: camposRetencaoLiq,
                                                criterio: criterioRetencaoLiq )
      
      
      percorrer(dadosRetencaoLiq){ retencaoLiq ->
        
        totalRetencoesLiquidacao = Numeros.arredonda((totalRetencoesLiquidacao + retencaoLiq.retencaoVinculo.valor),2);
        
        listaRetencoes << [ descricao: retencaoLiq.retencaoVinculo.retencaoExercicio.retencao.descricao,
                           valor: Numeros.arredonda(retencaoLiq.retencaoVinculo.valor,2) ]
        
      }
      // FIM PERCORRER RETENCAO DA LIQUIDACAO
      
      
      //PERCORRENDO RETENCOES DOS PAGAMENTOS
      fonteRetencaoPgtos = Dados.contabilidade.v1.retencoes.pagamentos;
      camposRetencaoPgtos = "pagamento(valorTotalRetencao,id), retencaoVinculo.valor, retencaoVinculo.retencaoExercicio.retencao.descricao";
      criterioRetencaoPgtos = "pagamento.id = $pgtosEmpenho.pagamento.id";
      //totalRetencoesPagamentos = 0.0;
      // cria lista de retencoes
      listaRetencoesPag = [];
      
      dadosRetencaoPgtos = fonteRetencaoPgtos.busca(campos: camposRetencaoPgtos,
                                                    criterio: criterioRetencaoPgtos )
      
      
      percorrer(dadosRetencaoPgtos){ retencaoPgtos ->
        
        totalRetencoesLiquidacao = Numeros.arredonda((totalRetencoesLiquidacao + retencaoPgtos.retencaoVinculo.valor),2);
        
        listaRetencoesPag << [ descricao: retencaoPgtos.retencaoVinculo.retencaoExercicio.retencao.descricao,
                              valor: Numeros.arredonda(retencaoPgtos.retencaoVinculo.valor,2) ]
        
      } 
      // FIM PERCORRER RETENCAO DOS PAGAMENTOS
      
      // valor da ordem de pagamento + retencoes
      totalOrdemRet = Numeros.arredonda(((totalRetencoesLiquidacao + valorOrdem) - valorAnulaOrdem),2);
      // saldo A-B
      saldoAB = 0.0;
      saldoAB = Numeros.arredonda((valorEmpenho - totalPagoEmpenho),2);
      
      // PERCORRER ENDERECOS
      fonteEnderecos = Dados.contabilidade.v1.enderecos;
      camposEndereco = "municipio.nome, municipio.uf, municipio.estado.nome, logradouro.nome, logradouro.cep, bairro.nome, numero, credor.id, cep";
      criterioEndereco = "credor.id = $idCredor";
      
      cidadeCredor   = "";
      bairroCredor   = "";
      enderecoCredor = "";
      cepCredor      = "";
      numeroCredor   = "";
      ufCredor       = "";
      
      if(mostraLog){ imprimir "criterioEndereco: $criterioEndereco" }
      
      dadosEndereco = fonteEnderecos.busca(campos: camposEndereco,
                                           criterio: criterioEndereco )
      
      percorrer(dadosEndereco){ endereco ->
        
        cidadeCredor   = "" + endereco.municipio.nome;
        bairroCredor   = "" + endereco.bairro.nome;
        enderecoCredor = "" + endereco.logradouro.nome;
        cepCredor      = "" + endereco.cep;
        numeroCredor   = "" + endereco.numero;
        ufCredor       = "" + endereco.municipio.uf;
        
      }
      // FIM PERCORRER ENDERECO
      
      // PERCORRER CONTAS DO CREDOR
      fonteCtasCredor = Dados.contabilidade.v1.contasBancariasCredores
      camposCtasCredor = "conta.numero,conta.digito,conta.agencia.numeroAgencia,conta.agencia.digitoAgencia,conta.banco.nome,conta.banco.numeroBanco";
      criterioCtasCredor = "credor.id = $idCredor";
      
      contaNumero   = "";
      contaDigito   = "";
      agenciaNumero = "";
      agenciaDigito = "";
      bancoNumero   = "";
      bancoNome     = "";
      
      dadosCtaCredor = fonteCtasCredor.busca(campos: camposCtasCredor,
                                             criterio: criterioCtasCredor )
      
      percorrer(dadosCtaCredor){ ctasCredor ->
        
        contaNumero   = ""+ctasCredor.conta.numero;
        contaDigito   = ""+ctasCredor.conta.digito;
        agenciaNumero = ""+ctasCredor.conta.agencia.numeroAgencia;
        agenciaDigito = ""+ctasCredor.conta.agencia.digitoAgencia;
        bancoNumero   = ""+ctasCredor.conta.banco.numeroBanco;
        bancoNome     = ""+ctasCredor.conta.banco.nome;
        
      }
      // FIM PERCORRER CONTAS DO CREDOR
      
      // PERCORRER RECURSO
      fonteRecursosPgto = Dados.contabilidade.v1.recursos.pagamentos;
      camposRecursosPgto = "recursoVinculo.recurso.numero, recursoVinculo.recurso.descricao, recursoVinculo.valor";
      criterioRecursosPgto = "pagamento.id = $idPagamento";
      
      listaRecursosPagamento = [];
      
      dadosRecursoPgto = fonteRecursosPgto.busca(campos: camposRecursosPgto,
                                                 criterio: criterioRecursosPgto )
      
      percorrer(dadosRecursoPgto){ recursosPgto ->
        
        listaRecursosPagamento << [ numeroRecurso: utilitarios.formatarCampo(marcaraRecurso, recursosPgto.recursoVinculo.recurso.numero),
                                   descricaoRecurso: recursosPgto.recursoVinculo.recurso.descricao,
                                   valorRecurso: Numeros.arredonda(recursosPgto.recursoVinculo.valor,2) ]
        
      }
      // FIM PERCORRER RECURSO
      
      if(mostraLog){
        imprimir "listaRetencoes: " + listaRetencoes
        imprimir "listaRetencoes: " + listaRetencoesPag
      }
      
    }
    
    criterioRegex = ['PAG','ANULA','NOTA']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                                 ehAmbienteSistema, 
                                                 ordemAcertividadeAssinatura,
                                                 criterioRegex) 
    
    if(mostraLog){
      imprimir "Inserindo linha: "
      imprimir "numAnulacao: $numAnulacao | anoAnulacao: $anoAnulacao | dataAnulacao: $dataAnulacao | valorAnulacao: $valorAnulacao | motivoAnulacao: $motivoAnulacao | valorAnulacaoAnt: $valorAnulacaoAnt | valorOrdem: $valorOrdem | valorOrdemAnt: $valorOrdemAnt | numOrgao: $numOrgao | orgao: $orgao |         numPrograma: $numPrograma | programa: $programa |  numAcao: $numAcao | acao: $acao | numNatureza: $numNatureza | natureza: $natureza | numRecurso: $numRecurso | recurso: $recurso | numFuncao: $numFuncao | numSubfuncao: $numSubfuncao | numEmpenho: $numEmpenho | valorEmpenho: $valorEmpenho | valorAnulaEmpenho: $valorAnulaEmpenho | numOrdem: $numOrdem | anoOrdem: $anoOrdem | dataPagamento: $dataPagamento | totalOrdemRet: $totalOrdemRet | totalRetencoesLiquidacao: $totalRetencoesLiquidacao | valorAnulaOrdem: $valorAnulaOrdem | totalEmpAnula: $totalEmpAnula | cpfCnpjCredor: $cpfCnpjCredor | descricaoCpfCnpjCredor: $descricaoCpfCnpjCredor | nomeCredor: $nomeCredor | tipoCredor: $tipoCredor | inscricaoEstadualCredor: $inscricaoEstadualCredor | saldoAB: $saldoAB | cidadeCredor: $cidadeCredor | bairroCredor: $bairroCredor | enderecoCredor: $enderecoCredor | cepCredor: $cepCredor | numeroCredor: $numeroCredor | ufCredor: $ufCredor | contaNumero: $contaNumero | contaDigito: $contaDigito | agenciaNumero: $agenciaNumero | agenciaDigito: $agenciaDigito | bancoNumero: $bancoNumero | bancoNome: $bancoNome | especificacaoEmpenho: $especificacaoEmpenho | listaRetencoes: $listaRetencoes | listaRetencoesPag: $listaRetencoesPag | tipoRecursoEmpenho: $tipoRecursoEmpenho | listaRecursosPagamento: $listaRecursosPagamento | contaGeral: $contaGeral | bancoGeral: $bancoGeral | numeroDocumentoBaixa: $numeroDocumentoBaixa | valorBaixa: $valorBaixa | numFuncional: $numFuncional | organogramaPaiNum: $organogramaPaiNum | organogramaPaiNome: $organogramaPaiNome | cnpjEntidade: $cnpjEntidade | listaAssinaturas: $listaAssinaturas |"
    }
    
    // ADICIONANDO OS DADOS A COLEÇÃO
    dados << [ 
      dataRegistro: dataRegistro,
      numeroOrgao: numeroOrgao,
      numeroUnidade: numeroUnidade,
      idEmpenho: idEmpenho,
      numAnulacao: numAnulacao,
      anoAnulacao: anoAnulacao,
      dataAnulacao: dataAnulacao.format("dd/MM/yyyy"),
      valorAnulacao: valorAnulacao,
      valorAnulacaoAnt: valorAnulacaoAnt,
      motivoAnulacao: motivoAnulacao,
      valorOrdem: valorOrdem,
      valorOrdemAnt: valorOrdemAnt,
      totalPagoEmpenho: totalPagoEmpenho,
      numOrgao: numOrgao,
      orgao: orgao,        
      numPrograma: numPrograma,
      programa: programa, 
      numAcao: numAcao,
      acao: acao,
      numNatureza: numNatureza,
      natureza: natureza,
      numRecurso: numRecurso,
      recurso: recurso,
      numFuncao: numFuncao,
      numSubfuncao: numSubfuncao,
      numEmpenho: numEmpenho,
      valorEmpenho: valorEmpenho,
      valorAnulaEmpenho: valorAnulaEmpenho,
      numOrdem: numOrdem,
      anoOrdem: anoOrdem,
      dataPagamento: dataPagamento.format("dd/MM/yyyy"),
      totalOrdemRet: totalOrdemRet,
      totalRetencoesLiquidacao: totalRetencoesLiquidacao,
      valorAnulaOrdem: valorAnulaOrdem,
      totalEmpAnula: totalEmpAnula,
      cpfCnpjCredor: cpfCnpjCredor,
      descricaoCpfCnpjCredor: descricaoCpfCnpjCredor,
      nomeCredor: nomeCredor,
      tipoCredor: tipoCredor,
      inscricaoEstadualCredor: inscricaoEstadualCredor,
      saldoAB: saldoAB,
      cidadeCredor: cidadeCredor,
      bairroCredor: bairroCredor,
      enderecoCredor: enderecoCredor,
      cepCredor: cepCredor,
      numeroCredor: numeroCredor,
      ufCredor: ufCredor,
      contaNumero: contaNumero,
      contaDigito: contaDigito,
      agenciaNumero: agenciaNumero,
      agenciaDigito: agenciaDigito,
      bancoNumero: bancoNumero,
      bancoNome: bancoNome,
      especificacaoEmpenho: especificacaoEmpenho,
      listaRetencoes: listaRetencoes,
      listaRetencoesPag: listaRetencoesPag,
      tipoRecursoEmpenho: tipoRecursoEmpenho,
      listaRecursosPagamento: listaRecursosPagamento,
      contaGeral: contaGeral,
      bancoGeral: bancoGeral,
      numeroDocumentoBaixa: numeroDocumentoBaixa,
      valorBaixa: valorBaixa,
      numFuncional: numFuncional,
      organogramaPaiNum: organogramaPaiNum,
      organogramaPaiNome: organogramaPaiNome,
      cnpjEntidade: cnpjEntidade,
      listaAssinaturas: listaAssinaturas 
    ]  
    
  }// fechando 1 percorrer
  
  mapaRecursos = [:]
  mascarasRecursos = [:]
  dados.idEmpenho.collate(100).each{ ids ->
    Dados.contabilidade.v1.recursosEmpenhosExercicios.busca(criterio: "empenho.id in (${ids.join(',')})",campos: "exercicio.ano, empenho.id, recurso(descricao, numero, superavitFinanceiro, tipo)").sort{a,b -> a.exercicio.ano <=> b.exercicio.ano}.each{ itemEmpExer ->
      mapaRecursos[itemEmpExer.empenho.id] = [
        exercicioAno: itemEmpExer.exercicio.ano,
        numeroRecurso: itemEmpExer.recurso.numero,
        descricaoRecurso: itemEmpExer.recurso.descricao,
        fonteRecursoEmpenho: itemEmpExer.recurso.tipo == "ORDINARIO"? "Ordinário" : "Vinculado"
      ]
    }
  }
  
  mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
    mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
  }
  
  dados.each{
    
    if(mapaRecursos[it.idEmpenho]){
      mapa = mapaRecursos[it.idEmpenho]
      it['numRecurso'] = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno],mapa.numeroRecurso)
      it['recurso'] = mapa.descricaoRecurso.maiusculo
      it['tipoRecursoEmpenho'] = mapa.fonteRecursoEmpenho
    }
    if(ehAmbienteSistema){
      utilitarios.defineAssinatura(it, ordemAcertividadeAssinatura)
    }
    fonte.inserirLinha(it); 
    
  }
} // FECHANDO CONDICAO ehValido

retornar fonte;