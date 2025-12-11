package logicole.common.datamodels.ehr.equipment;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemMasterSupplyItemPackaging {
    public String enterprisePackageIdentifier;

    @Size(max = 25)
    public String gtinUpn;

    @Size(max = 25)
    public String gtinUpn2;

    @JsonProperty(required = true)
    @Size(min = 2, max = 2)
    public String basePackCd;

    @Size(min = 2, max = 2)
    public String packCd;

    public Integer packQty;
}
