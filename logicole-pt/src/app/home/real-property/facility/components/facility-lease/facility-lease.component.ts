import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {NotificationService} from '@lc-services/*';
import {FacilityService} from '../../../services/facility.service';
import {FacilityGrant} from '../../../models/facility-grant.model';
import {Subject} from 'rxjs';
import {finalize, switchMap, takeUntil, tap} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {DatePipe} from '@angular/common';
import {GrantAuthorityTypeRef} from '../../../models/grant-authority-type-ref.model';
import {GrantCapitalLeaseCriteriaRef} from '../../../models/grant-capital-lease-criteria-ref.model';
import {InstrumentTypeRef} from '../../../models/instrument-type-ref.model';
import {UtilService} from '../../../../../services/util.service';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {InstrumentAmendment} from '../../../models/instrument-amendment.model';
import {FacilityLeaseCost} from '../../../models/facility-lease-cost.model';
import {SelectOption} from '../../../../../models/select-option.model';
import {GrantStatusRef} from '../../../models/grant-status-ref.model';
import {MainAccountCodeRef} from '../../../models/main-account-code-ref.model';
import {OrganizationCodeRef} from '../../../models/organization-code-ref.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';
import {Facility} from '../../../models/facility.model';

@Component({
  selector: 'lc-facility-lease',
  templateUrl: './facility-lease.component.html'
})
export class FacilityLeaseComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public facility: Facility;
  @Input() public showNewButton: boolean;

  public confirmDeleteGrantBox: boolean = false;
  public facilityGrant: FacilityGrant;
  public facilityGrantEdit: FacilityGrant = new FacilityGrant();
  public hasEditPermission: boolean;
  public grantList: FacilityGrant[] = [];
  public grantAuthorityTypes: GrantAuthorityTypeRef[] = [];
  public grantAuthorityTypeOptions: SelectOption[] = [];
  public grantCapitalLeaseCriteriaCodes: GrantCapitalLeaseCriteriaRef[] = [];
  public instrumentTypes: InstrumentTypeRef[] = [];
  public statusCodes: GrantStatusRef[] = [];
  public isDeletingGrant: boolean = false;
  public isLoadingAllGrants: boolean = false;
  public isLoadingGrant: boolean = false;
  public isLoadingGrantAuthorityTypes: boolean = false;
  public isLoadingGrantCapitalLeaseCriteria: boolean = false;
  public isLoadingInstrumentTypes: boolean = false;
  public isLoadingGrantStatusCode: boolean = false;
  public minDate: Date;
  public newLease: boolean = false;
  public editingLease: boolean = false;
  public editingLeaseAmendments: boolean = false;

  @ViewChild('amendmentForm') public amendmentForm: NgForm;
  @ViewChild('leaseForm') public leaseForm: NgForm;

  @ViewChild('facilityLeaseWrapper')
  public facilityLeaseWrapperComponent: LcDataWrapperComponent;
  public facilityLeaseWrapperSettings: LcDataWrapperSettings = {
    id: 'facilityLeaseWrapperWrapper',
    title: 'Leases',
    filterSettings: {
      fields: [
        'instrumentNumber',
        'instrumentTypeCodeRef.code',
        'instrumentTypeCodeRef.name',
        'startDateFormatted',
        'endDateFormatted',
        'status.description',
        'status.code',
        'grantorOrganization.code',
        'grantorOrganization.name',
        'granteeOrganization.code',
        'granteeOrganization.name',
      ],
      placeholder: 'Filter...'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    headerButtons: [],
    showRefresh: true,
  };

  private newLeaseHeaderButton: LcHeaderButton = {
    actionId: 'newLease', text: 'New Lease', icon: 'fa-plus'
  };

  private facilityUpdated$: Subject<string> = new Subject<string>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityService: FacilityService,
              private arraySortPipe: ArraySortPipePipe,
              private datePipe: DatePipe,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService,
              private utilService: UtilService,
              private dateTimePipe: DmlesDateTimePipe) {

    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_LEASE_EDIT);
  }

  public ngOnInit() {
    this.getAllFacilityGrant();
    this.facilityUpdated$.next(this.facility.id);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.facilityUpdated$.next(changes.facility.currentValue.id);
      }
    }

    this.addNewLeaseHeaderButton();
  }

  private addNewLeaseHeaderButton() {
    if (this.hasEditPermission && !this.facilityService.editingAnyFacilitySection
      && this.showNewButton && this.facilityLeaseWrapperSettings.headerButtons.length === 0) {
      this.facilityLeaseWrapperSettings.headerButtons.push(this.newLeaseHeaderButton);
    }
  }

  public addAmendment(): void {
    this.facilityGrantEdit.instrumentAmendmentList.push(new InstrumentAmendment());
  }

  public addGrant() {
    this.facilityGrantEdit.facilityRef.id = this.facility.id;
    this.facilityService.addGrant(this.facilityGrantEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.facilityGrant = new FacilityGrant(result);
        this.grantList.push(result);
        this.setEditingLease(false);
        this.newLease = false;
        this.addNewLeaseHeaderButton();
      });
  }

  public addLeaseCost(): void {
    this.facilityGrantEdit.leaseCosts.unshift(new FacilityLeaseCost());
  }

  public addNewLease(): void {
    this.newLease = true;
    this.setEditingLease(true);
    this.facilityLeaseWrapperSettings.headerButtons = [];
    this.facilityGrantEdit = new FacilityGrant();
    this.facilityService.loadOrganizationCodes();
    this.facilityService.loadMainAccountCodes();
    this.loadGrantAuthorityTypes();
    this.loadGrantCapitalLeaseCriterias();
    this.loadInstrumentTypes();
    this.loadGrantStatusCodes();
  }

  public cancelEditAmendmentInfo(): void {
    this.setEditingLeaseAmendments(false);
  }

  public cancelEditFacilityLeaseInfo(): void {
    this.setEditingLease(false);

    this.newLease = false;
    this.addNewLeaseHeaderButton();
  }

  public compareById(pack1: any, pack2: any) {
    return pack1 && pack2 ? pack1.id === pack2.id : pack1 === pack2;
  }

  public confirmDelete(action: string) {
    if (action === 'Yes') {
      this.deleteLease();
    } else {
      this.confirmDeleteGrantBox = false;
      this.addNewLeaseHeaderButton();
    }
  }

  public deleteLease() {
    this.isDeletingGrant = true;
    this.facilityService.deleteFacilityGrant(this.facilityGrant.id)
      .pipe(tap(() => {
          this.isDeletingGrant = false;
          this.confirmDeleteGrantBox = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.addNewLeaseHeaderButton();
        this.grantList = this.arraySortPipe.transform(result, '-startDate').map(grant => new FacilityGrant(grant));
        this.facilityGrant = new FacilityGrant(this.grantList[0]);
      });
  }

  public editAmendmentInfo(): void {
    this.setEditingLeaseAmendments(true);
    this.facilityLeaseWrapperSettings.headerButtons = [];
    this.facilityGrantEdit = new FacilityGrant(this.facilityGrant);
  }

  public editFacilityLeaseInfo(): void {
    this.setEditingLease(true);
    this.facilityLeaseWrapperSettings.headerButtons = [];
    this.facilityGrantEdit = new FacilityGrant(this.facilityGrant);
    this.facilityService.loadOrganizationCodes();
    this.facilityService.loadMainAccountCodes();
    this.loadGrantAuthorityTypes();
    this.loadGrantCapitalLeaseCriterias();
    this.loadInstrumentTypes();
    this.loadGrantStatusCodes();
    this.setMinDate();
  }

  public setMinDate() {
    this.minDate = new Date(this.facilityGrantEdit.startDate);
    this.minDate.setDate(this.minDate.getDate() + 1);

    if (this.utilService.isNullOrEmpty(this.facilityGrantEdit.startDate)) {
      this.facilityGrantEdit.capitalLeaseCriteriaRef = new GrantCapitalLeaseCriteriaRef();
    }
  }

  public refreshAllFacilityGrant() {
    this.facilityUpdated$.next(this.facility.id);
  }

  public getAllFacilityGrant() {
    this.facilityUpdated$
      .pipe(
        switchMap(() => {
          this.isLoadingAllGrants = true;
          return this.facilityService.getFacilityGrantsByFacilityId(this.facility.id).pipe(
            finalize(() => {
              this.isLoadingAllGrants = false;
              this.addNewLeaseHeaderButton();
            })
          );
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(result => {
          this.grantList = [];
          this.facilityGrant = null;
          this.grantList = this.arraySortPipe.transform(result, '-startDate').map(grant => new FacilityGrant(grant));
          this.grantList.forEach(grant => this.populateExtraFields(grant));
          if (this.facilityLeaseWrapperComponent) {
            this.facilityLeaseWrapperComponent.populateDataList(this.grantList);
            if (this.utilService.isNullOrEmpty(this.facilityGrant) && this.grantList.length > 0) {
              this.facilityGrant = new FacilityGrant(this.grantList[0]);
            }
          }
        }
      );
  }

  public getGrant(grantId: string) {
    this.isLoadingGrant = true;
    this.facilityService.getCurrentFacilityGrantById(grantId)
      .pipe(tap(() => {
          this.isLoadingGrant = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
          this.facilityGrant = new FacilityGrant(result);
        }
      );
  }

  public grantsDataDisplayUpdated(data: any): void {
    this.grantList = data.length ? data : [];
  }

  public setFacilityGrant(grant: FacilityGrant) {
    if (!this.confirmDeleteGrantBox &&
      !this.editingLease &&
      !this.editingLeaseAmendments) {
      this.getGrant(grant.id);
    }
  }

  public showConfirmDeleteGrantBox() {
    this.confirmDeleteGrantBox = true;
    this.facilityLeaseWrapperSettings.headerButtons = [];
  }

  public isCapitalLeaseCriteriaRequired() {
    let required = false;
    if (this.facilityGrantEdit.startDate) {
      required = true;
    }
    return required;
  }

  public isStartDateRequired() {
    let required = false;
    if (this.facility.rpaInterestTypeRef.code === 'LEAS' &&
      this.facility.rpaOperationalStatusRef.code !== 'TBA') {
      required = true;
    }
    return required;
  }

  public isTenantImprovementRequired() {
    let required = false;
    if (this.facility.rpaInterestTypeRef.code === 'LEAS' &&
      this.facilityGrantEdit.startDate) {
      required = true;
    }
    return required;
  }

  private populateExtraFields(grant: FacilityGrant) {
    if (!grant['startDateFormatted']) {
      grant['startDateFormatted'] = this.dateTimePipe.transform(grant.startDate);
    }
    if (!grant['endDateFormatted']) {
      grant['endDateFormatted'] = this.dateTimePipe.transform(grant.endDate);
    }
  }

  public isDifferencesWithRpim(grantToCompare: FacilityGrant) {
    let isDifference = false;
    if (this.facilityService.rpimGrant && !this.newLease) {
      if (this.isDifferenceWithRpimDate(grantToCompare.startDate, this.facilityService.rpimGrant.grantStartDate)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimDate(grantToCompare.endDate, this.facilityService.rpimGrant.grantEndDate)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimDate(grantToCompare.actualTerminationDate, this.facilityService.rpimGrant.grantActualTerminationDate)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.grantorOrganizationCode, grantToCompare.grantorOrganization.code)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.granteeOrganizationCode, grantToCompare.granteeOrganization.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimCostAmount(grantToCompare.annualCostAmt, this.facilityService.rpimGrant.grantAnnualCostAmount)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimInd(grantToCompare.maintenanceInd, this.facilityService.rpimGrant.grantMaintenanceIndicator)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimInd(grantToCompare.improvementAllowInd, this.facilityService.rpimGrant.grantTenantImprovementAllowanceIndicator)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimInd(grantToCompare.parkingInd, this.facilityService.rpimGrant.grantParkingIndicator)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.grantCancellationNotificationPeriodQuantity, grantToCompare.cancellationNotificationTx)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.grantAuthorityTypeCode, grantToCompare.authorityTypeRef.code)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.grantCapitalLeaseCriteriaCode, grantToCompare.capitalLeaseCriteriaRef.code)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.grantProgramFundCode, grantToCompare.programFundCode.code)) {
        isDifference = true;
      }
      if (this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimGrant.grantStatusCode, grantToCompare.status.code)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimDate(lcDate, rpimDate) {
    let isDifference = false;
    if (this.facilityService.rpimGrant) {
      if (rpimDate && this.facilityService.doesRpirDataContainError(rpimDate)) {
        isDifference = true;
      } else if (rpimDate && lcDate) {
        const rpimDateFormated = this.datePipe.transform(rpimDate, ContentConstants.FORMAT_DATE);
        const currDate = this.datePipe.transform(lcDate, ContentConstants.FORMAT_DATE);
        if (rpimDateFormated !== currDate) {
          isDifference = true;
        }
      } else if (rpimDate !== '' && (lcDate === undefined || lcDate === null)) {
        isDifference = true;
      } else if (rpimDate === '' && lcDate !== undefined && lcDate !== null && lcDate !== '') {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCostAmount(lcCost, rpimCost) {
    let isDifference = false;
    if (this.facilityService.rpimGrant && rpimCost) {
      if (this.facilityService.doesRpirDataContainError(rpimCost)) {
        isDifference = true;
      } else {
        const rpimAmount: number = parseFloat(rpimCost);
        if (!isNaN(rpimAmount) && rpimAmount !== lcCost) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimInd(lcBoolean, rpimInd) {
    let isDifference = false;
    if (this.facilityService.rpimGrant && rpimInd) {
      if (!this.facilityService.doesRpirDataContainError(rpimInd)) {
        const rpimBoolean = rpimInd.toUpperCase() === ('Y');
        if (lcBoolean !== rpimBoolean) {
          isDifference = true;
        }
      }
    } else if (this.facilityService.isRpirNotNullButValueNull(rpimInd, lcBoolean)) {
      isDifference = true;
    }
    return isDifference;
  }

  public setGrantStartDateToRpir(): void {
    if (this.facilityService.rpimGrant.grantStartDate) {
      const setDate = new Date(this.datePipe.transform(this.facilityService.rpimGrant.grantStartDate, 'MM/dd/yyyy'));
      this.facilityGrantEdit.startDate = setDate;
    } else if (this.facilityService.rpimGrant.grantStartDate === undefined || this.facilityService.rpimGrant.grantStartDate === null ||
      this.facilityService.rpimGrant.grantStartDate === '') {
      this.facilityGrantEdit.startDate = null;
    }
  }

  public setGrantEndDateToRpir(): void {
    if (this.facilityService.rpimGrant.grantEndDate) {
      const setDate = new Date(this.datePipe.transform(this.facilityService.rpimGrant.grantEndDate, 'MM/dd/yyyy'));
      this.facilityGrantEdit.endDate = setDate;
    } else if (this.facilityService.rpimGrant.grantEndDate === undefined || this.facilityService.rpimGrant.grantEndDate === null ||
      this.facilityService.rpimGrant.grantEndDate === '') {
      this.facilityGrantEdit.endDate = null;
    }
  }

  public setGrantTerminationDateToRpir(): void {
    if (this.facilityService.rpimGrant.grantActualTerminationDate) {
      const setDate = new Date(this.datePipe.transform(this.facilityService.rpimGrant.grantActualTerminationDate, 'MM/dd/yyyy'));
      this.facilityGrantEdit.actualTerminationDate = setDate;
    } else if (this.facilityService.rpimGrant.grantActualTerminationDate === undefined || this.facilityService.rpimGrant.grantActualTerminationDate === null ||
      this.facilityService.rpimGrant.grantActualTerminationDate === '') {
      this.facilityGrantEdit.actualTerminationDate = null;
    }
  }

  public setGrantOrganizationToRpir(): void {
    if (this.facilityService.rpimGrant.grantorOrganizationCode) {
      for (let i: number = 0; i < this.facilityService.organizationCodeRefs.length; i++) {
        if (this.facilityService.organizationCodeRefs[i].code === this.facilityService.rpimGrant.grantorOrganizationCode) {
          this.facilityGrantEdit.grantorOrganization = this.facilityService.organizationCodeRefs[i];
          break;
        }
      }
    } else if (this.facilityService.rpimGrant.grantorOrganizationCode === undefined || this.facilityService.rpimGrant.grantorOrganizationCode === null ||
      this.facilityService.rpimGrant.grantorOrganizationCode === '') {
      this.facilityGrantEdit.grantorOrganization = null;
    }
  }

  public setGrantAnnualCostAmountFromRPIR(): void {
    if (this.facilityService.rpimGrant && this.facilityService.rpimGrant.grantAnnualCostAmount) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimGrant.grantAnnualCostAmount)) {
        this.facilityGrantEdit.annualCostAmt = null;
      } else {
        this.facilityGrantEdit.annualCostAmt = this.facilityService.getCostAmount(this.facilityService.rpimGrant.grantAnnualCostAmount);
      }
    }
  }

  public setGranteeOrganizationToRpir(): void {
    if (this.facilityService.rpimGrant.granteeOrganizationCode) {
      for (let i: number = 0; i < this.facilityService.organizationCodeRefs.length; i++) {
        if (this.facilityService.organizationCodeRefs[i].code === this.facilityService.rpimGrant.granteeOrganizationCode) {
          this.facilityGrantEdit.granteeOrganization = this.facilityService.organizationCodeRefs[i];
          break;
        }
      }
    } else if (this.facilityService.rpimGrant.granteeOrganizationCode === undefined || this.facilityService.rpimGrant.granteeOrganizationCode === null ||
      this.facilityService.rpimGrant.granteeOrganizationCode === '') {
      this.facilityGrantEdit.granteeOrganization = null;
    }
  }

  public setGrantStatusToRpir(): void {
    if (this.facilityService.rpimGrant.grantStatusCode) {
      for (let i: number = 0; i < this.statusCodes.length; i++) {
        if (this.statusCodes[i].code === this.facilityService.rpimGrant.grantStatusCode) {
          this.facilityGrantEdit.status = this.statusCodes[i];
          break;
        }
      }
    } else if (this.facilityService.rpimGrant.grantStatusCode === undefined || this.facilityService.rpimGrant.grantStatusCode === null ||
      this.facilityService.rpimGrant.grantStatusCode === '') {
      this.facilityGrantEdit.status = null;
    }
  }

  public getIndicator(rpimInd): boolean {
    if (rpimInd) {
      if (this.facilityService.doesRpirDataContainError(rpimInd)) {
        return null;
      } else {
        return rpimInd.toUpperCase() === 'Y';
      }
    } else {
      return null;
    }
  }

  public setAuthorityTypeToRpir(): void {
    if (this.facilityService.rpimGrant.grantAuthorityTypeCode) {
      for (let i: number = 0; i < this.grantAuthorityTypes.length; i++) {
        if (this.grantAuthorityTypes[i].code === this.facilityService.rpimGrant.grantAuthorityTypeCode) {
          this.facilityGrantEdit.authorityTypeRef = this.grantAuthorityTypes[i];
          break;
        }
      }
    } else if (this.facilityService.rpimGrant.grantAuthorityTypeCode === undefined || this.facilityService.rpimGrant.grantAuthorityTypeCode === null ||
      this.facilityService.rpimGrant.grantAuthorityTypeCode === '') {
      this.facilityGrantEdit.authorityTypeRef = null;
    }
  }

  public setCapitalLeaseCriteriaToRpir(): void {
    if (this.facilityService.rpimGrant.grantCapitalLeaseCriteriaCode) {
      for (let i: number = 0; i < this.grantCapitalLeaseCriteriaCodes.length; i++) {
        if (this.grantCapitalLeaseCriteriaCodes[i].code === this.facilityService.rpimGrant.grantCapitalLeaseCriteriaCode) {
          this.facilityGrantEdit.capitalLeaseCriteriaRef = this.grantCapitalLeaseCriteriaCodes[i];
          break;
        }
      }
    } else if (this.facilityService.rpimGrant.grantCapitalLeaseCriteriaCode === undefined || this.facilityService.rpimGrant.grantCapitalLeaseCriteriaCode === null ||
      this.facilityService.rpimGrant.grantCapitalLeaseCriteriaCode === '') {
      this.facilityGrantEdit.capitalLeaseCriteriaRef = null;
    }
  }

  public setProgramFundToRpir(): void {
    if (this.facilityService.rpimGrant.grantProgramFundCode) {
      for (let i: number = 0; i < this.facilityService.mainAccountCodeRefs.length; i++) {
        if (this.facilityService.mainAccountCodeRefs[i].code === this.facilityService.rpimGrant.grantProgramFundCode) {
          this.facilityGrantEdit.programFundCode = this.facilityService.mainAccountCodeRefs[i];
          break;
        }
      }
    } else if (this.facilityService.rpimGrant.grantProgramFundCode === undefined || this.facilityService.rpimGrant.grantProgramFundCode === null ||
      this.facilityService.rpimGrant.grantProgramFundCode === '') {
      this.facilityGrantEdit.programFundCode = null;
    }
  }


  public removeMarkedForDeleteAmendments() {
    this.facilityGrantEdit.instrumentAmendmentList = this.facilityGrantEdit.instrumentAmendmentList.filter(amend => !amend.isMarkedForDelete);
  }

  public removeMarkedForDeleteCosts() {
    this.facilityGrantEdit.leaseCosts = this.facilityGrantEdit.leaseCosts.filter(cost => !cost.isMarkedForDelete);
  }

  public saveLease() {
    if (this.leaseForm.invalid) {
      let errorMesg = this.utilService.getFormValidationError(this.leaseForm);
      if (this.utilService.isNullOrEmpty(errorMesg)) {
        errorMesg = 'Missing required data';
      }
      this.notificationService.warningMsg(errorMesg);
      return false;
    }
    if (this.facilityGrantEdit.granteeOrganization && this.facilityGrantEdit.grantorOrganization &&
      this.facilityGrantEdit.granteeOrganization.id === this.facilityGrantEdit.grantorOrganization.id) {
      this.notificationService.warningMsg('Grantor and Grantee Organizations cannot be the same');
      return false;
    }
    this.removeMarkedForDeleteCosts();
    if (this.utilService.isNullOrEmpty(this.facilityGrantEdit.instrumentNumber)) {
      this.facilityGrantEdit.instrumentAmendmentList.forEach(amend => {
        amend.amendmentNumber = null;
      });
    }
    if (this.utilService.isNullOrEmpty(this.facilityGrantEdit.startDate)) {
      this.facilityGrantEdit.capitalLeaseCriteriaRef = new GrantCapitalLeaseCriteriaRef();
    }
    this.updateRefsIfNull();
    if (this.facilityGrantEdit.id) {
      this.updateFacilityGrant();
    } else {
      this.addGrant();
    }
  }

  public updateFacilityAmendments() {
    if (this.amendmentForm.invalid) {
      this.notificationService.warningMsg(this.utilService.getFormValidationError(this.amendmentForm));
      return false;
    } else {
      this.removeMarkedForDeleteAmendments();
      this.facilityService.updateFacilityGrantAmendments(this.facilityGrantEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.facilityGrant = new FacilityGrant(result);
          this.setEditingLeaseAmendments(false);
        });
    }
  }

  public updateFacilityGrant() {
    this.facilityService.updateFacilityGrant(this.facilityGrantEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.facilityGrant = new FacilityGrant(result);
        this.setEditingLease(false);
        this.addNewLeaseHeaderButton();
        for (let i = 0; i < this.grantList.length; i++) {
          if (this.grantList[i].id === this.facilityGrant.id) {
            this.grantList[i] = this.facilityGrant;
            break;
          }
        }
      });
  }

  private updateRefsIfNull() {
    if (typeof this.facilityGrantEdit.programFundCode === 'string') {
      this.facilityGrantEdit.programFundCode = new MainAccountCodeRef();
    }
    if (typeof this.facilityGrantEdit.grantorOrganization === 'string') {
      this.facilityGrantEdit.grantorOrganization = new OrganizationCodeRef();
    }
    if (typeof this.facilityGrantEdit.granteeOrganization === 'string') {
      this.facilityGrantEdit.granteeOrganization = new OrganizationCodeRef();
    }
    if (typeof this.facilityGrantEdit.instrumentTypeCodeRef === 'string') {
      this.facilityGrantEdit.instrumentTypeCodeRef = new InstrumentTypeRef();
    }
    if (typeof this.facilityGrantEdit.authorityTypeRef === 'string') {
      this.facilityGrantEdit.authorityTypeRef = new GrantAuthorityTypeRef();
    }
    if (typeof this.facilityGrantEdit.capitalLeaseCriteriaRef === 'string') {
      this.facilityGrantEdit.capitalLeaseCriteriaRef = new GrantCapitalLeaseCriteriaRef();
    }
    if (typeof this.facilityGrantEdit.status === 'string') {
      this.facilityGrantEdit.status = new GrantStatusRef();
    }
  }

  public trackByCode(index: number, type: any): string {
    return type.code;
  }

  public trackByIndex = (index: number): number => {
    return index;
  }

  private loadGrantAuthorityTypes() {
    if (this.grantAuthorityTypeOptions.length === 0) {
      this.isLoadingGrantAuthorityTypes = true;
      this.realPropertyLookupService.getGrantAuthorityTypes()
        .pipe(tap(() => {
            this.isLoadingGrantAuthorityTypes = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(types => {
          this.grantAuthorityTypes = this.arraySortPipe.transform(types, 'code');
        });
    }
  }

  private loadGrantCapitalLeaseCriterias() {
    if (this.grantCapitalLeaseCriteriaCodes.length === 0) {
      this.isLoadingGrantCapitalLeaseCriteria = true;
      this.realPropertyLookupService.getGrantCapitalLeaseCriteriaCodes()
        .pipe(tap(() => {
            this.isLoadingGrantCapitalLeaseCriteria = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(types => {
          this.grantCapitalLeaseCriteriaCodes = this.arraySortPipe.transform(types, 'code');
        });
    }
  }

  private loadInstrumentTypes() {
    if (this.instrumentTypes.length === 0) {
      this.isLoadingInstrumentTypes = true;
      this.realPropertyLookupService.getInstrumentTypes()
        .pipe(tap(() => {
            this.isLoadingInstrumentTypes = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(types => {
          this.instrumentTypes = this.arraySortPipe.transform(types, 'code');
        });
    }
  }

  private loadGrantStatusCodes() {
    if (this.statusCodes.length === 0) {
      this.isLoadingGrantStatusCode = true;
      this.realPropertyLookupService.getGrantStatusCodes()
        .pipe(tap(() => {
            this.isLoadingGrantStatusCode = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(types => {
          this.statusCodes = this.arraySortPipe.transform(types, 'code');
        });
    }
  }

  private setEditingLease(isEditing: boolean): void {
    this.editingLease = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private setEditingLeaseAmendments(isEditing: boolean): void {
    this.editingLeaseAmendments = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
