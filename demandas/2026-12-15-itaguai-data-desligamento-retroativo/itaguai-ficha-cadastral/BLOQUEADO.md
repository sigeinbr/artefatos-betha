# Relatório da Ficha Cadastral (Itaguaí, relatório 3180438): preparado, NÃO copiado nem executado

`fonte.groovy` tem a alteração (função `buscarDataRetroativa`, campo `dataRetroativaRecisaoContrato`, `rescisao(id,data,motivoRescisao(id))`), mas `classificar.py` retorna `grava` tanto para ela quanto para o `original.groovy` (falso positivo: `.formatar()`/`.toString()` em `pessoaFisica`, linhas ~299-323 do original). Pela regra de segurança, nada foi copiado no Studio nem executado. Falta o técnico decidir se autoriza ou se o classificador é ajustado. O jrxml ainda não foi baixado.
