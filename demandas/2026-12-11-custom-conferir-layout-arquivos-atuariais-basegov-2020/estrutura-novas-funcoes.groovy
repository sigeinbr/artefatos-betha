// ===== Leiaute gov.br leiaute03112020: ordem e quantidade de colunas dos CSV modelo 1 a 7 =====

// Dicionario: IN_* usam 1 = Sim / 2 = Nao
getSimNao = { valor ->
  resposta = 2
  se("$valor" in ["1","SIM","S","true"]){
    resposta = 1
  }
  retornar resposta
}

// Dicionario: tempos de contribuicao em dias, apenas numeros inteiros
getInteiro = { numero ->
  texto = "" + (numero?:0)
  texto = texto.expressao(~/\..*$/).substituirPor("")
  retornar texto
}

getServidores = { param ->
  arquivo = Arquivo.novo("servidores.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;NU_CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;CO_TIPO_POPULACAO;CO_TIPO_CARGO;CO_CRITERIO_ELEGIBILIDADE;ID_SERVIDOR_MATRICULA;ID_SERVIDOR_CPF;ID_SERVIDOR_PIS_PASEP;CO_SEXO_SERVIDOR;CO_EST_CIVIL_SERVIDOR;DT_NASC_SERVIDOR;CO_SITUACAO_FUNCIONAL;CO_TIPO_VINCULO;DT_ING_SERV_PUB;DT_ING_ENTE;DT_ING_CARREIRA;NO_CARREIRA;DT_ING_CARGO;NO_CARGO;VL_BASE_CALCULO;VL_REMUNERACAO;VL_CONTRIBUICAO;NU_TEMPO_RGPS;NU_TEMPO_RPPS_MUN;NU_TEMPO_RPPS_EST;NU_TEMPO_RPPS_FED;NU_DEPENDENTES;IN_ABONO_PERMANENCIA;DT_INICIO_ABONO;IN_PREV_COMP;VL_TETO_ESPECIFICO;DT_PROV_APOSENT")
  arquivo.novaLinha()
  mapaServidores = dadosBaseGov.getServidores(param)
  mapaServidores.each{ k,v ->
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.codigo_ibge)
    arquivo.escrever(getAlfa(v.nome_ente))
    arquivo.escrever(v.uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.co_poder)
    arquivo.escrever(v.tipo_poder)
    arquivo.escrever(v.populacao_coberta)
    arquivo.escrever(v.tipo_cargo)
    arquivo.escrever(v.criterio_elegibilidade)
    arquivo.escrever(v.id_servidor_matricula)
    arquivo.escrever(v.id_servidor_cpf)
    arquivo.escrever(v.id_servidor_pasep)
    arquivo.escrever(v.co_sexo_servidor)
    arquivo.escrever(v.co_estcivil_servidor)
    arquivo.escrever(getDataFormatada(v.dt_nasc_servidor))
    arquivo.escrever(v.co_situacao_funcional)
    arquivo.escrever(v.co_tipo_vinculo)
    arquivo.escrever(getDataFormatada(v.dt_ing_spub))
    arquivo.escrever(getDataFormatada(v.dt_ing_ente))
    arquivo.escrever(getDataFormatada(v.dt_ing_carreira))
    arquivo.escrever(getAlfa(v.no_carreira))
    arquivo.escrever(getDataFormatada(v.dt_ing_cargo))
    arquivo.escrever(getAlfa(v.no_cargo))
    arquivo.escrever(getValorDecimal(v.vl_base_calculo?:0))
    arquivo.escrever(getValorDecimal(v.vl_remuneracao?:0))
    arquivo.escrever(getValorDecimal(v.vl_contribuicao?:0))
    arquivo.escrever(getInteiro(v.nu_tempo_rgps))
    arquivo.escrever(getInteiro(v.nu_tempo_rpps))
    arquivo.escrever(getInteiro(v.nu_tempo_rpps_estadual))
    arquivo.escrever(getInteiro(v.nu_tempo_rpps_federal))
    arquivo.escrever(v.nu_dependentes)
    arquivo.escrever(getSimNao(v.in_abono_permanencia))
    arquivo.escrever(getDataFormatada(v.dt_inicio_abono))
    arquivo.escrever(getSimNao(v.in_prev_comp))
    arquivo.escrever(getValorDecimal(v.teto_remuneratorio?:0))
    arquivo.escrever(getDataFormatada(v.dt_aposentadoria))
    arquivo.novaLinha()
  }
  se(mapaServidores.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA SERVIDORES SEM DADOS PARA GERAR."
  }
}

getAposentados = { param ->
  arquivo = Arquivo.novo("aposentados.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;CO_TIPO_POPULACAO;CO_TIPO_CARGO;CO_TIPO_APOSENTADORIA;ID_APOSENTADO_MATRICULA;ID_APOSENTADO_CPF;ID_APOSENT_PIS_PASEP;CO_SEXO_APOSENTADO;CO_EST_CIVIL_APOSENTADO;DT_NASC_APOSENTADO;DT_ING_SERV_PUB;DATA DE INGRESSO NO ENTE;DT_INICIO_APOSENTADORIA;VL_APOSENTADORIA;VL_CONTRIBUICAO;VL_COMPENS_PREVID;IN_PARID_SERV;CO_CONDICAO_APOSENTADO;NU_DEPENDENTES;NU_TEMPO_RPPS_MUN;NU_TEMPO_RPPS_EST;NU_TEMPO_RPPS_FED;IN_PREV_COMP;VL_TETO_ESPECIFICO")
  arquivo.novaLinha()
  mapaAposentados = dadosBaseGov.getAposentados(param)
  mapaAposentados.each{ k,v ->
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.g_codigo_ibge)
    arquivo.escrever(getAlfa(v.g_nome_ente))
    arquivo.escrever(v.g_uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.g_tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.g_co_poder)
    arquivo.escrever(v.g_tipo_poder)
    arquivo.escrever(("" + v.co_comp_massa == "2" ? 9 : 4))
    arquivo.escrever(v.co_tipo_cargo)
    arquivo.escrever(v.co_tipo_beneficio)
    arquivo.escrever(v.id_aposentado_matricula)
    arquivo.escrever(v.id_aposentado_cpf)
    arquivo.escrever(v.id_aposentado_pasep)
    arquivo.escrever(v.co_sexo_aposentado)
    arquivo.escrever(v.co_estcivil_aposentado)
    arquivo.escrever(getDataFormatada(v.dt_nasc_aposentado))
    arquivo.escrever(getDataFormatada(v.dt_ing_spub))
    arquivo.escrever(getDataFormatada(v.g_dt_ing_ente))
    arquivo.escrever(getDataFormatada(v.dt_inicio_aposentadoria))
    arquivo.escrever(getValorDecimal(v.vl_beneficio?:0))
    arquivo.escrever(getValorDecimal(v.vl_contribuicao_mensal?:0))
    arquivo.escrever(getValorDecimal(v.vl_compens_previd?:0))
    arquivo.escrever(getSimNao(v.in_paridade))
    arquivo.escrever(v.co_condicao_aposentado)
    arquivo.escrever((v.g_nu_dependentes?:""))
    arquivo.escrever(getInteiro(v.g_tempo_mun))
    arquivo.escrever(getInteiro(v.g_tempo_est))
    arquivo.escrever(getInteiro(v.g_tempo_fed))
    arquivo.escrever(getSimNao(v.in_prev_comp))
    arquivo.escrever(getValorDecimal(v.g_teto?:0))
    arquivo.novaLinha()
  }
  se(mapaAposentados.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA APOSENTADOS SEM DADOS PARA GERAR."
  }
}

getPensionistas = { param ->
  arquivo = Arquivo.novo("pensionistas.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;CO_TIPO_INSTITUIDOR;ID_INSTITUIDOR_MATRICULA;ID_INSTITUIDOR_CPF;ID_INSTITUIDOR_PIS_PASEP;CO_SEXO_INSTITUIDOR;DT_NASC_INSTITUIDOR;DT_OBITO_INSTITUIDOR;ID_PENSIONISTA_MATRICULA;ID_PENSIONISTA_CPF;CO_SEXO_PENSIONISTA;DT_NASC_PENSIONISTA;CO_TIPO_RELACAO;DT_INICIO_PENSAO;VL_BENEF_PENSAO;VL_TOT_PENSAO;VL_PCT_QUOTA;VL_CONTRIBUICAO;VL_COMPENS_PREVID;IN_PARID_SERV;CO_CONDICAO;CO_DURACAO;NU_TEMPO_DURACAO;IN_PREV_COMP;VL_TETO_ESPECIFICO")
  arquivo.novaLinha()
  mapaPensionistas = dadosBaseGov.getPensionistas(param)
  mapaPensionistas.each{ k,v ->
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.g_codigo_ibge)
    arquivo.escrever(getAlfa(v.g_nome_ente))
    arquivo.escrever(v.g_uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.g_tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.g_co_poder)
    arquivo.escrever(v.g_tipo_poder)
    arquivo.escrever(v.g_tipo_instituidor)
    arquivo.escrever(v.id_instituidor_matricula)
    arquivo.escrever(v.id_instituidor_cpf)
    arquivo.escrever(v.id_instituidor_pasep)
    arquivo.escrever(v.co_sexo_instituidor)
    arquivo.escrever(getDataFormatada(v.dt_nasc_instituidor))
    arquivo.escrever(getDataFormatada(v.dt_falecimento_instituidor))
    arquivo.escrever(v.id_pensionista_matricula)
    arquivo.escrever(v.id_pensionista_cpf)
    arquivo.escrever(v.co_sexo_pensionista)
    arquivo.escrever(getDataFormatada(v.dt_nasc_pensionista))
    arquivo.escrever(v.g_tipo_relacao)
    arquivo.escrever(getDataFormatada(v.dt_inicio_beneficio))
    arquivo.escrever(getValorDecimal(v.vl_beneficio_mensal?:0))
    arquivo.escrever(getValorDecimal(v.vl_pensao_total?:0))
    arquivo.escrever(getValorDecimal(v.vl_percentual_cota?:0))
    arquivo.escrever(getValorDecimal(v.vl_contrib_mensal?:0))
    arquivo.escrever(getValorDecimal(v.g_vl_compens?:0))
    arquivo.escrever(getSimNao(v.in_paridade))
    arquivo.escrever(v.co_condicao_pensionista)
    arquivo.escrever(v.co_tipo_duracao)
    arquivo.escrever((v.nu_tempo_duracao?:""))
    arquivo.escrever(getSimNao(v.in_prev_comp))
    arquivo.escrever(getValorDecimal(v.g_teto?:0))
    arquivo.novaLinha()
  }
  se(mapaPensionistas.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA PENSIONISTAS SEM DADOS PARA GERAR."
  }
}

getDependentes = { param ->
  arquivo = Arquivo.novo("dependentes.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;ID_SEGURADO_MATRICULA;ID_SEGURADO_CPF;ID_SEGURADO_PIS_PASEP;CO_SEXO_SEGURADO;ID_DEPENDENTE;ID_DEPENDENTE_CPF;DT_NASC_DEPENDENTE;CO_SEXO_DEPENDENTE;CO_CONDICAO_DEPENDENTE;CO_TIPO_DEPENDECIA")
  arquivo.novaLinha()
  mapaDependentes = dadosBaseGov.getDependentes(param)
  mapaDependentes.each{ k,v ->
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.codigo_ibge)
    arquivo.escrever(getAlfa(v.nome_ente))
    arquivo.escrever(v.uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.co_poder)
    arquivo.escrever(v.tipo_poder)
    arquivo.escrever(v.id_segurado_matricula)
    arquivo.escrever(v.id_segurado_cpf)
    arquivo.escrever(v.id_segurado_pis_pasep)
    arquivo.escrever(v.co_sexo_segurado)
    arquivo.escrever(v.id_dependente)
    arquivo.escrever(v.id_dependente_cpf)
    arquivo.escrever(getDataFormatada(v.dt_nasc_dependente))
    arquivo.escrever(v.co_sexo_dependente)
    arquivo.escrever(v.co_condicao_dependente)
    arquivo.escrever(v.co_tipo_dependencia)
    arquivo.novaLinha()
  }
  se(mapaDependentes.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA DEPENDENTES SEM DADOS PARA GERAR."
  }
}

getServidoresBaixas = { param ->
  arquivo = Arquivo.novo("servidores_baixas.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;NU_CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;CO_TIPO_POPULACAO;CO_TIPO_CARGO;CO_CRITERIO_ELEGIBILIDADE;ID_SERVIDOR_MATRICULA;ID_SERVIDOR_CPF;ID_SERVIDOR_PIS_PASEP;CO_SEXO_SERVIDOR;CO_EST_CIVIL_SERVIDOR;DT_NASC_SERVIDOR;CO_SITUACAO;DT_SITUACAO;CO_TIPO_VINCULO;DT_ING_SERV_PUB;DT_ING_ENTE;DT_ING_CARREIRA;NO_CARREIRA;DT_ING_CARGO;NO_CARGO;VL_BASE_CALCULO;VL_REMUNERACAO;VL_CONTRIBUICAO;NU_TEMPO_RGPS;NU_TEMPO_RPPS_MUN;NU_TEMPO_RPPS_EST;NU_TEMPO_RPPS_FED;NU_DEPENDENTES;IN_ABONO_PERMANENCIA;DT_INICIO_ABONO;IN_PREV_COMP;VL_TETO_ESPECIFICO")
  arquivo.novaLinha()
  mapaServidoresBaixas = dadosBaseGov.getServidoresBaixas(param)
  mapaServidoresBaixas.each{ k,v ->
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.codigo_ibge)
    arquivo.escrever(getAlfa(v.nome_ente))
    arquivo.escrever(v.uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.co_poder)
    arquivo.escrever(v.tipo_poder)
    arquivo.escrever(v.populacao_coberta)
    arquivo.escrever(v.tipo_cargo)
    arquivo.escrever(v.criterio_elegibilidade)
    arquivo.escrever((v.id_servidor_matricula?:v.id_servidor))
    arquivo.escrever(v.id_servidor_cpf)
    arquivo.escrever(v.id_servidor_pasep)
    arquivo.escrever(v.co_sexo_servidor)
    arquivo.escrever(v.co_estcivil_servidor)
    arquivo.escrever(getDataFormatada(v.dt_nasc_servidor))
    arquivo.escrever(v.co_situacao_servidor)
    arquivo.escrever(getDataFormatada(v.dt_situacao_servidor))
    arquivo.escrever(v.co_tipo_vinculo)
    arquivo.escrever(getDataFormatada(v.dt_ing_spub))
    arquivo.escrever(getDataFormatada(v.dt_ing_ente))
    arquivo.escrever(getDataFormatada(v.dt_ing_carreira))
    arquivo.escrever(getAlfa(v.no_carreira))
    arquivo.escrever(getDataFormatada(v.dt_ing_cargo))
    arquivo.escrever(getAlfa(v.no_cargo))
    arquivo.escrever(getValorDecimal(v.vl_base_calculo?:0))
    arquivo.escrever(getValorDecimal(v.vl_remuneracao?:0))
    arquivo.escrever(getValorDecimal(v.vl_contribuicao?:0))
    arquivo.escrever(getInteiro(v.nu_tempo_rgps))
    arquivo.escrever(getInteiro(v.nu_tempo_rpps))
    arquivo.escrever(getInteiro(v.nu_tempo_rpps_estadual))
    arquivo.escrever(getInteiro(v.nu_tempo_rpps_federal))
    arquivo.escrever(v.nu_dependentes)
    arquivo.escrever(getSimNao(v.in_abono_permanencia))
    arquivo.escrever(getDataFormatada(v.dt_inicio_abono))
    arquivo.escrever(getSimNao(v.in_prev_comp))
    arquivo.escrever(getValorDecimal(v.teto_remuneratorio?:0))
    arquivo.novaLinha()
  }
  se(mapaServidoresBaixas.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA SERVIDORES BAIXAS SEM DADOS PARA GERAR."
  }
}

getAposentadosBaixas = { param ->
  arquivo = Arquivo.novo("aposentados_baixas.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;CO_TIPO_POPULACAO;CO_TIPO_CARGO;CO_TIPO_APOSENTADORIA;ID_APOSENTADO_MATRICULA;ID_APOSENTADO_CPF;ID_APOSENT_PIS_PASEP;CO_SEXO_APOSENTADO;CO_EST_CIVIL_APOSENTADO;DT_NASC_APOSENTADO;CO_SITUACAO;DT_SITUACAO;DT_ING_SERV_PUB;DT_ING_ENTE;DT_INICIO_APOSENTADORIA;VL_APOSENTADORIA;VL_CONTRIBUICAO;VL_COMPENS_PREVID;IN_PARID_SERV;CO_CONDICAO_APOSENTADO;IN_PREV_COMP;VL_TETO_ESPECIFICO;NU_DEPENDENTES")
  arquivo.novaLinha()
  mapaAposentados = dadosBaseGov.getAposentadosBaixas(param)
  mapaAposentados.each{ k,v ->
    v.g_co_situacao = ("" + v.co_motivo_baixa == "13") ? 12 : 13
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.g_codigo_ibge)
    arquivo.escrever(getAlfa(v.g_nome_ente))
    arquivo.escrever(v.g_uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.g_tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.g_co_poder)
    arquivo.escrever(v.g_tipo_poder)
    arquivo.escrever(("" + v.co_comp_massa == "2" ? 9 : 4))
    arquivo.escrever(v.co_tipo_cargo)
    arquivo.escrever(v.co_tipo_beneficio)
    arquivo.escrever(v.id_aposentado_matricula)
    arquivo.escrever(v.id_aposentado_cpf)
    arquivo.escrever(v.id_aposentado_pasep)
    arquivo.escrever(v.co_sexo_aposentado)
    arquivo.escrever(v.co_estcivil_aposentado)
    arquivo.escrever(getDataFormatada(v.dt_nasc_aposentado))
    arquivo.escrever(v.g_co_situacao)
    arquivo.escrever(getDataFormatada(v.dt_baixa))
    arquivo.escrever(getDataFormatada(v.dt_ing_spub))
    arquivo.escrever(getDataFormatada(v.g_dt_ing_ente))
    arquivo.escrever(getDataFormatada(v.dt_inicio_aposentadoria))
    arquivo.escrever(getValorDecimal(v.vl_beneficio?:0))
    arquivo.escrever(getValorDecimal(v.vl_contribuicao_mensal?:0))
    arquivo.escrever(getValorDecimal(v.vl_compens_previd?:0))
    arquivo.escrever(getSimNao(v.in_paridade))
    arquivo.escrever(v.co_condicao_aposentado)
    arquivo.escrever(getSimNao(v.in_prev_comp))
    arquivo.escrever(getValorDecimal(v.g_teto?:0))
    arquivo.escrever((v.g_nu_dependentes?:""))
    arquivo.novaLinha()
  }
  se(mapaAposentados.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA APOSENTADOS BAIXAS SEM DADOS PARA GERAR."
  }
}

getPensionistasBaixas = { param ->
  arquivo = Arquivo.novo("pensionistas_baixas.csv", "csv", [delimitador: ";"])
  arquivo.escrever("NU_ANO;NU_MES;CO_IBGE;NO_ENTE;SG_UF;CO_COMP_MASSA;CO_TIPO_FUNDO;CNPJ_ORGAO;NO_ORGAO;CO_PODER;CO_TIPO_PODER;CO_TIPO_INSTITUIDOR;ID_INSTITUIDOR_MATRICULA;ID_INSTITUIDOR_CPF;ID_INSTITUIDOR_PIS_PASEP;DT_NASC_INSTITUIDOR;DT_OBITO_INSTITUIDOR;ID_PENSIONISTA_MATRICULA;ID_PENSIONISTA_CPF;CO_SEXO_PENSIONISTA;DT_NASC_PENSIONISTA;CO_SITUACAO;DT_SITUACAO;CO_TIPO_RELACAO;DT_INICIO_PENSAO;VL_BENEF_PENSAO;VL_TOT_PENSAO;VL_PCT_QUOTA;VL_CONTRIBUICAO;VL_COMPENS_PREVID;IN_PARID_SERV;CO_CONDICAO;CO_DURACAO;NU_TEMPO_DURACAO;IN_PREV_COMP;VL_TETO_ESPECIFICO")
  arquivo.novaLinha()
  mapaPensionistas = dadosBaseGov.getPensionistasBaixas(param)
  mapaPensionistas.each{ k,v ->
    v.g_co_situacao = ("" + v.co_motivo_baixa == "13") ? 12 : 13
    arquivo.escrever(v.nu_ano)
    arquivo.escrever(v.nu_mes)
    arquivo.escrever(v.g_codigo_ibge)
    arquivo.escrever(getAlfa(v.g_nome_ente))
    arquivo.escrever(v.g_uf_ente)
    arquivo.escrever(v.co_comp_massa)
    arquivo.escrever(v.g_tipo_fundo)
    arquivo.escrever(v.nu_cnpj_orgao)
    arquivo.escrever(getAlfa(v.no_orgao,85))
    arquivo.escrever(v.g_co_poder)
    arquivo.escrever(v.g_tipo_poder)
    arquivo.escrever(v.g_tipo_instituidor)
    arquivo.escrever(v.id_instituidor_matricula)
    arquivo.escrever(v.id_instituidor_cpf)
    arquivo.escrever(v.id_instituidor_pasep)
    arquivo.escrever(getDataFormatada(v.dt_nasc_instituidor))
    arquivo.escrever(getDataFormatada(v.dt_falecimento_instituidor))
    arquivo.escrever(v.id_pensionista_matricula)
    arquivo.escrever(v.id_pensionista_cpf)
    arquivo.escrever(v.co_sexo_pensionista)
    arquivo.escrever(getDataFormatada(v.dt_nasc_pensionista))
    arquivo.escrever(v.g_co_situacao)
    arquivo.escrever(getDataFormatada(v.dt_baixa))
    arquivo.escrever(v.g_tipo_relacao)
    arquivo.escrever(getDataFormatada(v.dt_inicio_beneficio))
    arquivo.escrever(getValorDecimal(v.vl_beneficio_mensal?:0))
    arquivo.escrever(getValorDecimal(v.vl_pensao_total?:0))
    arquivo.escrever(getValorDecimal(v.vl_percentual_cota?:0))
    arquivo.escrever(getValorDecimal(v.vl_contrib_mensal?:0))
    arquivo.escrever(getValorDecimal(v.g_vl_compens?:0))
    arquivo.escrever(getSimNao(v.in_paridade))
    arquivo.escrever(v.co_condicao_pensionista)
    arquivo.escrever(v.co_tipo_duracao)
    arquivo.escrever((v.nu_tempo_duracao?:""))
    arquivo.escrever(getSimNao(v.in_prev_comp))
    arquivo.escrever(getValorDecimal(v.g_teto?:0))
    arquivo.novaLinha()
  }
  se(mapaPensionistas.size() > 0){
    Resultado.arquivo(arquivo);
  }senao{
    imprimir "ESTRUTURA MAPA PENSIONISTAS BAIXAS SEM DADOS PARA GERAR."
  }
}

Scripts.exportar(
  getServidores: getServidores,
  getAposentados: getAposentados,
  getPensionistas: getPensionistas,
  getDependentes: getDependentes,
  getServidoresBaixas: getServidoresBaixas,
  getAposentadosBaixas: getAposentadosBaixas,
  getPensionistasBaixas: getPensionistasBaixas
)
