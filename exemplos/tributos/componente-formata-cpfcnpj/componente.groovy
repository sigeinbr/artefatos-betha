retorno = { campo ->
  campoFormatado = "";
  if (Variavel.ocultarCPF?.equals("SIM")) {
    if (campo.tamanho() == 11) {
      return campo.subTexto(0, 3) + '.***.***-' + campo.subTexto(9, 11);
    }
  }
  if (campo.tamanho() == 14){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  } else {
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  retornar campoFormatado;
}

retornoSimples = { campo ->
  if (Variavel.ocultarCPF?.equals("SIM")) {
    if (campo.tamanho() == 11) {
      return campo.subTexto(0, 3) + '******' + campo.subTexto(9, 11);
    }
  }
  retornar campo;
}

Scripts.exportar(
  retorno: retorno,
  retornoSimples: retornoSimples
)