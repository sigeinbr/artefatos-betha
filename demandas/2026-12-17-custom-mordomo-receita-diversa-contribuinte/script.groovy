// Mordomo de API do Maia - Tributos
// Envia registros ao Service Layer do Tributos (https://tributos.betha.cloud/service-layer-tributos/api).
// Documentacao: https://swagger.betha.cloud/?url=https://tributos.betha.cloud/service-layer-tributos/docs
//
// Pedido atual: PATCH em receitasDiversas, trocando so o contribuinte (idPessoa) do cadastro.
// Le as dividas que tem uma receita diversa como referente. Quando o contribuinte da divida
// e diferente do contribuinte do cadastro da receita diversa (erro de migracao), o cadastro
// da receita diversa passa a ter o contribuinte da divida. A divida nao e alterada.
//
// ATENCAO: sem o parametro preenchido, corrige TODAS as receitas diversas divergentes da entidade.
//
// Variavel de ambiente: token (chave de integracao da entidade)
// Parametros:
//   idReceitaDiversa (Inteiro, opcional) id de uma receita diversa, para corrigir so ela

token = Variavel.token
idFiltro = parametros.idReceitaDiversa?.valor

fonteDividas = Dados.tributos.v2.dividas
fonteReceitasDiversas = Dados.tributos.v2.receitasDiversas
url = "https://tributos.betha.cloud/service-layer-tributos/api/receitasDiversas"

criterioDividas = "idReceitaDiversa is not null"
se(idFiltro){
  criterioDividas = "idReceitaDiversa = $idFiltro"
}

// 1. Dividas com receita diversa, agrupadas pela receita diversa
// (varias parcelas da mesma receita diversa geram um PATCH so)
donos = [:]
qtdDividas = 0
percorrer(fonteDividas.busca(criterio: criterioDividas, campos: "id, codigo, idReceitaDiversa, contribuinte(id, codigo, nome)")){ divida ->
  qtdDividas++
  se(divida.contribuinte?.id){
    chave = "${divida.idReceitaDiversa}".toString()
    se(!donos.containsKey(chave)){
      donos[chave] = [:]
    }
    donos[chave]["${divida.contribuinte.id}".toString()] = [
      id: divida.contribuinte.id,
      codigo: divida.contribuinte.codigo,
      nome: divida.contribuinte.nome,
      divida: divida.codigo
    ]
  }
}

imprimir "Dividas lidas: $qtdDividas | Receitas diversas: ${donos.size()}"

// 2. Compara com o cadastro da receita diversa e corrige as divergentes
iguais = 0
enviados = 0
erros = 0
conflitos = 0
encontradas = 0

percorrer(donos.keySet().toList().collate(30)){ ids ->
  // guarda o resultado da busca antes de comecar a alterar os cadastros
  cadastros = fonteReceitasDiversas.busca(criterio: "id in (${ids.join(',')})", campos: "id, codigo, contribuinte(id, codigo, nome)").collect{ it }

  percorrer(cadastros){ receita ->
    encontradas++
    pessoas = donos["${receita.id}".toString()].values().toList()
    dono = pessoas[0]

    se(pessoas.size() > 1){
      // dividas da mesma receita diversa em nome de pessoas diferentes: nao da para saber quem e o certo
      conflitos++
      imprimir "CONFLITO (nao enviado) => receita diversa id ${receita.id} codigo ${receita.codigo} | contribuinte do cadastro ${receita.contribuinte?.codigo} | contribuintes das dividas ${pessoas.collect{ it.codigo }.join(', ')}"
    }senao{
      se("${dono.id}".toString() == "${receita.contribuinte?.id}".toString()){
        iguais++
      }senao{
        imprimir "DIVERGENTE => receita diversa id ${receita.id} codigo ${receita.codigo} | divida ${dono.divida} | de: ${receita.contribuinte?.id} - ${receita.contribuinte?.nome} | para: ${dono.id} - ${dono.nome}"

        conteudo = [
          idIntegracao: "${receita.id}".toString(),
          receitasDiversas: [
            idGerado: [
              id: receita.id
            ],
            idPessoa: dono.id
          ]
        ];

        imprimir JSON.escrever(conteudo);

        requisicao = Http.servico(url).chaveIntegracao(token)
        requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
        imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"

        se(!(requisicao.codigo() in 200..205)){
          erros++
          imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
        }senao{
          enviados++
        }
      }
    }
  }
}

imprimir "Enviados: $enviados | Erros: $erros | Conflitos: $conflitos | Ja corretos: $iguais | Receitas diversas nao encontradas: ${donos.size() - encontradas}"
