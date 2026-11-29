def convertNumLei = { param -> 
  if(param != ""){
    tentar{
      param = Integer.valueOf(param)
    } tratar {
      tentar{
        param = Integer.valueOf(param.toString().take(param.toString().size()-1))
      }  
    } 
  }
  return param
}

def limpaTexto = { texto,tamanho ->
  if(texto=="[:]" || !texto){
    texto = ""
  }
  
  texto = texto.substituir("|"," ")
  .substituir("´´","")
  .substituir("º","")
  .substituir(";",",")
  .substituir("\n","")
  .substituir("–","-")
  .substituir("“","'")
  .substituir("”","'")
  .substituir("\r","")
  .substituir("’","'")
  .substituir("...",".")
  .substituir("..",".")
  .substituir("‘","'")
  .substituir("•", "")
  .substituir("¿","");
  
  texto = texto.esquerda(tamanho);
  return texto;
}

def newdadosLiquidacao(){ 
  return [
    liquidacao: [],
    vencimento: []
  ]
}

dataPrimeiroEnvio = parametros.dataPrimeiroEnvio.toString()
dhUltimoEnvio = parametros.dataHoraControleEnvio.toString() 
entidade = parametros.idEntidade.toString()

pagamentoDados = Dados.contabilidade.v1.pagamentosEmpenhos;
destinosDiarias = Dados.contabilidade.v1.destinosDiarias;
pagamentoLiquidacaoDados = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
fonteVencimentos = Dados.contabilidade.v1.vencimentos;

entidadeDados = Dados.suite.licenciamento.v1.entidades;
municipio = "";
entidadeDados.busca(campos:"municipio.nome",criterio:"id = $entidade",ordenacao: "id asc").each{ itemEntidade ->
  municipio = itemEntidade.municipio.nome;
}

escreverDiarias = Arquivo.novo("dados_diarias_doctos.txt", 'txt', [encoding: 'iso-8859-1' ]);
escreverDiarias.escrever("/");
escreverDiarias.novaLinha();
escreverDiarias.escrever("Dados_Diarias_Doctos");
escreverDiarias.novaLinha();
escreverDiarias.escrever("Exercicio;AnoEmpenho;Origem;Documento;NumDocto;TipoDoctoFiscal;NumeroDctoFiscal;TipoDocto;"+
                         "DescTipoDoctoFiscal;MatriculaFavorecido;NomeFavorecido;CargoFavorecido;DtEmissao;DtLiquidacao;"+
                         "DtVencimento;NumeroLei;Rubrica;Historico;DtSaida;DtRetorno;QtdDiarias;VlrUntDiaria;OrigemViagem;"+
                         "DestinoViagem;Justificativa;VeiculoUtilizado;ValorPago;DataControle;Operacao");
escreverDiarias.novaLinha();

pagamentos = [:]
liquidacoes = [:]
vencimentos = [:]
diarias = [:]
comprovantes = [:]

if(entidade in ['537','2782','5203','1839','1843','1841','2647','1844','1842','2646','1840',    '323']){
  
  filtro = "pagamento.estadoCadastro.prontoOuEmConversao = true and pagamento.empenho.natureza.numero like '____14%' or pagamento.empenho.natureza.numero like '____33%' and pagamento.data >= $dataPrimeiroEnvio";
  filtro += " and entidade.id in ($entidade)"; // @CON-41678 - Adicionado filtro pela entidade.
  
  pagamentoLiquidacaoDados.busca(campos:"pagamento(exercicio(ano), id, empenho(exercicio(ano), id, processoAdministrativo(numeroProcesso), credor(nome), diaria(finalidade)), data, baixa(valor), valorTotalPagamento), liquidacao(id)", criterio:filtro).each{ itemPagamento ->   
    
    pagamentos[itemPagamento.pagamento.id] = [
      idLiquidacao: itemPagamento.liquidacao.id,
      Exercicio: itemPagamento.pagamento.exercicio.ano,
      AnoEmpenho: itemPagamento.pagamento.empenho.exercicio.ano,
      Origem: (itemPagamento.pagamento.exercicio.ano == itemPagamento.pagamento.empenho.exercicio.ano?"OP":"EA"),
      Documento: itemPagamento.pagamento.id,
      NumDocto: itemPagamento.pagamento.empenho.id,
      TipoDoctoFiscal: "5",
      TipoDocto: "L",
      DescTipoDoctoFiscal: "Diária",
      CargoFavorecido: "",
      DtVencimento: "",
      Rubrica: "",
      DataControle: dataPrimeiroEnvio,
      Operacao: "I"
    ]
    
  }
  pagamentos.values().idLiquidacao.collate(100).each{ ids->
    
    fonteComprovantesLiquidacoes.busca(campos: "comprovanteVinculo(comprovante(camposAdicionais(padrao(valorUnitario, origem, numeroAto, dataSaida, tipoDiaria, dataRetorno, destino, quantidade)), numero, data, finalidade, valor)), liquidacao(exercicio(ano), empenho(exercicio(ano), id, diaria(credor(camposAdicionais(padrao(matricula)))), credor(nome), especificacao), id, data)", criterio:"liquidacao.entidade.id = $entidade and liquidacao.id in (${ids.join(',')})").each{ item ->
      
      if(item.comprovanteVinculo.comprovante.camposAdicionais.padrao.valorUnitario?:null) { continuar () }
      
      dataRetorno = item.comprovanteVinculo.comprovante.camposAdicionais.padrao.dataRetorno?item.comprovanteVinculo.comprovante.camposAdicionais.padrao.dataRetorno.formatar('yyyy-MM-dd'):""
      
      liquidacoes[item.liquidacao.id] = [
        NumeroDctoFiscal: item.comprovanteVinculo.comprovante.numero.replaceAll("[^0-9]", ""),
        MatriculaFavorecido: limpaTexto(item.liquidacao?.empenho?.diaria?.credor?.camposAdicionais?.padrao?.matricula?:"",10),
        NomeFavorecido: limpaTexto(item.liquidacao?.empenho?.credor?.nome?:"",30),
        DtEmissao: item.comprovanteVinculo.comprovante.data.formatar('yyyy-MM-dd'),
        DtLiquidacao: item.liquidacao.data.formatar('yyyy-MM-dd'),
        NumeroLei: convertNumLei(item.comprovanteVinculo.comprovante.camposAdicionais.padrao.numeroAto?:""),
        Historico: limpaTexto(item.liquidacao.empenho.especificacao,120),
        DtSaida: dataRetorno,
        DtRetorno: dataRetorno,
        QtdDiarias: (item.comprovanteVinculo.comprovante.camposAdicionais.padrao.quantidade?:""),
        VlrUntDiaria: (item.comprovanteVinculo.comprovante.camposAdicionais.padrao.valorUnitario?:0.00),
        OrigemViagem: Caracteres.esquerda(item.comprovanteVinculo.comprovante.camposAdicionais.padrao.origem?:"",50),
        DestinoViagem: Caracteres.esquerda(item.comprovanteVinculo.comprovante.camposAdicionais.padrao.destino?:"",100),
        Justificativa: limpaTexto(item.comprovanteVinculo.comprovante.finalidade,500),
        VeiculoUtilizado: Caracteres.esquerda(item.comprovanteVinculo.comprovante.camposAdicionais.padrao.placaVeiculo?:"",30),
        ValorPago: item.comprovanteVinculo.comprovante.valor
      ] 
      
    }
    
  }
  
  pagamentos.each{ key, ln ->
    liquidacao = liquidacoes[ln.idLiquidacao]
    
    if(liquidacao){
      
      escreverDiarias.escrever(ln.Exercicio + ";"); // Exercicio;
      escreverDiarias.escrever(ln.AnoEmpenho + ";"); // AnoEmpenho;
      escreverDiarias.escrever(ln.Origem + ";"); // Origem;
      escreverDiarias.escrever(ln.Documento + ";"); // Documento; // itemPagamento.id
      escreverDiarias.escrever(ln.NumDocto + ";"); // NumDocto; // itemPagamento.empenho.id
      escreverDiarias.escrever(ln.TipoDoctoFiscal + ";"); // TipoDoctoFiscal;
      escreverDiarias.escrever(liquidacao.NumeroDctoFiscal + ";"); // NumeroDctoFiscal;
      escreverDiarias.escrever(ln.TipoDocto + ";"); // TipoDocto;
      escreverDiarias.escrever(ln.DescTipoDoctoFiscal + ";"); // DescTipoDoctoFiscal;
      escreverDiarias.escrever(liquidacao.MatriculaFavorecido + ";"); // MatriculaFavorecido;
      escreverDiarias.escrever(liquidacao.NomeFavorecido + ";"); // NomeFavorecido;
      escreverDiarias.escrever(ln.CargoFavorecido + ";"); // CargoFavorecido;
      escreverDiarias.escrever(liquidacao.DtEmissao + ";"); // DtEmissao;
      escreverDiarias.escrever(liquidacao.DtLiquidacao + ";"); // DtLiquidacao;
      escreverDiarias.escrever(ln.DtVencimento + ";"); // DtVencimento;
      escreverDiarias.escrever(liquidacao.NumeroLei + ";"); // NumeroLei;
      escreverDiarias.escrever(ln.Rubrica + ";"); // Rubrica;
      escreverDiarias.escrever(liquidacao.Historico + ";"); // Historico;
      escreverDiarias.escrever(liquidacao.DtSaida + ";"); // DtSaida;
      escreverDiarias.escrever(liquidacao.DtRetorno + ";"); // DtRetorno;
      escreverDiarias.escrever(liquidacao.QtdDiarias + ";"); // QtdDiarias;
      escreverDiarias.escrever(liquidacao.VlrUntDiaria + ";"); // VlrUntDiaria;
      escreverDiarias.escrever(liquidacao.OrigemViagem + ";"); // OrigemViagem;
      escreverDiarias.escrever(liquidacao.DestinoViagem + ";"); // DestinoViagem;
      escreverDiarias.escrever(liquidacao.Justificativa + ";"); // Justificativa;
      escreverDiarias.escrever(liquidacao.VeiculoUtilizado + ";"); // VeiculoUtilizado;
      escreverDiarias.escrever(liquidacao.ValorPago + ";"); // ValorPago;
      escreverDiarias.escrever(ln.DataControle + ";"); // DataControle
      escreverDiarias.escrever(ln.Operacao + ";"); // Operacao
      escreverDiarias.novaLinha();
      
    }
  }
  
} else {
  
  filtro = "estadoCadastro.prontoOuEmConversao = true and data >= "+dataPrimeiroEnvio;
  filtro += " and entidade.id in ($entidade) and (empenho.natureza.numero like '____14%' or empenho.natureza.numero like '____33%') "; // @CON-41678 - Adicionado filtro pela entidade e elemento do empenho.
  
  pagamentoDados.busca(campos:"exercicio(ano), id, empenho(exercicio(ano), id, processoAdministrativo(numeroProcesso), natureza(numero), diaria(id, camposAdicionais(padrao(placa)), credor(nome, camposAdicionais(padrao(matricula, cargo))), data, finalidade), identificador), data, baixa(valor), valorTotalPagamento",criterio:filtro).each{ itemPagamento ->   
    
    descricaoNaturezas = [:];
    
    pagamentos[itemPagamento.id] = [
      identificador: itemPagamento.empenho.identificador,
      idDiaria: itemPagamento.empenho.diaria.id,
      
      Exercicio: itemPagamento.exercicio.ano,
      AnoEmpenho: itemPagamento.empenho.exercicio.ano,
      Origem: itemPagamento.exercicio.ano == itemPagamento.empenho.exercicio.ano ? "OP" : "EA",
      NumDocto: itemPagamento.empenho.id,
      MatriculaFavorecido: limpaTexto(itemPagamento.empenho.diaria.credor.camposAdicionais.padrao.matricula, 10),
      NomeFavorecido: itemPagamento.empenho.diaria.credor.nome,
      CargoFavorecido: itemPagamento?.empenho?.diaria?.credor?.camposAdicionais?.padrao?.cargo,
      DtEmissao: itemPagamento.empenho.diaria.data.formatar('yyyy-MM-dd'),
      Rubrica: itemPagamento.empenho.natureza.numero,
      finalidade: itemPagamento.empenho.diaria.finalidade,
      VeiculoUtilizado: limpaTexto(itemPagamento.empenho.diaria.camposAdicionais.padrao.placa,30),
      ValorPago: itemPagamento.valorTotalPagamento,
      
      idLiquidacao: 0,
      DtLiquidacao: "",
      DtVencimento: ""
    ]
    
  }
  
  pagamentos.keySet().collate(100).each{ ids ->
    pagamentoLiquidacaoDados.busca(campos: "liquidacao(data, id),pagamento(id)", criterio: "entidade.id in ($entidade) and pagamento.id in (${ids.join(',')})").each{
      pagamentos[it.pagamento.id]["idLiquidacao"] = it.liquidacao.id
      pagamentos[it.pagamento.id]["DtLiquidacao"] = it.liquidacao.data.formatar("yyyy-MM-dd")
    }
  }
  
  pagamentos.values().idLiquidacao.collate(100).each{ ids ->
    fonteVencimentos.busca(campos: "vencimento(data), liquidacao(id)", criterio: "entidade.id in ($entidade) and liquidacao.id in (${ids.join(',')})").each{
      vencimentos[it.liquidacao.id] = it.vencimento.data?it.vencimento.data.formatar("yyyy-MM-dd"):""
    }
  }  
  
  pagamentos.groupBy{it.value.identificador}.each{ 
    
    if(it.key == "DIARIA") {
      
      it.value.values().idDiaria.collate(100).each{ ids ->
        
        destinosDiarias.busca(campos:"id, dataPartida, dataRetorno, natureza(atoConcessao(numero, tipo(classificacao)), descricao), quantidade, municipioOrigem(nome), municipioDestino(nome), valor, atoConcessao(numero, anoCriacao), valorTotal, diaria(id)", criterio:"diaria.id in (${ids.join(',')})").each{ itemDestinoDiaria ->
          
          justificativa = "Origem:$itemDestinoDiaria.municipioOrigem.nome, Destino:$itemDestinoDiaria.municipioDestino.nome, Saída:";
          if(itemDestinoDiaria.dataPartida != Datas.data(1800,1,1)) {
            justificativa += itemDestinoDiaria.dataPartida.formatar('dd/MM/yyyy');
          }
          justificativa += ", Retorno:"
          if(itemDestinoDiaria.dataRetorno != Datas.data(1800,1,1)) {
            justificativa += itemDestinoDiaria.dataRetorno.formatar('dd/MM/yyyy');
          }
          justificativa += ", Valor Unitário:$itemDestinoDiaria.valor, Quantidade:$itemDestinoDiaria.quantidade ";
          
          dados = [
            justificativa: justificativa,
            NumDocto: itemDestinoDiaria.id,
            NumeroLei: convertNumLei("$itemDestinoDiaria.atoConcessao.numero${("" + itemDestinoDiaria.atoConcessao.anoCriacao).direita(2)}"),
            Historico: limpaTexto(itemDestinoDiaria?.natureza?.descricao?:"",120),
            DtSaida: itemDestinoDiaria.dataPartida != Datas.data(1800,1,1) ? itemDestinoDiaria.dataPartida.formatar('yyyy-MM-dd') : "",
            DtRetorno: itemDestinoDiaria.dataRetorno != Datas.data(1800,1,1) ? itemDestinoDiaria.dataRetorno.formatar('yyyy-MM-dd') : "",
            QtdDiarias: itemDestinoDiaria.quantidade,
            VlrUntDiaria: itemDestinoDiaria.valor,
            OrigemViagem: itemDestinoDiaria?.municipioOrigem?.nome?: municipio,
            DestinoViagem: limpaTexto(itemDestinoDiaria.municipioDestino?.nome?:"",100),
            ValorPago: itemDestinoDiaria.valorTotal
          ]
          
          if(diarias[itemDestinoDiaria.diaria.id]){
           diarias[itemDestinoDiaria.diaria.id] << dados
          }else{
          	diarias[itemDestinoDiaria.diaria.id] = [dados]
          }
          
        }
        
      }
      
    }else{
      
      it.value.values().idLiquidacao.collate(100).each{ ids ->
        
        fonteComprovantesLiquidacoes.busca(campos: "comprovanteVinculo(comprovante(camposAdicionais(padrao(valorUnitario, origem, numeroAto, dataSaida, tipoDiaria, dataRetorno, destino, quantidade)), numero, data, finalidade, valor, tipo(descricao))), liquidacao(exercicio(ano), empenho(exercicio(ano), id, diaria(credor(camposAdicionais(padrao(matricula)))), credor(nome, camposAdicionais(padrao(matricula, cargo))), especificacao), id, data)",criterio:"liquidacao.entidade.id = $entidade and liquidacao.id in (${ids.join(',')})").each{ item ->
          
          if(!comprovantes[item.liquidacao.id]){
            
            comprovantes[item.liquidacao.id] = [
              justificativa: item.comprovanteVinculo.comprovante.finalidade,
              Historico: item.liquidacao.empenho.especificacao,
              NumeroDctoFiscal: item.comprovanteVinculo.comprovante.numero.replaceAll("[^0-9]", ""),
              NomeFavorecido: item.liquidacao.empenho.credor.nome,
              DtEmissao: item.comprovanteVinculo.comprovante.data.formatar('yyyy-MM-dd'),
              DescTipoDoctoFiscal: Caracteres.esquerda(item.comprovanteVinculo.comprovante.tipo.descricao,50),
              MatriculaFavorecido: item.liquidacao.empenho.credor.camposAdicionais.padrao.matricula,
              cargo: item?.liquidacao?.empenho?.credor?.camposAdicionais?.padrao?.cargo?:"",
              OrigemViagem: municipio,
            ]
            
          }else{
            
            comprovantes[item.liquidacao.id]["Historico"] += ", "+item.liquidacao.empenho.especificacao
            
          }
          
        }
        
      }
      
    }
    
  }
  
  pagamentos.each{ key, pag ->
    pag["DtVencimento"] = vencimentos[pag.idLiquidacao]
    
    if(pag.identificador == "DIARIA"){
      diarias[pag.idDiaria].each{ diaria ->
        
        escreverDiarias.escrever((pag.Exercicio?:"") + ";"); // Exercicio;
        escreverDiarias.escrever((pag.AnoEmpenho?:"") + ";"); // AnoEmpenho;
        escreverDiarias.escrever((pag.Origem?:"") + ";"); // Origem;
        escreverDiarias.escrever((key?:"") + ";"); // Documento;
        escreverDiarias.escrever((diaria?.NumDocto?:"") + ";"); // NumDocto;
        escreverDiarias.escrever("5" + ";"); // TipoDoctoFiscal;
        escreverDiarias.escrever((pag?.idDiaria?:"0") + ";"); // NumeroDctoFiscal;
        escreverDiarias.escrever("O" + ";"); // TipoDocto;
        escreverDiarias.escrever("Diária" + ";"); // DescTipoDoctoFiscal;
        escreverDiarias.escrever(limpaTexto(pag?.MatriculaFavorecido?:"", 10) + ";"); // MatriculaFavorecido;
        escreverDiarias.escrever(limpaTexto(pag?.NomeFavorecido?:"", 30) + ";"); // NomeFavorecido;
        escreverDiarias.escrever(limpaTexto(pag?.CargoFavorecido?:"", 30) + ";"); // CargoFavorecido;
        escreverDiarias.escrever((pag?.DtEmissao?:"") + ";"); // DtEmissao;
        escreverDiarias.escrever((pag.DtLiquidacao?:"") + ";"); // DtLiquidacao;
        escreverDiarias.escrever((pag.DtVencimento?:"") + ";"); // DtVencimento;
        escreverDiarias.escrever((diaria?.NumeroLei?:"0") + ";"); // NumeroLei;
        escreverDiarias.escrever((pag.Rubrica?:"") + ";"); // Rubrica;
        escreverDiarias.escrever(limpaTexto(diaria?.Historico?:"", 120) + ";"); // Historico;
        escreverDiarias.escrever((diaria?.DtSaida?:"") + ";"); // DtSaida;
        escreverDiarias.escrever((diaria?.DtRetorno?:"") + ";"); // DtRetorno;
        escreverDiarias.escrever((diaria?.QtdDiarias?:"0") + ";"); // QtdDiarias;
        escreverDiarias.escrever((diaria?.VlrUntDiaria?:"0") + ";"); // VlrUntDiaria;
        escreverDiarias.escrever((diaria?.OrigemViagem?:"") + ";"); // OrigemViagem;
        escreverDiarias.escrever(limpaTexto(diaria?.DestinoViagem?:"", 100) + ";"); // DestinoViagem;
        escreverDiarias.escrever(limpaTexto((pag.finalidade?:"") + ". " + (diaria?.justificativa?:""), 500) + ";"); // Justificativa;
        escreverDiarias.escrever(limpaTexto(pag.VeiculoUtilizado?:"", 30) + ";"); // VeiculoUtilizado;
        escreverDiarias.escrever((diaria?.ValorPago?:"0") + ";"); // ValorPago;
        escreverDiarias.escrever((dataPrimeiroEnvio?:"") + ";"); // DataControle
        escreverDiarias.escrever("I" + ";"); // Operacao
        escreverDiarias.novaLinha(); 
        
      }
     
    }else{
      
      comprovante = comprovantes[pag?.idLiquidacao?:0]
      TipoDocto = ""
      NumeroDctoFiscal = "0"	
      DescTipoDoctoFiscal = ""  
      MatriculaFavorecido = ""
      NomeFavorecido = ""
      CargoFavorecido = ""
      DtEmissao = ""
      Historico = ""
      justificativa = ""  
      
      if(comprovante){
        
        TipoDocto = "L"
        NumeroDctoFiscal = comprovante?.NumeroDctoFiscal?:"0"	
        DescTipoDoctoFiscal = comprovante?.DescTipoDoctoFiscal?:""  
        MatriculaFavorecido = comprovante?.MatriculaFavorecido?:""
        NomeFavorecido = comprovante?.NomeFavorecido?:""
        CargoFavorecido = comprovante?.CargoFavorecido?:""
        DtEmissao = comprovante?.DtEmissao?:""
        Historico = comprovante?.Historico?:""
        justificativa = comprovante?.justificativa?:""  
        
      }
      
      escreverDiarias.escrever((pag.Exercicio?:"") + ";"); // Exercicio;
      escreverDiarias.escrever((pag.AnoEmpenho?:"") + ";"); // AnoEmpenho;
      escreverDiarias.escrever((pag.Origem?:"") + ";"); // Origem;
      escreverDiarias.escrever((key?:"") + ";"); // Documento;
      escreverDiarias.escrever((pag?.NumDocto?:"") + ";"); // NumDocto;
      escreverDiarias.escrever("5" + ";"); // TipoDoctoFiscal;
      escreverDiarias.escrever((NumeroDctoFiscal?:"0") + ";"); // NumeroDctoFiscal;
      escreverDiarias.escrever((TipoDocto?:"") + ";"); // TipoDocto;
      escreverDiarias.escrever((DescTipoDoctoFiscal?:"") + ";"); // DescTipoDoctoFiscal;
      escreverDiarias.escrever(limpaTexto(MatriculaFavorecido?:"", 10) + ";"); // MatriculaFavorecido;
      escreverDiarias.escrever(limpaTexto(NomeFavorecido?:"", 30) + ";"); // NomeFavorecido;
      escreverDiarias.escrever(limpaTexto(CargoFavorecido?:"", 30) + ";"); // CargoFavorecido;
      escreverDiarias.escrever((DtEmissao?:"") + ";"); // DtEmissao;
      escreverDiarias.escrever((pag.DtLiquidacao?:"") + ";"); // DtLiquidacao;
      escreverDiarias.escrever((pag.DtVencimento?:"") + ";"); // DtVencimento;
      escreverDiarias.escrever((""?:"") + ";"); // NumeroLei;
      escreverDiarias.escrever((pag.Rubrica?:"") + ";"); // Rubrica;
      escreverDiarias.escrever(limpaTexto(Historico?:"", 120) + ";"); // Historico;
      escreverDiarias.escrever(("2030-01-01"?:"") + ";"); // DtSaida;
      escreverDiarias.escrever(("1900-01-01"?:"") + ";"); // DtRetorno;
      escreverDiarias.escrever(("0"?:"") + ";"); // QtdDiarias;
      escreverDiarias.escrever(("0"?:"") + ";"); // VlrUntDiaria;
      escreverDiarias.escrever((municipio?:"") + ";"); // OrigemViagem;
      escreverDiarias.escrever("" + ";"); // DestinoViagem;
      escreverDiarias.escrever(limpaTexto((pag.finalidade?:"") + ". " + (justificativa?:""), 500) + ";"); // Justificativa;
      escreverDiarias.escrever(limpaTexto(pag.VeiculoUtilizado?:"", 30) + ";"); // VeiculoUtilizado;
      escreverDiarias.escrever((pag?.ValorPago?:"0") + ";"); // ValorPago;
      escreverDiarias.escrever((dataPrimeiroEnvio?:"") + ";"); // DataControle
      escreverDiarias.escrever("I" + ";"); // Operacao
      escreverDiarias.novaLinha(); 
      
    }
    
  }
  
}

Resultado.arquivo(escreverDiarias);

retornar escreverDiarias;
