def chaveDirf = "F4Q51M4" // essas chave tem que ser mudada a cada ano
exercicio = 2025

def gerar4010 = true
def gerar4020 = true

lKeyDIRF = ["RTRT","RTPO","RTPP","RTFA","RTSP","RTEP","RTDP","RTPA","RTDS","RTIRF","CJAA","CJAC","ESRT","ESPO","ESPP","ESFA","ESSP","ESEP","ESDP","ESPA","ESDS","ESIR","ESDJ","RIP65","RIDAC","RIIRP","RIAP","RIMOG","RIRPC","RIBMR","RICAP","RIJMRE","RISCP","RIMUN","RISEN","DAJUD"]
mRendimentos = [:]
mRRA = [:]
mPROCJUD = [:]


mProcessoRRA = [:]
mProcessoJud = [:]
mCredores = [:]
mCredoresCnpjCpf = [:]
relac4010 = [:]
relac4020 = [:]
parametros.put('exercicio', [valor: exercicio])
parametros.put('layout', [selecionado: [valor: "INFORMACOES_CONTRIBUINTE"]])
def arq = Arquivo.novo('params.txt','txt');arq.escrever("{}");parametros.put('identificadores',[valor: arq ]);
def layout = parametros.layout.selecionado.valor
def configuracao = importar "ctb.efd.reinf.configuracao"
configuracao.integracao(parametros)
aDIRF = Arquivo.novo("DIRF_Contabil_${exercicio}.txt",'txt')

def vlrBigDecimal = { vlr -> 
  return vlr.toString().replace(',', '.').toBigDecimal()
}

def lEntidades = Dados.contabilidade.v1.entidades.busca(
  "campos": "id,cnpj,nome"
).collect{ it }

MapEntidadesNome = lEntidades.collectEntries { ["${it.id}",it.nome] }
MapEntidades = lEntidades.collectEntries { [it.cnpj, it.id] }

def juntarMap = { map -> 
  def entidadesFinal = [:]
  map.each { cnpj, entidades ->
    if (entidades.size() == 1) {
      entidadesFinal[cnpj] = entidades[0] // Mantém a chave original
    } else {
      if(entidades.nome.toSet().size() ==1){
        entidadesFinal[cnpj] = entidades[0] // Mantém a chave original
      }else{
        entidades.sort{it.nome}
        .eachWithIndex { ent, index -> // Ordena e adiciona contador
          entidadesFinal["${cnpj}_${index + 1}"] = ent
        }
      }
    }
  }
  return entidadesFinal
}

def EntidadesCloud = lEntidades.groupBy{it.cnpj.take(8)}
EntidadesCloud = juntarMap(EntidadesCloud)

def filtroR1000 = "deliverySystem = 'ESOCIAL_CONTABIL' and situacaoEsocial = 'SUCESSO' and descricaoConfiguracaoEvento = 'R-1000 - Informações do Contribuinte'"
def lR1000 = Dados.pessoal.esocial.v1.eventosEnviadosConteudo.busca(
  criterio: filtroR1000,
  ordenacao: "dataEnvio desc"
).collect{it}

def EntidadesEsocial = lR1000.collect{[
  "cnpj":  it.conteudo.evtInfoContri.ideContri.nrInsc.take(8),
  "nome": it.conteudo.context.dscEvento.toUpperCase(),
  "R1000": it
]}
.groupBy{it.cnpj}
EntidadesEsocial = juntarMap(EntidadesEsocial)

if(1==1){
  relac4010["10001"] = ["natRend": "10001","codDirf": "0561"]
  relac4010["10002"] = ["natRend": "10002","codDirf": "0588"]
  relac4010["10003"] = ["natRend": "10003","codDirf": "0588"]
  relac4010["10004"] = ["natRend": "10004","codDirf": "3562"]
  relac4010["10005"] = ["natRend": "10005","codDirf": "3533"]
  relac4010["10006"] = ["natRend": "10006","codDirf": "3533"]
  relac4010["10008"] = ["natRend": "10008","codDirf": "0588"]
  relac4010["10009"] = ["natRend": "10009","codDirf": "0561"]
  relac4010["10010"] = ["natRend": "10010","codDirf": "0561"]
  relac4010["11001"] = ["natRend": "11001","codDirf": "5936"]
  relac4010["11002"] = ["natRend": "11002","codDirf": "5928"]
  relac4010["11003"] = ["natRend": "11003","codDirf": "1895"]
  relac4010["11004"] = ["natRend": "11004","codDirf": "5204"]
  relac4010["11005"] = ["natRend": "11005","codDirf": "6904"]
  relac4010["11007"] = ["natRend": "11007","codDirf": "1895"]
  relac4010["12002"] = ["natRend": "12002","codDirf": "3223"]
  relac4010["12003"] = ["natRend": "12003","codDirf": "3223"]
  relac4010["12004"] = ["natRend": "12004","codDirf": "3556"]
  relac4010["12005"] = ["natRend": "12005","codDirf": "3579"]
  relac4010["12006"] = ["natRend": "12006","codDirf": "3579"]
  relac4010["12007"] = ["natRend": "12007","codDirf": "3579"]
  relac4010["12008"] = ["natRend": "12008","codDirf": "6891"]
  relac4010["12009"] = ["natRend": "12009","codDirf": "3540"]
  relac4010["12010"] = ["natRend": "12010","codDirf": "3540"]
  relac4010["12011"] = ["natRend": "12011","codDirf": "3540"]
  relac4010["12012"] = ["natRend": "12012","codDirf": "5565"]
  relac4010["12013"] = ["natRend": "12013","codDirf": "5565"]
  relac4010["12014"] = ["natRend": "12014","codDirf": "5565"]
  relac4010["12015"] = ["natRend": "12015","codDirf": "6891"]
  relac4010["12037"] = ["natRend": "12037","codDirf": "5232"]
  relac4010["12038"] = ["natRend": "12038","codDirf": "5232"]
  relac4010["12039"] = ["natRend": "12039","codDirf": "5232"]
  relac4010["12045"] = ["natRend": "12045","codDirf": "3277"]
  relac4010["13001"] = ["natRend": "13001","codDirf": "3208"]
  relac4010["13002"] = ["natRend": "13002","codDirf": "3208"]
  relac4010["13003"] = ["natRend": "13003","codDirf": "3208"]
  relac4010["13004"] = ["natRend": "13004","codDirf": "3208"]
  relac4010["13005"] = ["natRend": "13005","codDirf": "3208"]
  relac4010["13006"] = ["natRend": "13006","codDirf": "3208"]
  relac4010["13007"] = ["natRend": "13007","codDirf": "3208"]
  relac4010["13008"] = ["natRend": "13008","codDirf": "3208"]
  relac4010["13009"] = ["natRend": "13009","codDirf": "3208"]
  relac4010["13010"] = ["natRend": "13010","codDirf": "0588"]
  relac4010["13011"] = ["natRend": "13011","codDirf": "3208"]
  relac4010["13012"] = ["natRend": "13012","codDirf": "3208"]
  relac4010["13013"] = ["natRend": "13013","codDirf": "3208"]
  relac4010["13014"] = ["natRend": "13014","codDirf": "3208"]
  relac4010["13015"] = ["natRend": "13015","codDirf": "3208"]
  relac4010["13016"] = ["natRend": "13016","codDirf": "3208"]
  relac4010["13017"] = ["natRend": "13017","codDirf": "3208"]
  relac4010["13018"] = ["natRend": "13018","codDirf": "3208"]
  relac4010["13019"] = ["natRend": "13019","codDirf": "3208"]
  relac4010["13020"] = ["natRend": "13020","codDirf": "3208"]
  relac4010["13021"] = ["natRend": "13021","codDirf": "3208"]
  relac4010["13022"] = ["natRend": "13022","codDirf": "3208"]
  relac4010["13023"] = ["natRend": "13023","codDirf": "3208"]
  relac4010["13025"] = ["natRend": "13025","codDirf": "3208"]
  relac4010["13026"] = ["natRend": "13026","codDirf": "5299"]
  relac4010["13098"] = ["natRend": "13098","codDirf": "3208"]
  relac4010["13099"] = ["natRend": "13099","codDirf": "3208"]
  relac4010["14008"] = ["natRend": "14008","codDirf": "9385"]
}

def removerAcentosEEspeciais = {texto -> 
  if (!texto) return "" // Retorna vazio se for null ou string vazia
  
  // Mapa de substituição manual para remover acentos
  def mapaAcentos = [
    'á':'a', 'à':'a', 'ã':'a', 'â':'a', 'ä':'a',
    'é':'e', 'è':'e', 'ê':'e', 'ë':'e',
    'í':'i', 'ì':'i', 'î':'i', 'ï':'i',
    'ó':'o', 'ò':'o', 'õ':'o', 'ô':'o', 'ö':'o',
    'ú':'u', 'ù':'u', 'û':'u', 'ü':'u',
    'ç':'c', 'ñ':'n',
    'Á':'A', 'À':'A', 'Ã':'A', 'Â':'A', 'Ä':'A',
    'É':'E', 'È':'E', 'Ê':'E', 'Ë':'E',
    'Í':'I', 'Ì':'I', 'Î':'I', 'Ï':'I',
    'Ó':'O', 'Ò':'O', 'Õ':'O', 'Ô':'O', 'Ö':'O',
    'Ú':'U', 'Ù':'U', 'Û':'U', 'Ü':'U',
    'Ç':'C', 'Ñ':'N'
  ]
  
  // Substituir acentos usando o mapa
  texto = texto.collect { c -> mapaAcentos.get(c, c) }.join('')
  
  // Remover caracteres especiais (mantendo letras, números e espaços)
  return texto.replaceAll("[^a-zA-Z0-9\\s]", "")
}


def criarRegistrosDirf = { linhas -> 
  linhas.collectEntries { linha -> 
    if(linha in lKeyDIRF){
      return [linha, (1..13).collectEntries { mes -> [mes, 0] }]
    }else{
      return [linha, (1..12).collectEntries { mes -> [mes, 0] }]
    }
  }
}

def geraCabecalhoPJ = { credor -> 
  def credorId = "${credor}"
  return [
    "BPJDEC",
    "${mCredores[credorId].cpfCnpj}",
    "${mCredores[credorId].nome}",
    "",
  ].join('|')
}

def geraCabecalhoPF = { credor, alimentacao , previdencia -> //* mais coisas a gerar
  def credorId = "${credor}"
  return [
    "BPFDEC",
    "${mCredores[credorId].cpfCnpj}",
    "${mCredores[credorId].nome.toUpperCase()}",
    "",
    "${alimentacao}", 
    "${previdencia}",
    ""
  ].join('|')
}

def geraCabecalhoNatRend = { idRec -> 
  def linhaNatRend = [
    "IDREC",
    "${idRec}",
    "",
  ].join('|')
  .concat('\n')
  return linhaNatRend
}

def gerarCabecalho = { entidadeEFD, entCloud, entidadeLogada = true -> 

  def cabecalho = "Dirf|${parametros.exercicio.valor+1}|${parametros.exercicio.valor}|N||${chaveDirf}|"
  def ehProcJud = mPROCJUD.size() > 0 ? "S" : "N"
  def telefone = ""
  def ddd = ""
  def numero = ""
  def responsavel = ""
  def entidade = ""
  if(entidadeLogada){
    telefone = (parametros?.dadosEntidadeEFD?.responsavel?.telefoneFixo?:"") =~ /^(\d{2})(\d{8,9})$/
    if (telefone.find()) {
      (ddd, numero) = [telefone.group(1), telefone.group(2)]
    }else{
      telefone = (parametros?.dadosEntidadeEFD?.responsavel?.telefoneCelular?:"") =~ /^(\d{2})(\d{8,9})$/
      if (telefone.find()) {
        (ddd, numero) = [telefone.group(1), telefone.group(2)]
      }
    }
    responsavel = [
      "RESPO",
      parametros.dadosEntidadeEFD.responsavel.cpf,
      parametros.dadosEntidadeEFD.responsavel.nome.toUpperCase(),
      ddd,
      numero,
      "",
      "",
      parametros?.dadosEntidadeEFD?.responsavel?.email?:"",
      ""
    ].join("|")
    entidade = [
      "DECPJ",
      "${parametros.dadosEntidadeEFD.cnpjContexto}",
      parametros.dadosEntidadeEFD.nomeEntidade.toUpperCase(),
      "2",
      parametros.dadosEntidadeEFD.responsavel.cpf,
      "N",
      "N",
      "N",
      "N",
      "N",
      "N",
      "N",
      "N",
      "",
      ""
    ].join('|')
  }else{
    def contribuinte = entidadeEFD["R1000"].conteudo;
    def resp = contribuinte.evtInfoContri.infoContri?.inclusao?.infoCadastro?.contato?:contribuinte.evtInfoContri.infoContri?.alteracao?.infoCadastro?.contato;
    telefone =  (resp?.foneCel?:resp?.foneFixo?:"") =~ /^(\d{2})(\d{8,9})$/
    if (telefone.find()) {
      (ddd, numero) = [telefone.group(1), telefone.group(2)]
    }
    responsavel = [
      "RESPO",
      resp.cpfCtt,
      resp.nmCtt.toUpperCase(),
      ddd,
      numero,
      "",
      "",
      resp?.email?:"",
      ""
    ].join("|")
    entidade = [
      "DECPJ",
      "${entCloud.cnpj}",
      removerAcentosEEspeciais(entCloud.nome.toUpperCase()),
      "2",
      resp.cpfCtt,
      "N",
      "N",
      "N",
      "N",
      "N",
      "N",
      "N",
      "N",
      "",
      ""
    ].join('|')
  }
  def linhas = [
    cabecalho,
    responsavel,
    entidade
  ]
  return linhas.join('\n').concat('\n')
}

def buscaCredores = { lIds, modelo = '4010' -> 
  def buscaCloud =  { listaIds -> 
    for(pagina in listaIds.collate(100)){
      def ftCredores = Dados.contabilidade.v1.credores.busca(
        campos: "id,nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)), tipo",
        criterio: "id in (${pagina.join(',')})"
      )
      for(credor in  ftCredores){
        def credorId = "${credor.id}"
        if(!mCredores[credorId]){
          mCredores[credorId] = [
            "id" : credor.id,
            "nome" : removerAcentosEEspeciais(credor.nome.toUpperCase()),
            "cpfCnpj": credor?.credorJuridica?.pessoaJuridica?.cnpj?:credor?.credorFisica?.pessoaFisica?.cpf,
            "indicadorIdentificacaoAlimentando" : "N"
          ]
        }
        mCredoresCnpjCpf[credor?.credorJuridica?.pessoaJuridica?.cnpj?:credor?.credorFisica?.pessoaFisica?.cpf] = credor.id
      }
    }
  }
  
  def buscaDesktop = { listaCnpjCpf -> 
    for(pagina in listaCnpjCpf.collate(100)){
      def pag = "'${pagina.join("','")}'"
      imprimir "${pag}"
      def filtro = modelo == '4010'? "credorFisica.pessoaFisica.cpf in (${pag})" : "credorJuridica.pessoaJuridica.cnpj in (${pag})"
      def ftCredores = Dados.contabilidade.v1.credores.busca(
        campos: "id,nome,credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf)), tipo",
        criterio: filtro
      )
      for(credor in  ftCredores){
        def credorId = "${credor.id}"
        if(!mCredores[credorId]){
          mCredores[credorId] = [
            "id" : credor.id,
            "nome" : removerAcentosEEspeciais(credor.nome.toUpperCase()),
            "cpfCnpj": credor?.credorJuridica?.pessoaJuridica?.cnpj?:credor?.credorFisica?.pessoaFisica?.cpf,
            "indicadorIdentificacaoAlimentando" : "N"
          ]
        }
        mCredoresCnpjCpf[credor?.credorJuridica?.pessoaJuridica?.cnpj?:credor?.credorFisica?.pessoaFisica?.cpf] = credor.id
      }
    }     
  }
  
  if(modelo == '4010'){
    def gbIds = lIds.groupBy{ it.size() }
    def queryDesktop = gbIds.findAll{ it.key == 11 }
    def queryCloud = gbIds.findAll{ it.key != 11 }
    if(!queryDesktop.isEmpty()){
      buscaDesktop(queryDesktop.values().flatten())
    }
    if(!queryCloud.isEmpty()){
      buscaCloud(queryCloud.values().flatten())
    }
  }
  
  if(modelo == '4020'){
    def gbIds = lIds.groupBy{ it.size() }
    def queryDesktop = gbIds.findAll{ it.key == 14 }
    def queryCloud = gbIds.findAll{ it.key != 14 }
    if(!queryDesktop.isEmpty()){
      buscaDesktop(queryDesktop.values().flatten())
    }
    if(!queryCloud.isEmpty()){
      buscaCloud(queryCloud.values().flatten())
    }
  }
}


def getCredoresId =  { codigo ->
  def lCodigo = codigo.split('_')
  return lCodigo[0]
}

def desmebramentoChaveEvento = { codigo , evento ->   
  def lCodigo = codigo.split('_')
  def cloud = lCodigo[0].size() in [11,14] ? false : true
  if(cloud){
    return [
      "credorId" : lCodigo[0],
      "entidadeId" : lCodigo[1],
      "mes" : Integer.valueOf(lCodigo[2]),
      "ano" : lCodigo[3],
      "cpfCnpj": mCredores[lCodigo[0].toString()].cpfCnpj
    ]
  }else{
    return [
      "credorId" : mCredoresCnpjCpf[lCodigo[0]],
      "entidadeId" : MapEntidades[lCodigo[1]],
      "mes" : Integer.valueOf(lCodigo[2]),
      "ano" : lCodigo[3],
      "cpfCnpj": mCredores[mCredoresCnpjCpf[lCodigo[0]].toString()].cpfCnpj
    ]
  }
}

//? 4010
if(gerar4010){
  def filtro4010 = "deliverySystem = 'ESOCIAL_CONTABIL' and situacaoEsocial = 'SUCESSO' and vigencia >= '${exercicio}-01-01T00:00:00' and vigencia <= '${exercicio}-12-31T00:00:00' and descricaoConfiguracaoEvento = 'R-4010 - Informações dos pagamentos beneficiário pessoa física'"
  //! aqui estou desconsiderando o status de sucesso apenas, depois tem que reaver isso.
  // filtro4010 += " and descricao = 'WILLIAN VOLPATO COELHO / 005.687.589-43'"
  // def filtro4010 = "deliverySystem = 'ESOCIAL_CONTABIL' and vigencia >= '2024-01-01T00:00:00' and vigencia <= '2024-12-31T00:00:00' and descricaoConfiguracaoEvento = 'R-4010 - Informações dos pagamentos beneficiário pessoa física'"
  
  def lDados4010 = Dados.pessoal.esocial.v1.eventosEnviadosConteudo.busca(
    criterio: filtro4010
  ).collect{it}
  
  def lCredores4010 = lDados4010.collect{
    return getCredoresId(it.conteudo.context.codigo)
  }.toSet()
  buscaCredores(lCredores4010,'4010')
  
  def lEventos4010 = lDados4010.collect {
    return it + desmebramentoChaveEvento(it.conteudo.context.codigo, '4010')
  }.groupBy { 
    it.entidadeId 
  }.collectEntries { entidadeId, listaEntidade ->
    [entidadeId, listaEntidade.sort{it.cpfCnpj}.groupBy { it.credorId }]
  }
  
  for (it in lEventos4010){//* lista por entidade
    def ent = "${it.key}"
    if(!mRendimentos[ent]) mRendimentos[ent] = [:]; 
    def lCredores = it.value.keySet().collect{el -> "${el}"}
    it.value
    .values()
    .flatten()
    .conteudo.evtRetPF.ideEstab.ideBenef.idePgto
    .flatten()
    .natRend.toSet()
    .sort{el -> el}
    .collect{ el ->  relac4010[el]?.codDirf?:"N/A"}
    .each{ el ->  //* alimenta o map por entidade + natureza de rendimento + credor 
      if(!mRendimentos[ent][el]) mRendimentos[ent][el] = [:];
      lCredores.each{cre -> 
        if(!mRendimentos[ent][el][cre]) mRendimentos[ent][el][cre] = [];
      }
    }
    
    for(el in it.value){ //* lista por credor
      def credorId = "${el.key}"
      def lConteudo = el.value
      .groupBy{ itt -> itt.conteudo.context.codigo }
      .collectEntries { k, v -> [k, v.max { it.dataEnvio }] }
      .values()
      .sort{itt -> itt.mes}
      
      // imprimir lConteudo
      
      def lEvtRetPFInfoPgto = lConteudo.conteudo.flatten().evtRetPF.flatten().ideEstab.flatten().ideBenef.flatten().idePgto.flatten().infoPgto.flatten()  
      def lEvtRetPFDetDed = lEvtRetPFInfoPgto.detDed.flatten()
      def lEvtRetPFRendIsento = lEvtRetPFInfoPgto.rendIsento.flatten()
      def lEvtRetPFInfoProcJud = lEvtRetPFInfoPgto.infoProcJud.flatten()
      def lEvtRetPFInfoRRA = lEvtRetPFInfoPgto.infoRRA.flatten()
      
      //? verificações sobre quais linhas vamos gerar
      def indicadorIdentificacaoAlimentando =  lEvtRetPFDetDed.indTpDeducao.toSet().collect{itt -> itt.toString()}.contains("5") ? "S": "N" // Gerar "S" se exstir pelo menos um registro "cpfDep" com o indTpDeducao igual a "5" no arquivo R-4010. Caso contário, gerar "N"
      def indicadorIdentificacaoPrevidencia =  lEvtRetPFDetDed.indTpDeducao.toSet().collect{itt -> itt.toString()}.intersect(["2", "3", "4"]) ? "N": "N" // Gerar "N" se indTpDeducao for: "2", "3" ou "4". Caso contrário não gerar este campo
      def ehRTPO = lEvtRetPFDetDed.indTpDeducao.toSet().collect{itt -> itt.toString()}.contains("1")
      def ehRTDP = lEvtRetPFDetDed.indTpDeducao.toSet().collect{itt -> itt.toString()}.contains("7")
      def ehRTPP = lEvtRetPFDetDed.indTpDeducao.toSet().collect{itt -> itt.toString()}.contains("2")
      def ehINFPA = indicadorIdentificacaoAlimentando == "S" ? true : false
      def ehRIDAC = !lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.intersect(["2", "8"]).isEmpty()
      def ehRIIRP = lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.contains("3")
      def ehRIAP = lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.contains("4")
      def ehRIMOG = lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.contains("6")
      def ehRIP65 = lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.contains("1")
      def ehRIPTS = lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.contains("5")
      // def ehRIO = lEvtRetPFRendIsento.tpIsencao.toSet().collect{itt -> itt.toString()}.contains("99")
      def ehRIO = false
      def ehINFOJUD  = lEvtRetPFInfoProcJud?.nrProc.collect{itt -> itt.toString() }.size() > 0
      def ehINFORRA = lEvtRetPFInfoRRA?.tpProcRRA.collect{itt -> itt.toString() }.size() > 0
      mCredores[credorId.toString()].put('indicadorIdentificacaoAlimentando', indicadorIdentificacaoAlimentando);
      def cabecalhoPF = geraCabecalhoPF(credorId,indicadorIdentificacaoAlimentando,indicadorIdentificacaoPrevidencia)

      def mCodDirf = [:] //? este mapa é feito por credor, sempre que um novo credor entrar , map morre!
      def mProcCodDirf = [:]
      def mRRACodDirf = [:]

      for(itt in lConteudo){
        for(reg in itt.conteudo.evtRetPF.ideEstab.ideBenef.idePgto){
          if(!relac4010[reg.natRend]){
            imprimir ("[ERRO] - Natureza de rendimento inconsistente ${reg.natRend} - ${mCredores[credorId].nome}")
            continue;
          }
          def codDirf = relac4010[reg.natRend].codDirf
          def chaves = ["RTRT"]
          if(ehRTPO) chaves.add("RTPO") 
          if(ehRTDP) chaves.add("RTDP") 
          chaves.add("RTIRF")
          if(ehRTPP) chaves.add("RTPP")
          if(ehINFPA) chaves.add("INFPA")
          if(ehRIDAC) chaves.add("RIDAC")
          if(ehRIIRP) chaves.add("RIIRP")
          if(ehRIAP) chaves.add("RIAP")
          if(ehRIMOG) chaves.add("RIMOG")
          if(ehRIP65) chaves.add("RIP65")
          if(ehRIPTS) chaves.add("RIPTS")
          if(ehRIO) chaves.add("RIO")
          if(!mCodDirf[codDirf]){
            mCodDirf[codDirf] = criarRegistrosDirf(chaves)
          }
          def vlRTRT = reg.infoPgto.collect{ vl -> (vlrBigDecimal(vl?.vlrRendBruto?:0) - vlrBigDecimal(vl?.rendIsento?.vlrIsento?:0))}.sum()
          def vlRTIRF = reg.infoPgto.collect{ vl -> (vl?.vlrIR?:'0').replace(',', '.').toBigDecimal()}.sum()
          // isso aqui não permite a duplicidade, visto que temos várias versões 
          mCodDirf[codDirf]["RTRT"][itt.mes] = vlRTRT;
          mCodDirf[codDirf]["RTIRF"][itt.mes] = vlRTIRF; 
          if (ehRTPO) {
            def lQuery = reg.infoPgto?.flatten()?.findAll { ell -> ell?.containsKey('detDed') }
            if (!lQuery?.isEmpty()) {
              def vlCHAVE = lQuery*.detDed?.flatten()
              ?.findAll { ell-> ell?.indTpDeducao?.toString() == "1" }
              ?.collect { ell-> (ell?.vlrDeducao ?: '0').replace(',', '.').toBigDecimal() }
              ?.sum() ?: 0
              mCodDirf[codDirf]["RTPO"][itt.mes] = vlCHAVE
            }
          }
          if(ehRTDP){
            def lQuery = reg.infoPgto?.flatten()?.findAll { ell-> ell?.containsKey('detDed') }
            if (!lQuery?.isEmpty()) {
              def vlCHAVE = lQuery*.detDed?.flatten()
              ?.findAll { ell-> ell?.indTpDeducao?.toString() == "7" }
              ?.collect { ell-> (ell?.vlrDeducao ?: '0').replace(',', '.').toBigDecimal() }
              ?.sum() ?: 0
              mCodDirf[codDirf]["RTDP"][itt.mes] = vlCHAVE
            }
          }
          if(ehRTPP){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RTPP"][itt.mes] = vlCHAVE; 
          }
          if(ehINFPA){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["INFPA"][itt.mes] = vlCHAVE; 
          }
          if(ehRIDAC){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIDAC"][itt.mes] = vlCHAVE; 
          }
          if(ehRIIRP){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIIRP"][itt.mes] = vlCHAVE; 
          }
          if(ehRIAP){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIAP"][itt.mes] = vlCHAVE; 
          }
          if(ehRIMOG){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIMOG"][itt.mes] = vlCHAVE; 
          }
          if(ehRIP65){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIP65"][itt.mes] = vlCHAVE; 
          }
          if(ehRIPTS){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIPTS"][itt.mes] = vlCHAVE; 
          }
          if(ehRIO){
            def vlCHAVE = reg.infoPgto.collect{ vl -> (vl?.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()}.sum()
            mCodDirf[codDirf]["RIO"][itt.mes] = vlCHAVE; 
          }
        }
      }
      mCodDirf.each{ itt ->
        if(mCodDirf[itt.key]["RTRT"].values().sum() > 0 ||  
            mCodDirf[itt.key]["RTIRF"].values().sum() > 0 || 
            mCodDirf[itt.key]["RIDAC"].values().sum() > 0 || 
            mCodDirf[itt.key]["RTPO"].values().sum() > 0 ||
            mCodDirf[itt.key]["RTDP"].values().sum() > 0 ||
            mCodDirf[itt.key]["RTPP"].values().sum() > 0 ||
            mCodDirf[itt.key]["INFPA"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIDAC"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIIRP"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIAP"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIMOG"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIP65"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIPTS"].values().sum() > 0 ||
            mCodDirf[itt.key]["RIO"].values().sum() > 0 ){
          mRendimentos[ent][itt.key][credorId].add(cabecalhoPF)
        }
        if(mCodDirf[itt.key]["RTRT"].values().sum() > 0){
          def ln = mCodDirf[itt.key]["RTRT"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTRT|${ln}|")
        }
        if(mCodDirf[itt.key]["RTIRF"].values().sum() > 0){
          def ln = mCodDirf[itt.key]["RTIRF"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTIRF|${ln}|")
        }
      
        if(ehRTPO) {
          def ln = mCodDirf[itt.key]["RTPO"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTPO|${ln}|")
        }
        if(ehRTDP) {
          def ln = mCodDirf[itt.key]["RTDP"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTDP|${ln}|")
        }
        if(ehRTPP) {
          def ln = mCodDirf[itt.key]["RTPP"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTPP|${ln}|")
        }
        if(ehINFPA) {
          def ln = mCodDirf[itt.key]["INFPA"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("INFPA|${ln}|")
        }
        if(ehRIDAC) {
          def ln = mCodDirf[itt.key]["RIDAC"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIDAC|${ln}|")
        }
        if(ehRIIRP) {
          def ln = mCodDirf[itt.key]["RIIRP"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIIRP|${ln}|")
        }
        if(ehRIAP) {
          def ln = mCodDirf[itt.key]["RIAP"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIAP|${ln}|")
        }
        if(ehRIMOG) {
          def ln = mCodDirf[itt.key]["RIMOG"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIMOG|${ln}|")
        }
        if(ehRIP65) {
          def ln = mCodDirf[itt.key]["RIP65"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIP65|${ln}|")
        }
        if(ehRIPTS) {
          def ln = mCodDirf[itt.key]["RIPTS"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIPTS|${ln}|")
        }
        if(ehRIO) {
          def ln = mCodDirf[itt.key]["RIO"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RIO|${ln}|")
        }
      }
    }    
    // //* PROC (nrProcRRA)
    // if(ehINFOJUD){    
    //   def gb = lConteudo.conteudo.evtRetPF.ideEstab.ideBenef.idePgto
    //   .flatten()
    //   .findAll{ el -> 
    //     el.infoPgto.flatten().any { yy -> yy.containsKey('infoProcJud') && yy.vlrRendBruto != '0,00'}
    //   }.collectMany { el ->
    //     el.infoPgto.collect { yy ->
    //       [
    //         "natRend": relac4010[el.natRend]?.codDirf,
    //         "nrProc": yy.infoProcJud.nrProc
    //       ]
    //     }
    //   }.toSet()
    //   .findAll().each { el ->
    //     // imprimir "el.nrProc >> ${el.nrProc} ${el.nrProc.getClass()} \n el.natRend >> ${el.natRend} ${el.natRend.getClass()} \n credorId >> ${credorId} ${credorId.getClass()}"
    //     mPROCJUD.get(el.nrProc, [:]).get(el.natRend, [:]).get(credorId.toString(), [:])
    //   }
    // }
    
    // //* RRA (codDirf)
    // if(ehINFORRA){
    //   def gb = lConteudo.conteudo.evtRetPF.ideEstab.ideBenef.idePgto
    //   .flatten()
    //   .findAll{ el -> 
    //     el.infoPgto.flatten().any { yy -> yy.containsKey('infoRRA') && yy.vlrRendBruto != '0,00'}
    //   }.collectMany { el ->
    //     el.infoPgto.collect { yy ->
    //       [
    //         "natRend": relac4010[el.natRend]?.codDirf,
    //         "nrProcRRA": yy.infoRRA.nrProcRRA
    //       ]
    //     }
    //   }.toSet()
    //   .findAll().each { el ->
    //     mRRA.get(el.nrProcRRA, [:]).get(el.natRend, [:]).get(credorId.toString(), [:])
    //   }
    // }    
    // //* verificando infoProcJud
    // if(ehINFOJUD){
    //   // imprimir "@@ ehINFOJU"
    //   for(itt in lConteudo){
    //     for(reg in itt.conteudo.evtRetPF.ideEstab.ideBenef.idePgto){
    //       def infoPgto = reg.infoPgto.findAll{ el ->  
    //         el.vlrRendBruto != '0,00' &&
    //           el.containsKey('infoProcJud')
    //       }
    //       if(infoPgto.isEmpty()) continue ;
    //       if(!relac4010[reg.natRend]){
    //         // imprimir "[ERRO] - Natureza de rendimento inconsistente ${reg.natRend} - ${mCredores[credorId].nome}"
    //         continue;
    //       }
    //       // imprimir "## 4010 >> infoProcJud >> ${JSON.escrever(reg)}"
    //       def codDirf = relac4010[reg.natRend].codDirf
    //       def chaves = ["RTRT"]
    //       if(ehRTPO) chaves.add("RTPO") 
    //       if(ehRTDP) chaves.add("RTDP") 
    //       chaves.add("RTIRF")
    //       if(ehRTPP) chaves.add("RTPP")
    //       if(ehRIMOG) chaves.add("RIMOG")
    //       for(ln in infoPgto){
    //         // imprimir "## 4010 >> infoProcJud >> infoPgto >>${JSON.escrever(ln)}"
    
    //         def criarProcesso = [
    //           "indOrigRec": ln?.infoProcJud?.indOrigRec?:1,
    //           "nrProc" : ln?.infoProcJud?.nrProc?:"N/A",
    //           "tpInscAdv" : ("${ln?.infoProcJud?.tpInscAdv?:''}" == "2") ? "1"  : (("${ln?.infoProcJud?.tpInscAdv?:''}" == "1") ? "2" : ""), 
    //           "nrInscAdv" : ln?.infoProcJud?.despProcJud?.nrInscAdv?:"",
    //           "nomeAdv" : "", 
    //           "vlrAdv" : ""
    //         ]
    //         mProcessoJud.get(ln.infoProcJud.nrProc,criarProcesso)
    //         // imprimir "mPROCJUD[$ln.infoProcJud.nrProc ${ln.infoProcJud.nrProc.getClass()}][$codDirf ${codDirf.getClass()}][$credorId ${credorId.getClass()}]"
    //         if(!mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]){
    //           mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId] = criarRegistrosDirf(chaves)
    //         }
    //         def vlRTRT = (ln.vlrRendBruto?:"0").replace(',', '.').toBigDecimal()
    //         def vlRTIRF = (ln.vlrIR?:'0').replace(',', '.').toBigDecimal()
    //         mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]["RTRT"][itt.mes]  += vlRTRT;
    //         mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]["RTIRF"][itt.mes] += vlRTIRF; 
    //         if(ehRTPO){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]["RTPO"][itt.mes] += vlCHAVE; 
    //         }
    //         if(ehRTPP){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]["RTPP"][itt.mes] += vlCHAVE; 
    //         }
    //         if(ehRTDP){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]["RTDP"][itt.mes] += vlCHAVE; 
    //         }
    //         if(ehRIMOG){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mPROCJUD[ln.infoProcJud.nrProc][codDirf][credorId]["RIMOG"][itt.mes] += vlCHAVE; 
    //         }
    //       }
    //     }
    //   }
    // }
    // //* verificando infoRRA
    // if(ehINFORRA){
    //   for(itt in lConteudo){
    //     for(reg in itt.conteudo.evtRetPF.ideEstab.ideBenef.idePgto){
    //       def infoPgto = reg.infoPgto.findAll{ el ->  
    //         el.vlrRendBruto != '0,00' &&
    //           el.containsKey('infoRRA')
    //       }
    //       if(infoPgto.isEmpty()) continue ;
    //       tentar{
    //         def codDirf = relac4010[reg.natRend].codDirf
    //       }tratar{
    //         suspender("Erro com a natureza juridica: ${reg.natRend}")
    //       }
    //       def chaves = ["RTRT"]
    //       if(ehRTPO) chaves.add("RTPO") 
    //       if(ehRTDP) chaves.add("RTDP") 
    //       chaves.add("RTIRF")
    //       if(ehRTPP) chaves.add("RTPP")
    //       if(ehRIMOG) chaves.add("RIMOG")
    //       for(ln in infoPgto){
    //         mProcessoRRA.get(ln.infoRRA.nrProcRRA,[
    //           "indOrigRec": ln?.infoRRA?.indOrigRec?:1,
    //           "nrProcRRA" : ln?.infoRRA?.nrProcRRA?:"N/A",
    //           "tpInscAdv" : ("${ln?.infoRRA?.tpInscAdv?:''}" == "2") ? "1"  : (("${ln?.infoRRA?.tpInscAdv?:''}" == "1") ? "2" : ""), 
    //           "nrInscAdv" : ln?.infoProcJud?.despProcJud?.nrInscAdv?:"",
    //           "nomeAdv" : "", 
    //           "vlrAdv" : ""
    //         ])
    //         if(!mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]){
    //           mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId] = criarRegistrosDirf(chaves)
    //         }
    //         def vlRTRT = (ln.vlrRendBruto?:"0").replace(',', '.').toBigDecimal()
    //         def vlRTIRF = (ln.vlrIR?:'0').replace(',', '.').toBigDecimal()
    //         mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]["RTRT"][itt.mes]  += vlRTRT;
    //         mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]["RTIRF"][itt.mes] += vlRTIRF; 
    //         if(ehRTPO){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]["RTPO"][itt.mes] += vlCHAVE; 
    //         }
    //         if(ehRTPP){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]["RTPP"][itt.mes] += vlCHAVE; 
    //         }
    //         if(ehRTDP){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]["RTDP"][itt.mes] += vlCHAVE; 
    //         }
    //         if(ehRIMOG){
    //           def vlCHAVE = (ln.rendIsento?.vlrIsento?:'0').replace(',', '.').toBigDecimal()
    //           mRRA[ln.infoRRA.nrProcRRA][codDirf][credorId]["RIMOG"][itt.mes] += vlCHAVE; 
    //         }
    //       }
    //     }
    //   }
    // }
  }
}

//? 4020
if(gerar4020){
  def filtro4020 = "deliverySystem = 'ESOCIAL_CONTABIL' and situacaoEsocial = 'SUCESSO' and vigencia >= '${exercicio}-01-01T00:00:00' and vigencia <= '${exercicio}-12-31T00:00:00' and descricaoConfiguracaoEvento = 'R-4020 - Informações dos pagamentos beneficiário pessoa jurídica'"
  // filtro4020 += " and descricao = 'INFRASUL - INFRAESTRUTURA E EMPREENDIMENTOS LTDA / 03.094.645/0001-29'"
  
  def lDados4020 = Dados.pessoal.esocial.v1.eventosEnviadosConteudo.busca(
    criterio: filtro4020
  ).collect{it}
  
  def lCredores4020 = lDados4020.collect{
    return getCredoresId(it.conteudo.context.codigo)
  }.toSet()
  buscaCredores(lCredores4020,'4020')
  
  def lEventos4020 = lDados4020.collect {
    return it + desmebramentoChaveEvento(it.conteudo.context.codigo, '4020')
  }.groupBy { 
    it.entidadeId 
  }.collectEntries { entidadeId, listaEntidade ->
    // imprimir listaEntidade
    return [entidadeId, listaEntidade.sort{it.cpfCnpj}.groupBy { it.credorId }]
  }
  
  for (it in lEventos4020){ //* lista por entidade
    def ent = "${it.key}"
    if(!mRendimentos[ent]) mRendimentos[ent] = [:]; 
    def lCredores = it.value.keySet().collect{el -> "${el}"}
    it.value
    .values()
    .flatten()
    .conteudo.evtRetPJ.ideEstab.ideBenef.idePgto
    .flatten()
    .natRend.toSet()
    .collect{ el ->  return "6256"}
    .each{ el ->  //* alimenta o map por entidade + natureza de rendimento + credor 
      if(!mRendimentos[ent][el]) mRendimentos[ent][el] = [:];
      lCredores.each{cre -> 
        if(!mRendimentos[ent][el][cre]) mRendimentos[ent][el][cre] = [];
      }
    }
    // lEventos4020.each{ lEventos4010[it.key] = it.value.sort{el -> Integer.valueOf(el.mes)}} // atualiza dados 
    
    for(el in it.value){ //* lista por credor
      def credorId = "${el.key}"
      def cabecalhoPJ = geraCabecalhoPJ(credorId)      
      def mCodDirf = [:] //? este mapa é feito por credor, sempre que um novo credor entrar , map morre!
      def eventosCredor = el.value
      def eventosAgrupadosCredor = eventosCredor.groupBy { cre ->  cre.conteudo.context.codigo }
      def eventosFiltradosCredor = eventosAgrupadosCredor.collectEntries { codigo, listaEventos ->
        def eventoComMaiorDataEnvio = listaEventos.max { it.dataEnvio }
        [codigo, eventoComMaiorDataEnvio]
      }
      eventosFiltradosCredor = eventosFiltradosCredor.values().sort{cre -> cre.mes}
      for(itt in eventosFiltradosCredor){ //* registros por credor
        for(reg in itt.conteudo.evtRetPJ.ideEstab.ideBenef.idePgto){
          def codDirf = "6256" //! definido pelo Thiago Reis que para PJ sempre vamos fixar esse código da DIRF
          if(!mCodDirf[codDirf]){
            mCodDirf[codDirf] = criarRegistrosDirf(["RTRT", "RTIRF"])
          }
          def vlRTRT = reg.infoPgto.collect{ vl -> (vl?.vlrBruto?:"0").replace(',', '.').toBigDecimal()}.sum()
          def vlRTIRF = reg.infoPgto.collect{ vl -> (vl?.retencoes?.vlrIR?:'0').replace(',', '.').toBigDecimal()}.sum()
          // isso aqui não permite a duplicidade, visto que temos várias versões 
          mCodDirf[codDirf]["RTRT"][itt.mes] += vlRTRT;
          mCodDirf[codDirf]["RTIRF"][itt.mes] += vlRTIRF;
        }
      }  
      mCodDirf.each{ itt ->
        if(mCodDirf[itt.key]["RTRT"].values().sum() > 0 ||  mCodDirf[itt.key]["RTIRF"].values().sum() > 0){
          mRendimentos[ent][itt.key][credorId].add(cabecalhoPJ)
        }
        if(mCodDirf[itt.key]["RTRT"].values().sum() > 0){
          def ln = mCodDirf[itt.key]["RTRT"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTRT|${ln}|")
        }
        if(mCodDirf[itt.key]["RTIRF"].values().sum() > 0){
          def ln = mCodDirf[itt.key]["RTIRF"].values().collect{vl -> vl == 0 ? "" : "${vl.toString().replace('.','')}"}.join('|')
          mRendimentos[ent][itt.key][credorId].add("RTIRF|${ln}|")
        }
      }
    }
  }
}

//* montagem do arquivo , 1 arquivo por entidade

def zipArquivo = [:]
if(mRendimentos){
  for(ent in mRendimentos){ //* gerando 1 arquivo por entidade
    imprimir "@@ ent : ${ent}"
    def ehEntidadeLogada = "${contextoExecucao.idEntidade}" == "${ent.key}"
    def dadosEntidade = EntidadesCloud.find{"${it.value.id}" == "${ent.key}"}
    imprimir "@@ ehEntidadeLogada : ${ehEntidadeLogada}"

    if(!dadosEntidade)continue;
    def dadosEntEFD = null
    if(EntidadesEsocial[dadosEntidade.key] && !ehEntidadeLogada){ //* se não for a entidade logada e a entidade (cnpj) tiver dados no envio do e-Social do R-1000 passamos aqui. 
      dadosEntEFD = EntidadesEsocial[dadosEntidade.key]
    }else{
      if(!ehEntidadeLogada){ //* se não tiver dados dentro da entidade do e-social e não for a entidade logada então continue, não envia nada.
        // imprimir "@@ dadosEntidade.key >> ${dadosEntidade.key}"
        continue ;
      }
    }
      
    // imprimir "@@ dadosEntidade >> ${dadosEntidade}"

    def nomeArquivo = "DIRF_Contabil_${exercicio}_${removerAcentosEEspeciais(dadosEntidade.value.nome).split(" ").join("_")}.txt"
    def arquivoConteudo = ""
    arquivoConteudo += gerarCabecalho(dadosEntEFD,dadosEntidade.value,ehEntidadeLogada) //* montagem dos dados do cabeçalho

    //* gerar os dados da dirf
    for(registro in ent.value.findAll{it.key != 'N/A'}.sort{ell -> ell.key}){
      if(registro.value.isEmpty()) continue; //? retirando regitros onde não tivemos movimentações
      // imprimir "@@registro >> ${registro}"
      arquivoConteudo += geraCabecalhoNatRend(registro.key) //? dados da natureza de rencimento
      for(credor in registro.value){
        if(credor.value.isEmpty()) continue;
        // imprimir "@@credor >> ${credor.value}" 
        arquivoConteudo += credor.value.join("\n").concat('\n')
      }
    }
    arquivoConteudo += "FIMDirf|"
    zipArquivo[dadosEntidade.value.id] = [
      nomeArquivo : nomeArquivo,
      conteudo : arquivoConteudo
    ]
  } 
}

// if(mPROCJUD){
//   for(itt in mPROCJUD.sort{"${mProcessoJud[it.key].tpInscAdv}_${it.key}"}){
//     def cPROC = "PROC|${mProcessoJud[itt.key].values().join('|')}|" 
//     // imprimir cPROC
//     aDIRF.escrever("${cPROC}\n")
//     itt.value.findAll{it.key != "N/A"}.sort{ell -> ell.key }.each{ ell -> 
//       def cIDREC = "IDREC|${ell.key}|"
//       // imprimir cIDREC
//       aDIRF.escrever("${cIDREC}\n")
//       ell.value.each{ uuid -> 
//         def cred = mCredores[uuid.key]
//         def cPJPF = cred.cpfCnpj.size() == 14 ? "BPJPROC|${cred.values()[0]}|${cred.values()[1]}|" : "BPFPROC|${cred.values().join('|')}|"
//         // imprimir cPJPF
//         aDIRF.escrever("${cPJPF}\n")
//         uuid.value.each{ kk -> 
//           if(kk.value.values().sum() != 0){
//             def linha = "${kk.key}|${kk.value.values().collect{ittt -> ittt.toString().replace('.','')}.join('|').concat('|')}"
//             // imprimir linha
//             aDIRF.escrever("${linha}\n")
//           }
//         }
//       }
//     }
//   }
// }

// if(mRRA){
//   for(itt in mRRA){
//     def cRRA = "RRA|${mRRA[itt.key].values().join('|')}|" 
//     // imprimir cRRA
//     aDIRF.escrever("${cRRA}\n")
//     itt.value.findAll{it.key != "N/A"}.sort{ell -> ell.key }.each{ ell -> 
//       def cIDREC = "IDREC|${ell.key}|"
//       // imprimir cIDREC
//       aDIRF.escrever("${cIDREC}\n")
//       ell.value.each{ uuid -> 
//         def cred = mCredores[uuid.key]
//         def cPJPF = cred.cpfCnpj.size() == 14 ? "BPJRRA|${cred.values()[0]}|${cred.values()[1]}|" : "BPFRRA|${cred.values().join('|')}|"
//         // imprimir cPJPF
//         aDIRF.escrever("${cPJPF}\n")
//         uuid.value.each{ kk -> 
//           if(kk.value.values().sum() != 0){
//             def linha = "${kk.key}|${kk.value.values().collect{ittt -> ittt.toString().replace('.','')}.join('|').concat('|')}"
//             // imprimir linha
//             aDIRF.escrever("${linha}\n")
//           }
//         }
//       }
//     }
//   }
// }

if(zipArquivo){
  zipArquivo.each{ chave , dados -> 
    def dirf = Arquivo.novo(dados.nomeArquivo,'txt')
    dirf.escrever(dados.conteudo)
    Resultado.arquivo(dirf).nome("dirf_${exercicio}.zip")
  }
}