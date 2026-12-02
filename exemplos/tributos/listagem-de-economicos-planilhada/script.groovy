removerAcentos = {a ->
  return a.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[í|î]/).substituirPor("i")  
  .expressao(~/[Í|Î]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú|û]/).substituirPor("u")
  .expressao(~/[Ú|Ü|Û]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")
}

chave = "";
mapaEconomico = [:];
atividade = []
listaEconomicosIds = []
anoAtual = Datas.hoje().ano
enumerador = importar "enumerador";

fonteEconomicos = Dados.tributos.v2.economicos;
fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteAtividades = Dados.tributos.v2.economico.atividades;

dadosEconomicos = fonteEconomicos.busca(ordenacao: "nome asc")

//MAPEANDO OS CAMPOS ADICIONAIS A SEREM BUSCADOS
camposSelecionados = parametros.camposAdicionais?.selecionados?.valor?.join(',')?:nulo
titulos = []
se(camposSelecionados!=nulo){
  dadosCamposAdicionais = Dados.tributos.v2.camposAdicionais.busca(criterio: "id in ($camposSelecionados) and tipoCadastro = 'ECONOMICOS'")
  percorrer (dadosCamposAdicionais) { i ->
    titulos << i.titulo
  }
  titulos = titulos.unique()
}

percorrer (dadosEconomicos) { iEc ->
  
  // VERIFICAÇÕES <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
  tipoDivida = ""
  possuiDivida = parametros.possuiDivida?.selecionado?.valor?:nulo;
  se(possuiDivida != nulo){
    apenasExecutada = parametros.apenasExecutada?.selecionado?.valor?:nulo;
    anoInicialDivida = parametros.anoInicialDivida?.valor?:1990;
    anoFinalDivida = parametros.anoFinalDivida?.valor?:2099;
    dividaNormal = Dados.tributos.v2.dividas.busca(criterio: "idEconomico = $iEc.id and ano >= $anoInicialDivida and ano <= $anoFinalDivida and executada = 'NAO' and situacaoDivida = 'ABERTO'",primeiro:true)? 'SIM' : 'NÃO'
    dividaExec = Dados.tributos.v2.dividas.busca(criterio: "idEconomico = $iEc.id and ano >= $anoInicialDivida and ano <= $anoFinalDivida and executada = 'SIM' and situacaoDivida = 'ABERTO'",primeiro:true)? 'SIM' : 'NÃO'    
    se(possuiDivida == 'SIM' && dividaNormal == 'NÃO' && dividaExec == 'NÃO'){continuar()}
    se(possuiDivida == 'NÃO' && (dividaNormal == 'SIM' || dividaExec == 'SIM')){continuar()}
    se(possuiDivida == 'SIM' && apenasExecutada == 'SIM' && dividaExec == 'NÃO'){continuar()}
    se(dividaNormal == 'NÃO' && dividaExec == 'SIM'){tipoDivida = "AJUIZADA"}
    se(dividaNormal == 'SIM' && dividaExec == 'NÃO'){tipoDivida = "NORMAL"}
    se(dividaNormal == 'SIM' && dividaExec == 'SIM'){tipoDivida = "AMBAS"}
  }
  
  // VERIFICAÇÕES (FIM) <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
  
  chave = iEc.id
  criterioAtividades = 'principal = "SIM"';
  pessoaCNPJ = fonteContribuintes.busca(criterio : 'id = ' + iEc.contribuinte.id, primeiro : true);
  atividadeFinded = fonteAtividades.busca(criterio: criterioAtividades, campos: "principal, atividade(codigoCnae, descricao)", parametros : [idEconomico  : chave]).each { itemAtividade ->
    
    if(itemAtividade.principal.valor == 'SIM'){
      atividade << [
        cnae : itemAtividade.atividade.codigoCnae,
        descricaoAtividade : itemAtividade?.atividade?.descricao
      ];
    }else{
      atividadeSecundaria << [
        cnae : itemAtividade.atividade.codigoCnae,
        descricaoAtividade : itemAtividade?.atividade?.descricao
      ];
    }
    
    responsavel = Dados.tributos.v2.economicos.historico.busca(ordenacao: "dhAlteracao desc",parametros:["idEconomico":iEc.id]).findAll{it.campo == 'responsavel'}[0]?.atual?:""
    inscEstadual = Dados.tributos.v2.economicos.historico.busca(ordenacao: "dhAlteracao desc",parametros:["idEconomico":iEc.id]).findAll{it.campo == 'inscricaoEstadual'}[0]?.atual?:""
    email = Dados.tributos.v2.economicos.historico.busca(ordenacao: "dhAlteracao desc",parametros:["idEconomico":iEc.id]).findAll{it.descricaoCampoItem == 'E-mail'}[0]?.atual?:""
    numeroTelefone = Dados.tributos.v2.economicos.historico.busca(ordenacao: "dhAlteracao desc",parametros:["idEconomico":iEc.id]).findAll{it.descricaoCampoItem == 'Número'}[0]?.atual?:""
    
    
    //imprimir "contribuinteId: $pessoaCNPJ"
    se(!mapaEconomico[chave]){
      mapaEconomico[chave] = [
        codigo: iEc.codigo,
        nomeEconomico: iEc.nome,
        cpfCnpj: iEc.contribuinte.cpfCnpj?: "Não informado",
        contribuinte: iEc.contribuinte.nome,
        tipoPessoa: iEc.contribuinte.tipoPessoa.valor,
        telefone: pessoaCNPJ.telefone,
        email: iEc.contribuinte?.email?:"",
        endereco: iEc.enderecoFormatado?: "Não informado",
        bairro: iEc.bairro.nome,
        cidade: iEc.municipio.nome,
        cep: iEc.cep,
        situacao: iEc.situacao.valor,
        dtSituacao: iEc.dtSituacao.formatar('dd/MM/yyyy'),
        dhInicioAtividade: iEc.dhInicioAtividade.formatar('dd/MM/yyyy'),
        regimeCobrancaIss: iEc.regimeCobrancaIss.valor,
        principal: itemAtividade?.atividade?.descricao,
        cnae: itemAtividade.atividade.codigoCnae,
        optanteSimples: pessoaCNPJ?.optanteSimplesNacional?.valor,
        porteEmpresa: enumerador.converter(pessoaCNPJ?.pessoaJuridica?.porteEmpresa)?.descricao?:"Não informado",
      ]
    }
  }
  listaEconomicosIds << chave
}

//CAPTURA DE CAMPOS ADICIONAIS
se(titulos.size() > 0){
  dadosCamposAdicionais = [:]  
  listaEconomicosIds.each { blocoIds ->
    percorrer(titulos){t->
      dadosBloco = Dados.tributos.v2.economico.camposAdicionais.busca(criterio: "id is not null and campoAdicional.titulo = '$t'",parametros:["idEconomico":blocoIds]).collect{it}
      dadosBloco.each{b->
        dadosCamposAdicionais[b.idEconomico,b.campoAdicional.titulo] = b.texto ? removerAcentos(b.texto) : b.opcoes ? removerAcentos(b.opcoes) : b.vlCampo ?: "-"
      }    
    }
  }
}
//CAPTURA DE CAMPOS ADICIONAIS

rec = Arquivo.novo('economico.html', 'txt');

rec.escrever('<table>');
rec.novaLinha();  
rec.escrever('<tr>');
rec.novaLinha();    
rec.escrever('<th>Codigo</th>');
rec.novaLinha();  
rec.escrever('<th>Razao Social</th>');
rec.novaLinha()
rec.escrever('<th>CPF/CNPJ</th>');
rec.novaLinha();
rec.escrever('<th>Tipo Pessoa</th>');
rec.novaLinha();
rec.escrever('<th>Porte</th>');
rec.novaLinha();
rec.escrever('<th>Telefone</th>');
rec.novaLinha();
rec.escrever('<th>Email</th>');
rec.novaLinha();
rec.escrever('<th>Endereco</th>');
rec.novaLinha();
rec.escrever('<th>Bairro</th>');
rec.novaLinha();
rec.escrever('<th>Cidade</th>');
rec.novaLinha();
rec.escrever('<th>CEP</th>');
rec.novaLinha();
rec.escrever('<th>Situacao</th>');
rec.novaLinha();
rec.escrever('<th>Data Situacao</th>');
rec.novaLinha();
rec.escrever('<th>Data Inicio Atividade</th>');
rec.novaLinha();
rec.escrever('<th>Regime Cobrança ISS</th>');
rec.novaLinha();
rec.escrever('<th>Atividade Principal</th>');
rec.novaLinha();
rec.escrever('<th>CNAE</th>');
rec.novaLinha();
rec.escrever('<th>Optante Simples</th>');
rec.novaLinha();
rec.escrever('<th>Inscricao Estadual</th>');
rec.novaLinha();
se (possuiDivida != nulo) {
  rec.escrever('<th>Tipo Divida</th>')
  rec.novaLinha()
}
percorrer(titulos){t-> 
  nome = removerAcentos("$t")
  rec.escrever('<th>'+nome+'</th>')
  rec.novaLinha() 
}
rec.escrever('</tr>');
rec.novaLinha();

mapaEconomico.each{k,v ->
  chaveEconomico = k
  imprimir "Dados " + v;
  rec.escrever('<tr>');
  rec.novaLinha();
  rec.escrever('<td>'+v.codigo+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+removerAcentos(v.nomeEconomico)+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+"'"+v.cpfCnpj+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+removerAcentos(v.tipoPessoa)+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+removerAcentos(v.porteEmpresa)+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.telefone+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.email+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+removerAcentos(v.endereco)+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+removerAcentos(v.bairro)+'</td>');
  rec.novaLinha();
    rec.escrever('<td>'+removerAcentos(v.cidade)+'</td>');
  rec.novaLinha();
    rec.escrever('<td>'+removerAcentos(v.cep)+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+removerAcentos(v.situacao)+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.dtSituacao+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.dhInicioAtividade+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.regimeCobrancaIss+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.principal+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.cnae+'</td>');
  rec.novaLinha();
  rec.escrever('<td>'+v.optanteSimples+'</td>');
  rec.novaLinha();
  /*
rec.escrever('<td>'+v.responsavel+'</td>');
rec.novaLinha();
*/
  rec.escrever('<td>'+v.inscEstadual+'</td>');
  rec.novaLinha();
  se (possuiDivida != nulo) {
    rec.escrever('<td>'+tipoDivida+'</td>')
    rec.novaLinha()
  }
  percorrer(titulos){t->
    rec.escrever('<td>'+dadosCamposAdicionais[chaveEconomico,t]?:"-"+'</td>')
    rec.novaLinha()  
  }
}
rec.escrever('</tr>');
rec.novaLinha();

rec.escrever('</table>');


Resultado.arquivo(rec, 'listagem_economicos.xls', 'economicos');

