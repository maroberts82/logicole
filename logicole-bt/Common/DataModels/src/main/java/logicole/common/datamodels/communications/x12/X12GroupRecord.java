package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12GroupRecord extends PersistedEntity {
    public String groupName;
    public Integer segmentOrGroupIndex;
    public String segmentOrGroupReferenceName;
    public Integer minOccurs;
    public Integer maxOccurs;
    public String referenceType;
    public Boolean usedByLogicole;
}
