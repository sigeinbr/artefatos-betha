# Padrões que funcionam: Tributos

Cada padrão cita onde foi visto (`exemplos/tributos/<slug>`, com a linha quando ajuda). Estes padrões vêm dos 390 exemplos extraídos em 2026-12-02 (172 relatórios, 180 scripts, 38 componentes; 236 da Betha e 154 próprios da Custom). **Nada aqui foi testado ainda numa demanda do agente.** O que é dedução diz "provável". As fontes, os filtros e os campos estão em `fontes.md`; os componentes, em `componentes.md`.

## Relatórios

### Comece por aqui

1. **Quase tudo sai de `Dados.tributos.v2`**, guardado numa variável (`FONTE_TRIBUTOS = Dados.tributos.v2`) e lido tema a tema: `FONTE_TRIBUTOS.debitos.receitas.busca(...)`. Os temas grandes são `debitos` (lançamentos do ano), `dividas` (dívida ativa), `parcelamentos`, `pagamentos` e os cadastros `contribuintes`, `imoveis`, `economicos` (`fontes.md`, "O modelo de dados").
2. **Valor por receita fica no sub-tema:** `debitos.receitas`, `dividas.receitas`, `parcelamentos.receitas`, `pagamentos.detalhes`. O critério do sub-tema usa o prefixo do pai (`debito.ano`, `divida.id`, `parcelamento.cancelado`).
3. **Valor atualizado (correção, juros, multa) é calculado**, não lido: `acrescimos.<tipo>.calcula(...)` ou o componente `acrescimos` (ver abaixo).
4. **Guias e carnês partem do protocolo de emissão:** `emissaoGuias.busca(parametros: [protocoloEmissao: parametros.protocolo?.valor])`. O parâmetro `protocolo` é preenchido pela tela de emissão do Tributos, não pelo usuário.
5. **Efeito colateral:** 32 relatórios saem `grava` no classificador. Destes, **16 têm efeito real fora do relatório**: 13 registram QR Code PIX no Banco do Brasil e 3 gravam em tabela auxiliar (ver "Relatórios com efeito colateral"). Não execute esses no cliente.

### Esqueleto da fonte

Todos os 172 relatórios usam `Dados.dinamico.v2.novo(esquema)` e terminam em `retornar fonte` (ou `retornar relatorio`). 77 têm listas aninhadas (`Esquema.lista(Esquema.objeto([...]))`), por exemplo as receitas de cada guia. 33 usam `enumerador.esquema` como tipo de um campo enum.

```groovy
enumerador = importar "enumerador";
FONTE_TRIBUTOS = Dados.tributos.v2;
esquema = [
  nroBaixa: Esquema.inteiro,
  situacao: enumerador.esquema,                       // [valor, descricao]
  receitas: Esquema.lista(Esquema.objeto([descricao: Esquema.caracter, valor: Esquema.numero]))
];
fonte = Dados.dinamico.v2.novo(esquema);
se (!parametros.contribuinte?.valor) { suspender "O contribuinte é obrigatório"; }
criterios = ["debito.idContribuinte in ($parametros.contribuinte.valor)"];
se (parametros.ano?.valor) { criterios << "debito.ano = $parametros.ano.valor"; }
FONTE_TRIBUTOS.debitos.receitas.busca(criterio: criterios.join(' and ')).each { r ->
  fonte.inserirLinha([situacao: enumerador.converter(r.debito.situacao), ...]);
}
retornar fonte;
```

Visto em: `tributos-relatorio-de-parcelas-lancadas` (linhas 1–124), `tributos-carne-febraban` (linhas 1–65, 229–293).

- Os exemplos usam as palavras em português do BFC: `se`/`senao`, `percorrer(lista) { ... }` (288 arquivos), `percorrer(enquanto: { cond }) { ... }`, `retornar`, `nulo`, `imprimir`.
- **O critério é montado como lista de textos e juntado com `' and '`** (`criterios.join(' and ')`), cada filtro opcional entra só se o parâmetro veio (`tributos-relatorio-de-parcelas-lancadas`, linhas 53–71; `tributos-extrato-do-contribuinte`, linhas 227–241).
- Validação de obrigatório com `suspender "mensagem"` no começo (141 arquivos). 36 arquivos mandam também `Notificacao.nova(msg).para(usuario.id).enviar()` antes de suspender (`tributos-extrato-do-contribuinte`, linhas 15–19). A notificação é um efeito fora do relatório; num relatório novo, só `suspender`.

### Parâmetros

- Valor simples: `parametros.x?.valor` (1712 usos em 239 arquivos).
- **Lista de ids vem como texto separado por vírgula em `.valor`** e entra direto no `in (...)`: `"id in ($parametros.contribuintes.valor)"` (`tributos-extrato-do-contribuinte`, linha 197), `"debito.idCredito in ($parametros.creditos.valor)"` (`tributos-relatorio-de-parcelas-lancadas`, linha 60). Lista de textos (enum) precisa de aspas em cada item: `parametros.situacao.valor.split(',').collect { "'$it'" }.join(',')` (mesmo exemplo, linha 51).
- Forma alternativa: `parametros.x.selecionados` (52 arquivos) e `parametros.x.selecionado.valor` (60 arquivos). `relatorio-de-arrecadacao-classificada` tira os colchetes do `toString()` da lista (linhas 158 e 178). Prefira `.valor` com `split`, que é o que os relatórios novos da Betha fazem.
- Datas: `Datas.formatar(parametros.dataInicial.valor, "yyyy-MM-dd")` e o critério com aspas (`"dataCreditoString >= '2024-01-01'"`: `relatorio-de-arrecadacao-classificada`, linha 167).
- Parâmetros comuns por tipo de relatório: `protocolo` (31 guias/carnês), `contribuinte(s)`/`idContribuinte`/`contribuinteDe`/`contribuinteAte`, `ano`/`anos`/`exercicio`, `credito(s)`/`idsCreditoTributario`, `situacao`, `tipoReferente` + `codigoReferente`, `dataBase` (data de cálculo dos acréscimos), `nroDocumento` + `ano` (+ `tipo`/`tipoAlvara`) nos documentos, `idGuiaUnificada`, `idSimulacao`, `subLote` + `nroDocumento` nas notificações.
- Faixa "de/até" ou lista: o componente `montarfiltros` monta o pedaço do critério a partir de três parâmetros (`valor`, `De`, `Ate`): `montarfiltros.generico("contribuinte.id", idParam, deParam, ateParam)`, `montarfiltros.data(...)`, `montarfiltros.listaDeOpcoes(...)` e junta com `montarfiltros.juntar([...])` (75 + 35 + 27 + 12 usos em 8 exemplos; `tributos-relatorio-de-requerimento-de-isencoes`, linha 174; `componente-montarfiltros`, linhas 146–186).

### Componentes que os relatórios importam

Os detalhes de cada componente estão em `componentes.md`. Uso visto nos relatórios:

| Componente (`importar "..."`) | Exemplos | Para que os relatórios usam |
|---|---|---|
| `enumerador` | 115 | `enumerador.converter(campoEnum)` → `[valor:, descricao:]`; `enumerador.esquema` no esquema (`componente-enumerador`) |
| `acrescimos` | 15 | `acrescimos.calcular('debitos'|'dividas'|'parcelamentos', listaIds, dataBase)` em lotes de 100 (`tributos-extrato-do-contribuinte`, linhas 387, 496, 638) |
| `endereco_utils` (Custom) | 13 | endereço formatado do imóvel, econômico, contribuinte, alvará, termo (`enderecoUtils.imoveis(registro, id)`: `guia-de-pagamento-iptu-rj`, linha 252) |
| `utils` (Custom) | 10 | `formatarCpfCnpj`, `formatarProcessoJudicial`, `montarInscricaoImobiliaria`, `pegarAcrescimos`, `calculaCustasEHonoraios`. **`pegarNumeroDocumento` grava** na tabela auxiliar 7 (`componente-utils`, linhas 161–193); nenhum exemplo chama essa função |
| `configpixbb_v_2` + `pixbb_v_2` (ou `configpixbb` + `pixbb`) | 10 + 9 | registram o QR Code PIX no Banco do Brasil (POST: `componente-pixbb-v-2`, linhas 27–45) |
| `valores` | 8 | `valores.receita(r, data, todas)` / `valores.receitas(lista, data)`: valor do lançamento só da forma de pagamento principal (`fontes.md`, "Lançamentos") |
| `montarfiltros` | 8 | critério a partir de faixas (acima) |
| `utilitarios_v2` | 6 | campos adicionais do imóvel/obra/econômico como mapa por título; formatação de CPF/CNPJ (`componente-utilitarios-v2`) |
| `valida_data_limite` (Custom) | 4 | nas guias PIX RJ: lê a data limite numa tabela auxiliar e **suspende com notificação** se a guia vencer depois (`componente-valida-data-limite`, linhas 21–74) |
| `formata_cpfcnpj`, `utilitario_cnd` | 3, 2 | CPF/CNPJ formatado; `possuiPendencia(contribuinte, referente, tipo, data)` para certidão |
| `Scripts.utilitarios_contabil_cloud.importar()` | 6 | outra forma de importar (componente do Contábil, fora desta base): `configuracoesCloud(exercicio)` nos relatórios contábeis (`tributos-relatorio-contabil-da-divida-ativa`, linha 1) |

### Padrão: guia / carnê pelo protocolo (31)

`tributos-carne-febraban` é o modelo mais limpo (293 linhas, Betha):

1. `emitir = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [protocoloEmissao: parametros.protocolo?.valor])` (linha 65).
2. Junta os ids de parcelamento das guias em lotes de 10 e busca `parcelamentos.composicoes.agrupadas` para saber os anos parcelados (linhas 70–80).
3. Agrupa por `numeroBaixa` e, para cada guia, lê os dados conforme `enumerador.converter(guia.classificacao).valor`: `DEBITO` → `guia.debito.*`; `DIVIDA_ATIVA` → `guia.divida.*`; senão, parcelamento → `guia.parcela.parcelamento.*` (linhas 125–181).
4. Busca o imóvel ou o ITBI conforme `tipoCadastro` e o endereço de entrega em `enderecoCorrespondencia` (linhas 186–226).
5. Receitas da guia em lista: `guia.receitas.each { r -> [descricao: r.receita.descricao, valor: r.valorTotal] }` (linha 227).
6. Vencimento com hora 12:00 para fugir do horário de verão: `Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00)` (linha 231).
7. Código de barras e linha digitável vêm prontos: `guia.codigoBarras`, `guia.represNumerica`, `guia.nossoNumero` (linhas 234–237).

Variantes: com PIX (`tributos-carne-febraban-pix`, `-pix-2-0`, `guia-*-pix-rj`) acrescentam o QR Code do Banco do Brasil (efeito externo, ver abaixo); `tributos-carne-iptu` (= `guia-de-iptu` = `guia-de-agua`) tem o layout do IPTU; `tributos-guia-unificada` lê `guiaUnificada` + `guiaUnificada.composicao`; parcelamento recalcula juros da parcela com `acrescimos.parcelamentos.calcula(parametros: [parcelamentos: id, dataBase: guia.dataVcto])` (`guia-de-parcelamento-rj`, linha 239).

### Padrão: extrato do contribuinte (débitos + dívidas + parcelamentos)

`tributos-extrato-do-contribuinte` (Betha, 752 linhas):

- Parâmetro `tipo` com `DEBITOS`, `DIVIDAS`, `PARCELAMENTOS` (vazio = os três) (linhas 21–31).
- Três buscas por contribuinte: `debitos.receitas` (ordenação `"debito.ano, debito.dtVencimento, debito.nroParcela asc"`), `dividas.receitas` (`"ano asc"`), `parcelamentos.parcelas` (`"parcelamento.anoParcelamento, nroParcela, dtVencimento asc"`) (linhas 240–303).
- Pagos de cada grupo em `pagamentos.detalhes.valores` (linhas 226, 254, 283).
- Junta os ids de imóvel, econômico, receita diversa e nota avulsa das linhas e busca cada cadastro **uma vez** com `id in (...)` (linhas 321–368).
- Acréscimos por grupo com o componente `acrescimos` e soma por receita: `total`, `correcao`, `juro`, `multa` (linhas 387–410).

Variantes: `tributos-extrato-do-contribuinte-v-2` e `extrato-do-contribuinte-rj` (filtros por número de baixa, ajuizada, protestada); `tributos-extrato-do-contribuinte-com-informacoes-do-ajuizamento-e-protesto` (lê a Procuradoria: `procuradoria.v2.dividas.buscar`, `protestos`); `extrato-do-imovel-rj` (por imóvel, com custas judiciais de índices fixos: ver "Erros e esquisitices").

### Padrão: dívida ativa e saldo

- Saldo atualizado: busca as dívidas pelo critério e calcula os acréscimos. O jeito lento (uma chamada por dívida) aparece em `saldo-da-divida-por-credito-tributario` (linha 50), `contribuintes-com-dividas-em-aberto` (linhas 29–30, **duas** chamadas iguais por dívida) e `dividas-abertas-por-imovel` (linha 41). O jeito em lote é o componente `acrescimos` (lotes de 100, ids juntos por hífen).
- `tributos-resumo-das-dividas` (929 linhas) pagina **em memória**: busca tudo, depois percorre com `subList(offset, offset + limit)` (linhas 580–586, 926). Não há paginação nativa na busca; o que existe é `parametros: [limit: 1]` em `imoveis.movimentacoes` (`tributos-listagem-de-imoveis`, linha 262).
- Dívida parcelada: `parcelamentos.receitas.busca(criterio: "divida.id = X and parcelamento.cancelado = 'NAO'")` (`tributos-relatorio-de-valores-das-dividas`, linha 402).
- Situação na Procuradoria (ajuizada, CDA): `procuradoria.v2.dividas.buscar(criterio: "idUnico = <codigoLong>")` e `execucoesFiscaisDividas.buscar(criterio: "idDivida = X and desativado = 'NAO'")` (`valores-das-dividas-rj`, linhas 556–557).

### Padrão: arrecadação

- Base: `Dados.tributos.v2.pagamentos.detalhes.busca(criterio: "pagamento.id is not null and dataHoraEstorno is null and dataCreditoString >= '...' and dataCreditoString <= '...'", parametros: [incluirEstornados: true])` (`relatorio-de-arrecadacao-classificada`, linhas 152–188). O mesmo relatório soma `valorPagoLancado + valorPagoMultaParcelada + valorPagoJurosParcelado + valorPagoCorrecaoParcelada + valorPagoCorrecao` como principal e `valorPagoJuros + valorPagoMulta` como juros/multa, separando dívida ativa (`pgto.divida.size() > 0`) de exercício (linhas 224–231).
- Filtros comuns: `tipoBaixa in (...)`, `pagamento.idConvenio in (...)`, crédito, receita, ano, bairro, logradouro.
- Conta contábil × receita: registros de uma tabela auxiliar (`campo1int` = ano, `campo2int` = receita) (linhas 55–69).
- Convênio (banco/agência/conta) por `convenios.busca(campos: "id, nroConvenio, contaBancaria, agenciaBancaria.nroAgencia, agenciaBancaria.banco.numero, descricao", criterio: "id in (...)")` (linhas 106–113).

### Padrão: certidão negativa

`tributos-certidao-negativa-de-debitos` (Betha): `certidaoNegativa.busca(parametros: [nroDocumento, ano, tipoCertidao])` (linha 119), depois testa pendências em ordem, cada uma com `primeiro: true`: débito vencido (`situacao = 'ABERTO' and unica = 'NAO' and dtVencimento < data`), dívida vencida (`situacaoDivida = 'ABERTO'`), parcela vencida, débito a vencer, parcela a vencer, dívida suspensa, penhora (linhas 229–274). O resultado escolhe o texto (negativa, positiva com efeito de negativa). O componente `utilitario_cnd.possuiPendencia` faz o mesmo teste por referente (`componente-utilitario-cnd`).

### Padrão: listagens de cadastro

- `tributos-listagem-de-imoveis` busca só `id` com o critério montado (linha 253) e depois os detalhes; `tributos-listagem-de-economicos` (561 linhas) e `listagem-de-economicos-rj` leem campos adicionais e atividades.
- Campos adicionais (BCI): `imovel.camposAdicionais.busca(parametros: [idImovel: id, ano: ano])` e use `campoAdicional.titulo` como chave (`componente-utilitarios-v2`, linhas 4–15).

### Padrão: valores lançados por imóvel, uma coluna por receita (planilha)

Uma linha por imóvel com IPTU e cada taxa em coluna, para exportar em XLSX: `lancamentos` do ano (sem simulado e sem cancelado) → `lancamentos.receitas` em lotes de 500 `lancamento.id` → mapa abreviatura da receita → coluna, com uma coluna "outras receitas" para o resto. Alíquota pelo campo adicional do imóvel no ano. Layout com `isIgnorePagination="true"` e as propriedades `net.sf.jasperreports.export.xls.*`. Veja `licoes/2026-12-02-valor-lancado-por-receita-e-imovel.md` e `licoes/2026-12-02-aliquota-do-iptu-em-campo-adicional-do-imovel.md` (demanda 2026-12-02-pinheiral-iptu-taxas-por-imovel).

### Cabeçalho da entidade

`Dados.suite.licenciamento.v1.entidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "id, endereco, bairro, cnpj, cep, numero, telefone, email, site, municipio(nome, estado(nome))")` (`tributos-listagem-de-imoveis`, linha 65; `tributos-simulacao-de-parcelamento`, linha 33). `pmi-alvara-de-licenca-provisorio` usa `Dados.compras.v1.entidades` (linha 70): não copie.

### Relatórios com efeito colateral (não execute no cliente)

| Grupo | Exemplos | Efeito |
|---|---|---|
| Guias e carnês com PIX do Banco do Brasil (13) | `guia-de-itbi-pix-rj`, `guia-de-pagamento-iptu-pix-rj`, `guia-de-parcelamento-pix-rj`, `guia-receita-diversa-pix-rj`, `guia-unificada-pix-rj`, `tributos-carne-4-laminas-qrcode-rj`, `tributos-carne-febraban-qrcode-rj`, `tributos-carne-iptu-qrcode-rj`, `tributos-carne-febraban-pix`, `tributos-carne-febraban-pix-2-0`, `guia-pix-iptu-banco-do-brasil`, `guia-unificada-com-pix-banco-do-brasil`, `custom-guia-unificada-com-pix-banco-do-brasil` | **registram uma cobrança PIX no banco** (POST na API PIX do Banco do Brasil) para cada guia: por componente (`pixbb_v_2.qrCode(conteudo)`: `guia-de-itbi-pix-rj`, linhas 528–590) ou direto no código (`guia-pix-iptu-banco-do-brasil`, linhas 489, 526). `tributos-carne-febraban-pix` ainda executa `Scripts.configpixbb.executar()` (linha 65). Emitir o relatório no cliente gera cobrança real |
| Arquivo para gráfica (3) | `tributos-grafica`, `tributos-grafica-economicos`, `grafica-economicos-rj` | gravam o sequencial do arquivo numa tabela auxiliar (`tabelaAuxiliar.registros.cria`: `tributos-grafica`, linha 791) e notificam o usuário; geram arquivo com `Resultado.arquivo` (linha 784) |
| Só notificação antes de `suspender` (7) | os 5 extratos do contribuinte, `tributos-simulacao-de-parcelamento`, `rj-simulacao-de-parcelamento` | `Notificacao.nova(...).enviar()` quando falta parâmetro ou registro |
| Só `acrescimos.*.calcula` (9) | `analise-de-lancamentos-do-ano`, `contribuintes-com-dividas-em-aberto`, `dividas-abertas-por-imovel`, `notificacao-de-cobranca-amigavel`, `resumo-de-valores-em-aberto`, `saldo-da-divida-por-credito-tributario` (+`-relatorio`), `tributos-relatorio-contabil-da-divida-ativa`, `guia-de-parcelamento-rj` | provável só cálculo (ver "Divergências do classificador") |

Também chamam serviço externo, só com `GET`: `espelho-de-memoria-de-calculo-do-imovel` e `tributos-espelho-cadastral-de-imoveis-opcoes-de-bci-v-2` consultam o geoprocessamento com URL e token em `Variavel.ESPELHO_GEO_URL`/`ESPELHO_GEO_TOKEN` (linhas 44–53). O classificador marca `so_leitura`.

### Relatórios repetidos (código idêntico)

Mesmo hash do `.groovy`: `relatorio-de-arrecadacao-classificada` = `tributos-relatorio-de-arrecadacao-classificada` = `-versao-9`; `tributos-carne-febraban` = `guia-de-iss-autonomo` = `guia-de-itbi` = `guia-de-receitas-diversas`; `tributos-carne-iptu` = `guia-de-iptu` = `guia-de-agua`; `tributos-valores-arrecadados` = `valores-arrecadados`; `tributos-comparativo-iptu` = `comparativo-iptu`; `tributos-historico-dos-imoveis` = `historico-de-alteracao-no-imovel`; `tributos-notificacao-de-divida` = `notificacao-de-divida-ativa`; `tributos-relacao-de-acordos-por-parcelas-vencidas` = `relacao-de-acordos-por-parcelas-vencidas-rj`; `tributos-relatorio-de-parcelas-lancadas` = `relatorio-de-parcelas-lancadas`; `tributos-relatorio-de-valores-das-dividas` = `relatorio-de-valores-das-dividas-sem-nome-do-contribuinte-rj`; `tributos-simulacao-de-parcelamento` = `rj-simulacao-de-parcelamento`; `tributos-alvara-de-licenca-localizacao-e-funcionamento` = `alvara-de-licenca-localizacao-e-funcionamento`; `tributos-resumo-de-valores-arrecadados` = `-relatorio`; `tributos-grafica-economicos` = `grafica-economicos-rj`; `tributos-certidao-de-desmembramento` = `-remembramento`; `controle-de-lancamentos-por-credito-e-periodo-rj` = `-pm-resende`; `relatorio-de-isencao` = `-rj`; `resumo-das-dividas` = `-pmr`; `saldo-da-divida-por-credito-tributario` = `-relatorio`; `custom-guia-unificada-com-pix-banco-do-brasil` = `guia-unificada-com-pix-banco-do-brasil`. A cópia Custom costuma diferir só no `.jrxml` (provável).

### Erros e esquisitices nos relatórios (não copie)

- **Ids de um cliente no código:** índices de custas (`indexador.id = 365xx`) em `extrato-do-imovel-rj` (linhas 39–50) e `componente-utils` (linhas 62–74); tabela auxiliar `999999`, ano `2021` e id de receita fixo em `relatorio-de-arrecadacao-classificada` (linhas 60–63, 197–199). Em outra entidade, o filtro não acha nada sem dar erro.
- **Data sem aspas** no meio de critérios com aspas: `tributos-certidao-negativa-de-debitos`, linha 240.
- **Mesma chamada duas vezes:** `contribuintes-com-dividas-em-aberto`, linhas 29–30, calcula os acréscimos da mesma dívida duas vezes para ler `total` e `valorRemissao`.
- **`imprimir` em excesso:** 2299 `imprimir` em 318 arquivos, muitos com a linha inteira do relatório (`tributos-relatorio-de-parcelas-lancadas`, linhas 67, 80–81, 89, 120). Imprimir dados do contribuinte deixa nome e CPF no log da execução; num relatório novo, imprima só contagens.
- `guia-de-pagamento-iptu-rj` (linha 256) busca o econômico com `"id = $idImovel"`.
- `componente-utilitarios-v2` e dois relatórios deixam `Dados.tributosRelease.v2` comentado ao lado do `// PROD` (linhas 1–2): troca manual entre produção e teste.
- Busca de um registro por linha (N+1): `contribuintes.busca(criterio: "id = ${d.idContribuinte}", primeiro: true)` dentro do laço (`debitos-nao-inscritos`, linha 32). Junte os ids e busque com `in (...)` em lotes (`collate(100)` aparece em 24 laços), como faz o extrato da Betha.

## Scripts

### Os 180 scripts por finalidade

`G` = o classificador (`python ferramentas/classificar.py`) diz `grava`; `L` = `so_leitura`. Total: 131 `grava`, 49 `so_leitura` (antes das correções da seção "Divergências").

| Grupo | Qtde | Exemplos | G/L |
|---|---|---|---|
| Integração com o Cidadão Web (Betha) | 31 | `tributos-00-cw-agendamento` (orquestra os outros com `Scripts.tributos_NN_cw_*.executar()`), `tributos-01-cw-configuracoes` … `tributos-86-cw-contadores`, `-carga-inicial` de débitos/dívidas/parcelamentos, `tributos-envio-manual-de-debito-ao-cw`, `tributos-envio-manual-de-divida-ao-cw` | 31/0 |
| Integração contábil (Betha + 2 Custom) | 20 | `tributos-integracao-contabil-lancamentos-de-debitos`, `-arrecadacao-estorno`, `-lancamento-da-divida-ativa`, `-cancelamentos-de-debitos-lancados`, `-consulta-da-situacao-do-lote`, os 4 de 5–6 linhas (`-isentos`, `-com-incentivos`, `-com-imunidades`, `-com-remissao`), versões desktop, `tributos-rubricas-integracao-desktop`, `tributos-conta-contabil-integracao-desktop`, `tributos-ajusta-divergencia-*` (2), SAPO (2), `deletar-integracao-contabil`, `remover-integracao-contabil-custom` | 19/1 |
| Exportação para geoprocessamento (Betha) | 15 | `tributos-exporta-imoveis-geoprocessamento`, `-bairros-`, `-logradouros-`, `-secoes-`, `-testadas-`, `-planta-de-valores-`, `-pessoas-`, `-proprietarios-`… ; `tributos-indicacao-de-transferencia-de-imoveis-para-geoprocessamento` | 1/14 |
| Baixa de arquivo bancário e validação de layout | 13 | `tributos-dam-febraban`, `dam-febraban`, `dam-febraban-rj`, `baixa-cnab-240`, `tributos-baixa-cbr643`; validadores `tributos-valida-febraban`, `valida-febraban-rj`, `valida-febraban-pm-mendes`, `valida-cnab240`, `tributos-valida-cbr643`; Nexxera: `tributos-baixa-automatica-nexxera`, `-recuperar-arquivos`, `tributos-cria-configuracao-nexxera` | 7/6 |
| PIX e cobrança registrada (bancos) | 10 | `tributos-cria-configuracao-do-pix-banco-do-brasil` (+`-2-0`), `cria-configuracao-bb-pix-v2`, `cria-configuracao-do-pix-banco-itau-unibanco`, `cria-configuracao-do-pix-banco-santander`, `registro-guias-fly-bb-pix-v2`, `baixa-automatica-boletos-bb-pix-v2`, `cancelamento-automatico-de-guias-bb-pix-v2`, `tributos-cobranca-registrada`, `tributos-cobranca-registrada-baixa-boleto-caixa-federal` | 9/1 |
| Simples Nacional | 9 | `tributos-pgdas-simples-nacional`, `tributos-periodos-do-simples-nacional`, `tributos-eventos-do-simples-nacional`, `tributos-inscobra-dividas-do-simples-nacional`, `tributos-baixa-do-simples-nacional`, `tributos-cria-configuracao-de-receitas-para-o-simples-nacional-inscobra-e-baixa`, `tributos-verifica-cnpj-irregulares-comunicado-cgsn-se-no-5-2026-topar`, `tributos-verifica-pendencia-ou-regularidade-empresas-em-inicio-de-atividade-simples-nacional`, `tributos-exportar-contribuintes-nota-nacional` | 8/1 |
| Transparência e Portal do Gestor | 6 | `tributos-integracao-com-transparencia-cloud` (+`-v2`, `-incentivos-fiscais`), `tributos-integracao-com-transparencia-fly-maiores-arrecadacoes`, `tributos-envio-portal-do-gestor`, `tributos-interacao-de-situacao-fly` | 6/0 |
| SisObra (obras para a Receita Federal) | 6 | `tributos-execucao-sisobra`, `tributos-execucao-sisobra-2-0`, `tributos-exportacao-sisobra`, `tributos-consulta-de-documentos-sisobra`, `tributos-sisobra-obras-envolvidas-na-competencia`, `tributos-callback-assinatura-sisobra` (código vazio) | 2/4 |
| REGIN / REDESIM (abertura de empresas) | 5 | `tributos-regin-arquivo-xml`, `tributos-empreendedor-digital-redesim`, `tributos-confirma-resposta-empreendedor-digital-redesim`, `tributos-cria-campos-adicionais-redesim-empreendedor-digital`, `tributos-cria-tabela-de-configuracao-e-anexos-redesim-empreendedor-digital` | 5/0 |
| Atualização de pagamentos de outros sistemas | 3 | `tributos-atualizar-pagamento-protocolo`, `tributos-atualizar-pagamentos-e-nota`, `tributos-atualizar-pagamentos-livro-eletronico` | 3/0 |
| e-Sfinge e informações do carnê (tabelas auxiliares) | 5 | `e-sfinge-2020-tributos-cria-tabela-auxiliar`, `-cria-tabela-ug`, `-criacao-de-tabelas-e-importacao-de-sequenciais`, `tributos-informacoes-para-o-carne`, `-economicos` | 5/0 |
| Ajustes pela API (Service Layer), quase todos Custom | 31 | `custom-altera-contribuinte-do-debito`, `custom-altera-situacao-do-debito-por-parcela`, `custom-altera-situacao-da-parcela-do-parcelamento`, `custom-altera-o-valor-inscrito-da-divida-tributos-procuradoria`, `custom-altera-situacao-da-execucao-de-encerrado-para-tramitacao-procuradoria`, `alteracao-de-valor-inscrito-de-dividas-pmresende-rj`, `atualizacao-da-moeda-de-dividas-custom`, `reabre-parcelamento`, `elimina-residuos-indevidos-de-parcelamento`, `bug-das-parcelas-na-baixa-abertura`, `altera-guia`, `desvinculo-de-debito-ao-imovel`, `altera-situacao-do-imovel-para-remembrado`, `altera-cnae-do-economico-ticket-39396-pmpaulo-de-frontim-rj`, `alteracao-contribuintes-livro-eletronico`, `alimentar-varias-opcoes-num-campo-adicional`, `corrigi-porte-empresa-desk-cloud`, `saneamento-contribuintes`, `saneamento-economico`, `saneamento-imovel`, `sincroniza-cep-logradouro`, `unificacao-rj`, `relacionamento-de-cnae-x-atividade-pm-itatiaia`, `inserir-dividas-da-peticao-na-execucao`, `luis`, `atualiza-bci`, `felipe-carga-na-tabela-auxiliar-16-iptu-2027`, `tributos-alteracao-da-data-de-lancamento-de-debito`, `tributos-insere-valor-de-iptu-do-ano-anterior-em-campo-adicional`, `inclusao-retirada-de-divida-no-spc`, `pjerj-envio-de-dados-de-cobranca-compartilhada-via-web-service-versao-2-0` | 31/0 |
| Consultas e extrações (planilhas, auditoria TCE) | 26 | `listagem-de-contribuintes-planilhada`, `listagem-de-imoveis-planilhada`, `listagem-de-economicos-planilhada`, `listagem-de-dividas-planilhada`, `listagem-de-logradouros-planilhada`, `listagem-de-planta-de-valores-planilhada`, `auditoria-tce-*` (5), `custom-consulta-*` (2), `custom-retorna-informacoes-sobre-movimentacao-da-divida`, `debitos-em-aberto`, `excel-de-dividas-com-mais-de-uma-cda-ativa`, `exportacao-de-movimento-de-remissao`, `felipe-relatorio-de-alteracoes-cadastrais-ajuizados`, `id-economico`, `imoveis-s-lancamento-de-iptu`, `importacao-nfse-nacional`, `ticket-67211-migracao-isencao-imunidade`, `tre-rj-exporta-permissionarios-taxista`, `pcsp-saldo-da-divida-em-uma-data-especifica-v-2`, `envio-de-correspondencias`, `tributos-cbm-integracao-de-boletos-pagos` | 5/21 |

### Padrão: integração com o Cidadão Web

```groovy
config   = Dados.cidadaoweb.v1.configIntegracoes.busca(primeiro: true)   // disponivel, autorizacao
controle = Dados.cidadaoweb.v1.controleIntegracoes                        // última integração por serviço
// lê os alterados desde dhUltimaIntegracao nos temas *Cw, em lotes de MAX
resposta = Http.servico(urlServico).cabecalho('Authorization', 'Basic ' + config.autorizacao).POST(lote, Http.JSON)
se (resposta.json().success) controle.atualiza(conteudo: [id: controleId, servico: idServico, dhUltimaIntegracao: ...])
```

Visto em: `tributos-14-cw-imoveis` (linhas 1–60). Cada script tem um `idServico` (o número do nome) e uma URL `.../arrecadacao-services/rest/integracoes/<recurso>/salvar`. Os de débitos e guias avisam erro num webhook de chat (`tributos-21-cw-debitos`, linha 44; `tributos-32-cw-guias-emissoes`, linha 145), com a chave na URL: não copie a URL.

### Padrão: baixa de arquivo bancário (FEBRABAN, CNAB 240, CBR643)

1. Parâmetros: `arquivo` (tipo arquivo) e `baixaAutomaticaId` (caracter, preenchido pela tela de baixa automática do Tributos). Alguns têm um parâmetro de modelo esquecido, `NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO1` (`tributos-dam-febraban`, ficha).
2. Valida o arquivo chamando o script de validação: `Scripts.valida.febraban.executar([arquivo: parametros.arquivo.valor])` (`tributos-dam-febraban`, linha 18). O validador só lê e `suspender` se o layout estiver errado (tipo de registro, 150 colunas, total de linhas e de valor: `tributos-valida-febraban`).
3. Lê linha a linha com `Arquivo.ler(..., 'txt')` + `percorrer(enquanto: { arquivo.contemProximaLinha() })`, corta posições com `subTexto` e monta `[nroLinha, nroBaixa, dataPagamento, dataCredito, valorPago, ...]`.
4. **Grava** cada pagamento: `Dados.arrecadacao.v1.baixaAutomaticaPagamentos.cria(parametros: [baixaAutomaticaId: objectId], conteudo: dadosBaixa)` (`tributos-dam-febraban`, linha 147).

Nexxera: o cabeçalho da baixa é criado no script (`Dados.tributosServices.v1.baixasAutomaticas.cria(conteudo: [..., protocoloExecucao: Execucao.atual.protocolo])`: `tributos-baixa-automatica-nexxera`, linha 46) depois de baixar o arquivo da API da Nexxera pelo componente `executa_nexxera`, que lê a chave da API numa tabela auxiliar ("Configurações Nexxera") e faz `GET`/`POST`/`PUT` na API (`componente-executa-nexxera`, linhas 5–50).

### Padrão: PIX e cobrança registrada no banco

- Configuração: o script `cria-configuracao-*` cria uma tabela auxiliar com os campos das credenciais do banco (`tabelasAuxiliares.cria(conteudo: ...)`: `tributos-cria-configuracao-do-pix-banco-do-brasil`, linha 44) para o cliente preencher na tela.
- Uso: o componente `configpixbb_v_2` lê as credenciais; `pixbb_v_2` pede o token OAuth e faz `POST` do QR Code (`componente-pixbb-v-2`, linhas 1–45). É chamado de dentro dos relatórios de guia (acima).
- Boleto registrado (BB "PIX V2", Custom): `registro-guias-fly-bb-pix-v2` registra os boletos (`POST` na API de cobrança, linha 359); `baixa-automatica-boletos-bb-pix-v2` consulta os pagos (`GET`, linha 192) e grava a baixa (`baixasAutomaticas.cria`, linha 266; `baixaAutomaticaPagamentos.cria`, linha 309); `cancelamento-automatico-de-guias-bb-pix-v2` cancela no banco.
- `tributos-cobranca-registrada` passa as guias ao componente `cobranca_filtros` (`cobranca.registrar(guias, convenio, entidade, usuario.id)`, linha 148), que não está na base. Provável: registra no banco. Trate como "grava".

### Padrão: integração contábil

- O script recebe `integracaoContabilId` (preenchido pela tela de integração), lê o lote em `integracoesContabeis` / `integracoesContabeisReceitas` e grava em `Dados.arrecadacao.v1.integrarDados.cria(parametros: [idIntegracao: id], conteudo: [idIntegracaoOrigem, data, valor, motivo])` (`componente-cancela-lancamento`, linhas 1–30).
- Os quatro scripts de 5–6 linhas só chamam esse componente com um motivo fixo (`tributos-integracao-contabil-lancamento-de-debitos-isentos`: `cancelamento.enviar(id, 'Lançamentos totalmente Isentos')`).
- Arrecadação/estorno: `integracaocontabil.utils.enviarParaContabilidade(...)` faz `POST` na API do Contábil com `Authorization` + `User-Access` e grava `integracoescontabeis.dadosintegrados` e `historico` (`componente-integracaocontabil-utils`, linhas 7–30, 85–92).
- Desktop: `integracaocontabil.desktop.utils` lê a configuração em tabela auxiliar ("Configuração contábil desktop") e formata ids com zeros (`completarComZero`).

### Padrão: REGIN, REDESIM e Simples Nacional

- REGIN: lê o XML do arquivo (detecta UTF-8 ou ISO-8859-1 na primeira linha), monta o registro com os componentes `ruc_*_v4` (um por bloco do XML) e grava em `Dados.empresas.v1.gerenciador.cria(conteudo: post)` (`tributos-regin-arquivo-xml`, linhas 4–6, 249). Se a tabela "Tabela de anexos - Regin" não existe, cria pelo componente `anexos_regin_v4` (linhas 14–17).
- REDESIM (Empreendedor Digital): credenciais em tabela auxiliar; o componente `executa_servico` executa `Scripts.configuracao_redesim_ed` se faltar a tabela e faz `POST` na API (`componente-executa-servico`, linhas 1–20, 60).
- Simples Nacional: lê o arquivo da Receita e grava em `Dados.tributos.v2.simplesnacional.pgdas|periodos|eventos|inscobra.cria(conteudo: ...)` (`tributos-pgdas-simples-nacional`, linha 194; `tributos-inscobra-dividas-do-simples-nacional`, linhas 250–303). A competência é achada por `competencias.busca(criterio: "anoMes = 'yyyyMM'")` (linha 82).

### Padrão: SisObra

`tributos-execucao-sisobra` lê `obras.sisobras.busca(parametros: [dtInicial, dtFinal], criterio: "codigo in (...)")` (linhas 27–33), exige competência encerrada e passa a componentes que montam o XML (`montaxmlalvara`, `montaxmlhabitese`, `montaxmlalteracao`, `montaxmldsm`; versão 2.0 com sufixo `2`). Esses componentes **assinam o XML** (`assinar_xml` → `Assinador.assinar`: `componente-assinar-xml`, linha 30) e **enviam e-mail e notificação** (`componente-montaxmlalvara`, linhas 465–474).

### Padrão: ajuste pelo Service Layer (scripts Custom)

```groovy
lote = [[ idIntegracao: "PATCH ${id}",
          parcelamentosParcelas: [ idGerado: [id: id], situacao: novaSituacao ] ]]
resposta = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/<recurso>")
              .cabecalho('Authorization', 'Bearer ' + parametros.token?.valor)
              .PATCH(lote, Http.JSON)
```

**Pedidos de Service Layer do técnico gabriel.maia vão para um script só por sistema**: `[AGENTE] Mordomo de API do Maia` (Tributos: script 9393997). A cada pedido novo, publique o rascunho que houver nele e grave a nova versão do código ali mesmo. Não execute: o técnico valida. PATCH/PUT levam só o `idGerado` e o campo pedido. Padrão de envio do técnico: token em `Variavel.token`, um objeto só (`conteudo = [idIntegracao: "$id", <recurso>: [idGerado: [id: id], <campo>: valor]]`), `Http.servico(url).chaveIntegracao(Variavel.token).PATCH(JSON.escrever(conteudo), Http.JSON)` (ou `.PUT`), `imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"` e `se(!(requisicao.codigo() in 200..205)){ imprimir "ERRO => ..." }`. Documentação dos recursos: `conhecimento/tributos/licoes/2026-12-14-service-layer-manutencoes-calculos.md`.

Visto em: `custom-altera-situacao-da-parcela-do-parcelamento` (linhas 1–40). Variações: autenticação por `.chaveIntegracao(Variavel.token)` (16 usos), `Variavel.CHAVE_INTEGRACAO`, ou token digitado no parâmetro `token`/`tokenTributos`/`auth`; `POST` para inserir; recurso da Procuradoria (`.../service-layer-procuradoria/api/...`); `componente-postsl`/`componente-pathsl` (`registrar`) enviam e consultam o lote até `PROCESSADO` com `esperar 5.segundo`. Todos **gravam** e quase todos foram feitos para um ticket de um cliente (ids e filtros fixos).

### Padrão: extração em planilha (só leitura)

Os `listagem-*-planilhada` (Custom) escrevem uma tabela HTML num arquivo texto e entregam com extensão `.xls`: `rec = Arquivo.novo('imovel.html', 'txt')`, `rec.escrever('<table>')`… e `Resultado.arquivo(rec, 'listagem_imoveis.xls', 'imoveis')` (`listagem-de-imoveis-planilhada`, linhas 134–248). Os de geoprocessamento geram CSV, TXT ou JSON e compactam: `Resultado.nome("Imoveis - ...zip")` (`tributos-exporta-imoveis-geoprocessamento`, linhas 22–27, 99–100). Lembre: o resultado de execução no cliente não vai para o repositório.

### Scripts que gravam ou chamam serviço externo (não executar no cliente)

Regra prática no Tributos: **grava** todo script que chama `.cria`/`.atualiza`/`.preenche`/`.processa`/`.movtoSpc`/`.enviarDadoEspecifico` em `Dados.*`, `Http ... POST/PUT/PATCH/DELETE`, `Soap.servico`, `Notificacao`, `Email`, `Assinador`, `Scripts.<x>.executar` ou um componente de integração.

| Efeito | Scripts (exemplos) |
|---|---|
| Grava no Tributos por operação de tema | baixas (`baixaAutomaticaPagamentos.cria`, `baixasAutomaticas.cria`), integração contábil (`integrarDados.cria`, `integracoescontabeis.historico.cria`), Simples Nacional (`simplesnacional.*.cria`), tabelas auxiliares (`e-sfinge-*`, `cria-configuracao-*`, `tributos-informacoes-para-o-carne*`, `felipe-carga-na-tabela-auxiliar-16-iptu-2027`), campos adicionais (`imovel.campoAdicional.preenche`: `atualiza-bci`, linhas 20–22; `tributos-insere-valor-de-iptu-do-ano-anterior-em-campo-adicional`, linha 11), `cobrancaCompartilhada.preenche` (`pjerj-...`, linha 256), SPC (`tributosServices.v1.divida.movtoSpc`: `inclusao-retirada-de-divida-no-spc`, linha 62), CBM (`tributosServices.v1.cbm.processa`) |
| Grava pela API (Service Layer) | os 31 de ajuste (tabela acima), `tributos-alteracao-da-data-de-lancamento-de-debito`, `tributos-envio-portal-do-gestor` (`PATCH`) |
| Envia a outro sistema Betha | Cidadão Web (31), Transparência (`POST`), Portal do Gestor, Contábil (`con-api-rest`), e-Nota / Livro Eletrônico / Protocolo (`tributos-atualizar-pagamento*`, `tributos-interacao-de-situacao-fly`: `PUT`/`POST`) |
| Envia a terceiros | bancos (BB PIX e cobrança, Caixa: `tributos-cobranca-registrada-baixa-boleto-caixa-federal`, linha 137), Nexxera, REDESIM, Corpo de Bombeiros (`tributos-cbm-integracao-de-boletos-pagos`), Tribunal de Justiça por SOAP (`pjerj-...`, linha 186), mensagens por API de terceiros (`envio-de-correspondencias`, linha 105) |
| Executa outro script | `tributos-00-cw-agendamento`, baixas (`Scripts.valida.*.executar`), `tributos-cria-campos-adicionais-redesim-empreendedor-digital`, `tributos-86-cw-contadores` (`Scripts.tributos_13_cw_contribuintes.variaveis`) |

Só leitura, conferidos no código: os 14 `tributos-exporta-*-geoprocessamento`, os 6 `listagem-*-planilhada` menos `listagem-de-dividas-planilhada` (este chama `acrescimos.dividas.calcula`, provável só cálculo), os validadores de layout (`tributos-valida-*`, `valida-*`), `auditoria-tce-*`, `custom-consulta-*`, `debitos-em-aberto`, `excel-de-dividas-com-mais-de-uma-cda-ativa`, `exportacao-de-movimento-de-remissao`, `felipe-relatorio-de-alteracoes-cadastrais-ajuizados`, `id-economico`, `imoveis-s-lancamento-de-iptu`, `importacao-nfse-nacional` (só converte o arquivo em CSV, apesar do nome), `ticket-67211-migracao-isencao-imunidade`, `tre-rj-exporta-permissionarios-taxista`, `pcsp-saldo-da-divida-em-uma-data-especifica-v-2`, `tributos-exportacao-sisobra`, `tributos-consulta-de-documentos-sisobra`, `tributos-sisobra-obras-envolvidas-na-competencia`, `tributos-exportar-contribuintes-nota-nacional`.

### Divergências do classificador

O classificador não segue `importar`. No Tributos isso esconde efeitos em quatro scripts e em 13 relatórios:

- **`tributos-baixa-automatica-nexxera-recuperar-arquivos` sai `so_leitura` e chama serviço externo com `PUT`**: `executaServico.retornaRegistro('recuperaArquivo', ...)` (linha 8) → `Http.servico(...).PUT(...)` na API da Nexxera (`componente-executa-nexxera`, linhas 41–46). Além disso, lê `parametros?.nomeArquivo`, que a ficha não declara.
- **`tributos-integracao-arrecadacao-contabil-desktop` sai `so_leitura` e grava**: `cloudUtils.salvarDadosIntegrados(...)` (linha 238) → `integracoescontabeis.dadosintegrados.cria(...)` (`componente-integracaocontabil-utils`, linha 24).
- **`tributos-cobranca-registrada` sai `so_leitura`**, mas chama `cobranca.registrar(...)` (linha 148) do componente `cobranca_filtros`, que não está na base. Provável: registra boletos no banco.
- **13 relatórios de guia com PIX** saem `grava` só pela `Notificacao` (ou por `Scripts.configpixbb.executar`); o `POST` no banco está no componente `pixbb_v_2`/`pixbb`. O resultado ("grava") está certo, o motivo não.
- **`acrescimos.*.calcula` sai `grava`** (operação de tema que não é `busca`, sem `campos:`) em 9 relatórios e 1 script. Provável: só cálculo, sem gravação. Com `campos:` o mesmo método sai `so_leitura` (`auditoria-tce-cancelamento-de-creditos-2020-2023`, linha 27). Até uma demanda confirmar, siga a regra: na dúvida, "grava".
- `tributos-callback-assinatura-sisobra` tem código vazio (0 linhas) e sai `so_leitura`.

### Erros e esquisitices nos scripts (não copie)

- **`busca(criterios: ...)` (plural)** em `baixa-automatica-boletos-bb-pix-v2` (linhas 34, 75), `registro-guias-fly-bb-pix-v2` (linhas 14, 55) e `cancelamento-automatico-de-guias-bb-pix-v2` (linhas 98, 139). O nome certo é `criterio:`; provável que o filtro seja ignorado e a busca traga todos os registros da tabela.
- **Chave de integração escrita no código** em `luis` (linhas 8 e 16, `.chaveIntegracao('...')`) e token Bearer literal em `altera-cnae-do-economico-ticket-39396-pmpaulo-de-frontim-rj` e `altera-situacao-do-imovel-para-remembrado` (os valores foram trocados por `<REDIGIDO>` na extração); credenciais de banco e de API guardadas em tabela auxiliar. Nunca copie esses valores para a base nem para um artefato novo; use `Variavel.<NOME>`.
- **Condição sempre verdadeira e `&` no lugar de `&&`**: `vlrminimo != 0 || vlrminimo != ' '` e `vlParcela >= min & vlParcela <= max` (`custom-altera-situacao-da-parcela-do-parcelamento`, linhas 10–12).
- Scripts de ticket com ids fixos e sem parâmetros (`altera-guia`, `desvinculo-de-debito-ao-imovel`, `luis`, `bug-das-parcelas-na-baixa-abertura`): servem só ao caso original.
- Parâmetro de modelo esquecido: `NOME_DO_PARAMETRO_DO_TIPO_ARQUIVO1` nas fichas de `tributos-dam-febraban`, `dam-febraban`, `dam-febraban-rj`, `baixa-cnab-240`, `tributos-baixa-cbr643`.
- O mesmo layout (FEBRABAN) aparece em três validadores com regras diferentes (`tributos-valida-febraban`, `valida-febraban-rj`, `valida-febraban-pm-mendes`) e é chamado por identificadores diferentes (`Scripts.valida.febraban`, `.febraban.dev`, `.febraban.dev.atu`).
- `tributos-execucao-sisobra` calcula o último dia do mês com `competenciaAtual != 2 ? 31 : 28` (compara a data com 2): todo mês vira 31 dias.

### Incertezas (para quem revisar)

- Se `situacao` e `situacaoDivida` em `dividas` são campos diferentes ou sinônimos (`fontes.md`, "Dívida ativa").
- Se `acrescimos.*.calcula` grava alguma coisa (memória de cálculo, log).
- O que fazem os componentes que não estão na base: `cobranca_filtros`, `configpixbb_v_2`, `anexos_regin_v4`, `leiaute_simples_nacional`, `envio_service_layer`, `integracaocontabil.entidades`, `utilitarios_contabil_cloud`.
