DadosPrincipal = Dados.tributos.v2;

esquema = [
  nroDocumento: Esquema.inteiro,
  idTransferencia: Esquema.inteiro,
  anoTransferencia: Esquema.inteiro,
  codigoReduzidoTransferencia: Esquema.inteiro,
  nroProcesso: Esquema.caracter,
  dtEmissao: Esquema.data,
  comentario: Esquema.caracter,
  valorBenfeitorias: Esquema.numero,
  valorTerras: Esquema.numero,
  valorFinanciado: Esquema.numero,
  valorItbi: Esquema.numero,
  imovel: Esquema.objeto([
    codigoImovel: Esquema.inteiro,
    numero: Esquema.caracter,
    quadra: Esquema.caracter,
    lote: Esquema.caracter,
    inscricaoImobiliaria: Esquema.caracter,
    distrito: Esquema.caracter,
    logradouro: Esquema.caracter,
    bairro: Esquema.caracter,
    cep: Esquema.caracter,
    areaTotalConstruida: Esquema.numero,
    areaTotalTerras: Esquema.numero,
    matricula: Esquema.caracter,
  ]),
  comprador: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    logradouro: Esquema.caracter,
    bairro: Esquema.caracter,
    cidade: Esquema.caracter,
    uf: Esquema.caracter,
    cep: Esquema.caracter,
    telefone: Esquema.caracter
  ]),
  vendedor: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    logradouro: Esquema.caracter,
    bairro: Esquema.caracter,
    cidade: Esquema.caracter,
    uf: Esquema.caracter,
    cep: Esquema.caracter,
    telefone: Esquema.caracter
  ])
];
fonte = Dados.dinamico.v2.novo(esquema);

fonteCertidao = DadosPrincipal.certidaoITBI;
fonteTransferenciaImoveis = DadosPrincipal.transferenciaImoveis;

percorrer(fonteCertidao.busca(parametros: [
  ano: parametros.ano.valor,
  nroDocumento: parametros.nroDocumento.valor
])) { certidao ->

  percorrer (fonteCertidao.imoveis.busca(parametros: [
    ano: parametros.ano.valor,
    nroDocumento: parametros.nroDocumento.valor
  ])) { imovel ->

    comentario = '';
    percorrer(fonteCertidao.processos.busca(parametros: [
      ano: parametros.ano.valor,
      nroDocumento: parametros.nroDocumento.valor,
      idImovel: imovel.idImovel
    ])) {
      se (!comentario.vazio()) {
        comentario += '	| ';
      }
    	comentario += item.nroProcesso + ' - ' + item.comentario;
    }
    
    percorrer (fonteCertidao.vendas.busca(parametros: [
      ano: parametros.ano.valor,
      nroDocumento: parametros.nroDocumento.valor,
      idImovel: imovel.idImovel
    ])) { venda ->

      percorrer (fonteCertidao.vendas.detalhes.busca(parametros: [
        ano: parametros.ano.valor,
        nroDocumento: parametros.nroDocumento.valor,
        idVenda: venda.idVenda
      ])) { detalheVenda ->

        linha = [
          nroDocumento: parametros.nroDocumento.valor,
          idTransferencia: certidao.idTransferencia,
          anoTransferencia: certidao.anoTransferencia,
          codigoReduzidoTransferencia: certidao.codigoTransferencia,
          dtEmissao: certidao.dtEmissao,
          vendedor: [
            nome: venda.vendedor.nome,
            cpfCnpj: venda.vendedor.cpfCnpj,
            logradouro: venda.enderecoVendedor.logradouro.tipoLogradouroAbreviatura + ' ' + venda.enderecoVendedor.logradouro.nome,
            bairro: venda.enderecoVendedor.bairro.nome,
            cidade: venda.enderecoVendedor.municipio.nome,
            uf: venda.enderecoVendedor.municipio.uf,
            cep: venda.enderecoVendedor.cep,
            telefone: venda.telefoneVendedor
          ],
          comprador: [
            nome: detalheVenda.comprador.nome,
            cpfCnpj: detalheVenda.comprador.cpfCnpj,
            logradouro: detalheVenda.enderecoComprador.logradouro.tipoLogradouroAbreviatura + ' ' + detalheVenda.enderecoComprador.logradouro.nome,
            bairro: detalheVenda.enderecoComprador.bairro.nome,
            cidade: detalheVenda.enderecoComprador.municipio.nome,
            uf: detalheVenda.enderecoComprador.municipio.uf,
            cep: detalheVenda.enderecoComprador.cep,
            telefone: detalheVenda.telefoneComprador
          ],
          imovel: [
            numero: imovel.endereco.numero,
            quadra: imovel.endereco.quadra,
            lote: imovel.endereco.lote,
            inscricaoImobiliaria: imovel.inscricaoImobiliaria,
            distrito: imovel.endereco.distrito.nome,
            logradouro: imovel.endereco.logradouro.tipoLogradouroAbreviatura + ' ' + imovel.endereco.logradouro.nome,
            bairro: imovel.endereco.bairro.nome,
            cep: imovel.endereco.cep,
            areaTotalConstruida: detalheVenda.vlAreaConstruidaTransferida, /*vlAreaTotalTerrenoUnidade*/
            areaTotalTerras: detalheVenda.vlAreaTerritorialTransferida, /*vlAreaTotalTerrenoUnidade*/
            matricula: imovel.matriculaImovel,
            codigoImovel: imovel.codigoImovel,
            
          ],
          comentario: comentario,
          valorBenfeitorias: detalheVenda.vlBenfeitorias,
          valorTerras: detalheVenda.vlDeclarado,
          valorFinanciado: detalheVenda.vlFinanciado,
          valorItbi: detalheVenda.vlItbi ?: imovel.vlItbi
        ];

        imprimir linha;

        fonte.inserirLinha(linha);
      }
    }
  }  
}


retornar fonte;
