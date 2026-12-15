# Instruções ao técnico: EPROC TJRJ

## Antes de testar
O erro acontecia **depois** do envio ao EPROC. As execuções que falharam podem ter distribuído o processo sem gravar o número na Procuradoria. Confira no EPROC cada execução fiscal que deu esse erro antes de reenviar, para não ajuizar em duplicidade.

## Como aplicar
1. Abra `[AGENTE] Integração com Tribunal de Justiça - EPROC - TJRJ (ajuste)` (https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/126/script/9394188), VISUALIZAR, e copie o código.
2. Cole no script de Resende, preencha `senhaIntegracao` com a senha de produção do EPROC (entre aspas simples) e publique. Sem a senha, o script para antes de enviar. Não copie a senha para a Custom nem para o repositório. O parâmetro continua `idExecucaoFiscal`.
3. Teste com **uma** execução fiscal que comprovadamente não foi distribuída. O teste é um envio real.

## O que esperar
- Sucesso ou recusa: o script grava a movimentação como antes.
- Resposta sem XML ou sem resultado: o script para sem gravar e mostra o que o EPROC respondeu (até 1000 caracteres; a resposta inteira fica no log).

## Endereço do IPTU
A seu pedido, a correção foi desfeita: nas CDAs de IPTU, o CEP, o logradouro e o bairro do imóvel vão com o texto "null", como no script original. O TJRJ já recusou esses campos quando foram vazios e exige CEP com 8 dígitos. Se a petição for aceita, "null" ficará nos dados do processo.

O TJRJ também pediu o código da localidade, que o script não envia. Faltam o nome da tag e o código, no manual do EPROC/TJRJ.

## Como desfazer
Volte o código que estava em Resende (a versão de 2026-12-14; guarde uma cópia antes de colar). O `script-original.groovy` é mais antigo e não serve. Uma petição já enviada só se desfaz no EPROC.
