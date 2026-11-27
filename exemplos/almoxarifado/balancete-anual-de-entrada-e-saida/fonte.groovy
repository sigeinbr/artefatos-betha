// Gera a definição da fonte de dados dinâmica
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
  
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idAlmoxarifado: Esquema.caracter,
  nomeAlmoxarifado: Esquema.caracter,
  idGrupo: Esquema.caracter,
  nomeGrupo: Esquema.caracter,
  tipoMovimento: Esquema.caracter,
  mesMovimento: Esquema.caracter,
  anoMovimento: Esquema.caracter,
  valorMovimento: Esquema.numero,
  saldoAnterior: Esquema.numero,
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.selecionados.valor;
p_ano = parametros.p_ano.valor?:nulo;
p_defineSaldoAnterior = parametros.p_defineSaldoAnterior.selecionado.valor?:nulo;
p_valorSaldoAnterior = parametros.p_saldoAnterior.valor?:0;
p_grupo = parametros.p_grupo.selecionados
p_agrupar = parametros.p_agrupar.selecionado
pAnoBaseInicial = 1800

//Fontes que serão utilizadas no relatório
fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
fonteEntidades = Dados.almoxarifado.v1.entidades;

//Busca os dados da entidade
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

// Configuração dos filtros obrigatórios das fontes que serão utilizadas neste relatório
p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");

// Lista os campos necessários no retorno da busca das fontes utilizadas neste relatório
camposMovimento = "entidade(id, nome), almoxarifado(id, descricao), material(grupo(id, descricao)), id, tipoMovimento, dataHoraMovimento, valorTotalMovimento, entradaMaterial(situacaoEntrada), saidaMaterial(situacaoSaida)";
criteriosMovimento = "almoxarifado.id in ($p_almoxarifado)";

if(p_grupo){
  criteriosMovimento += " and material.grupo.id in (${p_grupo.join(', ')})"
}

if(p_defineSaldoAnterior == 'INFORMAR_SALDO'){
  pAnoBaseInicial = p_ano
}

if(p_defineSaldoAnterior == 'ANO_ANTERIOR'){
  pAnoBaseInicial = p_ano - 1
}

mapMovimento = [:]
v_valorAnterior = 0;
v_valorMovimento = 0;
m_valorMovimento = 0;
v_ano = 0;
v_mes = 0;
v_tipoMovimento = '';

criteriosMovimentoAux = criteriosMovimento

for(anoAux in pAnoBaseInicial..p_ano){
  
  pDataInicialAux = "$anoAux-01-01T00:00:00"
  pDataFinalAux = "$anoAux-12-31T23:59:59"

  criteriosMovimento = criteriosMovimentoAux
  
  criteriosMovimento += " and dataHoraMovimento >= $pDataInicialAux and dataHoraMovimento <= $pDataFinalAux"

  fonteMovimentoAlmoxarifado = fMovimentoAlmoxarifado.busca(campos:camposMovimento, criterio:criteriosMovimento).each{ itemMovimento ->
    
    if((itemMovimento.tipoMovimento.equals("ENTRADA") && !itemMovimento.entradaMaterial.situacaoEntrada.equals("FINALIZADA")) || (itemMovimento.tipoMovimento.equals("SAIDA") && !itemMovimento.saidaMaterial.situacaoSaida.equals("FINALIZADA"))){
      return
    }
    
    v_ano = itemMovimento.dataHoraMovimento.ano;
    v_mes = itemMovimento.dataHoraMovimento.mes;
    v_tipoMovimento = itemMovimento.tipoMovimento; 
    v_valorMovimento = itemMovimento.valorTotalMovimento;
    v_calculaSaldoAnterior = false;
    
    if(v_ano == p_ano) {
      
      chave = itemMovimento.id
      
      mapMovimento[chave] = [
        idEntidade: itemMovimento.entidade.id,
        nomeEntidade: itemMovimento.entidade.nome,
        idAlmoxarifado: itemMovimento.almoxarifado.id,
        nomeAlmoxarifado: itemMovimento.almoxarifado.descricao,
        idGrupo: itemMovimento.material.grupo.id,
        nomeGrupo: itemMovimento.material.grupo.descricao,
        tipoMovimento: itemMovimento.tipoMovimento,
        mesMovimento: itemMovimento.dataHoraMovimento.mes,
        anoMovimento: itemMovimento.dataHoraMovimento.ano,
        valorMovimento: itemMovimento.valorTotalMovimento,
      ]
      
    } else {
      if(v_ano < p_ano){
        if(p_defineSaldoAnterior == 'TODOS_ANTERIORES'){ 
          v_calculaSaldoAnterior = true;
        }else{
          if(p_defineSaldoAnterior == 'ANO_ANTERIOR' && (v_ano == p_ano-1)){ 
            v_calculaSaldoAnterior = true;
          }else{
            v_calculaSaldoAnterior = false;
          }        
        }
        
        if(v_calculaSaldoAnterior){ 
          if(v_tipoMovimento == 'ENTRADA'){ 
            v_valorAnterior += v_valorMovimento;
          }else{
            v_valorAnterior += v_valorMovimento * -1;        
          }
        } 
      }
    }    
  }
}
// FIM

if(p_defineSaldoAnterior == 'INFORMAR_SALDO'){ 
  v_valorAnterior = p_valorSaldoAnterior
}

mapMovimento = mapMovimento.sort{a, b -> a.value.get('nomeGrupo') <=> b.value.get('nomeGrupo')}

mapMovimento.each{ chave, valor ->
  
  fonte.inserirLinha(
    idEntidade: valor.idEntidade,
    nomeEntidade: valor.nomeEntidade,
    idAlmoxarifado: valor.idAlmoxarifado,
    nomeAlmoxarifado: valor.nomeAlmoxarifado,
    idGrupo: valor.idGrupo,
    nomeGrupo: valor.nomeGrupo,
    tipoMovimento: valor.tipoMovimento,
    mesMovimento: valor.mesMovimento,
    anoMovimento: valor.anoMovimento,
    valorMovimento: valor.valorMovimento,
    saldoAnterior: v_valorAnterior,
    
    entidade_cnpj: formataCpfCnpj(entidade_cnpj, true),
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: formataCep(entidade_cep),
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
  )
}

//Funções
def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
    }
  }
  return ""
}

def formataCep(pCep){
  if(pCep){
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

retornar fonte;