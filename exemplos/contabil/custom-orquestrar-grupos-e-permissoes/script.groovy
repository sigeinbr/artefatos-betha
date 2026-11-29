mapaGrupoPermissoes = [:];

url = 'https://useraccounts.cloud.betha.com.br/user-accounts/v0.1/api/management/groups';

authorizationGET = parametros.authorizationGET.valor;
appContextGET = parametros.appContextGET.valor;
userAccessGET = parametros.userAccessGET.valor;

authorizationPOST = parametros.authorizationPOST.valor;
appContextPOST = parametros.appContextPOST.valor;
userAccessPOST = parametros.userAccessPOST.valor;

requisicaoGET = Http.servico(url);
requisicaoGET.cabecalho('Authorization', authorizationGET);
requisicaoGET.cabecalho('App-Context', appContextGET);
requisicaoGET.cabecalho('User-Access', userAccessGET);
requisicaoGET.cabecalho('Content-Type', "application/json");

respostaGET = requisicaoGET.GET().json();

percorrer(respostaGET.content){
  requisicaoPOST = Http.servico(url);
  requisicaoPOST.cabecalho('Authorization', authorizationPOST);
  requisicaoPOST.cabecalho('App-Context', appContextPOST);
  requisicaoPOST.cabecalho('User-Access', userAccessPOST);
  requisicaoPOST.cabecalho('Content-Type', "application/json");
  
  mapaGrupoPermissoes=[
    name: item.name,
    permissions: item.permissions
  ]
  
  respostaPOST = requisicaoPOST.POST(mapaGrupoPermissoes, Http.JSON);
  respostaPOST.imprimir();
}