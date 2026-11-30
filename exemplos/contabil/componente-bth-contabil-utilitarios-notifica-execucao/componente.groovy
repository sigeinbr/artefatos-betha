
def setMsgError = { params ->

  def urlConsultaLote = "https://consulta-execucoes.plataforma.betha.cloud/#/"
  entidade = Dados.contabilidade.v1.entidades.busca(campos: 'id,uf,nome', criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true);
  mensagem = "```${params.tipo?:""} ${params.exercicio?:""} | Ocorreu um erro durante a execução do script. \nEntidade: ${entidade.id} - ${entidade.nome}/${entidade.uf}.```";
  mensagem += (params.mensagem ? "\n${params.mensagem}" : "")
  mensagem += "\n${urlConsultaLote}${contextoExecucao.idProtocolo}"
  
  if(params.isMsgApp){
    
    mensagemChat = [
      "text": mensagem
    ]
    
    switch([tipo: params.tipo, uf: entidade.uf]) {      
      case { it -> it.tipo == "TRANSPARENCIA" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAY86wSJQ/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "NOTA LIQUIDAÇÃO" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAY1mtu0g/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "RELATÓRIO LIQUIDAÇÃO" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAY1mtu0g/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "NOTA EMPENHO" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAY1mtu0g/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "VDC" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6AGgWhM/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "MSC" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "REINF" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAzosnDY4/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "SIOPE" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "SIOPS" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "SICONFI-DCA" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "SICONFI-RGF" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "SICONFI-RREO" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "SICONFI-COLETOR" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAe9aa4j0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "SC" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "PR" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "RS" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "RJ" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "MG" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "SP" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "ES" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "MT" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "MS" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "BA" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "AL" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "AC" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "INICIO" && it.uf == "AM" }: urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA6aM6lq0/messages?key=<REDIGIDO>&token=<REDIGIDO>'; break;
      case { it -> it.tipo == "BALANCETE-DESP" } : urlChat = 'https://chat.googleapis.com/v1/spaces/AAQA-J8DD7w/messages?key=<REDIGIDO>&token=<REDIGIDO>' ; break;
    }
    
    Http.servico(urlChat)
    .cabecalho('Content-Type', 'application/json; charset=UTF-8')
    .POST(JSON.escrever(mensagemChat));
    
  }else{
    imprimir "MSG ERRO: $mensagem"
  }
  
}

Scripts.exportar(
  setMsgError : setMsgError
)