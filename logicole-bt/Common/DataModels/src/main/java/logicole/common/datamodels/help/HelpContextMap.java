package logicole.common.datamodels.help;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HelpContextMap extends PersistedEntity {
    public String                name;
    public String                appliesToState;
    public String                release;
    public String                appArea;
    public List<String>          assetIds = new ArrayList<>();
    public String                description;
    public String                status;
    public String                ticket;
    public String                lastModifiedBy;
}
