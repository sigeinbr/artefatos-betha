fonteCaged = Dados.folha.v1.caged
fonteCagedMatricula = Dados.folha.v1.cagedMatricula
fonteEntidade = Dados.pessoal.v1.entidade
fonteHistoricoMatricula = Dados.pessoal.v1.historicoMatricula
fonteEncargosInssFgts = Dados.folha.v1.encargosInssFgts
fonteManutencaoEstabelecimento = Dados.folha.v1.manutencaoEstabelecimento
fonteMatriculas = Dados.pessoal.v1.matriculas

listaDemitido = []
listaAdmitido = []

preencherZerosEsquerda = { numero, tamanho ->
  Caracteres.repetir('0', tamanho - numero.tamanho()) + numero  
}

vigenciamesReferencia = parametros.dataEnvio.valor
anoReferencia = Datas.ano(vigenciamesReferencia)
mesReferencia = Datas.mes(vigenciamesReferencia)
mesReferencia = preencherZerosEsquerda(mesReferencia.toString(), 2)
nomeArquivo = "CGED${anoReferencia}.M${mesReferencia}"

// Arquivo
arquivo = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1']);

// Funções

def formatarSalarioFamMat(valor) {
  String[] texts = String.valueOf(valor.toString()).split("\\.");

  if(texts.size() > 1){
    return preencherZerosEsquerda(texts[0], 6) + "" + preencherZerosDireita(texts[1], 2)
  } 
  
  return preencherZerosEsquerda(texts[0], 6) + "" + preencherZerosDireita("", 2)	  
}

preencherComEspacos = { texto, tamanho ->
  texto + Caracteres.repetir(" ", tamanho - texto.size())
}

preencherZerosDireita = { numero, tamanho ->
  numero + Caracteres.repetir('0', tamanho - numero.tamanho())  
}

removerCaracterString = { texto, inicio ->
  aux = ""
  for(int i = inicio; i < texto.length(); i++){
    aux += texto.charAt(i)
  }
  texto = aux;
}

def truncarValor(valor, casas) {
  return valor.setScale(casas, BigDecimal.ROUND_DOWN)
}

tratarTelefones = { telefone ->
  if(telefone.length() == 11){//Celular com DDD e 9
    telefone = removerCaracterString(telefone, 3).take(8)
  }else if(telefone.length() == 10){//Fixo com DDD
    telefone = removerCaracterString(telefone, 2).take(8)
  }else if(telefone.length() == 9){//Celular sem DDD
    telefone = removerCaracterString(telefone, 1).take(8)
  }else{
    telefone = removerCaracterString(telefone, 0).take(8)
  }
}

tratarDDD = { telefone ->
  if(telefone != null){
    if(telefone.length() == 11){//Celular com DDD e 9
      ddd = preencherZerosEsquerda(telefone.take(2),4)
    }else if(telefone.length() == 10){//Fixo com DDD
      ddd = preencherZerosEsquerda(telefone.take(2),4)
    }else{
      ddd = preencherZerosEsquerda("",4)
    }
  }
}

def tratarDataRescisaoNulo(data){
  data = data.formatar('dd/MM/yyyy')
  if (data.equals("01/01/1800")) {
    return true
  }
  return false
}

tratarRacaPessoa = { texto ->
  switch (texto) {
    case 'AMARELA' :
    texto = '6'
    break;
    case 'BRANCA' :
    texto = '2'
    break;
    case 'INDIGENA' :
    texto = '1'
    break;
    case 'PARDA' :
    texto = '8'
    break;
    case 'PRETA' :
    texto = '4'
    break;
    default :
    texto = '9'
    break
  }
  return texto;
}

tratarDeficienciaPessoa = { texto ->
  switch (texto) {
    case 'FISICA' :
    texto = '1'
    break;
    case 'AUDITIVA' :
    texto = '2'
    break;
    case 'VISUAL' :
    texto = '3'
    break;
    case 'MENTAL' :
    texto = '4'
    break;
    case 'MULTIPLA' :
    texto = '5'
    break;
    case 'REABILITADO' :
    texto = '6'
    break;	
    default :
    texto = ''
    break
  }
  return texto;
}

tratarGrauInstrucao = { grau, situacao ->
  switch (grau) {
    case 'NAO_ALFABETIZADO' :
    grau = '01'
    break;
    case 'ALFABETIZADO' :
    grau = '02'
    break;
    case 'ENSINO_FUNDAMENTAL_ANOS_INICIAIS' :
    situacao == 'COMPLETO' ? grau = '03' : (grau = '02')
    break;
    case 'ENSINO_FUNDAMENTAL_ANOS_FINAIS' :
    situacao == 'COMPLETO' ? grau = '05' : (grau = '04')
    break;
    case 'ENSINO_MEDIO' :
    situacao == 'COMPLETO' ? grau = '07' : (grau = '06')
    break;
    case 'ENSINO_PROFISSIONALIZANTE' :
    situacao == 'COMPLETO' ? grau = '07' : (grau = '06')
    break;
    case 'ENSINO_SUPERIOR_SEQUENCIAL' :
    situacao == 'COMPLETO' ? grau = '09' : (grau = '08')
    texto = '06'
    case 'GRADUACAO_BACHARELADO' :
    situacao == 'COMPLETO' ? grau = '09' : (grau = '08')
    texto = '06'
    grau;
    case 'GRADUACAO_LICENCIATURA' :
    situacao == 'COMPLETO' ? grau = '09' : (grau = '08')
    break;	
    case 'GRADUACAO_TECNOLOGIA' :
    situacao == 'COMPLETO' ? grau = '09' : (grau = '08')
    break;	
    case 'POS_GRADUACAO_ESPECIALIZACAO' :
    grau = '09'
    break;	
    case 'POS_GRADUACAO_MBA' :
    grau = '09'
    break;	
    case 'POS_GRADUACAO_MESTRADO' :
    grau = '10'
    break;
    case 'POS_GRADUACAO_DOUTORADO' :
    grau = '11'
    break;
    case 'POS_GRADUACAO_HONORIS_CAUSA' :
    grau = '10'
    break;
    case 'POS_DOUTORADO_HABILITACAO' :
    grau = '11'
    break;
    case 'POS_DOUTORADO_LIVRE_DOCENCIA' :
    grau = '11'
    break;
    case 'POS_DOUTORADO_NOTORIO_SABER' :
    grau = '11'
    break;
    default :
    grau = ''
    break
  }
  return grau;
}

tratarTipoAdmissao = { tipoAdmissao, primeiroEmprego  ->
  tipoMovimento = ''
  
  switch (tipoAdmissao) {
    case 'ADMISSAO' :
    primeiroEmprego ? (tipoMovimento = '10') :  (tipoMovimento = '20')
    break;
    case 'SUBSTITUICAO' :
    (tipoMovimento = '25')
    break;
    case 'TRANSFERENCIA' :
    (tipoMovimento = '70')
    break;
  }
  return tipoMovimento;
}

def init(){
  
  cagedList = []
  filtroCaged = parametros.id.valor
  criterioCaged = Criterio.onde('id').igual(filtroCaged.toInteger()) 
  fonteCaged.buscaCaged(criterio: criterioCaged, campos: "cagedMatriculas(matricula(id), id, situacaoMatricula, situacaoEnvioMatricula), entidade, municipio(estado(uf))").each {caged -> cagedList << caged}
  totalMatriculas = totalEmpregadoPrimeiroDiaDataMesReferencia()
  dadosMatriculas = dadosMatriculasTipoC()
  
  cagedList.each { caged ->
    filtroEntidade = "id = " +caged.entidade
    ufCaged = caged.municipio.estado.uf
    listRegistroTipoA = initVariaveisRegistroTipoA()
    caged.cagedMatriculas.each {itemCaged ->
      
      if(itemCaged.situacaoEnvioMatricula == 'ENVIO_VALIDADO'){
        if(itemCaged.situacaoMatricula == 'ADMITIDO'){
          for(int i = 0; i < listaAdmitido.size(); i++){
            if(listaAdmitido.get(i).id == itemCaged.matricula.id){
              listaAdmitido.remove(i)
            }
          }
        }else if(itemCaged.situacaoMatricula == 'DEMITIDO'){
          for(int i = 0; i < listaDemitido.size(); i++){
            if(listaDemitido.get(i).id == itemCaged.matricula.id){
              listaDemitido.remove(i)
            }
          }
        }
      }
      
    }
  }
  
  
  gerarCagedMatricula(listaAdmitido, listaDemitido)
  listRegistroTipoX = []
  
  
  percorrer(listRegistroTipoA){ a ->
    listAux = initVariaveisRegistroTipoB()
    entidadeList = []
    fonteEntidade.buscaEntidade(filtro: filtroEntidade, campos: "nome, cnpj, endereco(logradouro(descricao, tipoLogradouro(descricao)), cep, numero, complemento, bairro(nome, municipio(estado(sigla)))), telefone(telefonePrincipal), email(emailPrincipal)").each {entidade -> entidadeList << entidade }
    
    entidadeList.each { entidade ->
      
      listAux.each { b ->
        
        b.numeroIdentificadorEstabelecimento = entidade.cnpj
        b.cep = entidade.endereco.cep
        b.nomeRazaoSocialEstabelecimento = entidade.nome
        enderecoEntidade = entidade.endereco.logradouro.tipoLogradouro.descricao+' '+ entidade.endereco.logradouro.descricao+', '+entidade.endereco.numero+', '+entidade.endereco.complemento
        b.enderecoEstabelecimento = enderecoEntidade
        b.bairro = entidade.endereco.bairro.nome
        b.uf = entidade.endereco.bairro.municipio.estado.sigla
        b.telefone = entidade.telefone.telefonePrincipal
        b.email = entidade.email.emailPrincipal
        b.totalEmpregadoExistentePrimeiroDia = totalMatriculas.toString()
        
        filtroManutencaoEstabelecimento = "entidade = "+filtroCaged
        fonteManutencaoEstabelecimento.busca(filtro: filtroManutencaoEstabelecimento,campos: "encargosGeral(cnaePreponderante)").each {est -> b.cnaeDoisPontoZeroSubClasse = est.encargosGeral.cnaePreponderante}
        
               
        if(listaAdmitido.size() > 0){
          listaAdmitido.each {itemMatricula ->
            listRegistroTipoC = initVariaveisRegistroTipoC()
            listRegistroTipoC.each { tipoC ->
              tipoC.numeroIdentificadorEstabelecimento = entidade.cnpj
              tipoC.pisPasep = itemMatricula.pessoa.pis
              tipoC.sexo = itemMatricula.pessoa.sexo	
              tipoC.dataNascimento = itemMatricula.pessoa.dataNascimento.formatar('ddMMyyyy')
              tipoC.grauInstrucao = tratarGrauInstrucao(itemMatricula.pessoa.$grauInstrucao != "" ? itemMatricula.pessoa.$grauInstrucao.get("valor") : '', itemMatricula.pessoa.$situacaoGrauInstrucao != "" ? itemMatricula.pessoa.$situacaoGrauInstrucao.get("valor") : '' )
              nivalSalarioFuncionario = itemMatricula.rendimentoMensal.toString()
              tipoC.salarioMensal = formatarSalarioFamMat(nivalSalarioFuncionario)
              
              
              if(itemMatricula.funcionario.quantidadeHorasSemana == 0 &&  itemMatricula.conselheiroTutelar.quantidadeHorasSemana != 0){
                tipoC.horasContratuais = itemMatricula.conselheiroTutelar.quantidadeHorasSemana.toString()
              }else {
                tipoC.horasContratuais = itemMatricula.funcionario.quantidadeHorasSemana.toString()
              }
              
              
              tipoC.dataAdmissao = itemMatricula.dataInicioContrato.formatar('ddMMyyyy')
              
              
              
              if(itemMatricula.funcionario.$tipoAdmissao == '' && itemMatricula.conselheiroTutelar.$tipoAdmissao != '' ){
                tipoC.tipoMovimento = tratarTipoAdmissao((itemMatricula.conselheiroTutelar.$tipoAdmissao != '' ? itemMatricula.conselheiroTutelar.$tipoAdmissao.get("valor") : ''), itemMatricula.conselheiroTutelar.primeiroEmprego)
              }else{
                tipoC.tipoMovimento = tratarTipoAdmissao((itemMatricula.funcionario.$tipoAdmissao != '' ? itemMatricula.funcionario.$tipoAdmissao.get("valor") : ''), itemMatricula.funcionario.primeiroEmprego)
              }
              
              
              //tipoC.tipoMovimento = tratarTipoAdmissao((itemMatricula.funcionario.$tipoAdmissao != '' ? itemMatricula.funcionario.$tipoAdmissao.get("valor") : ''), itemMatricula.funcionario.primeiroEmprego)
              tipoC.dataDesligamento =  ''
              
              
                            
              tipoC.nomeEmpregado = itemMatricula.pessoa.nome
              tipoC.nrCarteiraTrabalho = itemMatricula.pessoa.ctps
              tipoC.serieCarteiraTrabalho = itemMatricula.pessoa.serieCtps
              tipoC.racaCor = tratarRacaPessoa(itemMatricula.pessoa.$raca != "" ? itemMatricula.pessoa.$raca.get("valor") : '')
              tipoC.pessoaDeficiencia = itemMatricula.pessoa.deficiencias.tipo.size() > 0 ? '1' : '2' 						
              
              if(itemMatricula.funcionario.cargo.cbo.codigoClassificacao == '' && itemMatricula.conselheiroTutelar.cargo.cbo.codigoClassificacao != ''){
                tipoC.cboDoisMill = itemMatricula.conselheiroTutelar.cargo.cbo.codigoClassificacao
              }else{
                tipoC.cboDoisMill = itemMatricula.funcionario.cargo.cbo.codigoClassificacao
              }
              //tipoC.cboDoisMill =  itemMatricula.funcionario.cargo.cbo.codigoClassificacao
              if(itemMatricula.funcionario.vinculoEmpregaticio.$sefip == '' && itemMatricula.conselheiroTutelar.vinculoEmpregaticio.$sefip != ''){
                if(itemMatricula.conselheiroTutelar.vinculoEmpregaticio.$sefip.get("valor") == 'MENOR_APRENDIZ'){
                  tipoC.aprendiz = '1'
                }else {
                  tipoC.aprendiz = '2'
                }
              }else{
                if(itemMatricula.funcionario.vinculoEmpregaticio.$sefip.get("valor") == 'MENOR_APRENDIZ'){
                  tipoC.aprendiz = '1'
                }else {
                  tipoC.aprendiz = '2'
                }
              }
              //tipoC.aprendiz = itemMatricula.funcionario.vinculoEmpregaticio.$sefip != "" ? (itemMatricula.funcionario.vinculoEmpregaticio.$sefip.get("valor") == 'MENOR_APRENDIZ' ? '1' : '2') : '2'
              
              tipoC.ufCarteriraTrabalho = itemMatricula.pessoa.ufEmissaoCtps
              if(itemMatricula.pessoa.deficiencias.tipo.size() > 1){
                tipoC.tipoDeficienciaBeneficiarioReabilitado = '5'
              }else {
                itemMatricula.pessoa.deficiencias.tipo.each {deficiencia ->  tipoC.tipoDeficienciaBeneficiarioReabilitado = tratarDeficienciaPessoa(deficiencia)}
              }
              tipoC.cpf = itemMatricula.pessoa.cpf
              tipoC.cepResidenciaTrabalhador = itemMatricula.pessoa.endereco.cep
              tipoC.codigoExameMedico = ''
              tipoC.dataExameMedico = ''
              tipoC.cnpjLaboratorio = ''
              tipoC.ufCrm = ''
              tipoC.crm = ''
              tipoC.trabalhoParcial = itemMatricula.funcionario.jornadaParcial ? '1' : '2'
              if(itemMatricula.funcionario.controleJornada != '' && itemMatricula.funcionario.$controleJornada.get("valor") == 'TELETRABALHO'){
                tipoC.teleTrabalho = '1'
              }else {
                tipoC.teleTrabalho = '2'
              }
            }
            b.listTipoC << listRegistroTipoC
          }
        }
        
               
        if(listaDemitido.size() > 0){
          listaDemitido.each {itemMatricula ->
            listRegistroTipoC = initVariaveisRegistroTipoC()
            listRegistroTipoC.each { tipoC ->
              tipoC.numeroIdentificadorEstabelecimento = entidade.cnpj
              tipoC.pisPasep = itemMatricula.pessoa.pis
              tipoC.sexo = itemMatricula.pessoa.sexo	
              tipoC.dataNascimento = itemMatricula.pessoa.dataNascimento.formatar('ddMMyyyy')
              tipoC.grauInstrucao = tratarGrauInstrucao(itemMatricula.pessoa.$grauInstrucao != "" ? itemMatricula.pessoa.$grauInstrucao.get("valor") : '', itemMatricula.pessoa.$situacaoGrauInstrucao != "" ? itemMatricula.pessoa.$situacaoGrauInstrucao.get("valor") : '' )
              nivalSalarioFuncionario = itemMatricula.rendimentoMensal.toString()
              tipoC.salarioMensal = formatarSalarioFamMat(nivalSalarioFuncionario)
              if(itemMatricula.funcionario.quantidadeHorasSemana == 0 &&  itemMatricula.conselheiroTutelar.quantidadeHorasSemana != 0){
                tipoC.horasContratuais = itemMatricula.conselheiroTutelar.quantidadeHorasSemana.toString()
              }else {
                tipoC.horasContratuais = itemMatricula.funcionario.quantidadeHorasSemana.toString()
              }
              tipoC.dataAdmissao = itemMatricula.dataInicioContrato.formatar('ddMMyyyy')
              tipoC.tipoMovimento = itemMatricula.rescisao.motivoRescisao.classificacaoCaged.toString()
              tipoC.dataDesligamento =  tratarDataRescisaoNulo(itemMatricula.rescisao.data) ? '' : itemMatricula.rescisao.data.formatar('dd')
              tipoC.nomeEmpregado = itemMatricula.pessoa.nome
              tipoC.nrCarteiraTrabalho = itemMatricula.pessoa.ctps
              tipoC.serieCarteiraTrabalho = itemMatricula.pessoa.serieCtps
              tipoC.racaCor = tratarRacaPessoa(itemMatricula.pessoa.$raca != "" ? itemMatricula.pessoa.$raca.get("valor") : '')
              tipoC.pessoaDeficiencia = itemMatricula.pessoa.deficiencias.tipo.size() > 0 ? '1' : '2' 						
              if(itemMatricula.funcionario.cargo.cbo.codigoClassificacao == '' && itemMatricula.conselheiroTutelar.cargo.cbo.codigoClassificacao != ''){
                tipoC.cboDoisMill = itemMatricula.conselheiroTutelar.cargo.cbo.codigoClassificacao
              }else{
                tipoC.cboDoisMill = itemMatricula.funcionario.cargo.cbo.codigoClassificacao
              }
              if(itemMatricula.funcionario.vinculoEmpregaticio.$sefip == '' && itemMatricula.conselheiroTutelar.vinculoEmpregaticio.$sefip != ''){
                if(itemMatricula.conselheiroTutelar.vinculoEmpregaticio.$sefip.get("valor") == 'MENOR_APRENDIZ'){
                  tipoC.aprendiz = '1'
                }else {
                  tipoC.aprendiz = '2'
                }
              }else{
                if(itemMatricula.funcionario.vinculoEmpregaticio.$sefip.get("valor") == 'MENOR_APRENDIZ'){
                  tipoC.aprendiz = '1'
                }else {
                  tipoC.aprendiz = '2'
                }
              }
              
             
              //tipoC.aprendiz = itemMatricula.funcionario.vinculoEmpregaticio.$sefip != "" ? (itemMatricula.funcionario.vinculoEmpregaticio.$sefip.get("valor") == 'MENOR_APRENDIZ' ? '1' : '2') : '2'
              tipoC.ufCarteriraTrabalho = itemMatricula.pessoa.ufEmissaoCtps
              if(itemMatricula.pessoa.deficiencias.tipo.size() > 1){
                tipoC.tipoDeficienciaBeneficiarioReabilitado = '5'
              }else {
                itemMatricula.pessoa.deficiencias.tipo.each {deficiencia ->  tipoC.tipoDeficienciaBeneficiarioReabilitado = tratarDeficienciaPessoa(deficiencia)}
              }
              tipoC.cpf = itemMatricula.pessoa.cpf
              tipoC.cepResidenciaTrabalhador = itemMatricula.pessoa.endereco.cep
              tipoC.codigoExameMedico = ''
              tipoC.dataExameMedico = ''
              tipoC.cnpjLaboratorio = ''
              tipoC.ufCrm = ''
              tipoC.crm = ''
              tipoC.trabalhoParcial = itemMatricula.funcionario.jornadaParcial ? '1' : '2'
              if(itemMatricula.funcionario.controleJornada != '' && itemMatricula.funcionario.$controleJornada.get("valor") == 'TELETRABALHO'){
                tipoC.teleTrabalho = '1'
              }else {
                tipoC.teleTrabalho = '2'
              }
            }
            b.listTipoC << listRegistroTipoC
          }
          
        }
      }	
    }
    
    a.listTipoB = listAux
    a.totalEstabelecimentoInformado = (listAux.size()).toString()
    a.totalMovimentacaoInformado = (dadosMatriculas.size()).toString()
    a.uf = ufCaged
    
  }  
  escreverArquivoRegistro(listRegistroTipoA)
}

def dadosMatriculasTipoC(){
  dadosTipoC = []
  /*vigencia = parametros.dataEnvio.valor
primeiroDia = Datas.data(Datas.ano(vigencia), Datas.mes(vigencia), 1)
dataFimCompetencia = (Datas.data(Datas.ano(vigencia), Datas.mes(vigencia) + 1, 1) - 1)
primeiroDia = primeiroDia.formatar('yyyy-MM-dd')
dataFimCompetencia = dataFimCompetencia.formatar('yyyy-MM-dd')*/
  vigencia = parametros.dataEnvio.valor
  mes = (Datas.mes(vigencia) + 1)
  ano = Datas.ano(vigencia)
  dia = 1
  primeiroDia = Datas.data(Datas.ano(vigencia), Datas.mes(vigencia), 1)
  if((Datas.mes(vigencia) + 1) == 13){
    mes = 1
    ano = ano+1
  }
  dataFimCompetencia = (Datas.data(ano, mes, 1) -1)
  primeiroDia = primeiroDia.formatar('yyyy-MM-dd')
  dataFimCompetencia = dataFimCompetencia.formatar('yyyy-MM-dd')
  
  
  filtroMatriculaAdmissao = "dataInicioContrato >= "+primeiroDia+" and dataInicioContrato <= "+dataFimCompetencia
  admitido = []
  camposMatricula = "rendimentoMensal, tipo, inicioVigencia, dataInicioContrato, pessoa(endereco(cep), cpf, ufEmissaoCtps, raca, serieCtps, ctps, dataNascimento, sexo, pis, nome, situacaoGrauInstrucao, grauInstrucao, deficiencias(tipo)), origem(id), funcionario(jornadaParcial, quantidadeHorasSemana, controleJornada, tipoAdmissao, primeiroEmprego, vinculoEmpregaticio(sefip, id, descricao, geraCaged), cargo(cbo(codigoClassificacao))), conselheiroTutelar(controleJornada, tipoAdmissao, primeiroEmprego, vinculoEmpregaticio(sefip, geraCaged, descricao), cargo(cbo(codigoClassificacao)))"
  fonteMatriculas.busca(ordenacao: "dataInicioContrato asc", criterio: filtroMatriculaAdmissao, campos: camposMatricula).each {item ->
    
    if(item.funcionario.vinculoEmpregaticio.geraCaged || item.conselheiroTutelar.vinculoEmpregaticio.geraCaged){
      admitido << item  
    }
  }
  filtroMatriculaDemissao = "rescisao.data >= "+primeiroDia+" and rescisao.data <= "+dataFimCompetencia
  demitido = []
  camposMatri = "rendimentoMensal, tipo, inicioVigencia, dataInicioContrato, pessoa(endereco(cep), cpf, ufEmissaoCtps, raca, serieCtps, ctps, nome, grauInstrucao, dataNascimento, sexo, pis, situacaoGrauInstrucao, deficiencias(tipo)), origem(id), funcionario(controleJornada, jornadaParcial, quantidadeHorasSemana, tipoAdmissao, primeiroEmprego, vinculoEmpregaticio(sefip, id, descricao, geraCaged), cargo(cbo(codigoClassificacao))), conselheiroTutelar(quantidadeHorasSemana, controleJornada, tipoAdmissao, primeiroEmprego, vinculoEmpregaticio(sefip, geraCaged, descricao), cargo(cbo(codigoClassificacao))), rescisao(data, motivoRescisao(classificacaoCaged))"
  fonteMatriculas.busca(ordenacao: "dataInicioContrato asc", criterio: filtroMatriculaDemissao,campos: camposMatri).each {item ->
    
    if(item.funcionario.vinculoEmpregaticio.geraCaged || item.conselheiroTutelar.vinculoEmpregaticio.geraCaged){
      demitido << item  
    }
  }
  
  if(parametros.gerarApenas.valor == 'ADMITIDOS_DEMITIDOS'){
    admitido.each {item -> dadosTipoC.add(item);listaAdmitido.add(item) }
    demitido.each {item -> dadosTipoC.add(item);listaDemitido.add(item) }
  }else if (parametros.gerarApenas.valor == 'ADMITIDOS'){
    admitido.each {item -> dadosTipoC.add(item);listaAdmitido.add(item)}
  }else if (parametros.gerarApenas.valor == 'DEMITIDOS'){
    demitido.each {item -> dadosTipoC.add(item);listaDemitido.add(item)}
  }
  
  //gerarCagedMatricula(admitido, demitido)
  
  return dadosTipoC
}


def totalEmpregadoPrimeiroDiaDataMesReferencia(){
  vigencia = parametros.dataEnvio.valor
  primeiroDia = Datas.data(Datas.ano(vigencia), Datas.mes(vigencia), 1)
  
  criterioMatricula = Criterio.onde('tipo').igual('FUNCIONARIO').e('dataInicioContrato').menorQue(primeiroDia, [formatacao: 'yyyy-MM-dd'])
  
  dadosMatricula = []
  fonteMatriculas.busca(ordenacao: "origem.id, inicioVigencia desc",criterio: criterioMatricula ,campos: "tipo,inicioVigencia,dataInicioContrato,pessoa(nome,situacaoGrauInstrucao, grauInstrucao,deficiencias(tipo)),origem(id),funcionario(controleJornada,tipoAdmissao,primeiroEmprego,vinculoEmpregaticio(id,descricao,geraCaged),cargo(cbo(codigoClassificacao))), conselheiroTutelar(controleJornada, tipoAdmissao, primeiroEmprego, vinculoEmpregaticio(geraCaged, descricao)), rescisao(data, motivoRescisao(classificacaoCaged))").each {item ->	
    if(item.funcionario.vinculoEmpregaticio.geraCaged || item.conselheiroTutelar.vinculoEmpregaticio.geraCaged){
      if(item.rescisao.data.compareTo(primeiroDia) > 0 || tratarDataRescisaoNulo(item.rescisao.data)) {
        dadosMatricula << item
      }
    }
  }
  return dadosMatricula.size()  
}


def initVariaveisRegistroTipoA(){
  registroTipoA = []
  mudouEndereco = (parametros.mudouEndereco.valor == 'true' ? '2' : '1')
  dataFormatada = Datas.formatar(parametros.dataEnvio.valor, 'MMyyyy')
  municipio = parametros.municipio.valor
  logradouro = parametros.logradouro.valor
  bairro = parametros.bairro.valor
  numero = parametros.numero.valor
  tipoBList = []
  
  registroTipoA << [
    tipoRegistro : 'A',
    tipoLayout : 'L2009',
    filler : '', 
    competencia : dataFormatada,
    alteracaoEndereco : mudouEndereco,
    tipoIdentificador : '1',
    nrIdentificadoAutorizado : parametros.inscricao.valor,
    nomeRazaoSocial :  parametros.nomeResponsavel.valor.take(35),
    endereco : logradouro+','+numero+','+bairro+','+municipio,
    cep : parametros.cep.valor,
    uf : '', 
    telefone : parametros.telefone.valor,
    ddd : '',
    nrRamal : parametros.ramal.valor != 'null' ? parametros.ramal.valor : '',
    totalEstabelecimentoInformado : '',
    totalMovimentacaoInformado : '',
    gerarApenas : parametros.gerarApenas.valor,  	
    numeroConvenio : parametros.numeroConvenio.valor,
    listTipoB : tipoBList
  ]
  
  return registroTipoA
}

def initVariaveisRegistroTipoB(){
  registroTipoB = []
  tipoCList = []
  primeiraRemessa = (parametros.primeiraRemessa.valor == 'true' ? '1' : '2')
  encerramentoAtividade = parametros.encerramentoAtividades.valor == 'true' ? '3' : parametros.mudouEndereco.valor != 'true' ? '1' : '2'
  registroTipoB << [
    tipoRegistro : 'B',
    tipoIdentificador : '1',
    numeroIdentificadorEstabelecimento : '',
    primeiraRemessa : primeiraRemessa,
    alteracao : encerramentoAtividade,
    cep : '',
    filler : '',
    nomeRazaoSocialEstabelecimento : '',
    enderecoEstabelecimento : '',
    bairro : '',
    uf : '',
    totalEmpregadoExistentePrimeiroDia : '',
    porteEstabelecimento : '2',
    cnaeDoisPontoZeroSubClasse : '',
    ddd : '',
    telefone : '',
    email : '',
    listTipoC : tipoCList
  ]
  return registroTipoB
}

def initVariaveisRegistroTipoC(){
  registroTipoC = []
  
  registroTipoC << [ 
    tipoRegistro : 'C',
    tipoIdentificador : '1',
    numeroIdentificadorEstabelecimento : '',
    pisPasep : '',
    sexo : '',
    dataNascimento : '',
    grauInstrucao : '',
    filler : '',
    salarioMensal : '',
    horasContratuais: '',
    dataAdmissao : '',
    tipoMovimento : '',
    desligamento : '',
    dataDesligamento : '',
    nomeEmpregado : '',
    nrCarteiraTrabalho : '',
    serieCarteiraTrabalho : '',
    racaCor : '', 
    pessoaDeficiencia : '',
    cboDoisMill : '',
    aprendiz : '', 
    ufCarteriraTrabalho : '',
    tipoDeficienciaBeneficiarioReabilitado : '',
    cpf : '',
    cepResidenciaTrabalhador : '',
    codigoExameMedico : '', 
    dataExameMedico : '',
    cnpjLaboratorio : '',
    ufCrm : '',
    crm : '', 
    trabalhoParcial : '',
    teleTrabalho : '',
    trabalhoIntermitente : '2'
  ]
  
  return registroTipoC
}

def escreverArquivoRegistro(registroList){
  contadorSequencial = 1
  percorrer(registroList){ tipoA ->
    arquivo.escrever(tipoA.tipoRegistro)      
    arquivo.escrever(tipoA.tipoLayout)
    arquivo.escrever(preencherComEspacos(tipoA.filler, 3))       
    arquivo.escrever(tipoA.competencia)
    arquivo.escrever(tipoA.alteracaoEndereco)
    arquivo.escrever(preencherZerosEsquerda(contadorSequencial.toString(), 5))
    arquivo.escrever(tipoA.tipoIdentificador)
    arquivo.escrever(preencherZerosEsquerda(tipoA.nrIdentificadoAutorizado.toString(), 14))   
    arquivo.escrever(preencherComEspacos(tipoA.nomeRazaoSocial, 35))
    arquivo.escrever(preencherComEspacos(tipoA.endereco.take(40), 40))
    arquivo.escrever(tipoA.cep.take(8))
    arquivo.escrever(tipoA.uf.take(2))
    arquivo.escrever(tratarDDD(tipoA.telefone))
    arquivo.escrever(tratarTelefones(tipoA.telefone) )
    arquivo.escrever(preencherZerosEsquerda(tipoA.nrRamal.take(5), 5))
    arquivo.escrever(preencherZerosEsquerda(tipoA.totalEstabelecimentoInformado, 5))
    arquivo.escrever(preencherZerosEsquerda(tipoA.totalMovimentacaoInformado, 5))
    arquivo.escrever(preencherComEspacos(tipoA.filler, 92))
    
    tipoA.listTipoB.each{ tipoB ->
      contadorSequencial++
        arquivo.novaLinha()
      arquivo.escrever(tipoB.tipoRegistro.take(1))
      arquivo.escrever(tipoB.tipoIdentificador.take(1))
      arquivo.escrever(preencherZerosEsquerda(tipoB.numeroIdentificadorEstabelecimento, 14))
      arquivo.escrever(preencherZerosEsquerda(contadorSequencial.toString(), 5))
      arquivo.escrever(tipoB.primeiraRemessa.take(1))
      arquivo.escrever(tipoB.alteracao.take(1))
      arquivo.escrever(preencherZerosEsquerda(tipoB.cep.take(8),8))
      arquivo.escrever(preencherComEspacos(tipoB.filler, 5))
      arquivo.escrever(preencherComEspacos(tipoB.nomeRazaoSocialEstabelecimento.take(40), 40))
      arquivo.escrever(preencherComEspacos(tipoB.enderecoEstabelecimento.take(40), 40))
      arquivo.escrever(preencherComEspacos(tipoB.bairro.take(20), 20))
      arquivo.escrever(preencherComEspacos(tipoB.uf.take(2), 2))
      arquivo.escrever(preencherZerosEsquerda(tipoB.totalEmpregadoExistentePrimeiroDia.take(5), 5))
      arquivo.escrever(tipoB.porteEstabelecimento.take(1))
      arquivo.escrever(preencherComEspacos(tipoB.cnaeDoisPontoZeroSubClasse.take(7), 7))
      arquivo.escrever(preencherZerosEsquerda(tratarDDD(tipoB.telefone), 4))
      arquivo.escrever(preencherZerosEsquerda(tratarTelefones(tipoB.telefone),8))
      arquivo.escrever(preencherComEspacos(tipoB.email.take(50), 50))
      arquivo.escrever(preencherComEspacos(tipoB.filler, 27))
      
      tipoB.listTipoC.each { tipoCC ->
        tipoCC.each { tipoC ->
          contadorSequencial++
            arquivo.novaLinha()
          arquivo.escrever(tipoC.tipoRegistro)
          arquivo.escrever(tipoC.tipoIdentificador)
          arquivo.escrever(preencherZerosEsquerda(tipoC.numeroIdentificadorEstabelecimento, 14))
          arquivo.escrever(preencherZerosEsquerda(contadorSequencial.toString(), 5))
          arquivo.escrever(preencherZerosEsquerda(tipoC.pisPasep,11))
          arquivo.escrever(tipoC.sexo == 'MASCULINO' ? '1' : '2')
          arquivo.escrever(tipoC.dataNascimento.take(8))
          arquivo.escrever(preencherComEspacos(tipoC.grauInstrucao,2))
          arquivo.escrever(preencherComEspacos(tipoC.filler, 4))
          arquivo.escrever(preencherZerosEsquerda(tipoC.salarioMensal,8))
          arquivo.escrever(preencherZerosEsquerda(tipoC.horasContratuais, 2))
          arquivo.escrever(tipoC.dataAdmissao.take(8))
          arquivo.escrever(preencherComEspacos(tipoC.tipoMovimento,2))
          arquivo.escrever(preencherZerosEsquerda(tipoC.dataDesligamento,2))
          arquivo.escrever(preencherComEspacos(tipoC.nomeEmpregado.take(40), 40))
          arquivo.escrever(preencherComEspacos(tipoC.nrCarteiraTrabalho.take(8),8))
          arquivo.escrever(preencherComEspacos(tipoC.serieCarteiraTrabalho.take(4),4))
          arquivo.escrever(preencherComEspacos(tipoC.filler, 7))
          arquivo.escrever(tipoC.racaCor.take(1))
          arquivo.escrever(preencherZerosEsquerda(tipoC.pessoaDeficiencia,1))
          arquivo.escrever(preencherZerosEsquerda(tipoC.cboDoisMill.take(6),6))
          arquivo.escrever(tipoC.aprendiz)
          arquivo.escrever(preencherComEspacos(tipoC.ufCarteriraTrabalho.take(2),2))
          arquivo.escrever(preencherZerosEsquerda(tipoC.tipoDeficienciaBeneficiarioReabilitado,1))
          arquivo.escrever(preencherZerosEsquerda(tipoC.cpf.take(11),11))
          arquivo.escrever(preencherZerosEsquerda(tipoC.cepResidenciaTrabalhador.take(8),8))
          arquivo.escrever(preencherComEspacos(tipoC.codigoExameMedico.take(17),17))
          arquivo.escrever(preencherComEspacos(tipoC.dataExameMedico.take(8),8))
          arquivo.escrever(preencherComEspacos(tipoC.cnpjLaboratorio.take(14),14)) 
          arquivo.escrever(preencherComEspacos(tipoC.ufCrm.take(2),2))
          arquivo.escrever(preencherComEspacos(tipoC.crm.take(10),10))
          arquivo.escrever(preencherZerosEsquerda(tipoC.trabalhoParcial,1))
          arquivo.escrever(preencherZerosEsquerda(tipoC.teleTrabalho,1))
          arquivo.escrever(preencherZerosEsquerda(tipoC.trabalhoIntermitente,1))
          arquivo.escrever(preencherComEspacos(tipoC.filler, 27))
        }
      }
    }
  }
}

def gerarCagedMatricula(admitido, demitido){
  
  if(parametros.gerarApenas.valor == 'ADMITIDOS_DEMITIDOS'){
    if(admitido.size() > 0){
      admitido.each{ m ->
        dados = [
          codigoMatricula: m.id,
          codigoCaged: parametros.id.valor,
          situacaoMatricula: 'ADMITIDO',
          situacaoEnvioMatricula: 'PENDENTE_VALIDACAO_ENVIO'
        ]  
        fonteCagedMatricula.importa(conteudo: dados)
      }
    }
    if(demitido.size() > 0){
      demitido.each{ m ->
        dados = [
          codigoMatricula: m.id,
          codigoCaged: parametros.id.valor,
          situacaoMatricula: 'DEMITIDO',
          situacaoEnvioMatricula: 'PENDENTE_VALIDACAO_ENVIO'
        ]  
        fonteCagedMatricula.importa(conteudo: dados)
      }
    }
  }else if (parametros.gerarApenas.valor == 'ADMITIDOS'){
    if(admitido.size() > 0){
      admitido.each{ m ->
        dados = [
          codigoMatricula: m.id,
          codigoCaged: parametros.id.valor,
          situacaoMatricula: 'ADMITIDO',
          situacaoEnvioMatricula: 'PENDENTE_VALIDACAO_ENVIO'
        ]  
        fonteCagedMatricula.importa(conteudo: dados)
      }
    }
  }else if (parametros.gerarApenas.valor == 'DEMITIDOS'){
    if(demitido.size() > 0){
      demitido.each{ m ->
        dados = [
          codigoMatricula: m.id,
          codigoCaged: parametros.id.valor,
          situacaoMatricula: 'DEMITIDO',
          situacaoEnvioMatricula: 'PENDENTE_VALIDACAO_ENVIO'
        ]  
        fonteCagedMatricula.importa(conteudo: dados)
      }
    }
  }
}

init()

Resultado.arquivo(arquivo)