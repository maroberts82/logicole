package logicole.common.datamodels.filemanager;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FileManagerConfig extends PersistedEntity {
    public String property;
    public String value;
}
