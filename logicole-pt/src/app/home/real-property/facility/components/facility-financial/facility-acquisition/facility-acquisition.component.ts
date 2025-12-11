import {Component, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {NotificationService} from '@lc-services/*';
import {DatePipe} from '@angular/common';
import {MainAccountCodeRef} from '../../../../models/main-account-code-ref.model';
import {OrganizationCodeRef} from '../../../../models/organization-code-ref.model';
import {FacilityAcquisition} from '../../../../models/facility-acquisition.model';
import {UtilService} from '../../../../../../services/util.service';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {ContentConstants, ElementConstants} from '../../../../../../constants';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-acquisition',
  templateUrl: './facility-acquisition.component.html',
  styles: []
})
export class FacilityAcquisitionComponent implements OnInit {

  public collapsed: boolean = false;
  public editingAcquisition: boolean = false;

  public facilityAcquisitionEdit: FacilityAcquisition;
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              private datePipe: DatePipe,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_FINANCIAL_ACQUISITION_EDIT);
    this.facilityService.loadOrganizationCodes();
    this.facilityService.loadMainAccountCodes();
  }


  public editFacilityAcquisitionInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityAcquisitionEdit = new FacilityAcquisition(this.facilityService.selectedFacility);
    if (this.facilityService.selectedFacility.acquisitionDate) {
      this.facilityAcquisitionEdit.acquisitionDate = new Date(this.facilityService.selectedFacility.acquisitionDate.toString());
    } else {
      this.facilityAcquisitionEdit.acquisitionDate = null;
    }

    this.setEditing(true);
  }

  public saveFacilityAcquisitionInfo(): void {
    if (this.isValid()) {
      this.facilityService.updateFacilityAcquisition(this.facilityAcquisitionEdit).subscribe(facilityAcquisition => {
        this.setFacilityAcquisition(facilityAcquisition);
        this.notificationService.successMsg('Acquisition Information has been updated');
        this.setEditing(false);
      });
    }
  }

  private setFacilityAcquisition(facilityAcquisition: FacilityAcquisition): void {
    this.facilityService.selectedFacility.acquisitionBasicCost = facilityAcquisition.acquisitionBasicCost;
    this.facilityService.selectedFacility.acquisitionCost = facilityAcquisition.acquisitionCost;
    this.facilityService.selectedFacility.acquisitionFundingOrgRef = facilityAcquisition.acquisitionFundingOrgRef;
    this.facilityService.selectedFacility.acquisitionFundRef = facilityAcquisition.acquisitionFundRef;
    this.facilityService.selectedFacility.acquisitionRecordedCost = facilityAcquisition.acquisitionRecordedCost;
    this.facilityService.selectedFacility.acquisitionDate = facilityAcquisition.acquisitionDate;
  }

  public cancelEditFacilityAcquisitionInfo(): void {
    this.setEditing(false);
  }

  public acquisitionFundingSourceChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionFundRef)) {
      this.facilityAcquisitionEdit.acquisitionFundRef = new MainAccountCodeRef();
    }
  }

  public acquisitionOrganizationChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionFundingOrgRef)) {
      this.facilityAcquisitionEdit.acquisitionFundingOrgRef = new OrganizationCodeRef();
    }
  }

  private isValid(): boolean {
    /**
     let valid: boolean = false;
     if (!this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionBasicCost) && this.facilityAcquisitionEdit.acquisitionBasicCost >= 0 &&
     !this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionCost) && this.facilityAcquisitionEdit.acquisitionCost >= 0 &&
     this.selectedAcquisitionFundCode &&
     this.selectedAcquisitionOrganizationCode &&
     this.isDateValid(this.facilityAcquisitionEdit.acquisitionDate)) {
      valid = true;
    } else {
      if (this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionBasicCost) || this.facilityAcquisitionEdit.acquisitionBasicCost < 0) {
        this.notificationService.errorMsg('Please enter a valid Acquisition Basic Cost');
      } else if (this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionCost) || this.facilityAcquisitionEdit.acquisitionCost < 0) {
        this.notificationService.errorMsg('Please enter a valid Acquisition Cost');
      } else if (!this.isDateValid(this.facilityAcquisitionEdit.acquisitionDate)) {
        this.notificationService.errorMsg('Please enter a valid Acquisition Date');
      } else if (this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionFundingOrgRef)) {
        this.notificationService.errorMsg('Please select an Acquisition Organization');
      } else if (this.utilService.isNullOrEmpty(this.facilityAcquisitionEdit.acquisitionFundRef)) {
        this.notificationService.errorMsg('Please select an Acquisition Fund Source');
      } else {
        this.notificationService.errorMsg('Acquisition information is incomplete');
      }
    }**/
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

  public setAcquisitionDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.facilityAcquisitionEdit.acquisitionDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.facilityAcquisitionEdit.acquisitionDate = null;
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
      if (this.isDifferenceWithRpimAcquisitionBasicCostAmount(facilityToCompare.acquisitionBasicCost)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAcquisitionCostAmount(facilityToCompare.acquisitionCost)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAcquisitionOriginalAssetRecordedCostAmount(facilityToCompare.acquisitionRecordedCost)) {
        isDifference = true;
      }
      if (facilityToCompare.acquisitionFundRef !== null && facilityToCompare.acquisitionFundRef.code !== null &&
        this.isDifferenceWithRpimAcquisitionFundSourceCode(facilityToCompare.acquisitionFundRef.code)) {
        isDifference = true;
      }
      if (!(facilityToCompare.acquisitionFundRef === null && this.facilityService.rpimAcquisition.acquisitionFundSourceCode === '')) {
        isDifference = true;
      }
      // if (this.isDifferenceWithRpimAcquisitionMethodName(facilityToCompare.acquisitionFundRef.name)) {
      //   isDifference = true;
      // }
      if (facilityToCompare.acquisitionFundingOrgRef !== null && facilityToCompare.acquisitionFundingOrgRef.code !== null &&
        this.isDifferenceWithRpimAcquisitionOrganizationCode(facilityToCompare.acquisitionFundingOrgRef.code)) {
        isDifference = true;
      }
      if (!(facilityToCompare.acquisitionFundingOrgRef === null && this.facilityService.rpimAcquisition.acquisitionOrganizationCode === '')) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAcquisitionDate(facilityToCompare.acquisitionDate)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionBasicCostAmount(amount) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionBasicCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionBasicCostAmount)) {
        isDifference = true;
      } else {
        const rpimAmount: number = parseFloat(this.facilityService.rpimAcquisition.acquisitionBasicCostAmount);
        if (!isNaN(rpimAmount) && rpimAmount !== amount) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionCostAmount(amount) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionCostAmount)) {
        isDifference = true;
      } else {
        const rpimAmount: number = parseFloat(this.facilityService.rpimAcquisition.acquisitionCostAmount);
        if (!isNaN(rpimAmount) && rpimAmount !== amount) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionOriginalAssetRecordedCostAmount(amount) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount)) {
        isDifference = true;
      } else {
        const rpimAmount: number = parseFloat(this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount);
        if (!isNaN(rpimAmount) && rpimAmount !== amount) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionFundSourceCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAcquisition.acquisitionFundSourceCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionMethodName(name) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAcquisition.acquisitionMethodName, name);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionOrganizationCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAcquisition.acquisitionOrganizationCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAcquisitionDate(date) {
    let isDifference = false;
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionDate) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionDate)) {
        isDifference = true;
      } else if (date) {
        const rpimDate = this.datePipe.transform(this.facilityService.rpimAcquisition.acquisitionDate, ContentConstants.FORMAT_DATE);
        const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
        if (rpimDate !== currDate) {
          isDifference = true;
        }
      } else if (this.facilityService.rpimAcquisition.acquisitionDate === '' && date !== undefined && date !== null && date !== '') {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public hasRPIRDataToShow() {
    let hasData = false;
    if (this.facilityService.rpimAsset.realPropertyUniqueIdentifier && this.facilityService.rpimAcquisition) {
      if (this.facilityService.rpimAcquisition.acquisitionBasicCostAmount ||
        this.facilityService.rpimAcquisition.acquisitionCostAmount ||
        this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount ||
        this.facilityService.rpimAcquisition.acquisitionMethodName ||
        this.facilityService.rpimAcquisition.acquisitionOrganizationName ||
        this.facilityService.rpimAcquisition.acquisitionDate) {
        hasData = true;
      } else if (!this.facilityService.rpimAcquisition.acquisitionBasicCostAmount &&
        !this.facilityService.rpimAcquisition.acquisitionCostAmount &&
        !this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount &&
        !this.facilityService.rpimAcquisition.acquisitionMethodName &&
        !this.facilityService.rpimAcquisition.acquisitionOrganizationName &&
        !this.facilityService.rpimAcquisition.acquisitionDate) {
        hasData = false;
      }
    }
    return hasData;
  }

  public getAcquisitionBasicCostAmountFromRPIR(): number {
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionBasicCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionBasicCostAmount)) {
        return 0;
      } else {
        return this.facilityService.getCostAmount(this.facilityService.rpimAcquisition.acquisitionBasicCostAmount);
      }
    } else {
      return 0;
    }
  }

  public getAcquisitionCostAmountFromRPIR(): number {
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionCostAmount)) {
        return 0;
      } else {
        return this.facilityService.getCostAmount(this.facilityService.rpimAcquisition.acquisitionCostAmount);
      }
    } else {
      return 0;
    }
  }

  public getOriginalAssetRecordedCostAmountFromRPIR(): number {
    if (this.facilityService.rpimAcquisition && this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount)) {
        return 0;
      } else {
        return this.facilityService.getCostAmount(this.facilityService.rpimAcquisition.acquisitionOriginalAssetRecordedCostAmount);
      }
    } else {
      return 0;
    }
  }

  public setFundSourceByName(name) {
    if (name !== undefined && name !== null) {
      this.facilityAcquisitionEdit.acquisitionFundRef = null;
      for (let i: number = 0; i < this.facilityService.mainAccountCodeRefs.length; i++) {
        if (this.facilityService.mainAccountCodeRefs[i].name === name) {
          this.facilityAcquisitionEdit.acquisitionFundRef = this.facilityService.mainAccountCodeRefs[i];
          break;
        }
      }
    }
  }

  public setFundSourceByCode(code) {
    if (code !== undefined && code !== null) {
      this.facilityAcquisitionEdit.acquisitionFundRef = null;
      for (let i: number = 0; i < this.facilityService.mainAccountCodeRefs.length; i++) {
        if (this.facilityService.mainAccountCodeRefs[i].code === code) {
          this.facilityAcquisitionEdit.acquisitionFundRef = this.facilityService.mainAccountCodeRefs[i];
          break;
        }
      }
    }
  }

  public setOrganizationByCode(code) {
    if (code !== undefined && code !== null) {
      this.facilityAcquisitionEdit.acquisitionFundingOrgRef = null;
      for (let i: number = 0; i < this.facilityService.organizationCodeRefs.length; i++) {
        if (this.facilityService.organizationCodeRefs[i].code === code) {
          this.facilityAcquisitionEdit.acquisitionFundingOrgRef = this.facilityService.organizationCodeRefs[i];
          break;
        }
      }
    }
  }

  public setFacilityAcquisitionDateToRpir(): void {
    if (this.facilityService.rpimAcquisition.acquisitionDate) {
      const setDate = new Date(this.datePipe.transform(this.facilityService.rpimAcquisition.acquisitionDate, 'MM/dd/yyyy'));
      if (this.isDateValid(setDate)) {
        this.facilityAcquisitionEdit.acquisitionDate = setDate;
      } else {
        this.facilityAcquisitionEdit.acquisitionDate = null;
      }
    } else if (this.facilityService.rpimAcquisition.acquisitionDate === undefined || this.facilityService.rpimAcquisition.acquisitionDate === null ||
      this.facilityService.rpimAcquisition.acquisitionDate === '') {
      this.facilityAcquisitionEdit.acquisitionDate = null;
    }
  }

  private isRpirNotNullButValueNull(rpirValue: string, entryValue: string) {
    let isDifference = false;
    if (rpirValue !== '' && (entryValue === undefined || entryValue === null)) {
      isDifference = true;
    }
    return isDifference;
  }

  private isRpirNullButValueNotNull(rpirValue: string, entryValue: string) {
    let isDifference = false;
    if (rpirValue === '' && entryValue !== undefined && entryValue !== null && entryValue !== '') {
      isDifference = true;
    }
    return isDifference;
  }

  private setEditing(isEditing: boolean): void {
    this.editingAcquisition = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
