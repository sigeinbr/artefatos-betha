# Operações que gravam dados ou têm efeito fora do script

Use esta lista para classificar um script como **"grava dados"**. Se o código (ou um script/componente que ele chama) usar qualquer item abaixo, ele **não pode ser executado pelo agente no contexto do cliente**. Na dúvida, trate como "grava".

| Chamada | Efeito | Fonte |
|---|---|---|
| `Dados.<ativo>.<versao>.<tema>.cria(...)` | cria registro na base do cliente | `referencia/bfc-scripts/api-fonte-dados.md` (Operação de criação) |
| `....atualiza(...)` | altera registro | idem (Operação de atualização) |
| `....exclui(...)` | exclui registro | idem (Operação de exclusão) |
| Qualquer outra operação de tema que não seja `busca` (por exemplo, operações de cálculo ou processamento próprias do tema) | pode alterar dados; confira a descrição no catálogo **Explorar fontes de dados** | idem ("A disponibilidade de cada operação depende do ativo e tema") |
| `Http.servico(url)` com `.post`, `.put`, `.patch` ou `.delete` | envia dados a outro sistema (inclusive Service Layer/APIs da Betha) | `referencia/bfc-scripts/api-http.md` |
| `Soap.servico(...)` | chama serviço externo | `referencia/bfc-scripts/api-soap.md` |
| `Email.novo(...)...enviar()` | envia e-mail | `referencia/bfc-scripts/api-email.md` |
| `Notificacao.nova(...)...enviar()` | envia notificação a usuários | `referencia/bfc-scripts/api-notificacoes.md` |
| `Assinador.assinar(...)` | assina documento | `referencia/bfc-scripts/api-assinatura.md` |
| `Scripts.<identificador>.executar(...)` | executa outro script, que pode gravar. Classifique o script chamado também | `referencia/bfc-scripts/api-script.md` |

Não gravam (podem ser executados): `....busca(...)`, `Dados.dinamico.v2.novo`/`inserirLinha`, `Arquivo.novo`/`Arquivo.ler` (o arquivo fica só no resultado da execução), `Resultado.arquivo(...)`, `Cache.*`, `imprimir`, `suspender`.

`Http.servico(...).get(...)` só lê, mas manda a requisição para fora. Só é permitido se a URL for da própria Betha e se o pedido exigir.

## Versão de simulação

Para um script "grava dados", o agente escreve `script-simulacao.groovy`: o mesmo código, com cada operação da tabela acima trocada por um `imprimir` do que seria feito, por exemplo:

```groovy
// real:      Dados.patrimonio.v1.bens.exclui(parametros: [idBem: item.id])
imprimir "EXCLUIRIA bem id=${item.id} placa=${item.placa}"
```

A simulação não pode conter **nenhuma** chamada da tabela. Confira com uma busca no texto antes de executar.
