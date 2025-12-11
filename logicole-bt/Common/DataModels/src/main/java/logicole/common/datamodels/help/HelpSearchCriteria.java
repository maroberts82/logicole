package logicole.common.datamodels.help;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HelpSearchCriteria {
    public String containsTxt;
    public String module;
    public String formatType;
    public String assetId;
    public List<String> assetIdList;
    public String status;
    public String release;
    public String releaseLike;
    public List<String> releaseList;
    public String releaseMode;
    public String appArea;
    public String appAreaLike;
    public List<String> appAreaList;
}
