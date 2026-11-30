// Importação de componentes
UtilParam = importar('utilitario_parametro')

// *** Fonte de dados ***
fonte = Dados.folha.v2.remuneracoes;


// Esquema da fonte nova
esquema = [
  matricula: Esquema.caracter,
  funcionario_nome: Esquema.caracter,
  beneficiario_cpf: Esquema.caracter,
  beneficiario_nome: Esquema.caracter,
  anoBase: Esquema.caracter,
  mes: Esquema.caracter,
  tipoFolha: Esquema.caracter,
  percentual: Esquema.numero,
  valor: Esquema.numero,
]

fonteEsquema = Dados.dinamico.v2.novo(esquema)

//Funções
def formatarCpf(nrCpf) {
  nrCpf = nrCpf != "" ? ((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11))) : ""
  return nrCpf
}

//Parâmetro de matricula
ordenacaoMatricula = parametros.ordem.selecionado
filtroSelecaoMatricula = ""
if (parametros.matriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoMatricula = selecaoId
}

// Parâmetro beneficiario
filtroSelecaoBeneficiario = ""
if (parametros.beneficiario.selecionado) {
  selecaoId = ("" + parametros.beneficiario.selecionado).substituir("[", "").substituir("]", "")
  filtroSelecaoBeneficiario = selecaoId
}


anoBase = parametros.anoBase.valor
listaMeses = ["01-JANEIRO", "02-FEVEREIRO", "03-MARÇO", "04-ABRIL", "05-MAIO", "06-JUNHO", "07-JULHO", "08-AGOSTO", "09-SETEMBRO", "10-OUTUBRO", "11-NOVEMBRO", "12-DEZEMBRO"]

percorrer (listaMeses){ mes ->
  
  competencia = anoBase + "-" + mes.subTexto(0,2)
  
  filtroRemuneracoes = "competencia = '$competencia'"
  if(filtroSelecaoMatricula){
    filtroRemuneracoes += " and matricula.id in ($filtroSelecaoMatricula)" 
  }
  
  
  camposRemuneracoes = "id, codigoMatricula.numero, codigoMatricula.digitoVerificador, codigoMatricula.contrato, matricula.tipo, tipoProcessamento, matricula.pessoa.nome, totalBruto, tipoProcessamento"
  dadosRemuneracoes = fonte.busca(criterio: filtroRemuneracoes,campos: camposRemuneracoes,parametros:[selecaoAvancada:''])
  
  percorrer (dadosRemuneracoes) { r -> 
    camposEventos = "id, codigoEvento, descricaoEvento, tipo, classificacaoEvento, valorCalculado"
    dadosEventos = fonte.buscaEventosDaFolha(criterio: "configuracao.classificacao = 'PENSAOALIMENTICIA'", campos: camposEventos,parametros:["idFolha":r.id])
    percorrer (dadosEventos) { e -> 
      
      dadosRemuneracoes = fonte.buscaRateioDependentesEventoDaFolha(campos: "dependencia(pessoaDependente(nome, cpf))", parametros:["idFolha":r.id, "idEvento":e.id])
      percorrer (dadosRemuneracoes) { d ->
        
        if (filtroSelecaoBeneficiario){
          if(d.dependencia.pessoaDependente.cpf != filtroSelecaoBeneficiario){continuar()}
        }
        percentual = Numeros.trunca((e.valorCalculado * 100) / r.totalBruto,2)
        imprimir " ----> " + mes.subTexto(3,15) + " " + r.tipoProcessamento + " "  + d.dependencia.pessoaDependente.nome + " " + r.codigoMatricula.numero + " - " + r.matricula.pessoa.nome + " " + e.codigoEvento + " " + e.descricaoEvento + " " + r.totalBruto + " " + percentual + "% " + e.valorCalculado 
        

        fonteEsquema.inserirLinha(
          matricula: r.codigoMatricula.numero,
          funcionario_nome: r.matricula.pessoa.nome,
          beneficiario_cpf: d.dependencia.pessoaDependente.cpf,
          beneficiario_nome: d.dependencia.pessoaDependente.nome,
          anoBase: anoBase,
          mes: mes.subTexto(3,15),
          tipoFolha: r.tipoProcessamento,
          percentual: percentual,
          valor:  e.valorCalculado,
        )
      }
    }
  }
}

retornar fonteEsquema