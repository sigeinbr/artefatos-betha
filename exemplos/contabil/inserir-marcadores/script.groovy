if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente não está configurada para essa entidade.")
}

marcadoresProducao = [];
marcadoresProducao << "Alienação: De Bens e Ativos"
marcadoresProducao << "ASPS (Não computadas)"
marcadoresProducao << "ASPS (Não computadas): Outros recursos"
marcadoresProducao << "ASPS (Não computadas): Recursos de Transferências do SUS"
marcadoresProducao << "ASPS: Impostos e transferências destinados ASPS"
marcadoresProducao << "ASPS: Transferências do SUS"
marcadoresProducao << "ASPS: Transferências do SUS (Outros Municípios)"
marcadoresProducao << "ASPS: Transferências do SUS (União)"
marcadoresProducao << "ASPS: Transferências do SUS (Estado)"
marcadoresProducao << "ASPS: Convênios Federais"
marcadoresProducao << "ASPS: Convênios Estaduais"
marcadoresProducao << "ASPS: Operações de Créditos"
marcadoresProducao << "Conservação de patrimônio"
marcadoresProducao << "COVID-19"
marcadoresProducao << "DC: Outras Dívidas"
marcadoresProducao << "DC: Parcelamento com Instituição Não Financeira"
marcadoresProducao << "DC: Parcelamento de Contribuições Previdenciárias"
marcadoresProducao << "DC: Parcelamento de Demais Contribuições Sociais"
marcadoresProducao << "DC: Parcelamento de Tributos"
marcadoresProducao << "DC: Parcelamento do FGTS"
marcadoresProducao << "DC: Precatório Anterior 05/05/2000"
marcadoresProducao << "DC: Precatório Posterior 05/05/2000 (Não Vencido)"
marcadoresProducao << "DC: Precatório Posterior 05/05/2000 (Vencido)"
marcadoresProducao << "DC: Programas de modernização da máquina pública"
marcadoresProducao << "DC: Reestruturação da Dívida de Estados e Municípios"
marcadoresProducao << "Incremento Emendas MAC 06/2018"
marcadoresProducao << "Incremento Emendas PAB 06/2018"
marcadoresProducao << "Limite não cumprido"
marcadoresProducao << "MDE: Ação Judicial FUNDEF - Precatórios"
marcadoresProducao << "MDE: Convênios"
marcadoresProducao << "MDE: Convênios Federais"
marcadoresProducao << "MDE: Convênios Estaduais"
marcadoresProducao << "MDE: Creche"
marcadoresProducao << "MDE: FUNDEB 30%"
marcadoresProducao << "MDE: FUNDEB 40%"
marcadoresProducao << "MDE: FUNDEB 60%"
marcadoresProducao << "MDE: FUNDEB 70%"
marcadoresProducao << "MDE: FUNDEB Complementação VAAF"
marcadoresProducao << "MDE: FUNDEB Complementação VAAT"
marcadoresProducao << "MDE: Impostos e transferências destinados MDE"
marcadoresProducao << "MDE: Operações de crédito"
marcadoresProducao << "MDE: Outras despesas"
marcadoresProducao << "MDE: Outras receitas"
marcadoresProducao << "MDE: PDDE"
marcadoresProducao << "MDE: PNAE"
marcadoresProducao << "MDE: PNATE"
marcadoresProducao << "MDE: Pré-escola"
marcadoresProducao << "MDE: Royalties"
marcadoresProducao << "MDE: Salário-educação"
marcadoresProducao << "MDE: Transferências FNDE"
marcadoresProducao << "MDE: Transporte escolar"
marcadoresProducao << "MDE: Transf. para Programas de Educação"
marcadoresProducao << "MDE: Outros Recursos Vinculados à Educação"
marcadoresProducao << "Pessoal (Não computado): Recursos vinculados ao RPPS"
marcadoresProducao << "RP Cancelados ASPS"
marcadoresProducao << "RPPS: Plano Financeiro"
marcadoresProducao << "RPPS: Plano Previdenciário"
marcadoresProducao << "SIOPS: Ações Atendimento"
marcadoresProducao << "SIOPS: Apoio, Diagnóstico e Tratamento"
marcadoresProducao << "SIOPS: ASPS"
marcadoresProducao << "SIOPS: Convênios"
marcadoresProducao << "SIOPS: Despesa PSF"
marcadoresProducao << "SIOPS: Despesa PACS"
marcadoresProducao << "SIOPS: Finac Ambulância"
marcadoresProducao << "SIOPS: Impostos"
marcadoresProducao << "SIOPS: LC 172/2020"
marcadoresProducao << "SIOPS: MP 938/2020"
marcadoresProducao << "SIOPS: Não ASPS"
marcadoresProducao << "SIOPS: Operações de Créditos"
marcadoresProducao << "SIOPS: Outras Fontes"
marcadoresProducao << "SIOPS: Outros Recursos"
marcadoresProducao << "SIOPS: PORTARIAS 488 E 545"
marcadoresProducao << "SIOPS: PORT MS 395/2020"
marcadoresProducao << "SIOPS: PORT MS 414/2020"
marcadoresProducao << "SIOPS: PORT MS 430/2020"
marcadoresProducao << "SIOPS: PORT MS 480/2020"
marcadoresProducao << "SIOPS: PORT MS 568/2020"
marcadoresProducao << "SIOPS: PORT MS 774-859/2020"
marcadoresProducao << "SIOPS: PORT MS 827/2020"
marcadoresProducao << "SIOPS: Receita de Impostos e Transferência de Impostos"
marcadoresProducao << "SIOPS: Recursos Ordinários"
marcadoresProducao << "SIOPS: Rede de Cuidados"
marcadoresProducao << "SIOPS: Royalties"
marcadoresProducao << "SIOPS: Royalties do Petróleos"
marcadoresProducao << "SIOPS: SAMU"
marcadoresProducao << "SIOPS: SUS Estadual"
marcadoresProducao << "SIOPS: SUS Federal"
marcadoresProducao << "SIOPS: Transferências de Convênios"
marcadoresProducao << "SIOPS: Transferência SUS Estadual"
marcadoresProducao << "SIOPS: Transferência SUS Federal"
marcadoresProducao << "SIOPS: Transporte Sanitário Eletivo"
marcadoresProducao << "Repasse Associação Desportiva – Patrocínio"
marcadoresProducao << "Repasse Associação Desportiva – Licenciamento de marcas e símbolos"
marcadoresProducao << "Repasse Associação Desportiva – Publicidade"
marcadoresProducao << "Repasse Associação Desportiva – Propaganda"
marcadoresProducao << "Repasse Associação Desportiva – Transmissão de espetáculos"
marcadoresProducao << "Outros Recursos não Vinculados"
marcadoresProducao << "Outros Recursos Previdenciários"
marcadoresProducao << "Outras Transferências de Convênios"
marcadoresProducao << "Outras Vinculações de Transferências"
marcadoresProducao << "Recursos Vinculados a Fundos"
marcadoresProducao << "Outras Vinculações Legais"
marcadoresProducao << "Emenda Parlamentar de Bancada"
marcadoresProducao << "Remuneração: ACS e ACE"
marcadoresProducao << "Remuneração: Profissionais Enfermagem"
marcadoresProducao << "Ensino Fundamental: Sem rateio"
marcadoresProducao << "Ensino Médio: Sem rateio"
marcadoresProducao << "Ensino Profissional: Sem rateio"
marcadoresProducao << "Ensino Superior: Sem rateio"
marcadoresProducao << "Educação Infantil (Creche): Sem rateio"
marcadoresProducao << "Educação Infantil (Pré-Escola): Sem rateio"
marcadoresProducao << "Recursos Livres: Não Vinculados"
marcadoresProducao << "RPPS: Demais Recursos Plano Previdenciário"
marcadoresProducao << "RPPS: Demais Recursos Plano Financeiro"
marcadoresProducao << "RPPS: Demais Recursos Taxa de Administração"
marcadoresProducao << "RPPS: Demais Recursos Previdenciários"
marcadoresProducao << "RPPS: Demais Recursos Tesouro"
marcadoresProducao << "MDE: Precatórios FUNDEF"
marcadoresProducao << "MDE: Precatórios FUNDEB 2007-2020"
marcadoresProducao << "MDE: Precatórios FUNDEB VAAF"
marcadoresProducao << "MDE: Precatórios FUNDEB VAAT"


jsonEnvio = [];
cont = 0
percorrer(marcadoresProducao){
  cont++
  //montando o conteúdo  
   json = [
	  idIntegracao: String.valueOf(cont),        
    	content : [
			descricao: item
        ]
  ];
 jsonEnvio << json
  
 if(cont == 50){
   // criando o serviço passando a api que fara a inserção
   servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/marcadores')
   // passando o cabeçalho e inserindo os marcadores
   conteudo = servico.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)      
                     .POST(jsonEnvio, Http.JSON);
  
   imprimir conteudo.conteudo() 
   jsonEnvio = [];
   cont = 0
 }
  
}  
  // criando o serviço passando a api que fara a inserção
  servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/marcadores')
  // passando o cabeçalho e inserindo os marcadores
  conteudo = servico.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)   
                    .POST(jsonEnvio, Http.JSON);
  
  imprimir conteudo.conteudo()
