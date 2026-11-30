fonteConfiguracaoDominio = Dados.pessoal.esocial.v1.configuracaoDominio;
fonteDominiosIntegrados = Dados.pessoal.esocial.v1.dominiosIntegrados;
fonteConfiguracaoDominio = Dados.pessoal.esocial.v1.configuracaoDominio;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteHistoricoEntidade = Dados.pessoal.v2.historicoEntidade;
fonteEntidadesDatabase = Dados.pessoal.v2.entidadesDatabase;
fontePessoaJuridica = Dados.pessoal.v2.pessoaJuridica;


def getEmpresaByCnpj = { cnpj ->
  def dadosPessoaJuridica = fontePessoaJuridica.busca(primeiro : true, criterio: "cnpj = '${cnpj}'",campos: "razaoSocial")
  
  if (!dadosPessoaJuridica) return ''
  return dadosPessoaJuridica.razaoSocial
}


def getValor = { String value ->
  try{
    return Double.parseDouble(value)
  }catch(ignore){
    return Double.parseDouble('0')
  }
}

def getConfiguracao = { String nome ->
  return fonteConfiguracaoDominio.busca(primeiro: true, criterio: "descricao = '$nome'",campos: "urlIntegracao, id")?.id
}

def formataCnpj = { value ->
  try {
    return value.replaceAll(
      /([A-Za-z0-9]{2}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{3}).*([A-Za-z0-9]{4}).*(\d{2})/
    ) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 ->
      "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5"
    }
  } catch(ignore) {
    return value
  }
}

def formataCpf = { value ->
  if (!value) return ''
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return value
  }
}


def getDscDominioPessoas = { idConfiguracao, cpf, recibo = null ->
  
  def dadosPessoaFisicaFolha = fontePessoaFisica.busca(primeiro : true, valorPadrao : false, criterio: "cpf = '${cpf}'",campos: "nome, id, cpf, dataNascimento")
  
  if (dadosPessoaFisicaFolha){
    return dadosPessoaFisicaFolha.nome
  }else{
    def descricao =  fonteDominiosIntegrados.buscaPorConfiguracao(primeiro: true, criterio: "idNegocio = '$cpf'", campos: "descricao",parametros:["idConfiguracao":idConfiguracao])?.descricao
    
    if(descricao) {
      return descricao.toString().replaceAll(/\-\s*CPF.*/,'').trim()
    }else{
      if(!recibo) return ''
      descricao = getNomeTSVE(recibo) 
      if(descricao){
        return descricao
      }else{
        return ''
      }
    }  
    return descricao  
  }
}

def getDadosEntidade = {   
  def entidade = fonteHistoricoEntidade.buscaHistoricoEntidade(primeiro : true,
                                                               campos: "cnpj, nome, cpfResponsavel, nomeResponsavel, telefoneResponsavel, emailResponsavel, cnpjEfr, nomeEfr",
                                                               ordenacao: "inicioVigencia desc")   
  return entidade  
}

def getDadosEntidades = {     
  def entidades = fonteEntidadesDatabase.buscaEntidadesMesmoDatabase(campos: "nome, cnpj, nomeResponsavel, cpfResponsavel, cnpjEfr, nomeEfr, tipoEntidade")
  
  return entidades  
}


def getDadosEstabelecimento(nrInsc){  
  def idConfiguracao = fonteConfiguracaoDominio.busca(primeiro : true, criterio: "descricao = 'Estabelecimentos'",campos: "id")?.id
  def retorno = [cnpj : nrInsc, descricao : nrInsc]
  Boolean localizado = false
  def estabelecimentos =  fonteDominiosIntegrados.buscaPorConfiguracao(campos: "descricao, idNegocio, id, codigo, vigenteDesde", parametros:["idConfiguracao":idConfiguracao])
  
  for(estabelecimento in estabelecimentos){    
    if(!localizado) {
      def dados = separarCnpjENome(estabelecimento.descricao)
      try{
        String raizCnpj = dados.cnpj.replaceAll(/[^0-9]/, '').take(8)   
        if ( raizCnpj == nrInsc ){
          localizado = true;
          retorno = dados
        }
      }catch(ignore){
        retorno = dados 
      }
    }
  }
  
  return retorno
}

def separarCnpjENome(String texto) {
  def matcher = texto =~ /([A-Za-z0-9]{2}\.[A-Za-z0-9]{3}\.[A-Za-z0-9]{3}\/[A-Za-z0-9]{4}-\d{2})\s*-\s*(.+)/
  if (matcher.matches()) {
    return [
      cnpj: matcher[0][1],
      nome: matcher[0][2]
    ]
  }
  return null
}


def getNomeTSVE (recibo ){
  def fonteEventosEnviadosConteudo = Dados.pessoal.esocial.v1.eventosEnviadosConteudo;
  
  def dados = fonteEventosEnviadosConteudo.busca(criterio: "recibo = '$recibo'",campos: "conteudo", primeiro : true)
  
  return dados?.conteudo?.evtRemun?.ideTrabalhador?.infoComplem?.nmTrab 
  
  
}

Map tcRCs = [
  '108201':'Contribuição Previdenciária - CP descontada do segurado empregado/avulso',
  '108202':'CP descontada do segurado empregado rural curto prazo - Lei 11.718/2008',
  '108203':'CP descontada do segurado empregado doméstico',
  '108204':'CP descontada do segurado especial curto prazo - Lei 11.718/2008',
  '108205':'CP descontada do segurado empregado do segurado especial',
  '108207':'CP descontada do segurado empregado do MEI',
  '108221':'CP descontada do segurado empregado/avulso 13° salário',
  '108222':'CP descontada do segurado empregado rural curto prazo 13° salário - Lei 11.718/2008',
  '108223':'CP descontada do segurado empregado doméstico 13° salário',
  '108224':'CP descontada do segurado especial curto prazo 13° salário - Lei 11.718/2008',
  '108225':'CP descontada do segurado empregado do segurado especial 13° salário',
  '109901':'CP descontada do contribuinte individual, alíquota de 11%',
  '109902':'CP descontada do contribuinte individual, alíquota de 20%',
  '109921':'CP descontada do contribuinte individual, alíquota de 11% - 13º salário',
  '109922':'CP descontada do contribuinte individual, alíquota de 20% - 13º salário'
]

Map tpValores = [
  '11': 'Base de cálculo da contribuição previdenciária normal',
  '12': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 15 anos de contribuição',
  '13': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 20 anos de contribuição',
  '14': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 25 anos de contribuição',
  '15': 'Base de cálculo da contribuição previdenciária adicional normal - Exclusiva do empregador',
  '16': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 15 anos de contribuição - Exclusiva do empregador',
  '17': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 20 anos de contribuição - Exclusiva do empregador',
  '18': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 25 anos de contribuição - Exclusiva do empregador',
  '19': 'Base de cálculo da contribuição previdenciária exclusiva do empregado',
  '21': 'Valor total descontado do trabalhador para recolhimento à Previdência Social',
  '22': 'Valor descontado do trabalhador para recolhimento ao SEST',
  '23': 'Valor descontado do trabalhador para recolhimento ao SENAT',
  '31': 'Valor pago ao trabalhador a título de salário-família',
  '32': 'Valor pago ao trabalhador a título de salário-maternidade',
  '41': 'Base de cálculo da contribuição previdenciária normal - Categorias 107 e 108',
  '42': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 15 anos de contribuição - Categorias 107 e 108',
  '43': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 20 anos de contribuição - Categorias 107 e 108',
  '44': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 25 anos de contribuição - Categorias 107 e 108',
  '45': 'Base de cálculo da contribuição previdenciária adicional normal - Exclusiva do empregador - Categorias 107 e 108',
  '46': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 15 anos de contribuição - Exclusiva do empregador - Categorias 107 e 108',
  '47': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 20 anos de contribuição - Exclusiva do empregador - Categorias 107 e 108',
  '48': 'Base de cálculo da contribuição previdenciária adicional para o financiamento dos benefícios de aposentadoria especial após 25 anos de contribuição - Exclusiva do empregador - Categorias 107 e 108',
  '49': 'Base de cálculo da contribuição previdenciária exclusiva do empregado - Categorias 107 e 108',
  '81': 'Incidência suspensa em decorrência de decisão judicial - Base de cálculo - BC da Contribuição Previdenciária - CP normal - Categorias 107 e 108',
  '82': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 15 anos de trabalho - Categorias 107 e 108',
  '83': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 20 anos de trabalho - Categorias 107 e 108',
  '84': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 25 anos de trabalho - Categorias 107 e 108',
  '85': 'Incidência suspensa em decorrência de decisão judicial - BC CP normal - Exclusiva do empregador - Categorias 107 e 108',
  '86': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 15 anos de trabalho - Exclusiva do empregador - Categorias 107 e 108',
  '87': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 20 anos de trabalho - Exclusiva do empregador - Categorias 107 e 108',
  '88': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 25 anos de trabalho - Exclusiva do empregador - Categorias 107 e 108',
  '91': 'Incidência suspensa em decorrência de decisão judicial - BC CP normal',
  '92': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 15 anos de trabalho',
  '93': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 20 anos de trabalho',
  '94': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 25 anos de trabalho',
  '95': 'Incidência suspensa em decorrência de decisão judicial - BC CP normal - Exclusiva do empregador',
  '96': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 15 anos de trabalho - Exclusiva do empregador',
  '97': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 20 anos de trabalho - Exclusiva do empregador',
  '98': 'Incidência suspensa em decorrência de decisão judicial - BC CP aposentadoria especial aos 25 anos de trabalho - Exclusiva do empregador']

Map tpsInfoIR = [
  '11' : 'Remuneração mensal',
  '12' : '13º salário',
  '14' : 'PLR',
  '31' : 'Remuneração mensal',
  '32' : '13º salário',
  '34' : 'PLR',
  '41' : 'Previdência Social Oficial - PSO - Remuneração mensal',
  '42' : 'PSO - 13º salário',
  '46' : 'Previdência complementar - Salário mensal',
  '47' : 'Previdência complementar - 13º salário',
  '51' : 'Pensão alimentícia - Remuneração mensal',
  '52' : 'Pensão alimentícia - 13º salário',
  '54' : 'Pensão alimentícia - PLR',
  '61' : 'Fundo de Aposentadoria Programada Individual - FAPI - Remuneração mensal',
  '62' : 'Fundo de Aposentadoria Programada Individual - FAPI - 13º salário',
  '63' : 'Fundação de previdência complementar do servidor público - Remuneração mensal',
  '64' : 'Fundação de previdência complementar do servidor público - 13º salário',
  '67' : 'Plano privado coletivo de assistência à saúde',
  '68' : 'Desconto simplificado mensal',
  '70' : 'Parcela isenta 65 anos - Remuneração mensal',
  '71' : 'Parcela isenta 65 anos - 13º salário',
  '72' : 'Diárias',
  '73' : 'Ajuda de custo',
  '74' : 'Indenização e rescisão de contrato, inclusive a título de PDV e acidentes de trabalho',
  '75' : 'Abono pecuniário',
  '76' : 'Rendimento de beneficiário com moléstia grave ou acidente em serviço - Remuneração mensal',
  '77' : 'Rendimento de beneficiário com moléstia grave ou acidente em serviço - 13º salário',
  '700' : 'Auxílio moradia',
  '701' : 'Parte não tributável do valor de serviço de transporte de passageiros ou cargas',
  '702' : 'Bolsa médico residente - remuneração mensal',
  '703' : 'Bolsa médico residente - 13º salário',
  '704': 'Juros de mora recebidos, devidos pelo atraso no pagamento de remuneração por exercício de emprego, cargo ou função',
  '79' : 'Outras isenções',
  '7900' : 'Verba transitada pela folha de pagamento de natureza diversa de rendimento ou retenção/isenção/dedução de IR (exemplo: desconto de convênio farmácia, desconto de consignações, etc.)',
  '7950' : 'Rendimento não tributável',
  '7951' : 'Rendimento não tributável em função de acordos internacionais de bitributação',
  '7952' : 'Rendimento tributável - RRA',
  '7953' : 'Retenção de IR - RRA',
  '7954' : 'Previdência Social Oficial - RRA',
  '7955' : 'Pensão alimentícia - RRA',
  '7956' : 'Valores pagos a titular ou sócio de microempresa ou empresa de pequeno porte, exceto pró-labore e aluguéis',
  '7957' : 'Depósito judicial',
  '7958' : 'Compensação judicial do ano-calendário',
  '7959' : 'Compensação judicial de anos anteriores',
  '7960' : 'Exigibilidade suspensa - Remuneração mensal',
  '7961' : 'Exigibilidade suspensa - 13º salário',
  '7962' : 'Exigibilidade suspensa - Férias',
  '7963' : 'Exigibilidade suspensa - PLR',
  '7964' : 'Exigibilidade suspensa - RRA',
  '9011' : 'Remuneração mensal',
  '9012' : '13º salário',
  '9014' : 'PLR',
  '9031' : 'Remuneração mensal',
  '9032' : '13º salário',
  '9034' : 'PLR',
  '9831' : 'Depósito judicial - Mensal',
  '9832' : 'Depósito judicial - 13º salário',
  '9834' : 'Depósito judicial - PLR',
  '9041' : 'Previdência Social Oficial - PSO - Remuneração mensal',
  '9042' : 'PSO - 13º salário',
  '9046' : 'Previdência complementar - Salário mensal',
  '9047' : 'Previdência complementar - 13º salário',
  '9051' : 'Pensão alimentícia - Remuneração mensal',
  '9052' : 'Pensão alimentícia - 13º salário',
  '9054' : 'Pensão alimentícia - PLR',
  '9061' : 'Fundo de Aposentadoria Programada Individual - FAPI - Remuneração mensal',
  '9062' : 'Fundo de Aposentadoria Programada Individual - FAPI - 13º salário',
  '9063' : 'Fundação de previdência complementar do servidor público - Remuneração mensal',
  '9064' : 'Fundação de previdência complementar do servidor público - 13º salário',
  '9067' : 'Plano privado coletivo de assistência à saúde',
  '9082' : 'Compensação judicial do ano-calendário',
  '9083' : 'Compensação judicial de anos anteriores'
]

Map tpValApurFGTS = [
  '11': 'FGTS mensal',
  '12': 'FGTS 13° salário',
  '13': 'FGTS (período anterior) mensal',
  '14': 'FGTS (período anterior) 13º salário',
  '15': 'FGTS mensal - Aprendiz/Contrato Verde e Amarelo',
  '16': 'FGTS 13° salário - Aprendiz/Contrato Verde e Amarelo',
  '17': 'FGTS (período anterior) mensal - Aprendiz/Contrato Verde e Amarelo',
  '18': 'FGTS (período anterior) 13º salário - Aprendiz/Contrato Verde e Amarelo',
  '21': 'FGTS mês da rescisão',
  '22': 'FGTS 13° salário rescisório',
  '23': 'FGTS aviso prévio indenizado',
  '24': 'FGTS (período anterior) mês da rescisão',
  '25': 'FGTS (período anterior) 13º salário rescisório',
  '26': 'FGTS (período anterior) aviso prévio indenizado',
  '27': 'FGTS mês da rescisão - Aprendiz/Contrato Verde e Amarelo',
  '28': 'FGTS 13° salário rescisório - Aprendiz/Contrato Verde e Amarelo',
  '29': 'FGTS aviso prévio indenizado - Aprendiz/Contrato Verde e Amarelo',
  '30': 'FGTS (período anterior) mês da rescisão - Aprendiz/Contrato Verde e Amarelo',
  '31': 'FGTS (período anterior) 13° salário rescisório - Aprendiz/Contrato Verde e Amarelo',
  '32': 'FGTS (período anterior) aviso prévio indenizado - Aprendiz/Contrato Verde e Amarelo',
  '41': 'FGTS mensal - Indenização compensatória do empregado doméstico',
  '42': 'FGTS 13° salário - Indenização compensatória do empregado doméstico',
  '43': 'FGTS (período anterior) mensal - Indenização compensatória do empregado doméstico',
  '44': 'FGTS (período anterior) 13º salário - Indenização compensatória do empregado doméstico',
  '45': 'FGTS mês da rescisão - Indenização compensatória do empregado doméstico',
  '46': 'FGTS 13° salário rescisório - Indenização compensatória do empregado doméstico',
  '47': 'FGTS aviso prévio indenizado - Indenização compensatória do empregado doméstico',
  '48': 'FGTS (período anterior) mês da rescisão - Indenização compensatória do empregado doméstico',
  '49': 'FGTS (período anterior) 13º salário rescisório - Indenização compensatória do empregado doméstico',
  '50': 'FGTS (período anterior) aviso prévio indenizado - Indenização compensatória do empregado doméstico'
]

Map tpReceita = [
  '056107':	'IRRF – RD TRB ASSAL PAÍS/AUS NO EXT A SERV PAÍS',
  '056108':	'IRRF – EMPREGADO DOMÉSTICO',
  '056109':	'IRRF – EMPREGADO DOMÉSTICO – 13 SAL RESCISÃO',
  '056110':	'IRRF – EMPREGADO DOMÉSTICO – 13 SALÁRIO',
  '056111':	'IRRF – EMP/TRAB RUR CONTRATADO POR SEG ESPECIAL',
  '056112':	'IRRF – EMP/TRAB RUR CONTRAT POR SEG ESP – 13SAL',
  '056113':	'IRRF – EMP/TRAB RUR CONTRAT P/ SEG ESP 13SAL RESC',
  '108201':	'CP SEGURADOS – EMPREGADOS/AVULSO',
  '108202':	'CP SEGURADOS – TRABALHADOR RURAL CURTO PRAZO',
  '108203':	'CP SEGURADOS – EMPREGADO DOMÉSTICO',
  '108204':	'CP SEGURADOS – TRAB RURAL CURTO PRAZO P SEG ESP',
  '108205':	'CP SEGURADOS – EMPREGADO CONTRATADO POR SEG ESP',	
  '108221':	'CP SEGURADOS – EMPREGADOS/AVULSOS – 13 SALÁRIO',
  '108222':	'CP SEGURADOS – TRAB RURAL CURTO PRAZO – 13 SAL',
  '108223':	'CP SEGURADOS – EMPREGADO DOMÉSTICO – 13 SALÁRIO',
  '108224':	'CP SEGURADOS – TRB RU CURTO PRZ P SEG ESP-13SAL',
  '108225':	'CP SEGURADOS – EMP CONTRATADO POR SEG ESP-13SAL',
  '108231':	'CP SEGURADOS – EMPREGADOS – AFERIÇÃO',
  '109901':	'CP SEGURADOS – CONTRIBUINTES INDIVIDUAIS – 11%',
  '109902':	'CP SEGURADOS – CONTRIBUINTES INDIVIDUAIS – 20%',
  '113801':	'CP PATRONAL – EMPREGADOS/AVULSOS',
  '113802':	'CP PATRONAL – ADICIONAL EMPREGADOS/AVULSOS',
  '113803':	'CP PATRONAL – SIMPLES CONCOMIT – EMPREG/AVULSOS',
  '113804':	'CP PATRONAL – CONTRIBUINTES INDIVIDUAIS',
  '113805':	'CP PATRONAL – ADIC CONTRIBUINTES INDIVIDUAIS',
  '113806':	'CP PATRONAL – SIMPLES CONCOMIT – CONTR INDIVID',	
  '113807':	'CP PATRONAL – MEI',
  '113808':	'CP PATRONAL – EMPREGADO DOMÉSTICO',
  '113821':	'CP PATRONAL – EMPREGADOS/AVULSOS – 13 SALÁRIO',
  '113822':	'CP PATRONAL – ADIC EMPREG/AVULSOS – 13 SALÁRIO',
  '113823':	'CP PATRONAL – SIMPLES CONC – EMPREG/AV – 13 SAL',
  '113827':	'CP PATRONAL – MEI – 13 SALÁRIO',
  '113828':	'CP PATRONAL – EMP DOMÉSTICO – 13 SALÁRIO',
  '113831':	'CP PATRONAL – EMPREGADOS – AFERIÇÃO',
  '114101':	'CP PATRONAL – ADICIONAL GILRAT',	
  '114102':	'CP PATRONAL – SIMPLES CONC – ADICIONAL GILRAT',
  '114105':	'CP PATRONAL – ADICIONAL GILRAT COOP DE PRODUÇÃO',	
  '114106':	'CP PATRONAL – ADICIONAL RETENÇÃO LEI 9.711/98',
  '114121':	'CP PATRONAL – ADICIONAL GILRAT – 13 SALÁRIO',
  '114122':	'CP PATRONAL – SIMPLES CONC – ADIC GILRAT-13 SAL',
  '114501':	'CP PATRONAL – COMERC PROD RURAL – SEG ESPECIAL',	
  '115101':	'CP PATRONAL – RECEITA ESPETÁCULOS DESPORTIVOS',
  '115102':	'CP PATRONAL – PATROCÍNIO CLUBES DE FUTEBOL',	
  '115601':	'CP PATRONAL – AQUIS PRODUÇÃO RURAL PF POR PJ',	
  '115602':	'CP PATRONAL – AQUIS PRODUÇÃO RURAL PF POR PF',	
  '115603':	'CP PATRONAL – AQUIS PRODUÇÃO RURAL PF POR PAA',	
  '115604':	'CP PATRONAL – AQUIS PRODUÇÃO RURAL PJ POR PAA',	
  '116201':	'CP PATRONAL – RETENÇÃO LEI 9.711/98',
  '117001':	'CP TERCEIROS – SALÁRIO EDUCAÇÃO',
  '117021':	'CP TERCEIROS – SALÁRIO EDUCAÇÃO – 13 SALÁRIO',
  '117031':	'CP TERCEIROS – SALÁRIO EDUCAÇÃO – AFERIÇÃO',	
  '117601':	'CP TERCEIROS – INCRA',
  '117602':	'CP TERCEIROS – INCRA COM ADICIONAL',
  '117621':	'CP TERCEIROS – INCRA – 13 SALÁRIO',
  '117622':	'CP TERCEIROS – INCRA COM ADICIONAL – 13 SALÁRIO',
  '117631':	'CP TERCEIROS – INCRA – AFERIÇÃO',
  '118101':	'CP TERCEIROS – SENAI',
  '118121':	'CP TERCEIROS – SENAI – 13 SALÁRIO',
  '118131':	'CP TERCEIROS – SENAI – AFERIÇÃO',
  '118401':	'CP TERCEIROS – SESI',	
  '118421':	'CP TERCEIROS – SESI – 13 SALÁRIO',
  '118431':	'CP TERCEIROS – SESI – AFERIÇÃO',
  '119101':	'CP TERCEIROS – SENAC',
  '119121':	'CP TERCEIROS – SENAC – 13 SALÁRIO',
  '119601':	'CP TERCEIROS – SESC',
  '119621':	'CP TERCEIROS – SESC – 13 SALÁRIO',
  '120001':	'CP TERCEIROS – SEBRAE',
  '120002':	'CP TERCEIROS – SEBRAE – EMPR CONTRIBUINTE SESC',
  '120021':	'CP TERCEIROS – SEBRAE – 13 SALÁRIO',
  '120022':	'CP TERCEIROS – SEBRAE – EMPR CONTRIB SESC-13SAL',
  '120031':	'CP TERCEIROS – SEBRAE – AFERIÇÃO',
  '120501':	'CP TERCEIROS – FDEPM',
  '120521':	'CP TERCEIROS – FDEPM – 13 SALÁRIO',
  '120901':	'CP TERCEIROS – FUNDO AEROVIÁRIO',	
  '120921':	'CP TERCEIROS – FUNDO AEROVIÁRIO – 13 SALÁRIO',
  '121301':	'CP TERCEIROS – SENAR -COML PROD RURAL SEG ESPEC',	
  '121302':	'CP TERCEIROS – SENAR – COML PRODUÇÃO RURAL PJ',
  '121303':	'CP TERCEIROS – SENAR – FPG PJ/AGROINDÚSTRIA',
  '121304':	'CP TERCEIROS – SENAR – COML PROD AGROINDÚSTRIA',
  '121305':	'CP TERCEIROS – SENAR – COML PRODUÇÃO RURAL PRPF',
  '121306':	'CP TERCEIROS – SENAR – AQUIS PROD RUR PF POR PJ',
  '121307':	'CP TERCEIROS – SENAR – AQUIS PROD RUR PF POR PF',
  '121323':	'CP TERCEIROS – SENAR – FPG PJ/AGROIND – 13 SAL',
  '121801':	'CP TERCEIROS – SEST',
  '121802':	'CP TERCEIROS – SEST – TRANSPORTADOR AUTÔNOMO',
  '121821':	'CP TERCEIROS – SEST 13º SALÁRIO',
  '122101':	'CP TERCEIROS – SENAT',
  '122102':	'CP TERCEIROS – SENAT – TRANSPORTADOR AUTÔNOMO',
  '122121':	'CP TERCEIROS – SENAT – 13º SALÁRIO',
  '122501':	'CP TERCEIROS – SESCOOP',
  '122521':	'CP TERCEIROS – SESCOOP – 13 SALÁRIO',
  '125101':	'FGTS – DEP COMPENSATÓRIO MENSAL',
  '125102':	'FGTS – DEP COMPENSATÓRIO MÊS RESCISÃO',
  '125103':	'FGTS – DEP COMPENSATÓRIO VERBAS INDENIZATÓRIAS',
  '125105':	'FGTS – DEPÓSITO COMPENSATÓRIO DISSÍDIO/ACORDO',
  '125301':	'FGTS – MULTA RESCISÓRIA 40% OU 20%',
  '125401':	'FGTS – CONTRIBUIÇÃO SOCIAL 10%',
  '164601':	'CP PATRONAL – GILRAT AJUSTADO',
  '164602':	'CP PATRONAL – SIMPLES CONC – GILRAT AJUSTADO',
  '164603':	'CP PATRONAL – GILRAT – AQUIS PROD RUR PF POR PJ',
  '164604':	'CP PATRONAL – GILRAT – AQUIS PROD RUR PF POR PF',
  '164605':	'CP PATRONAL – GILRAT – COML PRODUÇÃO RURAL PJ',
  '164606':	'CP PATRONAL – GILRAT – COML PROD AGROINDÚSTRIA',
  '164607':	'CP PATRONAL – GILRAT – AQUIS PROD RURAL PF-PAA',
  '164608':	'CP PATRONAL – GILRAT – AQUIS PROD RURAL PJ-PAA',
  '164609':	'CP PATRONAL – GILRAT – EMPREGADO DOMÉSTICO',
  '164621':	'CP PATRONAL – GILRAT AJUSTADO – 13 SALÁRIO',
  '164622':	'CP PATRONAL – SIMPLES CONC – GILRAT AJUST-13SAL',
  '164629':	'CP PATRONAL – GILRAT – EMP DOM – 13 SALÁRIO',
  '164631':	'CP PATRONAL – GILRAT – AFERIÇÃO',
  '164701':	'CP PATRONAL – GILRAT – COML PROD RURAL -SEG ESP',
  '165301':	'CP PATRONAL – GILRAT – COML PRODUÇÃO RURAL PRPF',
  '165401':	'CP PATRONAL – COML PRODUÇÃO RURAL PRPF',
  '165701':	'CP PATRONAL – COMERCIALIZAÇÃO PRODUÇÃO RURAL PJ',
  '165702':	'CP PATRONAL – COML PRODUÇÃO AGROINDÚSTRIA',
  '171801':	'FGTS – DEPÓSITO MENSAL',
  '171802':	'FGTS – DEPÓSITO MÊS RESCISÃO',
  '171803':	'FGTS – DEPÓSITO VERBAS INDENIZATÓRIAS',
  '171805':	'FGTS – DEPÓSITO DISSÍDIO/ACORDO',
  '1719'  :	'ENCARGOS DO FGTS',
  '298501':	'CP PATRONAL – CPRB – ART.7º DA LEI 12.546/2011',
  '298504':	'CP PATRONAL – CPRB – C CIVIL-CEI ATÉ 30/11/2015',
  '298506':	'CP PATRONAL – CPRB – C CIVIL-CEI APÓS30/11/2015',
  '299101':	'CP PATRONAL- CPRB – ART. 8º DA LEI 12.546/2011',
  '328006':	'IRRF – REM SERV PREST ASSOCIAD COOP TRABALHO',
  '356201':	'IRRF – PARTICIPAÇÃO LUCROS OU RESULTADOS -PLR'
]

Map codRecReclTrab = [
  '113851': 'CP patronal a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '164651': 'CP GILRAT a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '114151': 'CP para financiamento de aposentadoria especial a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '113852': 'CP adicional a cargo das instituiçoes financeiras sobre a remuneração do segurado empregado ou trabalhador avulso',
  '113854': 'CP patronal a cargo da empresa sobre a remuneração do segurado contribuinte individual',
  '114155': 'CP para financiamento de aposentadoria especial a cargo da empresa sobre a remuneração do segurado contribuinte individual',
  '113855': 'CP adicional a cargo das instituiçoes financeiras sobre a remuneração do segurado contribuinte individual',
  '113858': 'CP patronal a cargo do empregador doméstico sobre a remuneração do segurado empregado doméstico',
  '164659': 'CP GILRAT a cargo do empregador doméstico sobre a remuneração do segurado empregado doméstico',
  '113857': 'CP patronal a cargo do Microempreendedor - MEI sobre a remuneração do segurado empregado',
  '113853': 'CP patronal a cargo da empresa SIMPLES com atividade concomitante sobre a remuneração do segurado empregado ou trabalhador avulso',
  '164652': 'CP GILRAT a cargo da empresa SIMPLES com atividade concomitante sobre a remuneração do segurado empregado ou trabalhador avulso',
  '114152': 'CP adicional GILRAT a cargo da empresa SIMPLES com atividade concomitante sobre a remuneração do segurado empregado ou trabalhador avulso',
  '113856': 'CP patronal a cargo da empresa SIMPLES com atividade concomitante sobre a remuneração do segurado contribuinte individual',
  '117051': 'Salário-Educação a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '117651': 'Incra a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '117652': 'Incra (FPAS 531/795/825) a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '118151': 'Senai a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '118451': 'Sesi a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '119151': 'Senac a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '119651': 'Sesc a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '120051': 'Sebrae a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '120052': 'Sebrae (FPAS 566/574/647) a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '120551': 'FDEPM a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '120951': 'Fundo Aeroviário a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '121353': 'Senar a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '121851': 'Sest a cargo da empresa sobre a remuneração do segurado transportador autônomo',
  '121852': 'Sest a cargo do trabalhador (descontado pela empresa) sobre a remuneração do segurado transportador autônomo',
  '122151': 'Senat a cargo da empresa sobre a remuneração do segurado transportador autônomo',
  '122152': 'Senat a cargo do trabalhador (descontado pela empresa) sobre a remuneração do segurado transportador autônomo',
  '122551': 'Sescoop a cargo da empresa sobre a remuneração do segurado empregado ou trabalhador avulso',
  '108251': 'CP do segurado empregado e trabalhador avulso',
  '108252': 'CP do segurado empregado contratado por curto prazo - Lei 11.718/2009',
  '108253': 'CP do segurado empregado doméstico',
  '108254': 'CP do segurado empregado contratado por curto prazo por empregador segurado especial - Lei 11.718/2009',
  '108255': 'CP do segurado empregado contratado por empregador segurado especial',
  '108257': 'CP do segurado empregado contratado por empregador MEI',
  '109951': 'CP do segurado contribuinte individual - 11%',
  '109952': 'CP do segurado contribuinte individual - 20%',
  '830104': 'PIS - Folha de salários reclamatória trabalhista',
  '593656': 'IRRF - Decisão da Justiça do Trabalho',
  '188951': 'IRRF - RRA - Decisão da Justiça do Trabalho'
]

def paraData = { valor ->
  if (valor instanceof Date) return valor;
  def dataString = valor.toString();
  def data;
  
  dataString = dataString.replaceAll(/\W/, '').trim()
  if (dataString.length() == 6) dataString += '01'
  if (dataString.length() > 8) dataString = dataString.take(8)
  
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor ${valor} não pode ser convertido para uma data válida ${e}"
  }
}


String removeAcentosMethod(String value) {
  if (value == null) return value;
  String stringValue = value
  
  Map replaced = ['À': 'A', 'Á': 'A', 'Â': 'A', 'Ã': 'A', 'Ä': 'A', 'È': 'E', 'É': 'E', 'Ê': 'E', 'Ë': 'E', 'Í': 'I', 'Ì': 'I', 'Î': 'I', 'Ï': 'I', 'Ù': 'U', 'Ú': 'U', 'Û': 'U', 'Ü': 'U', 'Ò': 'O', 'Ó': 'O', 'Ô': 'O', 'Õ': 'O', 'Ö': 'O', 'Ñ': 'N', 'Ç': 'C', 'ª': 'A', 'º': 'O', '§': 'S', '³': '3', '²': '2', '¹': '1', 'à': 'a', 'á': 'a', 'â': 'a', 'ã': 'a', 'ä': 'a', 'è': 'e', 'é': 'e', 'ê': 'e', 'ë': 'e', 'í': 'i', 'ì': 'i', 'î': 'i', 'ï': 'i', 'ù': 'u', 'ú': 'u', 'û': 'u', 'ü': 'u', 'ò': 'o', 'ó': 'o', 'ô': 'o', 'õ': 'o', 'ö': 'o', 'ñ': 'n', 'ç': 'c']
  
  replaced.each { el ->
    stringValue = stringValue.replaceAll(el.key, el.value)
  }
  return stringValue
}

def removeAcentos = { String value -> removeAcentosMethod(value) }

def getDescricaoNatureza = { natureza ->
  switch (natureza) {
    case '0561':
    return 'Rendimento do Trabalho Assalariado';
    break;
    case '3533':
    return 'Aposentadoria, Reserva, Reforma ou Pensão Pagos por Previdência Pública';
    break;
    case '0588':
    return 'Rendimento do Trabalho sem Vínculo Empregatício';
    break;
    case '1889':
    return 'Rendimentos Acumulados - Art. 12-A da Lei nº 7.713, de 1988';
    break;
  }
}

def asList = { val ->
  if (val == null) return []
  if (val instanceof List) return val
  return [val]
}

exportar(removeAcentos:removeAcentos, 
         tpValores: tpValores, 
         tpsInfoIR: tpsInfoIR, 
         tcRCs: tcRCs, 
         paraData: paraData, 
         formataCpf: formataCpf, 
         formataCnpj: formataCnpj, 
         getEmpresaByCnpj : getEmpresaByCnpj,
         getConfiguracao: getConfiguracao, 
         getDscDominioPessoas: getDscDominioPessoas, 
         tpValApurFGTS: tpValApurFGTS, 
         tpReceita: tpReceita, 
         codRecReclTrab: codRecReclTrab, 
         getValor : getValor,
         getDadosEntidade : getDadosEntidade,
         getDadosEntidades : getDadosEntidades,
         getDescricaoNatureza : getDescricaoNatureza,
         asList: asList)