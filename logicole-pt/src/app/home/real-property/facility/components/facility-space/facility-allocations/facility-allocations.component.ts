import {Component, Input, OnDestroy, OnInit, ViewChildren} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {NotificationService} from '@lc-services/*';
import {OrganizationCodeRef} from '../../../../models/organization-code-ref.model';
import {MainAccountCodeRef} from '../../../../models/main-account-code-ref.model';
import {CategoryCode} from '../../../../models/category-code.model';
import {FilterOnPipe} from '../../../../../../pipes/filter-on.pipe';
import {ReimbursableAgreementSupportRef} from '../../../../models/reimbursable-agreement-support-ref.model';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {FacilityAllocationPt} from '../../../../models/facility-allocation-pt.model';
import {UtilService} from '../../../../../../services/util.service';
import {DecimalPipe} from '@angular/common';
import {FacilityAllocation} from '../../../../models/facility-allocation.model';
import {NgControl} from '@angular/forms';
import {DmisIdRef} from '../../../../models/dmis-id-ref.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {ServiceAgency} from '../../../../space/models/service-agency.model';
import {MeasurementUnit} from '../../../../models/measurement-unit.model';
import {forkJoin, Observable, Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-facility-allocations',
  templateUrl: './facility-allocations.component.html',
  styles: []
})
export class FacilityAllocationsComponent implements OnInit, OnDestroy {

  @Input() public newFacility: boolean = false;

  public allocationExists: boolean = false;

  public ptFacilityAllocations: FacilityAllocationPt[] = [];

  public selectedServiceAgencyCodes: string[] = [];
  public categoryCodesSelectedServiceAgencyCodes: CategoryCode[][] = [];
  public tableView: boolean = true;

  public sharedUseTypes: any[] = [
    {'code': 'P', 'name': 'Primary'},
    {'code': 'S', 'name': 'Secondary'}
  ];
  public primarySharedUseType: any = {'code': 'P', 'name': 'Primary'};

  public reimbursableAgreementSupportRefs: ReimbursableAgreementSupportRef[] = [];
  public loadingReimbursableAgreementSupportCodes: boolean = false;
  public notApplicableReimbursableAgreementSupportRef: ReimbursableAgreementSupportRef = null;

  public collapsed: boolean = false;
  public editingAllocations: boolean = false;

  public canEdit: boolean = false;

  // This is an array because there can be multiple instances of currentUseSize per page
  @ViewChildren('currentUseSize') public currentUseSizeInputs: NgControl[];
  public minMeasurementValue: number = 0.01;
  public maxMeasurementValue: number = 999999999.99;
  public maxLeftDecimalPlaces: number = 9;
  public maxRightDecimalPlaces: number = 2;
  public decimalRegex: string | RegExp;
  public decimalPatternMessage: string = 'Invalid number. Value must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              public utilService: UtilService,
              private decimalPipe: DecimalPipe,
              public realPropertyLookupService: RealPropertyLookupService,
              private permissionService: PermissionService,
              public facilityService: FacilityService,
              public filterOn: FilterOnPipe) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_ALLOCATIONS_EDIT)){
      this.canEdit = true;
    }
    this.decimalRegex = this.utilService.getDecimalRegex(this.maxLeftDecimalPlaces, this.maxRightDecimalPlaces);
    this.refreshPtFacilityAllocations();

    this.facilityService.loadOrganizationCodes();
    this.facilityService.loadMainAccountCodes();
    this.facilityService.loadCategoryCodes();
    this.facilityService.loadMeasurementUnits();
    this.facilityService.loadFacilityDmisIds();
    this.loadReimbursableAgreementSupportRefs();

    if (this.newFacility) {
      this.checkForAllocation();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addFacilityAllocation() {
    this.collapsed = false;

    if (this.ptFacilityAllocations === undefined) {
      this.clearFacilityAllocations();
      this.selectedServiceAgencyCodes = [];
      this.categoryCodesSelectedServiceAgencyCodes = [];
    }
    if (this.ptFacilityAllocations.length === 0) {
      const newPtFacilityAllocation = new FacilityAllocationPt();
      this.ptFacilityAllocations.push(newPtFacilityAllocation);
      this.checkForAllocation();
      for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityAllocations[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    } else {
      const newPtFacilityAllocation = new FacilityAllocationPt();
      this.ptFacilityAllocations.unshift(newPtFacilityAllocation);
      this.checkForAllocation();
      for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityAllocations[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    }

    for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
      if (this.newFacility && this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.id)) {
        this.ptFacilityAllocations[i].facilityAllocation.sharedUseType = this.primarySharedUseType.code;
        this.ptFacilityAllocations[i].facilityAllocation.reimbursableAgreementSupportRef = this.notApplicableReimbursableAgreementSupportRef;
      }
    }
  }

  public cancelFacilityAllocationsEdit() {
    this.setEditing(false);
    this.checkForAllocation();
  }

  public categoryCodeChanged(facilityAllocationPt: FacilityAllocationPt): void {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.categoryCode)) {
      facilityAllocationPt.categoryCode = new CategoryCode();
      let ref = null;
      const facCodeCode = facilityAllocationPt.categoryCode.code;
      if (facCodeCode) {
        ref = this.facilityService.facCodes.find((el) => {
          return facCodeCode === el.code;
        });
      }
      facilityAllocationPt.facilityCategoryName = ref?.facilityCategoryRef?.name;
    }

    facilityAllocationPt.categoryCode.associatedMeasurementUnits = this.facilityService.determineAssociatedMeasurementUnits(facilityAllocationPt.categoryCode);
    // default to categoryCode primaryUomCode which is in [0] array slot
    facilityAllocationPt.facilityAllocation.sizeQtyUomCode = facilityAllocationPt.categoryCode.associatedMeasurementUnits[0].code;

    this.checkForAllocation();
 }

  public changeView(): void {
    this.tableView = !this.tableView;
  }

  public checkForAllocation(): void {
    this.allocationExists = false;
    for (const ptFacilityAllocation of this.ptFacilityAllocations) {
      if (!ptFacilityAllocation.isMarkedForDelete) {
        if (!this.utilService.isNullOrEmpty(ptFacilityAllocation.categoryCode.code)) {
          this.allocationExists = true;
          break;
        }
      }
    }
  }

  public clearFacilityAllocations() {
    this.ptFacilityAllocations = [];
  }

  public createFacilityAllocation(facilityAllocation: FacilityAllocation): Observable<FacilityAllocation> {
    return this.facilityService.addFacilityAllocation(this.newFacility, facilityAllocation).pipe(takeUntil(this.destroy$));
  }

  public deleteFacilityAllocation(id: string): Observable<boolean> {
    return this.facilityService.deleteFacilityAllocation(id).pipe(takeUntil(this.destroy$));
  }

  public formatSize(i: number): string {
    let formattedSize: string = '';
    if (!this.utilService.isNullOrEmpty(this.facilityService.currentPtFacilityAllocations[i].facilityAllocation.sizeQty)) {
      formattedSize = this.facilityService.currentPtFacilityAllocations[i].facilityAllocation.sizeQty.toString();
      formattedSize = this.decimalPipe.transform(formattedSize);
    }
    if (!this.utilService.isNullOrEmpty(this.facilityService.currentPtFacilityAllocations[i].facilityAllocation.sizeQtyUomCode)) {
      formattedSize += ' ' + this.facilityService.currentPtFacilityAllocations[i].facilityAllocation.sizeQtyUomCode;
    }
    return formattedSize;
  }

  public goToFacilityAllocationEditMode() {
    this.collapsed = false;

    this.refreshPtFacilityAllocations();
    this.checkForAllocation();
    this.setEditing(true);
  }

  private isDuplicateAllocation(currentIndex): boolean {
    let foundDuplicate = false;

    for (let i = currentIndex; i < this.ptFacilityAllocations.length; i++) {
      if (i !== currentIndex) {  // only compare current record to other records and records we haven't already compared
        // check each field - starting with category code - the least likely field to be duplicated
        if (this.ptFacilityAllocations[currentIndex].categoryCode.id === this.ptFacilityAllocations[i].categoryCode.id) {
          if (this.ptFacilityAllocations[currentIndex].facilityAllocation.userOrganizationRef.id === this.ptFacilityAllocations[i].facilityAllocation.userOrganizationRef.id) {
            if (this.ptFacilityAllocations[currentIndex].facilityAllocation.sustainmentOrgRef.id === this.ptFacilityAllocations[i].facilityAllocation.sustainmentOrgRef.id) {
              if (this.ptFacilityAllocations[currentIndex].facilityAllocation.sustainmentFundRef.id === this.ptFacilityAllocations[i].facilityAllocation.sustainmentFundRef.id) {
                if (this.ptFacilityAllocations[currentIndex].facilityAllocation.operationalOrgRef.id === this.ptFacilityAllocations[i].facilityAllocation.operationalOrgRef.id) {
                  if (this.ptFacilityAllocations[currentIndex].facilityAllocation.operationalFundRef.id === this.ptFacilityAllocations[i].facilityAllocation.operationalFundRef.id) {
                    if (this.ptFacilityAllocations[currentIndex].facilityAllocation.sharedUseType === this.ptFacilityAllocations[i].facilityAllocation.sharedUseType) {
                      if (this.ptFacilityAllocations[currentIndex].facilityAllocation.reimbursableAgreementSupportRef.id ===
                        this.ptFacilityAllocations[i].facilityAllocation.reimbursableAgreementSupportRef.id) {
                        foundDuplicate = true;
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
    return foundDuplicate;
  }

  // TODO: Replace all of this logic with ng form validation
  public isValid(): boolean {
    let valid: boolean = true;

    this.checkForAllocation();
    if (!this.allocationExists) {
      valid = false;
      this.notificationService.errorMsg('A Facility must have an Allocation');
    }

    let isCurrentUseSizeValid: boolean = true;
    let currentUseErrorMsg: string = '';
    this.currentUseSizeInputs.forEach(currentUseInput => {
      if (currentUseInput.invalid) {
        isCurrentUseSizeValid = false;
        if (currentUseInput.control.errors.hasOwnProperty('requiredFieldError')) {
          currentUseErrorMsg = currentUseInput.control.errors.requiredFieldError.errorMsg;
        } else if (currentUseInput.control.errors.hasOwnProperty('patternFieldError')) {
          currentUseErrorMsg = currentUseInput.control.errors.patternFieldError.errorMsg;
        }
      }
    });

    for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
      if (this.ptFacilityAllocations[i].isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
        break;
      }
      if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.userOrganizationRef.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing User Organization');
        break;
      } else if (this.utilService.isNullOrEmpty(this.selectedServiceAgencyCodes[i])) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Current Use Service/Agency');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].categoryCode.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Current Use Category Code');
        break;
      } else if (!isCurrentUseSizeValid) {
        valid = false;
        this.notificationService.errorMsg(currentUseErrorMsg);
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.sizeQtyUomCode)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Size Unit of Measure');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.sharedUseType)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Shared Use Indicator');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.reimbursableAgreementSupportRef.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Reimbursable Agreement Support');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.sustainmentFundRef.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Sustainment Fund');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.sustainmentOrgRef.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Sustainment Organization');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.operationalFundRef.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Operational Fund');
        break;
      } else if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.operationalOrgRef.code)) {
        valid = false;
        this.notificationService.errorMsg('Facility Allocation missing Operational Organization');
        break;
      } else if (this.isDuplicateAllocation(i)) {
        valid = false;
        this.notificationService.errorMsg('Duplicate Facility Allocations found.');
        break;
      }
    }
    return valid;
  }

  private loadReimbursableAgreementSupportRefs(): void {
    this.loadingReimbursableAgreementSupportCodes = true;
    this.realPropertyLookupService.getReimbursableAgreementSupportRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe(refs => {
        this.reimbursableAgreementSupportRefs = this.utilService.sortByName(refs, 'code')
          .map(ref => this.mapReimbursableAgreementSupportDisplayText(ref));
        // find ref associated with Not Applicable (NA) to use as default when creating new facility
        for (let i = 0; i < this.reimbursableAgreementSupportRefs.length; i++) {
          if (this.reimbursableAgreementSupportRefs[i].code === 'NA') {
            this.notApplicableReimbursableAgreementSupportRef = this.reimbursableAgreementSupportRefs[i];
          }
        }
        this.loadingReimbursableAgreementSupportCodes = false;
      });
  }

  public operationalFundChanged(facilityAllocationPt: FacilityAllocationPt) {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.facilityAllocation.operationalFundRef)) {
      facilityAllocationPt.facilityAllocation.operationalFundRef = new MainAccountCodeRef();
    }
  }

  public operationalOrganizationChanged(facilityAllocationPt: FacilityAllocationPt) {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.facilityAllocation.operationalOrgRef)) {
      facilityAllocationPt.facilityAllocation.operationalOrgRef = new OrganizationCodeRef();
    }
  }

  private refreshPtFacilityAllocations() {
    this.ptFacilityAllocations = [];
    for (let i = 0; i < this.facilityService.currentPtFacilityAllocations.length; i++) {
      const newPtFacilityAllocation = new FacilityAllocationPt(this.facilityService.currentPtFacilityAllocations[i]);
      this.setAllocationDropdownDisplayText(newPtFacilityAllocation);
      this.selectedServiceAgencyCodes[i] = this.facilityService.currentPtFacilityAllocations[i].categoryCode.serviceAgencyCode;
      this.setCategoryCodesForSelectedServiceAgencyCode(i);
      this.ptFacilityAllocations.push(newPtFacilityAllocation);
    }
  }

  public reimbursableAgreementSupportChanged(facilityAllocationPt: FacilityAllocationPt) {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.facilityAllocation.reimbursableAgreementSupportRef)) {
      facilityAllocationPt.facilityAllocation.reimbursableAgreementSupportRef = new ReimbursableAgreementSupportRef();
    }
  }

  public removeFacilityAllocation(index: number) {
    if (!this.utilService.isNullOrEmpty(this.ptFacilityAllocations[index])) {
      this.ptFacilityAllocations.splice(index, 1);
      this.checkForAllocation();

      for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
        this.selectedServiceAgencyCodes[i] = this.ptFacilityAllocations[i].categoryCode.serviceAgencyCode;
        this.setCategoryCodesForSelectedServiceAgencyCode(i);
      }
    }
  }

  public save() {
    if (this.isValid()) {
      const apiCalls$: Observable<any>[] = [];
      for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
        if (this.ptFacilityAllocations[i].isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.id)) {
            // this is a new facility allocation that has been marked for delete - so no need for BT processing
          } else {
            // this is an existing allocation - delete via BT
            apiCalls$.push(this.deleteFacilityAllocation(this.ptFacilityAllocations[i].facilityAllocation.id));
          }
        } else { // record is not marked for delete
          // update the categoryCodeId with the id of the selected Category Code
          this.ptFacilityAllocations[i].facilityAllocation.categoryCodeId = this.ptFacilityAllocations[i].categoryCode.id;

          // process any newly added facilityAllocations
          if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.id)) {

            // fill in facilityRef fields with valid values
            this.ptFacilityAllocations[i].facilityAllocation.facilityRef.id = this.facilityService.selectedFacility.id;
            this.ptFacilityAllocations[i].facilityAllocation.facilityRef.name = this.facilityService.selectedFacility.name;
            this.ptFacilityAllocations[i].facilityAllocation.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.ptFacilityAllocations[i].facilityAllocation.facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

            apiCalls$.push(this.createFacilityAllocation(this.ptFacilityAllocations[i].facilityAllocation));
          } else { // the edited facilityAllocation has an id - thus do an update
            apiCalls$.push(this.updateFacilityAllocation(this.ptFacilityAllocations[i].facilityAllocation));
          }
        }
      }

      if (apiCalls$.length > 0) {
        forkJoin(apiCalls$)
          .pipe(finalize(() => {
            this.notificationService.successMsg('Facility Allocations saved');
            this.setEditing(false);
          }))
          .subscribe(_ => {
            this.facilityService.refreshCurrentPtFacilityAllocations(this.facilityService.selectedFacility.id);
          });
      } else {
        this.notificationService.successMsg('Facility Allocations saved');
        this.setEditing(false);
      }
    }
  }

  public serviceAgencyCodeChange(i: number, serviceAgency: ServiceAgency) {
    this.selectedServiceAgencyCodes[i] = serviceAgency ? serviceAgency.code : null;
    if (this.ptFacilityAllocations[i].categoryCode.serviceAgencyCode === this.selectedServiceAgencyCodes[i]) {
      // do nothing
    } else {
      this.ptFacilityAllocations[i].categoryCode = new CategoryCode();
      this.ptFacilityAllocations[i].categoryCode.serviceAgencyCode = this.selectedServiceAgencyCodes[i];
    }
    this.setCategoryCodesForSelectedServiceAgencyCode(i);
  }

  private setCategoryCodesForSelectedServiceAgencyCode(index: number): void {
    this.categoryCodesSelectedServiceAgencyCodes[index] = this.facilityService.categoryCodes
      .filter(categoryCode => categoryCode.serviceAgencyCode === this.selectedServiceAgencyCodes[index]);
  }

  public shouldDeleteButtonBeDisabled(facilityAllocation: FacilityAllocation): boolean {
    let shouldDeleteButtonBeDisabled = false;

    // if a new (not saved in db yet) record - never disable delete
    if (this.utilService.isNullOrEmpty(facilityAllocation.id)) {
      return shouldDeleteButtonBeDisabled;
    }

    // dealing with the delete button associated with a previously saved allocation
    let allocationCount: number = 0;
    for (let i = 0; i < this.ptFacilityAllocations.length; i++) {
      if (this.utilService.isNullOrEmpty(this.ptFacilityAllocations[i].facilityAllocation.id)) {
        // don't count new (non-saved) records
      } else if (!this.ptFacilityAllocations[i].isMarkedForDelete) {
        allocationCount++;
      }
    }
    if (allocationCount < 2) {
      shouldDeleteButtonBeDisabled = true;
    }
    return shouldDeleteButtonBeDisabled;
  }

  public sustainmentFundChanged(facilityAllocationPt: FacilityAllocationPt) {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.facilityAllocation.sustainmentFundRef)) {
      facilityAllocationPt.facilityAllocation.sustainmentFundRef = new MainAccountCodeRef();
    }
  }

  public sustainmentOrganizationChanged(facilityAllocationPt: FacilityAllocationPt) {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.facilityAllocation.sustainmentOrgRef)) {
      facilityAllocationPt.facilityAllocation.sustainmentOrgRef = new OrganizationCodeRef();
    }
  }

  public updateFacilityAllocation(facilityAllocation: FacilityAllocation): Observable<FacilityAllocation> {
    return this.facilityService.updateFacilityAllocation(facilityAllocation).pipe(takeUntil(this.destroy$));
  }

  public userOrganizationChanged(facilityAllocationPt: FacilityAllocationPt) {
    if (this.utilService.isNullOrEmpty(facilityAllocationPt.facilityAllocation.userOrganizationRef)) {
      facilityAllocationPt.facilityAllocation.userOrganizationRef = new OrganizationCodeRef();
    }
  }

  public setDmisId(dmisIdRef, ptFacilityAllocation) {
    if (this.utilService.isNullOrEmpty(dmisIdRef)) {
      ptFacilityAllocation.facilityAllocation.dmisIdRef = new DmisIdRef();
    } else {
      ptFacilityAllocation.facilityAllocation.dmisIdRef = dmisIdRef;
    }
  }

  private setEditing(isEditing: boolean): void {
    this.editingAllocations = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  public facilityAllocationSharedUseTypeChanged(ptFacilityAllocation: FacilityAllocationPt, sharedUseType: any): void {
    ptFacilityAllocation.facilityAllocation.sharedUseType = sharedUseType ? sharedUseType.code : null;
  }

  private mapReimbursableAgreementSupportDisplayText(ref: ReimbursableAgreementSupportRef) {
    const description = ref.description.length > 80 ? ref.description.slice(0, 80) + '...' : ref.description;
    return {
      ...ref,
      displayText: `${ref.code} - ${description}`
    };
  }

  public currentUomChanged(facilityAllocation: FacilityAllocation, uom: MeasurementUnit): void {
    facilityAllocation.sizeQtyUomCode = uom ? uom.code : null;
  }

  private setAllocationDropdownDisplayText(ptFacilityAllocation: FacilityAllocationPt) {
    ptFacilityAllocation.facilityAllocation.userOrganizationRef = this.facilityService.mapOrganizationCodeDisplayText(ptFacilityAllocation.facilityAllocation.userOrganizationRef);
    ptFacilityAllocation.facilityAllocation.sustainmentOrgRef = this.facilityService.mapOrganizationCodeDisplayText(ptFacilityAllocation.facilityAllocation.sustainmentOrgRef);
    ptFacilityAllocation.facilityAllocation.operationalOrgRef = this.facilityService.mapOrganizationCodeDisplayText(ptFacilityAllocation.facilityAllocation.operationalOrgRef);
    ptFacilityAllocation.categoryCode = this.facilityService.mapCategoryCodeDisplayText(ptFacilityAllocation.categoryCode);
    ptFacilityAllocation.facilityAllocation.reimbursableAgreementSupportRef = this.mapReimbursableAgreementSupportDisplayText(ptFacilityAllocation.facilityAllocation.reimbursableAgreementSupportRef);
    ptFacilityAllocation.facilityAllocation.sustainmentFundRef = this.facilityService.mapMainAccountCodeDisplayText(ptFacilityAllocation.facilityAllocation.sustainmentFundRef);
    ptFacilityAllocation.facilityAllocation.operationalFundRef = this.facilityService.mapMainAccountCodeDisplayText(ptFacilityAllocation.facilityAllocation.operationalFundRef);
  }

  public getAssetCategory(ptFacilityAllocation: FacilityAllocationPt): string {
    const facCodeCode = ptFacilityAllocation.categoryCode.facCodeRef.code;
    const facilityCategoryName = this.facilityService.updateFacilityCategoryName(facCodeCode);
    return facilityCategoryName;
  }

}
