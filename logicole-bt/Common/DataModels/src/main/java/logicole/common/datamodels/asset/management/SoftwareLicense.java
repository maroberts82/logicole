package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SoftwareLicense {
    public EMediumType medium; // collection or enum?
    public String controlNumber;
    public String location;
    public String licenseNumber;
    public Date acquisitionDate;
    public Date expirationDate;
    public Integer totalQuantity;
    public MonetaryValue cost;
    public List<LicenseRegistry> registryList = new ArrayList<>();
    public Integer quantityAvailable; // calculated value
}
