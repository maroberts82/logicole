package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransmitHeaderField {
    public String name;
    public String value;

    public TransmitHeaderField () {}

    public TransmitHeaderField(String name, String value) {
        this.name = name;
        this.value = value;
    }
}