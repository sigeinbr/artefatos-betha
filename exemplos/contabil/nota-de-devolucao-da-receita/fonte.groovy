utilitarios = Scripts.utilitarios_contabil_cloud.importar() 
def siaficIdentificacao = utilitarios.siaficIdentificacao()

def utils = importar "utilitarios_contabil_cloud"
def ids = parametros?.id?.selecionados?.valor
def isAmbiente = (ids[0] != '0') ? true : false
def entidade =  parametros?.entidades?.valor?:null
def numeros = parametros?.numero?.selecionados?.valor?:null
def assinatura = parametros?.assinatura?.valor?:null
def exercicio = parametros?.exercicio?.valor?:null
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

if(!isAmbiente && (!entidade || !numeros || !exercicio)){
    suspender('\n[ERRO NA EMISSÃO DO RELATÓRIO]\nPara emissão deste relatório é necessário preencher os argumentos Números, Entidade e Exercicio!')
}

def objDevolucao = {
    return [
        cnpjEntidade : "",
        idCredor : 0,
        nomeCredor : "",
        tipoCredor : "",
        logradouro : "",
        uf : "",
        numeroLogradouro : "",
        municipio : "",
        cpfCnpj : "",
        inscricaoEstadual : "",
        finalidade : "",
        nomeBanco : "",
        numeroAgencia : "",
        digitoAgencia : "",
        numeroConta : "",
        digitoConta : "",
        contaTipo  : "",
        valor : 0.00,        
        data : '01/01/1800',
        situacao : "A pagar",
        numero : "",
        baixaTransacao : "",
        receitas : [] ,
        listaAssinaturas : []    
    ]
}

def objReceita = {
    return [
        ano : "",
        natureza : "",
        descricao : "",
        deducao : "",
        valor : 0.00
    ]
}

def esquema = [
    cnpjEntidade : Esquema.caracter,
    idCredor : Esquema.inteiro,
    nomeCredor : Esquema.caracter,
    tipoCredor : Esquema.caracter,
    logradouro : Esquema.caracter,
    uf : Esquema.caracter,
    numeroLogradouro : Esquema.caracter,
    municipio : Esquema.caracter,
    cpfCnpj : Esquema.caracter,
    inscricaoEstadual : Esquema.caracter,
    finalidade : Esquema.caracter,
    nomeBanco : Esquema.caracter,
    numeroAgencia : Esquema.caracter,
    digitoAgencia : Esquema.caracter,
    numeroConta : Esquema.caracter,
    digitoConta : Esquema.caracter,
    contaTipo : Esquema.caracter,
    valor : Esquema.numero,
    data : Esquema.caracter,
    situacao : Esquema.caracter,
    numero : Esquema.caracter,
    baixaTransacao : Esquema.caracter,
    siaficIdentificacao : Esquema.caracter,
    receitas : Esquema.lista(
        Esquema.objeto([
            ano : Esquema.caracter,
            natureza : Esquema.caracter,
            descricao : Esquema.caracter,
            deducao : Esquema.caracter,
            valor : Esquema.numero
        ])),
    listaAssinaturas: Esquema.lista(
        Esquema.objeto([
        nome: Esquema.caracter,
        cpf: Esquema.caracter,
        funcao: Esquema.caracter,
        complemento: Esquema.caracter
        ])),
]

def fonte = Dados.dinamico.v2.novo(esquema)

def criterioDV = ""
if(isAmbiente){
    criterioDV += "id in (${ids.join(',')})"
}else{
    criterioDV += "exercicio.ano = $exercicio"
    criterioDV += " and entidade.id = $entidade"
    criterioDV += " and numeroCadastro in (${numeros.join(',')})"
}

/* ASSINATURA */
criterioRegex = ['DEVO','NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                   							 isAmbiente, 
    										 ordemAcertividadeAssinatura,
                                             criterioRegex)		  
/* FIM ASSINATURA */   

imprimir "Critério Dev. : ${criterioDV}"

def camposDV = "id, entidade.nome, entidade.cnpj, exercicio.ano,"
camposDV += "credor.id, credor.nome, credor.credorFisica.pessoaFisica.cpf, credor.credorJuridica.pessoaJuridica.cnpj," 
camposDV += "baixa.contaBancariaCredor.conta.id, baixa.contaBancariaCredor.conta.numero, baixa.contaBancariaCredor.conta.digito, baixa.numeroDocumento, credor.tipo, baixa.transacaoFinanceiraExercicio.transacaoFinanceira.tipo, data, valor, baixa.contaBancariaCredor.conta.banco.nome, baixa.contaBancariaCredor.conta.agencia.numeroAgencia, baixa.contaBancariaCredor.conta.agencia.digitoAgencia, baixa.contaBancariaCredor.conta.tipo, finalidade, credor.inscricaoEstadual, entidade.uf, entidade.id, baixa.data, numeroCadastro.numero"
def fonteDevolucoesReceitas = Dados.contabilidade.v1.devolucoesReceitas.busca(
    campos: camposDV,
    criterio : criterioDV
)
for(dvReceita in fonteDevolucoesReceitas){  
  
    def fonteEnderecos = Dados.contabilidade.v1.enderecos.busca(
        campos: "id, municipio.uf, logradouro.nome, logradouro.tipo.descricao, municipio.nome, numero, principal",
        criterio : "credor.id = ${dvReceita.credor.id} and principal = true",
        primeiro : true 
    )
    def obj = objDevolucao()
    def cnpjCpf = dvReceita.credor?.credorFisica?.pessoaFisica?.cpf?:dvReceita.credor?.credorJuridica?.pessoaJuridica?.cnpj
    obj.put('cnpjEntidade',dvReceita.entidade.cnpj)
    obj.put('idCredor',dvReceita.credor.id)
    obj.put('nomeCredor',dvReceita.credor.nome)
    obj.put('tipoCredor',dvReceita.credor.tipo)
    obj.put('numeroOrgao','')
    obj.put('numeroUnidade','')
    obj.put('inscricaoEstadual',dvReceita.credor.inscricaoEstadual)
    obj.put('finalidade',dvReceita.finalidade)
    obj.put('valor',dvReceita.valor)
    obj.put('dataRegistro',dvReceita.data)    
    dvReceita.baixa.data.ano() != 1800 ? obj.put('data',dvReceita.baixa.data.formatar('dd/MM/yyyy')) : obj.put('data',dvReceita.data.formatar('dd/MM/yyyy'))    
    obj.put('numero',dvReceita.numeroCadastro.numero)
    obj.put('nomeBanco',dvReceita.baixa.contaBancariaCredor.conta.banco.nome)
    obj.put('numeroAgencia',dvReceita.baixa.contaBancariaCredor.conta.agencia.numeroAgencia)
    obj.put('digitoAgencia',dvReceita.baixa.contaBancariaCredor.conta.agencia.digitoAgencia)
    obj.put('numeroConta',dvReceita.baixa.contaBancariaCredor.conta.numero)
    obj.put('digitoConta',dvReceita.baixa.contaBancariaCredor.conta.digito)
    obj.put('contaTipo',dvReceita.baixa.contaBancariaCredor.conta.tipo)
    obj.put('baixaTransacao',dvReceita.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.tipo)
    obj.put('siaficIdentificacao',siaficIdentificacao)
    obj.put('cpfCnpj',(dvReceita.credor.tipo == "JURIDICA") ? utils.formatacoesUtilitarias('CNPJ',cnpjCpf) : utils.formatacoesUtilitarias('CPF',cnpjCpf))
    if(dvReceita.baixa.data.ano() != 1800) obj.put('situacao','Paga');
    if(fonteEnderecos){
        obj.put('logradouro',fonteEnderecos.logradouro.nome)
        obj.put('uf',fonteEnderecos.municipio.uf)
        obj.put('numeroLogradouro',fonteEnderecos.numero)
        obj.put('municipio',fonteEnderecos.municipio.nome)
    }
    // devolução da receita - receitas
    def fonteReceitasDevolucoes = Dados.contabilidade.v1.receitasDevolucoes.busca(
        campos: "id, devolucao.id, receita.natureza.numero, receita.natureza.descricao, receita.loa.exercicio.ano, devolucao.deducao.deducaoReceita.descricao, valor",
        criterio : "devolucao.id = ${dvReceita.id}"
    )
    imprimir "Receita Dev. : devolucao.id = ${dvReceita.id}"
    def listReceitas = []
    for(receitaDevolucao in fonteReceitasDevolucoes){
        def obj_rec = objReceita()
        obj_rec.put('ano',receitaDevolucao.receita.loa.exercicio.ano)
        obj_rec.put('natureza',receitaDevolucao.receita.natureza.numero)
        obj_rec.put('descricao',receitaDevolucao.receita.natureza.descricao)
        obj_rec.put('deducao',receitaDevolucao.devolucao.deducao.deducaoReceita.descricao)    
        obj_rec.put('valor',receitaDevolucao.valor)
        listReceitas.add(obj_rec)
    }
    obj.put('receitas',listReceitas)
    obj.put('listaAssinaturas',listaAssinaturas)    

	if(isAmbiente){
        utilitarios.defineAssinatura(obj, ordemAcertividadeAssinatura)											             
    }  
  
    fonte.inserirLinha(obj)
}

retornar fonte


