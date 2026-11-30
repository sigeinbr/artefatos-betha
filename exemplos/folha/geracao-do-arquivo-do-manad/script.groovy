//Criado por André Brunelli em 25/07/2020

env = [
  competenciaInicial 				: parametros.competenciaInicial.valor,
  competenciaFinal 					: parametros.competenciaFinal.valor,
  indicador_centralizacao 			: parametros.indicador_centralizacao.selecionado,
  finalidade_arquivo 				: parametros.finalidade_arquivo.selecionado,
  matricula_contabilista			: parametros.matricula_contabilista.selecionado,  
  matricula_responsavel_geracao 	: parametros.matricula_responsavel_geracao.selecionado,
  data_inicial_servicos_contabil 	: parametros.data_inicial_servicos_contabil.valor,
  data_inicial_servico_informatica 	: parametros.data_inicial_servico_informatica.valor,
  data_final_servicos_contabil 		: parametros.data_final_servicos_contabil.valor,
  data_final_servicos_informatica 	: parametros.data_final_servicos_informatica.valor,
  cei 								: parametros.cei.valor,
  suframa 							: parametros.suframa.valor,
  tipo_previdencia 					: parametros.tipo_previdencia.selecionado,  
  gerar_k200						: parametros.gerar_k200.selecionado.toString().toBoolean()
]

utils = importar("utils_manad")
ManadReg0000BF = importar("manadreg0000bf");
ManadReg0001BF = importar("manadreg0001bf");
ManadReg0050BF = importar("manadreg0050bf");
ManadReg0100BF = importar("manadreg0100bf");
ManadReg0990BF = importar("manadreg0990bf");

ManadRegK001BF = importar("manadregk001bf");
ManadRegK050BF = importar("manadregk050bf");
ManadRegK100BF = importar("manadregk100bf");
ManadRegK150BF = importar("manadregk150bf");
//ManadRegK200BF = importar("manadregk200bf"); // Parte contabil
ManadRegK250BF = importar("manadregk250bf");
ManadRegK300BF = importar("manadregk300bf");
ManadRegK990BF = importar("manadregk990bf");

/*
ManadRegK990BF = importar("manadregl001bf"); // Parte contabil
ManadRegK990BF = importar("manadregl990bf"); // Parte contabil
*/

ManadReg9001BF = importar("manadreg9001bf");
ManadReg9900BF = importar("manadreg9900bf");
ManadReg9990BF = importar("manadreg9990bf");
ManadReg9999BF = importar("manadreg9999bf");


def file;
def result
linhas = [];

file = utils.addLinha('' , null, true )

result = ManadReg0000BF.gerar(file, env)
file = result.file
linhas << [tipo:"0000",quantidade:result.linhas]

result = ManadReg0001BF.gerar(file, env)
file = result.file
linhas << [tipo:"0001",quantidade:result.linhas]

result = ManadReg0050BF.gerar(file, env)
file = result.file
linhas << [tipo:"0050",quantidade:result.linhas]

result = ManadReg0100BF.gerar(file, env)
file = result.file
linhas << [tipo:"0100",quantidade:result.linhas]

linhas << [tipo:"0990",quantidade:1]

file = ManadReg0990BF.gerar(file, env, linhas.findAll { it.tipo == "0000" || it.tipo == "0001" || it.tipo == "0050" || it.tipo == "0100" || it.tipo == "0990"}.quantidade.sum()).file

result = ManadRegK001BF.gerar(file, env)
file = result.file
linhas << [tipo:"K001",quantidade:result.linhas]

result = ManadRegK050BF.gerar(file, env)
file = result.file
linhas << [tipo:"K050",quantidade:result.linhas]

result = ManadRegK100BF.gerar(file, env)
file = result.file
linhas << [tipo:"K100",quantidade:result.linhas]

result = ManadRegK150BF.gerar(file, env)
file = result.file
linhas << [tipo:"K150",quantidade:result.linhas]

/*
result = ManadRegK200BF.gerar(file, env)
file = result.file
linhas << [tipo:"K200",quantidade:result.linhas]
*/

result = ManadRegK250BF.gerar(file, env)
file = result.file
linhas << [tipo:"K250",quantidade:result.linhas]

result = ManadRegK300BF.gerar(file, env)
file = result.file
linhas << [tipo:"K300",quantidade:result.linhas]

linhas << [tipo:"K990",quantidade:1]

file = ManadRegK990BF.gerar(file, env, linhas.findAll { it.tipo == "K300" || it.tipo == "K200" || it.tipo == "K250" || it.tipo == "K150" || it.tipo == "K100" || it.tipo == "K050" || it.tipo == "K001" || it.tipo == "K990"}.quantidade.sum()).file

if(parametros.arquivo.valor){
  arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt', [encoding: 'iso-8859-1', delimitador:'|'])
  texto = []
  quantidade = []
  percorrer(enquanto:{arquivo.contemProximaLinha()}){
    l = arquivo.lerLinha()    
    ldividida = l.split('\\|')            
    tipo = ldividida[0]
    if(tipo.startsWith("9900")){      
      tipoRegistro = ldividida[1].toString()           
      if(!tipoRegistro.startsWith("9") && !tipoRegistro.startsWith("0")){
        linhas << [tipo:tipoRegistro, quantidade:ldividida[2]]
      }
    }
    if(!tipo.startsWith("9") && !tipo.startsWith("0")){
      file = utils.addLinha(l, file)
    }
  } 
}

file = ManadReg9001BF.gerar(file, env).file
linhas << [tipo:"9001",quantidade:1]

linhas << [tipo:"9900",quantidade:linhas.size() + 3]

linhas << [tipo:"9990",quantidade:1]

linhas << [tipo:"9999",quantidade:1]

file = ManadReg9900BF.gerar(file, env, linhas).file

file = ManadReg9990BF.gerar(file, env, linhas.findAll { it.tipo == "9001" || it.tipo == "9900" || it.tipo == "9990" || it.tipo == "9999"}.quantidade.sum()).file

file = ManadReg9999BF.gerar(file, env, linhas.quantidade.collect{it.toInteger()}.sum()).file

Resultado.arquivo(file)