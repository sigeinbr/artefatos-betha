// Gera a definição da fonte de dados dinâmica
esquema = [
  descMaterial: Esquema.caracter,
  descEspecif: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  saldoFisico: Esquema.numero,
  saldoFinanceiro: Esquema.numero,
  totalGeral: Esquema.numero,
  ordem: Esquema.inteiro,
  orgNumero: Esquema.caracter,
  orgDesc: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.selecionados.valor;
p_datafin = parametros.p_datafin?.valor?:nulo;
p_grupo = parametros.p_grupo?.selecionado?.valor?:nulo;
p_classe = parametros.p_classe?.selecionados?.valor?:nulo;
p_material = parametros.p_material?.selecionados.valor?:nulo;
p_saldo_zero = parametros.p_descSaldoZero?.selecionado.valor?:nulo;
p_configOrganograma = parametros.conf_organograma?.selecionado?.valor?:nulo;
p_organograma = parametros.organograma?.selecionado?.valor?:nulo;
p_agrupa_organograma = parametros.p_agrupaOrganograma?.selecionado?.valor == 'SIM';


// Configuração dos filtros obrigatórios das fontes que serão utilizadas neste relatório

def filtroMovimentoAlmoxarifado = "almoxarifado.id in (${p_almoxarifado.join(',')})";
mapaSaldoMaterial = [:];
ordem = 0;
totalGeral = 0.00;


if(p_datafin) {
  parametroDhFinal= Datas.dataHora(p_datafin.ano, p_datafin.mes, p_datafin.dia, 23, 59);
  filtroMovimentoAlmoxarifado += " and dataHoraMovimento <= '${parametroDhFinal.format('yyyy-MM-dd HH:mm:ss')}'";
}

if(p_grupo) {
  filtroMovimentoAlmoxarifado += " and material.grupo.id = $p_grupo";
}

if(p_classe) {
  filtroMovimentoAlmoxarifado += " and material.classe.id in (${p_classe.join(',')})";
}

if(p_material) {
  filtroMovimentoAlmoxarifado += " and material.id in (${p_material.join(',')})";
}

// A configuração do organograma só restringe a lista do parâmetro de organograma; o filtro efetivo é o organograma escolhido
if(p_organograma) { 
  filtroMovimentoAlmoxarifado += " and organograma.id = $p_organograma";
}

//Buscando saldo do material nos movimentos do almoxarifado
def fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
def camposMovimento = "tipoMovimento, material(codigoMaterial, descricaoCompleta), materialEspecificacao(id, descricaoCompleta, unidadeMedida(simbolo)), quantidadeMovimento, valorTotalMovimento";

if(p_agrupa_organograma) {
  camposMovimento += ", organograma(numero, descricao)";
}

def dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: filtroMovimentoAlmoxarifado, campos: camposMovimento)

for(def item in dadosMovimentoAlmoxarifado){
    def descMaterial = item.material.descricaoCompleta;
    def codigoMaterial = item.material.codigoMaterial;
    def descEspecif = item.materialEspecificacao.descricaoCompleta;
    def idEspecif = item.materialEspecificacao.id;
    def unidadeMedida = item.materialEspecificacao.unidadeMedida.simbolo;
    def quantidadeMovimento = item.quantidadeMovimento;
    def valorTotalMovimento = item.valorTotalMovimento;
    def tipoMovimento = item.tipoMovimento;

    // Quando agrupa por organograma, os movimentos sem organograma (almoxarifado sem controle por organograma) ficam sem agrupamento
    def orgNumero = p_agrupa_organograma ? item.organograma?.numero : null;
    def orgDesc = p_agrupa_organograma ? item.organograma?.descricao : null;

    // Calcula o saldo físico e financeiro da especificação do material (e do organograma, quando agrupado) e inclui no mapaSaldoMaterial.
    def chaveSaldo = p_agrupa_organograma ? "${idEspecif}|${orgNumero ?: ''}".toString() : idEspecif;

    if(!mapaSaldoMaterial.containsKey(chaveSaldo)) {
        mapaSaldoMaterial[chaveSaldo] = [
            saldoFisico: 0,
            saldoFinanceiro: 0,
            idEspecif: idEspecif,
            descMaterial: descMaterial,
            codigoMaterial: codigoMaterial,
            descEspecif: descEspecif,
            unidadeMedida: unidadeMedida,
            orgNumero: orgNumero,
            orgDesc: orgDesc
        ];
    }

    def saldoItem = mapaSaldoMaterial[chaveSaldo];

    if(tipoMovimento == "ENTRADA") {
        saldoItem.saldoFisico += quantidadeMovimento;
        saldoItem.saldoFinanceiro += valorTotalMovimento;
    } else if(tipoMovimento == "SAIDA") {
        saldoItem.saldoFisico -= quantidadeMovimento;
        saldoItem.saldoFinanceiro -= valorTotalMovimento;
    }
}

ordemPorEspecif = [:];

mapaSaldoMaterial.sort{ a,b ->
    if(p_agrupa_organograma) {
        // Mantém as linhas da mesma especificação juntas, ordenadas por organograma
        return a.value.descMaterial <=> b.value.descMaterial ?: a.value.codigoMaterial <=> b.value.codigoMaterial ?: a.value.idEspecif <=> b.value.idEspecif ?: (a.value.orgNumero ?: '') <=> (b.value.orgNumero ?: '');
    }
    a.value.descMaterial <=> b.value.descMaterial ?: a.value.codigoMaterial <=> b.value.codigoMaterial
}.each { chaveSaldo, saldo ->

    if (!(p_saldo_zero == 'SIM' && saldo.saldoFisico == 0 && saldo.saldoFinanceiro == 0) ) {

        // Sem agrupamento a ordem é por linha; com agrupamento é por especificação (mesma ordem para todos os organogramas)
        if(!p_agrupa_organograma || !ordemPorEspecif.containsKey(saldo.idEspecif)) {
            ordem++;
            ordemPorEspecif[saldo.idEspecif] = ordem;
        }
        totalGeral += saldo.saldoFinanceiro;

        fonte.inserirLinha([
        descMaterial: saldo.descMaterial,
        descEspecif: saldo.descEspecif,
        unidadeMedida: saldo.unidadeMedida,
        saldoFisico: saldo.saldoFisico,
        saldoFinanceiro: saldo.saldoFinanceiro,
        totalGeral: totalGeral,
        ordem: ordemPorEspecif[saldo.idEspecif],
        orgNumero: saldo.orgNumero,
        orgDesc: saldo.orgDesc
    ]);
    }
}

return fonte;