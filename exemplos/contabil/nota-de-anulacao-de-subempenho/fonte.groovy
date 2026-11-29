// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// criando esquema
esquema = [
  tipoEmpenho : Esquema.caracter,
  numeroOrgao : Esquema.caracter,
  descricaoOrgao : Esquema.caracter,
  numeroUnidade : Esquema.caracter,
  descricaoUnidade : Esquema.caracter,
  numeroFuncional : Esquema.caracter,
  descricaoFuncional : Esquema.caracter,
  numeroProjAtiv : Esquema.caracter,
  descricaoProjAtiv : Esquema.caracter,
  numeroNaturezaDespesa : Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  totalA : Esquema.numero,
  numeroSubEmpenho : Esquema.caracter,
  dataAnlSubEmpenho : Esquema.data,
  valorAnlSubEmpenho : Esquema.numero,
  valorSubEmpenho : Esquema.numero,
  valorAnlSubEmpenhosAnteriores : Esquema.numero,
  valorSomaSubEmpenho: Esquema.numero,
  valorDotacao: Esquema.numero,
  valorAtualizado: Esquema.numero,
  valorAlteracao: Esquema.numero,
  totalB : Esquema.numero,
  totalAB : Esquema.numero,
  nomeCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  banco : Esquema.caracter,
  agencia : Esquema.caracter,
  conta : Esquema.caracter,
  tipoConta : Esquema.caracter,
  telefone :  Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  especificacaoSubEmpenho : Esquema.caracter,
  motivoAnulacaoSubEmpenho: Esquema.caracter,
  fonteRecursoEmpenho : Esquema.caracter,
  valorGeral : Esquema.caracter,
  fundamentoLegal : Esquema.caracter,
  modalidadeLicitacao : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  numeroAnoContrato : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

idsAmbiente = parametros.id.selecionados.valor
isAmbiente = (Integer.valueOf(String.valueOf(idsAmbiente.min())) != 0) ? true: false
//imprimir "isAmbiente >> $isAmbiente"

// acessando os dados do parâmetro
numerosSubEmpenhos = parametros.numerosSubEmpenhos.selecionados.valor;
se (numerosSubEmpenhos != nulo){
  numerosSubEmpenhos = numerosSubEmpenhos.join(',')
}

assinatura = parametros.assinatura?.valor?:nulo;

listaIdsSubEmpenhos = [];
listaIdsEmpenhos   = []; 
ordemAcertividadeAssinatura = [:];

/*Parametros do Relatório*/
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;

if(!isAmbiente && (!entidade || !numerosSubEmpenhos || !exercicio)){
  suspender("Para emissão deste relatório deve ser informados Exercício, Entidade e o número de uma ou mais Anulações de Sub Empenho!");
}

// se (entidade != nulo) {
//   entidade = entidade.join(',')
// }

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

/*
CRIANDO A CHAMADA DE ANULACOES DE SUBEMPENHOS
*/

fonteSubEmpenhos = Dados.contabilidade.v1.subempenhos.anulacoes; 
camposSubEmpenhos  = "id,anulacao.entidade(id,nome),anulacao.exercicio.ano,anulacao.valor,anulacao.data,anulacao.motivo,subempenho(especificacao,numero,valor),";
camposSubEmpenhos += "subempenho.empenho(id,valor,data,tipo,identificador,especificacao),subempenho.empenho.numeroCadastro.numero,subempenho.empenho.natureza(numero,descricao),";
camposSubEmpenhos += "subempenho.empenho.despesa.programa(numero,descricao),subempenho.empenho.despesa.acao(numero,descricao),subempenho.empenho.despesa.organograma(numero,descricao),";
camposSubEmpenhos += "subempenho.empenho.despesa.organograma.organogramaPai(numero,descricao),subempenho.empenho.despesa.funcao(numero,descricao),subempenho.empenho.despesa.subfuncao(numero,descricao),";
camposSubEmpenhos += "subempenho.empenho.recursoVinculo.recurso(superavitFinanceiro, numero,descricao,tipo),subempenho.empenho.despesa.id, ";
camposSubEmpenhos += "subempenho.empenho.contaBancariaCredor(id(contaId), padrao, conta(numero, digito, tipo, banco(numeroBanco, nome), agencia(numeroAgencia, digitoAgencia, nome))),";
camposSubEmpenhos += "subempenho.empenho.credor(id,nome,tipo,inscricaoEstadual),subempenho.empenho.credor.credorFisica.pessoaFisica(rg,cpf),subempenho.empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
camposSubEmpenhos += "subempenho.empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),subempenho.empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),subempenho.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposSubEmpenhos += "subempenho.empenho.divida.credor(id,nome,tipo,inscricaoEstadual),subempenho.empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),subempenho.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposSubEmpenhos += "subempenho.empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),subempenho.empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),subempenho.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
camposSubEmpenhos += "subempenho.empenho.processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposSubEmpenhos += "subempenho.empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposSubEmpenhos += "subempenho.empenho.recursoVinculoDetalhamento.recurso(numero, superavitFinanceiro, descricao),"
camposSubEmpenhos += "subempenho.empenho.contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),";
camposSubEmpenhos += "subempenho.empenho.despesa.loa.ppa.quadrienio.inicio,subempenho.empenho.despesa.loa.ppa.quadrienio.fim,subempenho.empenho.despesa.loa.exercicio.ano"
//imprimir camposSubEmpenhos

if(isAmbiente){
  criterioSubEmpenhos = "id in (${idsAmbiente.join(',')}) and anulacao.entidade.id in ($contextoExecucao.idEntidade)";
}else{
  criterioSubEmpenhos = "subempenho.numero in ($numerosSubEmpenhos) and anulacao.exercicio.ano = $exercicio and anulacao.entidade.id in ($entidade)";
}
//imprimir "criterioSubEmpenhos: $criterioSubEmpenhos"

def fonteSubEmpenhosAux = Dados.contabilidade.v1.subempenhos.anulacoes.busca(
  campos: "id, anulacao.exercicio.ano, subempenho.empenho.id, subempenho.empenho.despesa.id, subempenho.empenho.despesa.loa.exercicio.ano",
  criterio: criterioSubEmpenhos
);
// pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação

listaIdsDespesasAux = [] ;

percorrer(fonteSubEmpenhosAux){
  //imprimir("Exercicio >> $item.anulacao.exercicio.ano")
  if(exercicio == nulo) exercicio = item.anulacao.exercicio.ano ;
  listaIdsSubEmpenhos << item.id;
  listaIdsEmpenhos << item.subempenho.empenho.id;
  listaIdsDespesasAux << [idDespesa: item.subempenho.empenho.despesa.id, exercicioLoa: item.subempenho.empenho.despesa.loa.exercicio.ano]
  
}

listaIdsEmpenhos = listaIdsEmpenhos.unique();
listaIdsEmpenhos= listaIdsEmpenhos.join(",");

listaIdsDespesasAux =  listaIdsDespesasAux.unique(); 
//listaIdsDespesasAux = listaIdsDespesasAux.join(",");

/*FIM DA CRIAÇÃO*/

// DADOS DA SUPLEMENTAÇÃO 

//imprimir criterioDotacao;
camposDotacao = "valorPrevisto,valorAlteracao,despesa.id,despesa.natureza.numero,tipoRegistro";
fonteDotacao = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
//fonteDotacao = fonteDotacao.busca(campos:camposDotacao, criterio:criterioDotacao);
mapaDotacao = [:]

se (listaIdsDespesasAux != ""){
  
  listaIdsDespesasAux.groupBy({it.exercicioLoa}).each{ key, value ->
    
    for(idsDespesa in value.idDespesa.collate(350)) {
      
      criterioDotacao = "exercicio.ano = $key and entidade.id = $contextoExecucao.idEntidade and despesa.id in (${idsDespesa.join(",")}) and tipoRegistro = 'ORCAMENTO'";
      
      dadosDotacao = fonteDotacao.busca(campos: camposDotacao, 
                                        criterio: criterioDotacao);
      
      percorrer(dadosDotacao){ dotacao -> 
        chave = [id: ""+dotacao.despesa.id];
        se(mapaDotacao[chave]){
          mapaDotacao[chave] << [
            valorDotacao : mapaDotacao[chave].valorDotacao + dotacao.valorPrevisto,
            valorAlteracao: mapaDotacao[chave].valorAlteracao + dotacao.valorAlteracao,
            valorAtualizado: mapaDotacao[chave].valorDotacao + (dotacao.valorPrevisto + dotacao.valorAlteracao)
          ]
        }senao{
          mapaDotacao[chave] = [
            valorDotacao: dotacao.valorPrevisto,
            valorAlteracao: dotacao.valorAlteracao,
            valorAtualizado: (dotacao.valorPrevisto + dotacao.valorAlteracao)
          ]	
        }
      }
    }
  }
}


// DADOS DE SUBEMPENHOS

se (listaIdsEmpenhos != ""){
  criterioSubEmpenhosAnteriores = "empenho.id in ($listaIdsEmpenhos)";
}senao{
  criterioSubEmpenhosAnteriores = "empenho.id in (0)"
}

//imprimir criterioSubEmpenhosAnteriores;
camposSubEmpenhosAnteriores = "valor,id,empenho.id";
fonteSubEmpenhosAnteriores = Dados.contabilidade.v1.subempenhos;
fonteSubEmpenhosAnteriores = fonteSubEmpenhosAnteriores.busca(campos:camposSubEmpenhosAnteriores, criterio:criterioSubEmpenhosAnteriores);
mapaSubEmpenhosAnteriores = [:]

percorrer(fonteSubEmpenhosAnteriores){ subEmpenhosAnteriores -> 
  chave = [id: ""+subEmpenhosAnteriores.empenho.id];
  se(mapaSubEmpenhosAnteriores[chave]){
    mapaSubEmpenhosAnteriores[chave] << [
      valorAnteriores : mapaSubEmpenhosAnteriores[chave].valorAnteriores + subEmpenhosAnteriores.valor
    ]
  }senao{
    mapaSubEmpenhosAnteriores[chave] = [
      valorAnteriores : subEmpenhosAnteriores.valor
    ]	
  }
}

//imprimir "MAPA " + mapaSubEmpenhosAnteriores

// DADOS DE ANULAÇÕES DE SUBEMPENHOS

se (listaIdsEmpenhos != ""){
  criterioAnlSubEmpenhosAnteriores = "subempenho.empenho.id in ($listaIdsEmpenhos)";
}senao{
  criterioAnlSubEmpenhosAnteriores = "subempenho.empenho.id in (0)"
}

//imprimir criterioAnlSubEmpenhosAnteriores;
camposAnlSubEmpenhosAnteriores = "anulacao.valor,id,subempenho.empenho.id";
fonteAnlSubEmpenhosAnteriores = Dados.contabilidade.v1.subempenhos.anulacoes;
fonteAnlSubEmpenhosAnteriores = fonteAnlSubEmpenhosAnteriores.busca(campos:camposAnlSubEmpenhosAnteriores, criterio:criterioAnlSubEmpenhosAnteriores);
mapaAnlSubEmpenhosAnteriores = [:]

percorrer(fonteAnlSubEmpenhosAnteriores){ anlsubEmpenhosAnteriores -> 
  chave = [id: ""+ anlsubEmpenhosAnteriores.subempenho.empenho.id];
  se(mapaAnlSubEmpenhosAnteriores[chave]){
    mapaAnlSubEmpenhosAnteriores[chave] << [
      valorAnlAnteriores : mapaAnlSubEmpenhosAnteriores[chave].valorAnlAnteriores + anlsubEmpenhosAnteriores.anulacao.valor
    ]
  }senao{
    mapaAnlSubEmpenhosAnteriores[chave] = [
      valorAnlAnteriores : anlsubEmpenhosAnteriores.anulacao.valor
    ]	
  }
}

//imprimir "MAPA ANULACAO" + mapaAnlSubEmpenhosAnteriores

/*
CAMPOS PARA O RELATÓRIO
*/
// CAMPOS AUXILIARES 
idCredor = "";

// PRIMEIRO BLOCO DE INFORMAÇÕES
tipoEmpenho = "";
numeroOrgao = "";
descricaoOrgao   = "";
numeroUnidade    = "";
descricaoUnidade = "";
numeroFuncional  = "";
descricaoFuncional = "";
numeroProjAtiv     = "";
descricaoProjAtiv  = "";
numeroNaturezaDespesa    = "";
descricaoNaturezaDespesa = "";
numeroRecurso    = "";
descricaoRecurso = "";

// SEGUNDO BLOCO DE INFORMAÇÕES
totalA = 0.0;

numeroSubEmpenho = "";
dataAnlSubEmpenho   = Datas.data(exercicio,1,1);
valorAnlSubEmpenho  = 0.0;
valorAnlSubEmpenhosAnteriores = 0.0;
totalB = 0.0;
totalAB = 0.0;
valorSubEmpenho = 0.0;
valorSomaSubEmpenho = 0.0;
valorAnteriores = 0.0;

// TERCEIRO BLOCO DE INFORMAÇÕES
nomeCredor     = "";
enderecoCredor = "";
cpfCnpjCredor  = "";
cidadeCredor   = "";
ufCredor       = "";
inscricaoEstadualCredor = "";
banco     = "";
agencia   = "";
conta     = "";
tipoConta = "";
telefone  = "";

// QUARTO BLOCO DE INFORMAÇÕES
especificacaoSubEmpenho = "";
motivoAnulacaoSubEmpenho = "";
fonteRecursoEmpenho     = "";
valorGeral  = "";

// QUINTO BLOCO DE INFORMAÇÕES
fundamentoLegal     = "";
modalidadeLicitacao = "";
contrato          = "";
numeroContrato    = "";
numeroAnoContrato = "";

/*
FIM
*/
totalAnulacao = 0.0;

/*
UTILIZANDO OS COMPONENTES PARA ACHAR A FORMATAÇÃO DOS CAMPOS
*/

fonteSubEmpenhos = fonteSubEmpenhos.busca(campos: camposSubEmpenhos,
                                          criterio: criterioSubEmpenhos);

exercicioAux = "";
// fazendo isso apenas para pegar o exercicio de uma liquidação, tento esse exercicio vamos conseguir utilizar os componentes de formatação;
percorrer(fonteSubEmpenhos){l -> 
  exercicioAux = l.anulacao.exercicio.ano;
  parar();
}

se((""+exercicioAux).tamanho == 0){
  exercicioAux = Datas.ano(Datas.hoje());
}

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

/*
FIM DOS COMPONENTES
*/

/*
PERCORRENDO A FONTE DE DADOS PARA FORMAR O RELATÓRIO
*/
/*
{"key": "ADIANTAMENTO", "value": "ADT", "description": "Adiantamento"},
{"key": "CONVENIO", "value": "CVN", "description": "Convênio"},
{"key": "CREDOR", "value": "CRE", "description": "Credor"},
{"key": "DIARIA", "value": "DIA", "description": "Diária"},
{"key": "DIVIDA", "value": "DIV", "description": "Dívida"},
{"key": "PRECATORIO", "value": "PRC", "description": "Precatório"},
{"key": "PROCESSO", "value": "PAD", "description": "Processo Administrativo"},
{"key": "CONTRATO", "value": "CON", "description": "Contrato"}
*/

percorrer(fonteSubEmpenhos){	subempenho -> 
  
    criterioRegex = ['ANUL','SUBEMP','NOTA','TODAS']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(assinatura,
                          						 isAmbiente, 
       											 ordemAcertividadeAssinatura,
                                                 criterioRegex) 
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  se(subempenho.subempenho.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor   = subempenho.subempenho.empenho.credor.id;
    nomeCredor = subempenho.subempenho.empenho.credor.nome;
    se(subempenho.subempenho.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = subempenho.subempenho.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = subempenho.subempenho.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
  }senao{
    se(subempenho.subempenho.empenho.identificador in ["DIARIA"]){
      idCredor   = subempenho.subempenho.empenho.diaria.credor.id;
      nomeCredor = subempenho.subempenho.empenho.diaria.credor.nome;
      se(subempenho.subempenho.empenho.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = subempenho.subempenho.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = subempenho.subempenho.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}		
    }senao{
      se(subempenho.subempenho.empenho.identificador in ["PRECATORIO"]){
        idCredor   = subempenho.subempenho.empenho.precatorio.credor.id;
        nomeCredor = subempenho.subempenho.empenho.precatorio.credor.nome;
        se(subempenho.subempenho.empenho.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = subempenho.subempenho.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = subempenho.subempenho.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}		
      }senao{
        se(subempenho.subempenho.empenho.identificador in ["DIVIDA"]){
          idCredor   = subempenho.subempenho.empenho.divida.credor.id;
          nomeCredor = subempenho.subempenho.empenho.divida.credor.nome;
          se(subempenho.subempenho.empenho.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = subempenho.subempenho.empenho.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = subempenho.subempenho.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}					
        }
      }
    }
  }
  
  // imprimir subempenho
  // parar();
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  tipoEmpenho = subempenho.subempenho.empenho.tipo;
  dataRegistro = subempenho.anulacao.data;
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,subempenho.subempenho.empenho.despesa.organograma.organogramaPai.numero);
  descricaoOrgao = subempenho.subempenho.empenho.despesa.organograma.organogramaPai.descricao.maiusculo;
  numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,subempenho.subempenho.empenho.despesa.organograma.numero);
  descricaoUnidade = subempenho.subempenho.empenho.despesa.organograma.descricao.maiusculo;
  numeroFuncional  =  subempenho.subempenho.empenho.despesa.funcao.numero + "."  + subempenho.subempenho.empenho.despesa.subfuncao.numero + "." + subempenho.subempenho.empenho.despesa.programa.numero;
  descricaoFuncional = subempenho.subempenho.empenho.despesa.programa.descricao;
  numeroProjAtiv     = subempenho.subempenho.empenho.despesa.acao.numero;
  descricaoProjAtiv  = subempenho.subempenho.empenho.despesa.acao.descricao.maiusculo;
  numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,subempenho.subempenho.empenho.natureza.numero);
  descricaoNaturezaDespesa = subempenho.subempenho.empenho.natureza.descricao.maiusculo;
  
  numeroRecurso    = (subempenho?.subempenho?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(marcaraRecurso,subempenho.subempenho.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(marcaraRecurso,subempenho.subempenho.empenho.recursoVinculo.recurso.numero))
  recursoExecutadoSuperavit = (subempenho?.subempenho?.empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: subempenho.subempenho.empenho.recursoVinculo.recurso.superavitFinanceiro)
  descricaoRecurso = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + subempenho?.subempenho?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?.maiusculo?: subempenho.subempenho.empenho.recursoVinculo.recurso.descricao.maiusculo)
  
  especificacaoSubEmpenho = subempenho.subempenho.empenho.especificacao;
  motivoAnulacaoSubEmpenho = subempenho.anulacao.motivo;
  
  valorDotacao = 0.0;
  valorAtualizado  = 0.0;
  valorAlteracao = 0.0;
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroSubEmpenho = (subempenho.subempenho.numero + "/" + subempenho.anulacao.exercicio.ano);
  dataAnlSubEmpenho   = subempenho.anulacao.data;
  valorAnlSubEmpenhosAnteriores = valorAnlSubEmpenhosAnteriores + Numeros.arredonda(subempenho.anulacao.valor,2);
  valorAnlSubEmpenho = Numeros.arredonda(subempenho.anulacao.valor,2);
  valorSubEmpenho = Numeros.arredonda(subempenho.subempenho.valor,2);
  valorSomaSubEmpenho = valorSomaSubEmpenho + Numeros.arredonda(subempenho.subempenho.valor,2);
  chave = [id: ""+subempenho.subempenho.empenho.despesa.id];
  se(mapaDotacao[chave]){
    valorDotacao = mapaDotacao[chave].valorDotacao;
    valorAlteracao = mapaDotacao[chave].valorAlteracao;
    valorAtualizado = mapaDotacao[chave].valorAtualizado;
  }
  chave = [id: ""+subempenho.subempenho.empenho.id];
  se(mapaSubEmpenhosAnteriores[chave]){
    valorAnteriores = mapaSubEmpenhosAnteriores[chave].valorAnteriores;
  }
  
  chave = [id: ""+ subempenho.subempenho.empenho.id];
  se(mapaAnlSubEmpenhosAnteriores[chave]){
    valorAnlAnteriores = mapaAnlSubEmpenhosAnteriores[chave].valorAnlAnteriores;
  }
  
  totalA  = (valorAtualizado - (valorAnteriores - valorAnlAnteriores) - valorAnlSubEmpenho) ;
  totalB  = (valorSubEmpenho - valorAnlSubEmpenho);
  totalAB = (totalA + valorAnlSubEmpenho);
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
  se((idCredor+"").tamanho > 0){
    fonteEndereco    = Dados.contabilidade.v1.enderecos;
    camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    //imprimir camposEndereco;
    //imprimir criterioEndereco;
    
    fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
    percorrer(fonteEndereco){ enderecos ->
      enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
      cidadeCredor   = enderecos.municipio.nome;
      ufCredor       = enderecos.municipio.estado.uf;
      //enderecos.logradouro.cep;
      //enderecos.municipio.estado.nome;
      parar();
    } 
    
    contaEmpenho       = subempenho?.subempenho?.empenho?.contaBancariaCredor?true:false
    imprimir contaEmpenho
    se(contaEmpenho){
      banco     = (subempenho.subempenho.empenho.contaBancariaCredor.conta.banco.numeroBanco + " - " + subempenho.subempenho.empenho.contaBancariaCredor.conta.banco.nome);
      agencia   = (subempenho.subempenho.empenho.contaBancariaCredor.conta.agencia.numeroAgencia + "-" + subempenho.subempenho.empenho.contaBancariaCredor.conta.agencia.digitoAgencia  + " - " + subempenho.subempenho.empenho.contaBancariaCredor.conta.agencia.nome);
      conta     = (subempenho.subempenho.empenho.contaBancariaCredor.conta.numero + "-" + subempenho.subempenho.empenho.contaBancariaCredor.conta.digito);
      tipoConta = subempenho.subempenho.empenho.contaBancariaCredor.conta.tipo;
      se(tipoConta == "CORRENTE") {
        tipoConta = "Corrente"
      } senao{
        se (tipoConta == "POUPANCA") {
          tipoConta = "Poupança"
        }senao{
          se (tipoConta == "SALARIO") {
            tipoConta = "Salário"
          }
        }
      }
    }senao{
      fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
      camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
      criterioContaCredor = "credor.id = $idCredor and padrao = true"
      //imprimir camposContaCredor;
      //imprimir criterioContaCredor;
      
      fonteContaCredor = fonteContaCredor.busca(campos:camposContaCredor, criterio:criterioContaCredor);
      percorrer(fonteContaCredor){ contaCredor ->
        banco     = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
        agencia   = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome);
        conta     = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
        tipoConta = contaCredor.conta.tipo;
        
        se(tipoConta == "CORRENTE") {
          tipoConta = "Corrente"
        } senao{
          se (tipoConta == "POUPANCA") {
            tipoConta = "Poupança"
          }senao{
            se (tipoConta == "SALARIO") {
              tipoConta = "Salário"
            }
          }
        }
        parar();
      }
    }
    
    fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
    camposTelefoneCredor   = "tipo,numero,principal,credor.id"
    criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
    
    //imprimir "criterioTelefoneCredor: $criterioTelefoneCredor"
    
    fonteTelefoneCredor = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor);
    mapaTelefones       = [:];
    relacaoTelefones    = "";
    
    percorrer(fonteTelefoneCredor){ telefoneCredor ->
      chave = [id: ""+telefoneCredor.credor.id];
      
      relacaoTelefones = telefoneCredor.numero;
      
      se(mapaTelefones[chave]){
        mapaTelefones[chave] = [ telefone : relacaoTelefones ]
      }senao{
        mapaTelefones[chave] = [ telefone : relacaoTelefones ]
        parar()
      }
      relacaoTelefones = "";
      
    }
    
    chave = [id: ""+idCredor];
    se(mapaTelefones[chave]){
      telefone = mapaTelefones[chave].telefone;
    } senao{
      telefone ="";
    }
    
    se (telefone != ""){
      telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
    }
    
  } // FIM TERCEIRO BLOCO DE INFORMACOES
  
  // QUARTO BLOCO DE INFORMAÇÕES
  //especificacaoSubEmpenho = subempenho.especificacao;
  
  se(subempenho.subempenho.empenho.recursoVinculo.recurso.tipo == "ORDINARIO"){
    fonteRecursoEmpenho = "Ordinário"
  }senao{
    fonteRecursoEmpenho = "Vinculado"
  }
  
  // DADOS DO CONTRATOS
  se(subempenho.subempenho.empenho.identificador != "CONTRATO"){
    contrato = subempenho.subempenho.empenho.processoAdministrativo.numeroContratacao + "/" + subempenho.subempenho.empenho.processoAdministrativo.anoContratacao;
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = subempenho.subempenho.empenho.processoAdministrativo.modalidade;
    numeroContrato      = subempenho.subempenho.empenho.processoAdministrativo.numeroProcesso  + "/" + subempenho.subempenho.empenho.processoAdministrativo.anoProcesso;
    se(numeroContrato == "0/0"){numeroContrato = "";}
    
    numeroAnoContrato = subempenho.subempenho.empenho.processoAdministrativo.contrato.numeroContratacao  + "/" + subempenho.subempenho.empenho.processoAdministrativo.contrato.anoContratacao;
    se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
    
    fundamentoLegal = "";
  }senao{
    contrato = "";
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = "";
    numeroContrato      = "";
    numeroAnoContrato   = subempenho.subempenho.empenho.contrato.numeroContratacao + "/" + subempenho.subempenho.empenho.contrato.anoContratacao;
    fundamentoLegal     = "";			
  }
  
  /*
imprimir "----------------------------"	 
imprimir "tipoEmpenho: $tipoEmpenho"
imprimir "numeroOrgao: $numeroOrgao"
imprimir "descricaoOrgao: $descricaoOrgao"
imprimir "numeroUnidade: $numeroUnidade"
imprimir "descricaoUnidade: $descricaoUnidade"
imprimir "numeroFuncional: $numeroFuncional"
imprimir "descricaoFuncional: $descricaoFuncional"
imprimir "numeroProjAtiv: $numeroProjAtiv"
imprimir "descricaoProjAtiv: $descricaoProjAtiv"
imprimir "numeroNaturezaDespesa: $numeroNaturezaDespesa"
imprimir "descricaoNaturezaDespesa: $descricaoNaturezaDespesa"
imprimir "numeroRecurso: $numeroRecurso"
imprimir "descricaoRecurso: $descricaoRecurso"
imprimir "totalA: $totalA"
imprimir "numeroSubEmpenho: $numeroSubEmpenho"
imprimir "dataAnlSubEmpenho: $dataAnlSubEmpenho"
imprimir "valorAnlSubEmpenho: $valorAnlSubEmpenho"
imprimir "totalB: $totalB"
imprimir "totalAB: $totalAB" 
imprimir "nomeCredor: $nomeCredor" 
imprimir "enderecoCredor: $enderecoCredor"
imprimir "cpfCnpjCredor: $cpfCnpjCredor" 
imprimir "cidadeCredor: $cidadeCredor" 
imprimir "ufCredor: $ufCredor" 

imprimir "banco: $banco"
imprimir "agencia: $agencia"
imprimir "conta: $conta"
imprimir "tipoConta: $tipoConta"
imprimir "telefone: $telefone"

imprimir "inscricaoEstadualCredor: $inscricaoEstadualCredor" 
imprimir "especificacaoSubEmpenho: $especificacaoSubEmpenho"
imprimir "fonteRecursoEmpenho: $fonteRecursoEmpenho"
imprimir "valorGeral: $valorGeral"
imprimir "motivo: $motivoAnulacaoSubEmpenho"
imprimir "fundamentoLegal: $fundamentoLegal"
imprimir "modalidadeLicitacao: $modalidadeLicitacao" 
imprimir "contrato: $contrato" 
imprimir "numeroContrato: $numeroContrato"
imprimir "numeroAnoContrato: $numeroAnoContrato"

imprimir "dotacao: $valorDotacao"
imprimir "alteracao: $valorAlteracao"
imprimir "valorAtualizacao: $valorAtualizado"
imprimir "----------------------------"
*/
  linha = [
    tipoEmpenho : tipoEmpenho,
    numeroOrgao : numeroOrgao,
    descricaoOrgao : descricaoOrgao,
    numeroUnidade : numeroUnidade,
    descricaoUnidade : descricaoUnidade,
    numeroFuncional : numeroFuncional,
    descricaoFuncional : descricaoFuncional,
    numeroProjAtiv : numeroProjAtiv,
    descricaoProjAtiv : descricaoProjAtiv,
    numeroNaturezaDespesa : numeroNaturezaDespesa,
    descricaoNaturezaDespesa : descricaoNaturezaDespesa,
    numeroRecurso : numeroRecurso,
    descricaoRecurso : descricaoRecurso,
    totalA : totalA,
    numeroSubEmpenho : numeroSubEmpenho,
    dataAnlSubEmpenho : dataAnlSubEmpenho,
    valorAnlSubEmpenho : valorAnlSubEmpenho,
    valorAnlSubEmpenhosAnteriores : valorAnlSubEmpenhosAnteriores,
    valorSubEmpenho : valorSubEmpenho,
    valorSomaSubEmpenho: valorSomaSubEmpenho,
    valorDotacao: valorDotacao,
    valorAtualizado: valorAtualizado,
    valorAlteracao: valorAlteracao,
    totalB : totalB,
    totalAB : totalAB,
    nomeCredor : nomeCredor,
    enderecoCredor : enderecoCredor,
    cpfCnpjCredor : cpfCnpjCredor,
    cidadeCredor : cidadeCredor,
    ufCredor : ufCredor,
    banco :banco,
    agencia : agencia,
    conta : conta,
    tipoConta : tipoConta,
    telefone : telefone,
    inscricaoEstadualCredor : inscricaoEstadualCredor,
    especificacaoSubEmpenho : especificacaoSubEmpenho,
    motivoAnulacaoSubEmpenho: motivoAnulacaoSubEmpenho,
    fonteRecursoEmpenho : fonteRecursoEmpenho,
    fundamentoLegal : fundamentoLegal,
    modalidadeLicitacao : modalidadeLicitacao,
    contrato : contrato,
    numeroContrato : numeroContrato,
    numeroAnoContrato : numeroAnoContrato,
    listaAssinaturas : listaAssinaturas
  ]
  
    
    if(isAmbiente){
      utilitarios.defineAssinatura(linha,ordemAcertividadeAssinatura)
    }
  // inserindo linha dentro da fonte dinamica
  fonte.inserirLinha(linha);	
}

// retornar fonte de dados
retornar fonte