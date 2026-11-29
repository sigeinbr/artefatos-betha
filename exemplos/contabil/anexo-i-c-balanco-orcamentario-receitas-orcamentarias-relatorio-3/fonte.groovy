utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

formataReceita = {campo ->
  campoFormatado = "";
  campoFormatado = campo.subTexto(0,1) + "."; 
  campoFormatado += campo.subTexto(1,1) + "."; 
  campoFormatado += campo.subTexto(2,1) + ".";
  campoFormatado += campo.subTexto(3,1) + ".";
  campoFormatado += campo.subTexto(4,2) + ".";
  campoFormatado += campo.subTexto(6,1) + ".";
  campoFormatado += campo.subTexto(7,1);      
  retornar campoFormatado;
}

camposDinamicos = [ 
  naturezaOrdem: Esquema.inteiro,
  naturezaDaReceita: Esquema.caracter,
  descricaoNaturezaDaReceita: Esquema.caracter,
  nivelNaturezaDaReceita: Esquema.caracter,
  valorReceitaBruta: Esquema.numero,
  valorDeducoesTransferencias: Esquema.numero,
  valorDeducoesFUNDEB: Esquema.numero,
  valorDeducoesOutras: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter]))
]

fonte = Dados.dinamico.v2.novo(camposDinamicos);

exercicio = parametros.exercicio?.valor?:nulo;
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidades?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

listaEntidade = [];
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
camposEntidades = "natureza.id,id";
criterioEntidades = "";

if(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}else{
  criterioEntidades = "id > 0 ";
}

percorrer(fonteEntidades.busca(campos:camposEntidades, criterio: criterioEntidades)){ e ->
  listaEntidade << e.id;
}

entidades = "";
entidades = Caracteres.esquerda(""+listaEntidade,500)
entidades = Caracteres.substituir(entidades,"]", "");
entidades = Caracteres.substituir(entidades,"[", "");

anexoIC = importar('componente.dca.anexo.ic_2023');
listaDadosAnexoIC = anexoIC.componenteAnexoIC(entidades,exercicio);

percorrer(listaDadosAnexoIC){ dadosAnexoIC ->

  natureza = dadosAnexoIC.naturezaDaReceita.subTexto(0,8);  

  fonte.inserirLinha([
    naturezaOrdem: Integer.valueOf(natureza),
    naturezaDaReceita: formataReceita(natureza),
    descricaoNaturezaDaReceita: dadosAnexoIC.descricaoNaturezaDaReceita,
    nivelNaturezaDaReceita: dadosAnexoIC.nivelNaturezaDaReceita,
    valorReceitaBruta: dadosAnexoIC.valorReceitaBruta,
    valorDeducoesTransferencias: dadosAnexoIC.valorDeducoesTransferencias,
    valorDeducoesFUNDEB: dadosAnexoIC.valorDeducoesFUNDEB,
    valorDeducoesOutras: dadosAnexoIC.valorDeducoesOutras,
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas    
  ]);

}

retornar fonte;