/*fonteExecucoes = Dados.plataforma.execucoes.v1.execucoes;
filtroExecucoes = "artefato.idArtefato = 4958341 and artefato.tipo = 'SCRIPT' and protocolo != '$contextoExecucao.idProtocolo'"

dadosExecucoes = fonteExecucoes.busca(criterio: filtroExecucoes,campos: "dataHoraUltimaMovimentacao")
cont = 0
for(itemExecucoes in dadosExecucoes) { 
  dataHoraAtual = Datas.hoje()
  if(Datas.adicionaMinutos(itemExecucoes.dataHoraUltimaMovimentacao, 1) >= dataHoraAtual){
    cont++
      }
}
tempoEspera = 30 + (cont * 5)

if(cont > 0){
  if(tempoEspera > 60){tempoEspera = 60}  
  esperar(tempoEspera.segundo)
}*/

def mesPTBR = { mes ->
  switch(mes) {
    case  1  : return "Janeiro"
    case  2  : return "Fevereiro"
    case  3  : return "Março"
    case  4  : return "Abril"
    case  5  : return "Maio"
    case  6  : return "Junho"
    case  7  : return "Julho"
    case  8  : return "Agosto"
    case  9  : return "Setembro"
    case  10 : return "Outubro"
    case  11 : return "Novembro"
    case  12 : return "Dezembro"
    default  : suspender("Mês inválido: ${mes}")
  }
}

//---Inicializa a URL da API
url = "https://api.iteracao.transparencia.betha.cloud/transparencia/api/iteracao"

def finalizaIteracao = { idIteracao, acesso, iteracaoEnviar ->
  envioFinalizaIteracao = Http.servico(url+"/relatorios/finaliza/"+idIteracao).cabecalho(['Authorization':  "Bearer ${acesso}", 'Content-Type': 'application/json']).POST(iteracaoEnviar, Http.JSON)   
  if(!envioFinalizaIteracao.sucesso()){
    envioFinalizaIteracao.imprimir()
    suspender("Não foi finalizada a iteração!")
  }  
}

//---Inicializa as variaveis
def idRelatorioTransp = "" + parametros.codigoRelatorio

//---Busca na fonte Relatorios Transparencia
def fonteRelatorioTransparencia = Dados.contabilidade.v1.relatorioTransparenciaCloud;
def filtroRelatorioTransparencia = "id = $idRelatorioTransp"
def camposRelatorioTransparencia = "entidade(codigoNatureza, cnpj, id, nome), nomeRelatorio, urlDocumento, metadado, protocoloExecucao"
def itemRelatorioTransparencia = fonteRelatorioTransparencia.busca(criterio: filtroRelatorioTransparencia,campos: camposRelatorioTransparencia,  primeiro : true)
def nomeEntidadeEmissao = itemRelatorioTransparencia.entidade.nome;
def entidadeEmissao = String.valueOf(contextoExecucao.idEntidade);
def entidadeRelatorio = itemRelatorioTransparencia.entidade.id ; 	
def usuarioEmissao = contextoExecucao.usuario.id;

//---Dados do relatório
def nomeRelatorio = itemRelatorioTransparencia.nomeRelatorio;
def urlDocumento = itemRelatorioTransparencia.urlDocumento;
def metadado = null

if(itemRelatorioTransparencia?.metadado?:null){
  metadado = JSON.ler(itemRelatorioTransparencia.metadado)
}else{
  suspender("O metadado não está informado dentro do relatório $nomeRelatorio !")
}

//---Buscar nome sanitizado do componente ANTES de baixar o arquivo
componenteRelTransparencia = importar("componente_rel_contas_publica_transparencia_cloud")
dadosRelTransparencia = componenteRelTransparencia.dadosRelatorio(nomeRelatorio)
fileName = dadosRelTransparencia.filename
def nomeArquivoFinal = fileName ?: "relatorio.pdf"

imprimir "Nome do arquivo (sanitizado): " + nomeArquivoFinal

//---Busca relatório da fonte relatorioTranparenciaDocumento
def relatorioDownload = Http.servico(urlDocumento).GET()
if(!relatorioDownload.sucesso()){
  relatorioDownload.imprimir()
  suspender("Não foi possível baixar o relatório da URL: ${urlDocumento}")
}

// ✅ SOLUÇÃO: Passar o nome sanitizado como parâmetro!
def relatorioTransparencia = relatorioDownload.arquivo(nomeArquivoFinal)

imprimir "Arquivo baixado e renomeado para: " + nomeArquivoFinal

//---Busca parametros da fonte Parametros Transparencia
def fonteParametroTransparencia = Dados.contabilidade.v1.transparencia.configuracoes;
def itemParametroTransparencia = fonteParametroTransparencia.busca(campos: "context(entityId, databaseId),key, email").findAll{it.context.entityId.toString() == entidadeEmissao}?:[]
if(!itemParametroTransparencia.isEmpty()){
  itemParametroTransparencia = itemParametroTransparencia.first()
}else{
  itemParametroTransparencia = fonteParametroTransparencia.busca(campos: "context(entityId, databaseId),key, email",primeiro:true)
}
def chaveAcesso = itemParametroTransparencia.key;
def email = itemParametroTransparencia.email;

// Validar chave de acesso e email
if(!chaveAcesso){
  suspender("Chave de acesso não configurada nos parâmetros de transparência!")
}
if(!email){
  suspender("Email não configurado nos parâmetros de transparência!")
}

// Inicializar tipoEntidade
def tipoEntidade = null

if(!!entidadeRelatorio){
  fonteEntidades = Dados.suite.licenciamento.v1.entidades;
  filtroEntidades = "id = $entidadeRelatorio"
  itemEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "natureza(id)",  primeiro : true)
  tipoEntidade = itemEntidades.natureza.id == 1066 ? 'CAM' : 'MUN'
}

def tipoPeriodo = null 
def valorPeriodo = null 
def anoExercicio = null
def poder = null

if(metadado.anoExercicio){
  anoExercicio = metadado.anoExercicio.toInteger()
}else{
  suspender("O metadado 'exercicio' não está recebendo valor corretamente!")
}
if(metadado.tipoPeriodo){
  tipoPeriodo = metadado.tipoPeriodo
}else{
  suspender("O metadado 'tipoPeriodo' não está recebendo valor corretamente!")
}

// Declarar nomeValor antes do switch
def nomeValor = ''

switch(tipoPeriodo) {
  case {it in ['M','Mensal','mensal','Mes','mes']}: 
    tipoPeriodo = 'Mensal'
  	nomeValor = ''
  break;
  case {it in ['B','Bimestre','bimestre']}: 
    tipoPeriodo = 'Bimestral'
  	nomeValor = '° Bimestre'
  break;
  case {it in ['Q','Quadrimestre','quadrimestre']}: 
    tipoPeriodo = 'Quadrimestral'
  	nomeValor = '° Quadrimestre'
  break;
  case {it in ['S','Semestre','semestre']}: 
    tipoPeriodo = 'Semestral'
  	nomeValor = '° Semestre'
  break;
  case {it in ['A','Anual','anual']}: 
    tipoPeriodo = 'Anual'
  	nomeValor = ''
  break;
  case {it in ['T','Trimestre','trimestre']}: 
    tipoPeriodo = 'Trimestral'
  	nomeValor = '° Trimestre'
  break;
  default:
    suspender("Tipo de período inválido: ${tipoPeriodo}")
}

if(metadado.valorPeriodo){
  if(tipoPeriodo == 'Mensal') { 
    valorPeriodo = mesPTBR(metadado.valorPeriodo.toInteger())
  } else {
    valorPeriodo = metadado?.valorPeriodo?metadado.valorPeriodo+nomeValor:''
  }
}else{
  if(!metadado.tipoPeriodo in ['A','Anual','anual']){
    suspender("O metadado 'valorPeriodo' não está recebendo valor corretamente!")
  }
  valorPeriodo = ''
}

if(metadado.poder){
  if(metadado.poder in ['S','Sim', 'S-STN', 'C-STN', 'CONSOLIDADO', 'CON']){
    poder = 'Consolidado'
  }else if(metadado.poder in ['N','Não','Nao','LEGISLATIVO','L-STN'] && tipoEntidade == 'CAM'){     
    poder = 'Legislativo'
  }else{
    poder = 'Executivo'
  }
}

if(!!poder){
  if(poder == 'Legislativo'){
    tipoEntidade = 'CAM';
  }else{
    tipoEntidade = 'MUN';
  }
}else{
  suspender("O metadado 'poder' não está recebendo valor corretamente!")
}

//---Usar dados do componente já carregado anteriormente
codigoRelatorio = dadosRelTransparencia.codigo;
grupoRel = dadosRelTransparencia.grupo;
subGrupoRel = dadosRelTransparencia.subgrupo;

imprimir "codigoRelatorio: " + codigoRelatorio
imprimir "grupoRel: " + grupoRel
imprimir "subGrupoRel: " + subGrupoRel

// Função para remover caracteres especiais e normalizar texto
def normalizarTexto = { texto ->
  if (texto == null) return ""
  return texto.toString().replaceAll("[^a-zA-Z0-9]", "")
}

def textoUnico = ''
if(metadado.tipoPeriodo in ['A','Anual','anual']==false){
  textoUnico = normalizarTexto(codigoRelatorio) + anoExercicio.toString() + normalizarTexto(valorPeriodo) + normalizarTexto(nomeRelatorio) + normalizarTexto(tipoPeriodo) + contextoExecucao.idEntidade.toString() + contextoExecucao.idDatabase.toString() + normalizarTexto(nomeEntidadeEmissao);
}else{
  textoUnico = normalizarTexto(codigoRelatorio) + anoExercicio.toString() + normalizarTexto(nomeRelatorio) + normalizarTexto(tipoPeriodo) + contextoExecucao.idEntidade.toString() + contextoExecucao.idDatabase.toString() + normalizarTexto(nomeEntidadeEmissao);
}

def uuid = Hash.padraoMD5().codifica(textoUnico).texto();

imprimir "textoUnico normalizado: " + textoUnico
imprimir "uuid gerado: " + uuid

// Validar que o UUID tem o formato correto (32 caracteres hexadecimais)
if(!uuid || uuid.length() != 32 || !uuid.matches(/^[a-f0-9]{32}$/)){
  suspender("UUID gerado está inválido: " + uuid)
}

//---Criando a iteracao
iteracao = [
  "cargaInicial": false,
  "emails": [
    [
      "enderecoEmail": email,
      "usuario": usuarioEmissao
    ]
  ]
]
iteracao = JSON.escrever(iteracao)

envioIteracao = Http.servico(url+"/relatorios/").cabecalho(['Authorization':  "Bearer ${chaveAcesso}", 'Content-Type': 'application/json']).POST(iteracao, Http.JSON)   
if(!envioIteracao.sucesso()){
  envioIteracao.imprimir()
  suspender("Não foi criada a iteração!")
}    
respostaIteracao = envioIteracao.json()

//---Adicionando os itens a iteracao
itemArquivo = [
  [
    "iteracao": [
      "id": respostaIteracao.id
    ],
    "conteudo": [
      "tipoPoder": poder,
      "codigo": codigoRelatorio,
      "ano": anoExercicio,
      "informacoesAdicionais": "",
      "tipoPeriodo": tipoPeriodo,
      "periodo": valorPeriodo,
      "grupo": grupoRel,
      "subgrupo": subGrupoRel,
      "titulo": nomeRelatorio,
      "dataHoraUltimaAtualizacao": Datas.hoje().formatar("yyyy-MM-dd")+"T"+Datas.hoje().formatar("HH:mm:ss.SSS")+"Z",
      "dataHoraPublicacao": Datas.hoje().formatar("yyyy-MM-dd")+"T"+Datas.hoje().formatar("HH:mm:ss.SSS")+"Z",
      "entidadeEmitente": nomeEntidadeEmissao,
      "nomeEntidade": nomeEntidadeEmissao,
      "tipoEntidade": tipoEntidade,
      "uuid": uuid,
      "descricao": nomeRelatorio,
      "entidade": contextoExecucao.idEntidade,
      "database": contextoExecucao.idDatabase    
    ]
  ]
]
itemArquivo = JSON.escrever(itemArquivo)

imprimir "=== JSON ITEM ARQUIVO ==="
imprimir itemArquivo
imprimir "==========================="

envioItem = Http.servico(url+"/relatorios/item/").cabecalho(['Authorization':  "Bearer ${chaveAcesso}", 'Content-Type': 'application/json']).POST(itemArquivo, Http.JSON)   
if(!envioItem.sucesso()){
  envioItem.imprimir()
  finalizaIteracao(respostaIteracao.id,chaveAcesso, iteracao)
  suspender("Não foi criado o item!")
}
retornoItem = envioItem.json()

//---Caso possua arquivo enviado apaga para manter atualizado
filtroRelatorioTransparencia = "idEnvio = '${uuid}' and statusEnvio = 'ENVIADO'"

camposRelatorioTransparencia = "idRetorno"

itemRelatorioTransparencia = fonteRelatorioTransparencia.busca(criterio: filtroRelatorioTransparencia,campos: camposRelatorioTransparencia, ordenacao: 'dataHoraEnvio desc',  primeiro : true)
def hashArquivo = itemRelatorioTransparencia?.idRetorno?:'';

if(hashArquivo == ''){Notificacao.nova('hashArquivo vazio')
           .para('waldner.viola')
           .enviar()}

if(hashArquivo!=''){
  apagarArquivo = Http.servico(url+"/arquivos/"+hashArquivo).cabecalho(['Authorization':  "Bearer ${chaveAcesso}"]).DELETE()   
  
  if(!apagarArquivo.sucesso()){
    apagarArquivo.imprimir()
    imprimir("Não foi apagado o relatório anterior!")
   Notificacao.nova('Não foi apagado!')
           .para('waldner.viola')
           .enviar()
  }
}

//---Enviando o arquivo
imprimir "=== PREPARANDO ENVIO ==="
imprimir "Campo do formulário: 'file'"
imprimir "Arquivo (objeto): " + relatorioTransparencia
imprimir "Content-Type: 'application/pdf'"
imprimir "URL destino: " + url + "/relatorios/arquivos/" + uuid
try {
  imprimir "Nome do arquivo no objeto: " + relatorioTransparencia.getFilename()
} catch(Exception e) {
  imprimir "Nome do arquivo: (não disponível)"
}
imprimir "========================"
imprimir "Enviando arquivo..."

envioArquivo = Http.servico(url+"/relatorios/arquivos/"+uuid).cabecalho('Authorization':  "Bearer ${chaveAcesso}").criarFormularioMultipart().parametro("file",relatorioTransparencia, 'application/pdf').POST()   
if(!envioArquivo.sucesso()){
  envioArquivo.imprimir()
  finalizaIteracao(respostaIteracao.id, chaveAcesso, iteracao)
  suspender("Não foi enviado o relatório!")
}
def hashArquivoEnviado = envioArquivo.conteudo()

imprimir "=== RESPOSTA DO ENVIO DO ARQUIVO ==="
imprimir "Conteúdo completo: " + envioArquivo.conteudo()
imprimir "====================================="

imprimir "hashArquivo anterior: " + hashArquivo
imprimir "uuid: " + uuid
imprimir "respostaIteracao.id: " + respostaIteracao.id
imprimir "hashArquivoEnviado: " + hashArquivoEnviado

//---Finalizar iteracao
finalizaIteracao(respostaIteracao.id, chaveAcesso, iteracao)

//---Salva que deu certo
enviado = envioArquivo.sucesso()?'ENVIADO':'AGUARDANDO_ENVIO'
fonteRelatorioTransparencia.atualiza(parametros: [id: idRelatorioTransp], conteudo: [statusEnvio:enviado, idEnvio:uuid, idRetorno:hashArquivoEnviado]);