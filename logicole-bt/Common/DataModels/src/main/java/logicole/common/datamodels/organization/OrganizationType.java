package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationType extends PersistedEntity implements IReferencedData {

    public static final String CUSTOMER_TYPE_NAME = "Customer";
    public static final String DEPARTMENT_TYPE_NAME = "Department";
    public static final String SITE_TYPE_NAME = "Site";
    public static final String AGENCY_TYPE_NAME  = "Agency";
    public static final String ROOT_TYPE_NAME  = "Root";
    public static final String DEV_TYPE_NAME  = "DEV";
    public static final String RP_INSTALLATION_SITE_TYPE_NAME  = "Real Property Site";

    public String name;
    public int level;

    @Override
    @JsonIgnore
    @BsonIgnore
    public OrganizationTypeRef getRef() {
        OrganizationTypeRef ref = new OrganizationTypeRef();
        ref.name = name;
        ref.id = getId();
        ref.level = level;
        return ref;
    }
}
