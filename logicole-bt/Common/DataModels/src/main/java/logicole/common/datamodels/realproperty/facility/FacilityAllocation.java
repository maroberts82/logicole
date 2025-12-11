package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;

import java.util.ArrayList;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityAllocation extends PersistedEntity {
    public FacilityRef facilityRef = new FacilityRef();
    public OrganizationCodeRef userOrganizationRef = new OrganizationCodeRef();
    public MainAccountCodeRef sustainmentFundRef = new MainAccountCodeRef();
    public OrganizationCodeRef sustainmentOrgRef = new OrganizationCodeRef();
    public MainAccountCodeRef operationalFundRef = new MainAccountCodeRef();
    public OrganizationCodeRef operationalOrgRef = new OrganizationCodeRef();
    public String categoryCodeId;
    public Double sizeQty;
    public String sizeQtyUomCode;
    public String sharedUseType;
    public ReimbursableAgreementSupportRef reimbursableAgreementSupportRef = new ReimbursableAgreementSupportRef();
    public Integer dmlssAllocSerial;
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();

    public DmisIdRef dmisIdRef = new DmisIdRef();
}