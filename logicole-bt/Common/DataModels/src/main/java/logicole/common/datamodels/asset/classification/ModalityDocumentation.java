package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ModalityDocumentation {
    public String docId;
    public String name;
    public String location;
}
