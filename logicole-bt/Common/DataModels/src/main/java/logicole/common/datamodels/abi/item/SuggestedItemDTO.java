package logicole.common.datamodels.abi.item;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SuggestedItemDTO extends Item {
    public String source;
    public String catalogItemIdentifier;
    public String catalogId;

    public SuggestedItemDTO(){
        super();
    }
}
