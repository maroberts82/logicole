package logicole.common.datamodels.abi.taxonomy;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UnspscSegment {
    @JsonProperty("segment")
    public String segmentId;
    public String segmentTitle;
}

