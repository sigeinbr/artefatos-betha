//BFC não lê .XLS
//LER O ARQUIVO COMO .csv E GERAR TAMBÉM COMO .csv
//DEIXAR ARQUIVO .csv GUARDADO EM ALGUM LUGAR E LIBERAR PRO CLIENTE USAR, .csv JÁ FORMATADO
//Tem uma apresentação que tem ;, mas apresentações são usadas apenas para pegar o código do registro

//PARAMETROS
competencia = parametros.competencia.valor //É OBRIGATÓRIO?
arquivoCMED = parametros.arquivoCMED.valor

//CONVERTENDO O ARQUIVO CMED PARA MAPA
arquivoCMED_aberto = Arquivo.ler(arquivoCMED, 'csv')
mapaCMED = [:]

percorrer(enquanto: {arquivoCMED_aberto.contemProximaLinha()}){
  linhaCMED = arquivoCMED_aberto.lerLinha()
  
  chave = [
    codigoBR: linhaCMED[1],
    unidadeFornecimento: linhaCMED[4],
    apresentacao: linhaCMED[6],
    fabricanteCnpj: Numeros.numero(linhaCMED[7].replace('.','').replace('/','').replace('-',''))
  ]
  
  mapaCMED[chave] = linhaCMED[0]
}

//FORMATANDO COMPETENCIA
se(competencia?:false){
  ano = Numeros.numero(competencia.toString().esquerda(4))
  mes = Numeros.numero(competencia.toString().direita(2))
  competencia = Datas.data(ano,mes,1)
}

//DECLARANDO ARQUIVO
nomeArquivo = "Planilha padrão CMED" + (competencia ? "_${competencia.formatar("MMM").esquerda(3).maiusculo()}" : "")
arquivoBPS = Arquivo.novo("${nomeArquivo}.csv","csv")

//ESCREVENDO CABEÇALHOS
arquivoBPS.escrever("Data da Homologação ou Registro")
arquivoBPS.escrever("Número da Licitação ou Processo")
arquivoBPS.escrever("Número da Nota Fiscal")
arquivoBPS.escrever("Modalidade")
arquivoBPS.escrever("Tipo da Compra")
arquivoBPS.escrever("Ata do Registro de Preço")
arquivoBPS.escrever("Vigência")
arquivoBPS.escrever("CNPJ do Fornecedor")
arquivoBPS.escrever("Qualificação")
arquivoBPS.escrever("Código BR")
arquivoBPS.escrever("Código Unidade Fornecimento")
arquivoBPS.escrever("CNPJ Fabricante")
arquivoBPS.escrever("Registro ANVISA")
arquivoBPS.escrever("Quantidade")
arquivoBPS.escrever("Valor Unitário")
arquivoBPS.novaLinha()

//PEGANDO DADOS
fontePA = Dados.compras.v1.processosAdministrativos;

criterioPA = "formaContratacao.tipoContratacao = 'LICITACAO' and tipoObjeto.descricao = 'Compras BPS' and situacao = 'HOMOLOGADO'"
camposPA = "id,dataProcesso,formaContratacao(numeroSequencial,registroPreco,modalidade(modalidadeLegal))"
dadosPA = fontePA.busca(campos:camposPA, criterio:criterioPA)

percorrer (dadosPA) { ipa ->
  //PEGANDO OS ATOS FINAIS PARA PODER PEGAR A DATA DA HOMOLOGAÇÃO
  fonteAF = Dados.compras.v1.processosAdministrativos.atosFinais;
  camposAF = "dhAto"
  criterioAF = "tipoAto in ('HOMOLOGACAO_RATIFICACAO','HOMOLOGACAO_E_ADJUDICACAO') and processoAdministrativo.id = $ipa.id"
  dadosAF = fonteAF.busca(campos:camposAF,criterio:criterioAF).collect{it}.sort{it?.dhAto}.reverse()
  
  se(dadosAF[0]?.dhAto?.formatar('MM/yyyy') != competencia.formatar('MM/yyyy')){
    continuar()
  }
  
  //DE x PARA da modalidade
  modalidade = ""
  switch(ipa.formaContratacao.modalidade.modalidadeLegal){
    case "CONCORRENCIA" : modalidade = "Concorrência"; break;
    case "CONVITE" : modalidade = "Convite"; break;
    case "DISPENSA_LICITACAO" : modalidade = "Dispensa de Licitação"; break;
    case "INEXIGIBILIDADE" : modalidade = "Inexigibilidade de Licitação"; break;
    case {it in ["PREGAO_ELETRONICO","PREGAO_PRESENCIAL"]} : 
      modalidade = "Pregão"; break;
    case "TOMADA_PRECO" : modalidade = "Tomada de Preços"; break;
    default : modalidade = "Outro"; break;
  }
  
  //PEGANDO OS ITENS
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  criterioItens = "configuracao.processoAdministrativo.id = $ipa.id"
  camposItens = "material.camposAdicionais.padrao(codigo_br,cod_unidade_fornecimento,apresentacao),quantidade,total,material.descricao"
  dadosItens = fonteItens.busca(campos:camposItens,criterio:criterioItens)
  
  percorrer (dadosItens) { ii ->   
    //PEGANDO O FORNECEDOR
    fontePart = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
    criterioPart = "processoAdministrativo.id = $ipa.id and itemPropostaParticipante.item.id = $ii.id and situacao = 'VENCEU'"
    fornecedor = fontePart.busca(campos: "participante.fornecedor.pessoa.cpfCnpj,itemPropostaParticipante.marca",criterio:criterioPart, primeiro:true)
    
    //Chave para pegar o código de registro da ANVISA
    chave = [
      codigoBR: ii.material.camposAdicionais.padrao.codigo_br?:"",
      codigoUnidadeFornecimento: ii.material.camposAdicionais.padrao.cod_unidade_fornecimento?:"",
      apresentacao: ii.material.camposAdicionais.padrao.apresentacao?:"",
      fabricanteCnpj: fornecedor.itemPropostaParticipante.marca?:""
    ]
    
    arquivoBPS.escrever(dadosAF[0].dhAto.formatar('dd/MM/yyyy')) //Data da Homologação ou Registro
    arquivoBPS.escrever(ipa.formaContratacao.numeroSequencial?:"") //Número da Licitação ou Processo
    arquivoBPS.escrever("") //Número da Nota Fiscal
    arquivoBPS.escrever(modalidade) //Modalidade
    arquivoBPS.escrever("A") //Tipo da Compra - por hora
    arquivoBPS.escrever(ipa.formaContratacao.registroPreco ? "S" : "N") //Ata do Registro de Preço
    arquivoBPS.escrever(ipa.vigencia?:"") //Vigência
    arquivoBPS.escrever(fornecedor.participante.fornecedor.pessoa.cpfCnpj?:"") //CNPJ do Fornecedor
    arquivoBPS.escrever("") //Qualificação
    arquivoBPS.escrever(ii.material.camposAdicionais.padrao.codigo_br?:"") //Código BR
    arquivoBPS.escrever(ii.material.camposAdicionais.padrao.cod_unidade_fornecimento?:"") //Código Unidade Fornecimento
    arquivoBPS.escrever(fornecedor.itemPropostaParticipante.marca?:"") //CNPJ Fabricante
    arquivoBPS.escrever(mapaCMED[chave]?:"") //Registro ANVISA
    arquivoBPS.escrever(ii.quantidade) //Quantidade
    arquivoBPS.escrever(Numeros.arredonda(ii.total/ii.quantidade,2)) //Valor Unitário
    arquivoBPS.novaLinha()
  }
}

Resultado.arquivo(arquivoBPS)