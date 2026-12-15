// Compara as fontes de bairros v1 e v2: só leitura, devolve apenas contagens
total = 0; achouV1 = 0; nomeV1 = 0; achouV2 = 0; nomeV2 = 0; iguais = 0; zero = 0;
percorrer(Dados.procuradoria.v1.referentes.buscar(criterio: "tipoReferente = 'I'")) { referente ->
  se (total >= 30) {
    parar();
  }
  total++;
  n1 = ''; n2 = '';
  se ("${referente.idBairro}".toString() == '0') { zero++; }
  percorrer(Dados.procuradoria.v1.bairros.buscar(criterio: "id = " + referente.idBairro)) { b1 ->
    achouV1++;
    se (b1.nome != null) { n1 = b1.nome; }
  }
  percorrer(Dados.procuradoria.v2.bairros.buscar(criterio: "id = " + referente.idBairro)) { b2 ->
    achouV2++;
    se (b2.nome != null) { n2 = b2.nome; }
  }
  se (n1 != '') { nomeV1++; }
  se (n2 != '') { nomeV2++; }
  se (n1 == n2) { iguais++; }
}
suspender 'TESTE: total=' + total + ' idZero=' + zero + ' achouV1=' + achouV1 + ' nomeV1=' + nomeV1 + ' achouV2=' + achouV2 + ' nomeV2=' + nomeV2 + ' iguais=' + iguais;
// 2026-12-15