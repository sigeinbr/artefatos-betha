//Carrega os parametros
p_entidades = parametros.p_entidades.selecionados.valor;
p_exercicio = parametros.p_exercicio.valor;
listEntidades = ("" + p_entidades).expressao(~/[\[\]]/).substituirPor("");

//Url Produção
p_url = 'https://portaldogestor.betha.cloud/service-layer-portal-gestor/api/contratos/';

//Url Teste
//p_url = 'https://portaldogestor.test.betha.cloud/service-layer-portal-gestor/api/contratos/';

apiTotalLicitacoes = importar("portaldogestor.totallicitacoes");
apiLicitacoesMaiores = importar("portaldogestor.licitacoesmaiores");
apiLicitacoesMenores = importar("portaldogestor.licitacoesmenores");
utils = importar("portaldogestor.utilidades");

hostPortalGestor = p_url+"totallicitacoes";

p_chave = ''

p_entidades.each{it->  
  fonteConfiguracaoPortalGestor = Dados.compras.v1.configuracaoPortalGestor;
  dadosConfiguracaoPortalGestor = fonteConfiguracaoPortalGestor.busca(campos: "chaveAcesso, entidade.id")
  percorrer (dadosConfiguracaoPortalGestor) { itemConfiguracaoPortalGestor ->
    val = itemConfiguracaoPortalGestor.entidade.id.toString()
    if(val == it.toString()){
      p_chave = itemConfiguracaoPortalGestor.chaveAcesso;      
    }
  }
}


if(p_chave == '' ||  p_chave == null) {
  suspender 'Não foi identificado nenhuma chave de integração.\nAcesse o sistema responsável pela integração,\nentre no gerenciador de acessos e cadastre uma chave de integração valida';
}

//Verifica se a chave de acesso é válida
respostaServico = Http.servico(hostPortalGestor)
.cabecalho('Authorization', 'Bearer ' + p_chave)
.cabecalho('Content-Type', 'application/json').GET();

if (respostaServico.codigo() == 401) {
  suspender 'Token inválido, verifique sua configuração';
}

camposAtosFinais = "dhAto, processoAdministrativo(id, objeto, numeroProcesso, tipoObjeto(tipoObjeto), formaContratacao(numeroSequencial, anoSequencial, numeroChamadaPublica, modalidade(sigla)), formaJulgamento(formaEspecial))";
criterioAtosFinais = "entidade.id in ($listEntidades) and tipoAto not in ('ANULACAO', 'REVOGACAO')";
ordenacaoAtosFinais = 'dhAto desc';

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos.atosFinais.busca(campos: camposAtosFinais, criterio: criterioAtosFinais, ordenacao: ordenacaoAtosFinais);

siglaModalidade = "";
nroLicitacao = "";
anoLicitacao = "";
objProcessoAdm = "";
idProcesso = 0;
mapaTemp = [:];

percorrer(fonteProcessosAdministrativos){ itemProcessoAdm ->
  idProcesso = itemProcessoAdm.processoAdministrativo.id;
  
  //Não possui filtro na fonte
  if (itemProcessoAdm.dhAto.ano == p_exercicio && itemProcessoAdm.processoAdministrativo.tipoObjeto.tipoObjeto != 'ALIENACAO') {
    
    valorProcesso = 0;
    
    //Cria o agrupamento dos dados
    siglaModalidade = itemProcessoAdm.processoAdministrativo.formaContratacao.modalidade.sigla?:" ";
    nroLicitacao = itemProcessoAdm.processoAdministrativo.formaContratacao.numeroSequencial?:itemProcessoAdm.processoAdministrativo.formaContratacao.numeroChamadaPublica?:"";
    anoLicitacao = itemProcessoAdm.processoAdministrativo.formaContratacao.anoSequencial;
    objProcessoAdm = itemProcessoAdm.processoAdministrativo.objeto?:"";
    
    grupo = [
      edital: siglaModalidade+'-'+nroLicitacao+'/'+anoLicitacao,
      nome: utils.removerCaracteresEspeciais(objProcessoAdm)
    ];
    
    //Busca os valores dos processos
    formaEspecialJulgamento = itemProcessoAdm.processoAdministrativo.formaJulgamento.formaEspecial;
    
    if (formaEspecialJulgamento != 'CRED_QTD_FIXA' && formaEspecialJulgamento != 'CRED_QTD_RATEADA' && formaEspecialJulgamento != 'CRED_QTD_LIVRE') {
      
      camposParticipante = 'valorTotal';
      criterioParticipante = "entidade.id in ($listEntidades) and processoAdministrativo.id = $idProcesso and participanteClassificacao.situacao = 'VENCEU'";
      
      fonteParticipante = Dados.compras.v1.processosAdministrativos.participantes.itens.busca(campos: camposParticipante, criterio: criterioParticipante)
      
      percorrer(fonteParticipante){ itemParticipante ->
        valorProcesso += itemParticipante.valorTotal;
      }
      
    } else {
      camposItemProcesso = 'total';
      criterioItemProcesso = "entidade.id in ($listEntidades) and configuracao.processoAdministrativo.id = $idProcesso";
      
      fonteItemProcesso = Dados.compras.v1.processosAdministrativos.itens.busca(campos: camposItemProcesso, criterio: criterioItemProcesso);
      
      percorrer(fonteItemProcesso){ itemItemProcesso ->
        valorProcesso += itemItemProcesso.total;
      }
      
    }
    
    //Cria map para agrupamento dos valores
    if (mapaTemp[grupo]) {
      mapaTemp[grupo] = [
        mValor: mapaTemp[grupo].mValor + valorProcesso
      ]
    } else {
      mapaTemp[grupo] = [
        mValor: valorProcesso
      ]
    }
    
  }
  
}

mapaProcesso = [:]

//Remove os valores zerados do Map
mapaTemp.each { k, v ->
  if (v.mValor != 0) {
    mapaProcesso.put(k,v);
  }
}

apiTotalLicitacoes.enviaDados(mapaProcesso, listEntidades, p_entidades, p_exercicio, p_url, p_chave);
apiLicitacoesMaiores.enviaDados(mapaProcesso, listEntidades, p_entidades, p_exercicio, p_url, p_chave);
apiLicitacoesMenores.enviaDados(mapaProcesso, listEntidades, p_entidades, p_exercicio, p_url, p_chave);
