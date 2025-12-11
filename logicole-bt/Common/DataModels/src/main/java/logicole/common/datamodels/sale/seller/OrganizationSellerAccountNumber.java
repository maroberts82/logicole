package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationSellerAccountNumber extends PersistedEntity {
    public OrganizationRef organizationRef;
    public SellerRef sellerRef;
    public String accountNumber;
    public String contractNumber;
    public Date contractStartDate;
    public Date contractEndDate;
}
