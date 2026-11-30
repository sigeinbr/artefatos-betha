def getRemoverCaracterEspeciais = importar('commons_sefip').getRemoverCaracterEspeciais
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
arquivo = Arquivo.novo('qualificacao_cadastral.txt', 'txt', [ encoding: 'iso-8859-1' ]);

tipoPessoas = parametros.tipoPessoa.selecionado
situacaoMatricula = ['TRABALHANDO', 'FALTA', 'AFASTADO', 'CEDIDO', 'FERIAS', 'SEM_VINCULO', 'APOSENTADO', 'PENSIONISTA', 'BENEFICIO_SUSPENSO']

fonteMatriculas = Dados.pessoal.v2.matriculas;
criterioMatricula = ''
if(tipoPessoas.toString() != 'todas'){
  criterioMatricula = Criterio.onde('situacao').contidoEm(situacaoMatricula)
  fonteMatriculas.busca(campos: "pessoa(id)", criterio: criterioMatricula).each{ itemMatriculas ->
    
    criterioPessoaMatriculaAtiva = Criterio.onde('id').igual(itemMatriculas.pessoa.id)
    fontePessoaFisica.busca(campos: "id, nome, cpf, dataNascimento, numeroPisPasep", criterio: criterioPessoaMatriculaAtiva).each{ itemPessoaFisica ->
      imprimir itemPessoaFisica.cpf + ';' + itemPessoaFisica.numeroPisPasep + ';' + itemPessoaFisica.nome + ';' + itemPessoaFisica.dataNascimento.formatar('ddMMyyyy')
      resultado = itemPessoaFisica.cpf + ';' + itemPessoaFisica.numeroPisPasep + ';' + getRemoverCaracterEspeciais(itemPessoaFisica.nome) + ';' + itemPessoaFisica.dataNascimento.formatar('ddMMyyyy')
      
      arquivo.escrever(resultado)
      arquivo.novaLinha()
      
      if(tipoPessoas.toString() == 'matriculasAtivas&dependentes'){
        fontePessoaFisica.buscaDependente(campos: "pessoaDependente(id, nome, cpf, dataNascimento)", parametros:["pessoaFisicaId": itemPessoaFisica.id]).each{ itemDependentePessoaFisica ->
          imprimir itemDependentePessoaFisica.pessoaDependente.cpf + ';' + ';' + itemDependentePessoaFisica.pessoaDependente.nome + ';' + itemDependentePessoaFisica.pessoaDependente.dataNascimento.formatar('ddMMyyyy')
          resultadoDependente = itemDependentePessoaFisica.pessoaDependente.cpf + ';' + ';' + getRemoverCaracterEspeciais(itemDependentePessoaFisica.pessoaDependente.nome) + ';' + itemDependentePessoaFisica.pessoaDependente.dataNascimento.formatar('ddMMyyyy')
          
          arquivo.escrever(resultadoDependente)
          arquivo.novaLinha()
        }
      }
    }
  }
}else{
  fontePessoaFisica.busca(campos: "id, nome, cpf, dataNascimento, numeroPisPasep").each{ itemPessoaFisica ->
    imprimir itemPessoaFisica.cpf + ';' + itemPessoaFisica.numeroPisPasep + ';' + itemPessoaFisica.nome + ';' + itemPessoaFisica.dataNascimento.formatar('ddMMyyyy')
    resultado = itemPessoaFisica.cpf + ';' + itemPessoaFisica.numeroPisPasep + ';' + getRemoverCaracterEspeciais(itemPessoaFisica.nome) + ';' + itemPessoaFisica.dataNascimento.formatar('ddMMyyyy')
    
    arquivo.escrever(resultado)
    arquivo.novaLinha()
        
    fontePessoaFisica.buscaDependente(campos: "pessoaDependente(id, nome, cpf, dataNascimento)", parametros:["pessoaFisicaId": itemPessoaFisica.id]).each{ itemDependentePessoaFisica ->
      imprimir itemDependentePessoaFisica.pessoaDependente.cpf + ';' + ';' + itemDependentePessoaFisica.pessoaDependente.nome + ';' + itemDependentePessoaFisica.pessoaDependente.dataNascimento.formatar('ddMMyyyy')
      resultadoDependente = itemDependentePessoaFisica.pessoaDependente.cpf + ';' + ';' + getRemoverCaracterEspeciais(itemDependentePessoaFisica.pessoaDependente.nome) + ';' + itemDependentePessoaFisica.pessoaDependente.dataNascimento.formatar('ddMMyyyy')
      
      arquivo.escrever(resultadoDependente)
      arquivo.novaLinha()
    }
  }
}

Resultado.arquivo(arquivo)