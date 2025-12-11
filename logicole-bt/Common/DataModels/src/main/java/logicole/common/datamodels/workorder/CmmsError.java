package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsError extends PersistedEntity {
    @LcJsonFormatDate
    public Date actionDate;
    public ECmmsActionType eCmmsActionType;
    public String workOrderId;
    public String workOrderNumber;
    public String externalWorkOrderId;
    public CmmsErrorTypeRef cmmsErrorTypeRef;
    public FacilityRef facilityRef;
    public SiteRef siteRef;
    public OrganizationRef managedByOrganizationRef;
    public CurrentUserBtRef deletedByUserRef;
    public Date deletedDate;
}
