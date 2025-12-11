package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.management.dropDownFeeders.EMedicalEquipmentLoanToIndividualStatus;
import logicole.common.datamodels.asset.management.dropDownFeeders.EMedicalEquipmentLoanToMilitaryServices;
import logicole.common.datamodels.asset.management.dropDownFeeders.EMedicalEquipmentLoanToContractType;
import logicole.common.datamodels.asset.management.dropDownFeeders.EMedicalEquipmentLoanToType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class MedicalEquipmentLoanToInformation {
    public String address1;
    public String address2;
    public String city;
    public String contractNumber;
    public String contractorCAGE;
    public String contractorDodaac;
    public String contractorDuns;
    public String contractorName;
    public String externalOrganizationName;
    public String firstName;
    public String lastName;
    public String poc;
    public String sponsorName;
    public String sponsorPhone;
    public String state;
    public String unit;
    public String workPhone;
    public String zip;

    @LcJsonFormatDate
    public Date contractEndDate;

    public EMedicalEquipmentLoanToContractType contractType;
    public EMedicalEquipmentLoanToIndividualStatus individualStatus;
    public EMedicalEquipmentLoanToMilitaryServices service;
    public EMedicalEquipmentLoanToType loanToType;
    public OrganizationRef loanToCustomerRef;
    public OrganizationRef loanToOrganizationRef;
    public PhoneNumber phoneNumber;

}
