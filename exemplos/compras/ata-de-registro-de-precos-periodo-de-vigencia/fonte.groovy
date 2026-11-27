esquema = [
  numeroAnoAta: Esquema.caracter,
  dataAta: Esquema.caracter,
  numeroAnoProc:  Esquema.caracter,
  numeroAnoLicit: Esquema.caracter,
  modalidade: Esquema.caracter,
  docFornecedor: Esquema.caracter,
  objeto: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  dataVencimento: Esquema.caracter,
  situacao:  Esquema.caracter,
  ocorrencia:  Esquema.caracter,
  valor:  Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//PARÂMETROS USADOS PELO RELATÓRIO
pEntidade =  parametros.pEntidade.selecionado.valor?:nulo;
idAta = parametros.idAta.selecionado?.valor?:nulo;
dtInicialAta = parametros.dtInicialAta.valor;
dtFinalAta = parametros.dtFinalAta.valor;
dtInicioVig = parametros.dtInicioVig.valor;
dtFinalVig = parametros.dtFinalVig.valor;
pSituacao = parametros.pSituacao.selecionado?.valor?:"";


//Formatação de datas
se(dtInicialAta) {
  dtIniAta = Datas.data(dtInicialAta.ano, dtInicialAta.mes, dtInicialAta.dia).formatar('yyyy-MM-dd');
} 

se(dtFinalAta){
  dtFimAta = Datas.data(dtFinalAta.ano, dtFinalAta.mes, dtFinalAta.dia).formatar('yyyy-MM-dd');
} 

se(dtInicioVig) {
  dtIniVig = Datas.data(dtInicioVig.ano, dtInicioVig.mes, dtInicioVig.dia).formatar('yyyy-MM-dd');
}

se(dtFinalVig){
  dtFimVig = Datas.data(dtFinalVig.ano, dtFinalVig.mes, dtFinalVig.dia).formatar('yyyy-MM-dd');
} 

// Configura as variáveis advindas de parâmetros de seleção múltipla
se(pEntidade) { 
  pEntidade = ("" + pEntidade).expressao(~/[\[\]]/).substituirPor(""); 
}

se(idAta) { 
  idAta = ("" + idAta).expressao(~/[\[\]]/).substituirPor(""); 
}

//FORMATAR CPF/CNPJ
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

//CONFIGURAR OS PARAMETROS OPCIONAIS
filtroAtasRegistro = []

if(pEntidade) {
  filtroAtasRegistro << "entidade.id = $pEntidade";
}

if(idAta){
  filtroAtasRegistro << "id = $idAta";
}

if(dtInicialAta){
  if(dtFinalAta){
    filtroAtasRegistro << "dataAta >= $dtIniAta and dataAta <= $dtFimAta";
  }
}

if(dtInicioVig){
  filtroAtasRegistro << "dataAssinatura >= $dtIniVig";
}

if(dtFinalVig){  
  filtroAtasRegistro << "((dataNovoVencimento is null and dataVencimento <= $dtFimVig) or (dataNovoVencimento is not null and dataNovoVencimento <= $dtFimVig))"
}

if (pSituacao == 'V'){
  filtroAtasRegistro << " (((dataNovoVencimento is null and dataVencimento >= ${Datas.hoje().formatar('yyyy-MM-dd')}) or (dataNovoVencimento is not null and dataNovoVencimento >= ${Datas.hoje().formatar('yyyy-MM-dd')})) and situacao = 'ANDAMENTO')"   
}

if (pSituacao == 'E'){
  filtroAtasRegistro << " ((dataNovoVencimento is null and dataVencimento < ${Datas.hoje().formatar('yyyy-MM-dd')}) or (dataNovoVencimento is not null and dataNovoVencimento < ${Datas.hoje().formatar('yyyy-MM-dd')}) or situacao != 'ANDAMENTO')"   
}

filtroAtasRp = filtroAtasRegistro.join(' and ')

mapAtas = [:]
listAtas = []
imprimir "filtroAtasRp: " + filtroAtasRp

camposAtasRp = "id, dataVencimento, dataNovoVencimento, numeroAta, dataAta, dataAssinatura, parametroExercicio(exercicio), processoAdministrativo(numeroProcesso, dataProcesso, parametroExercicio(exercicio), formaContratacao(numeroSequencial, anoSequencial, modalidade(descricao))), fornecedor(pessoa(nome,cpfCnpj)), objeto, situacao"

dadosAtaRegistroPreco = Dados.compras.v1.atasregistropreco.busca(criterio: filtroAtasRp, campos: camposAtasRp).each{ atasregistropreco ->
  
  if ((atasregistropreco.dataVencimento >= Datas.hoje() || (atasregistropreco.dataNovoVencimento && atasregistropreco.dataNovoVencimento >= Datas.hoje())) && atasregistropreco.situacao != 'CANCELADA' && atasregistropreco.situacao != 'REVOGADA'){
    situacaoAta = "Vigente"
  }else{
    (atasregistropreco.situacao == 'CANCELADA' && atasregistropreco.situacao == 'REVOGADA')  
    situacaoAta = "Encerrada"
  }
  
  if(atasregistropreco.situacao == 'CANCELADA'){
    ocorrenciaAta = "Cancelamento"
  }else if (atasregistropreco.situacao == 'REVOGADA'){
    ocorrenciaAta = "Revogação"
  }else{
    ocorrenciaAta = ""
  }
  
  chave = atasregistropreco.id
  
  listAtas << [
    numeroAta: atasregistropreco.numeroAta, 
    exercicioAta: atasregistropreco.parametroExercicio.exercicio,
    entidadeAta: atasregistropreco.entidade.id
  ]
  
  mapAtas[chave] = [
    situacao:  situacaoAta,
    numeroAnoAta: atasregistropreco.numeroAta + "/" + atasregistropreco.parametroExercicio.exercicio,
    ocorrencia: ocorrenciaAta,
    dataAta: atasregistropreco.dataAta.formatar('dd/MM/yyy'),
    numeroAnoProc: atasregistropreco.processoAdministrativo.numeroProcesso + "/" + atasregistropreco.processoAdministrativo.parametroExercicio.exercicio,
    numeroAnoLicit: atasregistropreco.processoAdministrativo.formaContratacao.numeroSequencial + "/" +  atasregistropreco.processoAdministrativo.formaContratacao.anoSequencial,
    modalidade: atasregistropreco.processoAdministrativo.formaContratacao.modalidade.descricao,
    docFornecedor: atasregistropreco.fornecedor.pessoa.nome + "(" + formataCPFCNPJ(atasregistropreco.fornecedor.pessoa.cpfCnpj) + ")",
    objeto: atasregistropreco.objeto,
    dataAssinatura: atasregistropreco.dataAssinatura.formatar('dd/MM/yyy'),
    dataVencimento: atasregistropreco.dataNovoVencimento.ano != 1800 ? atasregistropreco.dataNovoVencimento.formatar('dd/MM/yyy') : atasregistropreco.dataVencimento.formatar('dd/MM/yyy'),
    valor: 0
  ]
}

listAtas.each{ ata ->
  
  fonteAtasregistroprecoitem = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;
  
  dadosAtasregistroprecoitem = fonteAtasregistroprecoitem.busca(criterio: "numeroAta = ${ata.numeroAta} and ataRegistroPreco.parametroExercicio.exercicio = ${ata.exercicioAta} and entidade.id = ${ata.entidadeAta}", campos: "ataRegistroPreco(id), valorUnitario, quantidade, valorUnitarioNovo, quantidadeCanceladaRevogada").each{ itemAtas ->
    
    chave = itemAtas.ataRegistroPreco.id 
    
    valor = itemAtas.valorUnitarioNovo != 0 ? itemAtas.valorUnitarioNovo * (itemAtas.quantidade - itemAtas.quantidadeCanceladaRevogada) : 
    itemAtas.valorUnitario * (itemAtas.quantidade - itemAtas.quantidadeCanceladaRevogada)

    if(itemAtas.valorUnitarioNovo != 0){
      ocorrenciaAta = "Alteração de preços"
    }else{
      ocorrenciaAta = ""
    }
    
    mapAtas[chave]['valor'] += valor
    
    if(ocorrenciaAta != ""){
      mapAtas[chave]['ocorrencia'] = mapAtas[chave].ocorrencia != "" ? mapAtas[chave].ocorrencia + ", " + ocorrenciaAta : ocorrenciaAta
    }
  }
}

mapAtas.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;