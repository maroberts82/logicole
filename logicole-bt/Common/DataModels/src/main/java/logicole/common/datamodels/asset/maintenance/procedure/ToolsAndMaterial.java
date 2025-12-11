package logicole.common.datamodels.asset.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.bson.codecs.pojo.annotations.BsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ToolsAndMaterial {
    public String description;

    public ToolsAndMaterial() {}
    public ToolsAndMaterial(String description) {
        this.description = description;
    }
}
