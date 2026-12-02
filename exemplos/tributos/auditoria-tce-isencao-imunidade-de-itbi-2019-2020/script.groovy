arquivo = Arquivo.novo('ImunidadeITBI.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

arquivo.escrever("Nº do processo administrativo")
arquivo.escrever("Inscrição imobiliária ")
arquivo.escrever("Exercicio")
arquivo.escrever("Natureza da Atividade")
arquivo.escrever("Fundamentação Legal"+Caracteres.repetir(" ",350)) 
arquivo.novaLinha()

dadosCreditosReceitas = Dados.tributos.v2.manutencoesCalculos.creditosReceitas.busca(campos: "id, manutencaoCalculo(id),vinculoCreditoComReceita.idReceita").findAll{it.vinculoCreditoComReceita.idReceita == "  >>  INSIRA AQUI O idReceita DE ITBI QUE ESTÁ NA FONTE manutencoesCalculos.creditosReceitas  <<  "}

percorrer (dadosCreditosReceitas) { itemCreditosReceitas -> 
  
  dadosManutencoesCalculos = Dados.tributos.v2.manutencoesCalculos.busca(campos: "id, idManutencoesCalculos",criterio: "id = $itemCreditosReceitas.manutencaoCalculo.id and situacao = 'DEFERIDO' and ( tipoSolicitacao = 'IMUNIDADE' or tipoSolicitacao = 'ISENCAO') and anoRequerimento in (2019,2020,2021,2022)")  
  percorrer (dadosManutencoesCalculos) { itemManutencoesCalculos ->
    
    idReferente = Dados.tributos.v2.manutencoesCalculos.lancamentos.busca(parametros:["idManutencaoCalculo":itemManutencoesCalculos.id],primeiro:true).referente.id
    
    inscImob = Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio: "transferenciaImovel.id = $idReferente",campos: "id,imovel(inscricaoImobiliariaFormatada)",primeiro:true).imovel.inscricaoImobiliariaFormatada
    
    natureza = Dados.tributos.v2.contribuintes.busca(criterio:"id = $itemManutencoesCalculos.requerente.id", campos: "pessoaJuridica(naturezaJuridica(descricao))",primeiro:true).pessoaJuridica?.naturezaJuridica?.descricao?:"Pessoa Física"
    
    imprimir itemManutencoesCalculos
    imprimir idReferente
    imprimir itemManutencoesCalculos.numeroProcesso
    imprimir inscImob
    imprimir itemManutencoesCalculos.anoRequerimento
    imprimir natureza
    imprimir itemManutencoesCalculos.justificativa
    
    
    arquivo.escrever(itemManutencoesCalculos.numeroProcesso)
    arquivo.escrever(inscImob)
    arquivo.escrever(itemManutencoesCalculos.anoRequerimento)
    arquivo.escrever(natureza)
    arquivo.escrever(itemManutencoesCalculos.justificativa) 
    arquivo.novaLinha() 
  }
}    
Resultado.arquivo(arquivo);