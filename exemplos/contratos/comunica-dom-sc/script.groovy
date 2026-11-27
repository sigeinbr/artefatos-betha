/*

NECESSÁRIO CADASTRAR AS SEGUINTES VARIÁVEIS DO AMBIENTE:
base_Publicacao -> escrever PRODUCAO (para base oficial do DOM) ou HOMOLOGACAO (para base de testes)
senha_DOM -> Pedir senha para o cliente
usuario_DOM -> Pedir o usuário para o cliente

*/

/***********************************************************************************************************************************************************************************/




// Declara Parametros
contratosNumeros = parametros.idContrato.selecionados.valor
entidade = parametros.entidade.selecionado.valor
tipoContrato = parametros.tipoContrato.selecionado.valor

if(parametros.dataPublicacao.valor != nulo && parametros.dataPublicacao.valor != Datas.hoje()) {
  dataPublicacao = Datas.formatar(parametros.dataPublicacao.valor, 'dd/MM/yyyy')
  urlAtoPub = 'remote/create'
  tipoPublicacao = 'Cadastro Agendado'
} else {
  dataPublicacao = Datas.formatar(Datas.hoje(), 'dd/MM/yyyy')
  urlAtoPub = 'remote/autopublicacaoCreate'
  tipoPublicacao = 'AutoCadastro'
}

//Declara Variáveis
dataPublicacaoFormat = Datas.data(Numeros.inteiro(Caracteres.subTexto(dataPublicacao, 6, 4)), Numeros.inteiro(Caracteres.subTexto(dataPublicacao, 3, 2)), Numeros.inteiro(Caracteres.subTexto(dataPublicacao, 0, 2)))
basePublicacao = Variavel.base_Publicacao
if(basePublicacao == 'HOMOLOGACAO') {
  urlBase = 'https://domsc.homologacao.ciga.sc.gov.br/'
} else if (basePublicacao == 'PRODUCAO'){
  urlBase = 'https://diariomunicipal.sc.gov.br/'
}
username = Variavel.usuario_DOM
senha = Variavel.senha_DOM
autoriza = username + ":" + senha
authorization = BaseCodec.padrao64().codifica(autoriza).texto()
buscaTCE = ""
contratoTCE2 = ""
nomeAnexo = "pdf"


// Busca Dados para registro
contratosNumeros.each { item ->
  idContratacaoA = ""
  itemContrato = item
  fonteContratacoes = Dados.contratos.v1.contratacoes;
  filtroContratacoes = "sequencial = $itemContrato and entidade.id = $entidade"
  dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes,campos: "camposAdicionais(cod_registro(cod_registrotce), padrao(contratacao_5)), destinatarioCovid, numeroTermo, ano, anoProcesso, numeroProcesso, sequencial, objetoContratacao, fornecedor(pessoa(cpfCnpj, nome)), dataAssinatura, dataInicioVigencia, dataFimVigencia, valorOriginal")
  percorrer (dadosContratacoes) { itemContratacoes ->
    if(itemContratacoes.destinatarioCovid == true){
      legislacao = 1
    } else {
      legislacao = 0
    }
    numero = itemContratacoes.numeroTermo + "/" + itemContratacoes.ano
    numero_processo = itemContratacoes.numeroProcesso + "/" + itemContratacoes.anoProcesso
    url_processo = ""
    idContratacao = itemContratacoes.id
    
    if (tipoContrato == 'TERMO_CONTRATO'){
      fonteAnexos = Dados.contratos.v1.contratacao.textos.anexos;
      filtroAnexos = "contratacao.id = $idContratacao and texto.referencia = 'TERMO_CONTRATACAO'"
      dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos,campos: "urlAnexo, texto(titulo, contratacao(camposAdicionais(cod_registro(cod_registrotce)))), anexo(nome, extensao, chave)")
      percorrer (dadosAnexos) { itemAnexos ->
        titulo = itemAnexos.texto.titulo
        nomeAnexo = itemAnexos.anexo.nome?:".pdf"
        caminhoArquivo = itemAnexos.urlAnexo//itemAnexos.anexo.chave
        contratoTCE2 = itemAnexos.texto.contratacao.camposAdicionais.cod_registro.cod_registrotce
        objeto = itemContratacoes.objetoContratacao
        cnpj_cpf = itemContratacoes.fornecedor.pessoa.cpfCnpj
        nome_razao_social = itemContratacoes.fornecedor.pessoa.nome
        data_assinatura = Datas.formatar(itemContratacoes.dataAssinatura, 'dd/MM/yyyy')
        data_vigencia_inicio = Datas.formatar(itemContratacoes.dataInicioVigencia, 'dd/MM/yyyy')
        data_vigencia_fim = Datas.formatar(itemContratacoes.dataFimVigencia, 'dd/MM/yyyy')
        valor = itemContratacoes.valorOriginal
        
        arquivo = Http.servico(caminhoArquivo).GET().arquivo()
        
        if (caminhoArquivo == "") {
          Notificacao.nova("Para registro de Contratações no DOM/SC é necessário o envio do arquivo da Contratação assinado digitalmente. Anexe na contratação, clicando no item de três pontos > Textos > +texto ou lápis > Anexo")
          .para(usuario.id)
          .enviar()
        }
        
        fonteControleTce = Dados.compras.v1.controleTce;
        filtroControleTce = "nomeTce = 'e-Sfinge_TCE-SC' and nomeArquivo != 'ControleFonte' and entidade.id = $entidade and ( ((idDado in ($idContratacao) and tipoDado = 'Dados.contratos.v1.contratacoes.busca()' and nomeArquivo = 'contratoDTO'))) and ambienteTce = 'PRODUCAO' and status = 'SUCESSO'"
        dadosControleTce = fonteControleTce.busca(criterio: filtroControleTce,campos: "codigoTce")
        percorrer (dadosControleTce) { itemControleTce ->
          buscaTCE = itemControleTce.codigoTce
        }
      }
    } else if(tipoContrato == 'ADITAMENTO'){
      fonteAnexos = Dados.contratos.v1.contratacao.textos.anexos;
      filtroAnexos = "contratacao.id = $idContratacao and texto.referencia = 'ADITAMENTO'"
      dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos,campos: "urlAnexo, texto(aditivo(id, objeto, valorAditivo, dataAditivo, dataFinalNova, fornecedor(pessoa(cpfCnpj, nome))), titulo, aditivo(camposAdicionais(padrao(dados_aditivo_5)))), anexo(nome, extensao, chave)")
      percorrer (dadosAnexos) { itemAnexos ->
        imprimir '1'
        titulo = itemAnexos.texto.titulo
        nomeAnexo = itemAnexos.anexo.nome?:".pdf"
        caminhoArquivo = itemAnexos.urlAnexo//itemAnexos.anexo.chave
        idAditivo	=	itemAnexos.texto.aditivo.id
        contratoTCE2 = itemAnexos.texto.aditivo.camposAdicionais.padrao.dados_aditivo_5
        objeto = itemAnexos.texto.aditivo.objeto
        cnpj_cpf = itemAnexos.texto.aditivo.fornecedor.pessoa.cpfCnpj?:itemContratacoes.fornecedor.pessoa.cpfCnpj
        nome_razao_social = itemAnexos.texto.aditivo.fornecedor.pessoa.nome?:itemContratacoes.fornecedor.pessoa.nome
        data_assinatura = Datas.formatar(itemAnexos.texto.aditivo.dataAditivo, 'dd/MM/yyyy')
        data_vigencia_inicio = Datas.formatar(itemContratacoes.dataInicioVigencia, 'dd/MM/yyyy')
        dataFinalNova = Datas.formatar(itemAnexos.texto.aditivo.dataFinalNova, 'dd/MM/yyyy')
        if (dataFinalNova == "01/01/1800" || dataFinalNova == "" || dataFinalNova == nulo) {
          dataFinalNova = ""
        }
        data_vigencia_fim = dataFinalNova?:Datas.formatar(itemContratacoes.dataFimVigencia, 'dd/MM/yyyy')
        valor = itemAnexos.texto.aditivo.valorAditivo?:0.00
        idContratacaoA = itemAnexos.texto.aditivo.id
        
        arquivo = Http.servico(caminhoArquivo).GET().arquivo()
        
        if (caminhoArquivo == "") {
          Notificacao.nova("Para registro de Contratações no DOM/SC é necessário o envio do arquivo da Contratação assinado digitalmente. Anexe na contratação, clicando no item de três pontos > Textos > +texto ou lápis > Anexo")
          .para(usuario.id)
          .enviar()
        }
        
        fonteControleTce = Dados.compras.v1.controleTce;
        filtroControleTce = "nomeTce = 'e-Sfinge_TCE-SC' and nomeArquivo != 'ControleFonte' and entidade.id = $entidade and ( ((idDado in ($idAditivo) and tipoDado = 'Dados.contratos.v1.contratacoes.busca()' and nomeArquivo = 'contratoDTO'))) and ambienteTce = 'PRODUCAO' and status = 'SUCESSO'"
        dadosControleTce = fonteControleTce.busca(criterio: filtroControleTce,campos: "codigoTce")
        percorrer (dadosControleTce) { itemControleTce ->
          buscaTCE = itemControleTce.codigoTce
        }
      }
      
      if(idContratacaoA == ""){
        Notificacao.nova("A Contratação sequencia " +item+ " não possui aditivo contratual do tipo " + parametros.tipoContrato.selecionado.descricao + ".")
        .para(usuario.id)
        .enviar()
      }       
      
    } else if(tipoContrato == 'APOSTILAMENTO'){
      fonteAnexos = Dados.contratos.v1.contratacao.textos.anexos;
      filtroAnexos = "contratacao.id = $idContratacao and texto.referencia = 'APOSTILAMENTO'"
      dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos,campos: "urlAnexo, texto(aditivo(id, objeto, valorAditivo, dataAditivo, dataFinalNova, fornecedor(pessoa(cpfCnpj, nome))), titulo, aditivo(camposAdicionais(padrao(dados_aditivo_5)))), anexo(nome, extensao, chave)")
      percorrer (dadosAnexos) { itemAnexos ->
        titulo = itemAnexos.texto.titulo
        nomeAnexo = itemAnexos.anexo.nome?:".pdf"
        caminhoArquivo = itemAnexos.urlAnexo//itemAnexos.anexo.chave
        idAditivo	=	itemAnexos.texto.aditivo.id
        contratoTCE2 = itemAnexos.texto.aditivo.camposAdicionais.padrao.dados_aditivo_5
        objeto = itemAnexos.texto.aditivo.objeto
        cnpj_cpf = itemAnexos.texto.aditivo.fornecedor.pessoa.cpfCnpj?:itemContratacoes.fornecedor.pessoa.cpfCnpj
        nome_razao_social = itemAnexos.texto.aditivo.fornecedor.pessoa.nome?:itemContratacoes.fornecedor.pessoa.nome
        data_assinatura = Datas.formatar(itemAnexos.texto.aditivo.dataAditivo, 'dd/MM/yyyy')
        data_vigencia_inicio = Datas.formatar(itemContratacoes.dataInicioVigencia, 'dd/MM/yyyy')
        dataFinalNova = Datas.formatar(itemAnexos.texto.aditivo.dataFinalNova, 'dd/MM/yyyy')
        if (dataFinalNova == "01/01/1800" || dataFinalNova == "" || dataFinalNova == nulo) {
          dataFinalNova = ""
        }
        data_vigencia_fim = dataFinalNova?:Datas.formatar(itemContratacoes.dataFimVigencia, 'dd/MM/yyyy')
        valor = itemAnexos.texto.aditivo.valorAditivo?:0.00
        idContratacaoA = itemAnexos.texto.aditivo.id
        
        arquivo = Http.servico(caminhoArquivo).GET().arquivo()
        
        if (caminhoArquivo == "") {
          Notificacao.nova("Para registro de Contratações no DOM/SC é necessário o envio do arquivo da Contratação assinado digitalmente. Anexe na contratação, clicando no item de três pontos > Textos > +texto ou lápis > Anexo")
          .para(usuario.id)
          .enviar()
        }
        
        fonteControleTce = Dados.compras.v1.controleTce;
        filtroControleTce = "nomeTce = 'e-Sfinge_TCE-SC' and nomeArquivo != 'ControleFonte' and entidade.id = $entidade and ( ((idDado in ($idAditivo) and tipoDado = 'Dados.contratos.v1.contratacoes.busca()' and nomeArquivo = 'contratoDTO'))) and ambienteTce = 'PRODUCAO' and status = 'SUCESSO'"
        dadosControleTce = fonteControleTce.busca(criterio: filtroControleTce,campos: "codigoTce")
        percorrer (dadosControleTce) { itemControleTce ->
          buscaTCE = itemControleTce.codigoTce
        }
      }
      if(idContratacaoA == ""){
        Notificacao.nova("A Contratação sequencia " +item+ " não possui aditivo contratual do tipo " + parametros.tipoContrato.selecionado.descricao + ".")
        .para(usuario.id)
        .enviar()
      } 
      
    } else if(tipoContrato == 'RESCISAO') {
      fonteAnexos = Dados.contratos.v1.contratacao.textos.anexos;
      filtroAnexos = "contratacao.id = $idContratacao and texto.referencia = 'RESCISAO'"
      dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos,campos: "urlAnexo, texto(aditivo(id, objeto, valorAditivo, dataAditivo, dataFinalNova, fornecedor(pessoa(cpfCnpj, nome))), titulo, aditivo(camposAdicionais(padrao(dados_aditivo_5)))), anexo(nome, extensao, chave)")
      percorrer (dadosAnexos) { itemAnexos ->
        titulo = itemAnexos.texto.titulo
        nomeAnexo = itemAnexos.anexo.nome?:".pdf"
        caminhoArquivo = itemAnexos.urlAnexo//itemAnexos.anexo.chave
        idAditivo	=	itemAnexos.texto.aditivo.id
        contratoTCE2 = itemAnexos.texto.aditivo.camposAdicionais.padrao.dados_aditivo_5
        objeto = itemAnexos.texto.aditivo.objeto
        cnpj_cpf = itemAnexos.texto.aditivo.fornecedor.pessoa.cpfCnpj?:itemContratacoes.fornecedor.pessoa.cpfCnpj
        nome_razao_social = itemAnexos.texto.aditivo.fornecedor.pessoa.nome?:itemContratacoes.fornecedor.pessoa.nome
        data_assinatura = Datas.formatar(itemAnexos.texto.aditivo.dataAditivo, 'dd/MM/yyyy')
        data_vigencia_inicio = Datas.formatar(itemContratacoes.dataInicioVigencia, 'dd/MM/yyyy')
        dataFinalNova = Datas.formatar(itemAnexos.texto.aditivo.dataFinalNova, 'dd/MM/yyyy')
        if (dataFinalNova == "01/01/1800" || dataFinalNova == "" || dataFinalNova == nulo) {
          dataFinalNova = ""
        }
        data_vigencia_fim = dataFinalNova?:Datas.formatar(itemContratacoes.dataFimVigencia, 'dd/MM/yyyy')
        valor = itemAnexos.texto.aditivo.valorAditivo?:0.00
        idContratacaoA = itemAnexos.texto.aditivo.id
        
        arquivo = Http.servico(caminhoArquivo).GET().arquivo()
        
        if (caminhoArquivo == "") {
          Notificacao.nova("Para registro de Contratações no DOM/SC é necessário o envio do arquivo da Contratação assinado digitalmente. Anexe na contratação, clicando no item de três pontos > Textos > +texto ou lápis > Anexo")
          .para(usuario.id)
          .enviar()
          
        }        
        fonteControleTce = Dados.compras.v1.controleTce;
        filtroControleTce = "nomeTce = 'e-Sfinge_TCE-SC' and nomeArquivo != 'ControleFonte' and entidade.id = $entidade and ( ((idDado in ($idAditivo) and tipoDado = 'Dados.contratos.v1.contratacoes.busca()' and nomeArquivo = 'contratoDTO'))) and ambienteTce = 'PRODUCAO' and status = 'SUCESSO'"
        dadosControleTce = fonteControleTce.busca(criterio: filtroControleTce,campos: "codigoTce")
        percorrer (dadosControleTce) { itemControleTce ->
          buscaTCE = itemControleTce.codigoTce
        }
      }
      
      if(idContratacaoA == ""){
        Notificacao.nova("A Contratação sequencia " +item+ " não possui aditivo contratual do tipo " + parametros.tipoContrato.selecionado.descricao + ".")
        .para(usuario.id)
        .enviar()
        
        continuar()
      }      
    } else {
      fonteAnexos = Dados.contratos.v1.contratacao.textos.anexos;
      filtroAnexos = "contratacao.id = $idContratacao and texto.referencia = 'OUTROS'"
      dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos,campos: "urlAnexo, texto(aditivo(id, objeto, valorAditivo, dataAditivo, dataFinalNova, fornecedor(pessoa(cpfCnpj, nome))), titulo, aditivo(camposAdicionais(padrao(dados_aditivo_5)))), anexo(nome, extensao, chave)")
      percorrer (dadosAnexos) { itemAnexos ->
        titulo = itemAnexos.texto.titulo
        nomeAnexo = itemAnexos.anexo.nome?:".pdf"
        caminhoArquivo = itemAnexos.urlAnexo//itemAnexos.anexo.chave
        idAditivo	=	itemAnexos.texto.aditivo.id
        contratoTCE2 = itemAnexos.texto.aditivo.camposAdicionais.padrao.dados_aditivo_5
        objeto = itemAnexos.texto.aditivo.objeto
        cnpj_cpf = itemAnexos.texto.aditivo.fornecedor.pessoa.cpfCnpj?:itemContratacoes.fornecedor.pessoa.cpfCnpj
        nome_razao_social = itemAnexos.texto.aditivo.fornecedor.pessoa.nome?:itemContratacoes.fornecedor.pessoa.nome
        data_assinatura = Datas.formatar(itemAnexos.texto.aditivo.dataAditivo, 'dd/MM/yyyy')
        data_vigencia_inicio = Datas.formatar(itemContratacoes.dataInicioVigencia, 'dd/MM/yyyy')
        dataFinalNova = Datas.formatar(itemAnexos.texto.aditivo.dataFinalNova, 'dd/MM/yyyy')
        if (dataFinalNova == "01/01/1800" || dataFinalNova == "" || dataFinalNova == nulo) {
          dataFinalNova = ""
        }
        data_vigencia_fim = dataFinalNova?:Datas.formatar(itemContratacoes.dataFimVigencia, 'dd/MM/yyyy')
        valor = itemAnexos.texto.aditivo.valorAditivo?:0.00
        idContratacaoA = itemAnexos.texto.aditivo.id
        
        arquivo = Http.servico(caminhoArquivo).GET().arquivo()
        
        if (caminhoArquivo == "") {
          Notificacao.nova("Para registro de Contratações no DOM/SC é necessário o envio do arquivo da Contratação assinado digitalmente. Anexe na contratação, clicando no item de três pontos > Textos > +texto ou lápis > Anexo")
          .para(usuario.id)
          .enviar()
        }
        
        fonteControleTce = Dados.compras.v1.controleTce;
        filtroControleTce = "nomeTce = 'e-Sfinge_TCE-SC' and nomeArquivo != 'ControleFonte' and entidade.id = $entidade and ( ((idDado in ($idAditivo) and tipoDado = 'Dados.contratos.v1.contratacoes.busca()' and nomeArquivo = 'contratoDTO'))) and ambienteTce = 'PRODUCAO' and status = 'SUCESSO'"
        dadosControleTce = fonteControleTce.busca(criterio: filtroControleTce,campos: "codigoTce")
        percorrer (dadosControleTce) { itemControleTce ->
          buscaTCE = itemControleTce.codigoTce
        }
      }
      
      if(idContratacaoA == ""){
        Notificacao.nova("A Contratação sequencia " +item+ " não possui aditivo contratual do tipo " + parametros.tipoContrato.selecionado.descricao + ".")
        .para(usuario.id)
        .enviar()
      } 
    }
  }
  
  if(!buscaTCE || buscaTCE == "") {
    contratoTCE = contratoTCE2?:""
  } else {
    contratoTCE = buscaTCE?:""
  }
  
  if(contratoTCE == ""){
    Notificacao.nova("A Contratação sequencia " +item+ " não tem Código TCE Cadastrado ou não possui dados informados pelo Sistema. Favor verifique!")
    .para(usuario.id)
    .enviar()
  } else {
    
    if (tipoPublicacao == 'AutoCadastro') {
      
      // JSON para envio
      tipoAplicacao = 'application/'+Caracteres.direita(nomeAnexo,3)
      
      publicaDOM = Http.servico(urlBase)
      .parametro('r', urlAtoPub)
      .cabecalho('Authorization', 'Basic ' + authorization)
      
      form = publicaDOM.criarFormularioMultipart('multipart/form-data')
      .parametro('Ato[titulo]', titulo)
      .parametro('Ato[cod_categoria]', '6')
      .parametro('Ato[cod_registro_info_sfinge]', contratoTCE)
      .arquivo('Ato[anexo]', arquivo, tipoAplicacao)
      .parametro('Metadados[valor]', valor)
      .parametro('Metadados[legislacao]', legislacao)
      .parametro('Metadados[numero]', numero)
      .parametro('Metadados[numero_processo]', numero_processo)
      .parametro('Metadados[url_processo]', url_processo)
      .parametro('Metadados[objeto]', objeto)
      .parametro('Metadados[cnpj_cpf]', cnpj_cpf)
      .parametro('Metadados[nome_razao_social]', nome_razao_social)
      .parametro('Metadados[data_assinatura]', data_assinatura)
      .parametro('Metadados[data_vigencia_inicio]', data_vigencia_inicio)
      .parametro('Metadados[data_vigencia_fim]', data_vigencia_fim)
      .POST()
      
      retorno = form.json()
      
      codigo = form.codigo()
      
    } else {
      
      if (dataPublicacaoFormat < Datas.hoje()) {
        Notificacao.nova("O DOM/SC não aceita data anterior a data de Hoje. Tente novamente com outra data")
        .para(usuario.id)
        .enviar()
        
        suspender ("O DOM/SC não aceita data anterior a data de Hoje. Tente novamente com outra data")
      }
      
      publicaDOM = Http.servico(urlBase)
      .parametro('r', urlAtoPub)
      .cabecalho('Authorization', 'Basic ' + authorization)
      form = publicaDOM.criarFormularioMultipart('multipart/form-data')
      .parametro('Ato[titulo]', titulo)
      .parametro('Ato[cod_categoria]', '6')
      .parametro('Ato[data_publicacao]', dataPublicacao)
      .parametro('Ato[cod_registro_info_sfinge]', contratoTCE)
      .arquivo('Ato[anexo]', arquivo)
      .parametro('Metadados[valor]', valor)
      .parametro('Metadados[legislacao]', legislacao)
      .parametro('Metadados[numero]', numero)
      .parametro('Metadados[numero_processo]', numero_processo)
      .parametro('Metadados[url_processo]', url_processo)
      .parametro('Metadados[objeto]', objeto)
      .parametro('Metadados[cnpj_cpf]', cnpj_cpf)
      .parametro('Metadados[nome_razao_social]', nome_razao_social)
      .parametro('Metadados[data_assinatura]', data_assinatura)
      .parametro('Metadados[data_vigencia_inicio]', data_vigencia_inicio)
      .parametro('Metadados[data_vigencia_fim]', data_vigencia_fim)
      .POST()
      
      retorno = form.json()
      imprimir retorno
    }
    if (retorno.ok == ""){
      Notificacao.nova("A Contratação de número sequencial "+item+" não pode ser registrada. Motivo informado pelo DOM/SC: " + retorno.errors)
      .para(usuario.id)
      .enviar()
      
      imprimir '***********************************************************************************'
      imprimir "A Contratação de número sequencial "+item+" não pode ser registrada. Motivo informado pelo DOM/SC: " + retorno.errors
    } else {
      Notificacao.nova("A Contratação de número sequencial "+item+" registrada com sucesso. Código de Registro no DOM: " + retorno.codigo)
      .para(usuario.id)
      .enviar()
      
      imprimir "************************************************************************************"
      imprimir "A Contratação de número sequencial "+item+" registrada com sucesso. Código de Registro no DOM: " + retorno.codigo
    }
  }
}


