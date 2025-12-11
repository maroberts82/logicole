package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12DataFieldReferenceRecord extends PersistedEntity {
    public String referenceType;
    public String parentType;
    public String parentName;
    public String dataReferenceName;
    public String nodeName;
    public Integer fieldIndex;
    public Integer minOccurs;
    public Integer mergedEntries;
}
