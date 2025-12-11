package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrSiteCustomer extends PersistedEntity {
    public String siteOrgId;
    public String siteName;
    public Integer custOrgSerial;
    public String customerOrgId;
    public String customerName;
    public String sosCd;
    public String sendItemCatalogEnabledFlag;
    public String sendEquipmentCatalogEnabledFlag;
    @LcJsonFormatDate
    public Date lastDmlssSyncDate;

    public Date ehrLastEquipmentSyncDate;
    public Date ehrLastItemSyncDate;
}
