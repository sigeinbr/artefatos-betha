formata = { numero, casasDecimais = 2, truncar = true, incluirMoeda = false ->
  return sprintf("${incluirMoeda ? 'R$ ' : ''}%,.${casasDecimais}f", truncar ? Numeros.trunca(BigDecimal.valueOf(numero), casasDecimais) : numero)
}

Scripts.exportar (
  formata: formata
)