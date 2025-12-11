package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.address.RealPropertyAddress;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.lookupdata.EFillPattern;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class Occupant extends PersistedEntity implements IReferencedData {
	public String customerId;
	public String customerName;
	public Boolean isActive = true;
	public String departmentId;
	public String departmentName;
	public String meprsCode;
	public String siteDodaac;
	public String officeSymbol;
	public String spaceFillColor;
	public EFillPattern spaceFillPattern;
	 
    public OrganizationRef managedByNodeRef;
    public RealPropertyAddress address;
    public List<Contact> contacts;
    public SiteRef siteRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public OccupantRef getRef() {
    	OccupantRef ref = new OccupantRef();
        ref.id = getId();
        ref.customerId = customerId;
        ref.departmentId = departmentId;
        ref.siteDodaac = siteDodaac;
        ref.customerName = customerName;
        ref.departmentName = departmentName;
        ref.meprsCode = meprsCode;
        return ref;
    }
}
