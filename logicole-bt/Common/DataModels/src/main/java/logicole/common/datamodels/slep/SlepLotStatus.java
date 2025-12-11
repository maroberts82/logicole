package logicole.common.datamodels.slep;

import org.bson.codecs.pojo.annotations.BsonCreator;
import org.bson.codecs.pojo.annotations.BsonProperty;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.PersistedEntity;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepLotStatus extends PersistedEntity {

    @JsonIgnore
    public Integer statusCode;
	
	public String statusDescription;
	
	@JsonIgnore
	public Boolean isFdaStatus;
	
	@JsonIgnore
	public Boolean isInventoried;
	
	public SlepLotStatus() {}
	
	@BsonCreator
    public SlepLotStatus(
            @BsonProperty("statusCode") Integer statusCode,
            @BsonProperty("statusDescription") String statusDescription) {
        this.statusCode = statusCode;
        this.statusDescription = statusDescription;
    }
    
    public static SlepLotStatus getLotStatus(SlepLotStatus another) {
        if (another==null) {
            return null;
        }
        
        return new SlepLotStatus(another.statusCode, another.statusDescription);
    }
}
