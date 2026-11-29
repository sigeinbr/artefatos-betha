try{
  def estrutura = { tipo -> 
    return [
      conteudo: [
        "id": "",
        "dscDominio": "",
        "codigoFormatado": "",
        "vigencia": "",
        "ideContri": [
          "tpInsc": 0,
          "nrInsc": ""
        ],
        "infoProcesso": [
          (tipo): [
            "ideProcesso": [
              "tpProc": 0,
              "nrProc": "",
              "iniValid": "",
              "fimValid": null,
              "indAutoria": 0,
              "infoSusp": [], 
            ]
          ]
        ]    
      ]
    ]
  }
  
  
  def infoSusp = {
    return   [
      "indSusp": "00",
      "dtDecisao": "1990-01-01",
      "indDeposito": null,
      "codSusp": null
    ]            
  }
  
  def processo = parametros.numeroProcesso.valor
  def tipo = parametros.tipo.selecionado.valor
  def layouts = []
  parametros.put('layout', [selecionado: [valor: "PROCESSO_ADMINISTRATIVO_JURIDICO"]])
  def arq = Arquivo.novo('meu_pagamento.txt','txt')
  arq.escrever("{}")
  parametros.put('identificadores',[valor: arq ])
  def layout = parametros.layout.selecionado.valor
  //imprimir parametros.identificador.valor
  //imprimir layout
  def cfgCarga = importar("ctb.efd.reinf.config.emergencial")
  def vigencia = Datas.data(parametros.dataVigenciaInicial.valor.year, parametros.dataVigenciaInicial.valor.month.value, 1).format("yyyy-MM-dd").concat('T00:00:00.000Z')
  def configuracao = importar "ctb.efd.reinf.configuracao"
  configuracao.integracao(parametros)
  imprimir parametros
  imprimir parametros.dataVigenciaInicial.valor
  
  def env = estrutura(tipo)
  
  env.put('id',"${processo}")
  env.put("dscDominio", "Processo Administrativo ${processo}")
  env.put("codigoFormatado", "${processo}")
  env.put("vigencia", vigencia)
  env.conteudo.put('id',"${processo}")
  env.conteudo.put("dscDominio", "Processo Administrativo ${processo}")
  env.conteudo.put("codigoFormatado", "${processo}")
  env.conteudo.put("vigencia", vigencia)
  env.conteudo.ideContri.put("tpInsc",1)
  env.conteudo.ideContri.put("nrInsc",parametros.dadosEntidadeEFD.cnpjEntidade)
  
  env.conteudo.infoProcesso[tipo].ideProcesso.put("tpProc",1) // vamos precisar disso no futuro, quem sabe
  env.conteudo.infoProcesso[tipo].ideProcesso.put("nrProc", "${processo}")
  env.conteudo.infoProcesso[tipo].ideProcesso.put("iniValid", "${parametros.dataVigenciaInicial.valor}" )
  if(parametros?.dataVigenciaFinal?.valor?:null){
    env.conteudo.infoProcesso[tipo].ideProcesso.put("fimValid", "${parametros.dataVigenciaFinal.valor}")  
  }
  env.conteudo.infoProcesso[tipo].ideProcesso.remove("indAutoria")
  def nInfoSusp = infoSusp()
  env.conteudo.infoProcesso[tipo].ideProcesso.infoSusp.add(nInfoSusp)
  
  cfgCarga.envio([env],[],layout,parametros.dadosEntidadeEFD.chave)
  imprimir JSON.escrever([env])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "REINF", isMsgApp: true);
  suspender("${msgError.toString()}");
}