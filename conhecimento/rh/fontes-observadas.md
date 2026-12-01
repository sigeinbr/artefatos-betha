# Fontes observadas nos exemplos: rh

Gerado por `python ferramentas/catalogo_fontes.py rh` a partir de `exemplos/rh/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.folha.v2.configuracaoEvento

Usado em 1 exemplo(s): econsig-pinheiral

| Campo | Visto em |
|---|---|
| `classificacao` | econsig-pinheiral |
| `codigo` | econsig-pinheiral |
| `descricao` | econsig-pinheiral |
| `id` | econsig-pinheiral |
| `inicioVigencia` | econsig-pinheiral |
| `naturezaRubrica` | econsig-pinheiral |
| `tipo` | econsig-pinheiral |

## Dados.folha.v2.remuneracoes

Usado em 2 exemplo(s): relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai

| Campo | Visto em |
|---|---|
| `competencia` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `valorLiquido` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |

## Dados.pessoal.v1.bancos

Usado em 1 exemplo(s): importacao-de-emprestimo-econsignado

## Dados.pessoal.v1.matriculas

Usado em 1 exemplo(s): importacao-de-emprestimo

| Campo | Visto em |
|---|---|
| `id` | importacao-de-emprestimo |

## Dados.pessoal.v1.pessoaJuridica

Usado em 1 exemplo(s): importacao-de-emprestimo

| Campo | Visto em |
|---|---|
| `cnpj` | importacao-de-emprestimo |
| `id` | importacao-de-emprestimo |

## Dados.pessoal.v1.tipoAfastamento

Usado em 1 exemplo(s): declaracao-de-tempo-de-servico-rj

| Campo | Visto em |
|---|---|
| `id` | declaracao-de-tempo-de-servico-rj |
| `perdeTempoServico` | declaracao-de-tempo-de-servico-rj |

## Dados.pessoal.v2.afastamentos

Usado em 6 exemplo(s): certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-rj, relatorio-de-c-a-t, relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-tempo-de-servico-estagiarios, takada

| Campo | Visto em |
|---|---|
| `abonar` | declaracao-de-tempo-de-servico-rj, relatorio-de-licenca-premio-ferias-premio-rj |
| `decorrente` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-tempo-de-servico-estagiarios |
| `fimAfastamento` | declaracao-de-tempo-de-servico-rj, relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-tempo-de-servico-estagiarios, takada |
| `id` | declaracao-de-tempo-de-servico-rj, relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `inicioAfastamento` | declaracao-de-tempo-de-servico-rj, relatorio-de-c-a-t, relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-tempo-de-servico-estagiarios (+1) |
| `matricula.id` | relatorio-de-tempo-de-servico-estagiarios |
| `observacao` | relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `quantidade` | relatorio-de-tempo-de-servico-estagiarios |
| `quantidadeDias` | relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `retornoTrabalho` | relatorio-de-licenca-premio-ferias-premio-rj |
| `tipoAfastamento.classificacao` | declaracao-de-tempo-de-servico-rj, relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `tipoAfastamento.descricao` | relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `tipoAfastamento.id` | declaracao-de-tempo-de-servico-rj, relatorio-de-tempo-de-servico-estagiarios, takada |
| `unidade` | declaracao-de-tempo-de-servico-rj, relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-tempo-de-servico-estagiarios |

## Dados.pessoal.v2.configuracoesOrganogramas

Usado em 1 exemplo(s): componente-organogramacommons

| Campo | Visto em |
|---|---|
| `id` | componente-organogramacommons |
| `niveis.id` | componente-organogramacommons |
| `niveis.nivel` | componente-organogramacommons |
| `niveis.quantidadeDigitos` | componente-organogramacommons |
| `niveis.separador` | componente-organogramacommons |

## Dados.pessoal.v2.lotacaoFisica

Usado em 1 exemplo(s): relatorio-ppra

| Campo | Visto em |
|---|---|
| `descricao` | relatorio-ppra |
| `id` | relatorio-ppra |
| `numero` | relatorio-ppra |

## Dados.pessoal.v2.manutencaoEstabelecimento

Usado em 1 exemplo(s): relatorio-de-c-a-t

| Campo | Visto em |
|---|---|
| `encargosGeral.cnaePreponderante` | relatorio-de-c-a-t |

## Dados.pessoal.v2.matriculas

Usado em 21 exemplo(s): certidao-de-tempo-de-contribuicao, declaracao-de-recebimento-de-epi-epc, declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, econsig-pinheiral, importacao-de-emprestimo-econsignado, ltcat-laudo-tecnico-das-condicoes-ambientais-do-trabalho, relacao-de-diarias ...

| Campo | Visto em |
|---|---|
| `aposentado.camposAdicionais.padrao.teste` | relatorio-de-c-a-t |
| `aposentado.dataCessacaoAposentadoria` | relatorio-de-c-a-t |
| `aposentado.motivoAposentadoria.descricao` | relatorio-de-c-a-t |
| `aposentado.motivoAposentadoria.id` | relatorio-de-c-a-t |
| `aposentado.tipoAcao` | relatorio-de-c-a-t |
| `atoContrato.numeroOficial` | relatorio-de-funcoes-gratificadas |
| `codigoMatricula.contrato` | certidao-de-tempo-de-contribuicao, econsig-pinheiral, importacao-de-emprestimo-econsignado, relacao-de-diarias (+6) |
| `codigoMatricula.digitoVerificador` | certidao-de-tempo-de-contribuicao |
| `codigoMatricula.numero` | certidao-de-tempo-de-contribuicao, declaracao-de-recebimento-de-epi-epc, declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj (+11) |
| `conselheiroTutelar.dataTerminoContratoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `dataInicioContrato` | certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, econsig-pinheiral (+4) |
| `eSocial` | importacao-de-emprestimo-econsignado |
| `estagiario.cargo.cbo.codigoClassificacao` | relatorio-de-tempo-de-servico-estagiarios |
| `estagiario.cargo.descricao` | relatorio-de-tempo-de-servico-estagiarios |
| `estagiario.dataFinal` | relatorio-de-tempo-de-servico-estagiarios |
| `funcionario.cargo.descricao` | certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, relatorio-de-contratos-temporarios (+4) |
| `funcionario.cargo.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `funcionario.cargo.tipo.classificacao` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.cargo.tipo.descricao` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.cargo.tipo.id` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.cargoComissionado.descricao` | relacao-de-diarias, relatorio-de-licenca-premio-ferias-premio-rj |
| `funcionario.cargoComissionado.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `funcionario.classeReferencia.classe` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.classeReferencia.referencia` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.clausulaAssecuratoriaContratoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.dataAgendamentoRescisao` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.dataTerminoContratoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.hipoteseLegalContratoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.motivoContratoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.naturezaAtividade` | relatorio-de-c-a-t |
| `funcionario.nivelSalarial.descricao` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.prazoDeterminadoContratoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.quantidadeHorasMes` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.recebido.descricaoLotacaoFisicaOrigem` | declaracao-de-tempo-de-servico-rj |
| `funcionario.unidadePagamento` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `funcionario.vinculoEmpregaticio.descricao` | econsig-pinheiral, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai, relatorio-de-funcoes-gratificadas (+1) |
| `funcionario.vinculoEmpregaticio.id` | econsig-pinheiral |
| `funcionario.vinculoEmpregaticio.sefip` | econsig-pinheiral, relatorio-de-licenca-premio-ferias-premio-rj |
| `funcionario.vinculoEmpregaticio.vinculoTemporario` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `grupoFuncional.descricao` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai, relatorio-de-licenca-premio-ferias-premio-rj |
| `grupoFuncional.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `id` | declaracao-de-tempo-de-servico-rj, econsig-pinheiral, importacao-de-emprestimo-econsignado, relacao-de-diarias (+11) |
| `inicioVigencia` | relatorio-de-licenca-premio-ferias-premio-rj |
| `organograma.configuracao.descricao` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.emUso` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.id` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.niveis.descricao` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.niveis.id` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.niveis.nivel` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.niveis.nivelSecretaria` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.niveis.quantidadeDigitos` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.configuracao.niveis.separador` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `organograma.descricao` | certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-documento-rj, econsig-pinheiral, relacao-de-diarias (+5) |
| `organograma.id` | econsig-pinheiral, relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai (+1) |
| `organograma.nivel` | relatorio-de-atestados, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai, relatorio-de-licenca-premio-ferias-premio-rj |
| `organograma.numero` | econsig-pinheiral, relacao-de-diarias, relatorio-de-atestados, relatorio-de-contratos-temporarios (+3) |
| `origem.id` | relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `pessoa.cpf` | certidao-de-tempo-de-contribuicao, econsig-pinheiral, importacao-de-emprestimo-econsignado, relacao-de-diarias (+3) |
| `pessoa.ctps` | relatorio-de-c-a-t |
| `pessoa.dataNascimento` | declaracao-de-tempo-de-servico-rj, econsig-pinheiral, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai |
| `pessoa.endereco.bairro.id` | relatorio-de-c-a-t |
| `pessoa.endereco.bairro.municipio.id` | relatorio-de-c-a-t |
| `pessoa.endereco.bairro.municipio.nome` | relatorio-de-c-a-t |
| `pessoa.endereco.bairro.municipio.uf` | relatorio-de-c-a-t |
| `pessoa.endereco.bairro.nome` | relatorio-de-c-a-t |
| `pessoa.endereco.cep` | relatorio-de-c-a-t |
| `pessoa.endereco.complemento` | relatorio-de-c-a-t |
| `pessoa.endereco.id` | relatorio-de-c-a-t |
| `pessoa.endereco.logradouro.descricao` | relatorio-de-c-a-t |
| `pessoa.endereco.logradouro.id` | relatorio-de-c-a-t |
| `pessoa.endereco.logradouro.tipoLogradouro.descricao` | relatorio-de-c-a-t |
| `pessoa.endereco.logradouro.tipoLogradouro.id` | relatorio-de-c-a-t |
| `pessoa.endereco.numero` | relatorio-de-c-a-t |
| `pessoa.filiacao.id` | relatorio-de-c-a-t |
| `pessoa.filiacao.nome` | declaracao-de-tempo-de-servico-rj, relatorio-de-c-a-t |
| `pessoa.filiacao.tipoFiliacao` | declaracao-de-tempo-de-servico-rj, relatorio-de-c-a-t |
| `pessoa.id` | certidao-de-tempo-de-contribuicao, declaracao-de-recebimento-de-epi-epc, econsig-pinheiral, relacao-de-diarias (+12) |
| `pessoa.nome` | declaracao-de-recebimento-de-epi-epc, declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, econsig-pinheiral (+13) |
| `pessoa.pis` | declaracao-de-tempo-de-servico-rj |
| `pessoa.serieCtps` | relatorio-de-c-a-t |
| `pessoa.sexo` | declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, relatorio-de-c-a-t |
| `pessoa.telefone.numero` | relatorio-de-c-a-t |
| `pessoa.ufEmissaoCtps` | relatorio-de-c-a-t |
| `rendimentoMensal` | econsig-pinheiral, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai, relatorio-de-licenca-premio-ferias-premio-rj |
| `rescisao.data` | certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, econsig-pinheiral (+3) |
| `rescisao.id` | declaracao-de-tempo-de-servico-documento-rj, declaracao-de-tempo-de-servico-rj, relatorio-de-licenca-premio-ferias-premio-rj |
| `situacao` | certidao-de-tempo-de-contribuicao, importacao-de-emprestimo-econsignado, relatorio-de-contratos-temporarios, relatorio-de-contratos-temporarios-itaguai (+1) |
| `tipo` | econsig-pinheiral, importacao-de-emprestimo-econsignado, relatorio-de-licenca-premio-ferias-premio-rj |

## Dados.pessoal.v2.movimentacao

Usado em 1 exemplo(s): declaracao-de-tempo-de-servico-documento-rj

| Campo | Visto em |
|---|---|
| `ato.dataCriacao` | declaracao-de-tempo-de-servico-documento-rj |
| `ato.numeroOficial` | declaracao-de-tempo-de-servico-documento-rj |
| `tipoMovimentacao` | declaracao-de-tempo-de-servico-documento-rj |

## Dados.pessoal.v2.ocorrenciasDisciplinar

Usado em 1 exemplo(s): relacao-de-ocorrencias-disciplinares-dos-funcionarios

| Campo | Visto em |
|---|---|
| `afastamento.matricula.codigoMatricula.contrato` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `afastamento.matricula.codigoMatricula.digitoVerificador` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `afastamento.matricula.codigoMatricula.numero` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `afastamento.matricula.pessoa.nome` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `afastamento.quantidade` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `afastamento.tipoAfastamento.descricao` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `ato.numeroOficial` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `dataOcorrencia` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.contrato` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.id` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.numero` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.pessoa.cpf` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.pessoa.dataNascimento` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.pessoa.id` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.pessoa.nome` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `funcionario.tipo` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `id` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `motivo.descricao` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `motivo.id` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `responsavel.pessoa.cpf` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `responsavel.pessoa.nome` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `tipoOcorrenciaDisciplinar.descricao` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |
| `tipoOcorrenciaDisciplinar.id` | relacao-de-ocorrencias-disciplinares-dos-funcionarios |

## Dados.pessoal.v2.organogramas

Usado em 2 exemplo(s): componente-organogramacommons, relatorio-de-licencas-premio

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | relatorio-de-licencas-premio |
| `configuracao.emUso` | relatorio-de-licencas-premio |
| `configuracao.id` | componente-organogramacommons, relatorio-de-licencas-premio |
| `configuracao.niveis.descricao` | relatorio-de-licencas-premio |
| `configuracao.niveis.id` | relatorio-de-licencas-premio |
| `configuracao.niveis.nivel` | relatorio-de-licencas-premio |
| `configuracao.niveis.nivelSecretaria` | relatorio-de-licencas-premio |
| `configuracao.niveis.quantidadeDigitos` | relatorio-de-licencas-premio |
| `configuracao.niveis.separador` | relatorio-de-licencas-premio |
| `descricao` | componente-organogramacommons, relatorio-de-licencas-premio |
| `id` | relatorio-de-licencas-premio |
| `nivel` | relatorio-de-licencas-premio |
| `numero` | componente-organogramacommons, relatorio-de-licencas-premio |
| `sigla` | relatorio-de-licencas-premio |

## Dados.pessoal.v2.pessoaFisica

Usado em 22 exemplo(s): 04-importacao-de-candidatos, 04-importacao-de-candidatos-sistema, certidao-de-tempo-de-contribuicao, declaracao-de-recebimento-de-epi-epc, declaracao-de-tempo-de-servico-rj, econsig-pinheiral, relacao-de-bolsas-de-estudo, relacao-de-diarias ...

| Campo | Visto em |
|---|---|
| `cpf` | 04-importacao-de-candidatos, 04-importacao-de-candidatos-sistema, certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-rj (+2) |
| `dataEmissaoCarteiraTrabalho` | relatorio-de-c-a-t |
| `dataEmissaoRg` | relatorio-de-c-a-t |
| `dataNascimento` | certidao-de-tempo-de-contribuicao, relacao-de-bolsas-de-estudo, relatorio-de-c-a-t |
| `estadoCivil` | relatorio-de-c-a-t |
| `id` | 04-importacao-de-candidatos, 04-importacao-de-candidatos-sistema, certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-rj (+2) |
| `nome` | certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-rj, relacao-de-bolsas-de-estudo, relatorio-de-aposentadorias-e-pensoes (+1) |
| `nomeSocial` | declaracao-de-recebimento-de-epi-epc, declaracao-de-tempo-de-servico-rj, relacao-de-diarias, relatorio-de-acidentes-de-trabalho (+12) |
| `numeroPisPasep` | certidao-de-tempo-de-contribuicao, relatorio-de-c-a-t |
| `numeroRgIdentidade` | certidao-de-tempo-de-contribuicao, declaracao-de-tempo-de-servico-rj, econsig-pinheiral, relatorio-de-c-a-t (+2) |
| `orgaoEmissorRg` | econsig-pinheiral, relatorio-de-c-a-t |
| `sexo` | certidao-de-tempo-de-contribuicao, relacao-de-bolsas-de-estudo |
| `ufRg` | econsig-pinheiral, relatorio-de-c-a-t |

## Dados.pessoal.v2.tipoAfastamento

Usado em 2 exemplo(s): certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico-estagiarios

| Campo | Visto em |
|---|---|
| `id` | certidao-de-tempo-de-contribuicao |
| `perdeTempoServico` | certidao-de-tempo-de-contribuicao |

## Dados.pessoal.v2.vinculoEmpregaticio

Usado em 1 exemplo(s): relatorio-de-c-a-t

| Campo | Visto em |
|---|---|
| `categoriaTrabalhador.grupoTrabalhador` | relatorio-de-c-a-t |

## Dados.rh.v1.ConfiguracaoProcedimentoMedico

Usado em 1 exemplo(s): relatorio-de-procedimentos-medicos

| Campo | Visto em |
|---|---|
| `codigoTuss` | relatorio-de-procedimentos-medicos |
| `descricao` | relatorio-de-procedimentos-medicos |
| `indicadorBiologico` | relatorio-de-procedimentos-medicos |
| `inicioVigencia` | relatorio-de-procedimentos-medicos |
| `procedimentoDiagnostico.codigo` | relatorio-de-procedimentos-medicos |
| `procedimentoDiagnostico.descricao` | relatorio-de-procedimentos-medicos |
| `procedimentoDiagnostico.id` | relatorio-de-procedimentos-medicos |
| `tipo` | relatorio-de-procedimentos-medicos |
| `valor` | relatorio-de-procedimentos-medicos |

## Dados.rh.v1.acidenteTrabalho

Usado em 2 exemplo(s): relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t

| Campo | Visto em |
|---|---|
| `agenteCausador.descricao` | relatorio-de-acidentes-de-trabalho |
| `agenteCausador.resumo` | relatorio-de-c-a-t |
| `atendimentosMedico.atestado.id` | relatorio-de-acidentes-de-trabalho |
| `atendimentosMedico.dataHora` | relatorio-de-acidentes-de-trabalho |
| `atendimentosMedico.diagnostico.internacao` | relatorio-de-acidentes-de-trabalho |
| `atendimentosMedico.diagnostico.lesao.descricao` | relatorio-de-acidentes-de-trabalho |
| `boletimOcorrencia` | relatorio-de-c-a-t |
| `dataOcorrencia` | relatorio-de-acidentes-de-trabalho |
| `descricaoAcidentado` | relatorio-de-c-a-t |
| `dtOcorrencia` | relatorio-de-c-a-t |
| `endereco.bairro.municipio.estado.uf` | relatorio-de-c-a-t |
| `endereco.bairro.municipio.nome` | relatorio-de-c-a-t |
| `especificacaoLocal` | relatorio-de-c-a-t |
| `horasTrabalhadasAntesAcidente` | relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t |
| `hrOcorrencia` | relatorio-de-c-a-t |
| `id` | relatorio-de-acidentes-de-trabalho |
| `matricula.id` | relatorio-de-acidentes-de-trabalho |
| `ocorrencia` | relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t |
| `situacaoGeradora.descricao` | relatorio-de-acidentes-de-trabalho |
| `testemunhas.endereco.bairro.municipio.estado.uf` | relatorio-de-c-a-t |
| `testemunhas.endereco.bairro.municipio.nome` | relatorio-de-c-a-t |
| `testemunhas.endereco.bairro.nome` | relatorio-de-c-a-t |
| `testemunhas.endereco.cep` | relatorio-de-c-a-t |
| `testemunhas.endereco.logradouro.descricao` | relatorio-de-c-a-t |
| `testemunhas.endereco.logradouro.tipoLogradouro.descricao` | relatorio-de-c-a-t |
| `testemunhas.endereco.numero` | relatorio-de-c-a-t |
| `testemunhas.nome` | relatorio-de-c-a-t |
| `testemunhas.telefone` | relatorio-de-c-a-t |
| `tipoAcidente.codigo` | relatorio-de-acidentes-de-trabalho |
| `tipoAcidente.descricao` | relatorio-de-acidentes-de-trabalho |
| `tipoAcidente.resumo` | relatorio-de-acidentes-de-trabalho |
| `tipoLocalAcidente` | relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t |

## Dados.rh.v1.agendamentos

Usado em 1 exemplo(s): comprovante-de-agendamento-de-consultas-exames

| Campo | Visto em |
|---|---|
| `agenda.cor` | comprovante-de-agendamento-de-consultas-exames |
| `agenda.descricao` | comprovante-de-agendamento-de-consultas-exames |
| `agenda.id` | comprovante-de-agendamento-de-consultas-exames |
| `dataAgendamento` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.cnpj` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.isPadrao` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.estado.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.estado.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.estado.uf` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.pais.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.municipio.pais.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.bairro.zonaRural` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.cep` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.complemento` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.descricao` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.cep` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.descricao` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.estado.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.estado.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.estado.uf` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.pais.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.municipio.pais.nome` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.tipoLogradouro.abreviatura` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.tipoLogradouro.descricao` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.logradouro.tipoLogradouro.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.numero` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.enderecos.principal` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.id` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.nomeFantasia` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.numeroAns` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.razaoSocial` | comprovante-de-agendamento-de-consultas-exames |
| `estabelecimento.tipo` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.configuracaoAgendamentoHorario.ativado` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.configuracaoAgendamentoHorario.diaSemana` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.configuracaoAgendamentoHorario.horaFinalManha` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.configuracaoAgendamentoHorario.horaInicialTarde` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.configuracaoAgendamentoHorario.id` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.horaFinal` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.horaInicial` | comprovante-de-agendamento-de-consultas-exames |
| `horarioDia.id` | comprovante-de-agendamento-de-consultas-exames |
| `id` | comprovante-de-agendamento-de-consultas-exames |
| `observacao` | comprovante-de-agendamento-de-consultas-exames |
| `pessoaFisica.cpf` | comprovante-de-agendamento-de-consultas-exames |
| `pessoaFisica.dataNascimento` | comprovante-de-agendamento-de-consultas-exames |
| `pessoaFisica.id` | comprovante-de-agendamento-de-consultas-exames |
| `pessoaFisica.nome` | comprovante-de-agendamento-de-consultas-exames |
| `pessoaFisica.sexo` | comprovante-de-agendamento-de-consultas-exames |
| `responsavel.cpf` | comprovante-de-agendamento-de-consultas-exames |
| `responsavel.dataNascimento` | comprovante-de-agendamento-de-consultas-exames |
| `responsavel.id` | comprovante-de-agendamento-de-consultas-exames |
| `responsavel.nome` | comprovante-de-agendamento-de-consultas-exames |
| `responsavel.sexo` | comprovante-de-agendamento-de-consultas-exames |

## Dados.rh.v1.atendimentosMedicos

Usado em 1 exemplo(s): relatorio-de-c-a-t

## Dados.rh.v1.atestados

Usado em 3 exemplo(s): relatorio-de-acidentes-de-trabalho, relatorio-de-atestados, relatorio-de-c-a-t

| Campo | Visto em |
|---|---|
| `deferido` | relatorio-de-atestados |
| `duracao` | relatorio-de-atestados |
| `estabelecimento.razaoSocial` | relatorio-de-atestados |
| `fimAtestado` | relatorio-de-acidentes-de-trabalho |
| `id` | relatorio-de-atestados |
| `inicioAtestado` | relatorio-de-acidentes-de-trabalho, relatorio-de-atestados |
| `localAtendimento` | relatorio-de-atestados |
| `matricula.id` | relatorio-de-atestados |
| `numeroAtestado` | relatorio-de-atestados |
| `pessoaTerceiro.nome` | relatorio-de-atestados |
| `profissional.nome` | relatorio-de-atestados |
| `retornoTrabalho` | relatorio-de-acidentes-de-trabalho, relatorio-de-atestados |
| `tipo.descricao` | relatorio-de-atestados |
| `unidade` | relatorio-de-atestados |

## Dados.rh.v1.averbacaoDetalhada

Usado em 1 exemplo(s): declaracao-de-tempo-de-servico-rj

| Campo | Visto em |
|---|---|
| `contagemTempo` | declaracao-de-tempo-de-servico-rj |
| `experienciaAnterior.pessoaJuridica.razaoSocial` | declaracao-de-tempo-de-servico-rj |
| `matricula.pessoa.id` | declaracao-de-tempo-de-servico-rj |
| `periodoFinal` | declaracao-de-tempo-de-servico-rj |
| `periodoInicial` | declaracao-de-tempo-de-servico-rj |
| `tipoAverbacao` | declaracao-de-tempo-de-servico-rj |

## Dados.rh.v1.bolsaEstudos

Usado em 1 exemplo(s): relacao-de-bolsas-de-estudo

| Campo | Visto em |
|---|---|
| `bolsaAcompanhamento.aprovado` | relacao-de-bolsas-de-estudo |
| `bolsaAcompanhamento.observacao` | relacao-de-bolsas-de-estudo |
| `bolsaAcompanhamento.periodoLetivo` | relacao-de-bolsas-de-estudo |
| `bolsaAcompanhamento.serie` | relacao-de-bolsas-de-estudo |
| `dataInicial` | relacao-de-bolsas-de-estudo |
| `duracao` | relacao-de-bolsas-de-estudo |
| `id` | relacao-de-bolsas-de-estudo |
| `instituicaoEnsino.cnpj` | relacao-de-bolsas-de-estudo |
| `instituicaoEnsino.id` | relacao-de-bolsas-de-estudo |
| `instituicaoEnsino.razaoSocial` | relacao-de-bolsas-de-estudo |
| `matricula` | relacao-de-bolsas-de-estudo |
| `periodoBolsa` | relacao-de-bolsas-de-estudo |
| `pessoaFisica.id` | relacao-de-bolsas-de-estudo |

## Dados.rh.v1.cargos

Usado em 1 exemplo(s): relatorio-de-cursos

| Campo | Visto em |
|---|---|
| `cursos.descricao` | relatorio-de-cursos |
| `cursos.id` | relatorio-de-cursos |
| `cursos.tipoCurso` | relatorio-de-cursos |
| `descricao` | relatorio-de-cursos |
| `id` | relatorio-de-cursos |

## Dados.rh.v1.cats

Usado em 2 exemplo(s): relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t

| Campo | Visto em |
|---|---|
| `acidenteTrabalho.id` | relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t |
| `acidenteTrabalho.matricula.id` | relatorio-de-c-a-t |
| `codigo` | relatorio-de-acidentes-de-trabalho |
| `dataEmissao` | relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t |
| `dataObto` | relatorio-de-acidentes-de-trabalho |
| `id` | relatorio-de-c-a-t |
| `iniciativaCat` | relatorio-de-acidentes-de-trabalho |
| `numeroCat` | relatorio-de-acidentes-de-trabalho |
| `obito` | relatorio-de-acidentes-de-trabalho, relatorio-de-c-a-t |
| `tipoCat` | relatorio-de-c-a-t |
| `tipoResponsavelCat` | relatorio-de-c-a-t |

## Dados.rh.v1.configuracaoLicencaPremio

Usado em 2 exemplo(s): relatorio-de-licenca-premio-ferias-premio-rj, takada

| Campo | Visto em |
|---|---|
| `cancelamentos.tipoAfastamento.descricao` | relatorio-de-licenca-premio-ferias-premio-rj |
| `cancelamentos.tipoAfastamento.id` | relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `descricao` | takada |
| `id` | relatorio-de-licenca-premio-ferias-premio-rj, takada |
| `suspensoes.tipoAfastamento.classificacao` | relatorio-de-licenca-premio-ferias-premio-rj |
| `suspensoes.tipoAfastamento.descricao` | relatorio-de-licenca-premio-ferias-premio-rj |
| `suspensoes.tipoAfastamento.id` | relatorio-de-licenca-premio-ferias-premio-rj, takada |

## Dados.rh.v1.configuracaoMargemConsignavel

Usado em 1 exemplo(s): econsig-pinheiral

| Campo | Visto em |
|---|---|
| `buscarEmprestimo` | econsig-pinheiral |
| `descricao` | econsig-pinheiral |
| `eventos.configuracaoEvento.codigo` | econsig-pinheiral |
| `eventos.configuracaoEvento.descricao` | econsig-pinheiral |
| `eventos.configuracaoEvento.id` | econsig-pinheiral |
| `eventos.configuracaoEvento.tipo` | econsig-pinheiral |
| `eventos.id` | econsig-pinheiral |
| `eventos.ordem` | econsig-pinheiral |
| `eventosEmprestimos.configuracaoEvento.codigo` | econsig-pinheiral |
| `eventosEmprestimos.configuracaoEvento.descricao` | econsig-pinheiral |
| `eventosEmprestimos.configuracaoEvento.id` | econsig-pinheiral |
| `eventosEmprestimos.configuracaoEvento.tipo` | econsig-pinheiral |
| `eventosEmprestimos.id` | econsig-pinheiral |
| `eventosEmprestimos.ordem` | econsig-pinheiral |
| `opcaoNegativa` | econsig-pinheiral |
| `percentual` | econsig-pinheiral |

## Dados.rh.v1.configuracaoPlanoSaude

Usado em 2 exemplo(s): componente-importacao-despesas-plano-saude, relatorio-de-planos-de-saude

| Campo | Visto em |
|---|---|
| `abrangenciaPlano` | relatorio-de-planos-de-saude |
| `descricao` | componente-importacao-despesas-plano-saude, relatorio-de-planos-de-saude |
| `empresa.cnpj` | componente-importacao-despesas-plano-saude |
| `empresa.numeroAns` | componente-importacao-despesas-plano-saude, relatorio-de-planos-de-saude |
| `empresa.razaoSocial` | relatorio-de-planos-de-saude |
| `tipoSubsidio` | relatorio-de-planos-de-saude |

## Dados.rh.v1.controleEntregaEpi

Usado em 1 exemplo(s): declaracao-de-recebimento-de-epi-epc

| Campo | Visto em |
|---|---|
| `dataEntrega` | declaracao-de-recebimento-de-epi-epc |
| `equipamentos.solicitacaoEquipamentoProtecao.certificadoAprovacao` | declaracao-de-recebimento-de-epi-epc |
| `matricula.id` | declaracao-de-recebimento-de-epi-epc |
| `observacao` | declaracao-de-recebimento-de-epi-epc |
| `realizouCurso` | declaracao-de-recebimento-de-epi-epc |

## Dados.rh.v1.curso

Usado em 1 exemplo(s): pessoas-curso

| Campo | Visto em |
|---|---|
| `cargaHoraria` | pessoas-curso |
| `id` | pessoas-curso |

## Dados.rh.v1.despesasPlanoSaude

Usado em 1 exemplo(s): relatorio-de-despesas-de-plano-de-saude

| Campo | Visto em |
|---|---|
| `matricula.id` | relatorio-de-despesas-de-plano-de-saude |
| `matricula.pessoa.id` | relatorio-de-despesas-de-plano-de-saude |

## Dados.rh.v1.despesasValeTransporte

Usado em 1 exemplo(s): relacao-de-vales-transportes-rj

| Campo | Visto em |
|---|---|
| `id` | relacao-de-vales-transportes-rj |
| `linhaTrajeto.faixa.descricao` | relacao-de-vales-transportes-rj |
| `linhaTrajeto.id` | relacao-de-vales-transportes-rj |
| `linhaTrajeto.rota.empresa.cnpj` | relacao-de-vales-transportes-rj |
| `linhaTrajeto.rota.empresa.nomeFantasia` | relacao-de-vales-transportes-rj |
| `linhaTrajeto.rota.id` | relacao-de-vales-transportes-rj |
| `linhaTrajeto.rota.linha` | relacao-de-vales-transportes-rj |
| `quantidadeDias` | relacao-de-vales-transportes-rj |
| `quantidadePasses` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.competencia` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.id` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.matricula.id` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.matricula.numero` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.matricula.pessoa.cpf` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.matricula.pessoa.id` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.matricula.pessoa.nome` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.valorTotalEntidade` | relacao-de-vales-transportes-rj |
| `valeTransporteDespesa.valorTotalServidor` | relacao-de-vales-transportes-rj |
| `valorEntidade` | relacao-de-vales-transportes-rj |
| `valorServidor` | relacao-de-vales-transportes-rj |
| `valorUnitario` | relacao-de-vales-transportes-rj |

## Dados.rh.v1.diaria

Usado em 1 exemplo(s): relacao-de-diarias

| Campo | Visto em |
|---|---|
| `dataAutorizacao` | relacao-de-diarias |
| `dataSolicitacao` | relacao-de-diarias |
| `despesas.id` | relacao-de-diarias |
| `despesas.quantidade` | relacao-de-diarias |
| `despesas.tipoDiaria.descricao` | relacao-de-diarias |
| `despesas.tipoDiaria.id` | relacao-de-diarias |
| `despesas.tipoDiaria.inicioVigencia` | relacao-de-diarias |
| `despesas.tipoDiaria.valorUnitario` | relacao-de-diarias |
| `despesas.tipoDiaria.vigencia` | relacao-de-diarias |
| `despesas.valorTotal` | relacao-de-diarias |
| `despesas.valorUnitario` | relacao-de-diarias |
| `destinos.dataPartida` | relacao-de-diarias |
| `destinos.dataRetorno` | relacao-de-diarias |
| `destinos.descricao` | relacao-de-diarias |
| `destinos.distancia.cidadeChegada` | relacao-de-diarias |
| `destinos.distancia.cidadeSaida` | relacao-de-diarias |
| `destinos.distancia.distanciaPercorrida` | relacao-de-diarias |
| `destinos.distancia.id` | relacao-de-diarias |
| `destinos.distancia.latitudeChegada` | relacao-de-diarias |
| `destinos.distancia.latitudeSaida` | relacao-de-diarias |
| `destinos.distancia.longitudeChegada` | relacao-de-diarias |
| `destinos.distancia.longitudeSaida` | relacao-de-diarias |
| `destinos.id` | relacao-de-diarias |
| `destinos.meioTransporte` | relacao-de-diarias |
| `finalidade` | relacao-de-diarias |
| `id` | relacao-de-diarias |
| `matricula.id` | relacao-de-diarias |
| `numeroControle` | relacao-de-diarias |
| `observacao` | relacao-de-diarias |
| `responsavelAprovacao.id` | relacao-de-diarias |
| `responsavelAprovacao.tipo` | relacao-de-diarias |

## Dados.rh.v1.emprestimos

Usado em 2 exemplo(s): importacao-de-emprestimo, relatorio-de-emprestimos

| Campo | Visto em |
|---|---|
| `dataFinal` | relatorio-de-emprestimos |
| `dataInicial` | relatorio-de-emprestimos |
| `dataInicioDesconto` | relatorio-de-emprestimos |
| `econsignado` | relatorio-de-emprestimos |
| `id` | importacao-de-emprestimo, relatorio-de-emprestimos |
| `matricula.codigoMatriculaFormatado` | relatorio-de-emprestimos |
| `matricula.id` | relatorio-de-emprestimos |
| `matricula.tipo` | relatorio-de-emprestimos |
| `numeroContrato` | relatorio-de-emprestimos |
| `numeroParcelas` | relatorio-de-emprestimos |
| `parcelas.dataPagamento` | relatorio-de-emprestimos |
| `parcelas.dataParcela` | relatorio-de-emprestimos |
| `parcelas.id` | relatorio-de-emprestimos |
| `parcelas.numero` | relatorio-de-emprestimos |
| `parcelas.situacao` | relatorio-de-emprestimos |
| `parcelas.valorParcela` | relatorio-de-emprestimos |
| `pessoaJuridica.cnpj` | relatorio-de-emprestimos |
| `pessoaJuridica.id` | importacao-de-emprestimo, relatorio-de-emprestimos |
| `pessoaJuridica.nomeFantasia` | relatorio-de-emprestimos |
| `pessoaJuridica.razaoSocial` | relatorio-de-emprestimos |
| `pessoaJuridica.tipo` | relatorio-de-emprestimos |
| `residuo` | relatorio-de-emprestimos |
| `situacao` | relatorio-de-emprestimos |
| `tipo` | relatorio-de-emprestimos |
| `valorTotal` | relatorio-de-emprestimos |
| `verba.banco.id` | relatorio-de-emprestimos |
| `verba.banco.nome` | relatorio-de-emprestimos |
| `verba.configuracoesEvento.codigo` | relatorio-de-emprestimos |
| `verba.configuracoesEvento.id` | relatorio-de-emprestimos |
| `verba.descricao` | relatorio-de-emprestimos |
| `verba.id` | relatorio-de-emprestimos |

## Dados.rh.v1.experienciaAnterior

Usado em 1 exemplo(s): certidao-de-tempo-de-contribuicao

| Campo | Visto em |
|---|---|
| `experienciaAnteriorPrevidencia.finalPrevidencia` | certidao-de-tempo-de-contribuicao |
| `experienciaAnteriorPrevidencia.inicioPrevidencia` | certidao-de-tempo-de-contribuicao |
| `experienciaAnteriorPrevidencia.tipoPrevidencia` | certidao-de-tempo-de-contribuicao |

## Dados.rh.v1.funcaoGratificada

Usado em 1 exemplo(s): relatorio-de-funcoes-gratificadas

| Campo | Visto em |
|---|---|
| `atoFinal.numeroOficial` | relatorio-de-funcoes-gratificadas |
| `atoFinal.tipo` | relatorio-de-funcoes-gratificadas |
| `atoInicial.numeroOficial` | relatorio-de-funcoes-gratificadas |
| `atoInicial.tipo` | relatorio-de-funcoes-gratificadas |
| `dataFinal` | relatorio-de-funcoes-gratificadas |
| `dataInicial` | relatorio-de-funcoes-gratificadas |
| `funcao.descricao` | relatorio-de-funcoes-gratificadas |
| `funcao.id` | relatorio-de-funcoes-gratificadas |
| `id` | relatorio-de-funcoes-gratificadas |

## Dados.rh.v1.gestaoPeriodoAquisitivo

Usado em 2 exemplo(s): relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio

| Campo | Visto em |
|---|---|
| `cancelados` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `composicoes.dataFim` | relatorio-de-licenca-premio-ferias-premio-rj |
| `composicoes.dataInicio` | relatorio-de-licenca-premio-ferias-premio-rj |
| `composicoes.quantidade` | relatorio-de-licenca-premio-ferias-premio-rj |
| `configuracaoLicencaPremio.descricao` | relatorio-de-licencas-premio |
| `configuracaoLicencaPremio.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `configuracaoLicencaPremio.tipoAfastamento.classificacao` | relatorio-de-licenca-premio-ferias-premio-rj |
| `configuracaoLicencaPremio.tipoAfastamento.descricao` | relatorio-de-licenca-premio-ferias-premio-rj |
| `configuracaoLicencaPremio.tipoAfastamento.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `dataFinal` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `dataInicial` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `direito` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `id` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `matricula.contrato` | relatorio-de-licenca-premio-ferias-premio-rj |
| `matricula.id` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `matricula.numero` | relatorio-de-licenca-premio-ferias-premio-rj |
| `matricula.pessoa.cpf` | relatorio-de-licenca-premio-ferias-premio-rj |
| `matricula.pessoa.dataNascimento` | relatorio-de-licenca-premio-ferias-premio-rj |
| `matricula.pessoa.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `matricula.pessoa.nome` | relatorio-de-licenca-premio-ferias-premio-rj |
| `matricula.tipo` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `movimentacoes.cancelamento.dataCancelamento` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.cancelamento.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.dataFimGozo` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.dataInicioGozo` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.dataMovimento` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.dataPagamento` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.diasAbono` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.diasGozo` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.concessao.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.dataMovimento` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `movimentacoes.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.motivo` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `movimentacoes.quantidade` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `movimentacoes.suspensao.dataFim` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.suspensao.dataInicio` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.suspensao.id` | relatorio-de-licenca-premio-ferias-premio-rj |
| `movimentacoes.tipo` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `saldo` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `situacao` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |
| `suspensos` | relatorio-de-licenca-premio-ferias-premio-rj, relatorio-de-licencas-premio |

## Dados.rh.v1.grupoExposicao

Usado em 1 exemplo(s): ltcat-laudo-tecnico-das-condicoes-ambientais-do-trabalho

## Dados.rh.v1.margemConsignavel

Usado em 2 exemplo(s): econsig-pinheiral, relatorio-de-margem-consignavel

| Campo | Visto em |
|---|---|
| `competenciaMargem` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `configuracaoMargemConsignavel.descricao` | relatorio-de-margem-consignavel |
| `configuracaoMargemConsignavel.id` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `configuracaoMargemConsignavel.percentual` | relatorio-de-margem-consignavel |
| `dataMargem` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `dataValidade` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `eventos.evento.codigo` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `eventos.evento.descricao` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `eventos.evento.id` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `eventos.evento.tipo` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `eventos.id` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `eventos.valor` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `id` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `matricula.codigoMatriculaFormatado` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `matricula.id` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `matricula.tipo` | econsig-pinheiral, relatorio-de-margem-consignavel |
| `valorMargem` | econsig-pinheiral, relatorio-de-margem-consignavel |

## Dados.rh.v1.periodoAquisitivoAdicional

Usado em 1 exemplo(s): relatorio-de-periodos-aquisitivos-de-adicionais

| Campo | Visto em |
|---|---|
| `cancelados` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `composicoes.dataFim` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `composicoes.dataInicio` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `composicoes.id` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `composicoes.origem` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `composicoes.quantidade` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `configuracaoAdicional.classificacaoAdicional` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `configuracaoAdicional.descricao` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `dataFinal` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `dataInicial` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `direito` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `id` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `matricula.id` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `situacao` | relatorio-de-periodos-aquisitivos-de-adicionais |
| `suspensos` | relatorio-de-periodos-aquisitivos-de-adicionais |

## Dados.rh.v1.pessoaFisicaCurso

Usado em 1 exemplo(s): pessoas-curso

| Campo | Visto em |
|---|---|
| `curso.descricao` | pessoas-curso |
| `curso.frequenciaMinima` | pessoas-curso |
| `curso.id` | pessoas-curso |
| `curso.instituicaoEnsino.razaoSocial` | pessoas-curso |
| `dataFinal` | pessoas-curso |
| `dataInicial` | pessoas-curso |
| `pessoaFisica.nome` | pessoas-curso |

## Dados.rh.v1.planejamentoCurso

Usado em 1 exemplo(s): relatorio-de-cursos

| Campo | Visto em |
|---|---|
| `cargaHoraria` | relatorio-de-cursos |
| `cronogramas.conteudo` | relatorio-de-cursos |
| `cronogramas.data` | relatorio-de-cursos |
| `cronogramas.horaFinal` | relatorio-de-cursos |
| `cronogramas.horaInicial` | relatorio-de-cursos |
| `cronogramas.id` | relatorio-de-cursos |
| `cronogramas.instrutor.cpf` | relatorio-de-cursos |
| `cronogramas.instrutor.dataNascimento` | relatorio-de-cursos |
| `cronogramas.instrutor.id` | relatorio-de-cursos |
| `cronogramas.instrutor.nome` | relatorio-de-cursos |
| `cronogramas.instrutor.sexo` | relatorio-de-cursos |
| `curso.cursoInterno` | relatorio-de-cursos |
| `curso.descricao` | relatorio-de-cursos |
| `curso.frequenciaMinima` | relatorio-de-cursos |
| `curso.id` | relatorio-de-cursos |
| `curso.instituicaoEnsino.cnpj` | relatorio-de-cursos |
| `curso.instituicaoEnsino.id` | relatorio-de-cursos |
| `curso.instituicaoEnsino.nomeFantasia` | relatorio-de-cursos |
| `curso.instituicaoEnsino.numeroAns` | relatorio-de-cursos |
| `curso.instituicaoEnsino.razaoSocial` | relatorio-de-cursos |
| `curso.instituicaoEnsino.tipo` | relatorio-de-cursos |
| `dataEncerramento` | relatorio-de-cursos |
| `dataFinal` | relatorio-de-cursos |
| `dataInicial` | relatorio-de-cursos |
| `descricao` | relatorio-de-cursos |
| `gerarCertificado` | relatorio-de-cursos |
| `id` | relatorio-de-cursos |
| `local` | relatorio-de-cursos |
| `observacao` | relatorio-de-cursos |
| `participantes.certificado` | relatorio-de-cursos |
| `participantes.frequencia` | relatorio-de-cursos |
| `participantes.id` | relatorio-de-cursos |
| `participantes.matricula.id` | relatorio-de-cursos |
| `participantes.matricula.tipo` | relatorio-de-cursos |
| `participantes.nota` | relatorio-de-cursos |
| `participantes.observacao` | relatorio-de-cursos |
| `participantes.pessoaFisica.cpf` | relatorio-de-cursos |
| `participantes.pessoaFisica.dataNascimento` | relatorio-de-cursos |
| `participantes.pessoaFisica.id` | relatorio-de-cursos |
| `participantes.pessoaFisica.nome` | relatorio-de-cursos |
| `participantes.pessoaFisica.sexo` | relatorio-de-cursos |
| `quantidadeVagas` | relatorio-de-cursos |
| `responsavel.id` | relatorio-de-cursos |
| `responsavel.tipo` | relatorio-de-cursos |
| `situacao` | relatorio-de-cursos |
| `totalVagasDisponiveis` | relatorio-de-cursos |
| `ultimasVagas` | relatorio-de-cursos |

## Dados.rh.v1.ppp

Usado em 1 exemplo(s): relatorio-ppp

| Campo | Visto em |
|---|---|
| `brPdh` | relatorio-ppp |
| `cats.data` | relatorio-ppp |
| `cats.numeroCat` | relatorio-ppp |
| `cnaePreponderante` | relatorio-ppp |
| `cnpjEntidade` | relatorio-ppp |
| `cpf` | relatorio-ppp |
| `ctps` | relatorio-ppp |
| `dataAdmissao` | relatorio-ppp |
| `dataNascimento` | relatorio-ppp |
| `esocial` | relatorio-ppp |
| `examesMedicos.data` | relatorio-ppp |
| `examesMedicos.exameAvaliacaoClinica` | relatorio-ppp |
| `examesMedicos.natureza` | relatorio-ppp |
| `examesMedicos.resultadoAvaliacaoClinica` | relatorio-ppp |
| `examesMedicos.tipoExameAso` | relatorio-ppp |
| `fatoresRiscos.caEpi` | relatorio-ppp |
| `fatoresRiscos.dataFinal` | relatorio-ppp |
| `fatoresRiscos.dataInicial` | relatorio-ppp |
| `fatoresRiscos.epcEficaz` | relatorio-ppp |
| `fatoresRiscos.epcInviavel` | relatorio-ppp |
| `fatoresRiscos.epiEficaz` | relatorio-ppp |
| `fatoresRiscos.fatorRisco` | relatorio-ppp |
| `fatoresRiscos.intensidade` | relatorio-ppp |
| `fatoresRiscos.observouCondicaoFuncionamento` | relatorio-ppp |
| `fatoresRiscos.observouHigienizacao` | relatorio-ppp |
| `fatoresRiscos.observouPeriodicidade` | relatorio-ppp |
| `fatoresRiscos.observouPrazoValidade` | relatorio-ppp |
| `fatoresRiscos.observouUsoIninterrupto` | relatorio-ppp |
| `fatoresRiscos.realizouCurso` | relatorio-ppp |
| `fatoresRiscos.tecnicaMedicao` | relatorio-ppp |
| `fatoresRiscos.tipoFator` | relatorio-ppp |
| `idFuncionario` | relatorio-ppp |
| `lotacaoAtribuicoes.cargo` | relatorio-ppp |
| `lotacaoAtribuicoes.cbo` | relatorio-ppp |
| `lotacaoAtribuicoes.cnpjEntidade` | relatorio-ppp |
| `lotacaoAtribuicoes.dataFinal` | relatorio-ppp |
| `lotacaoAtribuicoes.dataInicial` | relatorio-ppp |
| `lotacaoAtribuicoes.funcao` | relatorio-ppp |
| `lotacaoAtribuicoes.ocorrenciaSefip` | relatorio-ppp |
| `lotacaoAtribuicoes.setor` | relatorio-ppp |
| `nomeEntidade` | relatorio-ppp |
| `nomeFuncionario` | relatorio-ppp |
| `pis` | relatorio-ppp |
| `profissiografias.dataFinal` | relatorio-ppp |
| `profissiografias.dataInicial` | relatorio-ppp |
| `profissiografias.descricao` | relatorio-ppp |
| `regimeRevezamento` | relatorio-ppp |
| `representanteEmpresa.nit` | relatorio-ppp |
| `representanteEmpresa.nome` | relatorio-ppp |
| `responsaveisMonitoracaoBiologica.dataFinal` | relatorio-ppp |
| `responsaveisMonitoracaoBiologica.dataInicial` | relatorio-ppp |
| `responsaveisMonitoracaoBiologica.nit` | relatorio-ppp |
| `responsaveisMonitoracaoBiologica.nomeProfissional` | relatorio-ppp |
| `responsaveisMonitoracaoBiologica.registroConselho` | relatorio-ppp |
| `sexo` | relatorio-ppp |

## Dados.rh.v1.ppra

Usado em 1 exemplo(s): relatorio-ppra

| Campo | Visto em |
|---|---|
| `apresentacaoEmpresa` | relatorio-ppra |
| `consideracaoFinal` | relatorio-ppra |
| `dataInicial` | relatorio-ppra |
| `dataValidade` | relatorio-ppra |
| `descricao` | relatorio-ppra |
| `introducao` | relatorio-ppra |
| `objetivo` | relatorio-ppra |
| `ppraLotacoesFisicas.id` | relatorio-ppra |

## Dados.rh.v1.processoAposentadoriaPensao

Usado em 1 exemplo(s): relatorio-de-aposentadorias-e-pensoes

| Campo | Visto em |
|---|---|
| `ato.id` | relatorio-de-aposentadorias-e-pensoes |
| `ato.numeroOficial` | relatorio-de-aposentadorias-e-pensoes |
| `id` | relatorio-de-aposentadorias-e-pensoes |
| `instituidor.id` | relatorio-de-aposentadorias-e-pensoes |
| `matriculaSolicitante.id` | relatorio-de-aposentadorias-e-pensoes |
| `motivo.descricao` | relatorio-de-aposentadorias-e-pensoes |
| `motivo.id` | relatorio-de-aposentadorias-e-pensoes |
| `percentualProporcional` | relatorio-de-aposentadorias-e-pensoes |
| `servidorSolicitante.id` | relatorio-de-aposentadorias-e-pensoes |
| `servidorSolicitante.nome` | relatorio-de-aposentadorias-e-pensoes |
| `tipo` | relatorio-de-aposentadorias-e-pensoes |
| `tipoCalculo` | relatorio-de-aposentadorias-e-pensoes |

## Dados.rh.v1.profissional

Usado em 2 exemplo(s): ltcat-laudo-tecnico-das-condicoes-ambientais-do-trabalho, relatorio-ppp

| Campo | Visto em |
|---|---|
| `cpf` | relatorio-ppp |
| `nome` | relatorio-ppp |
| `numeroConselho` | relatorio-ppp |

## Dados.rh.v1.tempoServico

Usado em 2 exemplo(s): certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico

| Campo | Visto em |
|---|---|
| `cargoOcupados` | relatorio-de-tempo-de-servico |
| `cargoOcupados.cargo` | certidao-de-tempo-de-contribuicao |
| `cargoOcupados.cbo` | certidao-de-tempo-de-contribuicao |
| `cargoOcupados.dataFinal` | certidao-de-tempo-de-contribuicao |
| `cargoOcupados.dataInicio` | certidao-de-tempo-de-contribuicao |
| `cargoOcupados.numeroMatricula` | certidao-de-tempo-de-contribuicao |
| `dataFinal` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `dataInicio` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `frequenciaDias` | relatorio-de-tempo-de-servico |
| `frequenciaDias.ano` | certidao-de-tempo-de-contribuicao |
| `frequenciaDias.bruto` | certidao-de-tempo-de-contribuicao |
| `frequenciaDias.faltas` | certidao-de-tempo-de-contribuicao |
| `frequenciaDias.licencas` | certidao-de-tempo-de-contribuicao |
| `frequenciaDias.tempoLiquido` | certidao-de-tempo-de-contribuicao |
| `pessoaFisica.id` | relatorio-de-tempo-de-servico |
| `pessoaFisica.nome` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `totalAnos` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `totalDias` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `totalDiasAverbado` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `totalLiquido` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |
| `totalMeses` | certidao-de-tempo-de-contribuicao, relatorio-de-tempo-de-servico |

## Dados.rh.v1.verbaEmprestimo

Usado em 1 exemplo(s): importacao-de-emprestimo-econsignado

