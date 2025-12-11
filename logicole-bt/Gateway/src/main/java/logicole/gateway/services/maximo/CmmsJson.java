package logicole.gateway.services.maximo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsJson {
    public String cmmsXml;
}
