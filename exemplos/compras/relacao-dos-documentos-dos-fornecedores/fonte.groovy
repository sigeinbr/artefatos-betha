esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  descricao: Esquema.caracter,
  numero: Esquema.caracter,
  emissao: Esquema.caracter,
  vencimento: Esquema.caracter,
  situacao: Esquema.caracter,
  link: Esquema.caracter,
  fornecedorNome: Esquema.caracter,
  fornecedorDoc: Esquema.caracter,
]

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteFornecedorDocumentosItem = Dados.compras.v1.fornecedorDocumentosItem;
fonteAnexos = Dados.compras.v1.fornecedor.anexos;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

//PARÂMETROS E CRITÉRIOS
pFornecedor = parametros.pFornecedor.selecionado.valor

criterioFornecedor = "fornecedor.id = $pFornecedor"

mapDocumentos = [:]

hoje = Datas.hoje()

dadosFornecedorDocumentosItem = fonteFornecedorDocumentosItem.busca(criterio: criterioFornecedor, campos: "id, nroDocumento, dataEmissao, dataValidade, tipoDocumento(id, descricao, validade), fornecedorDocumento(id, fornecedor(pessoa(id, cpfCnpj, nome)))").each{ itemFornecedorDocumentosItem ->
  
  chave = itemFornecedorDocumentosItem.id
  
  mapDocumentos[chave] = [
    fornecedorNome: itemFornecedorDocumentosItem.fornecedorDocumento.fornecedor.pessoa.nome,
    fornecedorDoc: formataCpfCnpj(itemFornecedorDocumentosItem.fornecedorDocumento.fornecedor.pessoa.cpfCnpj, false),
    descricao: itemFornecedorDocumentosItem.tipoDocumento.descricao,
    numero: itemFornecedorDocumentosItem.nroDocumento,
    emissao: itemFornecedorDocumentosItem.dataEmissao.format("dd/MM/yyyy"),
    vencimento: itemFornecedorDocumentosItem.dataValidade.format("dd/MM/yyyy"),
    situacao: itemFornecedorDocumentosItem.dataValidade > hoje ? "Ok" : "Vencido",
    link: getUrl(itemFornecedorDocumentosItem.id),
  ]
}

//FUNÇÕES
def getUrl(idDoc){
  urlAnexo = ""
  
  urlAnexo = fonteAnexos.busca(criterio: "fornecedorDocumentoItem.id = $idDoc",campos: "urlAnexo").collect{ it.urlAnexo }[0]
  
  return urlAnexo
}

def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
    }
  }
  return ""
}

imprimir mapDocumentos

mapDocumentos.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte;   