package logicole.common.datamodels.communications.ImageData;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ImageData extends PersistedEntity {
    public String beforeImage;
    public String afterImage;
    public String requestId;
    public String responseUuid;
    public ERequestType type;
    public ERequestSubtype subtype;
    public String nodeId;

}
