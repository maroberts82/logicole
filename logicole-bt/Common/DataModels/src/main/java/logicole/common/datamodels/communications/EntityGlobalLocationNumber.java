package logicole.common.datamodels.communications;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EntityGlobalLocationNumber extends PersistedEntity {
    public OrganizationRef entityOrganizationRef;
    public SellerRef sellerRef;
    public String entityIdentifier;
    public String duns;
    public String globalLocationNumber;
    public String glnTypeId;
    public String x12Channel;
    public String udfChannel;
    public String primaryIp;
    public String secondaryIp;
    public String serviceIdentifier;
    public String commRi;
    public String routingIdentifier;
}