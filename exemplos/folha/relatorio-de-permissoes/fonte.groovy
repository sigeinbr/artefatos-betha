
p_login = parametros.login?.valor;
p_permissao = parametros.permissao?.valor;
p_grupo = parametros.grupo?.valor;
p_tec = parametros.tecnico?.selecionado?.valor;
p_admin = parametros.admin?.selecionado?.valor;
p_detalhado = parametros.detalhado.selecionado.valor;
p_dataIn = parametros.dataIn?.valor;
p_dataFim = parametros.dataFim?.valor;

esquema = [
  user:Esquema.caracter,
  nome:Esquema.caracter,
  grupos:Esquema.caracter,
  permissao:Esquema.caracter,
  email:Esquema.caracter,
  admin:Esquema.caracter,
  tecnico:Esquema.caracter,
  criadoPor:Esquema.caracter,
  criadoEm:Esquema.caracter,
  detalhado:Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

dadosAutorizacoes = Dados.suite.autorizacoes.v1.autorizacoes.busca(campos: "groups(id, name), permissions(operations(id, revoked, description), id, description, permission), restrictions(id, name, constraint), id, user, userName, createBy, admin, technical, email, cpf, createAt, totalGroups, totalRestrictions, subcontext, expiresIn")

//LOGIN
se(p_login){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.user == p_login}
}
//PERMISSAO
se(p_permissao){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{"$p_permissao¨¨true" in it.permissions.collect{a -> "$a.description¨¨$a.permission"}}
}
//GRUPO
se(p_grupo){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{p_grupo in it.groups.collect{a -> a.name}}
}
//DATAS
se(p_dataIn){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.createAt >= p_dataIn}
}
se(p_dataFim){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.createAt <= p_dataFim}
}
//TECNICO
se(p_tec == 'true'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.technical == true}
}
se(p_tec == 'false'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.technical == false}
}
//ADMIN
se(p_admin == 'true'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.admin == true}
}
se(p_admin == 'false'){
  dadosAutorizacoes = dadosAutorizacoes.collect{it}.findAll{it.admin == false}
}

percorrer (dadosAutorizacoes) { itemAutorizacoes ->
  
  permissoes = itemAutorizacoes.permissions.findAll{a -> a.permission==true}.description
  
  fonte.inserirLinha(
    user: itemAutorizacoes.user,
    nome: itemAutorizacoes.userName,
    grupos: "$itemAutorizacoes.groups.name",
    permissao: "$permissoes",
    email: itemAutorizacoes.email,
    admin: itemAutorizacoes.admin,
    tecnico: itemAutorizacoes.technical,
    criadoPor: itemAutorizacoes.createBy,
    criadoEm: itemAutorizacoes.createAt.format("dd-MM-yyyy kk:mm"),
    detalhado: p_detalhado
  )
  imprimir itemAutorizacoes.createAt.format("dd-MM-yyyy kk:mm")
}
retornar fonte
