---
data: '2026-12-10'
sistema: tributos
status: validada
origem: demandas/2026-12-10-itatiaia-daf607-cnpj-alfanumerico
tags: [simples-nacional, daf607, cnpj-alfanumerico, baixa-automatica, layout]
---
# DAF607 (Simples Nacional / ISS ST): CPF/CNPJ alfanumérico nas posições 55-68 e 75-88

**Descoberta:** com o CNPJ alfanumérico da Receita, os campos de CPF/CNPJ do DAF607 passaram de numéricos para alfanuméricos: posições 55-68 (`linha.subTexto(54, 14)`) e 75-88 (`linha.subTexto(74, 14)`). O script "[Tributos] Baixa do Simples Nacional" (Betha, versão 34) já lia esses campos como texto, mas:

- só tratava como vazio o campo `00000000000000`. Num campo alfanumérico vazio em branco, ele usaria 14 espaços como CNPJ e criaria um contribuinte com documento em branco;
- em 75-88, decidia CPF × CNPJ pelo `000` do começo e validava pelo serviço `contribuintes.validarCpfCnpj`. Não se sabe se esse serviço aceita letras.

**Correção / como usar:** ler o campo sem espaços e em maiúsculas. Campo vazio é só zeros ou só espaços. Com 11 caracteres, é CPF. Validar o CNPJ localmente pelo cálculo novo:

- valor de cada caractere = código ASCII − 48 (`'0'`..`'9'` = 0..9; `'A'` = 17 ... `'Z'` = 42);
- pesos de 2 a 9 da direita para a esquerda, repetindo;
- resto da soma por 11: menor que 2 → DV 0; senão, DV = 11 − resto. O mesmo vale para o CNPJ só numérico.

Exemplo oficial para conferir: `12ABC34501DE35` é válido. Código em `demandas/2026-12-10-itatiaia-daf607-cnpj-alfanumerico/script.groovy` (`VALOR_CARACTERE_CNPJ`, `calcularDvCnpj`, `validarCnpjAlfanumerico`, `identificarDocumento`) e gerador de arquivo de teste em `gera-teste-daf607.py`, na mesma pasta.

**Simulação de script que grava:** o componente `busca_receitas_simples` também grava (`existeTabela` cria a tabela auxiliar; `abreviaturaReceita` envia `Notificacao`). Na simulação, troque-o pela leitura direta: `tabelasAuxiliares.busca(criterio: "descricao = 'Configuração de receitas do Simples Nacional'")` e `tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: ...])`, campos `campo1`..`campo4`.
