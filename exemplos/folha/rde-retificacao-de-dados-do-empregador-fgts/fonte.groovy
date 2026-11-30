esquema = [
  razaoSocial     : Esquema.caracter,
  cnpj            : Esquema.caracter,
  responsavel     : Esquema.caracter,
  uf              : Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  emailEntidade   : Esquema.caracter,
  dataAtual       : Esquema.caracter
]


fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidade = Dados.pessoal.v2.entidade;

def entidade = fonteEntidade.buscaEntidade(primeiro:true, campos: "nomeResponsavel, telefone(telefonePrincipal), email(emailPrincipal), nome, cnpj, endereco(logradouro(municipio(estado(sigla))))")

obj = [
  razaoSocial     : entidade.nome.toUpperCase(),
  cnpj            : formataCnpj(entidade.cnpj),
  responsavel	  : entidade.nomeResponsavel,
  uf              : entidade.endereco?.logradouro?.municipio?.estado?.sigla ,
  telefoneEntidade: entidade.telefone.telefonePrincipal,
  emailEntidade   : entidade.email.emailPrincipal,
  dataAtual       : Datas.formatar(Datas.hoje(), 'dd/MM/yyyy')
] 


def formataCnpj(value) {
  try {
    return value.replaceAll(
      /([A-Za-z0-9]{2}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{4}).*(\d{2})/
    ) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 ->
      "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5"
    }
  } catch(ignore) {
    return value
  }
}


imprimir JSON.escrever(obj)
fonte.inserirLinha(obj)

retornar fonte


