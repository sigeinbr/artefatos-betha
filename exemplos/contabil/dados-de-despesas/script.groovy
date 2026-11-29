dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;

anoPrimeiroEnvio = Caracteres.esquerda(dataPrimeiroEnvio, 4);
anoPrimeiroEnvio = Numeros.numero(anoPrimeiroEnvio);
anoEnvio = Caracteres.esquerda(dhUltimoEnvio, 4);
anoEnvio = Numeros.numero(anoEnvio);

despesasDados = Dados.contabilidade.v1.loa.despesas;
loaDados = Dados.contabilidade.v1.loa.historicos;
recursosDados = Dados.contabilidade.v1.loa.recursosDespesas;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'DESPESA'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: ""
         ];
retornoDespesa = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserirDespesa = retornoDespesa.inserir;
dadosTransparenciaExcluirDespesa = retornoDespesa.excluir;
existeDadosDespesa = retornoDespesa.existeDados;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'CREDITO_ORCAMENTARIO'",
          campoId: "id",
          campoEntidade: "despesa.entidade.id",
          campoData: ""
         ];
retornoCredito = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserirCredito = retornoCredito.inserir;
dadosTransparenciaExcluirCredito = retornoCredito.excluir;
existeDadosCredito = retornoCredito.existeDados;
dados = [];
escreveDespesa = Arquivo.novo("despesa.txt", 'txt', [encoding: 'iso-8859-1']);
se (existeDadosDespesa == true || existeDadosCredito == true) {
  
  escreveDespesa.escrever("/");
  escreveDespesa.novaLinha();
  escreveDespesa.escrever("Dados_Despesas");
  escreveDespesa.novaLinha();
  escreveDespesa.escrever("Ano;Despesa;Data;Orgao;Unidade;Funcao;SubFuncao;Programa;Portaria;Elemento;Recurso;NumDesp;ProjAtv;AplicRecurso;Pessoal;"+
                          "Saude;Educacao;VinculadaFundef;PortariaFunc;Previdencia;Descricao;Valor;Operacao");
  escreveDespesa.novaLinha();
  
  dadosTransparenciaExcluirDespesa.findAll{it.value.data >= dataPrimeiroEnvio}.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;;;;;;;;;;;;;;;;D";
    escreveDespesa.escrever(dadosExcluir);
    escreveDespesa.novaLinha();
  }
  
  fields = "id, loa(id, envioLegislativo(data), exercicio(ano), situacao), numero, programa(numero), acao(numero, descricao), organograma(numero), funcao(numero), subfuncao(numero), natureza(numero), parametroOrcamentario(configFuncional(descricao)), metaFinanceira, situacao"; 
  //criterios = "loa.exercicio.ano = $anoEnvio and entidade.id = $entidade" ;
  conteudoArquivo = "";
  dadosTransparenciaInserirDespesa.each{ k, filtroDados ->  
    filtro = "loa.exercicio.ano >= $anoPrimeiroEnvio and loa.situacao = 'APROVADO' and situacao = 'APROVADA' and " + filtroDados;
    //imprimir filtro;
    percorrer(despesasDados.busca(campos:fields,criterio:filtro,ordenacao: "id asc")){itemDesp ->   
      exercicioLoa = item.loa.exercicio.ano;
      numeroDespesa = itemDesp.id; // numero
      num_desp = Caracteres.direita(itemDesp.acao.numero,3);
      proj_atv = Caracteres.esquerda(itemDesp.acao.numero,1);
      
      se(Caracteres.esquerda(itemDesp.natureza.numero,2) == '31'){ 
        desp_pessoal = "S";
      }senao{
        desp_pessoal = "N";
      }
      se(itemDesp.funcao.numero == 10){ 
        desp_saude = "S";
      }senao{
        desp_saude = "N";
      }
      se(itemDesp.funcao.numero == 12){ 
        desp_educa = "S";
      }senao{
        desp_educa = "N";
      }
      
      conteudoArquivo = item.loa.exercicio.ano+";"; 
      conteudoArquivo += numeroDespesa +";";  
      conteudoArquivo += item.loa.exercicio.ano+"-01-01;";
      conteudoArquivo += Caracteres.esquerda(itemDesp.organograma.numero,2)+ ";";
      conteudoArquivo += Caracteres.subTexto(itemDesp.organograma.numero, 2, 3)+ ";";      
      conteudoArquivo += itemDesp.funcao.numero+ ";";
      conteudoArquivo += itemDesp.subfuncao.numero+ ";";
      conteudoArquivo += itemDesp.programa.numero+ ";";
      conteudoArquivo += itemDesp.loa.exercicio.ano+ ";"; 
      conteudoArquivo += itemDesp.natureza.numero+ ";"; 
      
      id_desp = itemDesp.id;
      
      conteudoArquivo += "recSUBSTITUIRSCRIPT" +";";    
      conteudoArquivo += num_desp +";"; //numeroDespesa
      conteudoArquivo += proj_atv +";";
      conteudoArquivo += ";"; //aplic_rec 	            
      conteudoArquivo += desp_pessoal +";";
      conteudoArquivo += desp_saude +";"; 	
      conteudoArquivo += desp_educa +";";        	
      conteudoArquivo += "N;"; //fundef    		
      conteudoArquivo += itemDesp.loa.exercicio.ano + ";";
      conteudoArquivo += "N;"; //prev      		
      conteudoArquivo += itemDesp.acao.descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","").substituir(";",",") + ";";		
      conteudoArquivo += itemDesp.metaFinanceira+";";
      conteudoArquivo += 'I'; // OPERACAO
      
      dados <<[
        conteudoArquivo: conteudoArquivo,
        exercicioLoa: exercicioLoa,
        id_desp: id_desp
      ]
      
    }
  }
  
  detalhes = [:]
  dados.groupBy{it.exercicioLoa}.each{ chave, dado ->
    dado.id_desp.collate(100).each{
      
      recursosDados.busca(criterio: "despesa.loa.exercicio.ano = $chave  and despesa.entidade.id = $entidade and despesa.id in (${it.join(',')})", campos: "despesa.id,detalhe.recurso.numero").each{item -> 
        detalhes[chave + "" + item.despesa.id] = item.detalhe.recurso.numero.take(19);
      }
    }
  }
  
  dados.each{
    detalhe = ""
    
    if(detalhes[it.exercicioLoa + "" + it.id_desp]){
      detalhe = detalhes[it.exercicioLoa + "" + it.id_desp]
    }
    conteudoArquivo = it.conteudoArquivo.replace("recSUBSTITUIRSCRIPT",detalhe)
    escreveDespesa.escrever(conteudoArquivo);
    escreveDespesa.novaLinha();
    conteudoArquivo = ""
  }
  
  dados = []
  despesasNaoPrevistasDados = Dados.contabilidade.v1.creditosOrcamentarios;
  recursosDespesasNaoPrevistasDados = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
  fields = "id,despesa.id,despesa.numero,dataSancao,despesa.programa.numero,despesa.acao.numero,despesa.acao.descricao,exercicio.ano,despesa.organograma.numero,"+
    "despesa.funcao.numero,despesa.subfuncao.numero,despesa.natureza.numero,despesa.metaFinanceira,despesa.parametroOrcamentario.configFuncional.descricao,valor"; 
  
  conteudoArquivo = escreveDespesa;
  numeroDespesa = ""
  
  dadosTransparenciaInserirCredito.each{ k, filtroDados ->  
    filtro = "despesa.tipo = 'NAO_PREVISTA' and dataSancao >= $dataPrimeiroEnvio and dataSancao is not null and "+filtroDados;
    percorrer(despesasNaoPrevistasDados.busca(campos:fields,criterio:filtro,ordenacao: "despesa.id asc")){itemNPrev ->   
      se(numeroDespesa != itemNPrev.despesa.id){
        numeroDespesa = itemNPrev.despesa.id; 
        num_desp = Caracteres.direita(itemNPrev.despesa.acao.numero,3);
        proj_atv = Caracteres.esquerda(itemNPrev.despesa.acao.numero,1);
        exercicioPrev = itemNPrev.exercicio.ano;
        
        se(Caracteres.esquerda(itemNPrev.despesa.natureza.numero,2) == '31'){
          despNPrev_pessoal = "S";
        }senao{
          despNPrev_pessoal = "N";
        }
        se(itemNPrev.despesa.funcao.numero == 10){ 
          despNPrev_saude = "S";
        }senao{
          despNPrev_saude = "N";
        }
        se(itemNPrev.despesa.funcao.numero == 12){ 
          despNPrev_educa = "S";
        }senao{
          despNPrev_educa = "N";
        }
        
        conteudoArquivo = itemNPrev.exercicio.ano+";"; 
        conteudoArquivo += numeroDespesa +";";  
        conteudoArquivo += itemNPrev.dataSancao.formatar('yyyy-MM-dd')  + ";" ; // nao existe data da despesa
        conteudoArquivo += Caracteres.esquerda(itemNPrev.despesa.organograma.numero,2)+ ";";
        conteudoArquivo += Caracteres.subTexto(itemNPrev.despesa.organograma.numero, 2, 3)+ ";";        
        conteudoArquivo += itemNPrev.despesa.funcao.numero+ ";";
        conteudoArquivo += itemNPrev.despesa.subfuncao.numero+ ";";
        conteudoArquivo += itemNPrev.despesa.programa.numero+ ";";
        conteudoArquivo += itemNPrev.exercicio.ano +";"; 
        conteudoArquivo += itemNPrev.despesa.natureza.numero+ ";"; 
        
        id_desp = itemNPrev.despesa.id;
        
        
        conteudoArquivo += "recSUBSTITUIRSCRIPT" +";";
        conteudoArquivo += num_desp +";";
        conteudoArquivo += proj_atv +";";
        conteudoArquivo += ";"; //aplic_rec 		
        conteudoArquivo += despNPrev_pessoal + ";"; 	
        conteudoArquivo += despNPrev_saude + ";"; 	
        conteudoArquivo += despNPrev_educa + ";";    	
        conteudoArquivo += "N;"; //fundef    		
        conteudoArquivo += itemNPrev.exercicio.ano +";"; 
        conteudoArquivo += "N;"; //prev      		
        conteudoArquivo += itemNPrev.despesa.acao.descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","") + ";";		
        conteudoArquivo += "0.00"+";";
        conteudoArquivo += 'I'; // OPERACAO
        
        dados <<[
          conteudoArquivo: conteudoArquivo,
          exercicioPrev: exercicioPrev,
          id_desp: id_desp
        ]
      }
    }
  }
  recursos = [:]
  dados.groupBy{it.exercicioPrev}.each{ chave, dado ->
    dado.id_desp.collate(100).each{
      recursosDespesasNaoPrevistasDados.busca(criterio: "creditoOrcamentario.despesa.loa.exercicio.ano = $chave and creditoOrcamentario.despesa.entidade.id = $entidade and creditoOrcamentario.despesa.id in (${it.join(',')})", campos: "creditoOrcamentario.despesa.id,recursoVinculo.recurso.numero").each{item -> 
        recursos[chave + "" + item.creditoOrcamentario.despesa.id] = item.recursoVinculo.recurso.numero.take(19);
      }
    }
  }
  
  dados.each{
    recurso = ""
    
    if(recursos[it.exercicioPrev + "" + it.id_desp]){
      recurso = recursos[it.exercicioPrev + "" + it.id_desp]
    }
    conteudoArquivo = it.conteudoArquivo.replace("recSUBSTITUIRSCRIPT",recurso)
    escreveDespesa.escrever(conteudoArquivo);
    escreveDespesa.novaLinha();

  }
  
  Resultado.arquivo(escreveDespesa);
}
retornar escreveDespesa;
