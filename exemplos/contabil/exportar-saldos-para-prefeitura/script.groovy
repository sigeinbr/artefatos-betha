/*
	Shander/ #:DEV-139 - Alteração da fonte na função "arqDespInd". - 22/02/2022
	Shander/ #:DEV-139 - Feito a conversão de arrayList para linkedHashMap na função "arqDespInd". - 23/02/2022
	Shander/ #:DEV-160 - Feito a modificação para adicionar o valor da despesa no map caso já exista. - 23/02/2022


*/

/*exercicio = 2022;
entidade = 2824;
planoContas = 5817;
versaoSistema = '6062';
versaoBanco = '8873';
versaoAtualiza = '5';*/

exercicio = parametros.exercicio.valor;
entidade = parametros.entidade.selecionado.valor;
planoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $entidade and exercicio.ano = $exercicio",campos: "configuracao(id)", primeiro: true).configuracao.id
versaoSistema = parametros.versaoSistema.valor;
versaoBanco = parametros.versaoBanco.valor;
versaoAtualiza = parametros.versaoAtualiza.valor;
dataAlteracao = Datas.hoje().formatar("dd/MM/yyyy hh:mm:ss,000");
ent = '1';
codigoMunicipio = Dados.suite.licenciamento.v1.entidades.busca(campos: "municipio(codigoIBGE)", primeiro: true).municipio.codigoIBGE;

imprimir "Parametros (Exercício: $exercicio, Entidade: $entidade, Plano de Contas: $planoContas, Versão Sistema: $versaoSistema, Versão Banco: $versaoBanco, Versão Atualiza: $versaoAtualiza, Data: $dataAlteracao)";

def principal(){
 imprimir "Iniciando Geração dos Arquivos"; 
  criarArquivoZerado("altprevrec");
  criarArquivoZerado("andpxind");
  criarArquivoZerado("anlarind");
  criarArquivoZerado("anlemliq");
  criarArquivoZerado("anlemliqant");
  criarArquivoZerado("anlitensliq");
  criarArquivoZerado("anllqant");
  criarArquivoZerado("anlprind");
  criarArquivoZerado("anlrlind");
  criarArquivoZerado("anlrtind");
  criarArquivoZerado("anlsolct");
  criarArquivoZerado("anulsub");
  criarArquivoZerado("arrecind");
  criarArquivoZerado("banc-ind");
  criarArquivoZerado("bloqdesp");
  criarArquivoZerado("cad-cta-corr-lotes");
  criarArquivoZerado("cad-cta-corr");
  criarArquivoZerado("canc_encer");
  criarArquivoZerado("canreind");
  criarArquivoZerado("caracteristicas");
  criarArquivoZerado("cert-cred");
  criarArquivoZerado("cert-doc");
  criarArquivoZerado("cidades");
  criarArquivoZerado("cncitreg");
  criarArquivoZerado("cofgctas");
  criarArquivoZerado("concextrat");
  criarArquivoZerado("concilit");
  criarArquivoZerado("concilrg");
  criarArquivoZerado("concitens");
  criarArquivoZerado("concontr");
  criarArquivoZerado("confg-er");
  criarArquivoZerado("configmovcont");
  criarArquivoZerado("config_encerr");
  criarArquivoZerado("config_organ");
  criarArquivoZerado("conreind");
  criarArquivoZerado("consorcios");
  criarArquivoZerado("contacre");
  criarArquivoZerado("contarea");
  criarArquivoZerado("contares");
  criarArquivoZerado("contmovcontrole");
  criarArquivoZerado("contrind");
  criarArquivoZerado("cont_dados_adic");
  criarArquivoZerado("conv-ind");
  criarArquivoZerado("convmov");
  criarArquivoZerado("convrecur");
  criarArquivoZerado("conv_cont");
  criarArquivoZerado("cotarec");  
  criarArquivoZerado("cred_cont");
  criarArquivoZerado("crondesp");
  criarArquivoZerado("cronprevrec");
  criarArquivoZerado("cronrec");
  criarArquivoZerado("ctaextra");
  criarArquivoZerado("ctalote");
  criarArquivoZerado("ctaresto");
  criarArquivoZerado("ctasdesp");
  criarArquivoZerado("ct_plan");
  criarArquivoZerado("ct_plno");
  criarArquivoZerado("ct_plsc");
  criarArquivoZerado("ct_trfud");
  criarArquivoZerado("descemp");
  criarArquivoZerado("descliqu-anl");
  criarArquivoZerado("descliqu");
  criarArquivoZerado("desconto-anl");
  criarArquivoZerado("desconto");  
  criarArquivoZerado("despesas_nao_empenhadas");
  criarArquivoZerado("despesas_prop_adic");
  criarArquivoZerado("detalhamento_fontes_recursos_prop_adic");  
  criarArquivoZerado("devoluc");
  criarArquivoZerado("dlantind");
  criarArquivoZerado("docfis");
  criarArquivoZerado("dpantind");
  criarArquivoZerado("dpex-ind");  
  criarArquivoZerado("elem_cont");
  criarArquivoZerado("emliq");
  criarArquivoZerado("emliqant");
  criarArquivoZerado("emliqantpar");
  criarArquivoZerado("emliqpar");  
  criarArquivoZerado("empe-srv");
  criarArquivoZerado("empenhos_prop_adic");
  criarArquivoZerado("encermensal");
  criarArquivoZerado("entesconsorciados");
  criarArquivoZerado("especificacao_fontes_recursos_prop_adic");
  criarArquivoZerado("especrec");
  criarArquivoZerado("espectce");
  criarArquivoZerado("eventos_contabeis");
  criarArquivoZerado("eventos_contabeis_cfg");
  criarArquivoZerado("eventos_contabeis_cfg_cadastros");
  criarArquivoZerado("eventos_contabeis_cfg_contas");
  criarArquivoZerado("excfund");
  criarArquivoZerado("exclusao-cred");
  criarArquivoZerado("fase_encerramento_inicio");
  criarArquivoZerado("forpagto-anl");
  criarArquivoZerado("forpagto");  
  criarArquivoZerado("hist-ind");
  criarArquivoZerado("histcta");
  criarArquivoZerado("hist_eventos_contab");
  criarArquivoZerado("itdocfis");
  criarArquivoZerado("itemslrp");
  criarArquivoZerado("itensdev");
  criarArquivoZerado("itensliq");
  criarArquivoZerado("lanc-cta-corr");
  criarArquivoZerado("lancamentos_manuais");
  criarArquivoZerado("lancamentos_manuais_itens");
  criarArquivoZerado("lancplac");
  criarArquivoZerado("ldesplac");
  criarArquivoZerado("leis-orc");
  criarArquivoZerado("liavcemp");
  criarArquivoZerado("limite-exc");  
  criarArquivoZerado("liquidacao_prop_adic");  
  criarArquivoZerado("liqvcemp");
  criarArquivoZerado("localidades");  
  criarArquivoZerado("lote-ind");
  criarArquivoZerado("movaltprevrec");
  criarArquivoZerado("movcontrole");
  criarArquivoZerado("movto_resp");
  criarArquivoZerado("msc");
  criarArquivoZerado("niveis_organ");
  criarArquivoZerado("nplano_cont");
  criarArquivoZerado("nplano_niveis");
  criarArquivoZerado("obras");  
  criarArquivoZerado("ord-srv");  
  criarArquivoZerado("ordenad");
  criarArquivoZerado("ordens_prop_adic");
  criarArquivoZerado("organogramas");
  criarArquivoZerado("organogramas_sapo");
  criarArquivoZerado("paramind");
  criarArquivoZerado("partconv");
  criarArquivoZerado("perc-apl");
  criarArquivoZerado("plano_contas_ctas_autom");
  criarArquivoZerado("portaria_desp");
  criarArquivoZerado("precator");
  criarArquivoZerado("precdesp");
  criarArquivoZerado("prestarqtexto");
  criarArquivoZerado("prestdadoscomp");
  criarArquivoZerado("prestdanosresp");
  criarArquivoZerado("prestind");
  criarArquivoZerado("presttomadaespecial");  
  criarArquivoZerado("reantind");
  criarArquivoZerado("recconta");
  criarArquivoZerado("receind");
  criarArquivoZerado("receitas_prop_adic");  
  criarArquivoZerado("regras_valid_contas");
  criarArquivoZerado("regras_valid_contas_detalhado");
  criarArquivoZerado("regras_valid_contas_validacoes");
  criarArquivoZerado("regras_valid_eventos");
  criarArquivoZerado("relac_recurso_conta_detalhamento");
  criarArquivoZerado("relanind");
  criarArquivoZerado("reldetre");
  criarArquivoZerado("relespre");
  criarArquivoZerado("repctrec");
  criarArquivoZerado("responsa");
  criarArquivoZerado("rest-ind");
  criarArquivoZerado("retceind");
  criarArquivoZerado("rpctdesp");
  criarArquivoZerado("rpctextr");
  criarArquivoZerado("rpctrest");
  criarArquivoZerado("rub-ind");
  criarArquivoZerado("rubconin");
  criarArquivoZerado("solirepr");
  criarArquivoZerado("subemp");  
  criarArquivoZerado("tip-cert");
  criarArquivoZerado("tipoaltrec");
  criarArquivoZerado("tipo_obras");
  criarArquivoZerado("tpcompro");
  criarArquivoZerado("tpdedpl");
  criarArquivoZerado("tpdeduc");
  criarArquivoZerado("tpdesind");
  criarArquivoZerado("tpfornec");
  criarArquivoZerado("tpfunind");
  criarArquivoZerado("tplanctos");
  criarArquivoZerado("transind");  
  criarArquivoZerado("usrsoli");
  criarArquivoZerado("valoresconsorcios");
  criarArquivoZerado("valoresconsorciositens");
  criarArquivoZerado("vencemp");
  criarArquivoZerado("vencepat");
  criarArquivoZerado("vencsube");
  criarArquivoZerado("vlctarec");
  criarArquivoZerado("vlctdesp");
  criarArquivoZerado("vlctextr");
  criarArquivoZerado("vlctrest");
   arqEntidade();
  arqOrgao();
  arqUnid();
  arqFunc();
  arqSubFunc();
  arqProg();
  arqRecusos();
  arqDetForec();
  arqElemInd();
  arqLocalizadores();
  arqDespInd();
  arqCredores();
  arqEmpenhos();
  arqLiquiInd();
  arqOrdInd();
  arqAnlEmpin();
  arqAnlLiqin();
  arqAnlOrdin();
  arqOrdAntIn();
  arqLeiInd();
  arqSuplInd();
  arqMovSupIn();
  arqClassifCont();
  arqClassifContConfig();
  arqClassifContMasc();
  arqContInd(); 
  arqLancInd(); 
  Resultado.nome("Consolidacao_" + parametros.entidade.selecionado.descricao);
  imprimir "Fim da Geração dos Arquivos";
}

def criarArquivoZerado(nomeArq){
  imprimir "Criando arquivo: "+nomeArq+".txt"
  arquivo = Arquivo.novo(nomeArq+'.txt', 'txt', [encoding: 'iso-8859-1' ]);
  Resultado.arquivo(arquivo);
}

def arqEntidade(){
  imprimir "Criando arquivo: entidade.txt"    
  arquivo = Arquivo.novo('entidade.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteEntidades = Dados.suite.licenciamento.v1.entidades;
  filtroEntidades = "id = $entidade" 
  dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome, cnpj, municipio(codigoIBGE)")  
  percorrer (dadosEntidades) { i ->
    conteudo = "$ent\t\t\t$i.municipio.codigoIBGE\t1\t$i.nome\t\t\t\t\t\t\t\t\t$i.cnpj\t2\tN\t$exercicio\t$versaoSistema\t$versaoBanco\t$versaoAtualiza\tN\t"
    arquivo.escrever(conteudo);
  }
  Resultado.arquivo(arquivo);
}

def arqOrgao(){
  imprimir "Criando arquivo: org-ind.txt"    
  arquivo = Arquivo.novo('org-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteOrganogramas = Dados.contabilidade.v1.organogramas;
  filtroOrganogramas = "configuracao.exercicios = $exercicio and nivel = 1"
  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "numero,descricao")
  percorrer (dadosOrganogramas) { i ->
    conteudo = "$exercicio\t$ent\t"+i.numero.esquerda(2)+"\t$i.descricao\tL\t\t$dataAlteracao\t0";
    arquivo.escrever(conteudo);
  }
  Resultado.arquivo(arquivo);
}

def arqUnid(){
  imprimir "Criando arquivo: unid-ind.txt"    
  arquivo = Arquivo.novo('unid-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteOrganogramas = Dados.contabilidade.v1.organogramas;
  filtroOrganogramas = "configuracao.exercicios = $exercicio and nivel = 2"
  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "numero, descricao, nivel")
  percorrer (dadosOrganogramas) { i ->
    conteudo = "$exercicio\t$ent\t"+i.numero.esquerda(2)+"\t"+i.numero.direita(3)+"\t$i.descricao\t\t2\t\t\t\t4\t$dataAlteracao\t0\t\t\t";
    arquivo.escrever(conteudo);
  }
  Resultado.arquivo(arquivo);   
}

def arqFunc(){
  imprimir "Criando arquivo: func-ind.txt"    
  arquivo = Arquivo.novo('func-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteFuncao = Dados.contabilidade.v1.funcao;  
  dadosFuncao = fonteFuncao.busca(campos: "id, numero, descricao")
  percorrer (dadosFuncao) { i ->
    conteudo = "42\t$ent\t$i.numero\t$i.descricao\t\t$dataAlteracao\t0";    
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqSubFunc(){
  imprimir "Criando arquivo: subs-ind.txt"    
  arquivo = Arquivo.novo('subs-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteSubfuncao = Dados.contabilidade.v1.subfuncao;
  dadosSubfuncao = fonteSubfuncao.busca(campos: "id, numero, descricao")
  percorrer (dadosSubfuncao) { i ->
    conteudo = "42\t$ent\t$i.numero\t$i.descricao\t$dataAlteracao\t0";    
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqProg(){
  imprimir "Criando arquivo: prog-ind.txt"    
  arquivo = Arquivo.novo('prog-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteProgramas = Dados.contabilidade.v1.programas;
  dadosProgramas = fonteProgramas.busca(campos: "id, numero, descricao, objetivos", criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio")
  percorrer (dadosProgramas) { i ->
    conteudo = "42\t$ent\t$i.numero\t$i.descricao\t\t$i.objetivos\t$exercicio\t1\t$dataAlteracao\t0";    
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqRecusos(){
  imprimir "Criando arquivo: recurind.txt"    
  arquivo = Arquivo.novo('recurind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteRecursos = Dados.contabilidade.v1.recursos;
  dadosRecursos = fonteRecursos.busca(campos: "id, numero, descricao, tipo, camposAdicionais.padrao.recursos_tce")
  percorrer (dadosRecursos) { i ->
    conteudo = "$ent\t$i.numero\t$i.descricao\t\t"+i.tipo.esquerda(1)+"\t0\t1\tP\t0\t1\tI\t0\t1\t$dataAlteracao\t1\t0\t"; 
    arquivo.escrever(conteudo);															
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqDetForec(){
  imprimir "Criando arquivo: detforec.txt"    
  arquivo = Arquivo.novo('detforec.txt', 'txt', [encoding: 'iso-8859-1' ]);
  conteudo = "$exercicio\t$ent\t0\tSem detalhamento das destinações de recursos\t0\t$dataAlteracao\t0\t";    
  arquivo.escrever(conteudo);
  Resultado.arquivo(arquivo);
}

def arqElemInd(){
  imprimir "Criando arquivo: elem-ind.txt"    
  arquivo = Arquivo.novo('elem-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteNaturezasDespesas = Dados.contabilidade.v1.naturezasDespesas;
  filtroNaturezasDespesas = "configuracao.exercicios = $exercicio";
  dadosNaturezasDespesas = fonteNaturezasDespesas.busca(campos: "id, numero, descricao, tipo, nivel", criterio: filtroNaturezasDespesas)
  percorrer (dadosNaturezasDespesas) { i ->
    conteudo = "$exercicio\t$ent\t$i.numero\t$i.descricao\t"+i.tipo.esquerda(1)+"\t\t$i.nivel\tN\t1\t$dataAlteracao\t0\t\t\t\t0";    
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqLocalizadores(){
  imprimir "Criando arquivo: localizadores.txt"    
  arquivo = Arquivo.novo('localizadores.txt', 'txt', [encoding: 'iso-8859-1' ]);
  conteudo = "1\tLOCALIZADOR\t4";  
  arquivo.escrever(conteudo);
  Resultado.arquivo(arquivo);
}

def arqDespInd(){
  imprimir "Criando arquivo: desp-ind.txt"    
  arquivo = Arquivo.novo('desp-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteMovimentacaoBalanceteMensalDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa; 
  filtrofonteMovimentacaoBalanceteMensalDespesa = "exercicio.ano = $exercicio and entidade.id = $entidade";
  dadosDespesas = fonteMovimentacaoBalanceteMensalDespesa.busca(campos: "exercicio.ano, despesa(numero, organograma.numero, funcao.numero, subfuncao.numero, programa.numero, acao.numero, acao.descricao, natureza.numero), recurso.numero, valorPrevisto", ordenacao: "despesa.numero", criterio: filtrofonteMovimentacaoBalanceteMensalDespesa)

  lhmap = [:]
  lista = []

  dadosDespesas.each{ despesaIndex ->
     
    if(!lista.id.contains(despesaIndex.despesa.numero)){  //Se a lista não contem o item, é inserido.
       lista << [
         id: despesaIndex.despesa.numero,
         valorPrevisto: despesaIndex.valorPrevisto,
         despesa: [
             numero:despesaIndex.despesa.numero,
             organograma: [numero:despesaIndex.despesa.organograma.numero],
             funcao: [numero:despesaIndex.despesa.funcao.numero],
             subfuncao: [numero:despesaIndex.despesa.subfuncao.numero],
             programa: [numero:despesaIndex.despesa.programa.numero],
             natureza: [numero:despesaIndex.despesa.natureza.numero],
             acao: [numero:despesaIndex.despesa.acao.numero,
                    descricao:despesaIndex.despesa.acao.descricao
                   ]
         ],
         recurso: [
             numero: despesaIndex.recurso.numero
         ]
       ]

    } else {

      lista.eachWithIndex{element, listaIndex ->  //Caso já exista o valor, vai procurar na lista o item e somar com o valor antigo.
        if(element.id == despesaIndex.despesa.numero){
          lista[listaIndex].valorPrevisto += despesaIndex.valorPrevisto
        }
      }
    }
  }

 // Converter array para linkedHashMap
  lista.eachWithIndex{ element, index ->
    lhmap.put(element.id, element)
  }
 // Converter array para linkedHashMap


    for(index = 1; index <= lhmap.size(); index++){
      indexador = lhmap[index]
      despesa = indexador.despesa;
      
      conteudo = "$exercicio\t$ent\t$despesa.numero\t"+despesa.organograma.numero.esquerda(2)+"\t"+despesa.organograma.numero.direita(3)
      conteudo += "\t42\t$despesa.funcao.numero\t$indexador.recurso.numero\t$despesa.subfuncao.numero\t$despesa.programa.numero\t$exercicio\t$despesa.natureza.numero\t";
      conteudo += despesa.acao.numero.esquerda(1)+"\t"+despesa.acao.numero.direita(3)+"\t$despesa.acao.descricao\tN\tN\t01/01/$exercicio\t"+(""+indexador.valorPrevisto).substituir('.',',')+"\t"
      conteudo += "N\tN\tN\tN\tN\tN\tN\t\t9\t1\t\t0\t1\t0\t1\t\t\t\t\t\t\tN\t0\t0\t0\tN"
      arquivo.escrever(conteudo);
      arquivo.novaLinha();
    }
    Resultado.arquivo(arquivo);
}

def arqCredores(){
  imprimir "Criando arquivo: credind.txt"    
  arquivo = Arquivo.novo('credind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteCredores = Dados.contabilidade.v1.credores;  
  dadosCredores = fonteCredores.busca(campos: "id, nome, tipo, credorJuridica(pessoaJuridica(cnpj, porteEmpresa), cpfResponsavel), profissao(id), inscricaoMunicipal, inscricaoEstadual, credorFisica.pessoaFisica.cpf, dataInclusao")
  percorrer (dadosCredores) { i ->
    dataInclusao = i.dataInclusao.formatar("dd/MM/yyyy");
    credor = ("$i.id").direita(6);
    nomeCredor = i.nome.esquerda(50);
    se(i.tipo == "FISICA"){
      conteudo = "$ent\t$credor\t$nomeCredor\t";
      conteudo += "\t\t$codigoMunicipio\tRJ\t\tBrasil\tF\t";    
      conteudo += "\t\t\t$i.credorFisica.pessoaFisica.cpf\t\t\t\t\t\t\t2\t"; //fim 21
      conteudo += "\t\tN\t\t\t\t\t\t\t\t"; //fim 21
      conteudo += "\t$dataInclusao\t$dataAlteracao\t1\tS\t01/01/$exercicio\t\t\tN\tN\t";
      conteudo += "\t\t0\t\tN\tN";
		
      /*conteudo += "\t\t\t$codigoMunicipio\tRJ\t\tBrasil\tF";    
      conteudo += "\t\t\t\t$i.credorFisica.pessoaFisica.cpf\t\t\t\t\t\t\t2\t\t\tN\t\t\t\t\t\t\t";
      conteudo += "\t\t$dataInclusao\t$dataAlteracao\t0\tN\t01/01/$exercicio\t\t\t\t\tN\tN
      conteudo += "\t\t\t\t0\t\tN\t";*/
  	}senao{
      
      conteudo = "$ent\t$credor\t$nomeCredor"
      conteudo += "\t\t\t$codigoMunicipio\tRJ\t\tBrasil\tJ";      
      conteudo += "\t$i.credorJuridica.pessoaJuridica.cnpj\t$i.credorJuridica.inscricaoEstadual\t$i.inscricaoMunicipal\t$i.credorJuridica.cpfResponsavel";
      conteudo += "\t\t\t$i.credorJuridica.responsavel.telefonePrincipal.numero\t\t\t"
      conteudo += "\t2\t$i.credorJuridica.responsavel.emailPrincipal.email\t\tN\t\t\t\t\t\t\t"; //começa 21 - tipo fornecedor
      conteudo += "\t\t$dataInclusao\t$dataAlteracao\t0\tN\t01/01/$exercicio\t\t\tN\tN"; // começa 31 - natureza
      conteudo += "\t\t\t0\t\tN\tN";
  	}    
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqEmpenhos(){
  imprimir "Criando arquivo: empe-ind.txt"    
  arquivo = Arquivo.novo('empe-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteEmpenhos = Dados.contabilidade.v1.empenhos; 
  filtrofonteEmpenhos = "exercicio.ano = $exercicio";
  dadosEmpenhos = fonteEmpenhos.busca(campos: "exercicio(ano), numero, credor.id, credor.nome, despesa.numero, recursoVinculo.recurso.numero, data, valor, tipo, especificacao", criterio: filtrofonteEmpenhos, ordenacao: "numero asc")
  percorrer (dadosEmpenhos) { i ->
    especificacao = i.especificacao;
    especificacao = Caracteres.expressao(especificacao, ~/[\n]/).substituirPor(" ");
    credor = ("$i.credor.id").direita(6);
    conteudo = "$exercicio\t$ent\t$i.numero\t$credor\t\t$i.despesa.numero\t\t\t\t$i.recursoVinculo.recurso.numero\t" +i.data.formatar('dd/MM/yyyy')
    conteudo += "\t"+(""+i.valor).substituir('.',',')+"\t"+i.tipo.esquerda(1)+"\tN\tC\t99\t\t\t\t";
    conteudo += "\t\t$especificacao\t\tN\t${Caracteres.esquerda(i.credor.nome,50)}\tN\t\tN\tN\tN\tN\tN\t\t5\t\t";
    conteudo += "\t\t\t\t\t\t0\t0\tC_FORNECEDORES\t\t\t\t1\tN\t\t\t\t\t\t\t\t\t\t\t\t1\t0\tN\t\t\t\tN\t\t\t\tN";  
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqLiquiInd(){
  imprimir "Criando arquivo: liquiind.txt"    
  arquivo = Arquivo.novo('liquiind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;  
  filtro = "exercicio.ano = $exercicio and empenho.exercicio.ano = $exercicio";
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: "exercicio(ano), numeroCadastro.numero, empenho(entidade(id), numero, data, credor(id)), id, data, valor, especificacao", criterio: filtro, ordenacao: "numeroCadastro.numero")
  percorrer (dadosLiquidacoesEmpenhos) { i ->
    especificacao = i.especificacao;
    especificacao = Caracteres.expressao(especificacao, ~/[\n]/).substituirPor(" ");
    credor = ("$i.empenho.credor.id").direita(6);
    conteudo = "$exercicio\t$ent\t$i.numeroCadastro.numero\t$i.empenho.data.ano\t$i.empenho.numero\t"+i.data.formatar('dd/MM/yyyy');
    conteudo += "\t"+(""+i.valor).substituir('.',',')+"\t$especificacao\tS\t$credor\t\t\t\t\t\t\t\t\t1\t"+i.data.formatar('dd/MM/yyyy');
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqOrdInd(){
  imprimir "Criando arquivo: ord-ind.txt"    
  arquivo = Arquivo.novo('ord-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
  filtro = "exercicio.ano = $exercicio and empenho.exercicio.ano = $exercicio";
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: "numeroCadastro.numero, empenho(data, numero, credor(id)), id, empenho.precatorio.ato.numero, valorTotalPagamento, empenho.especificacao, valorTotalPagamento, data", criterio: filtro, ordenacao: "numeroCadastro.numero")
  percorrer (dadosPagamentosEmpenhos) { i ->
    especificacao = i.empenho.especificacao;
    especificacao = Caracteres.expressao(especificacao, ~/[\n]/).substituirPor(" ");
    credor = ("$i.empenho.credor.id").direita(6);
    conteudo = "$exercicio\t$ent\t$i.empenho.data.ano\t$i.numeroCadastro.numero\t$i.empenho.numero\t$credor\t"
    conteudo += "\t1\t"+(""+i.valorTotalPagamento).substituir('.',',')+"\t"+i.data.formatar('dd/MM/yyyy')+"\t"+i.data.formatar('dd/MM/yyyy');
    conteudo += "\t"+i.data.formatar('dd/MM/yyyy')+"\tP\t$especificacao\t\t\t\t\t\t\t\t\t0\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  fonteDados = Dados.contabilidade.v1.retencoes.liquidacoes;  
  campos = "liquidacao(exercicio(ano), numeroCadastro.numero, empenho(entidade(id), numero, data, credor(id)), id, data, especificacao), retencaoVinculo(id, valor)";
  filtro = "liquidacao.exercicio.ano = $exercicio and liquidacao.empenho.exercicio.ano = $exercicio";
  ordem = "liquidacao.numeroCadastro.numero";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem)
  percorrer (dadosBusca) { i ->
    especificacao = i.liquidacao.especificacao;
    especificacao = Caracteres.expressao(especificacao, ~/[\n]/).substituirPor(" ");
    credor = ("$i.liquidacao.empenho.credor.id").direita(6);
    conteudo = "$exercicio\t$ent\t$i.liquidacao.empenho.data.ano\t$i.retencaoVinculo.id\t$i.liquidacao.empenho.numero\t$credor\t"
    conteudo += "\t1\t"+(""+i.retencaoVinculo.valor).substituir('.',',')+"\t"+i.liquidacao.data.formatar('dd/MM/yyyy')+"\t"+i.liquidacao.data.formatar('dd/MM/yyyy');
    conteudo += "\t"+i.liquidacao.data.formatar('dd/MM/yyyy')+"\tP\t$especificacao\t\t\t\t\t\t\t\t\t0\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqAnlEmpin(){
  imprimir "Criando arquivo: anlempin.txt"    
  arquivo = Arquivo.novo('anlempin.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
  filtrofonteEmpenhos = "anulacao.exercicio.ano = $exercicio";
  dadosEmpenhos = fonteEmpenhos.busca(campos: "numeroCadastro.numero, empenho.numeroCadastro.numero, anulacao(data, valor, motivo, exercicio(ano)), empenho(id)", criterio: filtrofonteEmpenhos)
  percorrer (dadosEmpenhos) { i ->
    conteudo = "$exercicio\t$ent\t$i.numeroCadastro.numero\t$i.empenho.numeroCadastro.numero\t"+i.anulacao.data.formatar('dd/MM/yyyy')+"\t"+(""+i.anulacao.valor).substituir('.',',')
    conteudo += "\t$i.anulacao.motivo\tT\t\t1\tN\t\t\t1\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqAnlLiqin(){
  imprimir "Criando arquivo: anlliqin.txt"    
  arquivo = Arquivo.novo('anlliqin.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;  
  filtro = "anulacao.exercicio.ano = $exercicio and liquidacao.empenho.exercicio.ano = $exercicio";
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: "numeroCadastro.numero, liquidacao.numeroCadastro.numero, anulacao(data, valor, motivo)", criterio: filtro)
  percorrer (dadosLiquidacoesEmpenhos) { i ->
    motivo = i.anulacao.motivo.esquerda(50)
    conteudo = "$exercicio\t$ent\t$i.numeroCadastro.numero\t$i.liquidacao.numeroCadastro.numero\t"+i.anulacao.data.formatar('dd/MM/yyyy');
    conteudo += "\t"+(""+i.anulacao.valor).substituir('.',',')+"\t$motivo\t\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqAnlOrdin(){
  imprimir "Criando arquivo: anlordin.txt"    
  arquivo = Arquivo.novo('anlordin.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fontePagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
  filtrofontePagamentosEmpenhos = "anulacao.exercicio.ano = $exercicio and pagamento.empenho.exercicio.ano = $exercicio";
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: "numeroCadastro.numero, pagamento.numeroCadastro.numero, anulacao.data, anulacao.valor, anulacao.motivo", criterio: filtrofontePagamentosEmpenhos)
  percorrer (dadosPagamentosEmpenhos) { i ->
    conteudo = "$exercicio\t$ent\t$i.numeroCadastro.numero\t$exercicio\t$i.pagamento.numeroCadastro.numero\t"+i.anulacao.data.formatar('dd/MM/yyyy');
    conteudo += "\t"+(""+i.anulacao.valor).substituir('.',',')+"\t$i.anulacao.motivo\tT\t\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  fonteDados = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;  
  campos = "anulacao(anulacao.data, anulacao.motivo, liquidacao(exercicio(ano), numeroCadastro.numero, empenho(exercicio.ano, entidade(id), numero, data, credor(id)), id, data, especificacao)), retencaoVinculo(id, valor, vinculoOrigem.id)";
  filtro = "anulacao.exercicio.ano = $exercicio";
  ordem = "anulacao.liquidacao.id";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem).findAll{it.anulacao.liquidacao.empenho.exercicio.ano == exercicio}
  percorrer (dadosBusca) { i ->
    conteudo = "$exercicio\t$ent\t$i.retencaoVinculo.id\t$exercicio\t$i.retencaoVinculo.vinculoOrigem.id\t"+i.anulacao.anulacao.data.formatar('dd/MM/yyyy');
    conteudo += "\t"+(""+i.retencaoVinculo.valor).substituir('.',',')+"\t$i.anulacao.anulacao.motivo\tT\t\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqOrdAntIn(){
  imprimir "Criando arquivo: ordantin.txt"    
  arquivo = Arquivo.novo('ordantin.txt', 'txt', [encoding: 'iso-8859-1' ]);
  se (entidade == 2824){
    arquivo.escrever("$exercicio\t1\t7412\t76\t74\t31/12/2012\t650,00\t\tRAINIER COELHO BARROS\t\t\t\t0\t31/12/2012\t1\tN\t650,00\tRAINIER COELHO BARROS\tN\tN\t2012\t11\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t17512\t26\t175\t31/12/2012\t44,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t44,00\tD.F. DE SOUZA & FILHO LTDA\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t27412\t73\t274\t31/12/2012\t1250,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t1250,00\tCOPRI VEIC. P. ACES. LTDA-EPP\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t31612\t72\t316\t31/12/2012\t230,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t230,00\tALTINO ALVES DA SILVA FILHO \tN\tN\t2012\t9\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t37112\t37\t371\t31/12/2012\t269,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t269,00\tSOUZA BASTOS INFORMT LTDA-ME\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t37212\t66\t372\t31/12/2012\t72,01\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t72,01\tRosana da S..F. Vidr. e Decorac.\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t37312\t28\t373\t31/12/2012\t535,60\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t535,60\tPAPELARIA SILANGO LTDA\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t53912\t21\t539\t31/12/2012\t514,68\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t514,68\tALLIANZ SEGUROS S.A.\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t57312\t42\t573\t31/12/2012\t1046,40\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t1046,40\tTRES RIOS AUTOMOVEIS S/A\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t57412\t42\t574\t31/12/2012\t891,07\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t891,07\tTRES RIOS AUTOMOVEIS S/A\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t58912\t9\t589\t31/12/2012\t1866,34\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t1866,34\tTELEMAR NORTE LESTE S/A\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t59312\t71\t593\t31/12/2012\t1379,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t1379,00\tDISTR. DE PNEUS MIL LTDA\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t59412\t71\t594\t31/12/2012\t158,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t158,00\tDISTR. DE PNEUS MIL LTDA\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t60012\t68\t600\t31/12/2012\t7050,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t7050,00\tNORIVAL DOS SANTOS FILHO\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t60512\t69\t605\t31/12/2012\t3209,78\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t3209,78\tBCP S/A\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t61012\t74\t610\t31/12/2012\t883,87\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t883,87\tLIGHT-SERV. DE ELETRICIDADE S/A\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t61412\t30\t614\t31/12/2012\t590,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t590,00\tSAPUCAIA COM. INFORMAT. LTDA-ME\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t62012\t65\t620\t31/12/2012\t420,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t420,00\tFernando Cardoso & Outros\tN\tN\t2012\t7\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t63012\t67\t630\t31/12/2012\t2400,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t2400,00\tAna Lucia M. C. de S. Ramos\tN\tN\t2012\t9\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t63112\t9\t631\t31/12/2012\t661,75\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t661,75\tTELEMAR NORTE LESTE S/A\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t63612\t26\t636\t31/12/2012\t4113,86\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t4113,86\tD.F. DE SOUZA & FILHO LTDA\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t64112\t5\t641\t31/12/2012\t360,95\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t360,95\tEMBRATEL-EMP. BRAS. DE TELECOM.\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t66212\t75\t662\t31/12/2012\t2280,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t2280,00\tLOCMAQ P´ROJ. MANUT. E LOC. LTDA-ME\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t66312\t70\t663\t31/12/2012\t3759,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t3759,00\tSIMAUTO SERVS. AUTOM. LTDA\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t66412\t19\t664\t31/12/2012\t2092,50\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t2092,50\tPANIFICADORA SAPUCAIENSE LTDA\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t66512\t20\t665\t31/12/2012\t1070,30\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t1070,30\tREST. DELICIAS DA CIDADE\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t66612\t41\t666\t31/12/2012\t115,50\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t115,50\tOILEN-SERV. EQUIP. ELET. LTDA-ME\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t67312\t29\t673\t31/12/2012\t1170,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t1170,00\tEDUARDO DE SOUZA CARVALHO\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t67412\t29\t674\t31/12/2012\t910,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t910,00\tEDUARDO DE SOUZA CARVALHO\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t67612\t42\t676\t31/12/2012\t264,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t264,00\tTRES RIOS AUTOMOVEIS S/A\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t67712\t42\t677\t31/12/2012\t470,77\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t470,77\tTRES RIOS AUTOMOVEIS S/A\tN\tN\t2012\t8\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t68012\t20\t680\t31/12/2012\t155,87\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t155,87\tREST. DELICIAS DA CIDADE\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t68112\t19\t681\t31/12/2012\t393,75\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t393,75\tPANIFICADORA SAPUCAIENSE LTDA\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
    arquivo.escrever("$exercicio\t1\t68212\t30\t682\t31/12/2012\t590,00\t\tPELA DESPESA EMPENHADA\t\t\t\t0\t31/12/2012\t1\tN\t590,00\tSAPUCAIA COM. INFORMAT. LTDA-ME\tN\tN\t2012\t10\t\t\t\t\t0\t\t\tC\t\t\t\tC_FORNECEDORES\t0\t\t\t\t\t\t31/12/2012\t\t\t\t\t\tN\t0\t0\t\t\tO\t0\t0\t\t\t");
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);
}

def arqLeiInd(){
  imprimir "Criando arquivo: leis-ind.txt"    
  arquivo = Arquivo.novo('leis-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteDados = Dados.contabilidade.v1.creditoPropostaOrcamentaria;  
  campos = "propostaOrcamentaria.atoAutorizativo(numero, anoCriacao, dataCriacao)";
  filtro = "creditoOrcamentario.exercicio.ano = $exercicio";
  ordem = "propostaOrcamentaria.dataSancao";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem)
  leis = []
  percorrer (dadosBusca) { i ->
    se (!leis.contains(i.propostaOrcamentaria.atoAutorizativo.numero)){
      leis << i.propostaOrcamentaria.atoAutorizativo.numero
      lei = i.propostaOrcamentaria.atoAutorizativo.numero+(""+i.propostaOrcamentaria.atoAutorizativo.anoCriacao).direita(2)
      data = i.propostaOrcamentaria.atoAutorizativo.dataCriacao.formatar('dd/MM/yyyy');
      conteudo = "$ent\t$lei\t$data\tO\t$data\t0\t0\t\t1\t0\t\t0\t\t$data\t\t$data\t$data\tE\t\t$data\t\t$data\t\tS\t\t\t0\t0\t0\tN\t\t\t\t\t\t\t\t\t\t\t\t\t\t0\t\t0\t0\t\t\t\t\t\t\t\t\t0\t\t0\t\t\t"
      conteudo += "";
      arquivo.escrever(conteudo);
      arquivo.novaLinha();
    }
  }
  Resultado.arquivo(arquivo); 
}

def arqSuplInd(){
  imprimir "Criando arquivo: supl-ind.txt"    
  arquivo = Arquivo.novo('supl-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteDados = Dados.contabilidade.v1.creditoPropostaOrcamentaria;  
  campos = "propostaOrcamentaria(atoAutorizativo(numero, anoCriacao, dataCriacao),atoAbertura(numero, anoCriacao, dataSancao)), creditoOrcamentario(id,via)";
  filtro = "creditoOrcamentario.exercicio.ano = $exercicio";
  ordem = "propostaOrcamentaria.dataSancao";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem)
  percorrer (dadosBusca) { i ->
    lei = i.propostaOrcamentaria.atoAutorizativo.numero+(""+i.propostaOrcamentaria.atoAutorizativo.anoCriacao).direita(2)
    decreto = i.propostaOrcamentaria.atoAbertura.numero+(""+i.propostaOrcamentaria.atoAbertura.anoCriacao).direita(2)
    data = i.propostaOrcamentaria.atoAbertura.dataSancao.formatar('dd/MM/yyyy')
    conteudo = "$exercicio\t$ent\t$i.creditoOrcamentario.id\t$lei\t$decreto\t$data\t"
    se (i.creditoOrcamentario.via.expressao(~/ESPECIAL*/).encontrouPadrao()){
      conteudo += "60\t1\t2";//Especial
    }senao{
      conteudo += "58\t1\t1";
    }
    conteudo += "\t$data\tN\t\tN\tN\t\t\t\t0\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo); 
}

def arqMovSupIn(){
  imprimir "Criando arquivo: movsupin.txt"    
  arquivo = Arquivo.novo('movsupin.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteDados = Dados.contabilidade.v1.creditoPropostaOrcamentaria;  
  campos = "creditoOrcamentario(id, valor, despesa.numero)";
  filtro = "creditoOrcamentario.exercicio.ano = $exercicio and creditoOrcamentario.tipo = 'DESPESA'";
  ordem = "propostaOrcamentaria.dataSancao";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem)
  percorrer (dadosBusca) { i ->
    conteudo = "$exercicio\t$ent\t$i.creditoOrcamentario.id\t$i.creditoOrcamentario.despesa.numero\t1\t"+(""+i.creditoOrcamentario.valor).substituir('.',',')+"\t$i.id\t\t\t\t\t\t\t1\t"
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  fonteDados = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;  
  campos = "creditoOrcamentario(id), despesa.numero, valor";
  filtro = "creditoOrcamentario.exercicio.ano = $exercicio and tipo = 'DESPESA'";
  ordem = "creditoOrcamentario.dataSancao";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem)
  percorrer (dadosBusca) { i ->
    conteudo = "$exercicio\t$ent\t$i.creditoOrcamentario.id\t$i.despesa.numero\t2\t"+(""+i.valor).substituir('.',',')+"\t$i.id\t\t\t\t\t\t\t1\t"
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo); 
}

def arqClassifCont(){
  imprimir "Criando arquivo: classif_cont.txt"    
  arquivo = Arquivo.novo('classif_cont.txt', 'txt', [encoding: 'iso-8859-1' ]);
  arquivo.escrever("C_FORNECEDORES\tFornecedores do Exercício\tC"); arquivo.novaLinha();
  arquivo.escrever("C_RESULT_AUMENT_EXERC\tResultado Aumentativo do Exercício\tP"); arquivo.novaLinha();
  arquivo.escrever("C_RESULT_DIMINUT_EXERC\tResultado Diminutivo do Exercício\tP"); arquivo.novaLinha();
  arquivo.escrever("C_RESULT_PATRIMONIAL\tResultado Patrimonial\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SINTETICA\tContas sintéticas.\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_COMPENSADO\tSistema Compensado\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_CUSTOS\tSistema que registra os custos da gestão dos recursos e do patrimônio público.\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_FINANCEIRO\tSistema Financeiro\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_ORC_DESPESAS\tDespesas\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_ORC_RECEITAS\tReceitas\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_ORCAMENTARIO\tSistema Orçamentário\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SIST_PATRIMONIAL\tSistema Patrimonial\tP"); arquivo.novaLinha();
  arquivo.escrever("C_SUPERAVIT_PATRIMONIAL\tSuperávit Patrimonial\tP"); arquivo.novaLinha();
  arquivo.escrever("C_TRANSF_FINANC_CONCEDIDA\tTransferência Financeira Concedida\tP"); arquivo.novaLinha();
  arquivo.escrever("C_TRANSF_FINANC_RECEBIDA\tTransferência Financeira Recebida\tP"); arquivo.novaLinha();
  arquivo.escrever("C_VARIACAO_PATRIM_AUMENTATIVA\tContas de Variação Patrimonial Aumentativa\tP"); arquivo.novaLinha();
  arquivo.escrever("C_VARIACAO_PATRIM_DIMINUTIVA\tContas de Variação Patrimonial Diminutiva\tP"); arquivo.novaLinha();
  Resultado.arquivo(arquivo);
}

def arqClassifContConfig(){
  imprimir "Criando arquivo: classif_cont_config.txt"    
  arquivo = Arquivo.novo('classif_cont_config.txt', 'txt', [encoding: 'iso-8859-1' ]);
  arquivo.escrever("1\t$exercicio\tC_FORNECEDORES\t5\tFornecedores a Pagar do Exercício"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_RESULT_AUMENT_EXERC\t5\tResultado Aumentativo do Exercício"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_RESULT_DIMINUT_EXERC\t5\tResultado Diminutivo do Exercício"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_RESULT_PATRIMONIAL\t5\tResultado Patrimonial"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SINTETICA\t5\tAs contas pertencentes a esta classificação sempre devem ser sintéticas, nunca analíticas, conforme determinação do plano de contas a que ela está contida."); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_COMPENSADO\t5\tRegistra os atos de gestão cujos efeitos possam produzir modificações no patrimônio da entidade"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_CUSTOS\t5\tRegistra os custos da gestão dos recursos e do patrimônio público."); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_DESPESAS\t5\tContas do Sistema Orçamentário da Despesa (Fixação e Execução)"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_RECEITAS\t5\tContas do Sistema Orçamentário da Receita (Previsão e Execução)"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORCAMENTARIO\t5\tRegistra os atos e fatos relacionados ao planejamento e à execução orçamentária."); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_PATRIMONIAL\t5\tRegistra os fatos financeiros e não financeiros relacionados com as variações do patrimônio público."); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SUPERAVIT_PATRIMONIAL\t5\tDéficit / Superávit (Saldo Patrimonial)"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_CONCEDIDA\t5\tTransferência Financeira Concedida"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_RECEBIDA\t5\tTransferência Financeira Recebida"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_VARIACAO_PATRIM_AUMENTATIVA\t5\tContas de Variação Patrimonial Aumentativa"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_VARIACAO_PATRIM_DIMINUTIVA\t5\tContas de Variação Patrimonial Diminutiva"); arquivo.novaLinha();
  Resultado.arquivo(arquivo);
}

def arqClassifContMasc(){
  imprimir "Criando arquivo: classif_cont_masc.txt"    
  arquivo = Arquivo.novo('classif_cont_masc.txt', 'txt', [encoding: 'iso-8859-1' ]);
  arquivo.escrever("1\t$exercicio\tC_FORNECEDORES\t5\t213110101"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_RESULT_AUMENT_EXERC\t5\t4"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_RESULT_DIMINUT_EXERC\t5\t3"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_RESULT_PATRIMONIAL\t5\t2371101"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_COMPENSADO\t5\t7"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_COMPENSADO\t5\t8"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_CUSTOS\t5\t78"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_CUSTOS\t5\t88"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_DESPESAS\t5\t522"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_DESPESAS\t5\t622"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_RECEITAS\t5\t5211"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_RECEITAS\t5\t5212"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_RECEITAS\t5\t6211"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_RECEITAS\t5\t6212"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORC_RECEITAS\t5\t6213"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORCAMENTARIO\t5\t5"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_ORCAMENTARIO\t5\t6"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_PATRIMONIAL\t5\t1"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_PATRIMONIAL\t5\t2"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_PATRIMONIAL\t5\t3"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SIST_PATRIMONIAL\t5\t4"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_SUPERAVIT_PATRIMONIAL\t5\t237"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_CONCEDIDA\t5\t3511"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_CONCEDIDA\t5\t3512201"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_CONCEDIDA\t5\t3513"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_CONCEDIDA\t5\t3514"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_RECEBIDA\t5\t4511"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_RECEBIDA\t5\t4512201"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_RECEBIDA\t5\t4512209"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_RECEBIDA\t5\t4513"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_TRANSF_FINANC_RECEBIDA\t5\t4514"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_VARIACAO_PATRIM_AUMENTATIVA\t5\t4"); arquivo.novaLinha();
  arquivo.escrever("1\t$exercicio\tC_VARIACAO_PATRIM_DIMINUTIVA\t5\t3"); arquivo.novaLinha();
  Resultado.arquivo(arquivo);
}

def arqContInd(){
  imprimir "Criando arquivo: cont-ind.txt"    
  arquivo = Arquivo.novo('cont-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteDados = Dados.contabilidade.v1.contaContabil;  
  campos = "id, mascara, descricao, nivel, tipo, dataVigenciaInicial,funcao";
  filtro = "configuracao.id = $planoContas";
  ordem = "mascara";
  dadosBusca = fonteDados.busca(campos: campos, criterio: filtro, ordenacao: ordem)
  percorrer (dadosBusca) { i ->
    conteudo = "$ent\t"+(""+i.id).direita(6)+"\t\t$i.descricao\t$i.mascara\t$i.nivel\t"+i.tipo.esquerda(1)+"\t0\t\t"+i.dataVigenciaInicial.formatar('dd/MM/yyyy')
    conteudo += "\tN\t\t\t1\tN\tN\t1\t0\tN\t5\t$exercicio\t\tN\t\t\t$i.funcao\t"
    indicador = "0";
    if (i.tipo.esquerda(1) == "A"){
      switch (i.mascara) {
        case { it -> it.expressao(~/^1111*/).encontrouPadrao() }: indicador = "F"; break;
        case { it -> it.expressao(~/^1135*/).encontrouPadrao() }: indicador = "F"; break;
        case { it -> it.expressao(~/^1141*/).encontrouPadrao() }: indicador = "F"; break;
        case { it -> it.expressao(~/^1149*/).encontrouPadrao() }: indicador = "F"; break;
        case { it -> it.expressao(~/^21*/).encontrouPadrao() }: indicador = "F"; break;
        case { it -> it.expressao(~/^1*/).encontrouPadrao() }: indicador = "P"; break;
        case { it -> it.expressao(~/^2*/).encontrouPadrao() }: indicador = "P"; break;
      }
    }
    conteudo += "$indicador\t0\t\t\tN\t\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);  
}

def arqLancInd(){
  imprimir "Criando arquivo: lanc-ind.txt"    
  arquivo = Arquivo.novo('lanc-ind.txt', 'txt', [encoding: 'iso-8859-1' ]);
  fonteDados = Dados.contabilidade.v1.registroContabil;  
  campos = "registroContabilId, conta.id, conta.mascara, tipo, valor, historico, data";
  filtro = "";
  ordem = "data";
  dadosBusca = fonteDados.busca(campos: campos, ordenacao: ordem, parametros:["exercicio": exercicio,"entidadeId": entidade,"configuracaoPlanoContasId": planoContas])
  percorrer (dadosBusca) { i ->
    especificacao = i.historico;
    especificacao = Caracteres.expressao(especificacao, ~/[\n]/).substituirPor(" ");
    conteudo = "$exercicio\t$ent\t"+(""+i.conta.id).direita(6)+"\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t$i.tipo\t"
    conteudo += (""+i.valor).substituir('.',',')+"\t$especificacao\t"+i.data.formatar('dd/MM/yyyy')+"\t$dataAlteracao\t"
    switch (i.historico) {
      case { it -> it.expressao(~/^Início de exercício: inscrição de saldos iniciais*/).encontrouPadrao() }: conteudo += "*"; break;
      case { it -> it.expressao(~/^Encerramento de exercício: */).encontrouPadrao() }: conteudo += "F"; break;
    }
    conteudo += "\t$i.data.mes\t\t\t\t\t\t\t\tN"
    conteudo += "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t";
    switch (i.conta.mascara) {
      case { it -> it.expressao(~/^351*/).encontrouPadrao() }: conteudo  += "0"; break;
      case { it -> it.expressao(~/^451*/).encontrouPadrao() }: conteudo  += "0"; break;
    }
    conteudo += "\t\t$i.registroContabilId\t\t\t\t\t\t\t\t\t";
    arquivo.escrever(conteudo);
    arquivo.novaLinha();
  }
  Resultado.arquivo(arquivo);    
}

principal(); 
