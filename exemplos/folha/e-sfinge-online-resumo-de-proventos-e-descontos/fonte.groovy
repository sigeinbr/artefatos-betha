// -------------- COMPONENTES -------------------
utilitario = importar('utilitario_parametro')
UtilParam = importar("utilitario_parametro")

// --------------ESQUEMA------------------------

esquema = [ 
  tipoFuncionario: Esquema.caracter,
  tipoProcessamento: Esquema.caracter,
  subTipoProcessamento: Esquema.caracter,
  totalProvento: Esquema.numero,
  totalDesconto: Esquema.numero,
  competencia: Esquema.caracter,
  tipoFolha: Esquema.caracter,
  listaEventosP: Esquema.lista(Esquema.objeto([
    codigoEvento: Esquema.inteiro,
    descricaoEvento: Esquema.caracter,
    valorCalculado: Esquema.numero,
    tipoEvento: Esquema.caracter,
    natureza: Esquema.caracter
  ])),
  listaEventosD: Esquema.lista(Esquema.objeto([
    codigoEvento: Esquema.inteiro,
    descricaoEvento: Esquema.caracter,
    valorCalculado: Esquema.numero,
    tipoEvento: Esquema.caracter,
    natureza: Esquema.caracter
  ])),
  listaEventosIMais: Esquema.lista(Esquema.objeto([
    codigoEvento: Esquema.inteiro,
    descricaoEvento: Esquema.caracter,
    valorCalculado: Esquema.numero,
    tipoEvento: Esquema.caracter,
    natureza: Esquema.caracter
  ])),
  listaEventosIMenos: Esquema.lista(Esquema.objeto([
    codigoEvento: Esquema.inteiro,
    descricaoEvento: Esquema.caracter,
    valorCalculado: Esquema.numero,
    tipoEvento: Esquema.caracter,
    natureza: Esquema.caracter
  ]))
]
registros = [:]
listaValidos = []
tipoFolha = 0 
totalProvento = 0.00
totalProvento1 = 0.00
totalProvento2 = 0.00
totalProvento3 = 0.00
totalProvento4 = 0.00
totalProvento5 = 0.00
totalProvento11 = 0.00
totalProvento12 = 0.00
totalProvento14 = 0.00
totalProvento21 = 0.00
totalProvento22 = 0.00
totalProvento24 = 0.00
totalDesconto = 0.00
totalDesconto1 = 0.00   
totalDesconto2 = 0.00   
totalDesconto3 = 0.00   
totalDesconto4 = 0.00   
totalDesconto5 = 0.00   
totalDesconto11 = 0.00   
totalDesconto12 = 0.00   
totalDesconto14 = 0.00   
totalDesconto21 = 0.00   
totalDesconto22 = 0.00   
totalDesconto24 = 0.00   
tipoFuncionario = ""
tipoProcessamento = ""
subTipoProcessamento = ""


listaEventosP = []
listaEventosD = []
listaEventosIMais = []
listaEventosIMenos = []
listaEventos1P = [:]
listaEventos1D = [:]
listaEventos1IMais = [:]
listaEventos1IMenos = [:]
listaEventos2P = [:]
listaEventos2D = [:]
listaEventos2IMais = [:]
listaEventos2IMenos = [:]
listaEventos3P = [:]
listaEventos3D = [:]
listaEventos3IMais = [:]
listaEventos3IMenos = [:]
listaEventos4P = [:]
listaEventos4D = [:]
listaEventos4IMais = [:]
listaEventos4IMenos = [:]
listaEventos5P = [:]
listaEventos5D = [:]
listaEventos5IMais = [:]
listaEventos5IMenos = [:]
listaEventos11P = [:]
listaEventos11D = [:]
listaEventos11IMais = [:]
listaEventos11IMenos = [:]
listaEventos12P = [:]
listaEventos12D = [:]
listaEventos12IMais = [:]
listaEventos12IMenos = [:]
listaEventos14P = [:]
listaEventos14D = [:]
listaEventos14IMais = [:]
listaEventos14IMenos = [:]
listaEventos21P = [:]
listaEventos21D = [:]
listaEventos21IMais = [:]
listaEventos21IMenos = [:]
listaEventos22P = [:]
listaEventos22D = [:]
listaEventos22IMais = [:]
listaEventos22IMenos = [:]
listaEventos24P = [:]
listaEventos24D = [:]
listaEventos24IMais = [:]
listaEventos24IMenos = [:]
mapConf = [:]

fonte = Dados.dinamico.v2.novo(esquema);

// --------------FONTES DINAMICAS------------

fonteRemuneracoes = Dados.folha.v2.remuneracoes;
fonteMatriculas = Dados.folha.v2.matriculas;
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;

//--------------PARAMETROS--------------------

p_competencia = parametros.p_competencia.valor
p_competencia_param = UtilParam.retornaInicioFimMes(p_competencia).inicio
p_DetalharEventos = parametros.p_DetalharEventos.selecionado.valor

// ----------- CRITERIO BUSCA ---------------

criterioMatricula = "competencia  = '${p_competencia}' and matricula.tipo != 'AUTONOMO'"

// ------------- PERCORRER -----------------------

dadosConfiguracaoEvento = fonteConfiguracaoEvento.buscaHistorico(criterio: "",campos: "codigo, inicioVigencia, camposAdicionais(padrao(codigo_tce,gerar_para_tce,natureza_do_componente), betha_esfinge_padrao(gerar_para_tce, codigo_tce, natureza_do_componente))")

dadosConfiguracaoEvento.each{ itemConfiguracaoEvento ->  
  chave = itemConfiguracaoEvento.id  
  if((itemConfiguracaoEvento.camposAdicionais.betha_esfinge_padrao.gerar_para_tce.valor != 'N' || itemConfiguracaoEvento.camposAdicionais.padrao.gerar_para_tce != 'N') && ((itemConfiguracaoEvento.camposAdicionais.betha_esfinge_padrao.codigo_tce && itemConfiguracaoEvento.camposAdicionais.betha_esfinge_padrao.codigo_tce != 'null') || (itemConfiguracaoEvento.camposAdicionais.padrao.codigo_tce && itemConfiguracaoEvento.camposAdicionais.padrao.codigo_tce != 'null'))){
    mapConf[chave] = [
      codigo_tce_esfinge: itemConfiguracaoEvento.camposAdicionais.betha_esfinge_padrao.codigo_tce,
      codigo_tce_padrao: itemConfiguracaoEvento.camposAdicionais.padrao.codigo_tce,
      natureza_componente: itemConfiguracaoEvento?.camposAdicionais?.padrao?.natureza_do_componente 
      ?: itemConfiguracaoEvento?.camposAdicionais?.betha_esfinge_padrao?.natureza_do_componente 
      ?: [valor:0, descricao: "Não informado"]
    ]    
  }  
}

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: criterioMatricula, campos: "codigoMatricula(numero, contrato), matricula(conselheiroTutelar(cargo(descricao)), tipo), totalBruto, totalDesconto, tipoProcessamento, subTipoProcessamento, eventos(id, descricaoEvento, valorCalculado, codigoEvento, replicado, valorCalculado, tipo, configuracaoEventoId)") 

dados = []
dadosRemuneracoes.each { valores ->  
  valores.eventos.each{ evento ->    
    evento.configuracaoEventoId.each{ itemConfEven ->    
      if(mapConf[itemConfEven]){
        tipoFuncionario = valores.matricula.tipo
        tipoProcessamento = valores.tipoProcessamento
        subTipoProcessamento = valores.subTipoProcessamento
        
        
        
        if((valores.matricula.tipo == 'FUNCIONARIO' || valores.matricula.tipo == 'ESTAGIARIO') && valores.tipoProcessamento == 'MENSAL' && valores.subTipoProcessamento != 'COMPLEMENTAR'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos1P[chaveListaEventos]){              	
                  listaEventos1P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos1P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos1D[chaveListaEventos]){              	
                  listaEventos1D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos1D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos1IMais[chaveListaEventos]){              	
                  listaEventos1IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos1IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos1IMenos[chaveListaEventos]){              	
                  listaEventos1IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos1IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              }                     
            }    
            tipoFolha = 1
            tipoFuncionario = 'FUNCION./ESTAG.'
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento1 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto1 += evento.valorCalculado
            }
          }
          
        }
        if((valores.matricula.tipo == 'FUNCIONARIO' || valores.matricula.tipo == 'ESTAGIARIO') && valores.tipoProcessamento == 'DECIMO_TERCEIRO_SALARIO'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos2P[chaveListaEventos]){              	
                  listaEventos2P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos2P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos2D[chaveListaEventos]){              	
                  listaEventos2D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos2D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos2IMais[chaveListaEventos]){              	
                  listaEventos2IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos2IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos2IMenos[chaveListaEventos]){              	
                  listaEventos2IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos2IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }  
            tipoFolha = 2
            tipoFuncionario = 'FUNCION./ESTAG.'
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento2 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto2 += evento.valorCalculado
            }
          }      
        }
        if((valores.matricula.tipo == 'FUNCIONARIO' || valores.matricula.tipo == 'ESTAGIARIO') && valores.tipoProcessamento == 'FERIAS'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos3P[chaveListaEventos]){              	
                  listaEventos3P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos3P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos3D[chaveListaEventos]){              	
                  listaEventos3D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos3D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos3IMais[chaveListaEventos]){              	
                  listaEventos3IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos3IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos3IMenos[chaveListaEventos]){              	
                  listaEventos3IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos3IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }
            tipoFolha = 3
            tipoFuncionario = 'FUNCION./ESTAG.'
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento3 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto3 += evento.valorCalculado
            }
          }      
        }
        if((valores.matricula.tipo == 'FUNCIONARIO' || valores.matricula.tipo == 'ESTAGIARIO') && valores.tipoProcessamento == 'MENSAL' && valores.subTipoProcessamento == 'COMPLEMENTAR'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos4P[chaveListaEventos]){              	
                  listaEventos4P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos4P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos4D[chaveListaEventos]){              	
                  listaEventos4D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos4D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos4IMais[chaveListaEventos]){              	
                  listaEventos4IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos4IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos4IMenos[chaveListaEventos]){              	
                  listaEventos4IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos4IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            } 
            tipoFolha = 4
            tipoFuncionario = 'FUNCION./ESTAG.'
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento4 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto4 += evento.valorCalculado
            }
          }
          
        }
        if((valores.matricula.tipo == 'FUNCIONARIO' || valores.matricula.tipo == 'ESTAGIARIO') && valores.tipoProcessamento == 'RESCISAO'){
          
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos5P[chaveListaEventos]){              	
                  listaEventos5P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos5P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos5D[chaveListaEventos]){              	
                  listaEventos5D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos5D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos5IMais[chaveListaEventos]){              	
                  listaEventos5IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos5IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos5IMenos[chaveListaEventos]){              	
                  listaEventos5IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos5IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }  
            tipoFolha = 5
            tipoFuncionario = 'FUNCION./ESTAG.'
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento5 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto5 += evento.valorCalculado
            }
          }      
        }
        if(valores.matricula.tipo == 'APOSENTADO' && (valores.tipoProcessamento == 'MENSAL' || valores.tipoProcessamento == 'RESCISAO') && valores.subTipoProcessamento != 'COMPLEMENTAR'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos11P[chaveListaEventos]){              	
                  listaEventos11P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos11P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos11D[chaveListaEventos]){              	
                  listaEventos11D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos11D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos11IMais[chaveListaEventos]){              	
                  listaEventos11IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos11IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos11IMenos[chaveListaEventos]){              	
                  listaEventos11IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos11IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            } 
            tipoFolha = 11
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento11 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto11 += evento.valorCalculado
            }
          }      
        }
        if(valores.matricula.tipo == 'APOSENTADO' && valores.tipoProcessamento == 'DECIMO_TERCEIRO_SALARIO'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos12P[chaveListaEventos]){              	
                  listaEventos12P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos12P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos12D[chaveListaEventos]){              	
                  listaEventos12D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos12D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos12IMais[chaveListaEventos]){              	
                  listaEventos12IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos12IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos12IMenos[chaveListaEventos]){              	
                  listaEventos12IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos12IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
                    natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }                
            tipoFolha = 12
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento12 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto12 += evento.valorCalculado
            }
          }      
        }
        if(valores.matricula.tipo == 'APOSENTADO' && valores.tipoProcessamento == 'MENSAL' && valores.subTipoProcessamento == 'COMPLEMENTAR'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos14P[chaveListaEventos]){              	
                  listaEventos14P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos14P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos14D[chaveListaEventos]){              	
                  listaEventos14D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos14D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos14IMais[chaveListaEventos]){              	
                  listaEventos14IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos14IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos14IMenos[chaveListaEventos]){              	
                  listaEventos14IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos14IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }
            tipoFolha = 14
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento14 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto14 += evento.valorCalculado
            }
          }      
        }
        if(valores.matricula.tipo == 'PENSIONISTA' && (valores.tipoProcessamento == 'MENSAL' || valores.tipoProcessamento == 'RESCISAO') && valores.subTipoProcessamento != 'COMPLEMENTAR'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos21P[chaveListaEventos]){              	
                  listaEventos21P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos21P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos21D[chaveListaEventos]){              	
                  listaEventos21D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos21D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos21IMais[chaveListaEventos]){              	
                  listaEventos21IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos21IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos21IMenos[chaveListaEventos]){              	
                  listaEventos21IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos21IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }                
            tipoFolha = 21
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento21 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto21 += evento.valorCalculado
            }
          }      
        }
        if(valores.matricula.tipo == 'PENSIONISTA' && valores.tipoProcessamento == 'DECIMO_TERCEIRO_SALARIO'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              chaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos22P[chaveListaEventos]){              	
                  listaEventos22P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos22P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos22D[chaveListaEventos]){              	
                  listaEventos22D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos22D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos22IMais[chaveListaEventos]){              	
                  listaEventos22IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos22IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos22IMenos[chaveListaEventos]){              	
                  listaEventos22IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos22IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }                
            tipoFolha = 22
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento22 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto22 += evento.valorCalculado
            }
          }      
        }
        if(valores.matricula.tipo == 'PENSIONISTA' && valores.tipoProcessamento == 'MENSAL' && valores.subTipoProcessamento == 'COMPLEMENTAR'){
          if (evento.replicado == false) {        
            if(p_DetalharEventos == 'S'){
              lchaveListaEventos = [
                codigoEvento: evento.codigoEvento,
                descricaoEvento: evento.descricaoEvento
              ]
              if(evento.tipo == "VENCIMENTO"){
                if(listaEventos24P[chaveListaEventos]){              	
                  listaEventos24P[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos24P[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "DESCONTO"){
                if(listaEventos24D[chaveListaEventos]){              	
                  listaEventos24D[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos24D[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MAIS"){
                if(listaEventos24IMais[chaveListaEventos]){              	
                  listaEventos24IMais[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos24IMais[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } else if(evento.tipo == "INFORMATIVO_MENOS"){
                if(listaEventos24IMenos[chaveListaEventos]){              	
                  listaEventos24IMenos[chaveListaEventos].valorCalculado += evento.valorCalculado                
                } else {
                  listaEventos24IMenos[chaveListaEventos] = [
                    codigoEvento: evento.codigoEvento,
                    descricaoEvento: evento.descricaoEvento,
                    valorCalculado: evento.valorCalculado,
                    tipoEvento: evento.tipo,
					natureza: mapConf[itemConfEven].natureza_componente.descricao.toString()
                  ]              
                }              
              } 
            }
            tipoFolha = 24
            if (evento.tipo == 'VENCIMENTO' || evento.tipo == 'INFORMATIVO_MAIS') {
              totalProvento24 += evento.valorCalculado
            } else if (evento.tipo == 'DESCONTO' || evento.tipo == 'INFORMATIVO_MENOS') {
              totalDesconto24 += evento.valorCalculado
            }
          }      
        }
      }           
      
      if(tipoFolha == 1){            
        totalProvento = totalProvento1
        totalDesconto = totalDesconto1  
        listaEventosP = listaEventos1P.values()
        listaEventosD = listaEventos1D.values()
        listaEventosIMais = listaEventos1IMais.values()
        listaEventosIMenos = listaEventos1IMenos.values()
      } 
      if(tipoFolha == 2){
        totalProvento = totalProvento2
        totalDesconto = totalDesconto2
        listaEventosP = listaEventos2P.values()
        listaEventosD = listaEventos2D.values()
        listaEventosIMais = listaEventos2IMais.values()
        listaEventosIMenos = listaEventos2IMenos.values()
      }
      if(tipoFolha == 3){
        totalProvento = totalProvento3
        totalDesconto = totalDesconto3
        listaEventosP = listaEventos3P.values()
        listaEventosD = listaEventos3D.values()
        listaEventosIMais = listaEventos3IMais.values()
        listaEventosIMenos = listaEventos3IMenos.values()
      }
      if(tipoFolha == 4){
        totalProvento = totalProvento4
        totalDesconto = totalDesconto4
        listaEventosP = listaEventos4P.values()
        listaEventosD = listaEventos4D.values()
        listaEventosIMais = listaEventos4IMais.values()
        listaEventosIMenos = listaEventos4IMenos.values()
      }
      if(tipoFolha == 5){    
        totalProvento = totalProvento5
        totalDesconto = totalDesconto5
        listaEventosP = listaEventos5P.values()
        listaEventosD = listaEventos5D.values()
        listaEventosIMais = listaEventos5IMais.values()
        listaEventosIMenos = listaEventos5IMenos.values()
      }
      if(tipoFolha == 11){
        totalProvento = totalProvento11
        totalDesconto = totalDesconto11
        listaEventosP = listaEventos11P.values()
        listaEventosD = listaEventos11D.values()
        listaEventosIMais = listaEventos11IMais.values()
        listaEventosIMenos = listaEventos11IMenos.values()
      }
      if(tipoFolha == 12){
        totalProvento = totalProvento12
        totalDesconto = totalDesconto12
        listaEventosP = listaEventos12P.values()
        listaEventosD = listaEventos12D.values()
        listaEventosIMais = listaEventos12IMais.values()
        listaEventosIMenos = listaEventos12IMenos.values()
      }
      if(tipoFolha == 14){
        totalProvento = totalProvento14
        totalDesconto = totalDesconto14
        listaEventosP = listaEventos14P.values()
        listaEventosD = listaEventos14D.values()
        listaEventosIMais = listaEventos14IMais.values()
        listaEventosIMenos = listaEventos14IMenos.values()
      }
      if(tipoFolha == 21){
        totalProvento = totalProvento21
        totalDesconto = totalDesconto21
        listaEventosP = listaEventos21P.values()
        listaEventosD = listaEventos21D.values()
        listaEventosIMais = listaEventos21IMais.values()
        listaEventosIMenos = listaEventos21IMenos.values()
      }
      if(tipoFolha == 22){
        totalProvento = totalProvento22
        totalDesconto = totalDesconto22
        listaEventosP = listaEventos22P.values()
        listaEventosD = listaEventos22D.values()
        listaEventosIMais = listaEventos22IMais.values()
        listaEventosIMenos = listaEventos22IMenos.values()
      }
      if(tipoFolha == 24){
        totalProvento = totalProvento24
        totalDesconto = totalDesconto24
        listaEventosP = listaEventos24P.values()
        listaEventosD = listaEventos24D.values()
        listaEventosIMais = listaEventos24IMais.values()
        listaEventosIMenos = listaEventos24IMenos.values()
      }
      
      p_competencia = p_competencia.toString()
      
      chave = tipoFolha    
      
      if(tipoFolha != 0){
        if(registros[chave]){
          registros[chave] << [
            tipoFolha: tipoFolha,    
            tipoFuncionario: tipoFuncionario,
            tipoProcessamento: tipoProcessamento,
            subTipoProcessamento: subTipoProcessamento,
            totalProvento: totalProvento,
            totalDesconto: totalDesconto,     
            competencia: p_competencia[5..6] + "/" + p_competencia[0..3],
            listaEventosP: listaEventosP,
            listaEventosD: listaEventosD,
            listaEventosIMais: listaEventosIMais,
            listaEventosIMenos: listaEventosIMenos
          ]
        } else {
          registros[chave] = [
            tipoFolha: tipoFolha, 
            tipoFuncionario: tipoFuncionario,
            tipoProcessamento: tipoProcessamento,
            subTipoProcessamento: subTipoProcessamento,
            totalProvento: totalProvento,
            totalDesconto: totalDesconto,     
            competencia: p_competencia[5..6] + "/" + p_competencia[0..3],
            listaEventosP: listaEventosP,
            listaEventosD: listaEventosD,
            listaEventosIMais: listaEventosIMais,
            listaEventosIMenos: listaEventosIMenos
          ]
        } 
      } 
    }
  }     
}      

registros.each{chave, valor ->
  
  fonte.inserirLinha(valor)
}

return fonte