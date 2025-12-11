package logicole.servers.equipment.datamodel.dmlss;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.general.constants.DateAndTime;

import java.io.Serializable;
import java.util.Date;

public class DmlssSuggestedSource implements Serializable {
    private static final long serialVersionUID = 1L;
    public boolean creditCard;
    public boolean primarySource;
    public boolean soleSource;

    public String contract;
    public Float estimatedTransportationCost;
    public String pocEmail;
    public String pocFirstName;
    public String pocLastName;
    public String pocPhone1;
    public String pocPhone2;
    public String pocTitle;
    public String sourceName;
    public String supplierCatalogNumber;
    public String supplierCatalogReference;
    public String supplierAddress1;
    public String supplierAddress2;
    public String supplierCity;
    public String supplierState;
    public String supplierZip;
    public String supplierCountry;
    public String url;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.TECH_DATE_TIME_PATTERN)
    public Date contractExpDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.TECH_DATE_TIME_PATTERN)
    public Date supplierCatalogDate;
}
