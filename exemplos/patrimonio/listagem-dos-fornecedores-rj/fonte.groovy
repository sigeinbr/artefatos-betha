// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
  cpfCnpj: Esquema.caracter,
  nome: Esquema.caracter,
  telefone: Esquema.caracter,
  endereco: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
//configOrg = parametros.configOrg.selecionado.valor;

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
fonteFornecedores = Dados.patrimonio.v1.pessoas.fornecedores;
dadosFornecedores = fonteFornecedores.busca(criterio: "", campos: "pessoa(tipo, id, cpfCnpj, nome)")

percorrer (dadosFornecedores) { fornecedor ->
  fonte.inserirLinha([
    cpfCnpj: utilitarios.formatarCampos(fornecedor.pessoa.tipo=='FISICA'?"CPF":"CNPJ", fornecedor.pessoa.cpfCnpj),
    nome: fornecedor.pessoa.nome,
    telefone: mapaTelefones[[pessoa: fornecedor.pessoa.id]]?.telefone?:"",
    endereco: mapaEnderecos[[pessoa: fornecedor.pessoa.id]]?.endereco?:""
  ]);
}

retornar fonte;