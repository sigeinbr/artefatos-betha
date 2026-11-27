// ESQUEMA
esquema = [
  usuario: Esquema.caracter,
  nome: Esquema.caracter,
  permissoes: Esquema.objeto([
    descricao: Esquema.caracter
  ])
]

fonte = Dados.dinamico.v2.novo(esquema)

// Fontes
fonteAutorizacoes = Dados.suite.autorizacoes.v1.autorizacoes

// Parâmetros
usuarioParam = parametros.usuario.valor

// Variáveis
hoje = Datas.hoje().format('yyyy-MM-dd')
mapPermissoes = [:]

// Filtros
filtroAutorizacoes = "user = '${usuarioParam}' and (expiresIn is null or expiresIn > ${hoje})"

// Consultas
dadosAutorizacoes = fonteAutorizacoes.busca(criterio: filtroAutorizacoes, campos: "user, userName, groups(name), blockedByAdmin, admin, totalGroups, permissions(description, permission)").each{ itemAutorizacoes ->

  if(!itemAutorizacoes.blockedByAdmin){

    chave = itemAutorizacoes.user

    // Inicializa o usuário apenas uma vez
    if(!mapPermissoes[chave]){
      mapPermissoes[chave] = [
        nome: itemAutorizacoes.userName,
        permissoes: [].toSet()
      ]
    }

    if(itemAutorizacoes.totalGroups > 0){

      itemAutorizacoes.groups.name.each{ nomeGrupo ->

        filtroGrupo = "name = '${nomeGrupo}'"

        //imprimir 'filtroGrupo: ' + filtroGrupo

        dadosAutorizacoesGrupos = fonteAutorizacoes.buscaGrupos(criterio: filtroGrupo, campos: "permissions(description, permission)").each{ itemAutorizacoesGrupos ->

          //imprimir 'itemAutorizacoesGrupos: ' + itemAutorizacoesGrupos

          itemAutorizacoesGrupos.permissions.each { itemPermissao ->
            if(itemPermissao.permission){
              mapPermissoes[chave].permissoes << [
                descricao: itemPermissao.description
              ]
            }
          }
        }
      }
    }else{

      itemAutorizacoes.permissions.each{ itemPermissao ->

        if(itemPermissao.permission || itemAutorizacoes.admin){
          mapPermissoes[chave].permissoes << [
            descricao: itemPermissao.description
          ]
        }
      }
    }
  }
}

imprimir 'mapPermissoes: ' + mapPermissoes

// Inserir dados na fonte
mapPermissoes.each { usuario, dadosUsuario ->

  fonte.inserirLinha([
    usuario: usuario,
    nome: dadosUsuario.nome,
    permissoes: dadosUsuario.permissoes.toList()
  ])

}

retornar fonte