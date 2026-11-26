/* PARÂMETROS */
almoxarifado = parametros.almoxarifado.selecionado.valor;
dataIniParam = parametros.dataIni.valor;
dataFim = parametros.dataFim.valor.formatar("yyyy-MM-dd 23:59:59")
dataIni = dataIniParam.formatar("yyyy-MM-dd")
grupos = parametros.grupos?.selecionados?.valor?:'';

grupos = ("" + grupos).expressao(~/[\[\]]/).substituirPor("");
tipoMaterial = parametros.tipoMaterial?.selecionado?.valor?:"";

idSaida = parametros.saida?.valor?:0
gravar = parametros.gravar?.selecionado?.valor?:""
token = parametros.token?.valor?:""

se(gravar == "SIM" && token == ""){
  suspender("Foi informado para enviar os itens porém não foi informado o token de conversão!")
}

/* VARIÁVEIS */
mapaRelContabil = [:]
mapaMovimento = [:]
contador = 0

//OBS:testar se é valorTotal ou valorUn * qtd

fonteMovimento = Dados.almoxarifado.v1.movimentoAlmoxarifado;
criterioMovimento = "almoxarifado.id = $almoxarifado and dataHoraMovimento <= '$dataFim'"
se(grupos!=''){
  criterioMovimento += " and material.grupo.id in ($grupos)"
}
se(tipoMaterial == ""){
  imprimir "tipoMaterial nao informado"
  camposMovimento = "material(id, codigoMaterial, descricao, classe(descricao), grupo(descricao), tipoMaterial), materialEspecificacao(id, codigoEspecificacao, descricaoCompleta), dataHoraMovimento, tipoMovimento, quantidadeMovimento, valorTotalMovimento"
  imprimir "criterioMovimento: $criterioMovimento"
  dadosMovimento = fonteMovimento.busca(criterio: criterioMovimento, campos: camposMovimento)
}senao{
  imprimir "tipoMaterial informado"
  camposMovimento = "material(codigoMaterial, descricao, classe(descricao), grupo(descricao), tipoMaterial), materialEspecificacao(codigoEspecificacao), dataHoraMovimento, tipoMovimento, quantidadeMovimento, valorTotalMovimento"
  imprimir "criterioMovimento: $criterioMovimento"
  dadosMovimento = fonteMovimento.busca(criterio: criterioMovimento, campos: camposMovimento).collect{it}.findAll{it.material.tipoMaterial == "$tipoMaterial"}
}

percorrer (dadosMovimento) { entr ->
  descricaoGrupo = Caracteres.minusculo(entr.material.grupo.descricao)
  descricaoClasse = Caracteres.minusculo(entr.material.classe.descricao)
  grupoClasse = descricaoGrupo //+' - '+descricaoClasse
  descricaoMaterial = Caracteres.minusculo(entr.material.descricao)
  idMaterial = entr.material.id
  codigoMaterial = entr.material.codigoMaterial
  idEspec = entr.materialEspecificacao.id
  codigoEspec = entr.materialEspecificacao.codigoEspecificacao
  descricaoEspec = entr.materialEspecificacao.descricaoCompleta
  tipoMaterial = entr.material.tipoMaterial
  antFisico = 0
  antValor = 0
  entradaFisico = 0
  entradaValor = 0
  saidaFisico = 0
  saidaValor = 0
  
  //Preencher variaveis
  se(entr.dataHoraMovimento<=dataIniParam){
    se(entr.tipoMovimento=='ENTRADA'){
      antFisico = entr.quantidadeMovimento
      antValor = entr.valorTotalMovimento
    }senao{
      antFisico = entr.quantidadeMovimento * -1
      antValor = entr.valorTotalMovimento * -1
    }
  }senao{
    se(entr.tipoMovimento=='ENTRADA'){
      entradaFisico = entr.quantidadeMovimento
      entradaValor =  entr.valorTotalMovimento
    }senao{
      saidaFisico = entr.quantidadeMovimento
      saidaValor = entr.valorTotalMovimento
    }
  }
  
  //Verificação das descrições
  //GENEROS ALIMENTÍCIOS
  se(descricaoClasse.expressao(~/aliment+/).encontrouPadrao()){
    chave = [codigoContabil: '1.1.5.6.1.02', descricaoContabil: 'GENEROS ALIMENTÍCIOS', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
  } senao{
    //MATERIAIS DE CONSTRUÇÃO
    se(descricaoClasse.expressao(~/constru+/).encontrouPadrao()){
      chave = [codigoContabil: '1.1.5.6.1.03', descricaoContabil: 'MATERIAIS DE CONSTRUÇÃO', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
    } senao{
      //AUTOPEÇAS
      se(descricaoClasse.expressao(~/auto+/).encontrouPadrao() || descricaoClasse.expressao(~/veiculo+/).encontrouPadrao()){
        se(descricaoClasse.expressao(~/combu+/).encontrouPadrao()){
          chave = [codigoContabil: '1.1.5.6.1.01', descricaoContabil: 'MATERIAL DE CONSUMO', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
        }senao{
          chave = [codigoContabil: '1.1.5.6.1.04', descricaoContabil: 'AUTOPEÇAS', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
        }
      }senao{
        //MEDICAMENTOS E MATERIAIS HOSPITALARES
        se(descricaoClasse.expressao(~/hospital+/).encontrouPadrao()||descricaoClasse.expressao(~/laboratori+/).encontrouPadrao()||descricaoClasse.expressao(~/odonto+/).encontrouPadrao()||descricaoClasse.expressao(~/farma+/).encontrouPadrao()){
          chave = [codigoContabil: '1.1.5.6.1.05', descricaoContabil: 'MEDICAMENTOS E MATERIAIS HOSPITALARES', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
        }senao{
          //MATERIAIS GRÁFICOS
          se(descricaoClasse.expressao(~/gr(a|á)fic+/).encontrouPadrao()){
            chave = [codigoContabil: '1.1.5.6.1.06', descricaoContabil: 'MATERIAIS GRÁFICOS', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
          }senao{
            //MATERIAL DE EXPEDIENTE
            se(descricaoClasse.expressao(~/expedient+/).encontrouPadrao()){
              chave = [codigoContabil: '1.1.5.6.1.07', descricaoContabil: 'MATERIAL DE EXPEDIENTE', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
            }senao{
              //MATERIAIS A CLASSIFICAR
              se(descricaoClasse.expressao(~/classifi+/).encontrouPadrao()){
                chave = [codigoContabil: '1.1.5.6.1.08', descricaoContabil: 'MATERIAIS A CLASSIFICAR', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
              }senao{
                //ESTOQUE SOBRESSALENTES A ALIENAR
                se(descricaoClasse.expressao(~/aliena+/).encontrouPadrao()){
                  chave = [codigoContabil: '1.1.5.6.1.09', descricaoContabil: 'ESTOQUE SOBRESSALENTES A ALIENAR', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
                }senao{
                  //OUTROS - ALMOXARIFADO
                  se(descricaoClasse.expressao(~/outro+/).encontrouPadrao()){
                    chave = [codigoContabil: '1.1.5.6.1.99', descricaoContabil: 'OUTROS - ALMOXARIFADO', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
                  }senao{
                    //OUTROS ESTOQUES - CONSOLIDAÇÃO
                    se(descricaoClasse.expressao(~/maquina+/).encontrouPadrao() || 
                       descricaoClasse.expressao(~/moveis+/).encontrouPadrao() || 
                       descricaoClasse.expressao(~/ve(i|í)cul+/).encontrouPadrao() ||
                       descricaoClasse.expressao(~/aparelho+/).encontrouPadrao()){
                      chave = [codigoContabil: '1.1.5.8.1.00', descricaoContabil: 'OUTROS ESTOQUES - CONSOLIDAÇÃO', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
                    }senao{
                      //MATERIAL DE CONSUMO
                      chave = [codigoContabil: '1.1.5.6.1.01', descricaoContabil: 'MATERIAL DE CONSUMO', descricaoClasse: descricaoClasse, codigoMaterial: codigoMaterial]
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
  //inclusão no mapa das variaveis
  se(mapaMovimento[chave]){
    mapaMovimento[chave].antFisico += antFisico
    mapaMovimento[chave].antValor += antValor
    
    mapaMovimento[chave].entradaFisico += entradaFisico
    mapaMovimento[chave].entradaValor += entradaValor
    
    mapaMovimento[chave].saidaFisico += saidaFisico
    mapaMovimento[chave].saidaValor += saidaValor
  }senao{
    mapaMovimento[chave] = [
      idMaterial: idMaterial,
      descricaoMaterial: descricaoMaterial,
      descricaoEspec: descricaoEspec,
      tipoMaterial: tipoMaterial,
      idEspec: idEspec,
      codigoEspec: codigoEspec,
      antFisico: antFisico,
      antValor: antValor,
      
      entradaFisico: entradaFisico,
      entradaValor: entradaValor,
      
      saidaFisico: saidaFisico,
      saidaValor: saidaValor
    ]
  }
}
//imprimir "Preenchendo o mapa:"
mapaMovimento.each{ k,v ->
  saldoFinanceiro = v.antValor + v.entradaValor - v.saidaValor
  saidaFisico = v.antFisico + v.entradaFisico - v.saidaFisico
  trazer = divergencia == "TODOS"
  
  if(divergencia == "INCONSISTENTES"){
    if(saidaFisico == 0 && saldoFinanceiro != 0){
      trazer = true
    }
    if(saldoFinanceiro < 0){
      trazer = true
    }
  }
  
  if(trazer){
    contador += 1
    imprimir "codigoMaterial --> " + k.codigoMaterial
    imprimir "saidaFisico --> " + saidaFisico
    imprimir "saldoFinanceiro --> " + saldoFinanceiro
    conteudo = [
      saida: [
        id: idSaida
      ],
      material: [
        id: v.idMaterial
      ],
      materialEspecificacao: [
        id: v.idEspec
      ],
      quantidadeItem: 1,
      valorUnitario: saldoFinanceiro,
      valorTotal: saldoFinanceiro,
      precoMedio: 0,
      saldoFisico: 0,
      saldoFinanceiro: saldoFinanceiro
    ]
	
    if(gravar == "SIM"){
      url = "https://services.almoxarifado.betha.cloud/estoque-services/api/exercicios/2025/almoxarifados/${almoxarifado}/saidas/${idSaida}/itens"   
      //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      requisicao = Http.servico(url);
      requisicao.cabecalho('Authorization', 'Bearer ' + token);
      requisicao = requisicao.POST(conteudo , Http.JSON);
      requisicao.imprimir()
    }
    
    registro = [
      codigoContabil: k.codigoContabil,
      descricaoContabil: k.descricaoContabil,
      descricaoClasse: k.descricaoClasse,
      codigoMaterial: k.codigoMaterial,
      codigoEspec: v.codigoEspec,
      descricaoMaterial: v.descricaoMaterial,
      descricaoEspec: v.descricaoEspec,
      tipoMaterial: v.tipoMaterial,
      antFisico: v.antFisico,
      antValor: v.antValor,
      entradaFisico: v.entradaFisico,
      entradaValor: v.entradaValor,
      saidaFisico: v.saidaFisico,
      saidaValor: v.saidaValor
    ]
    imprimir registro
  }
}
imprimir contador
retornar fonte;