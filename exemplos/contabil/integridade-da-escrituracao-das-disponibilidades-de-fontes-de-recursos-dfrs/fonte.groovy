utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  dataAtual: Esquema.caracter,
  listaRecursos: Esquema.lista(Esquema.objeto([
    numeroRecursoFormatado : Esquema.caracter,
    numeroRecurso: Esquema.caracter,
    descricaoRecurso: Esquema.caracter,
    valorCaixa: Esquema.numero,
    valorDisponivel: Esquema.numero,
    valorComprometido: Esquema.numero,
    valorObrigacoes: Esquema.numero,
    valorControle: Esquema.numero,
    valorDiferencaC:Esquema.numero,
    valorDiferencaF:Esquema.numero,
    valorDiferencaH:Esquema.numero
  ])),
  totalvalorCaixa: Esquema.numero,
  totalvalorDisponivel: Esquema.numero,
  totalvalorComprometido: Esquema.numero,
  totalvalorObrigacoes: Esquema.numero,
  totalvalorControle: Esquema.numero,
  totalvalorDiferencaC: Esquema.numero,
  totalvalorDiferencaF: Esquema.numero,
  totalvalorDiferencaH: Esquema.numero,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);  

exercicio          = parametros.exercicio.valor;
consolidado        = parametros.consolidado?.selecionado?.valor;
entidades          = parametros.entidades?.selecionados?.valor?:nulo;
dataFim            = parametros.dataFim.valor.formatar("yyyy-MM-dd");
saldosIniciais     = parametros.saldosIniciais.selecionado.valor;
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:nulo;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:nulo;
recurso            = parametros.recurso.selecionados?.valor?:nulo;
assinantes         = parametros.assinantes?.valor?:nulo;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null

if(p_conteudoNivel != null && p_nivelRecurso == null){
    suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){ // quando tiver filtro por recurso e por nível deve 
    suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
    suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")

}

dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

totalvalorCaixa=0.0;
totalvalorDisponivel=0.0;
totalvalorComprometido=0.0;
totalvalorObrigacoes=0.0;
totalvalorControle=0.0;
totalvalorDiferencaC=0.0;
totalvalorDiferencaF=0.0;
totalvalorDiferencaH=0.0;

fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N" && entidades != nulo){
  entidade = entidades;
  entidade = Caracteres.esquerda(""+entidade,500)
  entidade = Caracteres.substituir(entidade,"]", "");
  entidade = Caracteres.substituir(entidade,"[", "");
  
  criterioEntidades = "id in ($entidade)"
}else{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
listaEntidadeAux = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
  listaEntidadeAux << e.id
}

entidade = listaEntidade;
entidade = Caracteres.esquerda(""+entidade,500)
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");

utilitariosCloud = importar('utilitarios_contabil_cloud');
configuracoesOrcamentarias = utilitariosCloud.configuracoesCloud(exercicio);
idConfiguracaoRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"} ;
idConfig = idConfiguracaoRecurso["id"];

mapaRecurso = [:];

fonteRecursos = Dados.contabilidade.v1.recursos;
camposRecursos= "id,configuracao(id, emUso), numeroFormatado, numero, descricao, tipo, superavitFinanceiro, recursoSuperavitFinanceiro(id,numero,numeroFormatado,superavitFinanceiro)";
ordenacaoRecursos = "numero asc";
criterioRecursos = "configuracao.id = $idConfig";

if(p_tipoRecurso == "ORDINARIO"){
    criterioRecursos += " and tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO"){
    criterioRecursos += " and tipo = 'VINCULADO'";
}

if(p_categoriaRecurso == 'PRINCIPAL'){
    criterioRecursos += " and superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
    criterioRecursos += " and superavitFinanceiro = true"
}

def filtroList = []
def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configRecurso?.id?:null
def niveisRecurso = []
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
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
    for(it in p_conteudoNivel){
        def aux = nvRecurso.digitos - "$it".tamanho()
        if(aux < 0){
            suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
        }
        filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    criterioRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})" //
}

if(recurso) { 
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioRecursos += " and (id in ($recurso) or recursoSuperavitFinanceiro.id in ($recurso))";
}

dadosRecursos = fonteRecursos.busca(campos: camposRecursos ,criterio:criterioRecursos, ordenacao: ordenacaoRecursos);

percorrer (dadosRecursos) { itemRecursos ->
  
  chaveMapaRecurso = [ numeroRecurso: itemRecursos.numero]
  
  if(!mapaRecurso[chaveMapaRecurso]){
    mapaRecurso[chaveMapaRecurso] = [
      numeroRecurso: itemRecursos.numero,
      numeroRecursoFormatado : itemRecursos.numeroFormatado,
      descricaoRecurso: itemRecursos.descricao,
      valorCaixa: 0.0,
      valorDisponivel: 0.0,
      valorComprometido: 0.0,
      valorObrigacoes: 0.0,
      valorControle: 0.0
    ]
  }    
}
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(assinantes)

percorrer (listaEntidade){ entidades->
  
  camposBP = "conta(mascara,mascaraFormatada,mascaraReduzidaFormatada,descricao,tipo,nivel),mes,identificacao,valorDebito,valorCredito,"
  camposBP += "contaCorrente(componentes(posicao,propriedade,valor),lote,descricao)";  
  
  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = " +entidades+ " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0; 
  
  ordenacaoBP = "conta.mascara asc";  
  
  p_BP =  [exercicio: exercicio, 
           entidadeId: entidades, 
           configuracaoPlanoContasId: p_configPlanoContas
          ]
  
  criterioBP = "identificacao.tipo != 'E' and (((conta.mascara like '1*') or (conta.mascara like '7211*') or (conta.mascara like '82114*') or (conta.mascara like '6221301*') or (conta.mascara like '6311*') or (conta.mascara like '82112*') or (conta.mascara like '82113*') or (conta.mascara like '2*') or (conta.mascara like '82111*')) and data <= $dataFim) and (descricao = 'Destinação de recurso')" 
  
  if(saldosIniciais == 'S'){
  	criterioBP += "and identificacao.tipo in ('I','A')" 
  }
  balanceteCC = Dados.contabilidade.v1.balanceteMensalContaCorrente.busca(campos: camposBP, criterio: criterioBP, ordenacao: ordenacaoBP, parametros: p_BP);
  
  percorrer(balanceteCC){ bRecursos ->
    valorCaixa  = 0.0;
    valorCaixa1 = 0.0;
    valorDisponivel = 0.0;
    valorComprometido = 0.0;
    valorObrigacoes = 0.0;
    valorControle = 0.0;
    
    atributoContaCorrente = bRecursos.contaCorrente.componentes.propriedade;
    atributoContaCorrente = (""+atributoContaCorrente).substituir("[","").substituir("]","");
    valorComponenteContaCorrente  = bRecursos.contaCorrente.componentes.valor;
    valorComponenteContaCorrente  = (""+valorComponenteContaCorrente).substituir("[","").substituir("]","");  
    descricaoContaCorrente  = bRecursos.contaCorrente.descricao;
    valorComponentePosicao = bRecursos.contaCorrente.componentes.posicao;
    valorComponentePosicao = (""+valorComponentePosicao).substituir("[","").substituir("]","");  
    
    idConta = bRecursos.conta.id;
    mascaraLimpa = bRecursos.conta.mascara;
    posicao = bRecursos.contaCorrente.componentes.posicao[0];
    valorRecursos = bRecursos.contaCorrente.componentes.valor[0];
    posicao2 = bRecursos.contaCorrente.componentes.posicao[1];
    descRecursos = bRecursos.contaCorrente.componentes.valor[1];
    
    if (posicao.equals(1)) {
      mascaraLimpa = valorRecursos;
    }
    if (posicao2.equals(2)) {
      descricaoRecurso = descRecursos;
    } 
    
    chaveMapaRecurso = [
      numeroRecurso: mascaraLimpa
    ];    
    
    //Caixa e equivalentes de caixa e Créditos (1)
    if(bRecursos.conta.mascara.subTexto(0,1) == "1"){     
      valorCaixa = Numeros.arredonda((bRecursos.valorDebito - bRecursos.valorCredito),2);
    }
    
    //Disponível (7211,82114)
    if(bRecursos.conta.mascara.subTexto(0,4) == "7211" || bRecursos.conta.mascara.subTexto(0,5) == "82114"){
      valorDisponivel = Numeros.arredonda((bRecursos.valorDebito - bRecursos.valorCredito),2);
    }
    
    //Obrigações (2,6221301,6311)
    if(bRecursos.conta.mascara.subTexto(0,1) == "2" || bRecursos.conta.mascara.subTexto(0,7) == "6221301" || bRecursos.conta.mascara.subTexto(0,4) == "6311"){
      valorObrigacoes = Numeros.arredonda((bRecursos.valorCredito - bRecursos.valorDebito),2);      
    }
    
    //Comprometido (82112,82113) 
    if(bRecursos.conta.mascara.subTexto(0,5) in ["82112","82113"]){
      valorComprometido = Numeros.arredonda((bRecursos.valorCredito - bRecursos.valorDebito),2);
    }
    
    //Controle (82111)    
    if(bRecursos.conta.mascara.subTexto(0,5) == "82111"){  
      valorControle = Numeros.arredonda((bRecursos.valorCredito - bRecursos.valorDebito),2);
    }
    
    if(mapaRecurso[chaveMapaRecurso]) {
      mapaRecurso[chaveMapaRecurso] << [
        valorCaixa: mapaRecurso[chaveMapaRecurso].valorCaixa + valorCaixa,
        valorDisponivel: mapaRecurso[chaveMapaRecurso].valorDisponivel + valorDisponivel,
        valorComprometido: mapaRecurso[chaveMapaRecurso].valorComprometido + valorComprometido,
        valorObrigacoes: mapaRecurso[chaveMapaRecurso].valorObrigacoes + valorObrigacoes,
        valorControle: mapaRecurso[chaveMapaRecurso].valorControle + valorControle
      ];    
    }else if(recurso == nulo && p_nivelRecurso == nulo && p_tipoRecurso == "TODOS" && p_categoriaRecurso == "TODOS"){ // TODO : if para resolve problema de lages (conversão recurso) para expor os problemas que lá temos
                               // @CON-33282 e @CON-77789: Incluída condição para que adicione novos recursos, somente quando não houver filtro aplicado pelo usuário
      mapaRecurso[chaveMapaRecurso] = [
        numeroRecurso: mascaraLimpa,
        numeroRecursoFormatado : mascaraLimpa,
        descricaoRecurso: "",
        valorCaixa: valorCaixa,
        valorDisponivel: valorDisponivel,
        valorComprometido: valorComprometido,
        valorObrigacoes: valorObrigacoes,
        valorControle: valorControle
      ];    
    }
  }
}
listaRecursos = [];

mapaRecurso.each{chave, valor ->  
  if(chave.numeroRecurso != "N/A" && (valor.valorCaixa != 0 || valor.valorDisponivel != 0 || valor.valorComprometido != 0 || valor.valorObrigacoes != 0 || valor.valorControle != 0)){
    valorDiferencaC = 0.0;
    valorDiferencaF = 0.0;
    valorDiferencaH = 0.0;
    
    valorDiferencaC = valor.valorCaixa - valor.valorDisponivel;
    valorDiferencaF = valor.valorObrigacoes - valor.valorComprometido;
    valorDiferencaH = valor.valorCaixa - valor.valorObrigacoes - valor.valorControle;
    
    listaRecursos << [
      numeroRecurso: chave.numeroRecurso,
      descricaoRecurso: valor.descricaoRecurso,
      numeroRecursoFormatado: valor.numeroRecursoFormatado,
      valorCaixa: valor.valorCaixa,
      valorDisponivel: valor.valorDisponivel,
      valorComprometido: valor.valorComprometido,
      valorObrigacoes: valor.valorObrigacoes,
      valorControle: valor.valorControle,
      valorDiferencaC:valorDiferencaC,
      valorDiferencaF:valorDiferencaF,
      valorDiferencaH:valorDiferencaH 
    ];  
    totalvalorCaixa        = totalvalorCaixa + valor.valorCaixa;
    totalvalorDisponivel   = totalvalorDisponivel+valor.valorDisponivel;
    totalvalorComprometido = totalvalorComprometido+valor.valorComprometido;
    totalvalorObrigacoes   = totalvalorObrigacoes+valor.valorObrigacoes;
    totalvalorControle     = totalvalorControle+valor.valorControle;
    totalvalorDiferencaC   = totalvalorDiferencaC+valorDiferencaC;
    totalvalorDiferencaF   = totalvalorDiferencaF+valorDiferencaF;
    totalvalorDiferencaH   = totalvalorDiferencaH+valorDiferencaH;
  }
}  

aux = [
  listaRecursos: listaRecursos,
  dataAtual: dataAtual,
  listaAssinaturas: listaAssinaturas,
  totalvalorCaixa: totalvalorCaixa,
  totalvalorDisponivel:totalvalorDisponivel,
  totalvalorComprometido: totalvalorComprometido,
  totalvalorObrigacoes: totalvalorObrigacoes,
  totalvalorControle: totalvalorControle,
  totalvalorDiferencaC: totalvalorDiferencaC,
  totalvalorDiferencaF: totalvalorDiferencaF,
  totalvalorDiferencaH: totalvalorDiferencaH,
  siaficIdentificacao: siaficIdentificacao
]
imprimir JSON.escrever(aux)
fonte.inserirLinha(aux);

retornar fonte;