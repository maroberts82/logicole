package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepDodaac extends PersistedEntity implements IReferencedData{

    public String dodaacId;
    public String dodaacName;
    public String customerId;
	public Boolean isActive;
	
	public Boolean isLogicoleInventory;
	
	public String attnToName;
	public String attnToPhoneNum;
	public String attnToEmail;
	public String attnToAddress;
	
	public Date updatedDate;
	public String updatedBy;
	
	@Override
    @BsonIgnore
    @JsonIgnore
	public SlepDodaacRef getRef() {
		SlepDodaacRef ref = new SlepDodaacRef();
		ref.id = getId();
		ref.dodaacId = this.dodaacId;
		return ref;
	}
}
