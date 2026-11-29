utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
    exercicioOrigem: Esquema.caracter,
    exercicioDestino: Esquema.caracter,
    recursoOrigem: Esquema.caracter,
    recursoOrigemDesc: Esquema.caracter,
    recursoDestino: Esquema.caracter,
    recursoDestinoDesc: Esquema.caracter,
    size: Esquema.numero,
    siaficIdentificacao: Esquema.caracter 
]

fonte = Dados.dinamico.v2.novo(esquema)
  
exercicioOrigem = parametros.exercicioOrigem.valor;
recursoOrigem = parametros.recursoOrigem.selecionados?.valor?:null;
recursoDestino = parametros.recursoDestino.selecionados?.valor?:null;
semRelacionamento = parametros.semRelacionamento.selecionado?.valor?:"N"; 

imprimir "exercicioOrigem: $exercicioOrigem"
imprimir "recursoOrigem: $recursoOrigem"
imprimir "recursoDestino: $recursoDestino"
imprimir "semRelacionamento: $semRelacionamento"

idConfig = Dados.contabilidade.v1.parametrosOrcamentarios.busca(criterio: "exercicio.ano = $exercicioOrigem",campos: "configRecurso(id)",primeiro: true).configRecurso.id;

//Configurações de Recurso
configuracoesOrcamentariasOrigem = utilitarios.configuracoesCloud(exercicioOrigem);
idRecursoOrigem = configuracoesOrcamentariasOrigem.find{item -> item.configuracao == "RECURSO"};
marcaraRecursoOrigem = utilitarios.formatacaoMascara(idRecursoOrigem);

configuracoesOrcamentariasDestino = utilitarios.configuracoesCloud(exercicioOrigem + 1);
idRecursoDestino = configuracoesOrcamentariasDestino.find{item -> item.configuracao == "RECURSO"};
marcaraRecursoDestino = utilitarios.formatacaoMascara(idRecursoDestino);

mapRecursos = [:]

filtroRecursos = "configuracao.id = $idConfig"

if(recursoOrigem){
    filtroRecursos += " and id in (${recursoOrigem.join(',')})"
}

dadosRecursos = Dados.contabilidade.v1.recursos.busca(criterio: filtroRecursos,campos: "id, numero, descricao, superavitFinanceiro")

for (itemRecursos in dadosRecursos) { 

    chave = [recurso: itemRecursos.id]

    if(!mapRecursos[chave]){
        mapRecursos[chave] = [
            recursoOrigem: utilitarios.formatarCampo(marcaraRecursoOrigem,itemRecursos.numero),
            recursoOrigemDesc: (itemRecursos.superavitFinanceiro == true ? "(SF) - " : "") + itemRecursos.descricao,
            recursoDestino: "",
            recursoDestinoDesc: "",
            recursoDestinoId: 0
        ]
    }else{
        continue;
    }

}


filtroRelacionamentoRecurso = "recursoOrigem.configuracao.id = $idConfig"

if(recursoOrigem){
    filtroRelacionamentoRecurso += " and recursoOrigem.id in (${recursoOrigem.join(',')})"
}

if(recursoDestino){
    filtroRelacionamentoRecurso += " and recursoDestino.id in (${recursoDestino.join(',')})"
}

dadosRelacionamentoRecurso = Dados.contabilidade.v1.relacionamentoRecurso.busca(criterio: filtroRelacionamentoRecurso,campos: "recursoOrigem(id, numero, descricao, superavitFinanceiro), recursoDestino(id, numero, descricao, superavitFinanceiro)")

for (itemRelacionamentoRecurso in dadosRelacionamentoRecurso) { 
    
    chave = [recurso: itemRelacionamentoRecurso.recursoOrigem.id]

    if(mapRecursos[chave]){
        mapRecursos[chave] << [
            recursoDestino: utilitarios.formatarCampo(marcaraRecursoDestino,itemRelacionamentoRecurso.recursoDestino.numero),
            recursoDestinoDesc: (itemRelacionamentoRecurso.recursoDestino.superavitFinanceiro == true ? "(SF) - " : "") + itemRelacionamentoRecurso.recursoDestino.descricao,
            recursoDestinoId: itemRelacionamentoRecurso.recursoDestino.id
        ]
    }else{
        continue;
    }
    
}



if(semRelacionamento == "S"){
  mapRecursos = mapRecursos.findAll{it.value.recursoDestino == ""}
}else if (recursoDestino){
  mapRecursos = mapRecursos.findAll{String.valueOf(it.value.recursoDestinoId) in recursoDestino}
}


mapRecursos.each{ k, v ->

    fonte.inserirLinha([ exercicioOrigem: exercicioOrigem,
                         exercicioDestino: exercicioOrigem + 1,
                         recursoOrigem: v.recursoOrigem,
                         recursoOrigemDesc: v.recursoOrigemDesc,
                         recursoDestino: v.recursoDestino,
                         recursoDestinoDesc: v.recursoDestinoDesc,
                         size: mapRecursos.size(),
                         siaficIdentificacao: siaficIdentificacao ])

}

retornar fonte