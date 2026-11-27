util = importar('utilidades.gerais');

esquema = [
  dataAberturaEnvelope : Esquema.caracter,
  dataDaAta : Esquema.caracter,
  nomeAssinante : Esquema.caracter,
  cpfAssinante: Esquema.caracter,
  cargoAssinante : Esquema.caracter, 
  nomeModalidade : Esquema.caracter,
  numeroModalidade : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  tipoContratacao : Esquema.caracter,
  objeto : Esquema.caracter,
  entidade_cnpj : Esquema.caracter,
  entidade_rua : Esquema.caracter, 
  entidade_numero : Esquema.caracter,
  entidade_bairro : Esquema.caracter,
  entidade_cep : Esquema.caracter,
  entidade_cidade : Esquema.caracter,
  entidade_estado : Esquema.caracter,
  entidade_site : Esquema.caracter,
  entidade_email : Esquema.caracter,
  entidade_telefone : Esquema.caracter,
  formaEspecial : Esquema.caracter,
  anoLei : Esquema.inteiro,
  ehLote : Esquema.caracter,
  numeroLei : Esquema.inteiro,
  artigoLei : Esquema.inteiro,
  incisoLei : Esquema.caracter,
  formato_preco : Esquema.caracter,
  listaFornecedores: Esquema.lista(Esquema.objeto([
    fornecedorNome: Esquema.caracter,
    fornecedorCNPJCPF: Esquema.caracter,
    fornecedorNomeRepresentante: Esquema.caracter,
    fornecedorCPFRepresentante: Esquema.caracter,
    fornecedorItensListados : Esquema.caracter,
    fornecedorEspecificacoesItens : Esquema.lista(Esquema.objeto([
      itemCodigo: Esquema.caracter,
      itemLote : Esquema.caracter,
      itemEspecificacao : Esquema.caracter,
      itemRegistroANVISA: Esquema.caracter,
      itemUnidade: Esquema.caracter,
      itemMarca: Esquema.caracter,
      itemQuantidade : Esquema.caracter,
      itemValorUnitario : Esquema.numero,
      itemValorTotal : Esquema.numero,
      itemValorTotalFonte : Esquema.numero,
    ]))
  ]))
]

def fonteDinamica = Dados.dinamico.v2.novo(esquema)
fonteGruposAssinantes = Dados.compras.v1.gruposAssinantes;
fonteARP = Dados.compras.v1.atasregistropreco;
fonteARPI = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;
fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
fonteItensOcorrenciasAta = Dados.compras.v1.atasregistrosprecos.ocorrencias.itens;


paramEntidade = parametros.p_entidade.selecionado.valor;
p_ataAno      = parametros.p_ataAno.selecionado.valor;
pDecretoRegistroPreco = parametros.p_DecretoRegistroPreco.valor?:nulo;
pConsiderarOcorrencia = parametros.pConsiderarOcorrencia.selecionado.valor

criterioGeralAta = "entidade.id = $paramEntidade and id = $p_ataAno"

formataCPFCNPJ = {numero ->
  if ((numero.removeEspacos().length() > 0) || (numero == null)){
    numero = numero.replaceAll('^0123456789','')
    if (numero.tamanho() == 11){
      mascara = ~/(\d{3})(\d{3})(\d{3})(\d{2})/
      numero.replaceAll(mascara){ documento, a, b, c, d ->
        docFormatado = "${a}.${b}.${c}-${d}"
      }
    }else{
      mascara = ~/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/
      numero.replaceAll(mascara){ cnpj, a, b, c, d, e ->
        docFormatado = "${a}.${b}.${c}/${d}-${e}"
      } 
    }  
    retornar docFormatado
  }else{
    retornar ''
  }
}

ehLote = false
listaDados = []
listaItensFornecedor = []
listaNumeroItensFornecedor = []
listaVlrUnitarioItem = [];

camposARP = "entidade.id, numeroAta, dataAssinatura, objeto, dataAta, processoAdministrativo(formaJulgamento(formaEspecial), id, numeroProcesso, dataProcesso, formaContratacao(tipoContratacao,numeroSequencial,processoAdministrativo(numeroProcesso,dataProcesso), modalidade(modalidadeLegal))), processoAdministrativo(numeroProcesso), parametroExercicio(exercicio), entidade(cnpj, endereco, numero, bairro, cep, nomeMunicipio, nomeEstado, site, email, telefone ), fornecedor(id,pessoa(id, nome, cpfCnpj), responsavel(pessoa(nome, cpfCnpj))), processoAdministrativo(formaContratacao(fundamentacaoLegal(ano, lei, artigo, inciso)))"
fonteARP.busca(campos:camposARP, criterio:criterioGeralAta).each{
  formaEspecial = it.processoAdministrativo.formaJulgamento.formaEspecial;  
  ehPercentual = formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"];
  
  camposARPI = "id, ataRegistroPreco(id, valorTotalItens, quantidadeItens), valorTotal, valorUnitario, quantidade, descricaoMarca, processoAdministrativoItemGerado(id, numero,loteItem(id(processoAdministrativoLote(numeroLote, descricao))),configuracao(materialEspecificacao(id,codigoEspecificacao,descricao,unidadeMedida(nome)))), processoAdministrativoItem(id, material(codigoMaterial),valorTotal)"
  criterioARPI = "fornecedor.id = $it.fornecedor.id and entidade.id = $paramEntidade and numeroAta = $it.numeroAta and ataRegistroPreco.parametroExercicio.exercicio = ${it.parametroExercicio.exercicio}"
  ordenacaoARPI = "entidade.id,fornecedor.id, processoAdministrativoItemGerado.numero asc"
  
  fonteARPI.busca(campos:camposARPI, criterio:criterioARPI, ordenacao:ordenacaoARPI).each{ itensAta ->
    itemId = itensAta.id
    cancelado = false
    transferido = false
    valorUnitario = itensAta.valorUnitario
    valorTotal = itensAta.valorTotal
    
    if(pConsiderarOcorrencia.equals("S")){
      dadosItens = fonteItensOcorrenciasAta.busca(criterio: "numeroAta = $it.numeroAta and ataRegistroPrecoItem.parametroExercicio.exercicio = ${it.parametroExercicio.exercicio}", campos: "ataRegistroPrecoOcorrencia(tipoOcorrencia), ataRegistroPrecoItem(id), valorUnitarioNovo, quantidadeValorTransferido").each{ itemItens ->
        
        if(itemItens.ataRegistroPrecoItem.id == itemId){
          if(itemItens.ataRegistroPrecoOcorrencia.tipoOcorrencia.equals("CANCELAMENTO")){
            cancelado = true
          }else if(itemItens.ataRegistroPrecoOcorrencia.tipoOcorrencia.equals("ALTERACAO_PRECOS")){
            valorUnitario = itemItens.valorUnitarioNovo
            valorTotal = itemItens.valorTotal
          }else if(itemItens.ataRegistroPrecoOcorrencia.tipoOcorrencia.equals("TRANSF_PARA_OUTRA_ATA")){
            transferido = true
          }else{
            return
          }    
        }
      }
    }
    
    if(transferido){
      return
    }
    
    imprimir 'itensAta: ' + itensAta
    
    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - valorUnitario/100)) * valorTotal);
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){   		
      valorTotalPerc = ((1 + (valorUnitario/100)) * valorTotal);   
    }
    
    if(itensAta.processoAdministrativoItemGerado.loteItem.id.processoAdministrativoLote.numeroLote != 0){
      ehLote = true
    }

    fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    camposItens = "camposAdicionais(padrao(registroANVISA))"
    criterioItens = "participante.fornecedor.id = $it.fornecedor.id and item.configuracao.id = $itensAta.processoAdministrativoItem.id"
    
    dadosItens = fonteItens.busca(campos:camposItens, criterio:criterioItens, primeiro:true)
    imprimir "dadosItens: $dadosItens"
    
    listaNumeroItensFornecedor << (cancelado ? "${itensAta.processoAdministrativoItemGerado.numero}*" : "${itensAta.processoAdministrativoItemGerado.numero}")
    listaItensFornecedor << [ 
      itemCodigo : (cancelado ? "${itensAta.processoAdministrativoItemGerado.numero}*" : "${itensAta.processoAdministrativoItemGerado.numero}"),
      itemLote : itensAta.processoAdministrativoItemGerado.loteItem.id.processoAdministrativoLote.numeroLote,
      itemEspecificacao : itensAta.processoAdministrativoItemGerado.configuracao.materialEspecificacao.descricao,
      itemRegistroANVISA : dadosItens?.camposAdicionais?.padrao?.registroANVISA ? " - Registro ANVISA: $dadosItens.camposAdicionais.padrao.registroANVISA" : "",
      itemUnidade : itensAta.processoAdministrativoItemGerado.configuracao.materialEspecificacao.unidadeMedida.nome,
      itemMarca : itensAta.descricaoMarca,
      itemQuantidade : itensAta.quantidade,
      itemValorUnitario : valorUnitario,
      itemValorTotal : valorUnitario * itensAta.quantidade,
      itemValorTotalFonte : ehPercentual ? valorTotalPerc : valorTotal,
    ]
    
    listaVlrUnitarioItem << valorUnitario;
  }
  
  w_objeto = it.objeto
  w_data   = Datas.dia(it.dataAta) + " do mês de "+ Datas.nomeMes(it.dataAta) +" do ano de "+Datas.ano(it.dataAta)
  w_dataDaAta = Datas.dia(it.dataAssinatura) + " de "+ Datas.nomeMes(it.dataAssinatura) +" de "+Datas.ano(it.dataAssinatura)
  switch(it.processoAdministrativo.formaContratacao.modalidade.modalidadeLegal) {            
    case "CONVITE": 
    w_nomeModalidade = 'Convite';
    break; 
    case "TOMADA_PRECO": 
    w_nomeModalidade = 'Tomada de Preço	';
    break; 
    case "CONCORRENCIA": 
    w_nomeModalidade = 'Concorrência';
    break; 
    case "CONCURSO": 
    w_nomeModalidade = 'Concurso';
    break; 
    case "LEILAO": 
    w_nomeModalidade = 'Leilão';
    break; 
    case "PREGAO_PRESENCIAL": 
    w_nomeModalidade = 'Pregão Presencial';
    break; 
    case "PREGAO_ELETRONICO": 
    w_nomeModalidade = 'Pregão Eletrônico';
    break; 
    case "DISPENSA_LICITACAO": 
    w_nomeModalidade = 'Dispensa de Licitação';
    break; 
    case "INEXIGIBILIDADE": 
    w_nomeModalidade = 'Inexigibilidade de Licitação';
    break; 
    case "REGIME_DIFERENCIADO": 
    w_nomeModalidade = 'Regime Diferenciado de Contratação	';
    break; 
    case "OUTRO": 
    w_nomeModalidade = 'Outras Modalidades	';
    break; 
    case "CONCORRENCIA_ELETRONICA":
    w_nomeModalidade = 'Concorrência Eletrônica';
    break; 
    case "DISPENSA_ELETRONICA":
    w_nomeModalidade = 'Dispensa Eletrônica';
    break; 
    case "DIALOGO_COMPETITIVO":
    w_nomeModalidade = 'Diálogo Competitivo';
    break;
  } 
  switch(it.processoAdministrativo.formaContratacao.tipoContratacao) {            
    case "LICITACAO": 
    w_nomeModalidadeContratacao = 'Licitação';
    break; 
    case "CONTRATACAO_DIRETA": 
    w_nomeModalidadeContratacao = 'Contratação direta';
    break; 
    case "ADESAO_REGISTRO_PRECO": 
    w_nomeModalidadeContratacao = 'Registro de Preço';
    break; 
    case "CHAMADA_PUBLICA_CREDENCIAMENTO": 
    w_nomeModalidadeContratacao = 'Chamada pública';
    break;
  } 
  w_numeroModalidade = it.processoAdministrativo.numeroProcesso.toString()+'/'+it.processoAdministrativo.dataProcesso.ano().toString()
  w_numeroProcesso = it.processoAdministrativo.formaContratacao.numeroSequencial.toString()+'/'+it.processoAdministrativo.dataProcesso.ano().toString()
  def retornoFonte = [ 
    dataAberturaEnvelope : w_data,
    dataDaAta : w_dataDaAta, 
    nomeAssinante : retornaAssinante(it.entidade.id).nomeAssinante.join(','),
    cpfAssinante : retornaAssinante(it.entidade.id).cpfAssinante.join(','),
    cargoAssinante :  retornaAssinante(it.entidade.id).cargoAssinante.join(','),
    nomeModalidade : w_nomeModalidade,
    numeroModalidade : w_numeroModalidade,
    numeroProcesso : w_numeroProcesso,
    tipoContratacao : w_nomeModalidadeContratacao,
    objeto : w_objeto,
    ehLote : ehLote,
    entidade_cnpj : formataCPFCNPJ(it.entidade.cnpj),
    entidade_rua : it.entidade.endereco,
    entidade_numero : it.entidade.numero,
    entidade_bairro : it.entidade.bairro,
    entidade_cep : it.entidade.cep,
    entidade_cidade : it.entidade.nomeMunicipio,
    entidade_estado : it.entidade.nomeEstado,
    entidade_site : it.entidade.site,
    entidade_email : it.entidade.email,
    entidade_telefone : it.entidade.telefone,
    anoLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano?:nulo,
    numeroLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei?:nulo,
    artigoLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo?:nulo,
    incisoLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso?:"",
    listaFornecedores: [
      fornecedorNome: it.fornecedor.pessoa.nome,
      fornecedorCNPJCPF: formataCPFCNPJ(it.fornecedor.pessoa.cpfCnpj),          
      fornecedorNomeRepresentante: retornaParticipante(it.entidade.id,it.processoAdministrativo.numeroProcesso,it.processoAdministrativo.formaContratacao.processoAdministrativo.dataProcesso.ano(),it.fornecedor.pessoa.cpfCnpj).nome.join(",") ?: '',          
      fornecedorCPFRepresentante :  retornaParticipante(it.entidade.id, it.processoAdministrativo.numeroProcesso,it.processoAdministrativo.formaContratacao.processoAdministrativo.dataProcesso.ano(),it.fornecedor.pessoa.cpfCnpj).cpf.join(",") ?: '',
      fornecedorItensListados :  listaNumeroItensFornecedor.sort().join(", ")  ?: '',
      fornecedorEspecificacoesItens : listaItensFornecedor.each{it}.collect{it}
    ],
    formaEspecial : it.processoAdministrativo.formaJulgamento.formaEspecial
  ]						
  listaDados << retornoFonte;
}

//Funções reservadas
def retornaAssinante(entidade){
  dadosAssinantes = []
  dadosGruposAssinantes = fonteGruposAssinantes.busca(criterio: "grupoAssinatura.nome in ('Ata de registro de Preço','Ata de Registro de Preço') and entidades.id = $entidade",campos: "responsavel(cargo(nome), pessoa(nome, cpfCnpj))")
  if ((dadosGruposAssinantes.size() > 1) || (dadosGruposAssinantes.size() <= 0)){
    Notificacao.nova('Você não possuí uma Lista de Assinantes com a Descricão [ Ata de registro de Preço ], ou possuí mais de um assinantes nesta entidade nesta mesma lista, favor verificar em [ Administrando >> Pessoas >> Grupos de assinantes ]')
    suspender 'Você não possuí uma Lista de Assinantes com a Descricão [ Ata de registro de Preço ], ou possuí mais de um assinantes nesta entidade nesta mesma lista, favor verificar em [ Administrando >> Pessoas >> Grupos de assinantes ]'
  }else{
    dadosAssinantes << [ nomeAssinante : dadosGruposAssinantes[0].responsavel.pessoa.nome,
                        cpfAssinante : formataCPFCNPJ(dadosGruposAssinantes[0].responsavel.pessoa.cpfCnpj),
                        cargoAssinante : dadosGruposAssinantes[0].responsavel.cargo.nome ] 
    retornar dadosAssinantes
  }
}

def retornaParticipante(codEnt, numeroProcesso, exercicio, cnpj){
  listaRepresentantes = []
  filtroParticipantes = "processoAdministrativo.numeroProcesso = $numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $exercicio and fornecedor.pessoa.cpfCnpj like '$cnpj' and entidade.id = $codEnt"
  dadosParticipantes = fonteParticipantes.busca(criterio: filtroParticipantes,campos: "nomeRepresentante, cpfRepresentante")
  dadosParticipantes.each{
    listaRepresentantes << [
      nome : it.nomeRepresentante, 
      cpf  : formataCPFCNPJ(it.cpfRepresentante)
    ]}
  retornar listaRepresentantes
}


if (listaDados.size() <= 0){
  Notificacao.nova('Os filtros informados não retornaram nenhuma informação! Favor rever os filtros! ').para(usuario.id).enviar()
  suspender "Os filtros informados não retornaram nenhuma informação! Favor rever os filtros! " 
} else {
  formatoVlrUnitarioItem = util.geraFormatoDecimal(listaNumeros: listaVlrUnitarioItem, qtdDecimalPadrao: 2);
  
  listaDados.eachWithIndex{it,idx->
    listaDados[idx] += [
      formato_preco: formatoVlrUnitarioItem
    ];
    fonteDinamica.inserirLinha(listaDados[idx]);  
  }	
}

retornar(fonteDinamica)