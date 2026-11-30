esquema = [
  nomePessoa: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  dataProtocolo: Esquema.caracter,
  dataNomeacao: Esquema.caracter,
  numeroPortaria: Esquema.caracter,
  cargo: Esquema.caracter,
  matricula: Esquema.caracter,
  tempoAverbacao: Esquema.caracter,
  numeroCertidao: Esquema.caracter,
  cpf: Esquema.caracter,
  rg: Esquema.caracter,
  dataAtual: Esquema.caracter,
  lotacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Parâmetros
nomePessoa = parametros.nomePessoa?.selecionado?.valor?:null
numeroProcesso = parametros.numeroProcesso?.valor?:null
dataProtocolo = parametros.dataProtocolo?.valor?:null
dataNomeacao = parametros.dataNomeacao?.valor?:null
numeroPortaria = parametros.numeroPortaria?.valor?:null
cargo = parametros.cargo?.valor?:null
matricula = parametros.matricula?.valor?:null
tempoAverbacao = parametros.tempoAverbacao?.valor?:null
numeroCertidao = parametros.numeroCertidao?.valor?:null
lotacao = parametros.lotacao?.selecionado?.valor?:null

//Funções
formatarCpf = { cpf -> 
  return cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})','$1\\.$2\\.$3-$4')
}
def dataPorExtenso(data){

	data = data.toString()

	dia = data.substring(0,2)

	mes = data.substring(3,5)

	switch(mes){

		case '01': mes = 'Janeiro'; break;

		case '02': mes = 'Fevereiro'; break;

		case '03': mes = 'Março'; break;

		case '04': mes = 'Abril'; break;

		case '05': mes = 'Maio'; break;

		case '06': mes = 'Junho'; break;

		case '07': mes = 'Julho'; break;

		case '08': mes = 'Agosto'; break;

		case '09': mes = 'Setembro'; break;

		case '10': mes = 'Outubro'; break;

		case '11': mes = 'Novembro'; break;

		case '12': mes = 'Dezembro'; break;}

	ano = data.substring(6,10)

	dataFormatada = dia + " de " + mes + " de " + ano
}
fonteOrganogramas = Dados.pessoal.v2.organogramas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
filtroPessoaFisica = "id = $nomePessoa"
dadosPessoaFisica = fontePessoaFisica.busca(criterio: filtroPessoaFisica,campos: "nome, cpf, numeroRgIdentidade")

percorrer (dadosPessoaFisica) { itemPessoaFisica ->
  cpf = formatarCpf(itemPessoaFisica.cpf)
  rg = itemPessoaFisica.numeroRgIdentidade
  lotacao = fonteOrganogramas.busca(criterio: "id = $lotacao", campos: "descricao", primeiro:true).descricao?:nulo;
  nomePessoa = itemPessoaFisica.nome
  fonte.inserirLinha([
    nomePessoa: nomePessoa,
    numeroProcesso: numeroProcesso,
    dataProtocolo: dataPorExtenso(dataProtocolo.formatar("dd/MM/yyyy")),
    dataNomeacao: dataPorExtenso(dataNomeacao.formatar("dd/MM/yyyy")),
    numeroPortaria: numeroPortaria,
    cargo: cargo,
    matricula: matricula,
    tempoAverbacao: tempoAverbacao.toString(),
    numeroCertidao: numeroCertidao,
    cpf: cpf,
    rg: rg,
    dataAtual: dataPorExtenso(Datas.hoje().formatar("dd/MM/yyyy")),
    lotacao: lotacao
  ])
}















retornar fonte