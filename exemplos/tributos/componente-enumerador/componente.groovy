converter = { enumType ->
  objEnum = [:];
  enumType.each { item, valor ->
    objEnum[item] = valor;
  }
  retornar objEnum;
}
esquema = Esquema.objeto([
  valor: Esquema.caracter,
  descricao: Esquema.caracter   
])
Scripts.exportar(converter: converter, esquema: esquema);