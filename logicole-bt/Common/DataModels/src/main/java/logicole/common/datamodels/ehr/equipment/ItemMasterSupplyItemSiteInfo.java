package logicole.common.datamodels.ehr.equipment;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.MonetaryValue;

import java.util.Objects;
import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemMasterSupplyItemSiteInfo {

    @JsonProperty(required = true)
    @Size(max = 6)
    public String catalogSiteDodaac;

    @JsonProperty(required = true)
    @Size(min = 6, max = 50)
    public String customerAccountId;

    @JsonProperty(required = true)
    @Size(min = 2, max = 2)
    public String packCd;

    @JsonProperty(required = true)
    public Integer packQty;

    @JsonProperty(required = true)
    public MonetaryValue price;

    @JsonProperty(required = true)
    public EItemMasterSupplyItemSiteInfoDeltaType siteInfoDeltaType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemMasterSupplyItemSiteInfo)) return false;
        ItemMasterSupplyItemSiteInfo siteInfo = (ItemMasterSupplyItemSiteInfo) o;
        return Objects.equals(catalogSiteDodaac, siteInfo.catalogSiteDodaac) &&
                Objects.equals(customerAccountId, siteInfo.customerAccountId) &&
                Objects.equals(packCd, siteInfo.packCd) &&
                Objects.equals(packQty, siteInfo.packQty) &&
                Objects.equals(price, siteInfo.price) &&
                siteInfoDeltaType == siteInfo.siteInfoDeltaType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(catalogSiteDodaac, customerAccountId, packCd, packQty, price, siteInfoDeltaType);
    }
}
