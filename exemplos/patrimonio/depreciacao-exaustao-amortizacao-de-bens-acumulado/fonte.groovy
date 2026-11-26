esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter, 
  id: Esquema.inteiro,
  numeroRegistro: Esquema.inteiro,
  numeroPlaca: Esquema.caracter,
  descricao: Esquema.caracter,
  grupoBem: Esquema.caracter,
  idGrupoBem: Esquema.inteiro,
  vlAquisicao: Esquema.numero,
  depreciacaoAcumulada: Esquema.numero,
  depreciacaoMensal: Esquema.numero,
]

//Fonte 
fonte = Dados.dinamico.v2.novo(esquema);
fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
fonteEntidades = Dados.patrimonio.v1.entidades;
fonteBens = Dados.patrimonio.v1.bens;

//Parâmetros
entidades = parametros.entidades.selecionado.valor; 
mes_ano = parametros.mes_ano.valor;
configuracaoOrganograma = parametros.configuracaoOrganograma.selecionado?.valor?:nulo;
organogramas = parametros.organogramas.selecionados?.valor?:nulo;
numeroPlaca  = parametros.numeroPlaca.selecionados?.valor?:nulo;
grupoBem = parametros.grupoBem.selecionados?.valor?:nulo;
numero = parametros.numero.valor?:nulo; 

anoEspecifico = String.valueOf(mes_ano).substring(0, 4).toInteger();
mesEspecifico = String.valueOf(mes_ano).substring(5, 7).toInteger();
dataFormatada = finalMes(Date.parse("yyyy-MM-dd", "$anoEspecifico-$mesEspecifico-01")).format("yyyy-MM-dd'T'23:59:59")

filtroBem =  "entidade.id = $entidades"

if(organogramas){
  filtroBem += " and organograma.id in (${organogramas.join(', ')})"  
}

if(numeroPlaca){
  filtroBem += " and numeroPlaca  in (${numeroPlaca.join(', ')})"  
}

if(grupoBem){
  filtroBem += " and grupoBem.id  in (${grupoBem.join(', ')})"  
}

if(numero){
  filtroBem +=" and organograma.numero like '%$numero%'" 
}

//Dados Entidade
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj);  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

//Estruturas
mapaBens = [:]
idsBens = fonteBens.busca(criterio: filtroBem , campos: "id").collect{ it.id }

//DADOS MOVIMENTOS 
idsBens.collate(200).each{ idBem ->
  
  filtroMovimentos = "bem.id in (${idBem.join(', ')}) and dhMovimento <= $dataFormatada"

  dadosMovimentos = fonteMovimentos.busca(criterio: filtroMovimentos,  campos: "id, origem, dhMovimento, vlMovimento, bem(id, grupoBem(id, descricao), numeroRegistro, descricao, dataAquisicao, situacaoBem, numeroPlaca, bemValores(vlAquisicao))").each{ itemMovimentos ->
    
    id = itemMovimentos.id 
    origem = itemMovimentos.origem
    dhMovimento = itemMovimentos.dhMovimento.formatar('dd/MM/yyyy')
    anoMovimento = itemMovimentos.dhMovimento.ano
    mesMovimento = itemMovimentos.dhMovimento.mes
    vlMovimento = itemMovimentos.vlMovimento
    numeroRegistro = itemMovimentos.bem.numeroRegistro
    bemMovimento =  itemMovimentos.bem.id 
    descricao = itemMovimentos.bem.descricao
    dataAquisicao = itemMovimentos.bem.dataAquisicao.formatar('dd/MM/yyyy')   
    situacaoBem = itemMovimentos.bem.situacaoBem   
    numeroPlaca = itemMovimentos.bem.numeroPlaca
    vlAquisicao =  itemMovimentos.bem.bemValores.vlAquisicao
    grupoBem = itemMovimentos.bem.grupoBem.descricao
    idGrupoBem = itemMovimentos.bem.grupoBem.id
    
    chave = itemMovimentos.bem.id 
    
    if(!mapaBens[chave]){
      mapaBens[chave] = [
        id: id,
        numeroRegistro: numeroRegistro,
        numeroPlaca: numeroPlaca,
        descricao: descricao,
        grupoBem: grupoBem,
        idGrupoBem: idGrupoBem,
        vlAquisicao: vlAquisicao,
        depreciacaoAcumulada: (anoMovimento < anoEspecifico || (anoMovimento == anoEspecifico && mesMovimento < mesEspecifico)) && origem.equals("DEPRECIACAO") ? vlMovimento : 0.0,
        depreciacaoMensal: anoMovimento == anoEspecifico && mesMovimento == mesEspecifico && origem.equals("DEPRECIACAO") ? vlMovimento : 0.0,
        
        entidade_cnpj: entidade_cnpj,
        entidade_bairro: entidade_bairro,
        entidade_endereco: entidade_endereco,
        entidade_cep: entidade_cep,
        entidade_numero: entidade_numero,
        entidade_telefone: entidade_telefone,
        entidade_email: entidade_email,
        entidade_site: entidade_site,
        entidade_nomeEstado: entidade_nomeEstado,
        entidade_nomeMunicipio: entidade_nomeMunicipio,	
      ]
    }else{
      mapaBens[chave]['depreciacaoAcumulada'] += ((anoMovimento < anoEspecifico) || (anoMovimento == anoEspecifico && mesMovimento < mesEspecifico)) && origem.equals("DEPRECIACAO") ? vlMovimento : 0.0
      mapaBens[chave]['depreciacaoMensal'] += anoMovimento == anoEspecifico && mesMovimento == mesEspecifico && origem.equals("DEPRECIACAO") ? vlMovimento : 0.0
    }
  }
}

mapaBens = mapaBens.sort{a, b -> a.value.get("grupoBem") <=> b.value.get("grupoBem") ?: a.value.get("numeroRegistro") <=> b.value.get("numeroRegistro")}

mapaBens.each{ chave, valor ->
  imprimir 'valor: ' + valor
  fonte.inserirLinha(valor)
}

//Funções reservadas
def finalMes(d) {
  Calendar calendar = Calendar.getInstance();
  calendar.set(d.ano, (d.mes - 1), 1);
  calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
  return calendar.getTime()
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep) {
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

retornar fonte 