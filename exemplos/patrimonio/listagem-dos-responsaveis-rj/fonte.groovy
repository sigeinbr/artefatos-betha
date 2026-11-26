// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
  cpf: Esquema.caracter,
  nome: Esquema.caracter,
  telefone: Esquema.caracter,
  endereco: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros

//Variáveis
mapaEnderecos = [:]
mapaTelefones = [:]

//Busca do endereço do fornecedor  
filtroEnderecos = "ordem = 1"//pessoa.id = $fornecedor.pessoa.id and 
fonteEnderecos = Dados.patrimonio.v1.pessoas.enderecos;
dadosEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos,campos: "pessoa.id, logradouro.nome, numero, bairro(nome, municipio(nome, estado(uf)))")
percorrer(dadosEnderecos){ end ->
  endereco = end.logradouro?.nome?:""
  endereco += end.numero?" nº"+end.numero:""
  endereco+= end.bairro?.nome?", "+ end.bairro.nome:""
  endereco+=  end.bairro?.municipio?.nome?" - " + end.bairro.municipio.nome:""
  endereco+= end.bairro?.municipio?.estado?.uf?"/"+ end.bairro.municipio.estado.uf:""
  
  mapaEnderecos[[pessoa: end.pessoa.id]] = [
    endereco: endereco
  ]
}

//Busca do telefone do fornecedor  
filtroEnderecos = "ordem = 1"//pessoa.id = $fornecedor.pessoa.id and 
fonteTelefones = Dados.patrimonio.v1.pessoas.telefones;
dadosTelefones = fonteTelefones.busca(criterio: filtroEnderecos,campos: "numero, pessoa.id")
percorrer(dadosTelefones){ tel ->  
  mapaTelefones[[pessoa: tel.pessoa.id]] = [
      telefone: tel.numero?:""  
  ]
}

//Busca na fonte
filtroResponsaveis = "funcionarioMunicipio = 'S'"
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(id, cpfCnpj, nome)")

percorrer (dadosResponsaveis) { resp ->  
  fonte.inserirLinha([
    cpf: utilitarios.formatarCampos("CPF", resp.pessoa.cpfCnpj),
    nome: resp.pessoa.nome,
    telefone: mapaTelefones[[pessoa: resp.pessoa.id]]?.telefone?:"",
    endereco: mapaEnderecos[[pessoa: resp.pessoa.id]]?.endereco?:""
  ]);
}

retornar fonte;