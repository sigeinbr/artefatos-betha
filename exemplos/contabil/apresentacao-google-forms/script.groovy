/*
	planilha >> https://docs.google.com/spreadsheets/d/1RNG0Xqo3hHtE9gvbzWyfiOXhjABzpJTovAecd7Kqn_c/edit#gid=0
	limpar dados da planilha para serem preenchidos novamente
*/

distancia = 1
endereco = "https://swapi.dev/api/people/"

proximo = true    
while(proximo){
  consulta = Http.servico(endereco).parametro('page', distancia).GET()
  if(consulta.ehJson()){
    json = consulta.json()
    json.results.each{ icon ->  
      //imprimir "icon = $icon"
      imprimir "Nome: $icon.name Peso: $icon.height"
      //resultado = Http.servico("https://script.google.com/macros/s/AKfycbz-pqE562XgfIBeciE454z0aPLTQsNSQSgW4wrEerVNlPLed2PB5qCJ-FkfeoY5sgO0pw/exec").parametro("Nome","$icon.name").parametro("Peso","$icon.height").GET()            
      resultado = Http.servico("https://script.google.com/macros/s/AKfycbxtBgg75_54zBEwzPg0L1Kbi9nIsv0mhBBZ16_v912qPzJBAhvSNiZYA48jS_Y5Dye3rQ/exec").parametro("Nome","$icon.name").parametro("Peso","$icon.height").GET()
    }             
    proximo = (json.next) ? true : false   
  }else{
    imprimir "Erro na requisição:"
    consulta.imprimir()
    proximo = false
  }
  distancia = distancia + 1
}