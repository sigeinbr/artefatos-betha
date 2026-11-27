//CONFIGURANDO OS PARAMETROS RECEBIDOS

p_entidade = parametros.p_entidade.selecionado.valor
p_ano = parametros.p_ano.valor
p_processo = parametros.p_processo.valor
p_item = parametros.p_item.valor?:"nulo"
p_fornecedor = parametros.p_fornecedor.valor?:"nulo"
p_organograma = parametros.p_organograma.selecionados.valor

filtroSaldo = "entidade.id = $p_entidade" 
filtroSaldo += " and contratacaoitem.contratacao.anoProcesso = $p_ano"
filtroSaldo += " and contratacaoitem.contratacao.numeroProcesso =  $p_processo" 

se(p_organograma) {
  filtroSaldo += " and organograma.numero in ('${p_organograma.join("', '")}')"
}
imprimir "filtro " + filtroSaldo
//CRIANDO ESQUEMA, PARA OS DADOS QUE SERÃO PASSADOS PARA O RELATÓRIO

esquema = [
  entidade: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  numProcesso: Esquema.caracter,
  item: Esquema.caracter,  
  fornecedor: Esquema.caracter,
  dadosFornecedor: Esquema.caracter,
  data: Esquema.caracter,
  material: Esquema.caracter,
  quantidadeSoli: Esquema.numero,
  quantidadeExec: Esquema.numero,
  vlrUnit: Esquema.numero,
  valorT: Esquema.numero,
  saldo: Esquema.numero,
  organograma: Esquema.caracter,
  sequencial: Esquema.caracter,
  numOrganograma: Esquema.caracter,
  qtdContratada : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

fonteSaldoitemcontratoorganograma = Dados.contratos.v1.saldoitemcontratoorganograma;
dadosSaldoitemcontratoorganograma = fonteSaldoitemcontratoorganograma.busca(criterio: filtroSaldo,campos: "contratacaoItem(contratacao(fornecedor(id,pessoa(id,nome,cpfCnpj,pessoaFisica(id))), dataAssinatura, numeroProcesso, anoProcesso, sequencial, entidade(nome, id), processoAdministrativo(id, numeroProcesso,dataProcesso)),numero, valorTotal, valorUnitarioPercentual, vlSolFornec, qtdSolFornec, material(descricao, id)), quantidadeSolicitada, quantidade, organograma(numero, descricao, nivel)")

percorrer (dadosSaldoitemcontratoorganograma) { itemSaldoitemcontratoorganograma ->
  idForne = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.fornecedor.id.toString()
  idMaterial = itemSaldoitemcontratoorganograma.contratacaoItem.material.id 
  numProc = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.numeroProcesso 
  anoProc = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.anoProcesso	
  nomeEntidade = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.entidade.nome 
  nomeForne = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.fornecedor.pessoa.nome 
  cnpjForne = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.fornecedor.pessoa.cpfCnpj 
  nOrganograma = itemSaldoitemcontratoorganograma.organograma.numero 
  dOrganograma =  itemSaldoitemcontratoorganograma.organograma.descricao
  itensOrganograma = itemSaldoitemcontratoorganograma.quantidade
  itemNumero = itemSaldoitemcontratoorganograma.contratacaoItem.numero 
  descMaterial = itemSaldoitemcontratoorganograma.contratacaoItem.material.descricao 
  qtdMaterial = itemSaldoitemcontratoorganograma.quantidade 
  qtdSolicitada = itemSaldoitemcontratoorganograma.quantidadeSolicitada 
  vlrItem = itemSaldoitemcontratoorganograma.contratacaoItem.valorUnitarioPercentual 
  vlrTotal = itemSaldoitemcontratoorganograma.contratacaoItem.valorTotal 
  sequencial = itemSaldoitemcontratoorganograma.contratacaoItem.contratacao.sequencial 
  qtdExecutada = itemSaldoitemcontratoorganograma.contratacaoItem.qtdSolFornec 
  saldoExecucao = (qtdMaterial) - (qtdSolicitada)    
  
  
  imprimir " nOrganograma $nOrganograma itemNumero $itemNumero Material $descMaterial Quantidade $qtdMaterial quantidadeExecutada $qtdSolicitada  saldoExecucao $saldoExecucao sequencial $sequencial $nomeForne"      
  
  se(idMaterial == p_item || p_item == "nulo"){
    se(p_fornecedor == idForne || p_fornecedor == "nulo"){
      fonte.inserirLinha ([
        entidade: nomeEntidade,
        anoProcesso: anoProc,
        numProcesso: numProc,
        item: itemNumero,
        fornecedor: nomeForne,
        dadosFornecedor: cnpjForne,
        material: descMaterial,
        quantidadeSoli: qtdSolicitada,
        quantidadeExec: qtdExecutada,
        vlrUnit: vlrItem,
        valorT: vlrTotal,
        saldo: saldoExecucao,
        organograma: dOrganograma,
        sequencial: sequencial,
        numOrganograma: nOrganograma,
        qtdContratada: qtdMaterial
      ])
    }
  }
}



retornar fonte;