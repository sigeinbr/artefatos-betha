def fonteEntidade = Dados.pessoal.v2.entidade
def fonteMatriculas = Dados.pessoal.v2.matriculas
def fonteRemuneracoes = Dados.folha.v2.remuneracoes
def fonteManutencaoEstabelecimento = Dados.folha.v2.manutencaoEstabelecimento

def CommonsGRRF = importar('commons_grrf')
def ArquivoZero = importar('grrf_registro_zero')
def ArquivoDez = importar('grrf_registro_dez')
def ArquivoQuarenta = importar('grrf_registro_quarenta')
def ArquivoNoventa = importar('grrf_registro_noventa')

def arquivo = Arquivo.novo('GRRF.RE', 'txt', [encoding: 'iso-8859-1']);

imprimir "Inicio Arquivo tipo 00 - GRRF:" + parametros.id
def arquivoTipoZero = ArquivoZero.informacaoReponsavel(parametros, CommonsGRRF)
arquivo.escrever(arquivoTipoZero.getLinha)
arquivo.novaLinha()
imprimir "Fim Arquivo tipo 00"

imprimir '----------------------------'

imprimir "Inicio Arquivo tipo 10"
def arquivoTipoDez = ArquivoDez.informacaoEmpresa(CommonsGRRF, fonteEntidade, fonteManutencaoEstabelecimento)
arquivo.escrever(arquivoTipoDez.getLinha)
arquivo.novaLinha()
imprimir "Fim Arquivo tipo 10"

imprimir '----------------------------'

imprimir "Inicio Arquivo tipo 40"
def arquivoTipoQuarenta = ArquivoQuarenta.recolhimentoRescisorio(parametros, CommonsGRRF, fonteMatriculas, fonteRemuneracoes)
arquivo.escrever(arquivoTipoQuarenta.getLinhas)
imprimir "Fim Arquivo tipo 40"

imprimir '----------------------------'

imprimir "Inicio Arquivo tipo 90"
def arquivoTipoNoventa = ArquivoNoventa.trailler(CommonsGRRF)
arquivo.escrever(arquivoTipoNoventa.getLinha)
arquivo.novaLinha()
imprimir "Fim Arquivo tipo 90"

Resultado.arquivo(arquivo)