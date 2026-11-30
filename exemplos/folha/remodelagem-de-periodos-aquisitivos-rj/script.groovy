contadorMatricula = 0
percorrer(parametros.matriculas.selecionados){
  contadorMatricula++;
}
se(contadorMatricula > 0) {
  matriculaSelecao = parametros.matriculas.selecionados
}senao {
  matriculaSelecao = nulo
}

filtroMatriculas = Criterio.onde('situacao').diferenteDe('DEMITIDO').e('tipo').diferenteDe('AUTONOMO')
  .e('id').contidoEm(matriculaSelecao, [delimitador: ''])

fonteMatriculas = Dados.pessoal.v2.matriculas;
dadosMatriculas = fonteMatriculas.busca(campos: "id, tipo", criterio: filtroMatriculas)

authorization = parametros.authorization.valor
useraccess = parametros.useraccess.valor
tipoPeriodo = parametros.tipoPeriodo.selecionado
ambiente = parametros.ambiente.selecionado

imprimir 'authorization: ' + authorization
imprimir 'useraccess: ' + useraccess
imprimir 'tipoPeriodo: ' + tipoPeriodo
imprimir 'ambiente: ' + ambiente

if(!authorization.toLowerCase().startsWith('bearer')) authorization = "bearer ${authorization}"

dadosMatriculas.each{ it ->
  id = it.id
  
  url = "${ambiente}/folha/api/${tipoPeriodo}/${id}/remodelar" 
  
  imprimir 'id: ' + id
  imprimir 'url: ' + url
  
  resposta = Http.servico(url).cabecalho('Authorization', authorization).cabecalho('User-Access', useraccess).POST(Http.JSON)
  
  if (resposta.sucesso()){
    imprimir "Períodos aquisitivos da matrícula ID: ${id} remodelados com sucesso!"
  }else{ 
    resposta.imprimir()
    suspender 'Não foi possivel remodelar os períodos aquisitivos da matrícula ID : ${id}!'
  } 
}