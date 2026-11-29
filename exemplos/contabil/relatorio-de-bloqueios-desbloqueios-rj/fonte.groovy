
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Gera a definição da fonte de dados dinâmica
esquema = [ entidadeNome: Esquema.caracter,
            totalBloqueios: Esquema.numero,
            totalDesbloqueios: Esquema.numero,
            listaBloqueios: Esquema.objeto([ idBloqueio: Esquema.inteiro,
                                             processoAdministrativoBloqueio: Esquema.caracter,
                                             dataBloqueio: Esquema.caracter,
                                             numeroDespesaBloqueio: Esquema.caracter,
                                             funcionalBloqueio: Esquema.caracter,
                                             naturezaDespesaBloqueio: Esquema.caracter,
                                             tipoBloqueio: Esquema.caracter,
                                             finalidadeBloqueio: Esquema.caracter,
                                             numeroRecursoBloqueio: Esquema.caracter,
                                             descricaoRecursoBloqueio: Esquema.caracter,
                                             valorRecursoBloqueio: Esquema.numero,
                                             valorBloqueio: Esquema.numero,
                                             demonstrarRecurso: Esquema.caracter ]),
            listaDesbloqueios: Esquema.objeto([ idBloqueio: Esquema.inteiro,
                                                idDesbloqueio: Esquema.inteiro,
                                                processoAdministrativoBloqueio: Esquema.caracter,
                                                dataDesbloqueio: Esquema.caracter,
                                                numeroDespesaBloqueio: Esquema.caracter,
                                                funcionalBloqueio: Esquema.caracter,
                                                naturezaDespesaBloqueio: Esquema.caracter,
                                                tipoBloqueio: Esquema.caracter,
                                                finalidadeDesbloqueio: Esquema.caracter,
                                                numeroRecursoDesbloqueio: Esquema.caracter,
                                                descricaoRecursoDesbloqueio: Esquema.caracter,
                                                valorRecursoDesbloqueio: Esquema.numero,
                                                valorDesbloqueio: Esquema.numero,
                                                demonstrarRecurso: Esquema.caracter ]),
            listaAssinaturas: Esquema.lista(
                          Esquema.objeto([
                                  nome: Esquema.caracter,
                                  cpf: Esquema.caracter,
                                  funcao: Esquema.caracter,
                                  complemento: Esquema.caracter
                          ]))
          ];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
entidade          = parametros.entidade.valor?:nulo;
exercicio         = parametros.exercicio.valor;
data_inicial      = parametros.data_inicial?.valor?:nulo;
data_final        = parametros.data_final?.valor?:nulo;
demonstrarRecurso = parametros.demonstrarRecurso?.valor?:nulo;
recurso           = parametros.recurso?.valor?:nulo;
numeroDespesa     = parametros.numeroDespesa?.valor?:nulo;
organograma       = parametros.organograma?.selecionados.valor?:nulo;
programa          = parametros.programa?.selecionados?.valor?:nulo;
acao              = parametros.acao?.selecionados?.valor?:nulo;
tipo              = parametros.tipo?.valor?:nulo;
// assinatura
codigoAssinatura  = parametros.assinatura?.valor?:null;


/* INICIO DAS ASSINATURAS*/
 // chama função utilitária que gera a assintura dos relatórios
 listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura) 

/* FIM DAS ASSINATURAS */

exercicio = Datas.ano(data_final)

data_inicial = data_inicial.format("yyyy-MM-dd");
data_final = data_final.format("yyyy-MM-dd");


imprimir "\n Parametros:\n entidade: $entidade \n data_inicial: $data_inicial \n data_final: $data_final \n numeroDespesa: $numeroDespesa"
imprimir " organograma: $organograma \n programa: $programa \n acao: $acao \n tipo: $tipo \n exercicio: $exercicio \n demonstrarRecurso: $demonstrarRecurso \n"


// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);


/*variaveis*/
entidadeNome = ""
totalBloqueios = 0.0
totalDesbloqueios = 0.0
mapaBloqueios = [:]
mapaDesbloqueios = [:]
listaBloqueios = []
listaDesbloqueios = []

// BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS
  camposRecBloqueios = "bloqueio(id, situacao, data, valor, finalidade), bloqueio.processoAdministrativo(numeroProcesso, anoProcesso), bloqueio.despesa(numero),"
               .concat(" bloqueio.despesa.funcao(numero), bloqueio.despesa.subfuncao(numero), bloqueio.despesa.programa(numero), bloqueio.despesa.acao(numero),")
               .concat(" bloqueio.despesa.natureza(numero), bloqueio.tipo.tipoBloqueio(descricao), recursoVinculo.valor, recursoVinculo.recurso(id, numero, descricao),")
               .concat(" bloqueio.entidade(id,nome), bloqueio.estadoCadastro.estado")

  criteriosRecBloqueios = "bloqueio.estadoCadastro.prontoOuEmConversao = true and bloqueio.entidade.id in ($entidade) and bloqueio.data >= $data_inicial and bloqueio.data <= $data_final"

  // Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
    if(recurso) { 
      recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecBloqueios += " and recursoVinculo.recurso.id in ($recurso)"; 
    }

  // Adiciona o filtros opcional de numero da despesa, caso inseridos pelo usuario
    if(numeroDespesa){
      numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
      criteriosRecBloqueios += " and bloqueio.despesa.numero in ($numeroDespesa)";
    }

  // Adiciona o filtros opcional de organograma, caso inseridos pelo usuario
    if(organograma){
      organograma = ("" + organograma).expressao(~/[\[\]\"]/).substituirPor("");
      criteriosRecBloqueios += " and bloqueio.despesa.organograma.id in ($organograma)"
    }

  // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
    if(programa){
      programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecBloqueios += " and bloqueio.despesa.programa.id in ($programa)";
    }

  // Adiciona o filtros opcional de acao, caso inseridos pelo usuario
    if(acao){
      acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecBloqueios += " and bloqueio.despesa.acao.id in ($acao)";
    }

  // Adiciona o filtros opcional de tipo de bloqueio, caso inseridos pelo usuario
    if(tipo){
      tipo = ("" + tipo).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecBloqueios += " and bloqueio.tipo.id in ($tipo)";
    }


  imprimir "criteriosRecBloqueios: [$criteriosRecBloqueios] \n"

  fonteRecBloqueios = Dados.contabilidade.v1.recursos.bloqueios;

  dadosRecBloqueios = fonteRecBloqueios.busca(criterio: criteriosRecBloqueios,
                                              campos: camposRecBloqueios,
                                              ordenacao: "bloqueio.data, bloqueio.id")

  percorrer(dadosRecBloqueios){ itemRecBloqueios ->
        
    valorBloqueio = 0.0
    
    entidadeNome = itemRecBloqueios.bloqueio.entidade.nome
    
    idBloqueio = itemRecBloqueios.bloqueio.id
    
      if(itemRecBloqueios.bloqueio.processoAdministrativo.numeroProcesso){
         processoAdministrativoBloqueio = itemRecBloqueios.bloqueio.processoAdministrativo.numeroProcesso + "/" + itemRecBloqueios.bloqueio.processoAdministrativo.anoProcesso
      }else{
         processoAdministrativoBloqueio = ""
      }
    
    dataBloqueio = itemRecBloqueios.bloqueio.data.format("dd/MM/yy")
    
    numeroDespesaBloqueio = itemRecBloqueios.bloqueio.despesa.numero
    
    funcionalBloqueio = String.format("%02d", itemRecBloqueios.bloqueio.despesa.funcao.numero) + "." 
    funcionalBloqueio += String.format("%03d", itemRecBloqueios.bloqueio.despesa.subfuncao.numero) + "."
    funcionalBloqueio += itemRecBloqueios.bloqueio.despesa.programa.numero + "."
    funcionalBloqueio += String.format("%04d", itemRecBloqueios.bloqueio.despesa.acao.numero.toInteger())
    
    naturezaDespesaBloqueio = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemRecBloqueios.bloqueio.despesa.natureza.numero)
    
    tipoBloqueio = itemRecBloqueios.bloqueio.tipo.tipoBloqueio.descricao
    
      if(itemRecBloqueios.bloqueio.finalidade){
        finalidadeBloqueio = itemRecBloqueios.bloqueio.finalidade
      }else{
        finalidadeBloqueio = "Sem Finalidade"
      }
    
    numeroRecursoBloqueio = utilitarios.formatarCampo(mascaraRecurso, itemRecBloqueios.recursoVinculo.recurso.numero)
      
    descricaoRecursoBloqueio = itemRecBloqueios.recursoVinculo.recurso.descricao
    
    valorRecursoBloqueio = itemRecBloqueios.recursoVinculo.valor
    
    
    chaveMapaB = [ idBloqueio: idBloqueio,
                   dataBloqueio: dataBloqueio,
                   numeroDespesaBloqueio: numeroDespesaBloqueio,
                   tipoBloqueio: tipoBloqueio ]
        
    if(mapaBloqueios[chaveMapaB]){
        mapaBloqueios[chaveMapaB] = [ processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                      funcionalBloqueio: funcionalBloqueio,
                                      naturezaDespesaBloqueio: naturezaDespesaBloqueio,
                                      finalidadeBloqueio: finalidadeBloqueio,
                                      numeroRecursoBloqueio: numeroRecursoBloqueio,
                                      descricaoRecursoBloqueio: descricaoRecursoBloqueio,
                                      valorRecursoBloqueio: valorRecursoBloqueio,
                                      valorBloqueio: mapaBloqueios[chaveMapaB].valorBloqueio + valorRecursoBloqueio ]
    }else{
      mapaBloqueios[chaveMapaB] = [ processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                    funcionalBloqueio: funcionalBloqueio,
                                    naturezaDespesaBloqueio: naturezaDespesaBloqueio,
                                    finalidadeBloqueio: finalidadeBloqueio,
                                    numeroRecursoBloqueio: numeroRecursoBloqueio,
                                    descricaoRecursoBloqueio: descricaoRecursoBloqueio,
                                    valorRecursoBloqueio: valorRecursoBloqueio,
                                    valorBloqueio: valorRecursoBloqueio ]
    }
    
  } // FIM DA BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS


// BUSCA NA FONTE DE DADOS DOS RECURSOS.DESBLOQUEIOS
  camposRecDesbloqueios = "desbloqueio(id, data, valor, finalidade), desbloqueio.bloqueio(id, data, finalidade, valor), desbloqueio.bloqueio.despesa(id, numero),"
                  .concat(" desbloqueio.bloqueio.despesa.programa(id, numero), desbloqueio.bloqueio.despesa.acao(id, numero),")
                  .concat(" desbloqueio.bloqueio.despesa.funcao(id, numero), desbloqueio.bloqueio.despesa.subfuncao(id, numero),")
                  .concat(" desbloqueio.bloqueio.despesa.natureza(id, numero), desbloqueio.bloqueio.processoAdministrativo(numeroProcesso, anoProcesso),")
                  .concat(" desbloqueio.entidade(id, nome), recursoVinculo(id, valor), recursoVinculo.recurso(id, numero, descricao),")
                  .concat(" desbloqueio.bloqueio.tipo.tipoBloqueio(id, descricao), desbloqueio.estadoCadastro.estado")


  criteriosRecDesbloqueios = "desbloqueio.estadoCadastro.prontoOuEmConversao = true and desbloqueio.entidade.id in ($entidade) and desbloqueio.data >= $data_inicial and desbloqueio.data <= $data_final"

    // Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
    if(recurso) { 
      recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecDesbloqueios += " and recursoVinculo.recurso.id in ($recurso)"; 
    }

  // Adiciona o filtros opcional de numero da despesa, caso inseridos pelo usuario
    if(numeroDespesa){
      numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
      criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.numero in ($numeroDespesa)";
    }

  // Adiciona o filtros opcional de organograma, caso inseridos pelo usuario
    if(organograma){
      organograma = ("" + organograma).expressao(~/[\[\]\"]/).substituirPor("");
      criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.organograma.id in ($organograma)"
    }

  // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
    if(programa){
      programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.programa.id in ($programa)";
    }

  // Adiciona o filtros opcional de acao, caso inseridos pelo usuario
    if(acao){
      acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.acao.id in ($acao)";
    }

  // Adiciona o filtros opcional de tipo de bloqueio, caso inseridos pelo usuario
    if(tipo){
      tipo = ("" + tipo).expressao(~/[\[\]]/).substituirPor("");
      criteriosRecDesbloqueios += " and desbloqueio.bloqueio.tipo.id in ($tipo)";
    }


  imprimir "criteriosRecDesbloqueios: [$criteriosRecDesbloqueios] \n"

  fonteRecDesbloqueios = Dados.contabilidade.v1.recursos.desbloqueios;

  dadosRecDesbloqueios = fonteRecDesbloqueios.busca(criterio: criteriosRecDesbloqueios,
                                                    campos: camposRecDesbloqueios,
                                                    ordenacao: "desbloqueio.data, desbloqueio.id")

  percorrer(dadosRecDesbloqueios){ itemRecDesbloqueios ->
        
    valorDesbloqueio = 0.0
    
    entidadeNome = itemRecDesbloqueios.desbloqueio.entidade.nome
    
    idDesbloqueio = itemRecDesbloqueios.desbloqueio.id

    idBloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.id
    
      if(itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.numeroProcesso){
         processoAdministrativoBloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.numeroProcesso +"/" + itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.anoProcesso
      }else{
         processoAdministrativoBloqueio = ""
      }

    dataDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.data.format("dd/MM/yy")
    
    numeroDespesaBloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.numero
    
    funcionalBloqueio = String.format("%02d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.funcao.numero) + "."
    funcionalBloqueio += String.format("%03d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.subfuncao.numero) + "."
    funcionalBloqueio += itemRecDesbloqueios.desbloqueio.bloqueio.despesa.programa.numero + "."
    funcionalBloqueio += String.format("%04d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.acao.numero.toInteger())

    naturezaDespesaBloqueio = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemRecDesbloqueios.desbloqueio.bloqueio.despesa.natureza.numero)
    
    tipoBloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.tipo.tipoBloqueio.descricao
    
      if(itemRecDesbloqueios.desbloqueio.finalidade){
        finalidadeDesbloqueio = itemRecDesbloqueios.desbloqueio.finalidade
      }else{
        finalidadeDesbloqueio = "Sem Finalidade"
      }
    
    numeroRecursoDesbloqueio = utilitarios.formatarCampo(mascaraRecurso, itemRecDesbloqueios.recursoVinculo.recurso.numero)
      
    descricaoRecursoDesbloqueio = itemRecDesbloqueios.recursoVinculo.recurso.descricao
    
    valorRecursoDesbloqueio = itemRecDesbloqueios.recursoVinculo.valor
    
    chaveMapaD = [ idDesbloqueio: idDesbloqueio,
                   idBloqueio: idBloqueio,
                   dataDesbloqueio: dataDesbloqueio,
                   numeroDespesaBloqueio: numeroDespesaBloqueio,
                   tipoBloqueio: tipoBloqueio ]

    if(mapaDesbloqueios[chaveMapaD]){
        mapaDesbloqueios[chaveMapaD] = [ processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                         funcionalBloqueio: funcionalBloqueio,
                                         naturezaDespesaBloqueio: naturezaDespesaBloqueio,
                                         finalidadeDesbloqueio: finalidadeDesbloqueio,
                                         numeroRecursoDesbloqueio: numeroRecursoDesbloqueio,
                                         descricaoRecursoDesbloqueio: descricaoRecursoDesbloqueio,
                                         valorRecursoDesbloqueio: valorRecursoDesbloqueio,
                                         valorDesbloqueio: mapaDesbloqueios[chaveMapaD].valorDesbloqueio + valorRecursoDesbloqueio ]
    }else{
      mapaDesbloqueios[chaveMapaD] = [ processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                       funcionalBloqueio: funcionalBloqueio,
                                       naturezaDespesaBloqueio: naturezaDespesaBloqueio,
                                       finalidadeDesbloqueio: finalidadeDesbloqueio,
                                       numeroRecursoDesbloqueio: numeroRecursoDesbloqueio,
                                       descricaoRecursoDesbloqueio: descricaoRecursoDesbloqueio,
                                       valorRecursoDesbloqueio: valorRecursoDesbloqueio,
                                       valorDesbloqueio: valorRecursoDesbloqueio ]
    }
    
  } // FIM DA BUSCA NA FONTE DE DADOS DOS RECURSOS.DESBLOQUEIOS


mapaBloqueios.each{ chave, valor ->

  totalBloqueios = totalBloqueios + valor.valorBloqueio

  imprimir "BLOQUEIO"
  
  imprimir "entidadeNome: " + entidadeNome

  imprimir "chave.idBloqueio: " + chave.idBloqueio
  imprimir "chave.dataBloqueio: " + chave.dataBloqueio
  imprimir "numeroDespesaBloqueio: " + chave.numeroDespesaBloqueio
  imprimir "tipoBloqueio: " + chave.tipoBloqueio
  
  imprimir "processoAdministrativoBloqueio: " + valor.processoAdministrativoBloqueio
  imprimir "funcionalBloqueio: " + valor.funcionalBloqueio
  imprimir "naturezaDespesaBloqueio: " + valor.naturezaDespesaBloqueio
  imprimir "finalidadeBloqueio: " + valor.finalidadeBloqueio
  imprimir "numeroRecursoBloqueio: " + valor.numeroRecursoBloqueio
  imprimir "descricaoRecursoBloqueio: " + valor.descricaoRecursoBloqueio
  imprimir "valorRecursoBloqueio: " + valor.valorRecursoBloqueio
  imprimir "valorBloqueio: " + valor.valorBloqueio
  
  imprimir "---------------------------------"
  
  listaBloqueios << [ idBloqueio: chave.idBloqueio,
                      dataBloqueio: chave.dataBloqueio,
                      numeroDespesaBloqueio: chave.numeroDespesaBloqueio,
                      tipoBloqueio: chave.tipoBloqueio,
                      processoAdministrativoBloqueio: valor.processoAdministrativoBloqueio,
                      funcionalBloqueio: valor.funcionalBloqueio,
                      naturezaDespesaBloqueio: valor.naturezaDespesaBloqueio,
                      finalidadeBloqueio: valor.finalidadeBloqueio,
                      numeroRecursoBloqueio: valor.numeroRecursoBloqueio,
                      descricaoRecursoBloqueio: valor.descricaoRecursoBloqueio,
                      valorRecursoBloqueio: valor.valorRecursoBloqueio,
                      valorBloqueio: valor.valorBloqueio,
                      demonstrarRecurso: demonstrarRecurso ]

}

mapaDesbloqueios.each{ chave, valor ->

  totalDesbloqueios = totalDesbloqueios + valor.valorDesbloqueio

  imprimir "DESBLOQUEIO"
  
  imprimir "entidadeNome: " + entidadeNome

  imprimir "chave.idDesbloqueio: " + chave.idDesbloqueio
  imprimir "chave.idBloqueio: " + chave.idBloqueio
  imprimir "chave.dataDesbloqueio: " + chave.dataDesbloqueio
  imprimir "numeroDespesaBloqueio: " + chave.numeroDespesaBloqueio
  imprimir "tipoBloqueio: " + chave.tipoBloqueio
  
  imprimir "processoAdministrativoBloqueio: " + valor.processoAdministrativoBloqueio
  imprimir "funcionalBloqueio: " + valor.funcionalBloqueio
  imprimir "naturezaDespesaBloqueio: " + valor.naturezaDespesaBloqueio
  imprimir "finalidadeDesbloqueio: " + valor.finalidadeDesbloqueio
  imprimir "numeroRecursoDesbloqueio: " + valor.numeroRecursoDesbloqueio
  imprimir "descricaoRecursoDesbloqueio: " + valor.descricaoRecursoDesbloqueio
  imprimir "valorRecursoDesbloqueio: " + valor.valorRecursoDesbloqueio
  imprimir "valorDesbloqueio: " + valor.valorDesbloqueio
  
  imprimir "---------------------------------"
  
  listaDesbloqueios << [ idBloqueio: chave.idBloqueio,
                         idDesbloqueio: chave.idDesbloqueio,
                         dataDesbloqueio: chave.dataDesbloqueio,
                         numeroDespesaBloqueio: chave.numeroDespesaBloqueio,
                         tipoBloqueio: chave.tipoBloqueio,
                         processoAdministrativoBloqueio: valor.processoAdministrativoBloqueio,
                         funcionalBloqueio: valor.funcionalBloqueio,
                         naturezaDespesaBloqueio: valor.naturezaDespesaBloqueio,
                         finalidadeDesbloqueio: valor.finalidadeDesbloqueio,
                         numeroRecursoDesbloqueio: valor.numeroRecursoDesbloqueio,
                         descricaoRecursoDesbloqueio: valor.descricaoRecursoDesbloqueio,
                         valorRecursoDesbloqueio: valor.valorRecursoDesbloqueio,
                         valorDesbloqueio: valor.valorDesbloqueio,
                         demonstrarRecurso: demonstrarRecurso ]
}

imprimir "totalBloqueios: $totalBloqueios"
imprimir "totalDesbloqueios: $totalDesbloqueios"

 fonte.inserirLinha([ entidadeNome: entidadeNome,
                      totalBloqueios: totalBloqueios,
                      totalDesbloqueios: totalDesbloqueios,
                      listaBloqueios: listaBloqueios,
                      listaDesbloqueios: listaDesbloqueios,
    				  listaAssinaturas: listaAssinaturas
                    ]);

retornar fonte;
