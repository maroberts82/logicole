import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';

import {FacilityService} from '../../../../services/facility.service';
import {NotificationService} from '@lc-services/*';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {UtilService} from '../../../../../../services/util.service';
import {CategoryCode} from '../../../../models/category-code.model';
import {FacilityClassification} from '../../../../models/facility-classification.model';
import {FacilityTypeRef} from '../../../../models/facility-type-ref.model';
import {RpaTypeRef} from '../../../../models/rpa-type-ref.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {FacCode} from 'app/home/real-property/models/fac-code.model';
import {Facility} from '../../../../models/facility.model';
import {Observable, of, Subject} from 'rxjs';
import {finalize, switchMap, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-facility-classification',
  templateUrl: './facility-classification.component.html',
  styles: []
})
export class FacilityClassificationComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public newFacility: boolean = false;
  @Input() public facility: Facility;
  @Input() public designCategoryCode: CategoryCode;
  @Input() public facilityCategoryCode: CategoryCode;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public editingClassification: boolean = false;

  public facilityClassificationEdit: FacilityClassification;
  public facilityTypeRefs: FacilityTypeRef[] = [];
  public rpaTypeRefs: RpaTypeRef[] = [];

  public loadingFacilityTypeRefs: boolean = false;
  public loadingRpaTypeRefs: boolean = false;

  public selectedCategoryCode: CategoryCode;
  public selectedDesignCategoryCode: CategoryCode;
  public selectedServiceAgency: string;
  public selectedDesignServiceAgency: string;

  public existingCategoryCodeChanged: boolean = false;
  public canEdit: boolean = false;
  public categoryCodes: CategoryCode[];
  public designCategoryCodes: CategoryCode[];

  public facilityCategoryName: string;
  public facilityCategoryCodeUpdated$: Subject<string> = new Subject<string>();
  public designFacilityCategoryName: string;
  private designCategoryCodeUpdated$: Subject<string> = new Subject<string>();

  constructor(public facilityService: FacilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_CLASSIFICATION_EDIT);
    this.existingCategoryCodeChanged = false;
    this.loadFacilityTypeRefs();
    this.loadRpaTypeRefs();
    this.facilityService.loadCategoryCodes();

    if (this.newFacility) {
      this.facilityClassificationEdit = new FacilityClassification();
      // when creating a new facility, we explicitly set these required fields to null
      // so that their associated select validations work
      this.facilityClassificationEdit.facilityTypeRef = null;
      this.selectedCategoryCode = null;
    }
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes) {
      if (changes.facility) {
      }
      if (changes.designCategoryCode) {
        if (changes.designCategoryCode.isFirstChange()) {
          this.setDesignCategoryCode();
        }
        this.designCategoryCodeUpdated$.next(this.designCategoryCode?.code);
      }
      if (changes.facilityCategoryCode) {
        if (changes.facilityCategoryCode.isFirstChange()) {
          this.setFacilityCategoryCode();
        }
        this.facilityCategoryCodeUpdated$.next(this.facilityCategoryCode?.code);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getFacilityClassificationEdit() {
    if (this.selectedCategoryCode) {
      this.facilityClassificationEdit.categoryCodeId = this.selectedCategoryCode.id;
    }
    if (this.selectedDesignCategoryCode) {
      this.facilityClassificationEdit.rpaDesignCategoryId = this.selectedDesignCategoryCode.id;
    }
    return this.facilityClassificationEdit;
  }

  private loadFacilityTypeRefs(): void {
    this.loadingFacilityTypeRefs = true;
    this.realPropertyLookupService.getFacilityTypeRefs()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingFacilityTypeRefs = false)
      )
      .subscribe(refs => {
        this.facilityTypeRefs = this.utilService.sortByName(refs, 'name');
      });
  }

  private loadRpaTypeRefs(): void {
    this.loadingRpaTypeRefs = true;
    this.realPropertyLookupService.getRpaTypeCodeRefs()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingRpaTypeRefs = false)
      )
      .subscribe(refs => {
        this.rpaTypeRefs = this.utilService.sortByName(refs, 'code').map(rpaTypeRef => this.mapRpaTypeRefDisplayText(rpaTypeRef));
      });
  }

  public editFacilityClassificationInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.selectedCategoryCode = this.mapCategoryCodeDisplayText(this.facilityCategoryCode);
    if (this.selectedCategoryCode && !this.utilService.isNullOrEmpty(this.selectedCategoryCode.serviceAgencyCode)) {
      const serviceAgency = this.facilityService.serviceAgencies.find(serviceAgency => serviceAgency.code === this.selectedCategoryCode.serviceAgencyCode);
      this.selectedServiceAgency = serviceAgency.code;
    } else {
      this.selectedServiceAgency = null;
    }
    this.loadCategoryCodesForServiceAgency();

    this.selectedDesignCategoryCode = this.mapCategoryCodeDisplayText(this.designCategoryCode);
    if (this.selectedDesignCategoryCode && !this.utilService.isNullOrEmpty(this.selectedDesignCategoryCode.serviceAgencyCode)) {
      const serviceAgency = this.facilityService.serviceAgencies.find(serviceAgency => serviceAgency.code === this.selectedDesignCategoryCode.serviceAgencyCode);
      this.selectedDesignServiceAgency = serviceAgency.code;
    } else {
      this.selectedDesignServiceAgency = null;
    }
    this.loadDesignCategoryCodesForDesignServiceAgency();

    this.facilityClassificationEdit = new FacilityClassification(this.facility);
    this.setDropdownDisplayTextForSelections();
    this.setEditing(true);
  }

  public cancelEditFacilityClassificationInfo(): void {
    this.setEditing(false);

    // if the user cancels out of an editing session that included a category code
    // change, also cancel the edit session in the measurements component
    if (this.existingCategoryCodeChanged) {
      this.existingCategoryCodeChanged = false;
      this.facilityService.cancelMeasurementsEditAfterCategoryCodeChange();
    }
  }

  public save(): void {
    // if the user saves a classification editing session that included a category code
    // change, need to validate measurements and if valid them save measurement before proceeding with
    // classification save
    if (this.existingCategoryCodeChanged) {
      this.facilityService.validateMeasurementsAfterCategoryCodeChange();
      if (this.facilityService.measurementsValidatedAfterCategoryCodeChange) {
        this.facilityService.measurementsValidatedAfterCategoryCodeChange = false;
        if (this.isValid()) {
          this.existingCategoryCodeChanged = false;
          this.facilityService.saveMeasurementsAfterCategoryCodeChange();
          this.saveFacilityClassificationInfo();
        }
      }
    } else {
      this.saveFacilityClassificationInfo();
    }
  }

  public saveFacilityClassificationInfo(): void {
    if (this.isValid()) {
      if (this.selectedCategoryCode) {
        this.facilityClassificationEdit.categoryCodeId = this.selectedCategoryCode.id;
      }
      if (this.selectedDesignCategoryCode) {
        this.facilityClassificationEdit.rpaDesignCategoryId = this.selectedDesignCategoryCode.id;
      }
      this.facilityService.updateFacilityClassification(this.facilityClassificationEdit)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            this.setEditing(false);
            // refresh Facility Summaries list - since Facility Type and/or RPA (Asset) Type could be changed
            this.facilityService.refreshFacilityManagementDataRequired$.next(true);
          })
        )
        .subscribe(facilityClassification => {
          this.setFacilityClassification(facilityClassification);
          this.notificationService.successMsg('Classification Information has been updated');
        });
    }
  }

  private setFacilityClassification(facilityClassification: FacilityClassification): void {
    this.facilityService.selectedFacility.facilityTypeRef = facilityClassification.facilityTypeRef;
    this.facilityService.selectedFacility.rpaTypeRef = facilityClassification.rpaTypeRef;
    this.facilityService.selectedFacility.categoryCodeId = facilityClassification.categoryCodeId;
    this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
    this.facilityService.selectedFacility.rpaDesignCategoryId = facilityClassification.rpaDesignCategoryId;
    this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);
  }

  public facilityTypeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityClassificationEdit.facilityTypeRef)) {
      this.facilityClassificationEdit.facilityTypeRef = new FacilityTypeRef();
    }
  }

  public rpaTypeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityClassificationEdit.rpaTypeRef)) {
      this.facilityClassificationEdit.rpaTypeRef = new RpaTypeRef();
    }
  }

  public categoryCodeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.selectedCategoryCode)) {
      this.selectedCategoryCode = new CategoryCode();
    }
    this.selectedServiceAgency = this.selectedCategoryCode.serviceAgencyCode;
    this.facilityCategoryCodeUpdated$.next(this.selectedCategoryCode?.code);

    // if we are dealing with Create Facility processing and the user has selected a category code
    if (this.newFacility && !this.utilService.isNullOrEmpty(this.selectedCategoryCode.id)) {
      this.facilityService.resetMeasurements(this.selectedCategoryCode);
    } else {
      // we are dealing with an existing facility and the user has selected a new category code
      this.existingCategoryCodeChanged = true;
      this.facilityService.editMeasurementsAfterCategoryCodeChange();
      this.facilityService.resetMeasurements(this.selectedCategoryCode);
    }
  }

  public serviceAgencyCodeChange(): void {
    // not sure why lc-dropdown bindValue is not working in this instance, so get it from object set
    this.selectedServiceAgency = this.selectedServiceAgency ? this.selectedServiceAgency['code'] : null;
    if (this.selectedCategoryCode) {
      if (this.selectedServiceAgency !== this.selectedCategoryCode.serviceAgencyCode) {
        this.selectedCategoryCode = new CategoryCode();
      }
    } else {
      this.selectedCategoryCode = new CategoryCode();
    }
    this.loadCategoryCodesForServiceAgency();
  }

  public designCategoryCodeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.selectedDesignCategoryCode)) {
      this.selectedDesignCategoryCode = new CategoryCode();
    }
    this.selectedDesignServiceAgency = this.selectedDesignCategoryCode.serviceAgencyCode;
    this.designCategoryCodeUpdated$.next(this.selectedDesignCategoryCode?.code);
  }

  public designServiceAgencyCodeChange(): void {
    // not sure why lc-dropdown bindValue is not working in this instance, so get it from object set
    this.selectedDesignServiceAgency = this.selectedDesignServiceAgency ? this.selectedDesignServiceAgency['code'] : null;
    if (this.selectedDesignCategoryCode) {
      if (this.selectedDesignServiceAgency !== this.selectedDesignCategoryCode.serviceAgencyCode) {
        this.selectedDesignCategoryCode = new CategoryCode();
      }
    } else {
      this.selectedDesignCategoryCode = new CategoryCode();
    }
    this.loadDesignCategoryCodesForDesignServiceAgency();
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (this.utilService.isNullOrEmpty(this.selectedCategoryCode) || this.utilService.isNullOrEmpty(this.selectedCategoryCode.id)) {
      this.notificationService.errorMsg('Please select a Classification - Category Code');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.selectedServiceAgency) || this.utilService.isNullOrEmpty(this.selectedCategoryCode.serviceAgencyCode)) {
      this.notificationService.errorMsg('Please select a Classification - Service/Agency Code');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.facilityClassificationEdit.facilityTypeRef) || this.utilService.isNullOrEmpty(this.facilityClassificationEdit.facilityTypeRef.id)) {
      this.notificationService.errorMsg('Please select a Classification - Facility Type');
      valid = false;
    }

    return valid;
  }

  public isDifferencesWithRpim(facilityToCompare) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.isDifferenceWithRpimRPAType(facilityToCompare.rpaTypeRef.code)) {
        isDifference = true;
      }
      if (!this.utilService.isNullOrEmpty(facilityToCompare.retrievedCategoryCode)) {
        if (this.isDifferenceWithRpimCategoryCode(facilityToCompare.retrievedCategoryCode.code)) {
          isDifference = true;
        }
        if (this.isDifferenceWithRpimFACCode(facilityToCompare.retrievedCategoryCode.facCodeRef.code)) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimRPAType(type) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaTypeCode, type);
    }
    return isDifference;
  }

  public isDifferenceWithRpimCategoryCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaPredominantDesignUseCatCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimFACCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaPredominantDesignUseFacCode, code);
    }
    return isDifference;
  }

  public setRPATypeByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.rpaTypeRefs.length; i++) {
        if (this.rpaTypeRefs[i].code === code) {
          this.facilityClassificationEdit.rpaTypeRef = this.rpaTypeRefs[i];
          break;
        }
      }
    }
  }

  public setCategoryByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.facilityService.categoryCodes.length; i++) {
        if (this.facilityService.categoryCodes[i].code === code) {
          this.selectedCategoryCode = this.facilityService.categoryCodes[i];
          this.categoryCodeChanged();
          break;
        }
      }
    }
  }

  private setEditing(isEditing: boolean): void {
    this.editingClassification = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private loadCategoryCodesForServiceAgency(): void {
    this.categoryCodes = this.facilityService.categoryCodes
      .filter(categoryCode => categoryCode.serviceAgencyCode === this.selectedServiceAgency)
      .map(categoryCode => this.mapCategoryCodeDisplayText(categoryCode));
  }

  private mapCategoryCodeDisplayText(categoryCode: CategoryCode) {
    return {
      ...categoryCode,
      displayText: `${categoryCode.code} - ${categoryCode.name}`
    };
  }

  private loadDesignCategoryCodesForDesignServiceAgency() {
    this.designCategoryCodes = this.facilityService.categoryCodes
      .filter(categoryCode => categoryCode.serviceAgencyCode === this.selectedDesignServiceAgency)
      .map(categoryCode => this.mapCategoryCodeDisplayText(categoryCode));
  }

  private mapRpaTypeRefDisplayText(rpaTypeRef: RpaTypeRef) {
    return {
      ...rpaTypeRef,
      displayText: `${rpaTypeRef.code} - ${rpaTypeRef.title}`
    };
  }

  private setDropdownDisplayTextForSelections(): void {
    this.facilityClassificationEdit.rpaTypeRef = this.mapRpaTypeRefDisplayText(this.facilityClassificationEdit.rpaTypeRef);
  }

  public setFacilityCategoryCode() {
    this.facilityCategoryCodeUpdated$
      .pipe(
        switchMap(categoryCode => {
          return this.getAssetCategory(categoryCode);
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(name => {
        this.facilityCategoryName = name;
      });
  }

  public setDesignCategoryCode() {
    this.designCategoryCodeUpdated$
      .pipe(
        switchMap(categoryCode => {
          return this.getAssetCategory(categoryCode);
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(name => {
        this.designFacilityCategoryName = name;
      });
  }

  private getAssetCategory(selectedCategoryCode: string): Observable<string> {
    let facCode: FacCode = null;

    if (!this.utilService.isNullOrEmpty(selectedCategoryCode)) {
      const categoryCode: CategoryCode = this.facilityService.categoryCodes.find((el) => {
        return el.code === selectedCategoryCode;
      });
      const facCodeCode = categoryCode.facCodeRef?.code;

      if (facCodeCode) {
        facCode = this.facilityService.facCodes.find((el) => {
          return facCodeCode === el.code;
        });
      }
    }

    if (facCode) {
      return of(facCode.facilityCategoryRef?.name ? facCode.facilityCategoryRef.name : '');
    } else {
      return of('');
    }
  }
}


