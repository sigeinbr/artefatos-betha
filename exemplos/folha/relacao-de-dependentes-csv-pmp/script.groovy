esquema = [
  nomePessoa: Esquema.caracter,
  dependentes: Esquema.objeto([
    nome: Esquema.caracter,
    grau: Esquema.caracter,
    dataNascimento: Esquema.caracter,
    pensao: Esquema.caracter,
    desconto: Esquema.caracter,
    valor: Esquema.numero,
  ])	
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

pFamilia = parametros.pFamilia?.selecionado?.valor ?:""
pPessoaFisica  = parametros.pPessoaFisica?.selecionados?.valor ?: ""
pGrau = parametros.pGrau?.selecionado?.valor ?: ""
pPensao = parametros.pPensao.selecionado.valor
pSelecaoAvancada = parametros.selecaoAvancada.selecionados?.valor

filtroSelecaoAvancada = ''
if(pSelecaoAvancada){
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(', ')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

listDados = []

matriculasValidas = fonteMatriculas.busca(criterio: "situacao not in ('INATIVO', 'DEMITIDO')", campos: "pessoa(id), codigoMatricula.numero", parametros: param)
idsMatriculasValidas = matriculasValidas.collect{ it.pessoa.id }

idsMatriculasValidas.collate(100).each{ idMat ->
  criterioPessoaFisica = "id in (${idMat.join(', ')})"
  
  if(pPessoaFisica){
    criterioPessoaFisica += " and id in (${pPessoaFisica.join(', ')})"
  }
  
  mapPessoaFisica = Dados.pessoal.v2.pessoaFisica.busca(criterio: criterioPessoaFisica, campos: "id, nome, nomeSocial").collectEntries{[(it.id): it.nomeSocial ?: it.nome]}
  
  mapPessoaFisica.keySet().each{ idPessoa ->
    matricula = matriculasValidas.find{it.pessoa.id == idPessoa}
    imprimir "matricula: $matricula"
    dependentes = []
    
    criterioDependente = ""
    
    if(pPensao.equals("S")){
      if(criterioDependente.equals("")){
        criterioDependente = "pensao = true"
      }else{
        criterioDependente += " and pensao = true"
      }
    }
    
    if(pGrau){
      if(criterioDependente.equals("")){
        criterioDependente = "grau = '$pGrau'"
      }else{
        criterioDependente += " and grau = '$pGrau'"
      }
    }
    
    dadosDependentes = Dados.pessoal.v2.pessoaFisica.buscaDependente(parametros:["pessoaFisicaId": idPessoa], criterio: criterioDependente, campos: "id, grau, pessoaDependente(id, nome), pessoaDependente(dataNascimento), pessoaDependente(dataNascimento), pensao, aplicacaoDesconto, percentualDesconto, valorDesconto, percentualPensaoFgts, salarioFamilia")
    se(pFamilia != ""){
      dadosDependentes = dadosDependentes.findAll{s -> s.salarioFamilia.toString() == pFamilia.toString()}
    }
    dadosDependentes.each{ itemDependentes ->
      
      dependentes << [
        nomeSocial: getNomeSocial(itemDependentes.pessoaDependente.id),
        nome: nomeSocial ?: itemDependentes.pessoaDependente.nome,
        grau: getGrauDependente(itemDependentes.grau),
        dataNascimento: itemDependentes.pessoaDependente.dataNascimento.formatar('dd/MM/yyyy'),
        salarioFamilia: itemDependentes.salarioFamilia ? "Sim" : "Nao",
        pensao: itemDependentes.pensao ? "Sim" : "Nao",
        desconto: itemDependentes.aplicacaoDesconto ? itemDependentes.aplicacaoDesconto.equals("VALOR_FIXO") ? "Valor fixo" : "Valor percentual" :  "",
        valor: itemDependentes.aplicacaoDesconto ? itemDependentes.aplicacaoDesconto.equals("VALOR_FIXO") ? itemDependentes.valorDesconto : itemDependentes.percentualDesconto :  0.0,
      ]
    }
    
    if (dependentes.size() > 0) {
      listDados << [
        matricula: matricula.codigoMatricula.numero,
        nomePessoa:  mapPessoaFisica[idPessoa],
        dependentes: dependentes,
      ]
    }   
  }
}

listDados = listDados.sort{a, b -> a.nome <=> b.nome}

arquivo = Arquivo.novo("dependentes.csv",'csv', [delimitador: ";"])
arquivo.escrever("matricula; Nome funcionario; nome dependente; grau; dataNascimento; recebe salario familia? ; pensao; desconto; valor;")
arquivo.novaLinha()
listDados.each{
  
  percorrer(it.dependentes){ dep ->
    arquivo.escrever(it.matricula)
    arquivo.escrever(it.nomePessoa)
    arquivo.escrever(dep.nome)
    arquivo.escrever(dep.grau)
    arquivo.escrever(dep.dataNascimento)
    arquivo.escrever(dep.salarioFamilia)
    arquivo.escrever(dep.pensao)
    arquivo.escrever(dep.desconto)
    arquivo.escrever(dep.valor)
    arquivo.novaLinha()
  }
  fonte.inserirLinha(it)
}


//Funções reservadas
def getGrauDependente(grau){
  switch (grau) {
    case "FILHO":
    return "Filho(a)"
    break
    
    case "CONJUGE":
    return "Cônjuge"
    break
    
    case "PAI_MAE":
    return "Pai/Mãe)"
    break
    
    case "IRMAO":
    return "Irmão(ã)"
    break
    
    case "AVO":
    return "Avô(ó)"
    break
    
    case "NETO":
    return "Neto(a)"
    break
    
    case "ENTEADO":
    return "Enteado(a)"
    break
    
    case "MENOR_TUTELADO":
    grau = "Menor tutelado"
    break
    
    case "COMPANHEIRO":
    return "Companheiro(a)"
    break
    
    case "BISNETO":
    return "Bisneto(a)"
    break
    
    case "BISAVO":
    return "Bisavô(ó)"
    break
    
    default:
      return "Não encontrado"
    break
  }
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

Resultado.arquivo(arquivo)
