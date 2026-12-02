FONTE_TRIBUTOS = Dados.tributos.v2;

enumerador = importar "enumerador";
utilitario = importar "utilitario_cnd"

esquema = [
  penhora: Esquema.caracter,
  dataEmissao: Esquema.data,
  dataValidade: Esquema.caracter,
  finalidade: Esquema.caracter,
  comprovacao: Esquema.caracter,
  informacoesComplementares: Esquema.caracter,
  nomeRequerente: Esquema.caracter,
  ressalva: Esquema.caracter,
  endereco: Esquema.caracter,
  enderecoMunicipio: Esquema.caracter,
  enderecoEstado: Esquema.caracter,
  incricaoMunicipal: Esquema.caracter,
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    tipoPessoa: enumerador.esquema,
    situacao: enumerador.esquema
  ]),
  referentes: Esquema.lista(Esquema.objeto([
    codigo: Esquema.inteiro,
    inscricaoImobiliaria: Esquema.objeto([
      campo1: Esquema.caracter,
      campo2: Esquema.caracter,
      campo3: Esquema.caracter,
      campo4: Esquema.caracter,
      campo5: Esquema.caracter,
      campo6: Esquema.caracter,
      campo7: Esquema.caracter,
      campo8: Esquema.caracter,
      campo9: Esquema.caracter,
      campo10: Esquema.caracter
    ]),
    unidade: Esquema.inteiro,
    inscricaoIncra: Esquema.caracter,
    apartamento: Esquema.caracter,
    bloco: Esquema.caracter,
    cep: Esquema.caracter,
    complemento: Esquema.caracter,
    numero: Esquema.caracter,
    bairro: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    condominio: Esquema.objeto([
      tipoCondominio: Esquema.caracter,
      nome: Esquema.caracter
    ]),
    distrito: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    logradouro: Esquema.objeto([
      nome: Esquema.caracter,
      tipoLogradouroDescricao: Esquema.caracter
    ]),
    loteamento: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    municipio: Esquema.objeto([
      nome: Esquema.caracter,
      estado: Esquema.objeto([
        uf: Esquema.caracter
      ])
    ]),
    economicoAtividade: Esquema.objeto([
      atividade: Esquema.objeto([
        cnae: Esquema.caracter,
        descricao: Esquema.caracter,
        secao: Esquema.caracter,
        grauRisco: Esquema.caracter,
        ordem: Esquema.inteiro,
        visivel: Esquema.caracter,
        impeditivoSimples: Esquema.caracter,
        grauRiscoMei: Esquema.caracter
      ]),
      principal: Esquema.caracter
    ]),
    economicoServico: Esquema.objeto([
      servico: Esquema.objeto([
        itemLista: Esquema.caracter,
        descricao: Esquema.caracter
      ]),
      principal: Esquema.caracter
    ])
  ])),
  qtdDeclaracoesAbertoVencidas: Esquema.inteiro,
  qtdDeclaracoesNaoIniciadasVencidas: Esquema.inteiro,
  qtdLanctoInscritosSuspensos: Esquema.inteiro,
  qtdLanctoNaoInscritosAtivos: Esquema.inteiro,
  qtdLanctoNaoInscritosSuspensos: Esquema.inteiro,
  qtdLanctoNaoInscritosVencer: Esquema.inteiro,
  qtdLanctoNaoInscritosVencidos: Esquema.inteiro,
  qtdLanctoParceladosVencer: Esquema.inteiro,
  qtdLanctoParceladosVencidos: Esquema.inteiro,
  classificacaoCertidao: Esquema.caracter
];

fonteDinamica = Dados.dinamico.v2.novo(esquema);
classificacaoCertidao                 = ""
respostaDebitoVencido                 = 0
respostaDividaVencida                 = 0
respostaParcelasVencidasParcelamentos = 0
respostaDebitoVencer                  = 0
respostaParcelasVencerParcelamentos   = 0
respostaDividaSuspensa                = 0
respostaDebitoSuspensos               = 0


respostaCertidao = FONTE_TRIBUTOS.certidaoNegativa.busca(
  parametros: [
    nroDocumento: parametros.nroDocumento?.valor, 
    ano: parametros.ano?.valor,
    tipoCertidao: parametros.tipo?.valor
  ],
  primeiro: true
);

dataBase = Datas.hoje().formatar("yyyy-MM-dd");
idContribuinte = respostaCertidao.contribuinte.id;

referentes = [];

respostaImoveis = FONTE_TRIBUTOS.imoveis.busca(
  criterio: "responsavel.id = " + idContribuinte,
  ordenacao: "codigo"
);

percorrer(respostaImoveis) {
  possuiPendencia = utilitario.possuiPendencia(idContribuinte, item.id, "IMOVEL", dataBase)
  imprimir  "possuiPendencia " + possuiPendencia
  if(enumerador.converter(item.situacao).valor == "ATIVADO" || possuiPendencia){  	    
    referentes << [
      codigo: item.codigo,
      inscricaoImobiliaria: item.inscricaoImobiliaria,
      unidade: item.unidade,
      inscricaoIncra: item.inscricaoIncra,
      apartamento: item.apartamento,
      bloco: item.bloco,
      cep: item.cep,
      complemento: item.complemento,
      numero: item.numero,
      bairro: item.bairro,
      condominio: item.condominio,
      distrito: item.distrito,
      logradouro: [
        nome: item.logradouro?.nome,
        tipoLogradouroDescricao: item.logradouro?.tipoLogradouroDescricao
      ],
      loteamento: item.loteamento
    ];
  }
}

economicos = FONTE_TRIBUTOS.economicos.busca(
  criterio: "contribuinte.id = " + idContribuinte
);

percorrer(economicos) {
  respostaAtividadePrincipalEconomico = FONTE_TRIBUTOS.economico.atividades.busca(
    parametros: [ idEconomico: item.id ],
    criterio: "principal = 'SIM'", 
    primeiro: true
  );
  possuiPendencia = utilitario.possuiPendencia(idContribuinte, item.id, "ECONOMICO", dataBase)
  
  if(enumerador.converter(item.situacao).valor in ["ATIVADO","INICIO", "REINICIO", "PROVISORIO", "REGULAR"] || possuiPendencia){ 
    referentes << [
      codigo: item.codigo,
      apartamento: item.apartamento,
      bloco: item.bloco,
      cep: item.cep,
      complemento: item.complemento,
      numero: item.numero,
      bairro: item.bairro,
      condominio: item.condominio,
      distrito: item.distrito,
      logradouro: [
        nome: item.logradouro?.nome,
        tipoLogradouroDescricao: item.logradouro?.tipoLogradouroDescricao
      ],
      loteamento: item.loteamento,
      municipio: item.municipio,
      economicoAtividade: respostaAtividadePrincipalEconomico
    ];
  }
}


se(parametros.tipo?.valor == 'CERTIDAO_NEGATIVA_CONTRIBUINTES'){
  enderecosContribuinte = FONTE_TRIBUTOS.contribuinte.enderecos.busca(
    parametros: [ idContribuinte: idContribuinte ]
  );
  
  endereco = ""
  enderecoMunicipio = ""
  enderecoEstado = ""
  
  percorrer(enderecosContribuinte) {
    referentes << [
      codigo: respostaCertidao.contribuinte.codigo,
      apartamento: item.apartamento,
      bloco: item.bloco,
      cep: item.cep,
      complemento: item.complemento,
      numero: item.numero,
      bairro: item.bairro,
      condominio: item.condominio,
      distrito: item.distrito,
      logradouro: [
        nome: item.logradouro?.nome,
        tipoLogradouroDescricao: item.logradouro?.tipoLogradouroDescricao
      ],
      loteamento: item.loteamento,
      municipio: item.municipio
    ];
    endereco = item.enderecoFormatado
    enderecoMunicipio = item.municipio.nome
    enderecoEstado = item.municipio.estado.nome
  }
}


se (enumerador.converter(respostaCertidao.tipoCertidaoNegativa).valor == 'CERTIDAO_NEGATIVA_CONTRIBUINTES') {
  
  //vencidos
  respostaDebitoVencido = FONTE_TRIBUTOS.debitos.busca(criterio: "situacao = 'ABERTO' and unica = 'NAO' and dtVencimento < '${dataBase}' and idContribuinte = ${idContribuinte}", primeiro: true)
  imprimir "testejessica " + respostaDebitoVencido.size() 
  se (respostaDebitoVencido.size() < 1){
    
    respostaDividaVencida = FONTE_TRIBUTOS.dividas.busca(criterio: "situacaoDivida = 'ABERTO' and dataVencimento < '${dataBase}' and contribuinte.id = ${idContribuinte}", primeiro: true)   
    se (respostaDividaVencida.size() < 1){  
      
      respostaParcelasVencidasParcelamentos = FONTE_TRIBUTOS.parcelamentos.parcelas.busca(criterio: "situacao = 'ABERTO' and dtVencimento < '${dataBase}' and parcelamento.contribuinte.id  = ${idContribuinte}", primeiro: true)
      se (respostaParcelasVencidasParcelamentos.size() < 1){
        
        //debito suspenso       
        respostaDebitoSuspensos = FONTE_TRIBUTOS.debitos.busca(criterio: "situacao = 'SUSPENSO' and idContribuinte = ${idContribuinte}", primeiro: true)  
        
        //a Vencer       
        respostaDebitoVencer = FONTE_TRIBUTOS.debitos.busca(criterio: "situacao = 'ABERTO' and unica = 'NAO' and dtVencimento >= ${dataBase} and idContribuinte = ${idContribuinte}", primeiro: true)        
        se(respostaDebitoVencer.size() < 1){
          
          respostaParcelasVencerParcelamentos = FONTE_TRIBUTOS.parcelamentos.parcelas.busca(criterio: "situacao = 'ABERTO' and dtVencimento >= '${dataBase}' and parcelamento.contribuinte.id  = ${idContribuinte}", primeiro: true)    
          imprimir respostaParcelasVencerParcelamentos
          se(respostaDebitoVencer.size() < 1){
            
            //suspenso
            respostaDividaSuspensa = FONTE_TRIBUTOS.dividas.busca(criterio: "situacaoDivida = 'SUSPENSA' and dataVencimento < '${dataBase}' and contribuinte.id = ${idContribuinte}", primeiro: true)
            
          }
        }
      }
    }
  }
  
  imprimir 'respostaDebitoVencido.size() '+respostaDebitoVencido
  imprimir 'respostaDividaVencida.size() '+respostaDividaVencida
  imprimir 'respostaParcelasVencidasParcelamentos.size() '+respostaParcelasVencidasParcelamentos
  imprimir 'respostaParcelasVencerParcelamentos.size() '+respostaParcelasVencerParcelamentos
  imprimir 'respostaDividaSuspensa.size() '+respostaDividaSuspensa
  imprimir 'respostaDebitoVencer.size() '+respostaDebitoVencer
  
  se (respostaDebitoVencido.size() > 1 || respostaDividaVencida.size() > 1 || respostaParcelasVencidasParcelamentos.size() > 1) {
    classificacaoCertidao = "CERTIDAO_POSITIVA"
  } senao {
    se (respostaParcelasVencerParcelamentos!=0 || respostaDebitoVencer.size() > 0) {
      classificacaoCertidao = "CERTIDAO_POSITIVA_COM_EFEITO_NEGATIVO"
    } senao {
      se (respostaDividaSuspensa!=0) {
        classificacaoCertidao = "CERTIDAO_POSITIVA_COM_EFEITO_NEGATIVO"         
      } senao {
        se(respostaDebitoSuspensos.size() > 0){
          classificacaoCertidao = "CERTIDAO_POSITIVA_COM_EFEITO_NEGATIVO" 
        }senao{
          classificacaoCertidao = "CERTIDAO_NEGATIVA"
        }
      }
    }
  } 
  
} senao {
  suspender "O script está configurado apenas para certidões negativas de contribuintes!"
}


imprimir classificacaoCertidao
respostaPenhora = FONTE_TRIBUTOS.dividas.busca(
  criterio: "contribuinte.id = " + idContribuinte + " and penhora = true", 
  primeiro: true
);

pagina = [
  penhora: respostaPenhora?.penhora,
  dataEmissao: respostaCertidao.dataEmissao,
  dataValidade: respostaCertidao.dataValidade.formatar("dd/MM/yyyy") == '01/01/1800' ? Datas.formatar(respostaCertidao.dataEmissao + 30.dias, 'dd/MM/yyyy') : respostaCertidao.dataValidade.formatar("dd/MM/yyyy"),
  finalidade: respostaCertidao.finalidade,
  comprovacao: respostaCertidao.comprovacao,
  informacoesComplementares: respostaCertidao.informacoesComplementares,
  nomeRequerente: respostaCertidao.nomeRequerente,
  ressalva: respostaCertidao.ressalva,
  contribuinte: [
    codigo: respostaCertidao.contribuinte.codigo,
    nome: respostaCertidao.contribuinte.nome,
    cpfCnpj: respostaCertidao.contribuinte.cpfCnpj,
    tipoPessoa: enumerador.converter(respostaCertidao.contribuinte.tipoPessoa),
    situacao: enumerador.converter(respostaCertidao.contribuinte.situacao),
  ],
  referentes: referentes,
  classificacaoCertidao: classificacaoCertidao,
  endereco: endereco,
  enderecoMunicipio: enderecoMunicipio,
  enderecoEstado: enderecoEstado,
  incricaoMunicipal: respostaCertidao.contribuinte.inscricaoMunicipal
];


fonteDinamica.inserirLinha(pagina);

retornar fonteDinamica;