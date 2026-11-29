esquema = [
  nome: Esquema.caracter, 
  genero: Esquema.caracter, 
  peso: Esquema.caracter, 
  aniversario: Esquema.caracter       
]

distancia = 1

fonte 	= Dados.dinamico.v2.novo(esquema)
dado 	= []

endereco = "https://swapi.dev/api/people/"

proximo = true    
while(proximo){
  consulta = Http.servico(endereco).parametro('page', distancia).GET()
  if(consulta.ehJson()){
    json = consulta.json()
    json.results.each{ icon ->  
      dado << [
        nome: icon.name, 
        genero: icon.gender, 
        peso: icon.height, 
        aniversario: icon.birth_year 
      ]
      resultado = Http.servico("https://script.google.com/macros/s/AKfycbydXKqt0ef7luWnEL1-9Pii4MW5NlBQBwlUisf3GYCqAdaaLKRr2eoozoM_XYJsy_t5/exec").parametro("Nome","$icon.name").parametro("Peso","$icon.height").GET()            
    }             
    proximo = (json.next) ? true : false   
  }else{
    imprimir "Erro na requisição:"
    consulta.imprimir()
    proximo = false
  }
  distancia = distancia + 1
}

imprimir JSON.escrever(dado)
dado.each{ idad ->  
  fonte.inserirLinha(idad)
}

return fonte