import {Component, Input, OnDestroy, OnInit, ViewChildren} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {NotificationService} from '@lc-services/*';
import {FilterOnPipe} from '../../../../../../pipes/filter-on.pipe';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {CategoryCode} from '../../../../models/category-code.model';
import {FacilityConfigurationPt} from '../../../../models/facility-configuration-pt.model';
import {UtilService} from '../../../../../../services/util.service';
import {FacilityConfiguration} from '../../../../models/facility-configuration.model';
import {NgControl} from '@angular/forms';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {ServiceAgency} from '../../../../space/models/service-agency.model';
import {MeasurementUnit} from '../../../../models/measurement-unit.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {forkJoin, Observable, Subject} from 'rxjs';

@Component({
  selector: 'lc-facility-configurations',
  templateUrl: './facility-configurations.component.html',
  styles: []
})
export class FacilityConfigurationsComponent implements OnInit, OnDestroy {

  @Input() public newFacility: boolean = false;

  public configurationExists: boolean = false;

  public ptFacilityConfigurations: FacilityConfigurationPt[] = [];

  public selectedServiceAgencyCodes: string[] = [];
  public categoryCodesSelectedServiceAgencyCodes: CategoryCode[][] = [];

  public configurationCategoryCodeIds: string[] = [];

  public collapsed: boolean = false;
  public editingConfigurations: boolean = false;

  public canEdit: boolean = false;

  // This is an array because there can be multiple instances of designUseSize per page
  @ViewChildren('designUseSize') public designUseSizeInputs: NgControl[];
  public minMeasurementValue: number = 0.01;
  public maxMeasurementValue: number = 999999999.99;
  public maxLeftDecimalPlaces: number = 9;
  public maxRightDecimalPlaces: number = 2;
  public decimalRegex: string | RegExp;
  public decimalPatternMessage: string = 'Invalid number. Value must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              public utilService: UtilService,
              public realPropertyLookupService: RealPropertyLookupService,
              private permissionService: PermissionService,
              public facilityApiService: FacilityApiService,
              public facilityService: FacilityService,
              public filterOn: FilterOnPipe) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_ALLOCATION_CONFIGURATIONS_EDIT)){
      this.canEdit = true;
    }
    this.decimalRegex = this.utilService.getDecimalRegex(this.maxLeftDecimalPlaces, this.maxRightDecimalPlaces);
    this.refreshPtFacilityConfigurations();

    this.facilityService.loadCategoryCodes();
    this.facilityService.loadMeasurementUnits();

    if (this.newFacility) {
      this.checkForConfiguration();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addFacilityConfiguration() {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    if (this.ptFacilityConfigurations === undefined) {
      this.clearFacilityConfigurations();
      this.selectedServiceAgencyCodes = [];
      this.categoryCodesSelectedServiceAgencyCodes = [];
    }
    if (this.ptFacilityConfigurations.length === 0) {
      const newPtFacilityConfiguration = new FacilityConfigurationPt();
      this.ptFacilityConfigurations.push(newPtFacilityConfiguration);
      this.checkForConfiguration();
      for (let i = 0; i < this.ptFacilityConfigurations.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityConfigurations[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    } else {
      const newPtFacilityConfiguration = new FacilityConfigurationPt();
      this.ptFacilityConfigurations.unshift(newPtFacilityConfiguration);
      this.checkForConfiguration();
      for (let i = 0; i < this.ptFacilityConfigurations.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityConfigurations[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    }
  }

  public cancelFacilityConfigurationsEdit() {
    this.setEditing(false);
    this.checkForConfiguration();
  }

  public categoryCodeChanged(facilityConfigurationPt: FacilityConfigurationPt): void {
    if (this.utilService.isNullOrEmpty(facilityConfigurationPt.categoryCode)) {
      let ref = null;
      const facCodeCode = facilityConfigurationPt.categoryCode?.facCodeRef.code;
      if (facCodeCode) {
        ref = this.facilityService.facCodes.find((el) => {
          return facCodeCode === el.code;
        });
      }
      facilityConfigurationPt.facilityCategoryName = ref?.facilityCategoryRef?.name;
      facilityConfigurationPt.categoryCode = new CategoryCode();
    }

    facilityConfigurationPt.categoryCode.associatedMeasurementUnits = this.facilityService.determineAssociatedMeasurementUnits(facilityConfigurationPt.categoryCode);
    // default to categoryCode primaryUomCode which is in [0] array slot
    facilityConfigurationPt.facilityConfiguration.designSizeUom = facilityConfigurationPt.categoryCode.associatedMeasurementUnits[0].code;

    let ref = null;
    const facCodeCode = facilityConfigurationPt.categoryCode.code;
    if (facCodeCode) {
      ref = this.facilityService.facCodes.find((el) => {
        return facCodeCode === el.code;
      });
    }
    this.checkForConfiguration();
  }

  public checkForConfiguration(): void {
    this.configurationExists = false;
    for (const ptFacilityConfiguration of this.ptFacilityConfigurations) {
      if (!ptFacilityConfiguration.isMarkedForDelete) {
        if (!this.utilService.isNullOrEmpty(ptFacilityConfiguration.categoryCode.code)) {
          this.configurationExists = true;
          break;
        }
      }
    }
  }

  public clearFacilityConfigurations() {
    this.ptFacilityConfigurations = [];
  }

  public createFacilityConfiguration(facilityConfiguration: FacilityConfiguration): Observable<FacilityConfiguration> {
    return this.facilityService.addFacilityConfiguration(this.newFacility, facilityConfiguration).pipe(takeUntil(this.destroy$));
  }

  public deleteFacilityConfiguration(id: string): Observable<boolean> {
    return this.facilityService.deleteFacilityConfiguration(id).pipe(takeUntil(this.destroy$));
  }

  public goToFacilityConfigurationEditMode() {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.refreshPtFacilityConfigurations();
    this.checkForConfiguration();
    this.setEditing(true);
  }

  public isValid(): boolean {

    let valid: boolean = true;

    this.checkForConfiguration();
    if (!this.configurationExists) {
      valid = false;
      this.notificationService.errorMsg('A Facility must have a Configuration');
    }

    // initialize
    this.configurationCategoryCodeIds = [];

    let isDesignUseSizeValid: boolean = true;
    let designUseErrorMsg: string = '';
    this.designUseSizeInputs.forEach(designUseInput => {
      if (designUseInput.invalid) {
        isDesignUseSizeValid = false;
        if (designUseInput.control.errors.hasOwnProperty('requiredFieldError')) {
          designUseErrorMsg = designUseInput.control.errors.requiredFieldError.errorMsg;
        } else if (designUseInput.control.errors.hasOwnProperty('patternFieldError')) {
          designUseErrorMsg = designUseInput.control.errors.patternFieldError.errorMsg;
        }
      }
    });

    for (let i = 0; i < this.ptFacilityConfigurations.length; i++) {
      if (this.ptFacilityConfigurations[i].isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
      } else {
        // build array of category code ids - to check for duplicates
        this.configurationCategoryCodeIds.push(this.ptFacilityConfigurations[i].categoryCode.id);

        if (this.utilService.isNullOrEmpty(this.selectedServiceAgencyCodes[i])) {
          valid = false;
          this.notificationService.errorMsg('Facility Configuration missing Design Use Service/Agency');
          break;
        } else if (this.utilService.isNullOrEmpty(this.ptFacilityConfigurations[i].categoryCode.code)) {
          valid = false;
          this.notificationService.errorMsg('Facility Configuration missing Design Use Category Code');
          break;
        } else if (!isDesignUseSizeValid) {
          valid = false;
          this.notificationService.errorMsg(designUseErrorMsg);
          break;
        } else if (this.utilService.isNullOrEmpty(this.ptFacilityConfigurations[i].facilityConfiguration.designSizeUom)) {
          valid = false;
          this.notificationService.errorMsg('Facility Configuration missing Size Unit of Measure');
          break;
        }
      }
    }

    // use the fact that Sets don't include duplicates to check for duplicate category code ids
    if (new Set(this.configurationCategoryCodeIds).size !== this.configurationCategoryCodeIds.length) {
      valid = false;
      this.notificationService.errorMsg('Duplicate Facility Configurations found. Each configuration must use a unique Design Use Category Code');
    }

    return valid;
  }

  private refreshPtFacilityConfigurations() {
    this.ptFacilityConfigurations = [];
    for (let i = 0; i < this.facilityService.currentPtFacilityConfigurations.length; i++) {
      const newPtFacilityConfiguration = new FacilityConfigurationPt(this.facilityService.currentPtFacilityConfigurations[i]);
      this.setConfigurationDropdownDisplayText(newPtFacilityConfiguration);
      this.ptFacilityConfigurations.push(newPtFacilityConfiguration);
      this.selectedServiceAgencyCodes[i] = this.facilityService.currentPtFacilityConfigurations[i].categoryCode.serviceAgencyCode;
      this.setCategoryCodesForSelectedServiceAgencyCode(i);
    }
  }

  public removeFacilityConfiguration(index: number) {
    if (!this.utilService.isNullOrEmpty(this.ptFacilityConfigurations[index])) {
      this.ptFacilityConfigurations.splice(index, 1);
      this.checkForConfiguration();

      for (let i = 0; i < this.ptFacilityConfigurations.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityConfigurations[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    }
  }

  public save() {
    if (this.isValid()) {
      const apiCalls$: Observable<any>[] = [];
      for (let i = 0; i < this.ptFacilityConfigurations.length; i++) {
        if (this.ptFacilityConfigurations[i].isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(this.ptFacilityConfigurations[i].facilityConfiguration.id)) {
            // this is a new facility Configuration that has been marked for delete - so no need for BT processing
          } else {
            // this is an existing Configuration - delete via BT
            apiCalls$.push(this.deleteFacilityConfiguration(this.ptFacilityConfigurations[i].facilityConfiguration.id));
          }
        } else { // record is not marked for delete
          // update the categoryCodeId with the id of the selected Category Code
          this.ptFacilityConfigurations[i].facilityConfiguration.designCategoryCodeId = this.ptFacilityConfigurations[i].categoryCode.id;

          // process any newly added facilityConfigurations
          if (this.utilService.isNullOrEmpty(this.ptFacilityConfigurations[i].facilityConfiguration.id)) {

            // fill in facilityRef fields with valid values
            this.ptFacilityConfigurations[i].facilityConfiguration.facilityRef.id = this.facilityService.selectedFacility.id;
            this.ptFacilityConfigurations[i].facilityConfiguration.facilityRef.name = this.facilityService.selectedFacility.name;
            this.ptFacilityConfigurations[i].facilityConfiguration.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.ptFacilityConfigurations[i].facilityConfiguration.facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

            apiCalls$.push(this.createFacilityConfiguration(this.ptFacilityConfigurations[i].facilityConfiguration));
          } else { // the edited facilityConfiguration has an id - thus do an update
            apiCalls$.push(this.updateFacilityConfiguration(this.ptFacilityConfigurations[i].facilityConfiguration));
          }
        }
      }

      if (apiCalls$.length > 0) {
        forkJoin(apiCalls$)
          .pipe(finalize(() => {
            this.notificationService.successMsg('Facility Configurations saved');
            this.setEditing(false);
          }))
          .subscribe(_ => {
          this.facilityService.refreshCurrentPtFacilityConfigurations(this.facilityService.selectedFacility.id);
        });
      } else {
        this.notificationService.successMsg('Facility Configurations saved');
        this.setEditing(false);
      }
    }
  }

  public serviceAgencyCodeChange(i: number, serviceAgency: ServiceAgency) {
    this.selectedServiceAgencyCodes[i] = serviceAgency ? serviceAgency.code : null;
    if (this.ptFacilityConfigurations[i].categoryCode.serviceAgencyCode === this.selectedServiceAgencyCodes[i]) {
      // do nothing
    } else {
      this.ptFacilityConfigurations[i].categoryCode = new CategoryCode();
      this.ptFacilityConfigurations[i].categoryCode.serviceAgencyCode = this.selectedServiceAgencyCodes[i];
    }
    this.setCategoryCodesForSelectedServiceAgencyCode(i);
  }

  public shouldDeleteButtonBeDisabled(facilityConfiguration: FacilityConfiguration): boolean {
    let shouldDeleteButtonBeDisabled = false;

    // if a new (not saved in db yet) record - never disable delete
    if (this.utilService.isNullOrEmpty(facilityConfiguration.id)) {
      return shouldDeleteButtonBeDisabled;
    }

    // dealing with the delete button associated with a previously saved configuration
    let configurationCount: number = 0;
    for (let i = 0; i < this.ptFacilityConfigurations.length; i++) {
      if (this.utilService.isNullOrEmpty(this.ptFacilityConfigurations[i].facilityConfiguration.id)) {
        // don't count new (non-saved) records
      } else if (!this.ptFacilityConfigurations[i].isMarkedForDelete) {
        configurationCount++;
      }
    }
    if (configurationCount < 2) {
      shouldDeleteButtonBeDisabled = true;
    }
    return shouldDeleteButtonBeDisabled;
  }

  public updateFacilityConfiguration(facilityConfiguration: FacilityConfiguration): Observable<FacilityConfiguration> {
    return this.facilityService.updateFacilityConfiguration(facilityConfiguration).pipe(takeUntil(this.destroy$));
  }

  private setEditing(isEditing: boolean): void {
    this.editingConfigurations = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private setCategoryCodesForSelectedServiceAgencyCode(index: number): void {
    this.categoryCodesSelectedServiceAgencyCodes[index] = this.facilityService.categoryCodes
      .filter(categoryCode => categoryCode.serviceAgencyCode === this.selectedServiceAgencyCodes[index]);
  }

  public designUomChanged(facilityConfiguration: FacilityConfiguration, uom: MeasurementUnit): void {
    facilityConfiguration.designSizeUom = uom ? uom.code : null;
  }

  private setConfigurationDropdownDisplayText(ptFacilityConfiguration: FacilityConfigurationPt) {
    ptFacilityConfiguration.categoryCode = this.facilityService.mapCategoryCodeDisplayText(ptFacilityConfiguration.categoryCode);
  }

  public getAssetCategory(ptFacilityConfiguration: FacilityConfigurationPt): string {
    const facCodeCode = ptFacilityConfiguration.categoryCode.facCodeRef.code;
    const facilityCategoryName = this.facilityService.updateFacilityCategoryName(facCodeCode);
    return facilityCategoryName;
  }
}
