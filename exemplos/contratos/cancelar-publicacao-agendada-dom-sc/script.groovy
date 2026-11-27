/*

NECESSÁRIO CADASTRAR AS SEGUINTES VARIÁVEIS DO AMBIENTE:
base_Publicacao -> escrever PRODUCAO (para base oficial do DOM) ou HOMOLOGACAO (para base de testes)
senha_DOM -> Pedir senha para o cliente
usuario_DOM -> Pedir o usuário para o cliente

*/

/***********************************************************************************************************************************************************************************/




codigoPublicacao = parametros.codigoPublicacao.valor

username = Variavel.usuario_DOM
senha = Variavel.senha_DOM
autoriza = username + ":" + senha
authorization = BaseCodec.padrao64().codifica(autoriza).texto()

body = '{}'

basePublicacao = Variavel.base_Publicacao
if(basePublicacao == 'HOMOLOGACAO') {
urlBase = 'https://domsc.homologacao.ciga.sc.gov.br/'
} else if (basePublicacao == 'PRODUCAO'){
  urlBase = 'https://diariomunicipal.sc.gov.br/'
}

envioResposta = Http.servico(urlBase)
.parametro('r', 'remote/delete')
.parametro('id', codigoPublicacao)
.cabecalho("Content-Type", "application/json")
.cabecalho('Authorization', 'Basic ' + authorization)
.POST(body)

retorno = envioResposta.json()

if (retorno.ok == ""){
  Notificacao.nova("Cancelamento não efetuado. Motivo: " + retorno.errors)
  .para(usuario.id)
  .enviar()
  
  imprimir "***************************************************************************"
  imprimir "Cancelamento não efetuado. Motivo: " + retorno.errors
} else {
  Notificacao.nova("Cancelamento efetuado. Código do Cancelamento: " + retorno.codigo)
  .para(usuario.id)
  .enviar()
  
  imprimir "***************************************************************************"
  imprimir "Cancelamento efetuado. Código do Cancelamento: " + retorno.codigo
}