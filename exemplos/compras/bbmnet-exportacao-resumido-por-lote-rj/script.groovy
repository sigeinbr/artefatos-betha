arquivoBBMArquivo = Arquivo.novo('BBMArquivo.IMP', 'csv', [delimitador:'|'])

contador = 0;

/*Fonte de Lotes Para Segundo Registro*/
criterioLoteID  = " processoAdministrativo.numeroProcesso = "+parametros.p_numeroProcesso.valor;
criterioLoteID += " and processoAdministrativo.parametroExercicio.exercicio = "+parametros.p_anoProcesso.valor;
criterioLoteID += " and numeroLote in ( "+parametros.p_lote.valor +")";
fonteLotes = Dados.compras.v1.processosAdministrativos.lotes;
dadosLotes = fonteLotes.busca(criterio: criterioLoteID, campos: "entidade(nome, endereco, numero, nomeMunicipio, bairro), id, numeroLote, descricao, tipoParticipacao, processoAdministrativo(id, numeroProcesso, anoProtocolo, dataProcesso, formaContratacao(numeroSequencial, anoSequencial))")

percorrer (dadosLotes) { itemLotes ->
  
  se(contador == 0){
    /*Header*/
    
    processo = item.processoAdministrativo.formaContratacao.numeroSequencial+"/"+item.processoAdministrativo.formaContratacao.anoSequencial
    numeroProcesso = item.processoAdministrativo.numeroProcesso
    anoProcesso = item.processoAdministrativo.dataProcesso.ano
    endereco = item.entidade.endereco;
    endereco += " "+ item.entidade.numero;
    endereco += " - "+ item.entidade.bairro
    endereco += ", "+ item.entidade.nomeMunicipio
    id = item.id;
    
    arquivoBBMArquivo.escrever("1")
    arquivoBBMArquivo.escrever(item.processoAdministrativo.numeroProcesso)
    arquivoBBMArquivo.escrever(item.processoAdministrativo.dataProcesso.ano)
    arquivoBBMArquivo.escrever(processo)
    arquivoBBMArquivo.escrever(item.entidade.nome);
    arquivoBBMArquivo.escrever("0");
    arquivoBBMArquivo.escrever("0");
    arquivoBBMArquivo.novaLinha();
  }
  
  /*LOTES*/
  
  descLote = "LOTE No. "+item.numeroLote
  dia = item.processoAdministrativo.dataProcesso.dia;
  mes = item.processoAdministrativo.dataProcesso.mes;
  ano = item.processoAdministrativo.dataProcesso.ano;
  
  se(dia < 10){
    data = "0"+dia;
  }senao{
    data = ""+dia;
  }
  
  se(mes < 10){
    data += "/0"+mes;
  }senao{
    data += "/"+mes;
  }
  
  data += "/"+ano;
  
  arquivoBBMArquivo.escrever("2");
  arquivoBBMArquivo.escrever(item.processoAdministrativo.numeroProcesso)
  arquivoBBMArquivo.escrever(item.numeroLote)
  arquivoBBMArquivo.escrever(descLote)
  arquivoBBMArquivo.escrever(endereco)
  arquivoBBMArquivo.escrever(data)
  arquivoBBMArquivo.escrever("CON. EDITAL")
  arquivoBBMArquivo.novaLinha();
  contador++;
}

/*Fonte de Itens Para Terceiro Registro*/
//criterioLoteID = "id.processoAdministrativoLote.id = "+parametros.p_loteID.selecionado
criterioLoteID = "id.processoAdministrativoLote.id = "+id
fonteItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
dadosItens = fonteItens.busca(criterio: criterioLoteID, campos: "id(processoAdministrativoLote(id, numeroLote), processoAdministrativoItem(material(descricaoCompleta, descricao, unidadeMedida(nome,simbolo)), numero, percentual, total, quantidade, tipoParticipacao))")

percorrer (dadosItens) { itemItens ->
  
  valorUnitario = item.id.processoAdministrativoItem.total/item.id.processoAdministrativoItem.quantidade;
  descricao = item.id.processoAdministrativoItem.material.descricao;
  descricao = descricao.substituir("\n", "");
  descricao = descricao.substituir("\r","");
  descricao = descricao.esquerda(300);
  
  //unidadeMedida = item.id.processoAdministrativoItem.material.unidadeMedida.nome;
  unidadeMedida = item.id.processoAdministrativoItem.material.unidadeMedida.simbolo;
  unidadeMedida = unidadeMedida.maiusculo();
  
  se((unidadeMedida == "ADESIVO") || (unidadeMedida == "ADESIVOS")){
    unidadeMedida = "ADE";
  }
  
  se((unidadeMedida == "ALMOTOLIA") || (unidadeMedida == "ALMOTOLIAS")){
    unidadeMedida = "ALMOT";
  }
  
  se((unidadeMedida == "AMARRADO") || (unidadeMedida == "AMARRADOS")){
    unidadeMedida = "AMA";
  }
  
  se((unidadeMedida == "AMPOLA") || (unidadeMedida == "AMPOLAS")){
    unidadeMedida = "AM";
  }
  
  se(unidadeMedida == "ANUAL"){
    unidadeMedida = "Ano";
  }
  
  se((unidadeMedida == "ARROBA") || (unidadeMedida == "ARROBAS")){
    unidadeMedida = "@";
  }
  
  se(unidadeMedida == "BALDE"){
    unidadeMedida = "BD";
  }
  
  se(unidadeMedida == "BALDES"){
    unidadeMedida = "BAL";
  }
  
  se((unidadeMedida == "BANDEJA") || (unidadeMedida == "BANDEJAS")){
    unidadeMedida = "Ban";
  }
  
  se((unidadeMedida == "BARRA") || (unidadeMedida == "BARRAS")){
    unidadeMedida = "BAR";
  }
  
  se((unidadeMedida == "BARRICA") || (unidadeMedida == "BARRICAS")){
    unidadeMedida = "BRC";
  }
  
  se(unidadeMedida == "BASTAO"){
    unidadeMedida = "BAS";
  }
  
  se((unidadeMedida == "BISNAGA") || (unidadeMedida == "BISNAGAS")){
    unidadeMedida = "BIS";
  }
  
  se(unidadeMedida == "BLISTER"){
    unidadeMedida = "BLI";
  }
  
  se(unidadeMedida == "BLOCO"){
    unidadeMedida = "BL";
  }
  
  se(unidadeMedida == "BLOCOS"){
    unidadeMedida = "BLO";
  }
  
  se((unidadeMedida == "BOBINA") || (unidadeMedida == "BOBINAS")){
    unidadeMedida = "BOB";
  }
  
  se(unidadeMedida == "BOLA"){
    unidadeMedida = "BOL";
  }
  
  se((unidadeMedida == "BOLSA") || (unidadeMedida == "BOLSAS")){
    unidadeMedida = "Bs";
  }
  
  se(unidadeMedida == "BOLSA/FRASCO"){
    unidadeMedida = "BOL/FR";
  }
  
  se((unidadeMedida == "BOMBONA") || (unidadeMedida == "BOMBONAS")){
    unidadeMedida = "BOM";
  }
  
  se(unidadeMedida == "BOTIJAO"){
    unidadeMedida = "BOT";
  }
  
  se((unidadeMedida == "CADERNO") || (unidadeMedida == "CADERNOS")){
    unidadeMedida = "CAD";
  }
  
  se((unidadeMedida == "CAIXA") || (unidadeMedida == "CAIXAS")){
    unidadeMedida = "Cx";
  }
  
  se((unidadeMedida == "CANETA") || (unidadeMedida == "CANETAS")){
    unidadeMedida = "CAN";
  }
  
  se((unidadeMedida == "CAPSULA") || (unidadeMedida == "CAPSULAS")){
    unidadeMedida = "CAP";
  }
  
  se((unidadeMedida == "CÁPSULA") || (unidadeMedida == "CÁPSULAS")){
    unidadeMedida = "Cs";
  }
  
  se((unidadeMedida == "CARGA") || (unidadeMedida == "CARGAS")){
    unidadeMedida = "CGA";
  }
  
  se(unidadeMedida == "CARPULE"){
    unidadeMedida = "CRL";
  }
  
  se(unidadeMedida == "CARRETEL"){
    unidadeMedida = "CRL";
  }
  
  se(unidadeMedida == "CARTAO"){
    unidadeMedida = "CAR";
  }
  
  se((unidadeMedida == "CARTEIRA") || (unidadeMedida == "CARTEIRAS")){
    unidadeMedida = "CRT";
  }
  
  se((unidadeMedida == "CARTELA") || (unidadeMedida == "CARTELAS")){
    unidadeMedida = "Ctl";
  }
  
  se((unidadeMedida == "CATÁLOGO") || (unidadeMedida == "CATÁLOGOS")){
    unidadeMedida = "CAT";
  }
  
  se(unidadeMedida == "CENT.CUBI"){
    unidadeMedida = "CM3";
  }
  
  se(unidadeMedida == "CENTIGRAMA"){
    unidadeMedida = "CG";
  }
  
  se((unidadeMedida == "CENTÍMETRO") || (unidadeMedida == "CENTÍMETROS")){
    unidadeMedida = "CM";
  }
  
  se(unidadeMedida == "CENTO"){
    unidadeMedida = "ct";
  }
  
  se(unidadeMedida == "CENT.QUADR"){
    unidadeMedida = "CM2";
  }
  
  se(unidadeMedida == "CENTRIMETRO"){
    unidadeMedida = "CMS";
  }
  
  se((unidadeMedida == "CILINDRO") || (unidadeMedida == "CILINDROS")){
    unidadeMedida = "CIL";
  }
  
  se((unidadeMedida == "CINTA") || (unidadeMedida == "CINTAS")){
    unidadeMedida = "CIN";
  }
  
  se(unidadeMedida == "COLECAO"){
    unidadeMedida = "COL";
  }
  
  se((unidadeMedida == "COMPRIMIDO") || (unidadeMedida == "COMPRIMIDOS")){
    unidadeMedida = "COM";
  }
  
  se((unidadeMedida == "CONJUNTO") || (unidadeMedida == "CONJUNTOS")){
    unidadeMedida = "Cj";
  }
  
   se((unidadeMedida == "CÓPIA") || (unidadeMedida == "CÓPIAS")){
    unidadeMedida = "Cpi";
  }
  
  se((unidadeMedida == "COPO") || (unidadeMedida == "COPOS")){
    unidadeMedida = "COP";
  }
  
  se(unidadeMedida == "DECAGRAMA"){
    unidadeMedida = "DAG";
  }
  
  se(unidadeMedida == "DECALITRO"){
    unidadeMedida = "DAL";
  }
  
  se(unidadeMedida == "DECAMETRO"){
    unidadeMedida = "DAM";
  }
  
  se(unidadeMedida == "DECIGRAMA"){
    unidadeMedida = "DEG";
  }
  
  se(unidadeMedida == "DECIMETRO"){
    unidadeMedida = "DEM";
  }
  
  se((unidadeMedida == "DEZENA") || (unidadeMedida == "DEZENAS")){
    unidadeMedida = "DEZ";
  }
    
  se((unidadeMedida == "DIA") || (unidadeMedida == "DIAS")){
    unidadeMedida = "DI";
  } 
    
  se((unidadeMedida == "DIÁRIA") || (unidadeMedida == "DIÁRIAS")){
    unidadeMedida = "DI";
  }
  
  se((unidadeMedida == "dose") || (unidadeMedida == "DOSE")){
   unidadeMedida = "dos";
  }
  
  se((unidadeMedida == "Dragea") || (unidadeMedida == "DRAGEA")){
   unidadeMedida == "DG"; 
  }
  
  se((unidadeMedida == "Drágea") || (unidadeMedida == "DRÁGEA")){
   unidadeMedida == "Dr"; 
  }
  
  se((unidadeMedida == "DÚZIA") || (unidadeMedida == "DUZIA")){
    unidadeMedida = "Dz";
  }
  
  se(unidadeMedida == "EMBALAGEM"){
    unidadeMedida = "EB";
  }
  
  se(unidadeMedida == "ENGRADADO"){
    unidadeMedida = "ENG";
  }
  
  se((unidadeMedida == "ENVELOPE") || (unidadeMedida == "ENVELOPES")){
    unidadeMedida = "Ev";
  }
  
  se((unidadeMedida == "ESTOJO") || (unidadeMedida == "ESTOJOS")){
    unidadeMedida = "EST";
  }
  
  se((unidadeMedida == "Estola") || (unidadeMedida == "ESTOLA")){
    unidadeMedida = "ETL";
  }
  
  se((unidadeMedida == "EVENTO") || (unidadeMedida == "EVENTOS")){
    unidadeMedida = "EV";
  }
  
  se((unidadeMedida == "FARDO") || (unidadeMedida == "FARDOS")){
    unidadeMedida = "Far";
  }
  
  se((unidadeMedida == "Ficha") || (unidadeMedida == "FICHA")){
    unidadeMedida = "FCH";
  }
  
  se((unidadeMedida == "Fita") || (unidadeMedida == "FITA")){
    unidadeMedida = "FIT";
  }
  
  se((unidadeMedida == "Flaconete") || (unidadeMedida == "FLACONETE")){
    unidadeMedida = "FLA";
  }
  
  se(unidadeMedida == "FOLHA"){
    unidadeMedida = "FL";
  }
  
  se(unidadeMedida == "FOLHAS"){
    unidadeMedida = "FLS";
  }
  
  se((unidadeMedida == "Fração") || (unidadeMedida == "FRAÇÃO")){
    unidadeMedida = "FC";
  }
  
  se((unidadeMedida == "Frasco/Ampola") || (unidadeMedida == "FRASCO/AMPOLA")){
    unidadeMedida = "F/A";
  }
  
  se(unidadeMedida == "FRASCO"){
    unidadeMedida = "FRASCO";
  }
     
  se(unidadeMedida == "FRASCOS"){
    unidadeMedida = "FRS";
  }
  
  se((unidadeMedida == "GALÃO") || (unidadeMedida == "GALAO")){
    unidadeMedida = "GAL";
  }
  
  se((unidadeMedida == "GARRAFA") || (unidadeMedida == "GARRAFAS")){
    unidadeMedida = "Gf";
  }
  
  se((unidadeMedida == "Garrafao") || (unidadeMedida == "GARRAFAO")){
    unidadeMedida = "GFO";
  }
  
  se(unidadeMedida == "GIGABYTE"){
    unidadeMedida = "Gb";
  }
  
  se(unidadeMedida == "GRAMA"){
    unidadeMedida = "GR";
  }
  
  se(unidadeMedida == "GRAMAS"){
    unidadeMedida = "GRS";
  }
  
  se((unidadeMedida == "Grosa") || (unidadeMedida == "GROSA")){
    unidadeMedida = "GRO";
  }
  
  se((unidadeMedida == "Hectare") || (unidadeMedida == "HECTARE")){
    unidadeMedida = "HC";
  }
  
  se((unidadeMedida == "Hectolitro") || (unidadeMedida == "HECTOLITRO")){
    unidadeMedida = "HL";
  }
  
  se((unidadeMedida == "Hectometro") || (unidadeMedida == "HECTOMETRO")){
    unidadeMedida = "HM";
  }
  
  se((unidadeMedida == "HORA") || (unidadeMedida == "HORAS")){
    unidadeMedida = "HOR";
  }
  
  se((unidadeMedida == "HoraMaquina") || (unidadeMedida == "HORAMAQUINA")){
    unidadeMedida = "HM";
  }
  
  se((unidadeMedida == "Injetavel") || (unidadeMedida == "INJETAVEL")){
    unidadeMedida = "Inj";
  }
  
  se((unidadeMedida == "Jarda") || (unidadeMedida == "JARDA")){
    unidadeMedida = "JAR";
  }
  
  se((unidadeMedida == "JardaCubi") || (unidadeMedida == "JARDACUBI")){
    unidadeMedida = "JD3";
  }
  
  se((unidadeMedida == "JardaQuad") || (unidadeMedida == "JARDAQUAD")){
    unidadeMedida = "JD2";
  }
  
  se((unidadeMedida == "Jogo") || (unidadeMedida == "JOGO")){
    unidadeMedida = "JG";
  }
  
  se((unidadeMedida == "Jogos") || (unidadeMedida == "JOGOS")){
    unidadeMedida = "jg";
  }
  
  se((unidadeMedida == "KILOGRAMA") || (unidadeMedida == "KILOGRAMAS")){
    unidadeMedida = "KG";
  }
  
  se((unidadeMedida == "Kilolitro") || (unidadeMedida == "KILOLITRO")){
    unidadeMedida = "KL";
  }
  
  se((unidadeMedida == "KILOMETRO") || (unidadeMedida == "KILOMETROS")){
    unidadeMedida = "KM";
  }
    
  se(unidadeMedida == "KIT"){
   unidadeMedida = "KIT"; 
  }
  
  se(unidadeMedida == "Kit"){
   unidadeMedida = "kt"; 
  }
  
  se((unidadeMedida == "Lata") || (unidadeMedida == "LATA")){
    unidadeMedida = "Lt";
  }
  
  se((unidadeMedida == "Latas") || (unidadeMedida == "LATAS")){
    unidadeMedida = "LTA";
  }
  
  se((unidadeMedida == "Libra") || (unidadeMedida == "LIBRA")){
    unidadeMedida = "LB";
  }
  
  se((unidadeMedida == "Lingote") || (unidadeMedida == "LINGOTE")){
    unidadeMedida = "LIN";
  }
  
  se((unidadeMedida == "LITRO") || (unidadeMedida == "LITROS")){
    unidadeMedida = "L";
  }
  
  se((unidadeMedida == "Livro") || (unidadeMedida == "LIVRO")){
    unidadeMedida = "LVR";
  }
  
  se((unidadeMedida == "Lugar/Dia") || (unidadeMedida == "LUGAR/DIA")){
    unidadeMedida = "LgD";
  }
  
  se((unidadeMedida == "Maço") || (unidadeMedida == "MAÇO")){
    unidadeMedida = "MC";
  }
  
  se((unidadeMedida == "Macos") || (unidadeMedida == "MACOS")){
    unidadeMedida = "MCS";
  }
  
  se((unidadeMedida == "Meada") || (unidadeMedida == "MEADA")){
    unidadeMedida = "ME";
  }
  
  se((unidadeMedida == "Meadas") || (unidadeMedida == "MEADAS")){
    unidadeMedida = "MEA";
  }
  
  se((unidadeMedida == "Megabyte") || (unidadeMedida == "MEGABYTE")){
    unidadeMedida = "MB";
  }
  
  se((unidadeMedida == "Megawatt-Hora") || (unidadeMedida == "MEGAWATT-HORA")){
    unidadeMedida = "Mwh";
  }
  
  se((unidadeMedida == "Mês") || (unidadeMedida == "MÊS")){
    unidadeMedida = "Mes";
  }
  
  se((unidadeMedida == "METRO") || (unidadeMedida == "METROS")){
    unidadeMedida = "M";
  }
  
  se((unidadeMedida == "MetroBorrido") || (unidadeMedida == "METROCORRIDO")){
    unidadeMedida = "MC";
  }
  
  se((unidadeMedida == "MetroCub") || (unidadeMedida == "METROCUB")){
    unidadeMedida = "M3";
  }
  
  se((unidadeMedida == "MetroCubico") || (unidadeMedida == "METROCUBICO")){
    unidadeMedida = "M3";
  }
  
  se(unidadeMedida == "Metro cúbico"){
    unidadeMedida = "Mo";
  }
  
  se((unidadeMedida == "MetroCúbico") || (unidadeMedida == "METROCÚBICO")){
    unidadeMedida = "M3";
  }
  
  se((unidadeMedida == "MetroCubicoporKilometro") || (unidadeMedida == "METROCUBICOPORKILOMETRO")){
    unidadeMedida = "MKM";
  }
  
  se(unidadeMedida == "MetroCubicoporMês"){
    unidadeMedida = "MMS";
  }
  
  se((unidadeMedida == "MetroLinear") || (unidadeMedida == "METROLINEAR")){
    unidadeMedida = "ML";
  }
  
  se(unidadeMedida == "Metro Linear/Dia"){
    unidadeMedida = "MLD";
  }
  
  se((unidadeMedida == "MetroQua") || (unidadeMedida == "METROQUA")){
    unidadeMedida = "M2";
  }
  
  se((unidadeMedida == "MetroQuadrado") || (unidadeMedida == "METROQUADRADO")){
    unidadeMedida = "Mt2";
  }
  
  se(unidadeMedida == "Metro Quadrado/Dia"){
    unidadeMedida = "M2D";
  }
  
  se((unidadeMedida == "metrosestéreos") || (unidadeMedida == "METROESTÉREOS")){
    unidadeMedida = "ME";
  }
  
  se(unidadeMedida == "milheiro"){
    unidadeMedida = "ml";
  }
  
  se(unidadeMedida == "Milheiro"){
    unidadeMedida = "MLH";
  }
  
  se((unidadeMedida == "Miligrama") || (unidadeMedida == "Miligramas")){
    unidadeMedida = "MG";
  }
  
  se((unidadeMedida == "Mililitro") || (unidadeMedida == "MILILITRO")){
    unidadeMedida = "Ml";
  }
  
  se((unidadeMedida == "Mililitros") || (unidadeMedida == "MILILITROS")){
    unidadeMedida = "ML";
  }
  
  se((unidadeMedida == "Milimetros") || (unidadeMedida == "MILIMETROS")){
    unidadeMedida = "MM";
  }
  
  se((unidadeMedida == "Minuto") || (unidadeMedida == "MINUTO")){
    unidadeMedida = "Min";
  }
  
  se((unidadeMedida == "Molho") || (unidadeMedida == "MOLHO")){
    unidadeMedida = "MO";
  }
  
  se(unidadeMedida == "MT.LINEAR"){
    unidadeMedida = "MTL";
  }
  
  se((unidadeMedida == "Muda") || (unidadeMedida == "MUDA")){
    unidadeMedida = "Mud";
  }
  
  se((unidadeMedida == "Novelo") || (unidadeMedida == "NOVELO")){
    unidadeMedida = "NOV";
  }
  
  se((unidadeMedida == "Onca") || (unidadeMedida == "ONCA")){
    unidadeMedida = "ON";
  }
  
  se(unidadeMedida == "Ordem de Serviço"){
    unidadeMedida = "OS";
  }
  
  se((unidadeMedida == "Ovulo") || (unidadeMedida == "OVULO")){
    unidadeMedida = "OV";
  }
  
  se((unidadeMedida == "Pack") || (unidadeMedida == "PACK")){
    unidadeMedida = "PACK";
  }
  
  se(unidadeMedida == "PACOTE"){
    unidadeMedida = "Pac";
  }
  
  se(unidadeMedida == "PACOTES"){
    unidadeMedida = "PCT";
  }
  
  se((unidadeMedida == "Par") || (unidadeMedida == "PAR")){
    unidadeMedida = "Par";
  }
  
  se(unidadeMedida == "Pares"){
    unidadeMedida = "Ps";
  }
  
  se(unidadeMedida == "PARES"){
    unidadeMedida = "PAR";
  }
  
  se((unidadeMedida == "Pastilha") || (unidadeMedida == "PASTILHA")){
    unidadeMedida = "PAS";
  }
  
  se(unidadeMedida == "PE"){
    unidadeMedida = "PE";
  }
  
  se(unidadeMedida == "Peca"){
    unidadeMedida = "PC";
  }
  
  se(unidadeMedida == "Peça"){
    unidadeMedida = "Pç";
  }
  
  se(unidadeMedida == "PECUBICO"){
    unidadeMedida = "PE3";
  }
  
  se(unidadeMedida == "PEQUADRAD"){
    unidadeMedida = "PE2";
  }
  
  se((unidadeMedida == "Percentual") || (unidadeMedida == "PERCENTUAL")){
    unidadeMedida = "%";
  }
  
  se((unidadeMedida == "Percurso") || (unidadeMedida == "PERCURSO")){
    unidadeMedida = "PRC";
  }
  
  se((unidadeMedida == "Pessoa") || (unidadeMedida == "PESSOA")){
    unidadeMedida = "PSA";
  }
  
  se((unidadeMedida == "Pessoas") || (unidadeMedida == "PESSOAS")){
    unidadeMedida = "PESS";
  }
  
  se(unidadeMedida == "PET"){
    unidadeMedida = "PET";
  }
  
  se((unidadeMedida == "Pinta") || (unidadeMedida == "PINTA")){
    unidadeMedida = "PIN";
  }
  
  se((unidadeMedida == "Placa") || (unidadeMedida == "PLACA")){
    unidadeMedida = "PLA";
  }
  
  se(unidadeMedida == "POL.CUBICA"){
    unidadeMedida = "PO3";
  }
  
  se((unidadeMedida == "Polegads") || (unidadeMedida == "POLEGADS")){
    unidadeMedida = "POL";
  }
  
  se((unidadeMedida == "POTE") || (unidadeMedida == "POTES")){
    unidadeMedida = "PO2";
  }
  
  se((unidadeMedida == "Pontos") || (unidadeMedida == "PONTOS")){
    unidadeMedida = "Pts";
  }
  
  se((unidadeMedida == "Pote") || (unidadeMedida == "POTE")){
    unidadeMedida = "Pt";
  }
    
  se((unidadeMedida == "POTE") || (unidadeMedida == "POTES")){
    unidadeMedida = "POT";
  }
  
  se((unidadeMedida == "Projeto") || (unidadeMedida == "PROJETO")){
    unidadeMedida = "pro";
  }
  
  se(unidadeMedida == "Quilocalorias"){
    unidadeMedida = "KCAL";
  }
  
  se((unidadeMedida == "QUILOGRAMA") || (unidadeMedida == "QUILOGRAMAS")){
    unidadeMedida = "Kg";
  }
  
  se((unidadeMedida == "Quilometro") || (unidadeMedida == "QUILOMETRO")){
    unidadeMedida = "KM";
  }
  
  se((unidadeMedida == "Racao") || (unidadeMedida == "RACAO")){
    unidadeMedida = "RAC";
  }
  
  se((unidadeMedida == "Recarga") || (unidadeMedida == "RECARGA")){
    unidadeMedida = "REC";
  }
  
  se(unidadeMedida == "Refil"){
    unidadeMedida = "RF";
  }
  
  se(unidadeMedida == "REFIL"){
    unidadeMedida = "RFL";
  }
  
  se((unidadeMedida == "Resma") || (unidadeMedida == "RESMA")){
    unidadeMedida = "Rm";
  }
  
  se((unidadeMedida == "Rolo") || (unidadeMedida == "Rolos")){
    unidadeMedida = "RL";
  }
  
  se((unidadeMedida == "ROLO") || (unidadeMedida == "ROLOS")){
    unidadeMedida = "ROL";
  }
  
  se((unidadeMedida == "Saca") || (unidadeMedida == "SACA")){
    unidadeMedida = "Sc";
  }
  
  se((unidadeMedida == "Sachê") || (unidadeMedida == "SACHÊ")){
    unidadeMedida = "Sac";
  }
  
  se((unidadeMedida == "Saches") || (unidadeMedida == "SACHES")){
    unidadeMedida = "She";
  }
  
  se(unidadeMedida == "SACOS"){
    unidadeMedida = "SC";
  }
  
  se((unidadeMedida == "Semana") || (unidadeMedida == "SEMANA")){
    unidadeMedida = "S";
  }
  
  se((unidadeMedida == "Seringa") || (unidadeMedida == "Seringas")){
    unidadeMedida = "Sg";
  }
  
  se((unidadeMedida == "SERINGA") || (unidadeMedida == "SERINGAS")){
    unidadeMedida = "SRG";
  }
  
  se((unidadeMedida == "Sessão") || (unidadeMedida == "SESSÃO")){
    unidadeMedida = "Ses";
  }
    
  se((unidadeMedida == "SERVIÇO") || (unidadeMedida == "Serviço")){
    unidadeMedida = "Ser";
  }
  
  se((unidadeMedida == "Tablete") || (unidadeMedida == "TABLETE")){
    unidadeMedida = "TBL";
  }
  
  se(unidadeMedida == "TALAO"){
    unidadeMedida = "TAL";
  }
  
  se((unidadeMedida == "Tambor") || (unidadeMedida == "TAMBOR")){
    unidadeMedida = "Tb";
  }
  
  se((unidadeMedida == "Taxa") || (unidadeMedida == "TAXA")){
    unidadeMedida = "Tax";
  }
  
  se((unidadeMedida == "Testes") || (unidadeMedida == "TESTES")){
    unidadeMedida = "Tes";
  }
  
  se((unidadeMedida == "Toco") || (unidadeMedida == "TOCO")){
    unidadeMedida = "TO";
  }
  
  se(unidadeMedida == "TONEL"){
    unidadeMedida = "TOL";
  }
  
  se((unidadeMedida == "TONELADA") || (unidadeMedida == "TONELADAS")){
    unidadeMedida = "T";
  }
  
  se(unidadeMedida == "TORRAO"){
    unidadeMedida = "TOR";
  }
  
  se((unidadeMedida == "Tubete") || (unidadeMedida == "TUBETE")){
    unidadeMedida = "TU";
  }
  
  se(unidadeMedida == "Tubo"){
    unidadeMedida = "Tub"
  }
  
  se(unidadeMedida == "TUBO"){
    unidadeMedida = "TUB";
  }
  
  se(unidadeMedida == "TURNO"){
    unidadeMedida = "TUR";
  }
  
  se((unidadeMedida == "UNIDADE") || (unidadeMedida == "Unidade")){
    unidadeMedida = "Un";
  }
  
  se(unidadeMedida == "Unidade x Dia"){
    unidadeMedida = "UND";
  }
  
  se(unidadeMedida == "Unidade x Mês"){
    unidadeMedida = "UnM";
  }
  
  se(unidadeMedida == "Unidade x Quizena"){
    unidadeMedida = "UNQ";
  }
  
  se(unidadeMedida == "Unidade x Semana"){
    unidadeMedida = "UNS";
  }
  
  se(unidadeMedida == "VEICULO"){
    unidadeMedida = "VEC";
  }
  
  se(unidadeMedida == "Viagem"){
    unidadeMedida = "VG";
  }
  
  se(unidadeMedida == "Vidro"){
    unidadeMedida = "Vdr";
  }
  
  se(unidadeMedida == "VIDRO"){
    unidadeMedida = "VDR";
  }
  
  se(unidadeMedida == "VIDROS"){
    unidadeMedida = "VDS";
  }
  
  se(unidadeMedida == "VLGlobal"){
    unidadeMedida = "GL";
  }
  
  se(unidadeMedida == "VOLUME"){
    unidadeMedida = "VOL";
  }
  
  arquivoBBMArquivo.escrever("3");
  arquivoBBMArquivo.escrever(numeroProcesso);
  arquivoBBMArquivo.escrever(anoProcesso);
  arquivoBBMArquivo.escrever(item.id.processoAdministrativoLote.numeroLote)
  arquivoBBMArquivo.escrever(item.id.processoAdministrativoItem.numero)
  arquivoBBMArquivo.escrever(unidadeMedida);
  arquivoBBMArquivo.escrever(item.id.processoAdministrativoItem.quantidade)
  arquivoBBMArquivo.escrever(valorUnitario);
  arquivoBBMArquivo.escrever(descricao);
  arquivoBBMArquivo.novaLinha();
  contador++;
}


Resultado.arquivo(arquivoBBMArquivo)
