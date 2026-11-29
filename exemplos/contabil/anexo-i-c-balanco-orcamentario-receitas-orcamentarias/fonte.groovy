anexoIC = importar('componente.dca.anexo.ic_2018');

// array de assinturas
listaAssinaturas = [];
// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
    listaAssinaturas = []
    // verifica se temos assintura no parâmetro
    if (codigoAssinatura != null){
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
    }else{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
    }
//  imprimir "criteriosAssinantes : " + criteriosAssinantes
    // acessa fonte de assintura
    camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
    ordenacaoAssinantes = "assinante.ordem asc";
    assinantes = Dados.contabilidade
            .v1
            .assinatura
            .busca(criterio: criteriosAssinantes,
                    campos: camposAssinantes,
                    ordenacao: ordenacaoAssinantes);

    for(a in assinantes) {
        listaAssinaturas << [
                nome: a.assinante.nome,
                cpf: a.assinante.cpfFormatado,
                funcao: a.assinante.funcao,
                complemento: a.assinante.complemento
        ];
    }
  imprimir "listaAssinaturas 1 : " + listaAssinaturas
    return listaAssinaturas
}

// Criando o Esquema da Fonte Dinamica
camposDinamicos = [ 
  naturezaOrdem: Esquema.inteiro,
  naturezaDaReceita: Esquema.caracter,
  descricaoNaturezaDaReceita: Esquema.caracter,
  nivelNaturezaDaReceita: Esquema.caracter,
  valorReceitaBruta: Esquema.numero,
  valorDeducoesTransferencias: Esquema.numero,
  valorDeducoesFUNDEB: Esquema.numero,
  valorDeducoesOutras: Esquema.numero,
  listaAssinaturas: Esquema.lista(
                Esquema.objeto([
                        nome: Esquema.caracter,
                        cpf: Esquema.caracter,
                        funcao: Esquema.caracter,
                        complemento: Esquema.caracter
                ]))
]

fonte = Dados.dinamico.v2.novo(camposDinamicos);


//parametros
exercicio = parametros.exercicio?.valor?:nulo;
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidades?.valor?:nulo;
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
imprimir "codigoAssinatura : $codigoAssinatura"

listaAssinaturas = geraAssinatura(codigoAssinatura)  // chama função que gera a assintura dos relatórios
imprimir "Assinaturas : " + listaAssinaturas

listaEntidade = [];
// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "natureza.id,id"
criterioEntidades = "";

if(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}else{
  criterioEntidades = "id > 0 ";
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id;
}

entidades = "";
entidades = Caracteres.esquerda(""+listaEntidade,500)
entidades = Caracteres.substituir(entidades,"]", "");
entidades = Caracteres.substituir(entidades,"[", "");

listaDadosAnexoIC = anexoIC.componenteAnexoIC(entidades, exercicio);


formataReceita = {campo ->
  campoFormatado = "";
    campoFormatado = campo.subTexto(0,1) + "."; 
    campoFormatado += campo.subTexto(1,1) + "."; 
    campoFormatado += campo.subTexto(2,1) + ".";
    campoFormatado += campo.subTexto(3,1) + ".";
    campoFormatado += campo.subTexto(4,2) + ".";
    campoFormatado += campo.subTexto(6,1) + ".";
    campoFormatado += campo.subTexto(7,1);      
  retornar campoFormatado
  }


percorrer(listaDadosAnexoIC){ dadosAnexoIC ->
  natureza = dadosAnexoIC.naturezaDaReceita.subTexto(0,8);
  naturezaOrdem = Integer.valueOf(natureza);
  naturezaDaReceita = formataReceita(natureza);
  descricaoNaturezaDaReceita = dadosAnexoIC.descricaoNaturezaDaReceita;
  nivelNaturezaDaReceita = dadosAnexoIC.nivelNaturezaDaReceita;
  valorReceitaBruta = dadosAnexoIC.valorReceitaBruta;
  valorDeducoesTransferencias = dadosAnexoIC.valorDeducoesTransferencias;
  valorDeducoesFUNDEB = dadosAnexoIC.valorDeducoesFUNDEB;
  valorDeducoesOutras = dadosAnexoIC.valorDeducoesOutras;
  
  fonte.inserirLinha([
    naturezaOrdem:naturezaOrdem,
    naturezaDaReceita: naturezaDaReceita,
    descricaoNaturezaDaReceita: descricaoNaturezaDaReceita,
    nivelNaturezaDaReceita: nivelNaturezaDaReceita,
    valorReceitaBruta: valorReceitaBruta,
    valorDeducoesTransferencias: valorDeducoesTransferencias,
    valorDeducoesFUNDEB: valorDeducoesFUNDEB,
    valorDeducoesOutras: valorDeducoesOutras,
    listaAssinaturas: listaAssinaturas    
  ]);
  
}
retornar fonte;