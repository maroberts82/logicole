import {Component, OnDestroy, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {CategoryCode} from '../../../../models/category-code.model';
import {NotificationService} from '@lc-services/*';
import {FilterOnPipe} from '../../../../../../pipes/filter-on.pipe';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {FacilityFunctionPt} from '../../../../models/facility-function-pt.model';
import {UtilService} from '../../../../../../services/util.service';
import {FacilityFunction} from '../../../../models/facility-function.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {ServiceAgency} from '../../../../space/models/service-agency.model';
import {MeasurementUnit} from '../../../../models/measurement-unit.model';
import {forkJoin, Observable, Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-facility-functions',
  templateUrl: './facility-functions.component.html',
  styles: []
})
export class FacilityFunctionsComponent implements OnInit, OnDestroy {

  public ptFacilityFunctions: FacilityFunctionPt[] = [];

  public selectedServiceAgencyCodes: string[] = [];
  public categoryCodesSelectedServiceAgencyCodes: CategoryCode[][] = [];

  public collapsed: boolean = false;
  public editingFunctions: boolean = false;

  public canEdit: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              public utilService: UtilService,
              public realPropertyLookupService: RealPropertyLookupService,
              private permissionService: PermissionService,
              public facilityService: FacilityService,
              public filterOn: FilterOnPipe) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_ALLOCATION_FUNCTIONS_EDIT)){
      this.canEdit = true;
    }

    this.refreshPtFacilityFunctions();
    this.facilityService.loadCategoryCodes();
    this.facilityService.loadMeasurementUnits();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addFacilityFunction() {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    if (this.ptFacilityFunctions === undefined) {
      this.clearFacilityFunctions();
      this.selectedServiceAgencyCodes = [];
      this.categoryCodesSelectedServiceAgencyCodes = [];
    }
    if (this.ptFacilityFunctions.length === 0) {
      const newPtFacilityFunction = new FacilityFunctionPt();
      this.ptFacilityFunctions.push(newPtFacilityFunction);
      for (let i = 0; i < this.ptFacilityFunctions.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityFunctions[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    } else {
      const newPtFacilityFunction = new FacilityFunctionPt();
      this.ptFacilityFunctions.unshift(newPtFacilityFunction);
      for (let i = 0; i < this.ptFacilityFunctions.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityFunctions[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    }
  }

  public cancelFacilityFunctionsEdit() {
    this.setEditing(false);
  }

  public categoryCodeChanged(facilityFunctionPt: FacilityFunctionPt): void {
    if (this.utilService.isNullOrEmpty(facilityFunctionPt.categoryCode)) {
      facilityFunctionPt.categoryCode = new CategoryCode();
    }
    facilityFunctionPt.categoryCode.associatedMeasurementUnits = this.facilityService.determineAssociatedMeasurementUnits(facilityFunctionPt.categoryCode);
    // default to categoryCode primaryUomCode which is in [0] array slot
    facilityFunctionPt.facilityFunction.functionalGrossAreaUomCode = facilityFunctionPt?.categoryCode?.associatedMeasurementUnits[0]?.code;

    let ref = null;
    const facCodeCode = facilityFunctionPt.categoryCode.code;
    if (facCodeCode) {
      ref = this.facilityService.facCodes.find((el) => {
        return facCodeCode === el.code;
      });
    }
    facilityFunctionPt.facilityCategoryName = ref?.facilityCategoryRef?.name;
  }

  public clearFacilityFunctions() {
    this.ptFacilityFunctions = [];
  }

  public createFacilityFunction(facilityFunction: FacilityFunction): Observable<FacilityFunction> {
    return this.facilityService.addFacilityFunction(facilityFunction).pipe(takeUntil(this.destroy$));
  }

  public deleteFacilityFunction(id: string): Observable<boolean> {
    return this.facilityService.deleteFacilityFunction(id).pipe(takeUntil(this.destroy$));
  }

  public goToFacilityFunctionEditMode() {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.refreshPtFacilityFunctions();
    this.setEditing(true);
  }

  public isValid(): boolean {
    let valid: boolean = true;

    for (let i = 0; i < this.ptFacilityFunctions.length; i++) {
      if (this.ptFacilityFunctions[i].isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
      } else {
        if (this.utilService.isNullOrEmpty(this.selectedServiceAgencyCodes[i])) {
          valid = false;
          this.notificationService.errorMsg('Facility Function missing Service/Agency Code');
          break;
        } else if (this.utilService.isNullOrEmpty(this.ptFacilityFunctions[i].categoryCode.code)) {
          valid = false;
          this.notificationService.errorMsg('Facility Function missing Category Code');
          break;
        } else if (this.utilService.isNullOrEmpty(this.ptFacilityFunctions[i].facilityFunction.functionalGrossAreaValue) ||
          this.ptFacilityFunctions[i].facilityFunction.functionalGrossAreaValue <= 0) {
          valid = false;
          this.notificationService.errorMsg('Facility Function Size must be greater than 0');
          break;
        } else if (this.utilService.isNullOrEmpty(this.ptFacilityFunctions[i].facilityFunction.functionalGrossAreaUomCode)) {
          valid = false;
          this.notificationService.errorMsg('Facility Function missing Size Unit of Measure');
          break;
        }
      }
    }
    return valid;
  }

  private refreshPtFacilityFunctions() {
    this.ptFacilityFunctions = [];
    for (let i = 0; i < this.facilityService.currentPtFacilityFunctions.length; i++) {
      const newPtFacilityFunction = new FacilityFunctionPt(this.facilityService.currentPtFacilityFunctions[i]);
      this.setFacilityFunctionDropdownDisplayText(newPtFacilityFunction);
      this.ptFacilityFunctions.push(newPtFacilityFunction);
      this.selectedServiceAgencyCodes[i] = this.facilityService.currentPtFacilityFunctions[i].categoryCode.serviceAgencyCode;
      this.setCategoryCodesForSelectedServiceAgencyCode(i);
    }
  }

  public removeFacilityFunction(index: number) {
    if (!this.utilService.isNullOrEmpty(this.ptFacilityFunctions[index])) {
      this.ptFacilityFunctions.splice(index, 1);

      for (let i = 0; i < this.ptFacilityFunctions.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityFunctions[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    }
  }

  public save() {
    if (this.isValid()) {
      const apiCalls$: Observable<any>[] = [];
      for (let i = 0; i < this.ptFacilityFunctions.length; i++) {
        if (this.ptFacilityFunctions[i].isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(this.ptFacilityFunctions[i].facilityFunction.id)) {
            // this is a new facility function that has been marked for delete - so no need for BT processing
          } else {
            // this is an existing function - delete via BT
            apiCalls$.push(this.deleteFacilityFunction(this.ptFacilityFunctions[i].facilityFunction.id));
          }
        } else { // record is not marked for delete
          // update the categoryCodeId with the id of the selected Category Code
          this.ptFacilityFunctions[i].facilityFunction.categoryCodeId = this.ptFacilityFunctions[i].categoryCode.id;
          // process any newly added facilityFunctions
          if (this.ptFacilityFunctions[i].facilityFunction.id === '') {
            // fill in facilityRef fields with valid values
            this.ptFacilityFunctions[i].facilityFunction.facilityRef.id = this.facilityService.selectedFacility.id;
            this.ptFacilityFunctions[i].facilityFunction.facilityRef.name = this.facilityService.selectedFacility.name;
            this.ptFacilityFunctions[i].facilityFunction.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.ptFacilityFunctions[i].facilityFunction.facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

            apiCalls$.push(this.createFacilityFunction(this.ptFacilityFunctions[i].facilityFunction));
          } else { // the edited facilityFunction has an id - thus do an update
            apiCalls$.push(this.updateFacilityFunction(this.ptFacilityFunctions[i].facilityFunction));
          }
        }
      }

      if (apiCalls$.length > 0) {
        forkJoin(apiCalls$)
          .pipe(finalize(() => {
            this.notificationService.successMsg('Facility Functions saved');
            this.setEditing(false);
          }))
          .subscribe(_ => {
            this.facilityService.refreshCurrentPtFacilityFunctions(this.facilityService.selectedFacility.id);
          });
      } else {
        this.notificationService.successMsg('Facility Functions saved');
        this.setEditing(false);
      }
    }
  }

  public serviceAgencyCodeChange(i: number, serviceAgency: ServiceAgency) {
    this.selectedServiceAgencyCodes[i] = serviceAgency ? serviceAgency.code : null;
    if (this.ptFacilityFunctions[i].categoryCode.serviceAgencyCode === this.selectedServiceAgencyCodes[i]) {
      // do nothing
    } else {
      this.ptFacilityFunctions[i].categoryCode = new CategoryCode();
      this.ptFacilityFunctions[i].categoryCode.serviceAgencyCode = this.selectedServiceAgencyCodes[i];
    }
    this.setCategoryCodesForSelectedServiceAgencyCode(i);
  }

  public updateFacilityFunction(facilityFunction: FacilityFunction): Observable<FacilityFunction> {
    return this.facilityService.updateFacilityFunction(facilityFunction).pipe(takeUntil(this.destroy$));
  }

  private setEditing(isEditing: boolean): void {
    this.editingFunctions = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private setCategoryCodesForSelectedServiceAgencyCode(index: number): void {
    this.categoryCodesSelectedServiceAgencyCodes[index] = this.facilityService.categoryCodes
      .filter(categoryCode => categoryCode.serviceAgencyCode === this.selectedServiceAgencyCodes[index]);
  }

  public facilityFunctionalGrossAreaUomChanged(facilityFunction: FacilityFunction, uom: MeasurementUnit): void {
    facilityFunction.functionalGrossAreaUomCode = uom ? uom.code : null;
  }

  private setFacilityFunctionDropdownDisplayText(ptFacilityFunction: FacilityFunctionPt): void {
    ptFacilityFunction.categoryCode = this.facilityService.mapCategoryCodeDisplayText(ptFacilityFunction.categoryCode);
  }

  public getAssetCategory(ptFacilityFunction: FacilityFunctionPt): string {
    const facCodeCode = ptFacilityFunction.categoryCode.facCodeRef.code;
    const facilityCategoryName = this.facilityService.updateFacilityCategoryName(facCodeCode);
    return facilityCategoryName;
  }
}
