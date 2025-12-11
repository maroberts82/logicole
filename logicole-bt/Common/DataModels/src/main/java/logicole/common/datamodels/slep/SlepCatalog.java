package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepCatalog extends PersistedEntity implements IReferencedData {

	public String nsn;
	public String searchNsn;
	public String nomenclature;
	public String unitOfIssueCode;
	public Integer unitOfIssueQty;
	public Double unitPrice;
    public String nsnStatus;
	public String comment;
	public Date updatedDate;
	public String updatedBy;
	
	@Override
    @BsonIgnore
    @JsonIgnore
    public SlepCatalogRef getRef() {
        SlepCatalogRef ref = new SlepCatalogRef();
        ref.id = getId();
        ref.nsn = this.nsn;
        ref.nomenclature = this.nomenclature;
        return ref;
    }
}
