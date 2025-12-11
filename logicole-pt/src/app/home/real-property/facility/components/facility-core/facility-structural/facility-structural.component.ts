import {Component, Input, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityStructural} from '../../../../models/facility-structural.model';
import {ConstructionMaterialRef} from '../../../../models/construction-material-ref.model';
import {ConstructionTypeRef} from '../../../../models/construction-type-ref.model';
import {HistoricStatusRef} from '../../../../models/historic-status-ref.model';
import {AdaComplianceRef} from '../../../../models/ada-compliance-ref.model';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {DatePipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-structural',
  templateUrl: './facility-structural.component.html',
  styles: []
})
export class FacilityStructuralComponent implements OnInit {

  @Input() public newFacility: boolean = false;

  public collapsed: boolean = false;
  public editingStructural: boolean = false;

  public facilityStructuralEdit: FacilityStructural;

  public constructionMaterialRefs: ConstructionMaterialRef[] = [];
  public constructionTypeRefs: ConstructionTypeRef[] = [];
  public historicStatusRefs: HistoricStatusRef[] = [];
  public adaComplianceRefs: AdaComplianceRef[] = [];
  public loadingConstructionMaterialRefs: boolean = false;
  public loadingConstructionTypeRefs: boolean = false;
  public loadingHistoricStatusRefs: boolean = false;
  public loadingAdaComplianceRefs: boolean = false;
  public canEdit: boolean = false;

  private NOT_EVALUATED_CODE: string = 'NEV';

  constructor(public facilityService: FacilityService, private datePipe: DatePipe,
              private notificationService: NotificationService,
              private realPropertyLookupService: RealPropertyLookupService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_STRUCTURAL_EDIT);
    this.loadConstructionMaterialRefs();
    this.loadConstructionTypeRefs();
    this.loadHistoricStatusRefs();
    this.loadAdaComplianceRefs();
    if (this.newFacility) {
      this.facilityStructuralEdit = new FacilityStructural();
    }
  }

  public getFacilityStructuralEdit() {
    return this.facilityStructuralEdit;
  }

  private loadConstructionMaterialRefs(): void {
    this.loadingConstructionMaterialRefs = true;
    this.realPropertyLookupService.getConstructionMaterialRefs().subscribe(refs => {
      this.constructionMaterialRefs = this.utilService.sortByName(refs, 'code')
        .map(materialRef => this.mapConstructionMaterialDisplayText(materialRef));
      this.loadingConstructionMaterialRefs = false;
    });
  }

  private loadConstructionTypeRefs(): void {
    this.loadingConstructionTypeRefs = true;
    this.realPropertyLookupService.getConstructionTypeRefs().subscribe(refs => {
      this.constructionTypeRefs = this.utilService.sortByName(refs, 'name');
      this.loadingConstructionTypeRefs = false;
    });
  }

  private loadHistoricStatusRefs(): void {
    this.loadingHistoricStatusRefs = true;
    this.realPropertyLookupService.getHistoricStatusCodeRefs().subscribe(refs => {
      this.historicStatusRefs = this.utilService.sortByName(refs, 'code')
        .map(statusRef => this.mapHistoryStatusDisplayText(statusRef));
      this.loadingHistoricStatusRefs = false;
    });
  }

  private loadAdaComplianceRefs(): void {
    this.loadingAdaComplianceRefs = true;
    this.realPropertyLookupService.getAdaComplianceCodeRefs().subscribe(refs => {
      this.adaComplianceRefs = this.utilService.sortByName(refs, 'code')
        .map(complianceRef => this.mapAdaCompliaceDisplayText(complianceRef));
      this.loadingAdaComplianceRefs = false;
    });
  }

  public editFacilityStructuralInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityStructuralEdit = new FacilityStructural(this.facilityService.selectedFacility);
    this.setDropdownDisplayTextForSelections();
    this.setEditing(true);
  }

  public saveFacilityStructuralInfo(): void {
    if (this.isValid()) {
      this.facilityService.updateFacilityStructural(this.facilityStructuralEdit).subscribe(facilityStructural => {
        this.setFacilityStructural(facilityStructural);
        this.notificationService.successMsg('Structural Information has been updated');
        this.setEditing(false);

        // refresh Facility Summaries list - since Construction Type could be changed
        this.facilityService.refreshFacilityManagementDataRequired$.next(true);
      });
    }
  }

  private setFacilityStructural(facilityStructural: FacilityStructural) {
    this.facilityService.selectedFacility.rpaConstructMaterialRef = facilityStructural.rpaConstructMaterialRef;
    this.facilityService.selectedFacility.constructionTypeRef = facilityStructural.constructionTypeRef;
    this.facilityService.selectedFacility.floorsAboveGroundQty = facilityStructural.floorsAboveGroundQty;
    this.facilityService.selectedFacility.floorsBelowGroundQty = facilityStructural.floorsBelowGroundQty;
    this.facilityService.selectedFacility.rpaHistoricStatusDate = facilityStructural.rpaHistoricStatusDate;
    this.facilityService.selectedFacility.rpaHistoricStatusRef = facilityStructural.rpaHistoricStatusRef;
    this.facilityService.selectedFacility.adaComplianceRef = facilityStructural.adaComplianceRef;
    this.facilityService.selectedFacility.isHandicappedAccessible = facilityStructural.isHandicappedAccessible;
  }

  public cancelEditFacilityStructuralInfo(): void {
    this.setEditing(false);
  }

  public constructionMaterialChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.rpaConstructMaterialRef)) {
      this.facilityStructuralEdit.rpaConstructMaterialRef = new ConstructionMaterialRef();
    }
  }

  public constructionTypeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.constructionTypeRef)) {
      this.facilityStructuralEdit.constructionTypeRef = new ConstructionTypeRef();
    }
  }

  public historicStatusChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.rpaHistoricStatusRef)) {
      this.facilityStructuralEdit.rpaHistoricStatusRef = new HistoricStatusRef();
    }
  }

  public adaComplianceCodeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.adaComplianceRef)) {
      this.facilityStructuralEdit.adaComplianceRef = new AdaComplianceRef();
    }
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if ((!this.utilService.isNullOrEmpty(this.facilityStructuralEdit.rpaHistoricStatusRef.code) && (this.facilityStructuralEdit.rpaHistoricStatusRef.code !== this.NOT_EVALUATED_CODE))
      && (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.rpaHistoricStatusDate))) {
      this.notificationService.errorMsg('If an Historic Status code (other than NEV) is provided then an Historic Status Date is required');
      valid = false;
    }

    if ((!this.utilService.isNullOrEmpty(this.facilityStructuralEdit.rpaHistoricStatusDate)) &&
      (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.rpaHistoricStatusRef.code) || (this.facilityStructuralEdit.rpaHistoricStatusRef.code === this.NOT_EVALUATED_CODE))) {
      this.notificationService.errorMsg('If an Historic Status Date is provided then an Historic Status code (other than NEV) is required');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.floorsAboveGroundQty) || (this.facilityStructuralEdit.floorsAboveGroundQty < 0)) {
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.facilityStructuralEdit.floorsBelowGroundQty) || (this.facilityStructuralEdit.floorsBelowGroundQty < 0)) {
      valid = false;
    }

    return valid;
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  public setHistoricStatusDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.facilityStructuralEdit.rpaHistoricStatusDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.facilityStructuralEdit.rpaHistoricStatusDate = null;
    }
  }

  public isDifferencesWithRpim(facilityToCompare) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.isDifferenceWithRpimHistoricStatusCode(facilityToCompare.rpaHistoricStatusRef.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimHistoricStatusDate(facilityToCompare.rpaHistoricStatusDate)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimHistoricStatusCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaHistoricStatusCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimHistoricStatusDate(date) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.facilityService.rpimAsset.rpaHistoricStatusDate && this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaHistoricStatusDate)) {
        isDifference = true;
      } else if (this.facilityService.rpimAsset.rpaHistoricStatusDate && date) {
        const rpimDate = this.datePipe.transform(this.facilityService.rpimAsset.rpaHistoricStatusDate, ContentConstants.FORMAT_DATE);
        const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
        if (rpimDate !== currDate) {
          isDifference = true;
        }
      } else if (this.facilityService.rpimAsset.rpaHistoricStatusDate !== '' && (date === undefined || date === null)) {
        isDifference = true;
      } else if (this.facilityService.rpimAsset.rpaHistoricStatusDate === '' && date !== undefined && date !== null && date !== '') {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public setFacilityHistoricStatusDateToRpir(): void {
    if (this.facilityService.rpimAsset.rpaHistoricStatusDate) {
      const setDate = new Date(this.datePipe.transform(this.facilityService.rpimAsset.rpaHistoricStatusDate, 'MM/dd/yyyy'));
      if (this.isDateValid(setDate)) {
        this.facilityStructuralEdit.rpaHistoricStatusDate = setDate;
      } else {
        this.facilityStructuralEdit.rpaHistoricStatusDate = null;
      }
    } else if (this.facilityService.rpimAsset.rpaHistoricStatusDate === undefined || this.facilityService.rpimAsset.rpaHistoricStatusDate === null ||
      this.facilityService.rpimAsset.rpaHistoricStatusDate === '') {
      this.facilityStructuralEdit.rpaHistoricStatusDate = null;
    }
  }

  private isDateValid(dateValue?) {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  public setHistoricStatusByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.historicStatusRefs.length; i++) {
        if (this.historicStatusRefs[i].code === code) {
          this.facilityStructuralEdit.rpaHistoricStatusRef = this.historicStatusRefs[i];
          break;
        }
      }
    }
  }

  private setEditing(isEditing: boolean): void {
    this.editingStructural = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private mapConstructionMaterialDisplayText(materialRef: ConstructionMaterialRef) {
    return {
      ...materialRef,
      displayText: `${materialRef.code} - ${materialRef.title}`
    };
  }

  private mapHistoryStatusDisplayText(statusRef: HistoricStatusRef) {
    return {
      ...statusRef,
      displayText: `${statusRef.code} - ${statusRef.title}`
    };
  }

  private mapAdaCompliaceDisplayText(complianceRef: AdaComplianceRef) {
    return {
      ...complianceRef,
      displayText: `${complianceRef.code} - ${complianceRef.description}`
    };
  }

  private setDropdownDisplayTextForSelections(): void {
    this.facilityStructuralEdit.rpaConstructMaterialRef = this.mapConstructionMaterialDisplayText(this.facilityStructuralEdit.rpaConstructMaterialRef);
    this.facilityStructuralEdit.rpaHistoricStatusRef = this.mapHistoryStatusDisplayText(this.facilityStructuralEdit.rpaHistoricStatusRef);
    this.facilityStructuralEdit.adaComplianceRef = this.mapAdaCompliaceDisplayText(this.facilityStructuralEdit.adaComplianceRef);
  }
}
