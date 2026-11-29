utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  subElemento: Esquema.caracter,
  
  idEmpenho: Esquema.caracter,
  identificadorEmpenho: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  tipoEmpenho: Esquema.caracter,
  valorEmpenho: Esquema.numero,
  dataEmpenho: Esquema.caracter,
  numDespesa: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descDespesa: Esquema.caracter,
  descSubElemento: Esquema.caracter,
  numOrgao: Esquema.caracter,
  descOrgao: Esquema.caracter,
  numUnidade: Esquema.caracter,
  descUnidade: Esquema.caracter,
  numSubUnidade: Esquema.caracter,
  descSubUnidade: Esquema.caracter,
  numRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  numAtividade: Esquema.caracter,
  descAtividade: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  cpfCnpjCredor: Esquema.caracter,
  banco: Esquema.caracter,
  agencia: Esquema.caracter,
  conta: Esquema.caracter,
  tipoConta: Esquema.caracter,
  enderecoCredor: Esquema.caracter,
  cidadeCredor: Esquema.caracter,
  ufCredor: Esquema.caracter,
  tipoLogradouro: Esquema.caracter,
  telefone: Esquema.caracter,

  listaLiquidacoes: Esquema.objeto([
    idLiquidacao: Esquema.caracter,
    numeroLiquidacao: Esquema.caracter,
    dataLiquidacao: Esquema.caracter,
    valorTotalLiquidacao: Esquema.numero,
    valorDescontoLiquidacao: Esquema.numero,
    valorLiquidoLiquidacao: Esquema.numero,    
    listaRetencoesLiquidacao: Esquema.objeto([
      descricaoRetencao: Esquema.caracter,
      valorRetencao: Esquema.numero,
      valorAnuladoRetencao: Esquema.numero,
      valorSaldoRetencao: Esquema.numero
    ])
  ]),
  
  
  listaPagamentos: Esquema.objeto([
    idPagamento: Esquema.caracter,
    numeroPagamento: Esquema.caracter,
    dataPagamento: Esquema.caracter,
    valorTotalPagamento: Esquema.numero,
    valorDescontoPagamento: Esquema.numero,
    valorLiquidoPagamento: Esquema.numero,
    listaRetencoesPagamento: Esquema.objeto([
      descricaoRetencao: Esquema.caracter,
      valorRetencao: Esquema.numero,
      valorAnuladoRetencao: Esquema.numero,
      valorSaldoRetencao: Esquema.numero
    ])
  ]),
  
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  
  siaficIdentificacao: Esquema.caracter,   
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteEmpenhos = Dados.contabilidade.v1.empenhos;
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
fonteRetencoesLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
fonteRetencoesPagamentos = Dados.contabilidade.v1.retencoes.pagamentos;
fonteParametrosOrcamentarios = Dados.contabilidade.v1.parametrosOrcamentarios;
fonteAnulacoesRetencoesPagamentos = Dados.contabilidade.v1.retencoes.anulacoes.pagamentos;
fonteAnulacoesRetencoesLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
fonteAnulacoesPagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
fonteAnulacoesLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
fonteAnulacoesEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
fonteEndereco = Dados.contabilidade.v1.enderecos;
fonteContaCredor = Dados.contabilidade.v1.contasBancariasCredores;
fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;


//Parâmetros
listaIdsEmpenhos = parametros.id.selecionados.valor
pEmpenhos = parametros.pEmpenhos.selecionados.valor
pAssinatura = parametros.pAssinatura.valor
pExercicio = parametros.pExercicio.valor ?: Datas.hoje().ano
pEntidade  = parametros.pEntidade.valor
pDataInicial = parametros.pDataInicial.valor?.format('yyyy-MM-dd')
pDataFinal = parametros.pDataFinal.valor?.format('yyyy-MM-dd')

ehCadastro = true;
if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
  ehCadastro = false; 
}

if(!ehCadastro && (!pEntidade || (!pEmpenhos && !pDataInicial && !pDataFinal))){
  suspender("Para emissão deste relatório deve ser informado uma entidade e um intervalo de datas ou o número de um ou mais empenhos!");
}

estagioEfetivacaoRetencao = fonteParametrosOrcamentarios.busca(criterio: "exercicio.ano = $pExercicio",campos: "estagioEfetivacaoRetencao").collect{ it.estagioEfetivacaoRetencao }[0]

configuracoesOrcamentarias = utilitarios.configuracoesCloud(pExercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso); 


fonteNivelNaturezaDespesa = Dados.contabilidade.v1.nivelNaturezaDespesa;
nivelNaturezaDespesaSubElemento = fonteNivelNaturezaDespesa.busca(criterio: "configuracao.id = $idNaturezaDespesa.id and descricao like '%elemento%'", campos: "nivel", parametros: [limit:1]).collect{ it.nivel }[0]

listaAssinaturas = [] 
ordemAcertividadeAssinatura = [:]

criterioRegex = ['EMP','FOLHA','PAGAM']
listaAssinaturas = utilitarios.getAssinatura(pAssinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex) 


if(!ehCadastro){
  
  if(pEmpenhos){
    numerosEmpenhos = utilitarios.numeracaoDocumentosLotes(pEmpenhos);  
    criterioEmpenhos = "$numerosEmpenhos and exercicio.ano = $pExercicio and entidade.id = $pEntidade"
  }else{
    criterioEmpenhos = "entidade.id = $pEntidade and data >= $pDataInicial and data <= $pDataFinal"
  }
  
  criterioEmpenhos += " and estadoCadastro.pronto = true"
  
}else{
  criterioEmpenhos = "id in (${listaIdsEmpenhos.join(', ')})"
}


camposEmpenhos = "natureza(descricao, numero), recursoVinculo(recurso(id, numero, descricao)), id, identificador, numero, tipo, valor, data, despesa(natureza(id, numero, descricao, naturezaDespesaPai(id, numero, descricao, naturezaDespesaPai(id, numero, descricao))), parametroOrcamentario(configRecurso(id, descricao), configOrganograma(id)), programa(numero, descricao), acao(numero, descricao), organograma(id, numero, descricao, organogramaPai(id, numero, descricao, organogramaPai(id, numero, descricao))), funcao(numero, descricao), subfuncao(numero, descricao), numero), credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(responsavel(telefonePrincipal(numero, descricao), enderecoPrincipal(principal, descricao, logradouro(nome, cep), bairro(nome), municipio(nome, uf))), pessoaJuridica(cnpj))), contaBancariaCredor(conta(banco(nome, numeroBanco), agencia(numeroAgencia, digitoAgencia), numero, digito))"

dadosEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: criterioEmpenhos).collect{ it }

idsCredores = dadosEmpenhos.credor.id
idsEmpenhos = dadosEmpenhos.id

mapEnderecos = [:]
mapaTelefones = [:]
mapEmpenhos = [:]

idsCredores.unique().collate(200).each{ idCredor ->
  fonteEndereco = fonteEndereco.busca(campos: "credor(id), municipio(nome, estado(nome, uf)), logradouro(nome,cep, tipo(abreviatura)), numero", criterio: "credor.id in (${idCredor.join(', ')})").each{ enderecos ->
    
    chave = enderecos.credor.id
    
    mapEnderecos[chave] = [
      enderecoCredor: enderecos.logradouro.nome + " - " + enderecos.numero,
      cidadeCredor: enderecos.municipio.nome,
      ufCredor: enderecos.municipio.estado.uf,
      tipoLogradouro: enderecos.logradouro.tipo.abreviatura
    ]
  }
    
  fonteTelefoneCredor = fonteTelefoneCredor.busca(campos: "tipo, numero, principal, credor(id)", criterio: "credor.id in (${idCredor.join(', ')}) and (principal = true or principal is null)").each{ telefoneCredor ->
    
    chave = telefoneCredor.credor.id
    
    mapaTelefones[chave] = utilitarios.formatacoesUtilitarias("TELEFONE", telefoneCredor.numero)
  }
}

mapPagamentosAnulados = [:]
mapLiquidacoesAnuladas = [:]
mapPagamentosEmpenhos = [:]
mapLiquidacoesEmpenhos = [:]
mapRetencoesAnuladas = [:]
mapRetencoesPagamentos = [:]
mapRetencoesLiquidacoes = [:]

idsEmpenhos.unique().collate(200).each{ idEmpenho ->
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: "empenho(id), numeroCadastro(numero), id, data, valorTotalPagamento", criterio: "empenho.id in (${idEmpenho.join(', ')})").collect{ it }
  idsPagamentosEmpenhos = dadosPagamentosEmpenhos.id
  
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: "empenho.id in (${idEmpenho.join(', ')})", campos: "empenho(id), id, data, valor, numeroCadastro(numero)").collect{ it }
  idsLiquidacoesEmpenhos = dadosLiquidacoesEmpenhos.id
  
  //PAGAMENTOS EMPENHO
  idsPagamentosEmpenhos.unique().collate(200).each{ idPagamentoEmpenho ->
    
    //RETENÇÕES NO PAGAMENTO
    if(estagioEfetivacaoRetencao == "PAGAMENTO"){
      
      dadosAnulacoesRetencoesPagamentos = fonteAnulacoesRetencoesPagamentos.busca(criterio: "anulacao.pagamento.id in (${idPagamentoEmpenho.join(', ')})", campos: "anulacao(pagamento(id)), retencaoVinculo(vinculoOrigem(valor), retencaoExercicio(retencao(id)), valor)").each{ itemAnulacoesRetencoesPagamentos ->
        
        chave = [
          idPagamento: itemAnulacoesRetencoesPagamentos.anulacao.pagamento.id,
          idRetencao: itemAnulacoesRetencoesPagamentos.retencaoVinculo.retencaoExercicio.retencao.id
        ]
        
        if(!mapRetencoesAnuladas[chave]){
          mapRetencoesAnuladas[chave] = [
            valorAnulado: itemAnulacoesRetencoesPagamentos.retencaoVinculo.valor,
            valorSaldo: itemAnulacoesRetencoesPagamentos.retencaoVinculo.vinculoOrigem.valor - itemAnulacoesRetencoesPagamentos.retencaoVinculo.valor
          ]
        }else{
          mapRetencoesAnuladas[chave]['valorAnulado'] += itemAnulacoesRetencoesPagamentos.retencaoVinculo.valor
          mapRetencoesAnuladas[chave]['valorSaldo'] -= itemAnulacoesRetencoesPagamentos.retencaoVinculo.valor
        }
      }
      
      dadosRetencoesPagamentos = fonteRetencoesPagamentos.busca(campos: "pagamento(id), retencaoVinculo(valor, retencaoExercicio(retencao(id, descricao)))", criterio: "pagamento.id in (${idPagamentoEmpenho.join(', ')})").each{ itemPagamentosEmpenhos ->    
        
        chaveRetencao = [
          idPagamento: itemPagamentosEmpenhos.pagamento.id,
          idRetencao: itemPagamentosEmpenhos.retencaoVinculo.retencaoExercicio.retencao.id
        ]
        
        if(!mapRetencoesAnuladas[chaveRetencao] || (mapRetencoesAnuladas[chaveRetencao] && mapRetencoesAnuladas[chaveRetencao].valorSaldo > 0)){
          
          chave = itemPagamentosEmpenhos.pagamento.id
          
          objRetencosPagamentos = [
              descricaoRetencao: itemPagamentosEmpenhos.retencaoVinculo.retencaoExercicio.retencao.descricao,
              valorRetencao: itemPagamentosEmpenhos.retencaoVinculo.valor,
              valorAnuladoRetencao: !mapRetencoesAnuladas[chaveRetencao] ? 0.00 : mapRetencoesAnuladas[chaveRetencao].valorAnulado,
              valorSaldoRetencao: !mapRetencoesAnuladas[chaveRetencao] ? itemPagamentosEmpenhos.retencaoVinculo.valor : mapRetencoesAnuladas[chaveRetencao].valorSaldo
            ]
          
          
          if(!mapRetencoesPagamentos[chave]){
            mapRetencoesPagamentos[chave] = [objRetencosPagamentos]
          }else{
            mapRetencoesPagamentos[chave] << objRetencosPagamentos
            
            //mapRetencoesPagamentos[chave]['valorRetencao'] += itemPagamentosEmpenhos.retencaoVinculo.valor
            //mapRetencoesPagamentos[chave]['valorSaldo'] += (!mapRetencoesAnuladas[chaveRetencao] ? itemPagamentosEmpenhos.retencaoVinculo.valor : mapRetencoesAnuladas[chaveRetencao].valorSaldo)
            //mapRetencoesPagamentos[chave]['valorAnuladoRetencao'] += (!mapRetencoesAnuladas[chaveRetencao] ? 0.00 : mapRetencoesAnuladas[chaveRetencao].valorAnulado)
          }
        }
      }
    } //FIM RETENÇÕES NO PAGAMENTO
    
    dadosAnulacoesPagamentosEmpenhos = fonteAnulacoesPagamentosEmpenhos.busca(criterio: "pagamento.id in (${idPagamentoEmpenho.join(', ')})", campos: "anulacao(valor), pagamento(valorTotalPagamento, id)").each{ itemAnulacoesPagamentosEmpenhos ->
      
      chave = itemAnulacoesPagamentosEmpenhos.pagamento.id
      
      if(!mapPagamentosAnulados[chave]){
        mapPagamentosAnulados[chave] = [
          valorSaldo: itemAnulacoesPagamentosEmpenhos.pagamento.valorTotalPagamento - itemAnulacoesPagamentosEmpenhos.anulacao.valor
        ]
      }else{
        mapPagamentosAnulados[chave]['valorSaldo'] -= itemAnulacoesPagamentosEmpenhos.anulacao.valor
      }
    }
    
    dadosPagamentosEmpenhos.each{ itemPagamentosEmpenhos ->
      
      if(!mapPagamentosAnulados[itemPagamentosEmpenhos.id] || (mapPagamentosAnulados[itemPagamentosEmpenhos.id] && mapPagamentosAnulados[itemPagamentosEmpenhos.id].valorSaldo > 0)){
        
        chave = itemPagamentosEmpenhos.empenho.id
        chaveRetencao = itemPagamentosEmpenhos.id
        
        objPagamentos = [
          idPagamento: itemPagamentosEmpenhos.id,
          numeroPagamento: itemPagamentosEmpenhos.numeroCadastro.numero,
          dataPagamento: itemPagamentosEmpenhos.data.format("dd/MM/yyyy"),
          valorTotalPagamento: itemPagamentosEmpenhos.valorTotalPagamento,
          valorDescontoPagamento: mapRetencoesPagamentos[chaveRetencao] ? mapRetencoesPagamentos[chaveRetencao].valorRetencao.sum() : 0.00,
          valorLiquidoPagamento: mapPagamentosAnulados[chaveRetencao] ? mapPagamentosAnulados[chaveRetencao].valorSaldo : itemPagamentosEmpenhos.valorTotalPagamento,
          listaRetencoesPagamento: mapRetencoesPagamentos[chaveRetencao] ?: []
        ]
        
        if(!mapPagamentosEmpenhos[chave]){
          mapPagamentosEmpenhos[chave] = [objPagamentos]
        }else{
          mapPagamentosEmpenhos[chave] << objPagamentos
        } 
      } 
    }
  }//FIM PAGAMENTOS EMPENHO
  
  //LIQUIDAÇÕES EMPENHO
  idsLiquidacoesEmpenhos.unique().collate(200).each{ idLiquidacaoEmpenho ->
    
    
    //RETENÇÕES NA LIQUIDAÇÃO
    if(estagioEfetivacaoRetencao == "LIQUIDACAO"){
      
      dadosAnulacoesRetencoesLiquidacoes = fonteAnulacoesRetencoesLiquidacoes.busca(criterio: "anulacao.liquidacao.id in (${idLiquidacaoEmpenho.join(', ')})", campos: "anulacao(liquidacao(id)), retencaoVinculo(vinculoOrigem(valor), retencaoExercicio(retencao(id)), valor)").each{ itemAnulacoesRetencoesLiquidacoes ->
        
        chave = [
          idLiquidacao: itemAnulacoesRetencoesLiquidacoes.anulacao.liquidacao.id,
          idRetencao: itemAnulacoesRetencoesLiquidacoes.retencaoVinculo.retencaoExercicio.retencao.id
        ]
        
        if(!mapRetencoesAnuladas[chave]){
          mapRetencoesAnuladas[chave] = [
            valorAnulado: itemAnulacoesRetencoesLiquidacoes.retencaoVinculo.valor,
            valorSaldo: itemAnulacoesRetencoesLiquidacoes.retencaoVinculo.vinculoOrigem.valor - itemAnulacoesRetencoesLiquidacoes.retencaoVinculo.valor
          ]
        }else{
          mapRetencoesAnuladas[chave]['valorAnulado'] += itemAnulacoesRetencoesLiquidacoes.retencaoVinculo.valor
          mapRetencoesAnuladas[chave]['valorSaldo'] -= itemAnulacoesRetencoesLiquidacoes.retencaoVinculo.valor
        }
      }
      
      dadosRetencoesLiquidacoes = fonteRetencoesLiquidacoes.busca(campos: "liquidacao(id), retencaoVinculo(valor, retencaoExercicio(retencao(id, descricao)))", criterio: "liquidacao.id in (${idLiquidacaoEmpenho.join(', ')})").each{ itemLiquidacoesEmpenhos ->
        
        chaveRetencao = [
          idLiquidacao: itemLiquidacoesEmpenhos.liquidacao.id,
          idRetencao: itemLiquidacoesEmpenhos.retencaoVinculo.retencaoExercicio.retencao.id
        ]
        
        if(!mapRetencoesAnuladas[chaveRetencao] || (mapRetencoesAnuladas[chaveRetencao] && mapRetencoesAnuladas[chaveRetencao].valorSaldo > 0)){
          
          chave = itemLiquidacoesEmpenhos.liquidacao.id
          
          objetoRetencoesLiquidacoes = [
              descricaoRetencao: itemLiquidacoesEmpenhos.retencaoVinculo.retencaoExercicio.retencao.descricao,
              valorRetencao: itemLiquidacoesEmpenhos.retencaoVinculo.valor,
              valorAnuladoRetencao: !mapRetencoesAnuladas[chaveRetencao] ? 0.00 : mapRetencoesAnuladas[chaveRetencao].valorAnulado,
              valorSaldoRetencao: !mapRetencoesAnuladas[chaveRetencao] ? itemLiquidacoesEmpenhos.retencaoVinculo.valor : mapRetencoesAnuladas[chaveRetencao].valorSaldo
            ]
          
          
          if(!mapRetencoesLiquidacoes[chave]){
            mapRetencoesLiquidacoes[chave] = [objetoRetencoesLiquidacoes]
          }else{
            mapRetencoesLiquidacoes[chave] << objetoRetencoesLiquidacoes
            //mapRetencoesLiquidacoes[chave]['valorRetencao'] += itemLiquidacoesEmpenhos.retencaoVinculo.valor
            //mapRetencoesLiquidacoes[chave]['valorSaldo'] += (!mapRetencoesAnuladas[chaveRetencao] ? itemLiquidacoesEmpenhos.retencaoVinculo.valor : mapRetencoesAnuladas[chaveRetencao].valorSaldo)
            //mapRetencoesLiquidacoes[chave]['valorAnuladoRetencao'] += (!mapRetencoesAnuladas[chaveRetencao] ? 0.00 : mapRetencoesAnuladas[chaveRetencao].valorAnulado)
          }
        }
      }
    } //FIM RETENÇÕES NA LIQUIDAÇÃO
    
    
    dadosAnulacoesLiquidacoesEmpenhos = fonteAnulacoesLiquidacoesEmpenhos.busca(criterio: "liquidacao.id in (${idLiquidacaoEmpenho.join(', ')})", campos: "anulacao(valor), liquidacao(valor, id)").each{ itemAnulacoesLiquidacoesEmpenhos ->
      
      chave = itemAnulacoesLiquidacoesEmpenhos.liquidacao.id
      
      if(!mapLiquidacoesAnuladas[chave]){
        mapLiquidacoesAnuladas[chave] = [
          valorSaldo: itemAnulacoesLiquidacoesEmpenhos.liquidacao.valor - itemAnulacoesLiquidacoesEmpenhos.anulacao.valor
        ]
      }else{
        mapLiquidacoesAnuladas[chave]['valorSaldo'] -= itemAnulacoesLiquidacoesEmpenhos.anulacao.valor
      }
    }
    
    dadosLiquidacoesEmpenhos.each{ itemLiquidacoesEmpenhos ->
      
      if(!mapLiquidacoesAnuladas[itemLiquidacoesEmpenhos.id] || (mapLiquidacoesAnuladas[itemLiquidacoesEmpenhos.id] && mapLiquidacoesAnuladas[itemLiquidacoesEmpenhos.id].valorSaldo > 0)){
        
        chave = itemLiquidacoesEmpenhos.empenho.id
        chaveRetencao = itemLiquidacoesEmpenhos.id
        
        objLiquidacoes = [
          idLiquidacao: itemLiquidacoesEmpenhos.id,
          numeroLiquidacao: itemLiquidacoesEmpenhos.numeroCadastro.numero,
          dataLiquidacao: itemLiquidacoesEmpenhos.data.format("dd/MM/yyyy"),
          valorTotalLiquidacao: itemLiquidacoesEmpenhos.valor,
          valorDescontoLiquidacao: mapRetencoesLiquidacoes[chaveRetencao] ? mapRetencoesLiquidacoes[chaveRetencao].valorRetencao.sum() : 0.00,
          valorLiquidoLiquidacao: mapLiquidacoesAnuladas[chaveRetencao] ? mapLiquidacoesAnuladas[chaveRetencao].valorSaldo - (mapRetencoesLiquidacoes[chaveRetencao] ? mapRetencoesLiquidacoes[chaveRetencao].valorRetencao.sum() : 0.00) : itemLiquidacoesEmpenhos.valor - (mapRetencoesLiquidacoes[chaveRetencao] ? mapRetencoesLiquidacoes[chaveRetencao].valorRetencao.sum() : 0.00),
          listaRetencoesLiquidacao: mapRetencoesLiquidacoes[chaveRetencao] ?: []
        ]
        
        if(!mapLiquidacoesEmpenhos[chave]){
          mapLiquidacoesEmpenhos[chave] = [objLiquidacoes]
        }else{
          mapLiquidacoesEmpenhos[chave] << objLiquidacoes
        } 
      } 
    }  
  }//FIM LIQUIDAÇÕES EMPENHO
  
  
  
}//FIM COLLATE IDEMPENHOS

//INFORMAÇÕES EMPENHO GERAL
dadosEmpenhos.each{ itemEmpenhos ->   

  if(itemEmpenhos.identificador != "FOLHA"){
    suspender("O empenho informado deve possuir o identificador FOLHA")
  }
  
  contaEmpenho = itemEmpenhos.contaBancariaCredor?.id?.contaId ? true : false
  
  banco = ''
  agencia = ''
  conta = ''
  tipoConta = ''
  
  if(contaEmpenho){
    banco = itemEmpenhos.contaBancariaCredor.conta.banco.numeroBanco + " - " + itemEmpenhos.contaBancariaCredor.conta.banco.nome
    agencia = itemEmpenhos.contaBancariaCredor.conta.agencia.numeroAgencia + "-" + itemEmpenhos.contaBancariaCredor.conta.agencia.digitoAgencia  + " - " + itemEmpenhos.contaBancariaCredor.conta.agencia.nome
    conta = itemEmpenhos.contaBancariaCredor.conta.numero + "-" + itemEmpenhos.contaBancariaCredor.conta.digito
    tipoConta = itemEmpenhos.contaBancariaCredor.$conta.descricao
    
  }else{
    dadosContaCredor = fonteContaCredor.busca(campos: "padrao, conta(numero, digito, tipo, banco(numeroBanco, nome), agencia(numeroAgencia, digitoAgencia, nome))", criterio: "credor.id = $itemEmpenhos.credor.id and padrao = true").each{ contaCredor ->
      banco = contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome
      agencia = contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia
      conta = contaCredor.conta.numero + "-" + contaCredor.conta.digito
      tipoConta = contaCredor.conta.$tipo.descricao
    }
  }
  
  dadosConfigOrganograma = fonteConfigOrganograma.busca(campos: "configuracao(id), nivel, numero, descricao, numeroFormatado, numeroFormatadoReduzido,  organogramaPai(configuracao(id), nivel, numero, descricao, numeroFormatado, numeroFormatadoReduzido, organogramaPai(configuracao(id), nivel, numero, descricao, numeroFormatado, numeroFormatadoReduzido))", criterio: "configuracao.id = $itemEmpenhos.despesa.parametroOrcamentario.configOrganograma.id and numero = '$itemEmpenhos.despesa.organograma.numero'", ordenacao:"numero asc", primeiro: true)  
  
  numeroFormatadoOrganograma = dadosConfigOrganograma.numeroFormatado.split("\\.")         
  
  numOrgao = ""
  numUnidade = ""
  numSubUnidade = ""
  
  if(numeroFormatadoOrganograma.size() > 0){      
    numOrgao = numeroFormatadoOrganograma[0]      
  } 
  if(numeroFormatadoOrganograma.size() > 1){      
    numUnidade = numeroFormatadoOrganograma[1]
  } 
  if(numeroFormatadoOrganograma.size() > 2){     
    numSubUnidade = numeroFormatadoOrganograma[2]
  }
  
  chave = itemEmpenhos.id
  
  mapEmpenhos[chave] = [
    idEmpenho: itemEmpenhos.id,
    identificadorEmpenho: itemEmpenhos.identificador,
    numeroEmpenho: itemEmpenhos.numero,
    tipoEmpenho: itemEmpenhos.tipo,
    valorEmpenho: itemEmpenhos.valor,
    dataEmpenho: itemEmpenhos.data,
    numDespesa: itemEmpenhos.despesa.numero,
    descDespesa: itemEmpenhos.despesa.natureza.descricao,
    numNatureza: utilitarios.formatarCampo(mascaraNaturezaDespesa, itemEmpenhos.despesa.natureza.numero),
    subElemento: utilitarios.formatarCampo(mascaraNaturezaDespesa, itemEmpenhos.natureza.numero).split('\\.')[nivelNaturezaDespesaSubElemento],
    descSubElemento: itemEmpenhos.natureza.descricao,
    numOrgao: numOrgao,
    descOrgao: dadosConfigOrganograma.descricao, 
    numUnidade: numUnidade,
    descUnidade: dadosConfigOrganograma.organogramaPai.descricao, 
    numSubUnidade: numSubUnidade,
    descSubUnidade: dadosConfigOrganograma.organogramaPai.organogramaPai.descricao, 
    numRecurso: utilitarios.formatarCampo(mascaraRecurso,itemEmpenhos.recursoVinculo.recurso.numero),
    descRecurso: itemEmpenhos.recursoVinculo.recurso.descricao,
    numAtividade: itemEmpenhos.despesa.funcao.numero + "." + itemEmpenhos.despesa.subfuncao.numero + "." + itemEmpenhos.despesa.programa.numero + "." + itemEmpenhos.despesa.acao.numero,
    descAtividade: itemEmpenhos.despesa.acao.descricao,
    nomeCredor: itemEmpenhos.credor.nome,
    cpfCnpjCredor: itemEmpenhos.credor.tipo == 'JURIDICA' ? utilitarios.formatacoesUtilitarias("CNPJ", itemEmpenhos.credor.credorJuridica.pessoaJuridica.cnpj) : utilitarios.formatacoesUtilitarias("CPF", itemEmpenhos.credor.credorFisica.pessoaFisica.cpf),
    banco: banco,
    agencia: agencia,
    conta: conta,
    tipoConta: tipoConta,
    enderecoCredor: mapEnderecos[itemEmpenhos.credor.id]?.enderecoCredor ?: "",
    cidadeCredor: mapEnderecos[itemEmpenhos.credor.id]?.cidadeCredor ?: "",
    ufCredor: mapEnderecos[itemEmpenhos.credor.id]?.ufCredor ?: "",
    tipoLogradouro: mapEnderecos[itemEmpenhos.credor.id]?.tipoLogradouro ?: "",
    telefone: mapaTelefones[itemEmpenhos.credor.id] ?: '',
    listaLiquidacoes: mapLiquidacoesEmpenhos[chave] ?: [],
    listaPagamentos: mapPagamentosEmpenhos[chave] ?: [],
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]
  
  
}//FIM INFORMAÇÕES EMPENHO GERAL

mapEmpenhos = mapEmpenhos.sort{a,b -> a.value.get("numeroEmpenho") <=> b.value.get("numeroEmpenho")}
  
mapEmpenhos.each{ chave, valor ->
  
  if(ehCadastro){
    utilitarios.defineAssinatura(valor, ordemAcertividadeAssinatura)
  }
  
  fonte.inserirLinha(valor)
}

retornar fonte