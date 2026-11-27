esquema = [
  Estrangeiro: Esquema.caracter,
  CPF_CNPJ: Esquema.caracter,
  NIF: Esquema.caracter,
  Nome_RazaoSocial: Esquema.caracter,
  NomeRepresentanteEmpresa: Esquema.caracter,
  CPF_Representante_Empresa: Esquema.caracter,
  Tipo_Participante: Esquema.caracter,
  Habilitado: Esquema.caracter,
  Motivo_Inabilitacao: Esquema.caracter
]

Estrangeiro = "0";
NIF = ' ';

fonte = Dados.dinamico.v2.novo(esquema);

//PARAMETROS
p_entidade = parametros.p_entidade.selecionado.valor;
p_processo = parametros.p_processo?.selecionado?.valor?:nulo;

//BUSCA DE FONTE

fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;

filtroItens = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processo"

dadosParticipantes = fonteParticipantes.busca( criterio: filtroItens, campos: "fornecedor.pessoa.cpfCnpj, fornecedor.pessoa.nome,nomeRepresentante,cpfRepresentante, tipoParticipacaoType, situacaoDocumentacaoType,observacao")

percorrer (dadosParticipantes) { item ->
  
  Habilitado = item.situacaoDocumentacaoType
  se (Habilitado == 'H'){
    Habilitado = 'Sim'
  }senao{
    Habilitado = 'Não'
  }  
  se (item.tipoParticipacaoType == 'CONSORCIO'){
    participacao = 'Consórcio'
  } senao {
    participacao = 'Participante Comum'
  }
  
  fonte.inserirLinha([
  Estrangeiro: Estrangeiro,
  CPF_CNPJ: item.fornecedor.pessoa.cpfCnpj,
  NIF: NIF,
  Nome_RazaoSocial: item.fornecedor.pessoa.nome,
  NomeRepresentanteEmpresa: item.nomeRepresentante,
  CPF_Representante_Empresa:item.cpfRepresentante,
  Tipo_Participante: participacao,
  Habilitado: Habilitado,
  Motivo_Inabilitacao:  Habilitado=='Não'?item.observacao:""
]);

  imprimir item
}

retornar fonte;