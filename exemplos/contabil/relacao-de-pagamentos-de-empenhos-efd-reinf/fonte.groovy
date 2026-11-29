utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  entidade: Esquema.caracter,
  exercicio: Esquema. numero,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  data: Esquema.data,
  numero: Esquema.numero,
  valor: Esquema.numero,
  tipo: Esquema.caracter,
  numCadastro: Esquema.caracter,
  despNatNum: Esquema.numero,
  recVinNum: Esquema.caracter,
  desAcNum: Esquema.numero,
  despNum: Esquema.numero,
  contaBancariaNum: Esquema.caracter,
  contaBancariaDig: Esquema.caracter,
  empExerAno: Esquema.numero,
  valorTotalPagamento: Esquema.numero,
  siaficIdentificacao : Esquema.caracter,
  listaAssinaturas : Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
]

fonte = Dados.dinamico.v2.novo(esquema);

entidade = parametros.entidade?.valor?:null;
dataInicio = parametros.dataInicio?.valor?:null;
dataFim = parametros.dataFim?.valor?:null;
exercicio = parametros.exercicio?.valor?:null;
credor  = parametros.credor.valor?:null;
natureza = parametros.natureza?.valor?:null;
anoProcesso = parametros.anoProcesso?.valor?:null;
numeroProcesso = parametros.numeroProcesso?.valor?:null;
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:null;
recurso = parametros.recurso?.valor?:null;
assinatura = parametros.assinatura?.valor?:null;

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: assinatura, entidade: entidade)

if(p_conteudoNivel != null && p_nivelRecurso == null){
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
    suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
    suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
}

//Verifica se existe troca de configuração de recursos de um exercício para o outro para mostrar o recurso de acordo com a configuração atual
hasTrocaConfiguracao = false;

configuracoesOrcamentarias = utilitarios.configuracoesCloud(Datas.ano(dataFim));
configuracoesOrcamentariasAux = utilitarios.configuracoesCloud(exercicio ? exercicio : (Datas.ano(dataFim) - 1));

if(configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id != configuracoesOrcamentariasAux.find{item -> item.configuracao == "RECURSO"}.id) {hasTrocaConfiguracao = true}

idRecurso          = hasTrocaConfiguracao ? configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"} : configuracoesOrcamentariasAux.find{item -> item.configuracao == "RECURSO"};
mascaraRecurso     = utilitarios.formatacaoMascara(idRecurso);


listaEntidade = [];
if(entidade == null) {
    percorrer(Dados.suite.licenciamento.v1.entidades.busca(campos:"id",criterio: "id > 0")){ e ->
    listaEntidade << e.id;
    }
}else{
    listaEntidade = entidade.split(",")
}

filtroPagamentos = "empenho.entidade.id in (${listaEntidade.join(',')})" 

if(credor){
  filtroPagamentos += " and empenho.credor.id in ($credor)"; 
}

if(exercicio){
  filtroPagamentos += " and empenho.exercicio.ano = $exercicio" 
}else {
  filtroPagamentos += " and empenho.exercicio.ano = ${Datas.ano(dataFim)}" 
}

if(anoProcesso){
  filtroPagamentos += " and empenho.processoAdministrativo.anoProcesso in ($anoProcesso)";
}
  
if(numeroProcesso){
  filtroPagamentos += " and empenho.processoAdministrativo.numeroProcesso in ($numeroProcesso)";
}

// Adiciona filtro pela categoria do recurso
if(p_categoriaRecurso == 'PRINCIPAL'){
    filtroPagamentos += " and recurso.superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
    filtroPagamentos += " and recurso.superavitFinanceiro = true"
}

// Adiciona filtro pelo nível e conteúdo do nível do recurso
filtroList = []
idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = ${dataFim.format("yyyy")}", primeiro : true)?.configRecurso?.id?:null
niveisRecurso = []
if(p_conteudoNivel != null){
    if(idConfigRecurso == null){
        suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
    }
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
        campos: "nivel, descricao, digitos",
        criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    for(it in p_conteudoNivel){
        if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
            suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
        }
    }
    //p_conteudoNivel = p_conteudoNivel.collect{Integer.valueOf(it)}
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
    for(it in p_conteudoNivel){
        def aux = nvRecurso.digitos - "$it".tamanho()
        if(aux < 0){
            suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
        }
        // imprimir "numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'"
        filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroPagamentos += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
}
  
if(recurso) {
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(", ","','");
    filtroPagamentos += " and recurso.id in ($recurso)";
}
  
if(natureza) {
    natureza = natureza.dividir(~/,/);
    filtroPagamentos += " and (";
    percorrer(natureza) {
        if(indice == 0){
        filtroPagamentos += "empenho.despesa.natureza.numero like '$item%'"; 
        } else {
        filtroPagamentos +=" or empenho.despesa.natureza.numero like '$item%'"; 
        }    
    }
    filtroPagamentos += ")";
}

mapaRecursos = [:];
mascarasRecursos = [:];

if(hasTrocaConfiguracao){

  fonteRecursosEmpenhosExercicios = Dados.contabilidade.v1.recursosEmpenhosExercicios;

  dadosRecursosEmpenhosExercicios = fonteRecursosEmpenhosExercicios.busca(criterio: filtroPagamentos,
                                                                          campos: "exercicio.ano, empenho.id, recurso(numero)",
                                                                          ordenacao: "empenho.exercicio.ano asc")

  for (itemRecursosEmpenhos in dadosRecursosEmpenhosExercicios) { 
    mapaRecursos[itemRecursosEmpenhos.empenho.id] = [ exercicioAno: itemRecursosEmpenhos.exercicio.ano,
                                                      numeroRecurso: itemRecursosEmpenhos.recurso.numero ]
  }
  mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
    mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
  }

}

if(mapaRecursos.size() > 0){
  listaIds = mapaRecursos.collect{it.key};
  filtroPagamentos = "empenho.exercicio.ano = $exercicio";
}else{
  listaIds = []; 
  if(recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){ filtroPagamentos = filtroPagamentos.replaceAll("recurso.","empenho.recursoVinculo.recurso.") }
}

filtroPagamentos += " and data >= ${dataInicio.format("yyyy-MM-dd")} and data <= ${dataFim.format("yyyy-MM-dd")}"

//imprimir "filtroPagamentos: $filtroPagamentos"

fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos

camposPagamentos = "entidade.id, empenho.id, entidade.nome, exercicio.ano, empenho.numero, empenho.tipo, empenho.valor, data,"
camposPagamentos += "empenho.recursoVinculoDetalhamento.recurso.numero, empenho.recursoVinculo.recurso.numero, empenho.numeroCadastro.numero,empenho.identificador,"
camposPagamentos += "empenho.credor.nome,empenho.credor.id,empenho.credor.credorJuridica.pessoaJuridica.optanteSimples, empenho.credor.credorFisica.pessoaFisica.cpf, empenho.despesa.natureza.numero,"
camposPagamentos += "empenho.despesa.numero, empenho.despesa.acao.numero, empenho.despesa.natureza.numero, numeroCadastro.numero,"
camposPagamentos += "empenho.credor.credorJuridica.pessoaJuridica.cnpj, valorTotalPagamento, empenho.exercicio.ano,"
camposPagamentos += "baixa.contaBancariaEntidade.conta.numero, baixa.contaBancariaEntidade.conta.digito,"
camposPagamentos += "empenho.processoAdministrativo.numeroProcesso, empenho.processoAdministrativo.anoProcesso"

for(it in (listaIds.size() > 0 ? listaIds.collate(100) : 1)){

    newCriterio = listaIds.size() > 0 ? filtroPagamentos.concat(" and empenho.id in (${it.join(',')})") : filtroPagamentos;

    dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPagamentos,criterio: newCriterio)

   dadosPagamentosEmpenhos = dadosPagamentosEmpenhos.findAll{it.empenho.credor.credorJuridica.pessoaJuridica.optanteSimples == true};
     dadosPagamentosEmpenhos.each{imprimir it}
  
  
    for (ft in dadosPagamentosEmpenhos){ 

        if(ft.empenho.credor.credorFisica.pessoaFisica.cpf!= null){
            cpfCnpj = ft.empenho.credor.credorFisica.pessoaFisica.cpf
        }else{
            cpfCnpj = ft.empenho.credor.credorJuridica.pessoaJuridica.cnpj
        }

        if(mapaRecursos[ft.empenho.id]){
            map = mapaRecursos[ft.empenho.id];
            numeroRec = utilitarios.formatarCampo(mascarasRecursos[map.exercicioAno], map.numeroRecurso);
        }else{
            numeroRec = (ft?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(mascaraRecurso,ft.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(mascaraRecurso,ft.empenho.recursoVinculo.recurso.numero))
        }

        fonte.inserirLinha([
            entidade: ft.entidade.nome,
            exercicio: ft.empenho.exercicio.ano,
            nome: ft.empenho.credor.nome,
            cpfCnpj: cpfCnpj,
            data: ft.data,
            numero: ft.empenho.numero,
            valor: ft.empenho.valor,
            tipo: ft.empenho.tipo,
            numCadastro: ft.numeroCadastro.numero?:"",
            despNatNum: ft.empenho.despesa.natureza.numero,
            recVinNum: numeroRec,
            desAcNum: ft.empenho.despesa.acao.numero.take(1) + "." + ft.empenho.despesa.acao.numero.substring(1,4),
            despNum: ft.empenho.despesa.numero,
            contaBancariaNum: ft.baixa.contaBancariaEntidade.conta.numero?:"",
            contaBancariaDig: ft.baixa.contaBancariaEntidade.conta.digito?:"",
            valorTotalPagamento: ft.valorTotalPagamento,
            empExerAno: ft.empenho.exercicio.ano,
            siaficIdentificacao: siaficIdentificacao,
            listaAssinaturas: listaAssinaturas
        ])
    }
}

retornar fonte;