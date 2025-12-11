package logicole.common.datamodels.slep;

import org.bson.codecs.pojo.annotations.BsonCreator;
import org.bson.codecs.pojo.annotations.BsonProperty;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class LotStatus {
    
    public Integer statusCode;
    
    @JsonProperty("status")
    public String statusDescription;
    
    public LotStatus() {}
    
    @BsonCreator
    public LotStatus(
            @BsonProperty("statusCode") Integer statusCode,
            @BsonProperty("statusDescription") String statusDescription) {
        this.statusCode = statusCode;
        this.statusDescription = statusDescription;
    }
    
    public LotStatus(SlepLotStatus status) {
        this.statusCode = status.statusCode;
        this.statusDescription = status.statusDescription;
    }
    
    public static LotStatus getLotStatus(LotStatus another) {
        if (another==null) {
            return null;
        }
        
        return new LotStatus(another.statusCode, another.statusDescription);
    }
}
