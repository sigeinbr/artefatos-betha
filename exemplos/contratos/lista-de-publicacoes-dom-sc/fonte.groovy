/*

NECESSÁRIO CADASTRAR AS SEGUINTES VARIÁVEIS DO AMBIENTE:
base_Publicacao -> escrever PRODUCAO (para base oficial do DOM) ou HOMOLOGACAO (para base de testes)
senha_DOM -> Pedir senha para o cliente
usuario_DOM -> Pedir o usuário para o cliente

*/

/***********************************************************************************************************************************************************************************/



esquema = [
  tituloPublic: Esquema.caracter,
  codigoPublic: Esquema.caracter,
  categoriaPublic: Esquema.caracter,
  dataPublic: Esquema.caracter,
  dataCadastro: Esquema.caracter,
  statusPublic: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

username = Variavel.usuario_DOM
senha = Variavel.senha_DOM
autoriza = username + ":" + senha
authorization = BaseCodec.padrao64().codifica(autoriza).texto()

urlBase = 'https://diariomunicipal.sc.gov.br/'

envioResposta = Http.servico(urlBase)
.parametro('r', 'remote/list')
.parametro('page', 1)
.cabecalho("Content-Type", "application/json")
.cabecalho('Authorization', 'Basic ' + authorization)
.GET()

retorno = envioResposta.json()
imprimir retorno

if(retorno.ok == true){
  listaRetorno = retorno.result
  listaRetorno.each { itemLista ->
    tituloPublic = itemLista.titulo
    codigoPublic = itemLista.codigo
    categoriaPublic = itemLista.categoria
    dataPublic = itemLista.data_publicacao
    dataCadastro = itemLista.data_cadastro
    statusPublic = itemLista.status
    
    linha = [
      tituloPublic: tituloPublic,
      codigoPublic: codigoPublic,
      categoriaPublic: categoriaPublic,
      dataPublic: dataPublic,
      dataCadastro: dataCadastro,
      statusPublic: statusPublic
    ]
    
    fonte.inserirLinha(linha)
    imprimir linha
  }
} else {
  Notificacao.nova("Não foram encontrado dados ou a API está fora do AR")
  .para(usuario.id)
  .enviar()
  
  suspender "Não foram encontrado dados ou a API está fora do AR"        
}

retornar fonte