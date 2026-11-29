//parametro
token = parametros.token.valor;
app_context = parametros.app_context.valor;
user_acess = parametros.user_acess.valor;

marcadores = [];
marcadores << "preparo e distribuição de alimentação nos serviços obrigatórios (saúde, educação, etc.);"
marcadores << "serviços de telefonia fixa e móvel;"
marcadores << "taxas de água e esgoto;"
marcadores << "iluminação, força motriz e gás;"
marcadores << "combustíveis e lubrificantes destinados a veículos de uso administrativo;"
marcadores << "medicamentos em geral destinados ao Sistema de Saúde;"
marcadores << "artigos para uso escolar e didático;"
marcadores << "serviços de asseio e higiene;"
marcadores << "impostos, taxas e multas;"
marcadores << "serviços de vigilância e policiamento;"
marcadores << "descentralização de recursos para apoio à nutrição dos alunos da rede de ensino;"
marcadores << "restituições;"
//marcadores << "despesa de outra natureza relacionada às atividades finalísticas ou de apoio administrativo da Unidade Gestora, imprescindível para que não haja interrupção ou redução na oferta regular de bens e serviços pelo Ente;"
marcadores << "despesa imprescindível, risco na oferta regular de bens e serviços;"
//marcadores << "outras despesas, não relacionadas acima, que sejam decorrentes da decretação de estado de calamidade (nesse caso, indicar o número do decreto correspondente na justificativa de sua classificação como essencial)"
marcadores << "despesas decorrentes da decretação de estado de calamidade;"

percorrer(marcadores) { item ->
  
  conteudo = [
    descricao: item,
    lote: "Delib248-ECP"
  ]
  
  url = "https://con-api-rest.betha.cloud/contabilidade/api/marcadores"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao.cabecalho('Content-Type', "application/json");
  requisicao.cabecalho('app-context', app_context);
  requisicao.cabecalho('user-access', user_acess);
  requisicao = requisicao.POST(conteudo , Http.JSON);
  requisicao.imprimir();
}