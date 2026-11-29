// novo
fonteDados = importar "vdc.fonte.dados"
script = importar "vdc.script"
siconfi = importar "vdc.siconfi.stn_2022"
numeros = importar "vdc.numeros"
criterios = importar "vdc.criterios"

def params = script.resolver(parametros)
def inconsistencias = []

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
                                                               campos: "entidade(id), exercicio(ano), conta(mascaraFormatada, descricao), tipo, documento(tipo), valor, data, contasCorrentes(componentes(valor, propriedade), lote), historico",
                                                               ordenacao: "conta.mascara",
                                                               parametros: fonteDados.pathParamsRegistroContabil_GET(params))
      
    registroContabil.each { registro ->
      registro.contasCorrentes.each {  
        it.componentes.findAll { it.propriedade == contaCorrente.nome  && pagina.pesquisa && it.valor.startsWith(pagina.pesquisa)}.each { 
          if (!(it.valor in pagina.valorClausula)) {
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
