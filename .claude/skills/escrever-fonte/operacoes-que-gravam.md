# Operações que gravam dados ou têm efeito fora do script

**Verificação automática:** `python ferramentas/classificar.py <arquivo.groovy>` aplica esta lista (comentários e textos entre aspas são ignorados) e sai com `grava` ou `so_leitura`. Os testes estão em `tests/test_classificar.py`. Ao acrescentar uma linha nesta tabela, acrescente o padrão e um teste lá.

Regra para operações de tema: qualquer chamada num tema `Dados.*` (ou numa variável que aponta para ele) que **não** seja `busca*` conta como "grava", **a não ser** que receba `campos:`/`criterio:` e não receba `conteudo:`. Exemplo real: `depreciacaoBensDados.atualizarDepreciacao(conteudo: lista)` em `exemplos/patrimonio/depreciacao-metodo-linear/`. O nome do ativo também pode vir entre aspas ou em colchetes: `Dados.'folha-integracao'.v1.envioEsfinge.importa(...)`, `Dados.'folha-minhafolha'.v1.pessoaFisicaIntegracao.atualizar(...)`, `Dados['folha'].v2` (Folha, 2026-11-30: `exemplos/folha/busca-dados-tce-e-sfinge`, `importacao-do-sisobi-sistema-de-controle-de-obitos`).

Use esta lista para classificar um script como **"grava dados"**. Se o código (ou um script/componente que ele chama) usar qualquer item abaixo, ele **não pode ser executado pelo agente no contexto do cliente**. Na dúvida, trate como "grava".

| Chamada | Efeito | Fonte |
|---|---|---|
| `Dados.<ativo>.<versao>.<tema>.cria(...)` | cria registro na base do cliente | `referencia/bfc-scripts/api-fonte-dados.md` (Operação de criação) |
| `....atualiza(...)` | altera registro | idem (Operação de atualização) |
| `....exclui(...)` | exclui registro | idem (Operação de exclusão) |
| Qualquer outra operação de tema que não seja `busca` (por exemplo, operações de cálculo ou processamento próprias do tema) | pode alterar dados; confira a descrição no catálogo **Explorar fontes de dados** | idem ("A disponibilidade de cada operação depende do ativo e tema") |
| `Http.servico(url)...POST(...)`, `.PUT(...)`, `.PATCH(...)` ou `.DELETE(...)` (os métodos vêm em **maiúsculas**; `POST`, `PATCH` e `DELETE` são procurados sem diferenciar caixa, mas `PUT` só em maiúsculas, porque `mapa.put(...)` é o put do mapa do Groovy). O verbo também conta quando abre a linha, porque a cadeia pode quebrar depois do ponto (`Http.servico(url).` numa linha e `DELETE()` na seguinte), ou quando vai como texto a um componente (`verbo: "POST"`) | envia ou altera dados em outro sistema, inclusive no Service Layer da própria Betha (`https://services.<sistema>.betha.cloud/...`). Os exemplos da Custom excluem bens assim: `Http.servico(url).chaveIntegracao(chave).DELETE()` | `referencia/bfc-scripts/api-http.md`; `exemplos/patrimonio/exclusao-de-bens-patrimoniais-em-lote/` |
| `.chaveIntegracao(...)` ou o cabeçalho `Authorization`/`User-Access` | sinal de chamada autenticada ao Service Layer; trate como "grava" até provar que só usa `.GET()` | exemplos de Patrimônio |
| `Soap.servico(...)` | chama serviço externo | `referencia/bfc-scripts/api-soap.md` |
| `Email.novo(...)...enviar()` | envia e-mail | `referencia/bfc-scripts/api-email.md` |
| `Notificacao.nova(...)...enviar()` | envia notificação a usuários | `referencia/bfc-scripts/api-notificacoes.md` |
| `Assinador.assinar(...)` | assina documento | `referencia/bfc-scripts/api-assinatura.md` |
| `Scripts.<identificador>.executar(...)` | executa outro script, que pode gravar. Classifique o script chamado também | `referencia/bfc-scripts/api-script.md` |
| `.executar(...)` em qualquer objeto (`parametros.integracao.executar(parametros)`) | executa uma integração ou um script injetado por componente | `exemplos/contabil/interacao-contabil-cloud-x-esocial-escrituracao-fiscal-efd-reinf` |
| Chamada de componente com "envio"/"envia" no nome (`setEnvioLote`, `enviaLoteServiceLayer`, `cfgCarga.envio`), `update*`, `aplicar`, `criar`, `insercao`, `excluir`, `remover`, `gravar*`, `incluir*`, `cadastrar*` | o componente grava ou envia por dentro; o classificador não lê o componente | `exemplos/contabil/remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos`, `conta-correntes-saldos-*-siconfi-*`, `orquestracao-*`, `plano-de-contas-e-ementarios`, `exemplos/compras/integracao-com-o-pncp` |
| `Variavel.<...CHAVE...>` | chave de integração passada a um componente (Portal do Gestor, Service Layer) | `exemplos/contabil/integracao-portal-do-gestor-2026` |
| Qualquer chamada `.x(conteudo: ...)` | operação de tema que grava, mesmo quando o tema vem de uma função (`Servico(tipo).importar(conteudo: c)`, com o tema devolvido num `switch`) ou de variável que o classificador não reconhece | `exemplos/rh/componente-importacao-concursos` (linha 16), `exemplos/folha/arquivo-sefip-gfip` (linha 385) |
| `.consolidar(...)`, `.finalizar(...)` | `IntegracaoService` da integração contábil antiga da Folha: consolida e finaliza o envio ao Contábil | `exemplos/folha/z-fora-de-mercado-integracao-contabil-escrituracao` |

| `.setMsgError(...)` (componente `bth.contabil.utilitarios.notifica.execucao`) | com `isMsgApp: true`, faz POST em webhooks do Google Chat da Betha com nome e UF da entidade e o protocolo (componente, linhas 46–48). Em 2026-11-30 aparecia no `catch` de 53 exemplos do Contábil | `exemplos/contabil/componente-bth-contabil-utilitarios-notifica-execucao` |

O classificador não reconhece `.gerar(env...)` (componentes `minha_folha_*`, `portal_gestor_*`) nem `.create(..., PARAMS_SERVICE)` (Transparência Fly), que enviam dados por dentro e são nomes genéricos demais para entrar na lista. Se um script usa esses métodos de componente, trate como "grava" (`conhecimento/folha/padroes.md`, "Scripts que gravam").

O classificador não segue `importar`. Antes de executar um script que importa componente, olhe o nome das funções que ele chama: no estudo do Contábil (2026-11-29), vários scripts "só leitura" enviavam dados ao Service Layer ou a webhooks por funções de componente. O código dos componentes mais usados está em `exemplos/contabil/componente-*` e o índice em `conhecimento/contabil/componentes.md`.

Não gravam (podem ser executados): `....busca(...)`, `Dados.dinamico.v2.novo`/`inserirLinha`, `Arquivo.novo`/`Arquivo.ler` (o arquivo fica só no resultado da execução), `Resultado.arquivo(...)`, `Cache.*`, `imprimir`, `suspender`.

`Http.servico(...).GET(...)` só lê, mas manda a requisição para fora. Só é permitido se a URL for da própria Betha e se o pedido exigir.

## Versão de simulação

Para um script "grava dados", o agente escreve `script-simulacao.groovy`: o mesmo código, com cada operação da tabela acima trocada por um `imprimir` do que seria feito, por exemplo:

```groovy
// real:      Dados.patrimonio.v1.bens.exclui(parametros: [idBem: item.id])
imprimir "EXCLUIRIA bem id=${item.id} placa=${item.placa}"
```

A simulação não pode conter **nenhuma** chamada da tabela. Confira com uma busca no texto antes de executar.
