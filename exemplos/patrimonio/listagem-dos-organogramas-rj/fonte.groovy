esquema = [
  nivel: Esquema.caracter,
  numero: Esquema.caracter,
  descricao: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
configOrg = parametros.configOrg.selecionado.valor;

//Busca na fonte
fonteOrganogramas = Dados.patrimonio.v1.organogramas;
dadosOrganogramas = fonteOrganogramas.busca(criterio: "configuracao.id = $configOrg", campos: "configuracao.mascara, numero, descricao, nivel", ordenacao: "numero")

percorrer (dadosOrganogramas) { org ->
  //Início da formatação da mascara
  indiceTexto = 0
  numeroMascara = []
  
  mascara = org.configuracao.mascara?:"##.###.#####"
  numero = org.numero;
  for(m in mascara){
    se(m=="#"){//Se é numero insere a lista
      numeroMascara << numero[indiceTexto];
      indiceTexto++;
    }senao{//Se não, pega o separador da máscara
      numeroMascara << m;
    }
  }
  numeroMascara = (""+numeroMascara).expressao(~/[\[\]\, ]/).substituirPor("")
  //Fim formatação
  
  fonte.inserirLinha([
    nivel: org.nivel,
    numero: Caracteres.repetir(" ",org.nivel*2)+numeroMascara,
    descricao: org.descricao
  ]);
}

retornar fonte;