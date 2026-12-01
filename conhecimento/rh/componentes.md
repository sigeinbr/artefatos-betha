# Componentes do RH

Componente é um script do tipo `COMPONENTE` que outros scripts importam (`importar("nome")`). Os 7 abaixo foram extraídos em 2026-12-01 da entidade Custom, sistema 75, para `exemplos/rh/componente-<nome>/` (ficha + `componente.groovy`). Todos são da Betha. Tudo aqui foi **observado no código**; nada foi validado numa demanda.

O nome do `importar` não é o `nome` da ficha em dois casos: `valorPorExtenso` é importado como `valor_por_extenso` e `OrganogramaCommons` como `organograma_commons` (o `importar` usa o identificador do componente).

## Índice

| Pasta (`exemplos/rh/`) | Importado como | Grava? | Classificador | Importado por |
|---|---|---|---|---|
| `componente-importacao-concursos` | `importacao_concursos` | **sim**: `Dados.rh.v1.importar<Tipo>.importar(conteudo:)` | `so_leitura` (**errado**, ver abaixo) | os 7 scripts `0N-importacao-...` sem sufixo |
| `componente-importacao-preparacao-concursos` | `importacao_preparacao_concursos` | **sim**: `Dados.rh.v1.importarPreparacao<Tipo>.importarPreparacao(conteudo:)` | `so_leitura` (**errado**) | os 7 scripts `0N-importacao-...-sistema` |
| `componente-importacao-despesas-plano-saude` | `importacao_despesas_plano_saude` | **sim**: `importarProcedimentoMedico.importar`, `importarDespesaPlanoSaude.importar`; notificação | `grava` | `importacao-de-despesas-de-planos-de-saude-adesao`, `-mensalidade`, `-procedimentos` |
| `componente-importacao-emprestimos` | `importacao_emprestimos` | **sim**: `Dados.rh.v1.emprestimos.importa(conteudo:)`; notificação | `grava` | `importacao-de-emprestimo` |
| `componente-importacao-emprestimos-econsignado-v2` | `importacao_emprestimos_econsignado_v2` | **sim**: `Dados.rh.v1.importarEmprestimo.importar(...)`, até 5 tentativas; notificação | `grava` | `importacao-de-emprestimo-econsignado` |
| `componente-organogramacommons` | `organograma_commons` | não | `so_leitura` | `relatorio-de-atestados` |
| `componente-valorporextenso` | `valor_por_extenso` | não | `so_leitura` | `certidao-de-tempo-de-contribuicao`, `relatorio-de-tempo-de-servico`, `relatorio-de-tempo-de-servico-estagiarios`, `declaracao-de-tempo-de-servico-rj` |

## Funções exportadas

### `importacao_concursos` e `importacao_preparacao_concursos`

Mesmo código-base; a "preparação" acrescenta `formatoDataIsValid` e `validaCampoInteger` e chama os temas `importarPreparacao*`.

| Exportado | O que faz |
|---|---|
| `criar(conteudo, tipo)` | **grava.** `Servico(tipo)` escolhe o tema pelo tipo (`switch`, linhas 54–77) e chama `.importar(conteudo:)` ou `.importarPreparacao(conteudo:)` (linha 16). Erro: imprime "NÃO FOI POSSÍVEL IMPORTAR O REGISTRO" e o motivo; não interrompe |
| `tipoComissaoAvaliacao`, `comissaoAvaliacao`, `concurso`, `candidato`, `avaliacao`, `classificacao`, `convocacao` | textos usados como `tipo` em `criar` |
| `TipoRegistro` | valores da coluna 1 do arquivo: `CONCURSO`, `MEMBRO`, `AVALIACAO`, `QUESTAO`, `TIPOCOMISSAO`, `COMISSAO`, `CARGO`, `CARGOAREAREGIAO`, `CARGOAVALIACAO`, `CARGOAVALIACAOAREA`, `EDITAL`, `LOCAL`, `CANDIDATO`, `CLASSIFICACAO`, `CONVOCACAO`, `FIM` |
| `TipoConvocacao` | situações da convocação e `getConvocacoesAnteriores(tipo)`: as que precisam existir antes (ex.: `EMPOSSADO` exige `AGUARDANDO_NOMEACAO` e `NOMEADO`) |
| `encode` (`utf-8`), `delimitador` (`|`) | leitura do arquivo |
| `posicao(campos, n, retornarNull, converterParaBoolean)` | campo `n` (base 1) da linha; `"S"` vira `true` com `converterParaBoolean` |
| `localDateToLocalDateTime(d)`, `validaData(v)` | `"AAAA-MM-DD"` → `"AAAA-MM-DDT01:01:00"` e a checagem desse formato |
| `removeNulls(mapa)`, `removeUltimoCaractere(s)`, `podeCriarEnvio(...)` | utilidades da montagem do registro |

### `importacao_despesas_plano_saude`

| Exportado | O que faz |
|---|---|
| `criar(conteudo, tipo, semErros)` | **grava.** `PROCEDIMENTO` → `Dados.rh.v1.importarProcedimentoMedico.importar`; os demais → `Dados.rh.v1.importarDespesaPlanoSaude.importar` (linhas 15–24). Erro: notificação ao usuário (linha 47) |
| `TipoRegistro` | `MENSALIDADE`, `ADESAO`, `PROCEDIMENTO`, `PROCEDIMENTOS` (linhas 8–13) |
| `getPlanoSaude(id)` | busca `configuracaoPlanoSaude` (descrição, CNPJ e ANS da operadora; linhas 172–176) |
| `mensagemUsuario(semErros)` | **notificação** de fim, com link "Ok" (linha 188) |
| `getValor`, `parseValor`, `parse`, `validaData`, `converteCompetenciaArquivo`, `converteDataFormatadaParaLocalDate`, `localDateToLocalDateTime`, `tipoProcedimento` (1 Consultas, 2 Exames, 3 Fisioterapias, 4 Proced. ambulatoriais) | leitura e conversão dos campos do arquivo |

### `importacao_emprestimos` e `importacao_emprestimos_econsignado_v2`

Exportam `criar`, `encode`, `getValor`, `parseValor`, `validaData`, `parse`, `mensagemUsuario`.

- `importacao_emprestimos.criar` → `Dados.rh.v1.emprestimos.importa(conteudo:)` (linha 7). **Grava.**
- `importacao_emprestimos_econsignado_v2.criar` → `Dados.rh.v1.importarEmprestimo.importar("conteudo": conteudo)` com até 5 tentativas (linhas 1–24) e devolve `[erro, mensagem]`. **Grava.**
- Os dois notificam o usuário em cada erro e no fim (`mensagemUsuario`).

### `organograma_commons` (`OrganogramaCommons`)

| Exportado | O que faz |
|---|---|
| `criarMascara(numero, idConfiguracao)` | busca os níveis em `pessoal.v2.configuracoesOrganogramas` e formata o número. Usa o separador do **último** nível para todos (linhas 18–38) |
| `retornaDescricaoQuebraSecretaria(organogramaMatricula)` | sobe até o nível com `nivelSecretaria` e devolve `"<número mascarado> - <descrição>"`, buscando a secretaria em `pessoal.v2.organogramas` por `numero` (linhas 44–75). Recebe o organograma com `configuracao(id, niveis(...))` |

Cuidado: se nenhum nível tiver `nivelSecretaria`, `retornaNivelSecretaria` devolve `0` (linha 117), o número da secretaria vira só zeros (linhas 62–68) e a busca não acha nada. Nesse caso, e sempre que a secretaria não existir, `descricaoOrganogramaSecretaria` não é atribuída (linha 71) e a função devolve o valor da chamada anterior ou erro (provável). O `utilitario_parametro` da Folha faz o mesmo e devolve `"Secretaria: ..."` (`conhecimento/folha/padroes.md`).

### `valor_por_extenso` (`valorPorExtenso`)

`getValorPorExtenso(valor)`: inteiro por extenso, **sem "reais" nem centavos** (trechos comentados, linhas 95–122). Usado para o total de dias das certidões. O componente de mesmo nome da Folha (`exemplos/folha/componente-valor-por-extenso`) é outro código e escreve a moeda.

## Imports que não são componentes do RH

| Nome no `importar` | O que é | Onde |
|---|---|---|
| `utilitario_parametro` | componente da Folha, não extraído no RH. Usado para `retornaInicioFimMes(competencia)` e `retornaDescricaoQuebraSecretaria(organograma)`. O código da Folha está em `exemplos/folha/componente-utilitario-parametro`; provável que o do RH seja igual, **não conferido** | `relatorio-de-contratos-temporarios` (linhas 1, 48, 123), `-itaguai`, `relatorio-de-cursos` (linhas 1, 59–60) |
| `conteudo` | **não é import.** A contagem automática pegou `fonteEmprestimos.importar("conteudo": conteudo)`, que é a operação de tema `importar` com o mapa `conteudo` | `componente-importacao-emprestimos-econsignado-v2` (linha 11) |

Os componentes do RH não importam outros componentes.
