def removeLastChar = { String s, charRemove = ']' ->
  	def str = s.trim()
    if (str.substring(str.length() - 1, str.length()).trim() == charRemove) {
        return str.substring(0, str.length() - 1)
    }
    return str
}

def toJson = { jsonString ->
    def json = jsonString
            .replaceAll(/\[|\]/, '')
            .split(', ')
            .collectEntries { entry ->
                def pair = entry.split(':')
                [(pair.first().trim().replaceAll(/\"/, '')) : ( pair.size() > 1 ? pair.last().trim() : null )  ]
            }
    return json
}

def isArray(obj){
    return obj.getClass() == [].getClass()
}

def isLinkedHashMap(obj){
    return obj.getClass() == [].getClass()
}



def isNull(obj){
    if (obj == null) return true;
    if (obj.toString().trim().length().equals(0)) return true

    if (isLinkedHashMap(obj) || isArray(obj) ) {
        if (obj.size == 0) return true;
    }
    return false
}

def ifNull = { str ->
  if (str == null) return null;
  if (str.toString().trim().length().equals(0)) return null
  
  return str
  
}

def getSize = { value ->
  if ( value == null ) return 0;  
  if ( value.getClass().find{ it ==~ /.*ArrayList/ } ) return value.size();  
  if ( value.getClass().find{ it ==~ /.*LinkedHashMap/ } ) return value.size();  
  return value.toString().length()                                                  
}                                                                                    
                                                                                      
def removeNulls = { map ->                                                     
    map.collectEntries { k, v -> [k, v instanceof Map ? owner.call(v) : v]}           
            //.findAll { k, v -> ( v != null || v.size() > 0 ) }                      
            .findAll { k, v -> ( getSize(v) > 0 ) }                                   
}                                                                                   

def converteConteudoParaArray = { stringConteudo ->
    
    def conteudo = stringConteudo;

    conteudo = removeLastChar(conteudo).replaceFirst(/\[/, '')
    
    def mapa = []
    conteudo.split(/\]\s*\,\s*\[/).each {
        mapa.push(toJson(removeLastChar(it)))
    }
    return mapa
}

exportar(removeNulls : removeNulls, ifNull : ifNull, converteConteudoParaArray : converteConteudoParaArray)
