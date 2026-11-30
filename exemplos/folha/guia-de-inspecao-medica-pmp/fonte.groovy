dataGeracao = parametros.dataGeracao?.valor?: Datas.hoje()
dataGeracao = dataGeracao.formatar("dd/MM/yyyy")
matriculaId = parametros.matricula.selecionado.valor

esquema = [
  dataGeracao: Esquema.caracter,
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  endereco: Esquema.caracter,
  bairro: Esquema.caracter,
  municipio: Esquema.caracter,
  secretaria: Esquema.caracter,
  cargo: Esquema.caracter,
  telefone: Esquema.caracter,
  
  enderecoEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  municipioEntidade: Esquema.caracter
]

fonteEntidadesDatabase = Dados.pessoal.v2.entidadesDatabase;
fonte = Dados.dinamico.v2.novo(esquema)

getTelefone = { numero ->
  if(numero.tamanho == 10){
    numero = "(${numero.esquerda(2)}) ${numero.subTexto(2,4)}-${numero.subTexto(6,4)}"
  }else if(numero.tamanho == 11){
    numero = "(${numero.esquerda(2)}) ${numero.subTexto(2,5)}-${numero.subTexto(7,4)}"
  }
  
  return numero
}

/*DADOS DA ENTIDADE*/
entidade = fonteEntidadesDatabase.buscaEntidadesMesmoDatabase(campos: "telefone(telefonePrincipal), endereco(numero, cep, bairro(nome, municipio(nome, estado(sigla))), logradouro(descricao, municipio(nome, estado(sigla)), cep))", primeiro: true)

imprimir "entidade: $entidade"
enderecoEntidade = "${entidade?.endereco?.logradouro?.descricao?:""}, ${entidade.endereco?.numero?:""}"
municipioEntidade = "${entidade?.endereco?.bairro?.municipio?.nome?:""}/${entidade?.endereco?.bairro?.municipio?.estado?.sigla?:""}"
bairroEntidade = entidade?.endereco?.bairro?.nome?:""
telefoneEntidade = getTelefone(entidade?.telefone?.telefonePrincipal?:"")


/*DADOS DA MATRICULA*/
fonteMatriculas = Dados.pessoal.v2.matriculas;
criterio = "id = $matriculaId"
dadosMatriculas = fonteMatriculas.busca(criterio: criterio, campos: "id, codigoMatricula(contrato, numero), pessoa(id, nome, cpf, endereco(numero, cep, bairro(nome, municipio(nome, uf)), logradouro(descricao)), telefone(tipo, numero)), funcionario(cargoComissionado(descricao), cargo(descricao)), organograma(numero, descricao)")
percorrer (dadosMatriculas) { m ->
  
  matricula = "${m.codigoMatricula.numero}"
  
  se(m.codigoMatricula?.contrato?:0 != 0){
    matricula += "/${m.codigoMatricula.contrato}"
  }
  cargo = m.funcionario?.cargoComissionado?.descricao?:m.funcionario.cargo.descricao
  endereco = m.pessoa.endereco?.logradouro?.descricao?:""
  bairro = m.pessoa.endereco?.bairro?.nome?:""
  municipio = "${m.pessoa.endereco?.bairro?.municipio?.nome?:""} / ${m.pessoa.endereco?.bairro?.municipio?.uf?:""}"
  secretaria = "${m.organograma.numero} - ${m.organograma.descricao}"
  telefone = getTelefone(m.pessoa.telefone.numero)
  registro = [
    dataGeracao: dataGeracao,
    matricula: matricula,
    nome: m.pessoa.nome,
    cargo: cargo,
    endereco: endereco,
    bairro:bairro,
    municipio: municipio,
    secretaria: secretaria,
    telefone: telefone,
    
    enderecoEntidade: enderecoEntidade,
    bairroEntidade: bairroEntidade,
    telefoneEntidade: telefoneEntidade,
    municipioEntidade: municipioEntidade
  ]
  imprimir "registro: $registro"
  fonte.inserirLinha(registro)
}

retornar fonte