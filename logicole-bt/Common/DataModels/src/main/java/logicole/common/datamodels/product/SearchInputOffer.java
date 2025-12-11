package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchInputOffer {
    public String searchText;
    public String criteria;
    public String projection;
    public Integer limit;
    public String buyerId;
}
