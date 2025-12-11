package logicole.common.datamodels.ehr.equipment;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.*;
import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemMasterSupplyCatalogItem {
    @JsonProperty(required = true)
    @Size(min = 3, max = 32)
    public String itemId;

    @JsonProperty(required = true)
    @Size(min = 3, max = 32)
    public String previousItemId;

    @JsonProperty(required = true)
    @Size(max = 255)
    public String longDescription;

    @JsonProperty(required = true)
    @Size(max = 40)
    public String shortDescription;

    @JsonProperty(required = true)
    @Size(max = 40)
    public String manufacturer;

    @JsonProperty(required = true)
    @Size(max = 32)
    public String manufacturerPartNo;

    public EItemMasterSupplyItemDeltaType deltaType;

    public Boolean implant;

    public Boolean latexInd;

    @Size(max = 5)
    public String hcpcsCode;

    @Size(max = 8)
    public String unspscCode;

    @JsonProperty(required = true)
    public List<ItemMasterSupplyItemPackaging> packaging = new ArrayList<>();

    public List<ItemMasterSupplyItemSiteInfo> siteInfoList = new ArrayList<>();


}
