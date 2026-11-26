idDepreciacao = parametros.idDepreciacao.valor;
idScript = parametros.idScript.valor;
depreciacaoBensDados = Dados.patrimonio.v1.depreciacaoBens;
filtro = "depreciacao.id = $idDepreciacao and bemValores.metodoDepreciacao.idScript = $idScript";
fields = "vlDepreciado, bem.bemValores(vlDepreciavel,taxaDepreciacaoAnual,dtInicioDepreciacao), depreciacao(mesAno)";
depreciacaoBens = depreciacaoBensDados.busca(criterio: filtro, campos: fields);
depreciacaoBensToSave = [];
contador = 0;

percorrer(depreciacaoBens){ 
  //CALCULANDO NÚMERO DE DIAS NO MÊS
  primeiroDiaMes = Datas.data(Numeros.numero(item.depreciacao.mesAno.direita(4)),Numeros.numero(item.depreciacao.mesAno.esquerda(2)),1)
  ultimoDiaMes = primeiroDiaMes + 1.mes - 1.dia
  diasMes = Datas.diferencaDias(primeiroDiaMes,ultimoDiaMes) + 1
  
  contador = contador + 1;	//CONTADOR PARA GARANTIR QUE SERÃO ATUALIZADOS NO MÁXIMO 100 BENS POR VEZ
  percAnual =  Numeros.arredonda(item.bem.bemValores.taxaDepreciacaoAnual,2);
  percMensal = percAnual/12
  percDiario = percMensal/diasMes
  valorDepreciado = 0
  
  //SE O EXERCÍCIO DA DEPRECIAÇÃO FOR O MESMO EXERCÍCIO DO INÍCIO DA DEPRECIAÇÃO DAQUELE BEM, É CALCULADO O VALOR DEPRECIADO CONFORME OS DIAS ATÉ O FIM DO MÊS
  //SE NÃO, A DEPRECIAÇÃO É FEITA COM BASE NO MÊS INTEIRO
  se(primeiroDiaMes.formatar("MM/yyyy") == item.bem.bemValores.dtInicioDepreciacao.formatar("MM/yyyy")){
  	diasAteFinal = Datas.diferencaDias(item.bem.bemValores.dtInicioDepreciacao,ultimoDiaMes) + 1
    
    valorDepreciado = Numeros.arredonda(item.bem.bemValores.vlDepreciavel * (percDiario/100) * diasAteFinal, 2)
  }senao{
  	valorDepreciado  = Numeros.arredonda(item.bem.bemValores.vlDepreciavel * (percMensal/100), 2)
  }
  
  se(valorDepreciado == 0.00){
    valorDepreciado = 0.01;
  }
  
  depreciacaoBem = [
    id: item.id,
    vlDepreciado: valorDepreciado
  ]
  depreciacaoBensToSave << depreciacaoBem;
  
  se(contador == 100){
    depreciacaoBensDados.atualizarDepreciacao(conteudo: depreciacaoBensToSave);
    contador = 0;
    depreciacaoBensToSave = [];
  }
}
se(depreciacaoBensToSave != []){
  depreciacaoBensDados.atualizarDepreciacao(conteudo: depreciacaoBensToSave);
}