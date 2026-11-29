fonteDados = importar "vdc.fonte.dados"
script = importar "vdc.script"
siconfi = importar "vdc.siconfi.stn"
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
        if(pagina.pesquisa){
          it.componentes.findAll { it.propriedade == contaCorrente.nome && it.valor.startsWith(pagina.pesquisa)}.each { 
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
}

valida(siconfi.contaCorrente.naturezaDespesa)
valida(siconfi.contaCorrente.naturezaReceita, 300, 300)
valida(siconfi.contaCorrente.fonteDestinacao)
valida(siconfi.contaCorrente.complementoFonteDestinacao)
valida(siconfi.contaCorrente.atributo)

script.anexar([titulo: "Verifica qualidade do conteúdo dos contas correntes da MSC-Matriz de Saldos Contábeis",
               validacao: "Foram encontrados contas correntes da MSC-Matriz de Saldos contábeis com conteúdos inválidos perante as tabelas padronizadas do SICONFI-MSC da STN-Secretaria do Tesouro Nacional.",
               correcao: "Selecione os mencionados documentos em 'Escriturando > Escriturações de documentos > Escriturar > Apenas os contas correntes > Lotes de conta corrente > SICONFI' e reescriture-os. Entre em contato com o suporte técnico caso o problema não seja solucionado ou referir-se a saldos iniciais ou lançamentos de abertura/encerramento.",
               inconsistencias: inconsistencias])
