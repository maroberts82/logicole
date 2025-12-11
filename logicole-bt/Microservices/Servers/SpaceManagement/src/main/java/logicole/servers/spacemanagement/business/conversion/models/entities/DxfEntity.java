package logicole.servers.spacemanagement.business.conversion.models.entities;

import java.util.List;

public abstract class DxfEntity {
    public String entityType;
    public String handle;
    public String layerName;
    public String lineTypeName;
    public Integer colorNumber;
    public String blockRecordHandle;
    public Integer isPaperSpaceFlag;
    public Double lineTypeScale;
    public Integer isInvisibleFlag;
    public List<String> persistentReactorsGroup;
    public List<String> extensionDictionaryGroup;

    public DxfEntity() {
        isPaperSpaceFlag = 0;
        lineTypeScale = 1.0;
        isInvisibleFlag = 0;
    }
}
