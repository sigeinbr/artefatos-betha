# Instruções ao técnico: EPROC TJRJ

## Antes de testar
O erro acontecia **depois** do envio ao EPROC. As execuções que falharam podem ter distribuído o processo sem gravar o número na Procuradoria. Confira no EPROC cada execução fiscal que deu esse erro antes de reenviar, para não ajuizar em duplicidade.

## Como aplicar
1. Abra `[AGENTE] Integração com Tribunal de Justiça - EPROC - TJRJ (ajuste)` (https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/126/script/9394188), VISUALIZAR, e copie o código.
2. Cole no script de Resende e publique. O parâmetro continua `idExecucaoFiscal`.
3. Teste com **uma** execução fiscal que comprovadamente não foi distribuída. O teste é um envio real.

## O que esperar
- Sucesso ou recusa: o script grava a movimentação como antes.
- Resposta sem XML ou sem resultado: o script para sem gravar e mostra o que o EPROC respondeu (até 1000 caracteres; a resposta inteira fica no log).

## Endereço do IPTU
Nas CDAs de IPTU, o CEP, o logradouro e o bairro do imóvel agora vão preenchidos (antes iam como "null"). Imóvel sem bairro no cadastro vai com o bairro vazio: se o TJRJ recusar, complete o cadastro.

## Como desfazer
Volte o código anterior (`script-original.groovy`). Uma petição já enviada só se desfaz no EPROC.
