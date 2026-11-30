// Criado por André Brunelli em 31/10/2019
// Alterado por André Brunelli em 31/10/2019 #FOL-69417

def tokenIntegracao = Variavel.TOKEN_PORTAL_GESTOR

if ((tokenIntegracao == null) || (tokenIntegracao == '')) {  
  String link = "https://studio.ajuda.betha.cloud/extensoes/scripts/novidades/2024/dezembro/?utm_campaign=plataforma_novidades_da_versao_-_nopaper_-_1_botao&utm_medium=email&utm_source=RD+Station#novo-formato-de-seguran%C3%A7a-para-scripts-que-utilizam-as-apis-do-service-layer"
  Notificacao.nova("Precisa de orientações sobre como configurar uma chave de integração?").para(usuario.id).link(link, 'Acessar ajuda', 'Acessar ajuda', 'blank'  ).enviar()
  suspender "A chave de integração deve ser informada em variáveis de ambiente com o nome 'TOKEN_PORTAL_GESTOR'. \n Para criar uma variável de ambiente acesso o Assistente (F4) e clique em Gerenciador de extensões."
}


imprimir "Importa fonte de dados"
configuracaoIntegracaoPortalGestor = Dados.'folha-integracao'.v1.configuracaoIntegracaoPortalGestor

imprimir "Parâmetros"
def exercicio 	= parametros.exercicio.valor
def tipos 		= parametros.tiposRegistro.selecionados
def env 		= [ authorization : tokenIntegracao ]

imprimir "Configuração do portal do gestor"
camposConfiguracoes = "id, nomeEntidade, cnpjEntidade, tiposMatricula, tiposAfastamentoId, eventosConfiguracaoPortalGestorId, cargosComissionadosId, funcoesGratificadasId, eventosId, database, idOrigem"
configuracoes = configuracaoIntegracaoPortalGestor.buscarTodos(campos: camposConfiguracoes)

imprimir "Importação dos componentes"
def matriculasTemp = importar("portal_gestor_matriculas_temp")
def utils = importar("portal_gestor_comunicacao")

def listTiposUtilizaTotalFolha = ["horas_extras", "cargos_comissionados", "funcoes_gratificadas"]
def utilizaTotalFolha = tipos.find {t -> return listTiposUtilizaTotalFolha.contains(t.toString())}
if ( utilizaTotalFolha ) {
  totalFolha = importar("portal_gestor_total_folha").getTotalFolha( exercicio, configuracoes )
}

imprimir "Exclui registros com conteúdo nulo"
def tiposExcluir = ['portal_gestor_gastoscargoscomissionados',
                    'portal_gestor_gastoscargoscomissionadoslista',
                    'portal_gestor_gastosfuncoesgratificadas',
                    'portal_gestor_gastosfuncoesgratificadaslista',
                    'portal_gestor_gastoshorasextras',
                    'portal_gestor_gastoshorasextraslista',
                    'portal_gestor_powernumbers',
                    'portal_gestor_quantidadeafastamentodias',]

for(tipoExcluir in tiposExcluir){
  imprimir "Excluindo registro do tipo : ${tipoExcluir}"
  utils.excluirDadosPorTipoSemConteudo(tipoExcluir)
}

imprimir "Percorre cada configuração"
contador = 0
configuracoes.each{ configuracao ->
  contador++;
  def matriculas = matriculasTemp.buscaMatriculas(exercicio, configuracao)
  
  imprimir "Tipos de indicadores"
  for( tipo in tipos ){
    imprimir "Enviando o registro tipo : ${tipo}"
    switch (tipo.toString().trim()){
      case 'power_numbers' 				: importar("portal_gestor_power_numbers").gerar(exercicio, env, configuracao, matriculas.count{it})
      break;
      case 'horas_extras' 				: importar("portal_gestor_gastos_horas_extras").gerar(exercicio, env, configuracao, totalFolha)
      break;
      case 'cargos_comissionados' 		: importar("portal_gestor_gastos_cargos_comissionados").gerar(exercicio, env, configuracao, totalFolha)
      break;
      case 'funcoes_gratificadas' 		: importar("portal_gestor_gastos_funcoes_gratificadas").gerar(exercicio, env, configuracao, totalFolha)
      break;
      case 'quantidade_afastamentos'  	: importar("portal_gestor_quantidade_afastamentos").gerar(exercicio, env, configuracao)
      break;
    }
  }
}