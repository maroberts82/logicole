package logicole.common.datamodels.realproperty.address;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RealPropertyAddress {
    public String streetName;
    public String streetNumber;
    public String directionCode;
    public String streetTypeCode;
    public String addressTypeCode;
    public String unitNumber;
    public String addresseeTitleName;
    public AddressCity city = new AddressCity();
    public AddressState state = new AddressState();
    public AddressCountry country = new AddressCountry();
    public AddressCounty county = new AddressCounty();
    public String locationDirections;
    public String postalCode;
    public String primarySubdivisionCode;
}
