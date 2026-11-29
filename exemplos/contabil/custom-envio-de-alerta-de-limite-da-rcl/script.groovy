// Criado por pedro.correa em 24/10/2025 com base no ticket 56210

//O mes atual mais 11 meses para trás
//O percentual é da despesa liquida com pessoal sobre a receita liquida

componente = importar "componente_rgf_anexo1_2025"; //este é o componente a ser usado caso o poder for Executivo (e este é o caso)

listaEntidade = []
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
camposEntidades = "natureza(id), id, rpps, nome, municipio(nome, uf)";
criterioEntidades = "id > 0 ";
nomeMunicipio = ""

percorrer(fonteEntidades.busca(campos:camposEntidades, criterio:criterioEntidades)){ e ->
  se(e.natureza.id != 1066){
    listaEntidade << e.id
    
    nomeMunicipio = "$e.municipio.nome / $e.municipio.uf"
  }
}
mes = Datas.hoje()
listaMesAno = [mes]

percorrer(1..11){
  mes = mes - 1.mes
  
  listaMesAno << mes
}

Dadoscomponente = componente.listaDadosRelatorio(
    exercicio: Datas.hoje().ano, 
    poder: "E-STN", 
    listaEntidade: listaEntidade, 
    emissao: "ATE",
    mesInicio: null,
    mes: Datas.hoje().mes, 
    valorRCLManual: null,
    valorEmendasIndividuais: null, 
    valorEmendasBancada: null, 
    transfConsorcio: "SIM", //No relatório o padrão é "Modalidade 71" que no script é traduzido para SIM 
    assinatura: null
)

emailsInteressados = parametros.emailsInteressados.selecionados.valor
valorPercentual = Numeros.numero(Dadoscomponente[0].percentualDespesaTotalPessoal.replace("%","").replace(',','.'))
valorPercentualFormat = Dadoscomponente[0].percentualDespesaTotalPessoal
assuntoEmail = "Comunicado automático - despesa total com pessoal - LRF"
textoEmail = "Este é um comunicado AUTOMÁTICO para o PODER EXECUTIVO DO MUNICÍPIO de <b>$nomeMunicipio</b> baseado nas regras da Lei de Responsabilidade Fiscal (LRF) para apuração da Despesa Total com Pessoal (DTP). Com a posição de lançamentos no momento da emissão deste comunicado o índice de DTP é de: <b style='font-size:14px'>${valorPercentualFormat}</b>.<br><br>Considerando o limite de 54% previsto na LC 101/00, Art. 20, III, b: <br><br>"


if(valorPercentual >= 48.6 && valorPercentual < 51.3){
  textoEmail += "<b>Limite de alerta:</b> 90% da DTP. Fundamento legal: LC 101/00, Art. 59, §1º, II - Art. 59. O Poder Legislativo, diretamente ou com o auxílio dos Tribunais de Contas, e o <b>sistema de controle interno de cada Poder</b> e do Ministério Público fiscalizarão o cumprimento desta Lei Complementar, consideradas as normas de padronização metodológica editadas pelo conselho de que trata o art. 67, com ênfase no que se refere a: § 1o Os Tribunais de Contas alertarão os Poderes ou órgãos referidos no art. 20 quando constatarem: II - que o montante da despesa total com pessoal <b>ultrapassou 90% (noventa por cento) do limite;</b>"
}else if(valorPercentual >= 51.3 && valorPercentual < 54){
  textoEmail += "<b>Limite prudencial:</b> 95% da DTP.  Fundamento legal: LC 101/00, Art. 22, Parágrafo único. Art. 22. A verificação do cumprimento dos limites estabelecidos nos arts. 19 e 20 será realizada ao final de cada quadrimestre. Parágrafo único. Se a despesa total com pessoal <b>exceder a 95% (noventa e cinco por cento) do limite</b>, são vedados ao Poder ou órgão referido no art. 20 que houver incorrido no excesso:"
}else if(valorPercentual >= 54){
  textoEmail += "<b>Limite de Despesa total com Pessoal (DTP):</b> Fundamento legal: LC 101/00, Art. 20, III, b. Art. 20. A repartição dos limites globais do art. 19 não poderá exceder os seguintes percentuais: III - na esfera municipal: b) 54% (cinqüenta e quatro por cento) para o Executivo."
}

textoEmail += "<br><br>Recomendamos, para fins de acompanhamento, a emissão do <b>Anexo 01 - Demonstrativo da Despesa com Pessoal</b> no sistema Contábil Cloud para o Poder <b>Executivo</b>."

se(valorPercentual >= 48.6){
  emailsInteressados.each{ EI ->
    email = Email.novo().de('betha@betha.com.br','Betha Sistemas').para(EI,"Usuário interessado")
    email = email.assunto(assuntoEmail).mensagemHtml(textoEmail)
    email = email.enviar()
  }
}