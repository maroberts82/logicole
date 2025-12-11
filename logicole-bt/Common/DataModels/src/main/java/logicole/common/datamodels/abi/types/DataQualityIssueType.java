package logicole.common.datamodels.abi.types;

public class DataQualityIssueType {
    public boolean dataQualityIssuesWereFound;
    public boolean abiMmcMismatch;
    public boolean enterprisePackagingIdentifierNotUnique;
    public boolean enterpriseProductIdentifierNotUnique;
    public boolean ndcNot11Digits;
    public boolean differentPackQuantitiesForNsn;
    public boolean missingEnterprisePackageId;
    public boolean missingEnterpriseProductId;
    public boolean missingUnspsc;
    public boolean missingShortDescription;
    public boolean missingLongDescription;
    public boolean missingCommodityType;
    public boolean missingManufacturerName;
    public boolean missingProductNoun;
    public boolean missingProductType;
    public boolean noPackagingRecord;
    public boolean invalidPackageUnit;
    public boolean invalidPackQuantity;
    public boolean gtinNot14Digits;
    public boolean nsnNot13Digits;
    public boolean invalidEnterpriseProductIdentifierType;
}
