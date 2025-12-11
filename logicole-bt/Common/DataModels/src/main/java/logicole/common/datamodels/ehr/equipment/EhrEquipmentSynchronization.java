package logicole.common.datamodels.ehr.equipment;


public class EhrEquipmentSynchronization {
    public String id;

    public String ehrSiteId;
    public String siteOrgId;
    public String siteName;
    public String ehrCustomerId;
    public String customerOrgId;
    public String customerName;

    public Boolean includeInFeed;

    public String enterpriseProductIdentifier;
    public String previousEnterpriseProductIdentifier;
    public String itemId;
    public String shortDescription;
    public String manufacturerPartNo;
    public String longDescription;
    public String equipmentDescription;
    public String manufacturer;
    public String controlNumber;
    public String serialNumber;
    public String modelNumber;
    public Boolean availableForService;

    public String equipmentRecordsId;

    public EhrEquipmentSynchronization() {

    }
}