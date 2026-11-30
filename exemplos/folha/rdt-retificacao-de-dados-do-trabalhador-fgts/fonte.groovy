esquema = [
  razaoSocial     : Esquema.caracter,
  cnpj            : Esquema.caracter,
  responsavel     : Esquema.caracter,
  uf              : Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  emailEntidade   : Esquema.caracter,
  nome            : Esquema.caracter,
  dataAdmissao    : Esquema.caracter,
  pis             : Esquema.caracter
]

idMatricula = parametros.matricula.selecionado.toString().toInteger()

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidade = Dados.pessoal.v2.entidade;
fonteMatriculas = Dados.pessoal.v2.matriculas;

def entidade = fonteEntidade.buscaEntidade(primeiro:true, campos: "nomeResponsavel, telefone(telefonePrincipal), email(emailPrincipal), nome, cnpj, endereco(logradouro(municipio(estado(sigla))))")
def matricula = fonteMatriculas.busca(primeiro:true, criterio: "id = ${idMatricula}",campos: "dataInicioContrato, pessoa(nome, pis)")


obj = [
  razaoSocial     : entidade.nome.toUpperCase(),
  cnpj            : formataCnpj(entidade.cnpj),
  responsavel	  : entidade.nomeResponsavel,
  uf              : entidade.endereco?.logradouro?.municipio?.estado?.sigla ,
  telefoneEntidade: entidade.telefone.telefonePrincipal,
  emailEntidade   : entidade.email.emailPrincipal,
  nome            : matricula.pessoa.nome,
  dataAdmissao    : Datas.formatar(matricula.dataInicioContrato, 'dd/MM/yyyy'),
  pis             : matricula.pessoa.pis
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


