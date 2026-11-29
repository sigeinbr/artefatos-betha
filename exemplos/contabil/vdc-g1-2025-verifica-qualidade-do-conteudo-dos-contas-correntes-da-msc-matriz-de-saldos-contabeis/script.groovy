try{
  
  // novo
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  siconfi = importar "vdc.siconfi.stn_2025"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"

  def lDocumentosDespesaLoa = [
    "DESPESA_LOA",
    "BLOQUEIO",
    "DESBLOQUEIO",
    "CREDITO_ORCAMENTARIO",
    "ANULACAO_DOTACAO_ORCAMENTARIA",
    "ALTERACAO_ORCAMENTARIA_RECEITA",
    "RESERVA_DESPESA",
    "LIBERACAO_DESPESA",
  ]

  def params = script.resolver(parametros)
  
  def ent = 	Dados.contabilidade.v1.entidades.busca(campos: "uf",criterio: "id = ${contextoExecucao.idEntidade}",primeiro: true)
  
  def inconsistencias = []
  
  //* CON-114862: Alterada a validação para voltar a considerar apsnas os elementos iniciais, devido a MSC estar aceitando tais movimentos
  // def NDsValidas = ["31300000","31700000","31800000","31900000","31910000","31950000","31960000","31990000","32900000","32950000","32960000","32990000","33200000","33220000","33300000","33310000","33320000","33350000",
  //                   "33360000","33400000","33410000","33420000","33450000","33460000","33500000","33600000","33670000","33700000","33720000","33750000","33760000","33800000","33900000","33910000","33920000","33930000",
  //                   "33940000","33950000","33960000","33990000","44200000","44220000","44300000","44310000","44320000","44350000","44360000","44400000","44410000","44420000","44450000","44460000","44500000","44670000",
  //                   "44700000","44720000","44750000","44760000","44800000","44900000","44910000","44920000","44930000","44940000","44950000","44960000","44990000","45300000","45310000","45320000","45400000","45420000",
  //                   "45500000","45670000","45700000","45900000","45910000","45950000","45960000","45990000","46900000","46950000","46960000","46990000"]
  
  def NDsValidas = ["3130","3170","3180","3190","3191","3195","3196","3199","3290","3295","3296","3299","3320","3322","3330","3331","3332","3335","3336","3340","3341","3342","3345","3346","3350","3360","3367","3370",
                    "3372","3375","3376","3380","3390","3391","3392","3393","3394","3395","3396","3399","4420","4422","4430","4431","4432","4435","4436","4440","4441","4442","4445","4446","4450","4467","4470","4472",
                    "4475","4476","4480","4490","4491","4492","4493","4494","4495","4496","4499","4530","4531","4532","4540","4542","4550","4567","4570","4590","4591","4595","4596","4599","4690","4695","4696","4699"]
  
  def NDsValidas8D = ["31304100","31309900","31704100","31709900","31800400","31809900","31900100","31900300","31900400","31900700","31900800","31901100","31901200","31901300","31901600","31901700","31906700","31908600",
                      "31909100","31909200","31909400","31909600","31909900","31910400","31910800","31911300","31918600","31919100","31919200","31919400","31919600","31919900","31950400","31950700","31951100","31951300",
                      "31951600","31956700","31959100","31959200","31959400","31959600","31959900","31960400","31960700","31961100","31961300","31961600","31966700","31969100","31969200","31969400","31969600","31969900",
                      "32902100","32902200","32902300","32902400","32902500","32902600","32909100","32909200","32909300","32909900","32952100","32952200","32959200","32959900","32962100","32962200","32969200","32969900",
                      "33204100","33209900","33221400","33223000","33223500","33223600","33223900","33229900","33304100","33308100","33309200","33309300","33309900","33314100","33319200","33319900","33321400","33321800",
                      "33322000","33323000","33323200","33323300","33323500","33323600","33323900","33324700","33329200","33329300","33329900","33354100","33359200","33359900","33364100","33369200","33369900","33404100",
                      "33408100","33409100","33409200","33409300","33409900","33414100","33419200","33419900","33421400","33421800","33423000","33423200","33423300","33423500","33423600","33423900","33424700","33429200",
                      "33429300","33429900","33454100","33459100","33459200","33459900","33464100","33469100","33469200","33469900","33501400","33501800","33502000","33503000","33503100","33503300","33503500","33503600",
                      "33503900","33504100","33504300","33504700","33508100","33508500","33509200","33509900","33604500","33609200","33609900","33674500","33678200","33678300","33704100","33709900","33723900","33729900",
                      "33754100","33759900","33764100","33769900","33800400","33801400","33803000","33803300","33803400","33803500","33803600","33803700","33803900","33804100","33809200","33809900","33900400","33900600",
                      "33900800","33901000","33901400","33901500","33901800","33901900","33902000","33902700","33902800","33902900","33903000","33903100","33903200","33903300","33903400","33903500","33903600","33903700",
                      "33903800","33903900","33904000","33904100","33904500","33904600","33904700","33904800","33904900","33905300","33905400","33905500","33905600","33905700","33905800","33905900","33906200","33906700",
                      "33908100","33908600","33909100","33909200","33909300","33909500","33909600","33909800","33909900","33910400","33910800","33912800","33912900","33913000","33913100","33913200","33913400","33913500",
                      "33913900","33914000","33914700","33916200","33918600","33919100","33919200","33919300","33919600","33919700","33919800","33919900","33921400","33921800","33922000","33923000","33923200","33923300",
                      "33923500","33923600","33923900","33924000","33929200","33929900","33933000","33933200","33933900","33939200","33939900","33943000","33943200","33943900","33949200","33949900","33950400","33950800",
                      "33951400","33951800","33952000","33953000","33953100","33953200","33953300","33953400","33953500","33953600","33953700","33953800","33953900","33954100","33954500","33954600","33954700","33954800",
                      "33954900","33956700","33959100","33959200","33959300","33959600","33959900","33960400","33960800","33961400","33961800","33962000","33963000","33963100","33963200","33963300","33963400","33963500",
                      "33963600","33963700","33963800","33963900","33964100","33964500","33964600","33964700","33964800","33964900","33966700","33969100","33969200","33969300","33969600","33969900","44204100","44204200",
                      "44209900","44225100","44225200","44229200","44229300","44229900","44304100","44304200","44309900","44314100","44314200","44319200","44319900","44322000","44325100","44325200","44329200","44329300",
                      "44329900","44354100","44354200","44359200","44359900","44364100","44364200","44369200","44369900","44404100","44404200","44409200","44409900","44414100","44414200","44419200","44419900","44421400",
                      "44425100","44425200","44429200","44429900","44454100","44454200","44459200","44459900","44464100","44464200","44469200","44469900","44501400","44503000","44503600","44503900","44504100","44504200",
                      "44504700","44505100","44505200","44509900","44678200","44678300","44704100","44704200","44709900","44725100","44729900","44754100","44754200","44759900","44764100","44764200","44769900","44804100",
                      "44804200","44805100","44805200","44809900","44900400","44901400","44901500","44901700","44901800","44902000","44903000","44903300","44903500","44903600","44903700","44903900","44904000","44904700",
                      "44905100","44905200","44906100","44909100","44909200","44909300","44909500","44909900","44913900","44914000","44914700","44915100","44915200","44919100","44919900","44922000","44925100","44925200",
                      "44929900","44935100","44935200","44939900","44945100","44945200","44949900","44955100","44955200","44956100","44959100","44959200","44959300","44959900","44965100","44965200","44966100","44969100",
                      "44969200","44969300","44969900","45304100","45304200","45309900","45314100","45314200","45319900","45326100","45326400","45326500","45326600","45329900","45404100","45404200","45409900","45426400",
                      "45426600","45429900","45504200","45506600","45509900","45678200","45678300","45704100","45704200","45709900","45902700","45906100","45906200","45906300","45906400","45906500","45906600","45906700",
                      "45908400","45909100","45909200","45909300","45909900","45914700","45916100","45916200","45916500","45916600","45918400","45919100","45919200","45919900","45956100","45956700","45959100","45959200",
                      "45959300","45959900","45966100","45966700","45969100","45969200","45969300","45969900","46902600","46907100","46907200","46907300","46907400","46907500","46907600","46907700","46909100","46909200",
                      "46909300","46909900","46957100","46957300","46957700","46959100","46959200","46959300","46959900","46967100","46967300","46967700","46969100","46969200","46969300","46969900"]
  
  def valida = { contaCorrente, tamanhoLote = 400, tamanhoPagina = 600 ->
    def paginas = criterios.paginarIn("contasCorrentes.componentes.valor", 
                                      contaCorrente.registros, 
                                      "not in", 
                                      contaCorrente.pesquisa.pegarCaracteres, 
                                      contaCorrente.pesquisa.direcao, 
                                      tamanhoLote, 
                                      tamanhoPagina)
    
    paginas.each { pagina ->
      def filtroFonte = criterios.between("data", params.dataInicial, params.dataFinal)
      .concat(" and contasCorrentes.lote = 'SICONFI' and contasCorrentes.componentes.propriedade = '$contaCorrente.nome' and $pagina.filtro")
      // .concat(" and conta.mascara like '21143*'") //! comentar o filtro quando não precisar mais!
      
      def registroContabil = fonteDados.registroContabil().busca(criterio: filtroFonte,
                                                                 campos: "entidade(id), exercicio(ano), conta(mascara, mascaraFormatada, descricao), tipo, documento(tipo), valor, data, contasCorrentes(componentes(valor, propriedade), lote), historico",
                                                                 ordenacao: "conta.mascara",
                                                                 parametros: fonteDados.pathParamsRegistroContabil_GET(params))
      
      registroContabil.each { registro ->
        registro.contasCorrentes.each {
          it.componentes.findAll { it.propriedade == contaCorrente.nome && pagina.pesquisa && it.valor.startsWith(pagina.pesquisa)}.each {
            if (!(it.valor in pagina.valorClausula)) {
              def cod1 = (contaCorrente.nome == "Fonte/Destinação" && 
                          it.valor.subTexto(1,3) in ["605","503","545","747","748","804"])
              def cod2 = (it.propriedade == "ND-Natureza de despesa" && 
                          (registro.conta.mascara.subTexto(0,1) == "5" || 
                            registro.conta.mascara.subTexto(0,5) == "62211" || 
                            registro.conta.mascara.subTexto(0,5) == "62212" ||
                            registro.conta.mascara.subTexto(0,5) == "62229") && 
                            lDocumentosDespesaLoa.contains(registro.documento.tipo) && //?@CON-136867 adicionada por causa do chamado 
                            it.valor.subTexto(0,4) in NDsValidas)
              def cod3 = (it.propriedade == "ND-Natureza de despesa" && 
                          (registro.conta.mascara.subTexto(0,2) in ["53","63"]) && 
                          it.valor.subTexto(0,8) in NDsValidas8D)
              def cod4 = (it.propriedade == "ND-Natureza de despesa" && 
                          registro.documento.tipo.contains("EMPENHO") && 
                          registro.conta.mascara.subTexto(0,5) == "62211" && 
                          it.valor.subTexto(0,4) in NDsValidas)
              //? fiz a alteração para termos vários testes de condições diferentes, ao invez de ter tudo dentro de um único if
              def excecao = cod1 || cod2 || cod3 || cod4
              if(!excecao){
                inconsistencias << [descricao: "Conteúdo da propriedade '${contaCorrente.nome}' inválido.",
                                    valor: it.valor,
                                    detalhes: ["Conta": registro.conta.mascaraFormatada.concat(" - ").concat(registro.conta.descricao),
                                               "Tipo do documento": registro.documento.tipo,
                                               "Data": registro.data.formatar("dd/MM/yyyy"),
                                               "Valor": numeros.formata(BigDecimal.valueOf(registro.valor)),
                                               "D/C": registro.tipo,
                                               "Histórico": registro.historico]] 
              }   
            }              
          }
        } 
      }
    }
  }
  
  valida(siconfi.contaCorrente.naturezaDespesa)
  // valida(siconfi.contaCorrente.naturezaReceita, 300, 300)
  // valida(siconfi.contaCorrente.fonteDestinacao)
  // valida(siconfi.contaCorrente.complementoFonteDestinacao)
  // valida(siconfi.contaCorrente.atributo)
  
  def validaConteudoVazio = { contaCorrente, tamanhoLote = 400, tamanhoPagina = 600 ->
    def paginas = []
    def PROBABILIDADE = contaCorrente.registros.groupBy{it.toString().take(1)}.keySet()
    // imprimir "${contaCorrente.nome} - ${PROBABILIDADE}"
    def filtro = ""
    PROBABILIDADE.eachWithIndex{el,idx -> 
      filtro += "${idx!=0?' and ':''}contasCorrentes.componentes.valor not like '${el}*'"
    }
    paginas.add(filtro : filtro)
    paginas.each { pagina ->
      def filtroFonte = criterios.between("data", params.dataInicial, params.dataFinal).concat(" and contasCorrentes.lote = 'SICONFI' and contasCorrentes.componentes.propriedade = '$contaCorrente.nome' and $pagina.filtro")
      // .concat(" and conta.mascara like '2189114*'") //! comentar o filtro quando não precisar mais!
      //   imprimir "filtroFonte : ${filtroFonte}"
      def registroContabil = fonteDados.registroContabil().busca(criterio: filtroFonte,
                                                                 campos: "entidade(id), exercicio(ano), conta(mascaraFormatada, descricao), tipo, documento(tipo), valor, data, contasCorrentes(componentes(valor, propriedade), lote, descricao), historico",
                                                                 ordenacao: "conta.mascara",
                                                                 parametros: fonteDados.pathParamsRegistroContabil_GET(params))
      
      registroContabil.each { registro ->
        registro.contasCorrentes.findAll{ it.lote == "SICONFI"}.each {
          def valorAtributo = it.componentes.find{cc -> cc.propriedade == siconfi.contaCorrente.atributo.nome}?.valor?:"" //? se não tiver atributo eu jogo vazio, ou seja, ele não pode verificar  
          //   println "valorAtributo:  ${valorAtributo} -- ${siconfi.contaCorrente.atributo.nome} -- ${it.componentes.collect{ cc -> "${cc.propriedade}: ${cc?.valor?:''}"}.join(" | ")}"
          def lComponenteSiconfi = it.componentes.findAll { it.propriedade == contaCorrente.nome }
          it.componentes.findAll {  
            it.propriedade == contaCorrente.nome && 
              !it.valor && valorAtributo != "P"
          }.each {         
            inconsistencias << [descricao: "Conteúdo da propriedade '${contaCorrente.nome}' vazio.",
                                valor: it?.valor?:'Vazio',
                                detalhes: ["Conta": registro.conta.mascaraFormatada.concat(" - ").concat(registro.conta.descricao),
                                           "Tipo do documento": registro.documento.tipo,
                                           "Data": registro.data.formatar("dd/MM/yyyy"),
                                           "Valor": numeros.formata(BigDecimal.valueOf(registro.valor)),
                                           "D/C": registro.tipo,
                                           "Histórico": registro.historico]]            
          }
        } 
      }
    }
  }
  
  
  validaConteudoVazio([nome: "Poder ou Órgão",registros : [1]]) //* [1]
  validaConteudoVazio(siconfi.contaCorrente.atributo)
  validaConteudoVazio(siconfi.contaCorrente.naturezaReceita, 300, 300)
  validaConteudoVazio([nome: "Funcional",registros : [0,1,2,9]]) //* [0,1,2,9]
  validaConteudoVazio(siconfi.contaCorrente.naturezaDespesa)
  if(ent.uf != "PR"){
    validaConteudoVazio(siconfi.contaCorrente.fonteDestinacao) //? @CON-125808 - adicionada validação de vazio para Fonte/Destinação
  }
  println "Inconsistencias: ${inconsistencias.size()}"
  script.anexar([titulo: "Verifica qualidade do conteúdo dos contas correntes da MSC-Matriz de Saldos Contábeis",
                 validacao: "Foram encontrados contas correntes da MSC-Matriz de Saldos contábeis com conteúdos inválidos perante as tabelas padronizadas do SICONFI-MSC da STN-Secretaria do Tesouro Nacional.",
                 correcao: "Selecione os mencionados documentos em 'Escriturando > Escriturações de documentos > Escriturar > Apenas os contas correntes > Lotes de conta corrente > SICONFI' e reescriture-os. Entre em contato com o suporte técnico caso o problema não seja solucionado ou referir-se a saldos iniciais ou lançamentos de abertura/encerramento.",
                 inconsistencias: inconsistencias.collate(1000)[0]])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
