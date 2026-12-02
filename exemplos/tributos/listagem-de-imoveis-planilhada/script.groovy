removerAcentos = {a ->
  return a.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[í|î]/).substituirPor("i")  
  .expressao(~/[Í|Î]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú|û]/).substituirPor("u")
  .expressao(~/[Ú|Ü|Û]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")
}
filtroImoveis = "codigo >= ${parametros.imovelInicial.valor} and codigo <= ${parametros.imovelFinal.valor}"
se(parametros.desativados.selecionado.valor == "NAO"){filtroImoveis += " and situacao != 'DESATIVADO'"}

fonteImoveis = Dados.tributos.v2.imoveis;
fonteCamposAdicionais = Dados.tributos.v2.imoveis.camposAdicionais;
anoAtual = Datas.hoje().ano

listaImoveisId = []
chaveImovel = ""
mapaImovel = [:]
tipoDivida = ""

dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)

percorrer (dadosImoveis) { imov ->
  //	Planta de Valores do Imóvel 
  plantaValor = 0
  filtroPlantaValores = "logradouro.id = $imov.logradouro.id"+
    " and bairro.id = $imov.bairro.id"+
    " and (secao.id = $imov.secao or secao.id is null)"+
    " and (face.id = $imov.face.id or face.id is null)"+
    " and (distrito.id = $imov.distrito.id or distrito.id is null)" + 
    " and (inscricaoImobiliaria.campo1 = '${imov.inscricaoImobiliaria.campo1?:"-"}' or inscricaoImobiliaria.campo1 is null)"+
      " and (inscricaoImobiliaria.campo2 = '${imov.inscricaoImobiliaria.campo2?:"-"}' or inscricaoImobiliaria.campo2 is null)"+
        " and (inscricaoImobiliaria.campo9 = '${imov.inscricaoImobiliaria.campo9?:"-"}' or inscricaoImobiliaria.campo9 is null)"+
          " and (inscricaoImobiliaria.campo7 = '${imov.inscricaoImobiliaria.campo7?:"-"}' or inscricaoImobiliaria.campo7 is null)"+
            " and (inscricaoImobiliaria.campo8 = '${imov.inscricaoImobiliaria.campo8?:"-"}' or inscricaoImobiliaria.campo8 is null)"+
              " and (inscricaoImobiliaria.campo5 = '${imov.inscricaoImobiliaria.campo5?:"-"}' or inscricaoImobiliaria.campo5 is null)"+
                " and (inscricaoImobiliaria.campo6 = '${imov.inscricaoImobiliaria.campo6?:"-"}' or inscricaoImobiliaria.campo6 is null)"+
                  " and (inscricaoImobiliaria.campo3 = '${imov.inscricaoImobiliaria.campo3?:"-"}' or inscricaoImobiliaria.campo3 is null)"+
                    " and (inscricaoImobiliaria.campo4 = '${imov.inscricaoImobiliaria.campo4?:"-"}' or inscricaoImobiliaria.campo4 is null)"+
                      " and (inscricaoImobiliaria.campo10 = '${imov.inscricaoImobiliaria.campo10?:"-"}' or inscricaoImobiliaria.campo10 is null)"
  se(parametros.plantaValor.selecionado.valor == 'SIM'){
  plantaValor = Dados.tributos.v2.plantaValores.busca(criterio: filtroPlantaValores,ordenacao: "ano desc",primeiro:true)?.vlMetroQuadrado?:"-"
  }
  //	Planta de Valores do Imóvel (FIM)
  
  chaveImovel = imov.id
  se(!mapaImovel[chaveImovel]){
    mapaImovel[chaveImovel] = [
      id: imov.id,
      codigo: imov.codigo,
      tipoImovel: imov.tipoImovel.descricao,
      situacao: imov.situacao.valor,
      caracteristica: "",
      logradouro_codigo: imov.logradouro.codigo,
      tipoRua: imov.logradouro.tipoLogradouroDescricao,
      rua: imov.logradouro.nome,
      numero: imov.numero,
      complemento: imov.complemento,
      cep: imov.cep,
      bairro: imov.bairro.nome,
      secao: imov.secao,
      distrito: imov.distrito.nome,
      inscImob: imov.inscricaoImobiliariaFormatada,
      responsavel: imov.responsavel.nome,
      responsavelDoc: imov.responsavel.cpfCnpj,
      corresponsavel: imov.corresponsavel.nome,
      corresponsavelDoc: imov.corresponsavel.cpfCnpj,
      plantaValor: plantaValor
    ]
  }
  
  //MAPEANDO OS CAMPOS ADICIONAIS A SEREM BUSCADOS
  camposSelecionados = parametros.camposAdicionais?.selecionados?.valor?.join(',')?:nulo
  titulos = []
  se(camposSelecionados!=nulo){
    dadosCamposAdicionais = Dados.tributos.v2.camposAdicionais.busca(criterio: "id in ($camposSelecionados) and tipoCadastro = 'IMOVEIS'")
    percorrer (dadosCamposAdicionais) { i ->
      imprimir i
      titulos << i.titulo
    }
    titulos = titulos.unique()
  }
  //MAPEANDO OS CAMPOS ADICIONAIS A SEREM BUSCADOS (FIM)
  
  // VERIFICAÇÕES <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
  tipoDivida = ""
  possuiDivida = parametros.possuiDivida?.selecionado?.valor?:nulo;
  se(possuiDivida != nulo){
    apenasExecutada = parametros.apenasExecutada?.selecionado?.valor?:nulo;
    anoInicialDivida = parametros.anoInicialDivida?.valor?:1990;
    anoFinalDivida = parametros.anoFinalDivida?.valor?:2099;
    dividaNormal = Dados.tributos.v2.dividas.busca(criterio: "idImovel = $imov.id and ano >= $anoInicialDivida and ano <= $anoFinalDivida and executada = 'NAO' and situacaoDivida = 'ABERTO'",primeiro:true)? 'SIM' : 'NÃO'
    dividaExec = Dados.tributos.v2.dividas.busca(criterio: "idImovel = $imov.id and ano >= $anoInicialDivida and ano <= $anoFinalDivida and executada = 'SIM' and situacaoDivida = 'ABERTO'",primeiro:true)? 'SIM' : 'NÃO'
    se(possuiDivida == 'SIM' && dividaNormal == 'NÃO' && dividaExec == 'NÃO'){continuar()}
    se(possuiDivida == 'NÃO' && (dividaNormal == 'SIM' || dividaExec == 'SIM')){continuar()}
    se(possuiDivida == 'SIM' && apenasExecutada == 'SIM' && dividaExec == 'NÃO'){continuar()}
    se(dividaNormal == 'NÃO' && dividaExec == 'SIM'){tipoDivida = "AJUIZADA"}
    se(dividaNormal == 'SIM' && dividaExec == 'NÃO'){tipoDivida = "NORMAL"}
    se(dividaNormal == 'SIM' && dividaExec == 'SIM'){tipoDivida = "AMBAS"}
  }
  
  // VERIFICAÇÕES (FIM)<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
  
  listaImoveisId << chaveImovel
}

//CAPTURA DE CAMPOS ADICIONAIS
se(titulos.size() > 0){
  
  tamanhoBloco = 70
  listaIdsImoveis = listaImoveisId.collate(tamanhoBloco)
  dadosCamposAdicionais = [:]
  
  listaIdsImoveis.each { blocoIds ->
    percorrer(titulos){t->
      dadosBloco = fonteCamposAdicionais.busca(criterio: "id is not null and campoAdicional.titulo = '$t'",parametros:["idImovel":blocoIds.join(","),"ano":anoAtual]).collect{it}
      dadosBloco.each{b->
        dadosCamposAdicionais[b.idImovel,b.campoAdicional.titulo] = b.texto ? removerAcentos(b.texto) : b.opcoes ? removerAcentos(b.opcoes) : b.vlCampo ?: "-"
        //imprimir dadosCamposAdicionais
      }    
    }
  }
}
//CAPTURA DE CAMPOS ADICIONAIS (FIM)

rec = Arquivo.novo('imovel.html', 'txt');

rec.escrever('<table>')
rec.novaLinha()  
rec.escrever('<tr>')
rec.novaLinha()    
rec.escrever('<th>Codigo</th>')
rec.novaLinha()
rec.escrever('<th>Tipo</th>')
rec.novaLinha()
rec.escrever('<th>Situacao</th>')
rec.novaLinha()  
rec.escrever('<th>Codigo logradouro</th>')
rec.novaLinha()  
rec.escrever('<th>Tipo Logradouro</th>')
rec.novaLinha()
rec.escrever('<th>Logradouro</th>')
rec.novaLinha()
rec.escrever('<th>Numero</th>')
rec.novaLinha()
rec.escrever('<th>Complemento</th>')
rec.novaLinha()
rec.escrever('<th>CEP</th>')
rec.novaLinha()
rec.escrever('<th>Bairro</th>')
rec.novaLinha()
rec.escrever('<th>Secao</th>')
rec.novaLinha()
rec.escrever('<th>Distrito</th>')
rec.novaLinha()
rec.escrever('<th>Inscricao Imobiliaria</th>')
rec.novaLinha()
rec.escrever('<th>Responsavel</th>')
rec.novaLinha()
rec.escrever('<th>CPF/CNPJ do Responsavel</th>')
rec.novaLinha()
rec.escrever('<th>Corresponsavel</th>')
rec.novaLinha()
rec.escrever('<th>CPF/CNPJ do Corresponsavel</th>')
rec.novaLinha()
rec.escrever('<th>Valor M2 na Planta de Valores</th>')
rec.novaLinha()
se (possuiDivida != nulo) {
  rec.escrever('<th>Tipo Divida</th>')
  rec.novaLinha()
}
se (possuiDivida != nulo) {
  rec.escrever('<th>Tipo Divida</th>')
  rec.novaLinha()
}
percorrer(titulos){t-> 
  nome = removerAcentos("$t")
  rec.escrever('<th>'+nome+'</th>')
  rec.novaLinha() 
}
rec.escrever('</tr>')
rec.novaLinha()

mapaImovel.each{k,v ->
  chaveImovel = k
  rec.escrever('<tr>')
  rec.novaLinha()
   rec.escrever('<td>'+v.codigo+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.tipoImovel+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.situacao+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.logradouro_codigo+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.tipoRua+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+removerAcentos(v.rua)+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.numero+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.complemento+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.cep+'</td>')
  rec.novaLinha()	
  rec.escrever('<td>'+removerAcentos(v.bairro)+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.secao+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.distrito+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.inscImob+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+removerAcentos(v.responsavel)+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.responsavelDoc+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+removerAcentos(v.corresponsavel)+'</td>')
  rec.novaLinha()
  rec.escrever('<td>'+v.corresponsavelDoc+'</td>')
  rec.novaLinha()
  se(parametros.plantaValor.selecionado.valor == 'SIM'){
    rec.escrever('<td>'+v.plantaValor+'</td>')
  rec.novaLinha()
  }
  se (possuiDivida != nulo) {
    rec.escrever('<td>'+tipoDivida+'</td>')
    rec.novaLinha()
  }
  percorrer(titulos){t->
    rec.escrever('<td>'+dadosCamposAdicionais[chaveImovel,t]?:"-"+'</td>')
    rec.novaLinha()  
  }
}
rec.escrever('</tr>');
rec.novaLinha();

rec.escrever('</table>')

Resultado.arquivo(rec, 'listagem_imoveis.xls', 'imoveis');