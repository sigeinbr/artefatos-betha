formatoMatricula = parametros.formatoMatricula.selecionado.valor
dadoServidor = []
competencia = parametros.competencia.valor
nomeArquivo = 'SERVIDOR.TXT'
arquivoCsv = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1', entreAspas: 'N', delimitador:';'])
nomePai = ''
nomeMae = ''
conjuge = ''
cep = ''
tel = []
cel = []
email = []
cep = ' ' 
endNum = ' ' 
endBairro = ' '
endMun = ' ' 
endEst = ' '
endRua = ' '
endComp = ' '


fonteEntidadesDatabase = Dados.pessoal.v2.entidadesDatabase;
dadosEntidadesDatabase = fonteEntidadesDatabase.buscaEntidadesMesmoDatabase(campos: "nome", primeiro:true)


fonteRemuneracoes = Dados.folha.v2.remuneracoes;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
filtroRemuneracoes = "matricula.situacao not in ('DEMITIDO','CESSADO') and competencia = '$competencia' and tipoProcessamento = 'MENSAL'"
dadosRemuneracoes = fonteRemuneracoes.busca(ordenacao: "matricula.pessoa.nome", criterio: filtroRemuneracoes,campos: "matricula.funcionario.vinculoEmpregaticio.sefip, codigoMatricula(numero,contrato), matricula(pessoa(nome, cpf, pis, sexo, dataNascimento, ctps, id), contaBancariaPagamento(agencia(banco(numeroBanco), numero), numero), funcionario(cargo(descricao, id, tipo(descricao))), situacao, rendimentoMensal, dataInicioContrato), totalBruto, competencia, tipoProcessamento, valorLiquido")

percorrer (dadosRemuneracoes) { i ->
  
  nomePai = ''
  nomeMae = ''
  conjuge = ''
  agencia = ''
  tel = []
  cel = []
  endereco = []
  email = []
  
  if(i.matricula.pessoa.sexo == 'MASCULINO'){
    sex = 'M' 
  }else {
    sex = 'F' 
  }
  
  dadosPessoaFisica = fontePessoaFisica.busca(criterio: "id = $i.matricula.pessoa.id",campos: "estadoCivil, nacionalidade, numeroRgIdentidade, orgaoEmissorRg, ufRg, dataEmissaoRg, numeroCarteiraTrabalho")
  percorrer (dadosPessoaFisica) { j ->
    
    
    dadosPessoaFisicak = fontePessoaFisica.buscaEndereco(campos: "cep, numero, complemento, descricao, bairro(nome, municipio(nome, estado(uf))), logradouro(descricao)", parametros:["pessoaFisicaId": i.matricula.pessoa.id])
    percorrer (dadosPessoaFisicak) { k ->

      
      cep = k.cep
        endNum = k.numero
        endBairro = k.bairro.nome
        endMun = k.bairro.municipio.nome 
        endEst = k.bairro.municipio.estado.uf
        endRua = k.logradouro.descricao
        endComp = k.complemento
      
    }
    

    dadosPessoaFisical = fontePessoaFisica.buscaEmail(campos: "endereco",parametros:["pessoaFisicaId":i.matricula.pessoa.id])
    percorrer (dadosPessoaFisical) { l ->
      email << l.endereco
      
    }
    
    
    dadosPessoaFisicam = fontePessoaFisica.buscaTelefone(campos: "numero, tipo",parametros:["pessoaFisicaId":i.matricula.pessoa.id])
    percorrer (dadosPessoaFisicam) { m ->
      if(m.tipo == 'CELULAR'){
        cel << 
          m.numero
        
      }
      if(m.tipo == 'FIXO'){
        tel << 
          m.numero
        
      }
    }
    
    dadosPessoaFisican = fontePessoaFisica.buscaFiliacao(campos: "nome, tipoFiliacao",parametros:["pessoaFisicaId":i.matricula.pessoa.id])
    percorrer (dadosPessoaFisican) { n ->
      if(n.tipoFiliacao == 'PAI'){
        nomePai = n.nome 
      }
      if(n.tipoFiliacao == 'MAE'){
        nomeMae = n.nome 
      } 
    }
    filtroPessoaFisica = "grau = 'CONJUGE'"
    dadosPessoaFisicao = fontePessoaFisica.buscaDependente(criterio: filtroPessoaFisica,campos: "pessoaDependente(nome)",parametros:["pessoaFisicaId":i.matricula.pessoa.id])
    percorrer (dadosPessoaFisicao) { o ->
      
      conjuge = o.pessoaDependente.nome
    }
    
    
    dadosPessoaFisicap = fontePessoaFisica.buscaContaBancaria(campos: "agencia(numero), principal",parametros:["pessoaFisicaId":i.matricula.pessoa.id])
    
    percorrer (dadosPessoaFisicap) { p ->
      if(p.principal == true){
        agencia = p.agencia.numero
      }
      
    }
    
    estabilidade = "ESTAVEL"
    
    se(i.matricula.funcionario.vinculoEmpregaticio.sefip != "SERVIDOR_PUBLICO_EFETIVO"){
     estabilidade = "NAO ESTAVEL" 
    }
    
    contrato = ""
    matricula = ""
    se("$i.codigoMatricula.contrato" != "0"){
      contrato = "$i.codigoMatricula.contrato"
    }
    
    se(formatoMatricula == "SOMENTE_MATRICULA"){
      matricula = "$i.codigoMatricula.numero"
    }
    se(formatoMatricula == "MATRICULA_BARRA_CONTRATO"){
      matricula = "$i.codigoMatricula.numero"+"/$contrato"
    }
    se(formatoMatricula == "MATRICULA_CONTRATO"){
      matricula = "$i.codigoMatricula.numero"+"$contrato"
    }
    linhaDoArquivo = []
    linhaDoArquivo.add(i.matricula.pessoa.nome)
    linhaDoArquivo.add(i.matricula.pessoa.cpf)
    linhaDoArquivo.add(j.numeroCarteiraTrabalho)  
    linhaDoArquivo.add(j.numeroRgIdentidade)
    linhaDoArquivo.add(j.orgaoEmissorRg)
    linhaDoArquivo.add(j.ufRg)
    linhaDoArquivo.add(j.dataEmissaoRg.formatar('dd/MM/yyyy'))
    linhaDoArquivo.add(i.matricula.pessoa.pis)
    linhaDoArquivo.add(sex)
    linhaDoArquivo.add(j.estadoCivil)
    linhaDoArquivo.add(j.nacionalidade)
    linhaDoArquivo.add(i.matricula.pessoa.dataNascimento.formatar('dd/MM/yyyy'))
    linhaDoArquivo.add(conjuge)
    linhaDoArquivo.add(nomeMae)
    linhaDoArquivo.add(nomePai)
    linhaDoArquivo.add(cep)
    linhaDoArquivo.add(endRua + " " + endNum)
    linhaDoArquivo.add(endComp)
    linhaDoArquivo.add(endBairro)
    linhaDoArquivo.add(endMun)
    linhaDoArquivo.add(endEst)
    linhaDoArquivo.add(tel[0]?:"")
    linhaDoArquivo.add(cel[0]?:"")
    linhaDoArquivo.add(email[0]?:"")
    linhaDoArquivo.add(matricula)
    linhaDoArquivo.add(i.matricula.dataInicioContrato.formatar('dd/MM/yyyy'))
    linhaDoArquivo.add('1')
    linhaDoArquivo.add(dadosEntidadesDatabase.nome)
    linhaDoArquivo.add(i.matricula.funcionario.cargo.id)
    linhaDoArquivo.add(i.matricula.funcionario.cargo.descricao)
    linhaDoArquivo.add(estabilidade)
    linhaDoArquivo.add(i.matricula.contaBancariaPagamento.agencia.banco.numeroBanco)
    linhaDoArquivo.add(agencia)
    linhaDoArquivo.add(agencia)
    linhaDoArquivo.add('')
    linhaDoArquivo.add('')
    linhaDoArquivo.add('')
    linhaDoArquivo.add(i.matricula.rendimentoMensal)
    linhaDoArquivo.add('')
    linhaDoArquivo.add(i.totalBruto)
    linhaDoArquivo.add(i.valorLiquido)
    arquivoCsv.escrever(linhaDoArquivo.join(';'))
    imprimir linhaDoArquivo                        
    linhaDoArquivo = []
    arquivoCsv.novaLinha()
    
  }
  
}







Resultado.arquivo(arquivoCsv, nomeArquivo)




