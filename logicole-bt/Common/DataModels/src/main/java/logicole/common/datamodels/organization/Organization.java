package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.general.EHDataType;
import logicole.common.datamodels.general.HierData;
import logicole.common.datamodels.general.tree.PersistedNode;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.util.string.StringUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Organization extends PersistedNode implements IReferencedData, Comparable<Organization> {


    @JsonProperty("organizationIdentifier")
    public String nodeIdentifier;
    public String dmlssKey;
    public String milServiceId;
    public String providerCode;
    public String stationIdentifier;
    public String facilitiesEnterpriseRegion;
    @JsonProperty("organizationTypeRef")
    public OrganizationTypeRef nodeTypeRef = new OrganizationTypeRef();
    public List<ServiceProviderRef> serviceProviderRefs = new ArrayList<>();
    public String standardStructureCode;
    public StandardStructureCodeRef standardStructureCodeRef = new StandardStructureCodeRef();
    public List<ProviderRef> providerRefs = new ArrayList<>();
    public List<Consumer> consumers = new ArrayList<>();
    public MarketInfo marketInfo;


    public List<BusinessServiceDefinitionRef> businessServices;
    public List<BusinessServiceDefinitionRef> effectiveBusinessServices;


    @BsonIgnore
    public String organizationHierarchy;

    public String toString() {
        return String.format("ID: %s, Name: %s", getId(), getName());
    }

    @Override
    @JsonIgnore
    @BsonIgnore
    public OrganizationRef getRef() {
        OrganizationRef ref = new OrganizationRef();
        ref.name = getName();
        ref.id = getId();

        if (StringUtil.isEmptyOrNull(nodeIdentifier)) {
            ref.nodeIdentifier = getName();
        } else {
            ref.nodeIdentifier = nodeIdentifier;
        }
        ref.ancestry = getAncestry();

        return ref;
    }

    @Override
    public int compareTo(Organization o) {
        return this.getName().compareTo(o.getName());
    }

    @JsonIgnore
    @BsonIgnore
    public OrganizationTypeRef getOrganizationTypeRef() {
        return this.nodeTypeRef;
    }

    @JsonIgnore
    @BsonIgnore
    public String getOrganizationIdentifier() {
        return this.nodeIdentifier;
    }

    @JsonIgnore
    @BsonIgnore
    public HierData getHierData(EHDataType dataType) {
        return this.gethDataMap().get(dataType.name());
    }

}
