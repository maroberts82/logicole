package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FacilityGrant extends PersistedEntity{

    public FacilityRef facilityRef = new FacilityRef();

    public String instrumentNumber;                         //     Instrument Number -- text; 25 chars
    public InstrumentTypeRef instrumentTypeCodeRef;         //     Instrument Type Code, -- Ref
    @LcJsonFormatDate
    public Date startDate;                                  //      Grant Start Date, - Date
    @LcJsonFormatDate
    public Date endDate;                                    //      Grant End Date, - Date
    @LcJsonFormatDate
    public Date actualTerminationDate;                      //        Grant Actual Termination Date

    public String grantorDistrict;                          //        Grantor District, -- Text
    public String grantorFirm;                              //        Grantor Firm
    public String grantorOption;                            //        Grantor Option
    public MonetaryValue annualCostAmt;                     //        Grant Annual Cost Amount
    public boolean isGranteeMaintained;                          //        Grant Maintenance Indicator, - Boolean; Y/N
    public GrantCapitalLeaseCriteriaRef capitalLeaseCriteriaRef;   // Grant capital lease criteria.
    public String  cancellationNotificationTx;              //        Grant Cancellation Notification, -- Text
    public boolean isParkingIncluded;                              //        Grant Parking Indicator, -- Boolean - Y/N
    public MainAccountCodeRef programFundCode;              //        Grant Program Fund Code, - FundCode Dropdown;

    public GrantAuthorityTypeRef authorityTypeRef;           //        Grant Authority Type Code
    public boolean isTenantImprovementAllowanceIncluded;                      //        Grant Tenant Improvement Allowance Indicator, -- Boolean ; Y/N
    public OrganizationCodeRef granteeOrganization;        //        Grantee Organization Code -- Organization Lookup
    public OrganizationCodeRef grantorOrganization;        //        Grantor Organization Code -- Organization Lookup
    public String grantExecutionAgent;

    public GrantStatusRef status;                             //        Active; only one active per Facility.

    public List<InstrumentAmendment> instrumentAmendmentList = new ArrayList<>();

    public List<FacilityLeaseCost> leaseCosts = new ArrayList<>();

}
