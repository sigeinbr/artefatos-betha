data_limite = importar("valida_data_limite")
enumerador = importar "enumerador";

converter = { enumType ->    //codigo -> endereco -> areaLote -> areaConstruida
  objEnum = [:];
  enumType.each { item, valor ->
    objEnum[item] = valor;
  }
  retornar objEnum;
}
util = importar "utilitarios_v2";
enderecoUtils = importar "endereco_utils"

FONTE_TRIBUTOS = Dados.tributos.v2;

camposAdicionaisImovel = { pImovel, pAno ->
  params = [idImovel: pImovel, ano: pAno];
  
  retornoCamposAdicionais = Dados.tributos.v2.imovel.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{ camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
    mapCamposAdicionais[chave] = camposAdicionais
  }
  retornar mapCamposAdicionais
}

esquema = [ 
  idTransferenciaImoveis: Esquema.inteiro,
  nossoNumero: Esquema.caracter,
  isVencido: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  dgNossoNumero: Esquema.caracter,
  representacaoNumerica: Esquema.caracter,
  numCodBarras: Esquema.caracter,
  codigoBarras: Esquema.caracter,
  nroBaixa: Esquema.inteiro,
  agencia: Esquema.caracter,
  cedente: Esquema.caracter,
  aceite: Esquema.caracter,
  carteira: Esquema.caracter,
  moeda: Esquema.caracter,
  valorDecladaro: Esquema.numero,
  vaFinanciado: Esquema.numero,
  vaAvista : Esquema.numero,
  configParcela_descricao: Esquema.caracter,
  idReceitaDiversa: Esquema.inteiro,
  idProjeto: Esquema.inteiro,
  nroParcela: Esquema.inteiro,
  classificacaoGuia: Esquema.caracter, //DIVIDA ATIVA, DEBITO OU PARCELAMENTO
  idImovel: Esquema.inteiro,
  parcelaUnica: Esquema.caracter,
  idContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  ano: Esquema.caracter,
  abrevParcela : Esquema.caracter,
  vetAno : Esquema.caracter,
  valorDocumento: Esquema.numero,
  recDesc    : Esquema.caracter,
  recAbre    : Esquema.caracter,
  receitas: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter, 
      abreviatura: Esquema.caracter,
      valor: Esquema.numero
    ])
  ),
  juros   : Esquema.numero,
  multa   : Esquema.numero,
  total   : Esquema.numero,
  valorTotal: Esquema.numero,
  valorMulta: Esquema.numero,
  valorJuro: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorTaxas: Esquema.numero,
  valorJurosFinanciamento: Esquema.numero,
  valorDevido: Esquema.numero,
  valorDesconto: Esquema.numero,
  valorBeneficios: Esquema.numero,
  valorOriginal: Esquema.numero,
  idContribuicoes: Esquema.inteiro,
  idEconomico: Esquema.inteiro,
  codigoImovel  : Esquema.caracter,
  dataVencimento: Esquema.data,
  totalAcrescimos: Esquema.numero,
  quantidadeParcelas: Esquema.inteiro,
  tipoCadastro: Esquema.caracter,
  descricaoServico: Esquema.caracter,
  observacao: Esquema.caracter,
  observParcela : Esquema.caracter,
  descricaoCreditoTributario: Esquema.caracter,
  dataVencimentoOriginal: Esquema.data,
  nroParcelamento: Esquema.inteiro,
  referente: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  complemento : Esquema.caracter,
  motivo : Esquema.caracter,
  quadra: Esquema.caracter,
  lote: Esquema.caracter,
  loteamento: Esquema.caracter,
  cpfCnpj   : Esquema.caracter,
  
  //****** Dados ITBI
  nroITBI: Esquema.caracter,
  anoITBI: Esquema.caracter,
  compradores: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    logradouro: Esquema.caracter,
    numero: Esquema.caracter,
    bairro: Esquema.caracter,
    cidade: Esquema.caracter,
    cep: Esquema.caracter,
    percVendido: Esquema.numero
  ])),
  vendedores: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    logradouro: Esquema.caracter,
    numero: Esquema.caracter,
    bairro: Esquema.caracter,
    cidade: Esquema.caracter,
    cep: Esquema.caracter,
  ])),
  imoveis: Esquema.lista(Esquema.objeto([
    codigo: Esquema.caracter,
    endereco: Esquema.caracter,
    areaLote: Esquema.numero,
    areaConstruida: Esquema.numero,
    vaDeclarado: Esquema.numero
  ])),
  fracaoIdeal: Esquema.numero,
  ehDivida: Esquema.caracter,
  qrCode: Esquema.caracter
];

relatorio = Dados.dinamico.v2.novo(esquema);

emitir = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [protocoloEmissao: parametros.protocolo?.valor]);

composicoes = [];

codImoveis = []
inscImob = []

imoveis = []
compradores = []
vendedores = []

idsParcelamentos = emitir.collect { it.parcela?.parcelamento?.id }.findAll { it != null}.collate(10);
idsParcelamentos.each { values ->
  idString = values.join(',');
  se (idString && !idString.vazio()) {
    composicoes += FONTE_TRIBUTOS.parcelamentos.composicoes.agrupadas
    .busca(criterio: "parcelamento.id in ($idString)")
    .collect { item -> item };
      }
}

agrp = emitir.groupBy { it -> it.numeroBaixa };
agrp.each { numeroBaixa, guias ->
  
  percorrer(guias) { guia->
    imprimir "guia: ${JSON.escrever(guia)}"
    
    idEconomico = null;
    codigoImovel = [];
    codImo = [];
    idTransferenciaImoveis = null;
    idReceitaDiversa = null;
    idProjeto = null;
    nroParcela = null;
    idImovel = null;
    parcelaUnica = 'NAO';
    idContribuinte=null;
    nomeContribuinte = null;
    ano = [];
    abrevParcela = '';
    vetAno = "";
    idContribuicoes = null;
    tipoCadastro = null;
    receitas = [];
    juros   = 0.00;
    multa   = 0.00;
    total   = 0.00;
    recDesc   = '';
    recAbre    = "";
    valorTaxas = 0;
    valorDesconto = 0;
    valorBeneficio = 0;
    quantidadeParcelas = 0;
    descricaoServico = null;
    observacao = "";
    observParcela = "";
    descricaoCredito = null;
    nroParcelamento = null;
    listaGeralParcela  = [];
    codigoContribuinte = null;
    valorMulta = 0;
    valorJuro = 0;
    valorCorrecao = 0;
    valorTotal = 0;
    inscricaoImobiliaria = [];
    quadra = "";
    complemento = "";
    lote = "";
    loteamento = "";
    cpfCnpj = "";
    criterioEndereco = "";
    referente = null;
    jurosFinanciamento = 0
    abreviaturaCredito = '';
    numeroProcesso = ""
    motivo = ""
    cartorio = ""
    vaFinanciado = 0
    vaAvista = 0
    valorDecladaro = 0
    nroITBI = 0
    anoITBI = 0
    fracaoIdeal = 0
    ehDivida = "N"
    
    se (converter(guia.classificacao).valor == "DEBITO") {
      ///dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: "id = " + guia.debito.idImovel)
      
      //PEGANDO UMA LISTA DE INSCRIÇÕES IMOBILIÁRIAS E CÓDIGOS DE IMÓVEL
      //!!!!! SEM USO: guia.debito.idImovel VINDO 0 POR ENQUANTO !!!!////////
      //percorrer (dadosImoveis) { itemImoveis ->
      //  codImoveis <<  itemImoveis.codigo
      //  inscImob << itemImoveis.inscricaoImobiliaria.campo1+'.'+itemImoveis.inscricaoImobiliaria.campo2+'.'+itemImoveis.inscricaoImobiliaria.campo3+'.'+itemImoveis.inscricaoImobiliaria.campo4+'.'+itemImoveis.inscricaoImobiliaria.campo5+'.'+Caracteres.direita('000'+itemImoveis.unidade,3);
      //}
      
      //listaCodImoveis = codImoveis.join(", ")
      //listaInscImobiliarias = inscImob.join(", ")
      
      idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
      idReceitaDiversa = guia.debito.idReceitaDiversa;
      idProjeto = guia.debito.idObra;
      nroParcela = guia.debito.nroParcela;
      idImovel = guia.debito.idImovel;
      parcelaUnica = converter(guia.debito.unica).valor;
      idContribuinte = guia.debito.contribuinte.id;
      codigoContribuinte = guia.debito.contribuinte.codigo;
      nomeContribuinte = guia.debito.contribuinte.nome;
      idContribuicoes = guia.debito.idContribuicao;
      idEconomico = guia.debito.idEconomico;
      ano = '' + guia.debito.ano;
      tipoCadastro = converter(guia.debito.tipoCadastro).valor;
      descricaoServico = guia.debito.descricaoTipoServico;
      observacao = guia.debito.comentarioReceitaDiversa;
      descricaoCredito = guia.debito.descricaoCredito;
      recDesc   = guia.debito.descricaoCredito;
      recAbre   = guia.debito.abreviaturaCredito;
      dataVencimentoOriginal = guia.debito.dtVencimento;
      quantidadeParcelas = guia.debito.qtdParcelas;
      referente = guia.debito.referente.descricao;
      cpfCnpj = guia.debito.contribuinte.cpfCnpj;
      inscricaoImobiliaria = inscricaoImobiliaria;
      lote = lote;
      quadra = quadra;
      loteamento = loteamento;
      
      se(guia.debito.tipoCadastro.valor == "TRANSFERENCIA_IMOVEIS" && idTransferenciaImoveis != 0) {
        
        
        itens = Dados.tributos.v2.transferenciasImoveis.compra.busca(criterio: "transferenciaImovel.id = $idTransferenciaImoveis")
        listaI = []
        listaV = []
        listaC = []
        //Dados compradores e vendedores
        dadosCompra = Dados.tributos.v2.transferenciasImoveis.compra.busca(criterio: "transferenciaImovel.id = $idTransferenciaImoveis")
        
        percorrer (dadosCompra) { itemCompra ->         
          numeroProcesso = itemCompra.dadosVenda.item.transferenciaImovel.processoGeral
          motivo = itemCompra.dadosVenda.item.motivo.descricao 
          nroITBI = itemCompra.dadosVenda.item.transferenciaImovel.codigo
          anoITBI = itemCompra.dadosVenda.item.transferenciaImovel.anoCadastro
          cartorio = !itemCompra.dadosVenda.item.cartorio.isEmpty() ? itemCompra.dadosVenda.item.cartorio.nome : ""
          observacao = itemCompra.dadosVenda.item.transferenciaImovel.observacao
          dadosImovel = Dados.tributos.v2.imoveis.busca(criterio: "id = $itemCompra.dadosVenda.item.imovel.id", primeiro: true)
          buscaCampo = dadosImovel ? camposAdicionaisImovel(dadosImovel.id,guia.debito.ano) : [:];
          //codigoTerreno = buscaCampo['Código do Terreno']?.vlCampo ?: 0;
          //idCodigoTerreno = FONTE_TRIBUTOS.imoveis.busca(criterio: "codigo = $codigoTerreno", primeiro: true).id;
          //buscaCampoTerreno = dadosImovel ? camposAdicionaisImovel(dadosImovel.id,guia.debito.ano) : [:];
          comentario = ""
          fracaoIdeal += itemCompra.percVendido
          dadosProcessos = Dados.tributos.v2.transferenciaImoveis.processos.busca(parametros:["idTransferenciaImoveis":idTransferenciaImoveis])
          
          percorrer (dadosProcessos) { itemProcessos ->
            se(dadosImovel.id == itemProcessos.idImovel) {
              comentario = itemProcessos.comentario
            }
          }

          vaFinanciado+= itemCompra.vlFinanciado
          vaAvista += itemCompra.vlVendaAVista
          
          se(dadosImovel != [:]){           
            //PREENCHENDO INSCRIÇÕES IMOBILIARIAS DOS IMÓVEIS DESSE ITBI USANDO O IDIMOVEL DE TRANSFERENCIA
            inscricaoImobiliaria << ((dadosImovel?.tipoImovel?.valor?:"") == 'RURAL' ? dadosImovel.inscricaoIncra : dadosImovel?.inscricaoImobiliaria.campo1+'.'+dadosImovel?.inscricaoImobiliaria.campo2+'.'+dadosImovel?.inscricaoImobiliaria.campo3+'.'+dadosImovel?.inscricaoImobiliaria.campo4+'.'+dadosImovel?.inscricaoImobiliaria.campo5+'.'+Caracteres.direita('000'+dadosImovel?.unidade,3))
            
            listaI = [
              codigo: dadosImovel?.codigo,
              endereco: enderecoUtils.imoveis(dadosImovel, itemCompra.dadosVenda.item.imovel.id),
              areaLote: buscaCampo['Área Terreno']?.vlCampo?:0, //dadosImovel.unidade == 0 ? (buscaCampo['Área Terreno']?.vlCampo ?: 0) : (camposAdicionaisImovel(dadosImovel.id,guia.debito.ano)['Área Terreno']?.vlCampo ?: 0), //pegar campos adicionais imovel
              areaConstruida: buscaCampo['Área Construída']?.vlCampo ?: 0,
              vaDeclarado: itemCompra.vlVendaAVista + itemCompra.vlFinanciado + itemCompra.vlOutros + itemCompra.vlBenfeitorias       
            ]
          }senao{
            listaI = [
              codigo: "",
              endereco: "",
              areaLote: 0,
              areaConstruida: 0,
              vaDeclarado: itemCompra.vlVendaAVista + itemCompra.vlFinanciado + itemCompra.vlOutros + itemCompra.vlBenfeitorias,        
            ]
          }
          
          
          valorDecladaro += itemCompra.vlDeclarado
          imoveis << listaI
          
          
          //Dados Vendedores
          enderecoVendedor = Dados.tributos.v2.contribuinte.enderecos.busca(criterio: "principal = 'SIM'", parametros: ['idContribuinte': itemCompra.dadosVenda.vendedor.id], primeiro: true)            
          
          listaV = [
            nome: itemCompra.dadosVenda.vendedor.codigo + " - " +itemCompra.dadosVenda.vendedor.nome.replace("'", ""),
            cpfCnpj: util.formatacaoCpfCnpj(itemCompra.dadosVenda.vendedor.cpfCnpj), 
            logradouro: enderecoVendedor.logradouro ? enderecoVendedor.logradouro.tipoLogradouroDescricao + " " + enderecoVendedor.logradouro.nome : "",
            numero: enderecoVendedor.numero?:"S/N",
            bairro: enderecoVendedor.bairro.nome?:"",
            cidade: enderecoVendedor.bairro.municipio.nome && enderecoVendedor.bairro.municipio.estado.uf ? "$enderecoVendedor.bairro.municipio.nome, $enderecoVendedor.bairro.municipio.estado.uf" : "Resende, RJ",
            cep: enderecoVendedor.cep ? "${enderecoVendedor.cep.esquerda(5)}-${enderecoVendedor.cep.direita(3)}" : ""            
          ]
          
          vendedores << listaV
          
          //Dados Compradores
          enderecoComprador = Dados.tributos.v2.contribuinte.enderecos.busca(criterio: "principal = 'SIM'", parametros: ['idContribuinte': itemCompra.comprador.id], primeiro: true)
          
          listaC = [
            nome: itemCompra.comprador.codigo + " - " + itemCompra.comprador.nome.replace("'", ""),
            cpfCnpj: util.formatacaoCpfCnpj(itemCompra.comprador.cpfCnpj), 
            logradouro: enderecoComprador.logradouro ? enderecoComprador.logradouro.tipoLogradouroDescricao + " " + enderecoComprador.logradouro.nome : "",
            numero: enderecoComprador.numero?:"S/N",
            bairro: enderecoComprador.bairro.nome?:"",
            cidade: enderecoComprador.bairro.municipio.nome && enderecoComprador.bairro.municipio.estado.uf ? "$enderecoComprador.bairro.municipio.nome, $enderecoComprador.bairro.municipio.estado.uf" : "Resende, RJ",
            cep: enderecoComprador.cep ? "${enderecoComprador.cep.esquerda(5)}-${enderecoComprador.cep.direita(3)}" : "",
            percVendido: itemCompra.percVendido
          ]
          if(compradores.isEmpty()){
            compradores << listaC
          }
        }  
      }
    } senao {
      se (converter(guia.classificacao).valor == "DIVIDA_ATIVA") {
        idTransferenciaImoveis = guia.divida.idTransferenciaImoveis
        idReceitaDiversa = guia.divida.idReceitaDiversa;
        idProjeto = guia.divida.idObra;
        idContribuicoes = guia.divida.idContribuicaoMelhoria;
        nroParcela = guia.divida.parcela;
        idImovel = guia.divida.idImovel;
        idEconomico = guia.divida.idEconomico;
        codigoContribuinte = guia.divida.contribuinte.codigo;
        idContribuinte = guia.divida.contribuinte.id;
        nomeContribuinte = guia.divida.contribuinte.nome;
        cpfCnpj = guia.divida.contribuinte.cpfCnpj;
        ano = '' + guia.divida.ano;
        tipoCadastro = converter(guia.divida.referente.tipo).valor;
        descricaoServico = guia.divida.descricaoTipoServico;
        
        descricaoCredito = guia.divida.creditoTributario.descricao;
        recDesc   = guia.divida.creditoTributario.descricao;
        recAbre   = guia.divida.creditoTributario.abreviatura;
        dataVencimentoOriginal = guia.divida.dataVencimento;
        referente = guia.divida.referente.descricao;
        ehDivida = "S"
      } senao {
        //-----------------dados parcelamentos--------------------------
        ano = composicoes.findAll{it.idParcelamento == guia.parcela.parcelamento.id}.collect{it.ano}.minus(nulo).sort().join(',')
        
        se (ano.vazio()) {
          ano = guia.parcela.parcelamento.anoParcelamento;
        }
        
        vetAno = [];
        parcela = [];
        percorrer(composicoes){ com ->
          parcela << com.abreviatura+" / "+com.ano
          parcela.unique()
          vetAno << parcela.sort()
        }
        vetAno.unique();
        nroParcela = guia.parcela.nroParcela;
        idContribuinte = guia.parcela.parcelamento.contribuinte.id;
        codigoContribuinte = guia.parcela.parcelamento.contribuinte.codigo;
        nomeContribuinte = guia.parcela.parcelamento.contribuinte.nome;
        cpfCnpj = guia.parcela.parcelamento.contribuinte.cpfCnpj;
        tipoCadastro = "PARCELAMENTO";
        jurosFinanciamento = guia.parcela.vlJuroFinanciamento;
        dataVencimentoOriginal = guia.parcela.dtVencimento;
        nroParcelamento = guia.parcela.parcelamento.nroParcelamento;
        quantidadeParcelas = guia.parcela.parcelamento.qtdParcela;
        descricaoCredito = "Parcelamento";
        descricaoServico = "";
        observParcela    = guia.parcela.parcelamento.observacoes;
        
      }
    }
    
    criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinte";
    
    //!!!!! SEM USO: guia.debito.idImovel VINDO 0 POR ENQUANTO !!!!////////
    
    //se (tipoCadastro == 'IMOVEIS') { 
    //retornoImoveis = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel"); //19678850
    //inscricaoImobiliaria = "";  
    
   //percorrer(retornoImoveis) {    
      
    //  codImo << item.codigo;
    //  inscricaoImobiliaria = /*item.inscricaoImobiliariaFormatada*/item.inscricaoImobiliaria.campo1+'.'+item.inscricaoImobiliaria.campo2+'.'+item.inscricaoImobiliaria.campo3+'.'+item.inscricaoImobiliaria.campo4+'.'+item.inscricaoImobiliaria.campo5+'.'+Caracteres.direita('000'+item.unidade,3);
    //  quadra = item.quadra;
    //  lote = item.lote;
    //  loteamento = item.loteamento.nome;
    //  complemento = item.complemento
    //}
    ///////////////////////////////////////////////////////////////////////
    
    criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
    codigoImovel = codImo
    //} senao {
    //  se (tipoCadastro == 'ECONOMICOS') {
    //    criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEconomico";
    //  }
    //}
    percorrer(guia.receitas) { r -> 
      receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorTotal];
      juros  = r.valorJuro
      multa  = r.valorMulta
      total  = r.valorTotal
      receitas.find{it -> it.abreviatura == 'ITBI'}?.valor
      if(r.receita.abreviatura == 'ITBI'){
        valorOriginal = r.valorOriginal
      }
    }
    
    imprimir 'Ano ITBI '+anoITBI
    imprimir 'Vcto '+guia.dataVcto
    
    data_limite.validaData(dataVencimentoOriginal,guia.dataVcto,guia.debito.abreviaturaCredito,guia.debito.contribuinte.nome,enumerador.converter(guia.debito.tipoCadastro).descricao)
    
    imprimir 'Passei aqui'
    
    dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
    
    somatoria = (Numeros.numero(guia.nossoNumero.subTexto(0,1)) * 2) + 
      (Numeros.numero(guia.nossoNumero.subTexto(1,1)) * 9) + 
      (Numeros.numero(guia.nossoNumero.subTexto(2,1)) * 8) + 
      (Numeros.numero(guia.nossoNumero.subTexto(3,1)) * 7) + 
      (Numeros.numero(guia.nossoNumero.subTexto(4,1)) * 6) +
      (Numeros.numero(guia.nossoNumero.subTexto(5,1)) * 5) +
      (Numeros.numero(guia.nossoNumero.subTexto(6,1)) * 4) +
      (Numeros.numero(guia.nossoNumero.subTexto(7,1)) * 3) +
      (Numeros.numero(guia.nossoNumero.subTexto(8,1)) * 2) +
      (Numeros.numero(guia.nossoNumero.subTexto(9,1)) * 9) +
      (Numeros.numero(guia.nossoNumero.subTexto(10,1)) * 8) +
      (Numeros.numero(guia.nossoNumero.subTexto(11,1)) * 7) +
      (Numeros.numero(guia.nossoNumero.subTexto(12,1)) * 6) +
      (Numeros.numero(guia.nossoNumero.subTexto(13,1)) * 5) +
      (Numeros.numero(guia.nossoNumero.subTexto(14,1)) * 4) +
      (Numeros.numero(guia.nossoNumero.subTexto(15,1)) * 3) +
      (Numeros.numero(guia.nossoNumero.subTexto(16,1)) * 2);
    
    cb_dig = Numeros.numero(guia.codigoBarras.subTexto(0,5));
    
    resto = Numeros.resto(somatoria,11);
    dgNossoNumero = 11 - resto;
    se (dgNossoNumero > 9) {
      dgNossoNumero = 0;
    }
    
    cpf= ''
    cnpj = ''
    
    se (guia.debito.contribuinte.tipoPessoa.valor == 'FISICA') {
       cpf  = guia.debito.contribuinte.cpfCnpj;
    }senao{
       cnpj  = guia.debito.contribuinte.cpfCnpj;
    }  
    
    
     /* Verifica Pix*/
      
      dataAtual = Datas.hoje();  
      dataPix =  dtVencimento ;
      diferencaDias = Datas.diferencaDias(dataAtual, dataPix) ; 
      
      fonteEmails = Dados.tributos.v2.contribuinte.emails;
      filtroEmails = "principal = 'SIM'"
      dadosEmails = fonteEmails.busca(criterio: filtroEmails,parametros:["idContribuinte":idContribuinte],primeiro: true )
      
      fonteTelefones = Dados.tributos.v2.contribuinte.telefones;
      filtroTelefones = "principal = 'SIM'"
      dadosTelefones = fonteTelefones.busca(criterio: filtroTelefones,parametros:["idContribuinte":idContribuinte],primeiro: true)
      
      ddd = '';
      telefone = '';
      
      if (dadosTelefones) {
        telefoneCompleto = dadosTelefones?.numero
        tam =  Caracteres.tamanho(telefoneCompleto);
        if (tam > 2) {
          ddd = Caracteres.esquerda(telefoneCompleto, 2);
          telefone = Caracteres.subTexto(dadosTelefones.numero, 2, tam);
        }
      }
      
      /*Mensagens*/   
      informacaoAdicionalQRCode = [] ;
      quantidadeinfoQRCode = 1 ;    
            
      informacaoAdicionalQRCode << [codigoInformacaoAdicional: 1000, textoInformacaoAdicional:'Mensagem'];   
      autentica = importar 'configpixbb_v_2' ;
      chDict = autentica.autorizar();  
      
      vence = Datas.dataHora(dtVencimento.ano, dtVencimento.mes, dtVencimento.dia, 23,59) + 55.segundos;
      
      expiraEm = Datas.diferencaSegundos(Datas.hoje(),vence);
      
      if (expiraEm <= 0) {
        expiraEm = null;
      }
      
    
      cpf= ''
      cnpj = ''	
      
      se (guia.debito.contribuinte.tipoPessoa.valor == 'FISICA') {
        cpf  = guia.debito.contribuinte.cpfCnpj;
      }senao{
        cnpj  = guia.debito.contribuinte.cpfCnpj;
      }  
    
      nome_contribuinte = ''   
   se (cpf == '' && cnpj == ''){
     nome_contribuinte = ''   
   }senao{  
     nome_contribuinte = guia.debito.contribuinte.nome	
   } 
      	
      
      se (diferencaDias < 0 ){
        Notificacao
        .nova('Não foi permitido emitir o boleto para o contribuinte '+ guia.debito.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy')  + '!' )
        .para(usuario.id)
        .enviar();
        suspender 'Não foi permitido emitir o boleto para o contribuinte '+ guia.debito.contribuinte.nome +', para utilização do Pix a data para pagamento : ' + Datas.formatar(dataPix,'dd/MM/yyyy') + ' deve ser igual ou maior que a data atual '+ Datas.formatar(dataAtual,'dd/MM/yyyy') + '!' ;
      } senao {
        conteudo = [  
          "numeroConvenio": guia.convenio.nroConvenio,
          "indicadorCodigoBarras": "S",
          "codigoGuiaRecebimento": guia.codigoBarras,
          "emailDevedor": dadosEmails.email,
          "codigoPaisTelefoneDevedor": 55,
          "dddTelefoneDevedor": ddd,
          "numeroTelefoneDevedor": telefone,
          "codigoSolicitacaoBancoCentralBrasil": chDict.codigoSolicitacaoBancoCentralBrasil ,
          "descricaoSolicitacaoPagamento": "Pagamento de ITBI",
          "valorOriginalSolicitacao": guia.valorTotal,
          "valorDescontoSolicitacao":  null,
          "valorJurosSolicitacao": null,
          "valorMultaSolicitacao": null,
          "cpfDevedor": cpf,
          "cnpjDevedor": cnpj,
          "nomeDevedor": nome_contribuinte,
          "quantidadeSegundoExpiracao": expiraEm,
          "dataVencimentoSolicitacao": Datas.formatar(guia.dtValidade,'dd.MM.yyyy') ,
          "quantidadeInformacaoAdicional":  quantidadeinfoQRCode,
          "listaInformacaoAdicional": informacaoAdicionalQRCode, 
        ]
        imprimir 'json pix : ' + conteudo ;  
      }
      
      pixbb = importar 'pixbb_v_2' ;     
      qrCode  =  pixbb.qrCode(conteudo)?:'';
      
      imprimir 'QRCode----->'  + qrCode ;  
      
      /*fim Pix*/
    
    
    linha = [
      idTransferenciaImoveis: idTransferenciaImoveis,
      nossoNumero: guia.nossoNumero,
      numeroProcesso : numeroProcesso,
      dgNossoNumero: dgNossoNumero,
      representacaoNumerica: guia.represNumerica,
      codigoBarras: guia.codigoBarras,
      numCodBarras: guia.represNumerica.substring(0,11)+'-'+guia.represNumerica.substring(11,12) + ' ' + guia.represNumerica.substring(12,23)+'-'+guia.represNumerica.substring(23,24) + ' ' + guia.represNumerica.substring(24,35)+'-'+guia.represNumerica.substring(35,36) + ' ' + guia.represNumerica.substring(36,47)  + '-' + guia.represNumerica.substring(47,48),
      nroBaixa: guia.numeroBaixa,
      configParcela_descricao: guia.debito?.descricaoParcelamento,
      idReceitaDiversa: idReceitaDiversa,
      idProjeto: idProjeto,
      nroParcela: nroParcela,
      classificacaoGuia: converter(guia.classificacao).valor,
      idImovel: idImovel,
      parcelaUnica: parcelaUnica,
      idContribuinte: codigoContribuinte,
      nomeContribuinte: nomeContribuinte.replace("'", ""),
      ano: ano,
      abrevParcela : abrevParcela,
      vetAno : vetAno.join(',').replace("]","").replace("[",""),
      valorDocumento: valorOriginal,
      receitas: receitas,
      juros   : juros,
      multa   : multa,
      total   : total,
      recDesc  : recDesc,
      recAbre  : recAbre,
      valorTaxas: valorTaxas,
      valorJurosFinanciamento: jurosFinanciamento,
      valorDevido: guia.valorDevido,
      valorJuro: guia.valorJuro,
      valorMulta: guia.valorMulta,
      valorCorrecao: guia.valorCorrecao,
      valorTotal: guia.valorTotal,
      valorDesconto: guia.valorDesconto,
      valorBeneficios: guia.valorBeneficio,
      valorOriginal: guia.valorOriginal,
      idContribuicoes: idContribuicoes,
      idEconomico: idEconomico,
      dataVencimento: guia.dataVcto,
      totalAcrescimos: guia.valorCorrecao + guia.valorJuro + guia.valorMulta,
      quantidadeParcelas: quantidadeParcelas,
      tipoCadastro: tipoCadastro,
      descricaoServico: descricaoServico,
      observacao: observacao,
      observParcela : observParcela,
      descricaoCreditoTributario: descricaoCredito,
      dataVencimentoOriginal: dataVencimentoOriginal,
      nroParcelamento: nroParcelamento,
      agencia: guia.convenio.agenciaBancaria.nroAgencia + '-' + guia.convenio.agenciaBancaria.digAgencia,
      cedente: guia.convenio.cedente,
      aceite: 'SIM',
      carteira: guia.convenio.carteira,
      moeda: 'R$',
      codigoImovel : codigoImovel.join(','),      
      referente: referente,
      inscricaoImobiliaria: inscricaoImobiliaria.join(", "),//guia.debito.referente.descricao.subTexto(0,24) == "Transferência de imóveis" ?  listaInscImobiliarias : inscricaoImobiliaria,
      quadra: quadra,
      lote: lote,
      loteamento: loteamento,
      complemento : complemento,
      cpfCnpj: util.formatacaoCpfCnpj(cpfCnpj),
      listaGeralParcela : listaGeralParcela,
      
      //****** Dados ITBI
      nroITBI: nroITBI,
      anoITBI: anoITBI,
      cartorio: cartorio,
      imoveis: imoveis.unique(),
      compradores: compradores.unique(),
      vendedores: vendedores.unique(),
      motivo: motivo,
      valorDecladaro : valorDecladaro,
      vaFinanciado: vaFinanciado,
      vaAvista : vaAvista,
      fracaoIdeal:fracaoIdeal,
      isVencido: Datas.hoje().formatar('yyyy-MM-dd') > Datas.hoje().formatar('yyyy-MM-dd') ? '1' : '0',
      ehDivida: ehDivida,
	  qrCode: qrCode.qrCode?:''
    ];
    
    relatorio.inserirLinha(linha);
  }
}

retornar relatorio;