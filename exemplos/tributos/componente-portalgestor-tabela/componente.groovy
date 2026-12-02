FONTE = Dados.tributos.v2;
NOME_TABELA = "Integração com Portal do Gestor";
URL_PROD = 'https://portaldogestor.betha.cloud/service-layer-portal-gestor/api/arrecadacao/'
URL_TEST = 'https://portaldogestor.test.betha.cloud/service-layer-portal-gestor/api/arrecadacao/'
urlBaseSelecionada = URL_PROD

buscarTabela = {
  
  imprimir 'Buscando tabela auxiliar';
  retornoBusca = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);
  
  if (retornoBusca) {
    if (!retornoBusca?.campos) {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Nenhum campo encontrado.";
    }
    if (retornoBusca?.campos[0]?.descricao != 'service') {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Campo 'service' não encontrado.";
    }
    if (retornoBusca?.campos[1]?.descricao != 'exercicio') {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Campo 'exercicio' não encontrado.";
    }
    if (retornoBusca?.campos[2]?.descricao != 'idLote') {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Campo 'idLote' não encontrado.";
    }
    if (retornoBusca?.campos[3]?.descricao != 'protocoloExecucao') {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Campo 'protocoloExecucao' não encontrado.";
    }
    if (retornoBusca?.campos[4]?.descricao != 'dhExecucao') {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Campo 'dhExecucao' não encontrado.";
    }
    if (retornoBusca?.campos[5]?.descricao != 'idGerado') {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Campo 'idGerado' não encontrado.";
    }
    
    return retornoBusca;
  } else {
    tabelaIntegracao = [
      descricao: NOME_TABELA,
      campos: [
        [
          descricao: "service",
          index: 0,
          exibe: true,
          tamanho: 100,
          tipo: "TEXTO"
        ],
        [
          descricao: "exercicio",
          index: 1,
          exibe: true,
          tipo: "NUMERO"
        ],
        [
          descricao: "idLote",
          index: 2,
          exibe: true,
          tamanho: 100,
          tipo: "TEXTO"
        ],
        [
          descricao: "protocoloExecucao",
          index: 3,
          exibe: false,
          tamanho: 100,
          tipo: "TEXTO"
        ],
        [
          descricao: "dhExecucao",
          index: 4,
          exibe: true,
          tipo: "DATAHORA"
        ],
        [
          descricao: "idGerado",
          index: 5,
          exibe: true,
          tipo: "NUMERO"
        ],
        
      ]
    ];
    imprimir 'Criando tabela auxiliar';
    retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
    return retorno;
  }
}

buscarRegistro = { codigoTabela, servico, exercicio ->
  imprimir 'Registro tabela auxiliar';
  registroIdGerado = FONTE.tabelaAuxiliar.registros.busca(
    criterio: "campo1 = '$servico' and campo2 = '$exercicio' and campo6 is not null", 
    parametros: [codigoTabelaAuxiliar: codigoTabela],
    primeiro: true
  );
  if (registroIdGerado) {
    return registroIdGerado;
  }
  registros = FONTE.tabelaAuxiliar.registros.busca(
    criterio: "campo1 = '$servico' and campo2 = '$exercicio'", 
    parametros: [codigoTabelaAuxiliar: codigoTabela]
  );
  return registros[0] ? registros.last() : nulo;
}

criarRegistro = { codigoTabela, servico, exercicio, idLote, protocolo, idGerado = 0 ->
  post = [
    campo1: servico,
    campo2: exercicio,
    campo3: idLote,
    campo4: protocolo,
    campo5: Datas.hoje()
  ];
  if (idGerado && idGerado > 0) {
    post['campo6'] = idGerado;
  }
  imprimir 'Criando registro tabela auxiliar';
  registro = FONTE.tabelaAuxiliar.registros.cria(
    conteudo: post, 
    parametros: [codigoTabelaAuxiliar: codigoTabela]
  );
  return registro
}

atualizarRegistro = { original, idGerado ->
  updated = [
    campo1: original.campo1,
    campo2: original.campo2,
    campo3: original.campo3,
    campo4: original.campo4,
    campo5: Datas.hoje(),
    campo6: idGerado
  ];
  registro = FONTE.tabelaAuxiliar.registros.atualiza(
    conteudo: updated, 
    parametros: [codigoTabelaAuxiliar: original.codigoTabelaAuxiliar, idRegistro: original.id]
  );
  return registro
}

realizarDelete = { urlServico, content, idGerado = 0 ->
  servico = getServico(urlServico)
  resposta = ''
  idGerado = Numeros.numero(idGerado.toString())
  
  if (idGerado > 0) {
    content[content.keySet().last()]['idGerado'] = [ id: idGerado ]
    resposta = servico.DELETE(content, Http.JSON)
  } else {
    suspender 'Erro ao excluir registro! Sem idGerado!'
  }
  
  message = ''
  retorno = 0
  
  tentar {
    if (resposta.ehJson()) {
      responseJson = resposta.json()
      //imprimir "(DELETE) Resposta json $urlServico: " + responseJson
      message = responseJson?.message
      retorno = responseJson?.idLote
    } else {
      //imprimir "(DELETE) Resposta $urlServico: " + resposta.conteudo()
      message = resposta.conteudo()
    }
  } tratar {
    imprimir '(DELETE) Resposta $urlServico: ' + resposta.conteudo()
    message = resposta.conteudo()
  }
  if (!resposta.sucesso()) {
    imprimir "JSON enviado: " + content;
    suspender 'Erro excluir informações no portal do gestor!' + (message ? "\n$message" : '')
  }
  return retorno
}

getServico = { url ->
  servico = Http.servico(urlBaseSelecionada + url)
  .chaveIntegracao(Variavel.INTEGRACAO_PORTAL)
  
  return servico
}


validarDados = { exercicio, codTabela ->
  
  listaServicos = ['powernumbers', 'empresasalvara', 'empresasiptu', 'empresasiss', 'empresasoutros', 'dividaprotestadanaoprotestada', 'dividavaloracumulado', 'tributospendentespagamento', 'maioresvaloresdivida', 'maioresvaloresprotestados']
  
  // SEM IDLOTE (APAGADA DA TABELA)
  imprimir "+- Verificando dados sem idLote..."
  registros = FONTE.tabelaAuxiliar.registros.busca(
    criterio: "campo3 is null and campo2int = ${exercicio}",
    parametros: [codigoTabelaAuxiliar: codTabela]
  )
  totalRegistros = registros.size()
  imprimir "¦ └───── Total de registros: ${totalRegistros}"
  
  if(totalRegistros > 0){
    for(def itRegistros : registros){
      deletarRegistros = FONTE.tabelaAuxiliar.registros.exclui(parametros:["codigoTabelaAuxiliar": itRegistros.codigoTabelaAuxiliar, "idRegistro": itRegistros.id],primeiro: true)
    }
    imprimir "¦ └───── deletado todos os registros sem idLote... [OK]";
  }
  imprimir "¦"
  
  // SEM IDGERADO (ADICIONA NA TABELA)
  imprimir "+- Verificando dados sem idGerado..."
  for(def item : listaServicos){
    registros = FONTE.tabelaAuxiliar.registros.busca(
      criterio: "campo1 = '${item}' and campo6 is null and campo2int = ${exercicio}",
      parametros: [codigoTabelaAuxiliar: codTabela]
    )
    totalRegistros = registros.size()
    imprimir "¦ └───── [${item}] Total de registros: ${totalRegistros}"
    if(totalRegistros > 0){
      imprimir "¦ └───── Iniciando o processamento dos dados..."
      tentar {
        for(def itRegistros : registros){
          tentativas = 0;
          statusLote = 'N';
          idLote = ''
          
          percorrer(enquanto: {statusLote == 'N' || statusLote == 'M'}) {
            tentativas += 1;
            respostaGet = getServico("${itRegistros.campo1}/${itRegistros.campo3}").GET()
            
            if (respostaGet.json()?.statusLote == 'N' || respostaGet.json()?.statusLote == 'M'){
              // AINDA NÃO FOI PROCESSADO
              if(tentativas == 20){
                idLote = 'ERRO'
                statusLote = 'P'
              }
              esperar 20.segundo;
            } else {
              if (respostaGet.json()?.retorno?.status[0] != 'SUCESSO') {
                mensagem = respostaGet.json()
                idLote = 'ERRO';
                statusLote = 'P'
              } else {
                statusLote = 'P'
                idLote = respostaGet.json()?.retorno?.idGerado[0].id
              }
            }
          }
          
          updated = [
            id: itRegistros.id,
            codigoTabelaAuxiliar: itRegistros.codigoTabelaAuxiliar,
            campo6: idLote
          ];
          
          FONTE.tabelaAuxiliar.registros.atualiza(
            conteudo: updated,
            parametros: [
              codigoTabelaAuxiliar: itRegistros.codigoTabelaAuxiliar,
              idRegistro: itRegistros.id
            ]
          )
        }
        
        imprimir "¦ └───── idGerado(s) adicionado(s) na tabela [OK]"
      } tratar {
        suspender excecao
      }
    }
  }
  imprimir "¦"
  
  // DADOS DO MESMO ANO PARA O MESMO SERVIÇO (DEIXA APENAS O ÚLTIMO REGISTRO)
  imprimir "+- Verificando dados duplicados de cada serviço para o mesmo ano..."
  
  for(def item : listaServicos){
    registros = FONTE.tabelaAuxiliar.registros.busca(
      criterio: "campo1 = '${item}' and campo2int = ${exercicio}",
      parametros: [codigoTabelaAuxiliar: codTabela]
    )
    totalRegistros = registros.size()
    imprimir "¦ └───── [${item}] Total de registros: ${totalRegistros}"
    
    if(totalRegistros > 1){
      // PEGA O ÚLTIMO REGISTRO COM BASE NA DATA
      ultimoRegistro = FONTE.tabelaAuxiliar.registros.busca(
        criterio: "campo1 = '${item}' and campo2int = ${exercicio}",
        parametros: [codigoTabelaAuxiliar: codTabela],
        ordenacao: "dataHoraCriacao desc",
        primeiro: true
      )
      
      // DELETA TODOS OS OUTROS REGISTROS DESSE SERVIÇO
      registrosDeletar = FONTE.tabelaAuxiliar.registros.busca(
        criterio: "campo1 = '${item}' and campo2int = ${exercicio} and campo3 != '${ultimoRegistro.campo3}'",
        parametros: [codigoTabelaAuxiliar: codTabela]
      )
      for(def itensDeletar : registrosDeletar){
        idLote = ''
        idGerado = itensDeletar?.campo6
        
        content = [
          idIntegracao: contextoExecucao.idProtocolo,
          debitos: [
            idGerado: idGerado
          ]
        ]
        
        // APAGA DO PORTAL DO GESTOR
        if (idGerado) {
          idLote = realizarDelete(item, content, idGerado)
        }
        
        // APAGA DAS TABELAS AUXILIARES
        deletarRegistroTabela = FONTE.tabelaAuxiliar.registros.exclui(parametros:["codigoTabelaAuxiliar": codTabela, "idRegistro": itensDeletar.id],primeiro: true)
      }
      imprimir "¦ └───── registros duplicados deletados com sucesso! [OK]"
    }
  }
}

Scripts.exportar(
  buscarTabela: buscarTabela,
  buscarRegistro: buscarRegistro,
  criarRegistro: criarRegistro,
  atualizarRegistro: atualizarRegistro,
  validarDados: validarDados
);
