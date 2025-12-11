package logicole.common.datamodels.help;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Release extends PersistedEntity {
    public int      index;
    public String   name;
    public String   repoName;
    public String   dirName;
    public boolean  isCurrent;
}