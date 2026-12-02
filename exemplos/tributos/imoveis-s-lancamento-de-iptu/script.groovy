arquivo = Arquivo.novo('ImoveisSemLançamento.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("Código do Imóvel")
arquivo.escrever("Inscrição imobiliária")
arquivo.escrever("Código do Responsável")
arquivo.escrever("Nome Responsável")
arquivo.novaLinha()

p_ano = parametros.ano.valor;

dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: "situacao != 'DESATIVADO' and codigo >= 70000 and codigo <= 70200")

percorrer (dadosImoveis) { itemImoveis ->  
  
  verifica =  Dados.tributos.v2.lancamentos.busca(criterio: "imovel.id = $itemImoveis.id and simulado = 'NAO' and ano = $p_ano and idCreditoTributario = 110661",primeiro:true)?:'NULO'
  
  se(verifica=='NULO'){
    arquivo.escrever(itemImoveis.codigo)
    arquivo.escrever(itemImoveis.inscricaoImobiliariaFormatada)
    arquivo.escrever(itemImoveis.responsavel.codigo)
    arquivo.escrever(itemImoveis.responsavel.nome)
    arquivo.novaLinha()    
    imprimir itemImoveis
  }
}
Resultado.arquivo(arquivo);

