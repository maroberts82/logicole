package logicole.common.datamodels.help;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HelpAsset extends PersistedEntity {
    public String       assetId;
    public String       release;
    public String       name;
    public String       description;
    public String       primaryType;
    public String       status;
    public String       ticket;
    public String       lastModifiedBy;
    public String       appArea;
    public List<String> appliesToOrgIds;
    public List<String> appliesToRoleIds;
}