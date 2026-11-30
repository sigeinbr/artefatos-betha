
p_login = parametros.login?.valor;
p_permissao = parametros.permissao?.valor;
p_grupo = parametros.grupo?.valor;
p_tec = parametros.tecnico?.selecionado?.valor;
p_admin = parametros.admin?.selecionado?.valor;


dadosAutorizacoes = Dados.suite.autorizacoes.v1.autorizacoes.busca(campos: "groups(id, name), permissions(operations(id, revoked, description), id, description, permission), restrictions(id, name, constraint), id, user, userName, createBy, admin, technical, email, cpf, createAt, totalGroups, totalRestrictions, subcontext, expiresIn")

se(p_login){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.user == p_login}
}

se(p_permissao){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{"$p_permissao¨¨true" in it.permissions.collect{a -> "$a.description¨¨$a.permission"}}
}

se(p_grupo){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{p_grupo in it.groups.collect{a -> a.name}}
}

se(p_tec == 'true'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.technical == true}
}

se(p_tec == 'false'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.technical == false}
}

se(p_admin == 'true'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.admin == true}
}
se(p_admin == 'false'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.admin == false}
}

percorrer (dadosAutorizacoes) { itemAutorizacoes ->
  imprimir itemAutorizacoes
}

