package logicole.common.datamodels.finance.fundingsource;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class SLOA {
    public String activity;
    public String agencyAccountingId;
    public String agencyDisbursingId;
    public String availabilityType;
    public String budgetAllotmentLineItemId;
    public String budgetLineItemId;
    public String budgetActivity;
    public String budgetSubActivity;
    public String businessEventType;
    public String costCenter;
    public String costElement;
    public String departmentRegular;
    public String departmentTransfer;
    public String functionalArea;
    public String fundingCenter;
    public String mainAccountCode;
    public String mainAccountType;
    public String objectClass;
    public String programYear;
    public String projectIdentifier;
    public String fundingCreationSource;
    public String reimbursable;
    public String subAccount;
    public String subAllocationHolder;
    public String subClass;
    public String workOrderId;
    public String fundCode;

    @JsonIgnore
    @BsonIgnore
    public void setProperty(String fieldName, Object value) throws NoSuchFieldException, IllegalAccessException {

        switch (fieldName) {
            case "activity":
                this.activity = value.toString();
                break;
            case "agencyAccountingId":
                this.agencyAccountingId = value.toString();
                break;
            case "agencyDisbursingId":
                this.agencyDisbursingId = value.toString();
                break;
            case "availabilityType":
                this.availabilityType = value.toString();
                break;
            case "budgetAllotmentLineItemId":
                this.budgetAllotmentLineItemId = value.toString();
                break;
            case "budgetLineItemId":
                this.budgetLineItemId = value.toString();
                break;
            case "budgetActivity":
                this.budgetActivity = value.toString();
                break;
            case "budgetSubActivity":
                this.budgetSubActivity = value.toString();
                break;
            case "businessEventType":
                this.businessEventType = value.toString();
                break;
            case "costCenter":
                this.costCenter = value.toString();
                break;
            case "costElement":
                this.costElement = value.toString();
                break;
            case "departmentRegular":
                this.departmentRegular = value.toString();
                break;
            case "departmentTransfer":
                this.departmentTransfer = value.toString();
                break;
            case "functionalArea":
                this.functionalArea = value.toString();
                break;
            case "fundingCenter":
                this.fundingCenter = value.toString();
                break;
            case "mainAccountCode":
                this.mainAccountCode = value.toString();
                break;
            case "mainAccountType":
                this.mainAccountType = value.toString();
                break;
            case "objectClass":
                this.objectClass = value.toString();
                break;
            case "programYear":
                this.programYear = value.toString();
                break;
            case "projectIdentifier":
                this.projectIdentifier = value.toString();
                break;
            case "fundingCreationSource":
                this.fundingCreationSource = value.toString();
                break;
            case "reimbursable":
                this.reimbursable = value.toString();
                break;
            case "subAccount":
                this.subAccount = value.toString();
                break;
            case "subAllocationHolder":
                this.subAllocationHolder = value.toString();
                break;
            case "subClass":
                this.subClass = value.toString();
                break;
            case "workOrderId":
                this.workOrderId = value.toString();
                break;
            case "fundCode":
                this.fundCode = value.toString();
                break;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SLOA sloa = (SLOA) o;
        return Objects.equals(activity, sloa.activity) && Objects.equals(agencyAccountingId, sloa.agencyAccountingId) && Objects.equals(agencyDisbursingId, sloa.agencyDisbursingId) && Objects.equals(availabilityType, sloa.availabilityType) && Objects.equals(budgetAllotmentLineItemId, sloa.budgetAllotmentLineItemId) && Objects.equals(budgetLineItemId, sloa.budgetLineItemId) && Objects.equals(budgetActivity, sloa.budgetActivity) && Objects.equals(budgetSubActivity, sloa.budgetSubActivity) && Objects.equals(businessEventType, sloa.businessEventType) && Objects.equals(costCenter, sloa.costCenter) && Objects.equals(costElement, sloa.costElement) && Objects.equals(departmentRegular, sloa.departmentRegular) && Objects.equals(departmentTransfer, sloa.departmentTransfer) && Objects.equals(functionalArea, sloa.functionalArea) && Objects.equals(fundingCenter, sloa.fundingCenter) && Objects.equals(mainAccountCode, sloa.mainAccountCode) && Objects.equals(mainAccountType, sloa.mainAccountType) && Objects.equals(objectClass, sloa.objectClass) && Objects.equals(programYear, sloa.programYear) && Objects.equals(projectIdentifier, sloa.projectIdentifier) && Objects.equals(fundingCreationSource, sloa.fundingCreationSource) && Objects.equals(reimbursable, sloa.reimbursable) && Objects.equals(subAccount, sloa.subAccount) && Objects.equals(subAllocationHolder, sloa.subAllocationHolder) && Objects.equals(subClass, sloa.subClass) && Objects.equals(workOrderId, sloa.workOrderId) && Objects.equals(fundCode, sloa.fundCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(activity, agencyAccountingId, agencyDisbursingId, availabilityType, budgetAllotmentLineItemId, budgetLineItemId, budgetActivity, budgetSubActivity, businessEventType, costCenter, costElement, departmentRegular, departmentTransfer, functionalArea, fundingCenter, mainAccountCode, mainAccountType, objectClass, programYear, projectIdentifier, fundingCreationSource, reimbursable, subAccount, subAllocationHolder, subClass, workOrderId, fundCode);
    }
}
