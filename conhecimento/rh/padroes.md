# Padrões que funcionam: RH

Cada padrão cita onde foi visto (`exemplos/rh/<slug>`). Estes padrões vêm dos 61 exemplos válidos extraídos em 2026-12-01 (33 relatórios, 21 scripts, 7 componentes). Nenhum foi testado ainda numa demanda do agente. As fontes e os campos estão em `fontes.md`; os componentes, em `componentes.md`. O que vale igual na Folha (competência, histórico da matrícula, cabeçalho da entidade, `suspender`) está em `conhecimento/folha/padroes.md` e não é repetido aqui.

## Relatórios

### Comece por aqui

1. **O RH é um sistema de cadastros, não de cálculo.** Quase todo relatório parte de um tema `Dados.rh.v1.*` (atestado, empréstimo, período aquisitivo, curso) e busca a matrícula e a pessoa por id em `Dados.pessoal.v2`. Só 3 fontes leem a folha calculada (`relatorio-de-contratos-temporarios` e `-itaguai`, `relatorio-de-licenca-premio-ferias-premio-rj`).
2. **Algumas fontes são calculadas e não aceitam critério:** `tempoServico`, `ppp`, `pgr` recebem tudo em `parametros:` (`idPessoaFisica`, `idFuncionario`, `idPgr`). Ver `fontes.md`.
3. **Seleção avançada no tema do RH:** monte `"id in (1, 2)"` com os ids selecionados e passe em `parametros: [selecaoAvancada: ...]` na própria busca do tema (`relatorio-de-atestados`, linhas 48–50 e 194; `relatorio-de-periodos-aquisitivos-de-adicionais`, linha 62).
4. **Data nula = 01/01/1800.** Teste antes de formatar (`relatorio-de-funcoes-gratificadas`, linha 58).
5. **Efeito colateral:** nenhuma fonte de relatório grava. O classificador marca as 33 como `so_leitura`.

### Esqueleto da fonte

Todos os 33 relatórios usam `Dados.dinamico.v2.novo(esquema)` e terminam em `retornar fonte`/`return fonte`. 15 têm listas aninhadas no esquema (`Esquema.lista(Esquema.objeto([...]))`) para sub-relatórios: parcelas do empréstimo, cronograma e participantes do curso, fatores de risco do PPP, frequência anual da certidão.

```groovy
esquema = [ nome: Esquema.caracter, matricula: Esquema.caracter, ...,
            parcelas: Esquema.lista(Esquema.objeto([ numero: Esquema.inteiro, valor: Esquema.numero ])) ]
fonte = Dados.dinamico.v2.novo(esquema)
fonteEmprestimo = Dados.rh.v1.emprestimos
fonteEmprestimo.busca(criterio: filter, campos: "...").each { ... fonte.inserirLinha(registro) }
retornar fonte
```

Visto em: `relatorio-de-emprestimos` (linhas 1–73), `relatorio-de-cursos` (linhas 1–87).

Sequência comum: busca o tema do RH → junta os ids de matrícula → busca as matrículas em lotes de 100 (`ids.collate(100)`) num mapa `id → dados` → busca o nome social por pessoa (`relacao-de-diarias`, linhas 59–75; `relatorio-de-acidentes-de-trabalho`, linhas 124–137).

### Parâmetros típicos

Relatórios (dos 33) que têm cada tipo de parâmetro na ficha: matrículas `matriculas`/`pMatricula(s)`/`funcionario(s)`/`p_matricula` (18), seleção avançada `selecaoAvancada`/`pSelecaoAvancada`/`selecoesAvancadas`/`pSelecao`/`selecaoAvancadaMatricula` (13), `dataEmissao` (9), `ordem`/`quebra`/`ordenar`/`ordenacao` (7), período `dataInicial`/`dataFinal` ou `pDataInicial`/`pDataFinal` (5), competência (5), `assinatura1..3` (4).

- Prefixo `p` (`pMatricula`, `pDataInicial`) é o estilo dos relatórios mais novos da Betha; os antigos usam o nome direto.
- Lista: `parametros.x.selecionados?.valor` ou `parametros.x.selecionados.collect { Long.parseLong(it.toString()) }` (`relatorio-de-emprestimos`, linha 41). Único: `parametros.x.selecionado.valor`. Data: `parametros.x.valor.format('yyyy-MM-dd')` ou `Datas.formatar(parametros.x.valor, 'yyyy-MM-dd')`.
- Competência: `UtilParam.retornaInicioFimMes(pCompetencia)` do componente `utilitario_parametro` (`relatorio-de-cursos`, linhas 59–60), como na Folha.
- Condição montada pelo usuário: `relatorio-de-atestados` recebe `qtdDias` + `condicaoQtd` (`menorOuIgualQue`, `maiorQue`...) e escolhe o método do `Criterio` (linhas 166–179).

### Documentos e certidões (tempo de serviço, RJ)

- `certidao-de-tempo-de-contribuicao` (Betha, 872 linhas) é o modelo completo: dados da pessoa, cargos ocupados, frequência por ano, períodos de destinação, total por extenso, três assinaturas e lei de aposentadoria por parâmetro.
- `relatorio-de-tempo-de-servico` e `declaracao-de-tempo-de-servico-rj` (Custom) têm os mesmos parâmetros (`pessoaFisica`, `funcionarios`, `exibirExperienciaAnterior`, `dataEmissao`, `assinatura1..3`). A versão RJ não usa `tempoServico`: soma os períodos ela mesma com afastamentos (`perdeTempoServico`), averbações (`averbacaoDetalhada`) e o ato de rescisão de `Dados.'folha-minhafolha'.v2.cadastroRescisao` (linhas 153–172, 279, 540).
- `declaracao-de-tempo-de-servico-documento-rj` (Custom, 114 linhas) é o documento curto: uma matrícula, número do processo e emitente; atos de admissão e demissão por `pessoal.v2.movimentacao` (linhas 41–58); datas por extenso com `formatar("dd ' de ' MMMM ' de ' yyyy")` (linha 38).
- Assinaturas: texto livre em `assinatura1..3`, repassado ao esquema (`relatorio-de-tempo-de-servico`, linhas 60–62 e 198).
- Município e CNPJ do cabeçalho: `Dados.suite.licenciamento.v1.entidades.busca(campos: "municipio(nome)")` (`certidao-de-tempo-de-contribuicao`, linha 143) ou `pessoal.v2.entidade.buscaEntidade(...)` (`relatorio-pgr`, linha 79). A CAT para com `suspender` se a entidade não tem vigência configurada (`relatorio-de-c-a-t`, linhas 148–151).

### Valor por extenso

O componente do RH (`valor_por_extenso`, código em `exemplos/rh/componente-valorporextenso`) devolve **só o número inteiro por extenso, sem "reais" nem centavos**: o trecho de moeda está comentado (linhas 95–122). Os relatórios de tempo de serviço usam para o total de dias e põem a primeira letra maiúscula:

```groovy
getValorPorExtenso = importar("valor_por_extenso").getValorPorExtenso
def valorPorExtenso = getValorPorExtenso(tempoServico.totalLiquido)
valorPorExtenso.substring(0, 1).toUpperCase() + valorPorExtenso.substring(1).toLowerCase()
```

Visto em: `certidao-de-tempo-de-contribuicao` (linhas 2, 245, 275), `relatorio-de-tempo-de-servico` (linhas 4, 167, 177), `relatorio-de-tempo-de-servico-estagiarios`, `declaracao-de-tempo-de-servico-rj`. Atenção: o `valor_por_extenso` da Folha é outro script (sistema 33, `exemplos/folha/componente-valor-por-extenso`) e escreve reais e centavos. Provável: o `importar` resolve o nome dentro do sistema do artefato, e no RH, o mesmo nome dá o extenso sem moeda. Para valor em dinheiro num relatório do RH, não use este componente sem conferir.

### Organograma (quebra por secretaria)

Três caminhos nos exemplos:

1. Componente `organograma_commons` (`relatorio-de-atestados`, linhas 40, 75, 80): `retornaDescricaoQuebraSecretaria(matricula.organograma)` e `criarMascara(numero, idConfiguracao)`. Peça na matrícula `organograma(id, numero, nivel, descricao, configuracao(id, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador)))`.
2. Componente `utilitario_parametro` da Folha: `UtilParam.retornaDescricaoQuebraSecretaria(historicoMatricula.organograma)` (`relatorio-de-contratos-temporarios`, linha 123).
3. Cópia local: `getDescricaoOrganograma(...)` em `relatorio-de-licencas-premio` (linhas 219–249) busca `pessoal.v2.organogramas` por `numero = '...'` e filtra pela `configuracao.id`.

Num relatório novo, use o componente (caminho 1 ou 2).

### Contratos temporários

`relatorio-de-contratos-temporarios` (Betha) e `-itaguai` (Custom) têm o mesmo código, menos a quebra/ordenação: a versão Itaguaí acrescenta ordenação por data de admissão e um `debugQuebra` (sobras de depuração). Filtram `tipo = 'FUNCIONARIO'` + `vinculoTemporario` em memória, contam filhos e dependentes de IRRF com `pessoaFisica.buscaDependente` (linha 223) e pegam o último líquido do ano em `folha.v2.remuneracoes` (linhas 236–247).

### Relatórios repetidos

- `relatorio-de-contratos-temporarios` ≈ `-itaguai` (acima).
- `relatorio-de-tempo-de-servico` × `declaracao-de-tempo-de-servico-rj`: mesmos parâmetros e esquema parecido, cálculo diferente.
- `relatorio-de-licencas-premio` (Betha) × `relatorio-de-licenca-premio-ferias-premio-rj` (Custom): a versão RJ busca também afastamentos e os valores pagos (evento 1 fixo, linha 169).

## Scripts

### Os 21 scripts por finalidade

| Grupo | Qtde | Exemplos |
|---|---|---|
| Importação de concursos (layout da Betha, arquivo `|`) | 14 | `01-importacao-de-tipo-de-comissao-de-avaliacao` … `07-importacao-de-convocacoes-dos-candidatos`, cada um em duas variantes: sem sufixo e `-sistema` ("[Sistema]") |
| Importação de despesas de plano de saúde | 3 | `importacao-de-despesas-de-planos-de-saude-adesao`, `-mensalidade`, `-procedimentos` |
| Importação de empréstimos | 2 | `importacao-de-emprestimo` (arquivo `|` do banco), `importacao-de-emprestimo-econsignado` (JSON do eConsignado/eSocial) |
| Arquivos para consignatária (Custom) | 1 | `econsig-pinheiral`: gera `verbas.txt`, `margemCompleto.txt`, `movimentos.txt` e `retorno.txt` (largura fixa) |
| Diagnóstico (Custom) | 1 | `takada`: soma dias de afastamento por tipo para licença-prêmio; sem parâmetros e com critério de placeholders (`fontes.md`, armadilhas) |

### Padrão: importação de arquivo pelo componente

```groovy
def Concursos = importar("importacao_concursos")          // ou importacao_preparacao_concursos
def arquivo = Arquivo.ler(parametros.arquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador])
while (arquivo.contemProximaLinha()) {
  List dados = arquivo.lerLinha().toString().split(/\|/)
  if (Concursos.posicao(dados, 1) == Concursos.TipoRegistro.TIPOCOMISSAO)
    Concursos.criar([tipo: Concursos.posicao(dados, 2)], Concursos.tipoComissaoAvaliacao)   // grava
}
```

Visto em: `01-importacao-de-tipo-de-comissao-de-avaliacao` (linhas 1–24). A primeira coluna é o tipo de registro (`CONCURSO`, `CANDIDATO`, `CLASSIFICACAO`...). O mesmo desenho vale para plano de saúde e empréstimos: o script lê e valida a linha, monta o mapa e chama `Componente.criar(mapa, tipo)`; no fim, `mensagemUsuario(semErros)` notifica o usuário.

As duas variantes dos concursos:

| | Sem sufixo | `-sistema` ("[Sistema]") |
|---|---|---|
| Componente | `importacao_concursos` | `importacao_preparacao_concursos` |
| Operação de tema | `Dados.rh.v1.importar<Tipo>.importar(conteudo:)` | `Dados.rh.v1.importarPreparacao<Tipo>.importarPreparacao(conteudo:)` e, no fim, `Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo: [tipoArquivoImportacao: "...", idImportacao: ...])` |
| Parâmetros | `arquivo` | `arquivo`, `idImportacao` (e `idConcurso`, `concursoDescricao`, `concursoNumeroEdital`, `concursoAnoConcurso`, `concursoTipoRecrutamento` nos 04–07) |
| Provável uso | rodar à mão no Studio | chamado pela tela de importação do RH, que passa o `idImportacao` |

Visto em: `01-importacao-de-tipo-de-comissao-de-avaliacao-sistema` (linhas 7–8, 20–31), `04-importacao-de-candidatos-sistema` (linhas 9–21, 94).

- A ordem 01 → 07 importa: comissão antes do concurso, candidatos antes de avaliação, classificação e convocação.
- Os 04 gravam também a pessoa física do candidato: `Dados.rh.v1.importarPessoaFisicaConcurso.importa(conteudo:)` (`04-importacao-de-candidatos`, linha 148; `-sistema`, linha 159). "Já existe outra pessoa com este CPF" é tratado como aviso (`04-importacao-de-candidatos`, linha 164).
- Erro de importação vem como texto JSON na exceção; os componentes cortam até `"detail":` ou `{message=` e mostram o "Motivo" (`componente-importacao-concursos`, linhas 30–40).

### Padrão: arquivo de saída de largura fixa

`econsig-pinheiral` (Custom): funções `Alfa(texto, qtd)` (tira acentos e símbolos, completa com espaços), `Numerico` e `NumericoZerado` (linhas 17–45); um `Arquivo.novo` + `Resultado.arquivo` por arquivo escolhido no parâmetro `arquivos` (linhas 49–85). Só lê: `lancamentoEvento` é lido com `buscaLacamentoEvento` (sic, com "Lac", linhas 208 e 267), e a folha com `remuneracoes.buscaComEventos` (linha 277).

### Scripts que gravam (não executar no cliente)

Pela leitura, **19 dos 21 scripts gravam**. O classificador (`python ferramentas/classificar.py`) marca os mesmos 19 como `grava`, mas, até a correção de 2026-12-01, em 7 deles **só por acaso**: a única linha que ele vê é `.criar(` (chamada de componente), porque o componente que de fato grava (`importacao_concursos`) sai `so_leitura`. Ver "Divergências do classificador".

| Script | O que grava (linha) | Classificador |
|---|---|---|
| `01`…`07` sem sufixo (7) | por componente `importacao_concursos`: `Concursos.criar(...)` → `Dados.rh.v1.importar<Tipo>.importar(conteudo:)` (`01`: 23; `02`: 56; `03`: 38, 228; `04`: 73; `05`: 21, 55; `06`: 21, 59; `07`: 64, 69). O `04` grava também `importarPessoaFisicaConcurso.importa` (148) | `grava`, só pelo `.criar(`; no `04` também pela operação de tema |
| `01`…`07` `-sistema` (7) | por componente `importacao_preparacao_concursos`: `.criar(...)` → `importarPreparacao<Tipo>.importarPreparacao(conteudo:)`; e `Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:)` (`01`: 25, 31; `02`: 63, 67; `03`: 39, 243, 246, 254; `04`: 88, 94, 159; `05`: 37, 77, 124, 125; `06`: 35, 89, 90; `07`: 89, 94, 98) | `grava` (`.criar(` e `finalizarImportacao`) |
| `importacao-de-despesas-de-planos-de-saude-adesao`, `-mensalidade`, `-procedimentos` | `Despesas.criar(...)` (105; 106; 142, 185) → `Dados.rh.v1.importarDespesaPlanoSaude.importar` e `importarProcedimentoMedico.importar` (componente, linhas 21, 24); notificação ao usuário | `grava`; o componente também |
| `importacao-de-emprestimo` | `Emprestimos.criar(...)` (125) → `Dados.rh.v1.emprestimos.importa(conteudo:)` (componente, linha 7); notificações (46–91) | `grava`; o componente também |
| `importacao-de-emprestimo-econsignado` | `Emprestimos.criar(emprestimo, "EMPRESTIMO")` (96) → `Dados.rh.v1.importarEmprestimo.importar(...)` com até **5 tentativas** por registro (componente, linhas 5–11); notificações (41, 282) | `grava`; o componente também |

Só leitura, conferidos no código: `econsig-pinheiral` (gera 4 arquivos; nenhuma operação além de `busca*`) e `takada` (só `busca` e `imprimir`). O classificador concorda.

### Divergências do classificador

**Corrigido em 2026-12-01:** o classificador passou a tratar qualquer chamada `.x(conteudo: ...)` como "grava". Com isso, os dois componentes abaixo saem `grava`, e também `exemplos/folha/arquivo-sefip-gfip` (linha 385, `fonteGfipMatricula.importa(conteudo: ...)`). O registro abaixo fica como histórico.

- **`exemplos/rh/componente-importacao-concursos/componente.groovy` grava e sai `so_leitura`.** Linha 16: `mensagemConfirmacao = Servico(tipo).importar(conteudo: conteudo);`, em que `Servico(tipo)` devolve `Dados.rh.v1.importarTipoComissaoAvaliacao`, `importarConcursoProcessoSeletivo` etc. (linhas 54–77). O classificador não vê o tema porque ele vem de um `return` dentro de um `switch`, não de uma atribuição.
- **`exemplos/rh/componente-importacao-preparacao-concursos/componente.groovy`, mesmo caso.** Linha 16: `mensagemConfirmacao = Servico(tipo).importarPreparacao(conteudo: conteudo);` (temas `importarPreparacao*`, linhas 56–74).
- Os 7 scripts sem sufixo que importam `importacao_concursos` só saem `grava` porque a função exportada se chama `criar`. Um script que chamasse o mesmo componente por outro nome passaria como só leitura.
- Regra prática no RH: **todo tema `Dados.rh.v1.importar*` e `finalizarImportacaoArquivo` grava**, e todo script que importa um componente `importacao_*` grava.

### Notificações

Os componentes de importação enviam `Notificacao.nova(msg).para(usuario.id).enviar()` a cada erro e no fim (`componente-importacao-emprestimos`, linhas 30 e 150). É efeito fora do script: mais um motivo para não rodar no cliente.

### Erros e esquisitices nos scripts (não copie)

- `importacao-de-emprestimo-econsignado` lê um arquivo JSON como `txt` e faz o parse à mão (`lerArquivoTexto`, `lerJsonSimples`, linhas 9, 11 e 186).
- O componente `importacao_emprestimos_econsignado_v2` repete o `importar` até 5 vezes quando dá exceção (linhas 5–24). Se a exceção vier depois de gravar, pode duplicar.
- O componente `importacao_emprestimos` exporta `tipoProcedimento` e "Consultas" copiados do componente de plano de saúde (linhas 96–105): código colado; nem é exportado.
