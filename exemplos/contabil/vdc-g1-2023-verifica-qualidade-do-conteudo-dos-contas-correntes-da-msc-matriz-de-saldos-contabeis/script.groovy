// novo
fonteDados = importar "vdc.fonte.dados"
script = importar "vdc.script"
siconfi = importar "vdc.siconfi.stn_2023"
numeros = importar "vdc.numeros"
criterios = importar "vdc.criterios"

def params = script.resolver(parametros)
def inconsistencias = []

def NDsValidas = ["3130","3170","3180","3190","3191","3195","3196","3199","3290","3295","3296","3299","3320","3322","3330","3331","3332","3335","3336","3340","3341","3342","3345","3346","3350","3360","3367","3370",
                  "3372","3375","3376","3380","3390","3391","3392","3393","3394","3395","3396","3399","4420","4422","4430","4431","4432","4435","4436","4440","4441","4442","4445","4446","4450","4467","4470","4472",
                  "4475","4476","4480","4490","4491","4492","4493","4494","4495","4496","4499","4530","4531","4532","4540","4542","4550","4567","4570","4590","4591","4595","4596","4599","4690","4695","4696","4699"]

def valida = { contaCorrente, tamanhoLote = 400, tamanhoPagina = 600 ->
  def paginas = criterios.paginarIn("contasCorrentes.componentes.valor", 
                                    contaCorrente.registros, 
                                    "not in", 
                                    contaCorrente.pesquisa.pegarCaracteres, 
                                    contaCorrente.pesquisa.direcao, 
                                    tamanhoLote, 
                                    tamanhoPagina)
      
  paginas.each { pagina ->
    def registroContabil = fonteDados.registroContabil().busca(criterio: criterios.between("data", params.dataInicial, params.dataFinal).concat(" and contasCorrentes.lote = 'SICONFI' and contasCorrentes.componentes.propriedade = '$contaCorrente.nome' and $pagina.filtro"),
                                                               campos: "entidade(id), exercicio(ano), conta(mascara, mascaraFormatada, descricao), tipo, documento(tipo), valor, data, contasCorrentes(componentes(valor, propriedade), lote), historico",
                                                               ordenacao: "conta.mascara",
                                                               parametros: fonteDados.pathParamsRegistroContabil_GET(params))
      
    registroContabil.each { registro ->
      registro.contasCorrentes.each {  
        it.componentes.findAll { it.propriedade == contaCorrente.nome && pagina.pesquisa && it.valor.startsWith(pagina.pesquisa)}.each { 
          if (!(it.valor in pagina.valorClausula)) {

            excecao = (it.propriedade == "ND-Natureza de despesa" && (registro.conta.mascara.subTexto(0,1) == "5" || 
                                                                      registro.conta.mascara.subTexto(0,5) == "62211" || 
                                                                      registro.conta.mascara.subTexto(0,5) == "62212" ||
                                                                      registro.conta.mascara.subTexto(0,5) == "62229") && it.valor.subTexto(0,4) in NDsValidas) || 
                      (contaCorrente.nome == "Fonte/Destinação" && it.valor.subTexto(1,3) == "605")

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
valida(siconfi.contaCorrente.naturezaReceita, 300, 300)
valida(siconfi.contaCorrente.fonteDestinacao)
valida(siconfi.contaCorrente.complementoFonteDestinacao)
valida(siconfi.contaCorrente.atributo)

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
    // imprimir "filtroFonte : ${filtroFonte}"
    def registroContabil = fonteDados.registroContabil().busca(criterio: filtroFonte,
                                                               campos: "entidade(id), exercicio(ano), conta(mascaraFormatada, descricao), tipo, documento(tipo), valor, data, contasCorrentes(componentes(valor, propriedade), lote), historico",
                                                               ordenacao: "conta.mascara",
                                                               parametros: fonteDados.pathParamsRegistroContabil_GET(params))
      
    registroContabil.each { registro ->
      registro.contasCorrentes.each {
        it.componentes.findAll { 
            it.propriedade == contaCorrente.nome  &&
            !it.valor
        }.each {         
            // imprimir  it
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
validaConteudoVazio([nome: "Ano restos",registros : [1,2]]) //* [1,2] // anos 2000

script.anexar([titulo: "Verifica qualidade do conteúdo dos contas correntes da MSC-Matriz de Saldos Contábeis",
               validacao: "Foram encontrados contas correntes da MSC-Matriz de Saldos contábeis com conteúdos inválidos perante as tabelas padronizadas do SICONFI-MSC da STN-Secretaria do Tesouro Nacional.",
               correcao: "Selecione os mencionados documentos em 'Escriturando > Escriturações de documentos > Escriturar > Apenas os contas correntes > Lotes de conta corrente > SICONFI' e reescriture-os. Entre em contato com o suporte técnico caso o problema não seja solucionado ou referir-se a saldos iniciais ou lançamentos de abertura/encerramento.",
               inconsistencias: inconsistencias.collate(1000)[0]])
