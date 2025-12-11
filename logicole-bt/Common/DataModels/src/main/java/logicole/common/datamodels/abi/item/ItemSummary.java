package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.Objects;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ItemSummary {
    public String id;
    public String enterpriseProductIdentifier;
    public boolean isPreferredItem = !Objects.isNull(this.preferredProductIndicator) && this.preferredProductIndicator.equalsIgnoreCase("Y");
    public String longItemDescription;
    public String manufacturer;
    public String manufacturerCatalogNumber;
    public String ndc;
    public String nsn;
    public String commodityType;
    public String productNoun;
    public String productType;
    public String brandGeneric;
    public String brandName;
    public String genericName;
    public String packagingDescription;
    public String latexCode;
    public String catalogSource;
    public OrganizationRef managedByNodeRef;
    public Long totalCatalogRecords;
    public String productSubstituteGroup;
    public String productGroup;
    public String preferredProductIndicator;
}

