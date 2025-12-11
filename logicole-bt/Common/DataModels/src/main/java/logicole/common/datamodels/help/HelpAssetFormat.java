package logicole.common.datamodels.help;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.filemanager.FileManager;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HelpAssetFormat extends PersistedEntity {
    public String       assetId;
    public String       release;
    public String       formatType;
    public String       printHandling;
    public String       status;
    public boolean      show;
    public boolean      isOnOffMarker;
    public String       ticket;
    public String       lastModifiedBy;
    public List<FileManager> fileManagers;
}
