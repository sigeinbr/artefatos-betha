//paramatros: dataInicial, dataFinal, selecaoAvancada, matricula, id do nivel salarial (lista multipla)
esquema = [
  nivelId: Esquema.caracter,
  descricaoNivel: Esquema.caracter,
  //classeNivel: Esquema.caracter,
  //referenciaNivel: Esquema.caracter,
  valorNivel: Esquema.numero, //fatorValor
  classeReferencia: Esquema.caracter,
  
  codigoMatricula: Esquema.caracter,
  nomePessoa: Esquema.caracter, 
  descricaoCargo: Esquema.caracter,
  situacaoFuncional: Esquema.caracter,
  rendimentoMensal: Esquema.numero, //fatorValor
  //codContrato: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

//PARAMETROS
dataInicial = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor

selecaoAvancada = parametros.selecaoAvancada.selecionados?.valor?:''
se(selecaoAvancada?.size() > 0){
  selecaoAvancada = selecaoAvancada.join(',').substituir("[","").substituir("]", "")
  selecaoAvancada = "id in ($selecaoAvancada)"
}


niveisSalariais = parametros.niveisSalariais.selecionados?.valor?:nulo
//mostrarSomenteQuebra = parametros.somenteQuebra.selecionado.valor
rendimentoPiso = parametros.rendimentoPiso?.valor?:0
rendimentoTeto = parametros.rendimentoPiso?.valor?:999999
p_matricula = parametros.p_matricula.selecionados?.valor?:nulo
demitidos = parametros.demitidos.selecionado.valor

//MAPAS
mapaNiveis = [:]
mapaMatricula = [:]

//BUSNCA NA FONTE NIVEL

//niveisSalariais = (""+ niveisSalariais).expressao(~/[\[\]]/).substituirPor("")
fonteNivelSalarial = Dados.pessoal.v2.nivelSalarial;
criterioNivel = Criterio.onde("descricao").contidoEm(niveisSalariais, [delimitador:'"'])

dadosNivelSalarial = fonteNivelSalarial.busca(campos: "dataHoraCriacao, inicioVigencia, situacao, valor, descricao, id, classesReferencias(id, classe, referencia, ordem, fatorValor)", criterio: criterioNivel)
percorrer (dadosNivelSalarial) { ns ->
  
  se((ns.inicioVigencia >= dataInicial) && (ns.inicioVigencia <= dataFinal) && (ns.situacao == "ATIVO") ){
    percorrer(ns.classesReferencias){ classe ->
      chave = [
        id: ns.id
      ]
 
      mapaNiveis[chave] =[
        id: ns.id,
        inicioVigencia: ns.inicioVigencia,
        situacao: ns.situacao,
        valor: ns.valor,
        descricao: ns.descricao,
        
        classe: classe.classe,
        referencia: classe.referencia,
        fatorValor: classe.fatorValor
      ]
    }
  }
}


//BUSCA MATRICULAS
fonteMatriculas = Dados.pessoal.v2.matriculas;

criterioMatricula = Criterio.onde("rendimentoMensal").maiorOuIgualQue(rendimentoPiso)
.e("rendimentoMensal").menorOuIgualQue(rendimentoTeto)

se(demitidos == "NAO"){
  criterioMatricula = "$criterioMatricula and situacao != 'DEMITIDO'"
}

se(p_matricula){
  criterioMatricula = "$criterioMatricula and id in $p_matricula"
}
//imprimir "criterioMatricula = $criterioMatricula"

// TIREI A SELEÇÃO AVANÇADA parametros:["selecaoAvancada":"id in ($selecaoAvancada)"]

dadosMatriculas = fonteMatriculas.busca(campos: "id, codigoMatricula(numero, contrato), pessoa(nome), funcionario(nivelSalarial(id, valor), classeReferencia(id, classe, referencia), cargo(id, descricao)), rendimentoMensal, situacao", criterio: criterioMatricula, parametros:["selecaoAvancada":selecaoAvancada])
percorrer (dadosMatriculas) { m ->
  	
  chaveNiveis = [id: m.funcionario.nivelSalarial.id]
  se(mapaNiveis[chaveNiveis]){
    
    fonte.inserirLinha([
      nivelId: mapaNiveis[chaveNiveis].id,
      descricaoNivel: mapaNiveis[chaveNiveis].descricao,
      valorNivel: mapaNiveis[chaveNiveis].fatorValor,
      classeReferencia: m.funcionario.classeReferencia?.classe?:""+"-"+m.funcionario.classeReferencia?.referencia?:"",
      
      codigoMatricula: m.codigoMatricula.numero+"/"+m.codigoMatricula.contrato,
      nomePessoa: m.pessoa.nome,
      descricaoCargo: m.funcionario.cargo.descricao,
      situacaoFuncional: m.situacao,
      rendimentoMensal: m.rendimentoMensal      
    ])
    // O PRA TESTAR O IMPRIMIR 
    linha = [
      nivelId: mapaNiveis[chaveNiveis].id,
      descricaoNivel: mapaNiveis[chaveNiveis].descricao,
      valorNivel: mapaNiveis[chaveNiveis].fatorValor,
      classeReferencia: m.funcionario.classeReferencia?.classe?:""+"-"+m.funcionario.classeReferencia?.referencia?:"",
      
      codigoMatricula: m.codigoMatricula.numero+"/"+m.codigoMatricula.contrato,
      nomePessoa: m.pessoa.nome,
      descricaoCargo: m.funcionario.cargo.descricao,
      situacaoFuncional: m.situacao,
      rendimentoMensal: m.rendimentoMensal      
    ]
    imprimir linha
  }  
  
}

retornar fonte