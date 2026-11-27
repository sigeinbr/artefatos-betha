p_arquivoExp = parametros.p_arquivoExp?.valor?:nulo;
delimitador = ";"

fonteMateriais = Dados.compras.v1.materiais;
criterio = "ativo = true"
dadosMateriais = fonteMateriais.busca(criterio: criterio, campos: "codigoMaterial", primeiro:true, ordenacao: "codigoMaterial desc")

codigoMaterialNovo = dadosMateriais.codigoMaterial + 1

contadorLinha = 0;
dadosArquivo = Arquivo.ler(p_arquivoExp, "txt", [encoding: 'iso-8859-1']);
imprimir "Iniciando leitura de arquivo .exp:";

percorrer(enquanto: {dadosArquivo.contemProximaLinha()}){ 
  camposArquivo = dadosArquivo.lerLinha().dividir(~/\$delimitador/);
  imprimir "---"
  imprimir "--- Linha ${++contadorLinha} | $camposArquivo";
  se(camposArquivo == []){
    imprimir "Linha desconsiderada devido a conteúdo inválido."
    continuar();  
  }
  
  conteudo = [
    
    //id: 0,
    descricao: "${camposArquivo[0]}",
    //descricao: "teste PEDRO SOUZA",
    tipoMaterial: [
      valor: "${camposArquivo[1]}",
      //valor: "MATERIAL",
      descricao: "${camposArquivo[1]}"
    ],
    classificacao: [
      valor: "${camposArquivo[2]}",
      descricao: "${camposArquivo[2]}"
    ],
    ativo: true,
    //dataInativacao: null,
    estocavel: false,
    unidadeCompra: [
      id: 20247
    ],
    unidadeEstoque: [
      id: 20247
    ],
    classe: [
      id: 63827
    ],
    grupo: [
      id: 12479
    ],
    tipoCombustivel: [
      valor: "NAO_APLICA",
      descricao: "NAO_APLICA"
    ],
    especificacoes: [
      [
        //id: 0,
        descricao: "${camposArquivo[3]}",
        nome: "${camposArquivo[3]}",
        unidadeMedida: [
          id: 20247
        ],
        codigoEspecificacao: 1
      ]
    ],
    codigoMaterial: codigoMaterialNovo
  ]
  imprimir conteudo
  
  url = "https://services.compras.betha.cloud/compras-services/api/materiais"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = requisicao.POST(JSON.escrever(conteudo), Http.JSON);
  //requisicao.imprimir()
  if(requisicao.sucesso()){
    imprimir "Material inserido com sucesso: " + requisicao.conteudo()
  }else{
    imprimir "Erro ao inserir o material: ${requisicao.conteudo()}"
  }
}