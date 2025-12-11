package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class SuggestedSource {
    public boolean creditCard;
    public boolean primarySource;
    public boolean soleSource;
    public String contract;
    public Attachment justificationLetter;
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
    public MonetaryValue estimatedTransportationCost;
    public String url;
    @LcJsonFormatDate
    public Date contractExpDate;
    @LcJsonFormatDate
    public Date supplierCatalogDate;
}
