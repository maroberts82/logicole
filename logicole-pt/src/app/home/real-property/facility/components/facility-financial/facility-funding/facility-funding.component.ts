import {Component, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {DatePipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {MainAccountCodeRef} from '../../../../models/main-account-code-ref.model';
import {OrganizationCodeRef} from '../../../../models/organization-code-ref.model';
import {UtilService} from '../../../../../../services/util.service';
import {FacilityFunding} from '../../../../models/facility-funding.model';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-funding',
  templateUrl: './facility-funding.component.html',
  styles: []
})
export class FacilityFundingComponent implements OnInit {

  public collapsed: boolean = false;
  public editingFunding: boolean = false;

  public facilityFundingEdit: FacilityFunding;
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              private datePipe: DatePipe,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private realPropertyLookupService: RealPropertyLookupService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_FINANCIAL_FUNDING_EDIT);
    this.facilityService.loadOrganizationCodes();
    this.facilityService.loadMainAccountCodes();
  }

  public editFacilityFundingInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityFundingEdit = new FacilityFunding(this.facilityService.selectedFacility);
    if (this.facilityService.selectedFacility.rpaPlacedInServiceDate) {
      this.facilityFundingEdit.rpaPlacedInServiceDate = new Date(this.facilityService.selectedFacility.rpaPlacedInServiceDate.toString());
    } else {
      this.facilityFundingEdit.rpaPlacedInServiceDate = null;
    }

    this.setEditing(true);
  }

  public saveFacilityFundingInfo(): void {
    if (this.isValid()) {
      this.facilityService.updateFacilityFunding(this.facilityFundingEdit).subscribe(facilityFunding => {
        this.setFacilityFunding(facilityFunding);
        this.notificationService.successMsg('Funding Information has been updated');
        this.setEditing(false);
      });
    }
  }

  private setFacilityFunding(facilityFunding: FacilityFunding): void {
    this.facilityService.selectedFacility.estimatedUsefulQty = facilityFunding.estimatedUsefulQty;
    this.facilityService.selectedFacility.replacementFundRef = facilityFunding.replacementFundRef;
    this.facilityService.selectedFacility.replacementFundingOrgRef = facilityFunding.replacementFundingOrgRef;
    this.facilityService.selectedFacility.modernizationFundRef = facilityFunding.modernizationFundRef;
    this.facilityService.selectedFacility.modernFundingOrgRef = facilityFunding.modernFundingOrgRef;
    this.facilityService.selectedFacility.financialReportingOrgRef = facilityFunding.financialReportingOrgRef;
    this.facilityService.selectedFacility.currentDepreciation = facilityFunding.currentDepreciation;
    this.facilityService.selectedFacility.totalDepreciation = facilityFunding.totalDepreciation;
    this.facilityService.selectedFacility.plantReplacementValue = facilityFunding.plantReplacementValue;
    this.facilityService.selectedFacility.annualOperatingCost = facilityFunding.annualOperatingCost;
    this.facilityService.selectedFacility.rpaPlacedInServiceDate = facilityFunding.rpaPlacedInServiceDate;
    this.facilityService.selectedFacility.hasCipPhase = facilityFunding.hasCipPhase;
  }

  public cancelEditFacilityFundingInfo(): void {
    this.setEditing(false);
  }

  public replacementFundingSourceChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.replacementFundRef)) {
      this.facilityFundingEdit.replacementFundRef = new MainAccountCodeRef();
    }
  }

  public replacementOrganizationChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.replacementFundingOrgRef)) {
      this.facilityFundingEdit.replacementFundingOrgRef = new OrganizationCodeRef();
    }
  }

  public modernizationFundingSourceChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.modernizationFundRef)) {
      this.facilityFundingEdit.modernizationFundRef = new MainAccountCodeRef();
    }
  }

  public modernOrganizationChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.modernFundingOrgRef)) {
      this.facilityFundingEdit.modernFundingOrgRef = new OrganizationCodeRef();
    }
  }

  public financialReportingOrganizationChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.financialReportingOrgRef)) {
      this.facilityFundingEdit.financialReportingOrgRef = new OrganizationCodeRef();
    }
  }

  private isValid(): boolean {
    /**
     let valid: boolean = false;
     if (!this.utilService.isNullOrEmpty(this.facilityFundingEdit.estimatedUsefulQty) && this.facilityFundingEdit.estimatedUsefulQty >= 0 &&
     !this.utilService.isNullOrEmpty(this.facilityFundingEdit.currentDepreciation) && this.facilityFundingEdit.currentDepreciation >= 0 &&
     !this.utilService.isNullOrEmpty(this.facilityFundingEdit.totalDepreciation) && this.facilityFundingEdit.totalDepreciation >= 0 &&
     !this.utilService.isNullOrEmpty(this.facilityFundingEdit.plantReplacementValue) && this.facilityFundingEdit.plantReplacementValue >= 0 &&
     !this.utilService.isNullOrEmpty(this.facilityFundingEdit.annualOperatingCost) && this.facilityFundingEdit.annualOperatingCost >= 0 &&
     this.selectedReplacementOrganizationCode &&
     this.selectedReportingOrganizationCode &&
     this.selectedReplacementFundCode &&
     this.selectedModernizationFundCode &&
     this.selectedModernOrganizationCode &&
     this.isDateValid(this.facilityFundingEdit.rpaPlacedInServiceDate)) {
      valid = true;
    } else {
      if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.estimatedUsefulQty) || this.facilityFundingEdit.estimatedUsefulQty < 0) {
        this.notificationService.errorMsg('Please enter a valid Estimated Useful Quantity');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.currentDepreciation) || this.facilityFundingEdit.currentDepreciation < 0) {
        this.notificationService.errorMsg('Please enter a valid Current Depreciation Value');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.totalDepreciation) || this.facilityFundingEdit.totalDepreciation < 0) {
        this.notificationService.errorMsg('Please enter a valid Total Depreciation Cost');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.plantReplacementValue) || this.facilityFundingEdit.plantReplacementValue < 0) {
        this.notificationService.errorMsg('Please enter a valid Plant Replacement Value');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.annualOperatingCost) || this.facilityFundingEdit.annualOperatingCost < 0) {
        this.notificationService.errorMsg('Please enter a valid Annual Operating Cost');
      } else if (!this.isDateValid(this.facilityFundingEdit.rpaPlacedInServiceDate)) {
        this.notificationService.errorMsg('Please enter a valid Placed In Service Date');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.replacementFundRef)) {
        this.notificationService.errorMsg('Please select a Replacement Program Fund');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.replacementFundingOrgRef)) {
        this.notificationService.errorMsg('Please select a Replacement Program Organization');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.modernizationFundRef)) {
        this.notificationService.errorMsg('Please select a Restoration and Modernization Program Fund');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.modernFundingOrgRef)) {
        this.notificationService.errorMsg('Please select a Restoration and Modernization Organization');
      } else if (this.utilService.isNullOrEmpty(this.facilityFundingEdit.financialReportingOrgRef)) {
        this.notificationService.errorMsg('Please select a Financial Reporting Organization');
      } else {
        this.notificationService.errorMsg('Acquisition information is incomplete');
      }
    }
     **/
    return true;
  }

  private isDateValid(dateValue?): boolean {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  public setPlacedInServiceDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.facilityFundingEdit.rpaPlacedInServiceDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.facilityFundingEdit.rpaPlacedInServiceDate = null;
    }
  }

  public compareMainAccountCodeRefById(mac1: MainAccountCodeRef, mac2: MainAccountCodeRef) {
    return mac1 && mac2 ? mac1.id === mac2.id : mac1 === mac2;
  }

  public compareOrganizationCodeRefById(org1: OrganizationCodeRef, org2: OrganizationCodeRef) {
    return org1 && org2 ? org1.id === org2.id : org1 === org2;
  }

  public isDifferencesWithRpim(facilityToCompare) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.isDifferenceWithRpimAnnualOperatingCostAmount(facilityToCompare.annualOperatingCost)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimFinancialReportingOrganizationCode(facilityToCompare.financialReportingOrgRef.code)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAnnualOperatingCostAmount(amount) {
    let isDifference = false;
    if (this.facilityService.rpimAsset && this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount)) {
        isDifference = true;
      } else {
        const rpimAmount: number = parseFloat(this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount);
        if (!isNaN(rpimAmount) && rpimAmount !== amount) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimFinancialReportingOrganizationCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaFinancialReportingOrganizationCode, code);
    }
    return isDifference;
  }

  public hasRPIRDataToShow() {
    let hasData = false;
    if (this.facilityService.rpimAsset.realPropertyUniqueIdentifier && this.facilityService.rpimAsset) {
      if (this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount ||
        this.facilityService.rpimAsset.rpaFinancialReportingOrganizationCode) {
        hasData = true;
      } else if (!this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount &&
        !this.facilityService.rpimAsset.rpaFinancialReportingOrganizationCode) {
        hasData = false;
      }
    }
    return hasData;
  }

  public setFinancialReportingOrgByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.facilityService.organizationCodeRefs.length; i++) {
        if (this.facilityService.organizationCodeRefs[i].code === code) {
          this.facilityFundingEdit.financialReportingOrgRef = this.facilityService.organizationCodeRefs[i];
          break;
        }
      }
    }
  }

  public getAnnualOperatingCostAmountFromRPIR(): number {
    if (this.facilityService.rpimAsset && this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount)) {
        return 0;
      } else {
        return this.facilityService.getCostAmount(this.facilityService.rpimAsset.rpaAnnualOperatingCostAmount);
      }
    } else {
      return 0;
    }
  }

  private setEditing(isEditing: boolean): void {
    this.editingFunding = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
