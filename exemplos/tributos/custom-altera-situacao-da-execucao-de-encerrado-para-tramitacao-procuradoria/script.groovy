arquivo = Arquivo.novo('Registro_de_execucao.txt');

datahora = Datas.hoje().formatar('dd/MM/yyyy  HH:mm:ss');

ticket = parametros.Ticket.valor;
processo =  parametros.processo.selecionados.join(',');

fonteExecucoesFiscais = Dados.procuradoria.v2.execucoesFiscais;

filtroExecucoesFiscais = "id in(${processo}) and situacao = 'ENCERRADO'"
//filtroExecucoesFiscais = "processo in('00096627620228190045','00128236520208190045','00197732720198190045','00197585820198190045') and situacao = 'ENCERRADO'"

dadosExecucoesFiscais = fonteExecucoesFiscais.buscar(criterio: filtroExecucoesFiscais)

arquivo.escrever("Parâmetros usados na alteração de dados - Solicitação do ticket: " + ticket + ' - ' + datahora )
arquivo.novaLinha()
arquivo.escrever("Situação Atual dos processos de execução: " + " ENCERRADO " )
arquivo.novaLinha()
arquivo.escrever("Situação Após alterações: " + " TRAMITACAO/T ")
arquivo.novaLinha()
arquivo.novaLinha()

execucoes = [];

percorrer (dadosExecucoesFiscais) { dadosExecucoesFiscais ->
  
  imprimir dadosExecucoesFiscais.processo
  
 execucoes << [
    idIntegracao: 'PATCH Ticket '+ ticket + ' - ' + dadosExecucoesFiscais.id,
    execucoesFiscais: [
      idGerado: [
        id: dadosExecucoesFiscais.id
      ],
     situacao: "T"
    ]
  
 ]     
 
 arquivo.novaLinha() 
 arquivo.escrever("id do processo: " + dadosExecucoesFiscais.id)
 arquivo.novaLinha()
 arquivo.escrever("Processo a ser alterado situação: " +  dadosExecucoesFiscais.processo)
 arquivo.novaLinha()
 arquivo.escrever("Código da execução do processo: " + dadosExecucoesFiscais.codigoExecucao)
 arquivo.novaLinha()
 arquivo.escrever("Nome do executado: " + dadosExecucoesFiscais.executado)
 arquivo.novaLinha()
 arquivo.escrever("Situação atual: " + dadosExecucoesFiscais.situacao.valor)  
 arquivo.novaLinha()
 arquivo.novaLinha()
 arquivo.novaLinha()  
      
}

se (execucoes.size() > 0){
   json = Http.servico("https://procuradoria.betha.cloud/service-layer-procuradoria/api/execucoesFiscais")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(execucoes,Http.JSON);
  
  imprimir json.codigo() + ' - ' + json.conteudo()
  arquivo.escrever(json.codigo() + ' - ' + json.conteudo())
   arquivo.novaLinha() 
  imprimir execucoes
  arquivo.escrever(execucoes)
   arquivo.novaLinha() 
  
  se(json.codigo() == 200){
    Notificacao.nova('Script enviado para Processamento !').para(usuario.id).enviar()
  }senao{
    Notificacao.nova('Erro ao enviar Script para Processamento !').para(usuario.id).enviar()
  }
    
  se (json.codigo() == 200){
    Notificacao.nova('Script enviado para Processamento !').para(usuario.id).enviar()
    arquivo.escrever('Script enviado para Processamento !')
    arquivo.novaLinha() 
  }senao{
    Notificacao.nova('Erro ao enviar Script para Processamento !').para(usuario.id).enviar()
    arquivo.escrever('Erro ao enviar Script Processamento !')
    arquivo.novaLinha() 
    
  }
}senao{
  Notificacao.nova('Não foram enviados dados processamento. Verifique os parametros informados !').para(usuario.id).enviar()
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
  arquivo.escrever('Não foram enviados dados processamento. Verifique os parametros informados !')
  arquivo.novaLinha() 
}

esperar 10.segundos

arquivo.novaLinha()
arquivo.escrever("Resumo das dívidas na Base Tributos vinculadas as execuções processadas")
arquivo.novaLinha()

fonteExecucoesFiscaisDividas = Dados.procuradoria.v2.execucoesFiscaisDividas;

filtroExecucoesFiscaisDividas = "idExecucaoFiscal in(${processo})"

dadosExecucoesFiscaisDividas = fonteExecucoesFiscaisDividas.buscar(criterio: filtroExecucoesFiscaisDividas)

percorrer (dadosExecucoesFiscaisDividas) { dadosExecucoesFiscaisDividas ->
  
  iddivida = (Dados.procuradoria.v2.dividas.buscar(criterio: "id = " + dadosExecucoesFiscaisDividas.idDivida, primeiro: true)?.idUnico);
  anodivida= (Dados.procuradoria.v2.dividas.buscar(criterio: "id = " + dadosExecucoesFiscaisDividas.idDivida, primeiro: true)?.ano);
  
  exec_cod = (Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "id = " + dadosExecucoesFiscaisDividas.idExecucaoFiscal, primeiro: true)?.codigoExecucao);
  
  exec_processo = (Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "id = " + dadosExecucoesFiscaisDividas.idExecucaoFiscal, primeiro: true)?.processo);
  
  status_divida_trib = (Dados.tributos.v2.dividas.busca(criterio: "codigoLong = " + iddivida, primeiro: true)?.statusDivida.valor);
  
  situacao_divda_trib = (Dados.tributos.v2.dividas.busca(criterio: "codigoLong = " + iddivida, primeiro: true)?.situacaoDivida.valor);
  
  imprimir "Número da execução: " + exec_cod  + " - Processo: - " + exec_processo + " | | Dívida/ano: " + iddivida+"/"+anodivida+ " Status no Tributos: " + status_divida_trib + " Situação: " + situacao_divda_trib

 arquivo.escrever("Número da execução: " + exec_cod  + " - Processo: - " + exec_processo + " | | Dívida/ano: " + iddivida+"/"+anodivida+ " Status no Tributos: " + status_divida_trib + " Situação: " + situacao_divda_trib)
 arquivo.novaLinha()

}

arquivo.novaLinha() 
arquivo.novaLinha() 
arquivo.novaLinha() 
arquivo.escrever("Fim da execução")

Resultado.arquivo(arquivo);

