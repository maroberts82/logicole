package logicole.common.datamodels.abi.delta;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GHXRecord {

    public Integer GHX_RECORD_ID;
    public Integer PROVIDER_ITEM_NUM;
    public Integer GHX_UNSPSC_CODE;
    public String GHX_ATTR_OTHER;
    public String GHX_ATTR_AGE;
    public String GHX_ATTR_GENDER;
    public String GHX_ATTR_WEIGHT;
    public String GHX_ATTR_PRIMARY_LWH;
    public String GHX_ATTR_SECOND_LWH;
    public String GHX_ATTR_STERILITY;
    public String GHX_ATTR_FLAVOR;
    public String GHX_ATTR_FRAGRANCE;
    public String GHX_ATTR_DIAMETER;
    public String GHX_ATTR_VOLUME;
    public String GHX_ATTR_HAZARDOUS;
    public String GHX_MFR_NAME;
    public String GHX_ATTR_TYPE;
    public String GHX_UOM1;
    public String LATEX_FLAG;
    public String GHX_ATTR_NOUN;
    public String HAZARD_CODE;
    public String GHX_UNSPSC_SEGMENT;
    public String GHX_UNSPSC_FAMILY;
    public String GHX_UNSPSC_CLASS;
    public String GHX_UNSPSC_COMMODITY;
    public String GHX_HCPCS_CODE;
    public String GHX_HCPCS_STATUS;
    public String GHXDESC_1;
    public String GHXDESC_2;
    public String GHXDESC_3;
    public String GHXDESC_FULL;
    public String MISC1;
    public String MISC2;
    public String GHX_QOE1;
    public String GHX_ATTR_COLOR;
    public String GHX_MFR_PART_NUM;
    public String GHX_ATTR_SIZE;
    //Array
    public String GHX_ATTR_PROPERTIES;
    public String GHX_ATTR_BRAND_NAME;
    public String GHX_ATTR_LOCATION;
    public String GHX_ATTR_COMPOSITION;

    @JsonProperty(value = "GHX_ATTR_LATEX/LATEX-FREE")
    public String LATEX_CODE;

    @JsonProperty(value = "GHX_ATTR_DISPOSABLE/REUSABLE")
    public String disposableReusable;


    public GHXRecord() {
    }
}
