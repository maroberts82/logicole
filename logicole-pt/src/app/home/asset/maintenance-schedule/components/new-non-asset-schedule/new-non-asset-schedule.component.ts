import {ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {Schedule} from '../../models/schedule.model';
import {MaintenanceProcedureRef} from '../../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {ScheduleBusinessContact} from '../../models/schedule-business-contact.model';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Recurrence} from '../../../../../models/recurrence/recurrence.model';
import {SkillRef} from '../../../maintenance-procedures/models/skill-ref.model';
import {Site} from '../../../../real-property/models/site.model';
import {SpaceRef} from '../../../../real-property/space/models/space-ref.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';
import {FacilitySummary} from '../../../../real-property/models/facility-summary.model';
import {RoomSummary} from '../../../../real-property/space/models/room-summary.model';
import {Personnel} from '../../../../utilities/business-contacts/models/personnel.model';
import {BusinessContact} from '../../../../utilities/business-contacts/models/business-contact.model';
import {BusinessContactsService} from '../../../../utilities/business-contacts/services/business-contacts.service';
import {Service} from '../../../../utilities/business-contacts/models/service.model';
import {SiteRef} from '../../../../real-property/models/site-ref.model';
import {RouteConstants} from '@lc-constants/*';
import {AssetGroup} from '../../../asset-management/models/asset-group.model';
import {AssetGroupRef} from '../../models/asset-group-ref.model';
import {AssetSummary} from '../../../asset-management/models/asset-summary.model';
import {NomenclatureRef} from '../../../classification/nomenclature/models/nomenclature-ref.model';
import {FacilitySystemRef} from '../../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../maintenance-procedures/models/assembly-category-ref.model';
import {NomenclatureForDropdown} from '../../../classification/nomenclature/models/nomenclature-for-dropdown.model';
import {RealPropertyFundingNodeSummary} from '../../../../real-property/models/real-property-funding-node-summary.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {RealPropertyFunding} from '../../../../real-property/models/real-property-funding.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {RecurrenceType} from '../../../../../models/recurrence/recurrence-type.model';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';

class PersonnelWrapper extends Personnel {
  public text?: string;
}

@Component({
  selector: 'lc-new-non-asset-schedule',
  templateUrl: './new-non-asset-schedule.component.html'
})

export class NewNonAssetScheduleComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('newNonAssetScheduleForm') public newNonAssetScheduleForm: NgForm;

  public overrideSchedules: Schedule[] = new Array<Schedule>();
  @ViewChild('overrideStartDateMessageBox', {static: true})
  public overrideStartDateMessageBox: LcMessageBoxComponent;
  public overrideStartDateMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('saveModifiedScheduleMessageBox', {static: true})
  public saveModifiedScheduleMessageBox: LcMessageBoxComponent;
  public modifiedScheduleMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false
  };

  public newSchedule: Schedule = new Schedule();

  public nomenclatureRef: NomenclatureRef;
  public facilitySystemRef: FacilitySystemRef;
  public facilitySubsystemRef: FacilitySubsystemRef;
  public assemblyCategoryRef: AssemblyCategoryRef;

  public nomenclatureOptions: NomenclatureForDropdown[] = [];
  public loadingNomenclatureOptions: boolean = false;
  public nomenclatureSearchInput: string = '';

  public procedureOptions: MaintenanceProcedureRef[] = [];
  public isLoadingProcedureOptions: boolean;

  public businessContactOptions: ScheduleBusinessContact[] = [];
  public isLoadingBusinessContactOptions: boolean;

  public personnelOptions: Personnel[] = [];

  public minDate: Date;
  public maxDate: Date;
  private originalNewStartDate: Date;
  private acceptStartDateOverride: boolean;
  public overrideStartDateMessage: string;
  private overrideStartDateOverride: boolean = false;

  public isLoadingSites: boolean;
  public siteOptions: Site[] = [];
  public selectedSite: Site;
  public selectedSiteName: string;

  public isLoadingFacilities: boolean;
  public facilityOptions: FacilitySummary[] = [];
  public selectedFacility: FacilitySummary;
  public selectedFacilityName: string;

  public isLoadingRooms: boolean;
  public roomOptions: RoomSummary[] = [];
  public selectedRooms: RoomSummary[] = [];

  public isAssetSelectionRequired: boolean;
  public isRoomSelectionDisabled: boolean;

  public projectCenterOptions: RealPropertyFundingNodeSummary[] = [];
  public laborProjectCenterSelectedOption: RealPropertyFundingNodeSummary;
  public materialProjectCenterSelectedOption: RealPropertyFundingNodeSummary;

  public laborExpenseCenterOptions: Array<any> = [];
  public materialExpenseCenterOptions: RealPropertyFundingNodeSummary[];
  public laborExpenseCenterSelectedOption: RealPropertyFundingNodeSummary;
  public materialExpenseCenterSelectedOption: RealPropertyFundingNodeSummary;

  public commodityCodeOptions: Array<any> = [];
  public laborCommodityCodeSelectedOption: CommodityCodeRef;
  public materialCommodityCodeSelectedOption: CommodityCodeRef;


  constructor(private stateNavigationService: StateNavigationService,
              private currencyPipe: CurrencyPipe,
              private maintenanceScheduleApiService: MaintenanceScheduleApiService,
              private utilService: UtilService,
              private datePipe: DatePipe,
              private notificationService: NotificationService,
              private maintenanceScheduleService: MaintenanceScheduleService) {

  }

  public ngOnInit() {
    this.newSchedule = new Schedule();
    this.clearBusinessContacts();
    this.clearPersonnel();
    this.clearSiteAndFacilitySelections();
    this.clearFundingSources();
    this.loadSiteOptions();
    this.loadNomenclatureDropdown();
    this.loadProcedureDropdownForRegulatoryCompliance();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setNomenclature(selectedNomenclature: any): void {
    if (this.utilService.isStringNullOrEmpty(selectedNomenclature)) {
      this.clearNomenclatureRelatedFields();
      this.loadProcedureDropdownForRegulatoryCompliance();
      return;
    }
    const nomenclatureRef = new NomenclatureRef(selectedNomenclature);
    this.maintenanceScheduleApiService.getNomenclatureById(nomenclatureRef.id).subscribe(nomenclature => {
      this.nomenclatureRef = nomenclatureRef;
      this.facilitySystemRef = nomenclature.facilitySystemRef;
      this.facilitySubsystemRef = nomenclature.facilitySubsystemRef;
      this.assemblyCategoryRef = nomenclature.assemblyCategoryRef;
      this.loadProcedureDropdownForNomenclature();
    });
  }

  public clearNomenclatureRelatedFields(): void {
    this.nomenclatureRef = null;
    this.facilitySystemRef = null;
    this.facilitySubsystemRef = null;
    this.assemblyCategoryRef = null;
  }

  private loadNomenclatureDropdown() {
    this.loadingNomenclatureOptions = true;
    this.maintenanceScheduleApiService.getNomenclaturesForDropdown()
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
        this.nomenclatureOptions = data.map(nomenclatureOption => {
          return {
            ...nomenclatureOption,
            optionValue: this.formatNomenclatureOption(nomenclatureOption)
          };
        });
        this.loadingNomenclatureOptions = false;
      });
  }

  private formatNomenclatureOption(nfd: NomenclatureForDropdown): string {
    const dash = ' - ';
    const slashes = ' // ';
    const nomenString = nfd.nomenclatureCode + dash + nfd.nomenclatureText;
    const facSystemString = nfd.facilitySystemCode + dash + nfd.facilitySystemDescription;
    const facSubsystemString = nfd.facilitySubsystemCode + dash + nfd.facilitySubsystemDescription;
    const assemblyCatString = nfd.assemblyCategoryCode + dash + nfd.assemblyCategoryDescription;

    return (nomenString + slashes + facSystemString + slashes + facSubsystemString + slashes + assemblyCatString);
  }

  private loadProcedureDropdownForNomenclature(): void {
    this.isLoadingProcedureOptions = true;
    this.maintenanceScheduleApiService.getProcedureRefsForNomenclature(this.nomenclatureRef.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingProcedureOptions = false)
    ).subscribe((procedureRefs: MaintenanceProcedureRef[]) => {
      this.procedureOptions = this.utilService.sortByName(procedureRefs, 'procedureIdentifier');
      if (this.utilService.isArrayNullOrEmpty(this.procedureOptions)) {
        this.newSchedule.maintenanceProcedureRef = null;
      } else if (!this.utilService.isNullOrUndefined(this.newSchedule.maintenanceProcedureRef)) {
        let newOptionsContainsCurrentlySelectedProcedure = false;
        for (let i = 0; i < this.procedureOptions.length; i++) {
          if (this.procedureOptions[i].id === this.newSchedule.maintenanceProcedureRef.id) {
            newOptionsContainsCurrentlySelectedProcedure = true;
            break;
          }
        }
        if (!newOptionsContainsCurrentlySelectedProcedure) {
          this.newSchedule.maintenanceProcedureRef = null;
        }
      }
      this.isLoadingProcedureOptions = false;
    });
  }

  private loadProcedureDropdownForRegulatoryCompliance(): void {
    this.isLoadingProcedureOptions = true;
    this.maintenanceScheduleApiService.getRegulatoryComplianceProcedureRefs().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingProcedureOptions = false)
    ).subscribe((procedureRefs: MaintenanceProcedureRef[]) => {
      this.procedureOptions = this.utilService.sortByName(procedureRefs, 'procedureIdentifier');
      if (this.utilService.isArrayNullOrEmpty(this.procedureOptions)) {
        this.newSchedule.maintenanceProcedureRef = null;
      } else if (!this.utilService.isNullOrUndefined(this.newSchedule.maintenanceProcedureRef)) {
        let newOptionsContainsCurrentlySelectedProcedure = false;
        for (let i = 0; i < this.procedureOptions.length; i++) {
          if (this.procedureOptions[i].id === this.newSchedule.maintenanceProcedureRef.id) {
            newOptionsContainsCurrentlySelectedProcedure = true;
            break;
          }
        }
        if (!newOptionsContainsCurrentlySelectedProcedure) {
          this.newSchedule.maintenanceProcedureRef = null;
        }
      }
      this.isLoadingProcedureOptions = false;
    });
  }

  public onProcedureChange($event: MaintenanceProcedureRef) {
    this.isAssetSelectionRequired = !this.utilService.isNullOrEmpty($event) && $event.procedureType !== 'Regulatory Compliance';
    this.loadBusinessContacts($event);
    this.setRecurrence($event);
    this.resetEquipment();
  }

  private loadBusinessContacts(maintenanceProcedureRef: MaintenanceProcedureRef): void {
    if (maintenanceProcedureRef && maintenanceProcedureRef.skillRef && maintenanceProcedureRef.skillRef.id) {
      this.isLoadingBusinessContactOptions = true;
      this.maintenanceScheduleApiService.getMaintenanceBusinessContactsBySkill(maintenanceProcedureRef.skillRef.id).pipe(
        tap(() => {
          this.isLoadingBusinessContactOptions = false;
        }),
        takeUntil(this.destroy$)
      ).subscribe((businessContacts: BusinessContact[]) => {
        this.businessContactOptions = this.utilService.sortByName(businessContacts, 'name');
      });
    } else {
      this.clearBusinessContacts();
      this.clearPersonnel();
      this.clearFundingSources();
    }
  }

  private setRecurrence(maintenanceProcedureRef: MaintenanceProcedureRef): void {
    if (maintenanceProcedureRef && maintenanceProcedureRef.frequencyRef && maintenanceProcedureRef.frequencyRef.recurrenceType) {
      this.newSchedule.recurrence = new Recurrence({
        recurrenceType: maintenanceProcedureRef.frequencyRef.recurrenceType,
        recurEvery: maintenanceProcedureRef.frequencyRef.recurEvery
      });
    } else {
      this.newSchedule.recurrence = new Recurrence();
    }
  }


  private fetchOverrideSchedules(): void {
    this.overrideSchedules = new Array<Schedule>();
    this.overrideStartDateOverride = false;
    if (this.isRecurrenceMonthlyOrEveryYear(this.newSchedule)
      && this.newSchedule.assetRefs && this.newSchedule.assetRefs.length > 0) {
      this.maintenanceScheduleService.getYearlyAndMonthlySchedulesByAssetAndSkill(this.newSchedule).pipe(
        takeUntil(this.destroy$)
      ).subscribe((response) => {
        this.overrideSchedules = response;
        const schedule = this.newSchedule;
        for (const overrideSchedule of this.overrideSchedules) {
          if (!this.utilService.areDatesEqual(overrideSchedule.startDate, schedule.startDate)) {
            this.originalNewStartDate = overrideSchedule.startDate;
            this.overrideStartDateOverride = true;
            this.overrideStartDateMessage = 'Changing the start date will change the start date on all other schedules included in the '
              + 'subordinate roll-up process for this combination of Equipment / Equipment Group and skill. Do you want to continue?';
            this.overrideStartDateMessageBox.showDialog();
            break;
          }
        }
        if (!this.overrideStartDateOverride) {
          this.saveSchedule('OK');
        }
      });
    } else {
      this.saveSchedule('OK');
    }

  }

  public setStartDate(newValue?): void {
    if (newValue) {
      newValue.setHours(0, 0, 0, 0);
    }
    if (this.maintenanceScheduleService.isDateValid(newValue)) {
      this.newSchedule.startDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
      this.utilService.setTimeToZero(this.newSchedule.startDate);
    } else {
      this.newSchedule.startDate = null;
    }
  }

  private isRecurrenceMonthlyOrEveryYear(schedule: Schedule): boolean {
    return schedule.recurrence.recurrenceType === RecurrenceType.MONTHLY
      || (schedule.recurrence.recurrenceType === RecurrenceType.ANNUALLY && schedule.recurrence.recurEvery === 1);
  }

  private clearBusinessContacts(): void {
    this.businessContactOptions = [];
    this.newSchedule.scheduleBusinessContact = new ScheduleBusinessContact();
  }

  private clearFundingSources(): void {
    this.projectCenterOptions = [];
    this.laborExpenseCenterOptions = [];
    this.materialExpenseCenterOptions = [];
    this.commodityCodeOptions = [];
    this.laborProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.materialProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    this.materialCommodityCodeSelectedOption = new CommodityCodeRef();
  }

  public onBusinessContactChange(businessContact: BusinessContact) {
    this.clearPersonnel();
    if (!this.utilService.isNullOrEmpty(businessContact) && !this.utilService.isStringNullOrEmpty(businessContact.id)) {
      this.maintenanceScheduleApiService.getBusinessContactRef(businessContact.id).subscribe(businessContactRef => {
        const skillRef = this.newSchedule.maintenanceProcedureRef.skillRef;
        const serviceForSkill = this.getServiceForSkill(businessContact, skillRef);
        const primaryContact = BusinessContactsService.getPrimaryContact(businessContact);
        this.newSchedule.scheduleBusinessContact = new ScheduleBusinessContact({
          businessContactRef: businessContactRef,
          contactName: `${primaryContact.firstName} ${primaryContact.lastName}`,
          services: serviceForSkill
        });
        this.buildPersonnelOptions(businessContact.services);
        this.personnelOptions.push(...this.getContactPersonnel(businessContact));
      });
    } else {
      this.newSchedule.scheduleBusinessContact = new ScheduleBusinessContact();
    }
  }

  private getContactPersonnel(businessContact: BusinessContact): Personnel[] {
    return businessContact.contacts.filter(r => !r.isDeleted).map(contact => {
      const newPersonnel = new Personnel();
      newPersonnel.contact = contact;
      newPersonnel.address = businessContact.address;
      return {
        ...newPersonnel,
        text: `${contact.firstName} ${contact.lastName}`
      };
    })
  }

  private getServiceForSkill(businessContact: BusinessContact, skillRef: SkillRef) {
    return businessContact.services.find(contact => contact.skillRef.id === skillRef.id);
  }

  private buildPersonnelOptions(services: Service[]): void {
    if (!this.utilService.isNullOrEmpty(services)) {
      services.forEach(service => {
        const unsortedPersonnelOptions = service.personnel.filter(personnel => personnel.contact && !personnel.contact.isDeleted)
          .map(personnel => this.getPersonnelWrapper(personnel));
        this.personnelOptions.push(...unsortedPersonnelOptions);
      })
      this.personnelOptions = this.utilService.sortByName(this.personnelOptions, 'text');
    } else {
      this.personnelOptions = [];
    }
  }

  private clearPersonnel(): void {
    this.personnelOptions = [];
    this.newSchedule.scheduleBusinessContact.personnel = new Personnel();
  }

  public onPersonnelChange($event: PersonnelWrapper) {
    this.newSchedule.scheduleBusinessContact.personnel = $event;
  }

  private clearSiteAndFacilitySelections(): void {
    this.selectedSite = null;
    this.selectedSiteName = null;
    this.selectedFacility = null;
    this.selectedFacilityName = null;
  }

  public onSiteSelected(site: Site): void {
    this.selectedSite = site;

    if (!this.utilService.isNullOrEmpty(this.selectedSite)) {
      this.selectedSiteName = this.selectedSite.name;
      this.selectedFacilityName = null;
      this.newSchedule.siteRef = new SiteRef();
      this.newSchedule.siteRef.name = this.selectedSite.name;
      this.newSchedule.siteRef.id = this.selectedSite.id;
      this.newSchedule.siteRef.rpsuid = this.selectedSite.rpsuid;
      this.loadFacilityOptions(site.rpsuid);
    } else {
      this.clearSiteAndFacilitySelections();
      this.loadFacilityOptions(null);
    }

    this.resetEquipment();
  }

  public onFacilitySelected(facility: FacilitySummary): void {
    this.selectedFacility = facility;

    if (!this.utilService.isNullOrEmpty(this.selectedFacility)) {
      this.selectedFacilityName = this.selectedFacility.name;
      this.newSchedule.facilityRef = new FacilityRef();
      this.newSchedule.facilityRef.id = this.selectedFacility.id;
      this.newSchedule.facilityRef.facilityNumber = this.selectedFacility.facilityNumber;
      this.newSchedule.facilityRef.name = this.selectedFacility.name;
      this.newSchedule.facilityRef.siteDodaac = this.selectedFacility.siteRef.rpsuid;
      this.loadRoomOptions(this.selectedFacility.id);
      this.loadProjectCenters(this.selectedFacility.managedByNodeRef.id);
      this.loadCommodityCodes(this.selectedFacility.managedByNodeRef.id);
    } else {
      this.selectedFacilityName = null;
      this.newSchedule.facilityRef = new FacilityRef();
      this.loadRoomOptions(null);
    }

    this.resetEquipment();
  }

  private loadSiteOptions(): void {
    this.isLoadingSites = true;
    this.siteOptions = [];
    this.maintenanceScheduleApiService.getAllSites().pipe(
      takeUntil(this.destroy$)
    ).subscribe(sites => {
      if (!this.utilService.isArrayNullOrEmpty(sites)) {
        this.siteOptions = this.utilService
          .sortResults(sites.filter(site => site.isRecordActive), 'name', true)
          .map(site => {
            return {
              ...site,
              displayName: site.rpsuid + ' - ' + site.name
            };
          });
      }
      this.isLoadingSites = false;
    });
  }

  private loadFacilityOptions(rpsuid: string): void {
    this.isLoadingFacilities = true;
    this.facilityOptions = [];
    this.selectedFacility = null;
    this.selectedFacilityName = null;
    this.roomOptions = [];
    this.selectedRooms = [];

    if (!this.utilService.isStringNullOrEmpty(rpsuid)) {
      this.maintenanceScheduleApiService.getActiveFacilitiesBySiteUid(rpsuid).pipe(
        takeUntil(this.destroy$)
      ).subscribe(facilities => {
        this.facilityOptions = this.utilService
          .sortResults(facilities, 'name', true)
          .map(facility => {
            return {
              ...facility,
              displayName: facility.facilityNumber + ' - ' + facility.name
            };
          });
        this.isLoadingFacilities = false;
      });
    } else {
      this.isLoadingFacilities = false;
    }
  }

  private loadRoomOptions(facilityId: string): void {
    this.isLoadingRooms = true;
    this.selectedRooms = [];
    this.roomOptions = [];

    if (!this.utilService.isStringNullOrEmpty(facilityId)) {
      this.maintenanceScheduleApiService.getRoomSummariesByFacilityId(facilityId, 'ACTIVE')
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isLoadingRooms = false;
        }))
        .subscribe(rooms => {
          if (!this.utilService.isArrayNullOrEmpty(rooms)) {
            this.roomOptions = this.utilService.sortResults(rooms, 'roomDropdownText', true);
          }
        });
    } else {
      this.isLoadingRooms = false;
    }
  }

  public onCancel() {
    this.clearBusinessContacts();
    this.clearPersonnel();
    this.clearSiteAndFacilitySelections();
    this.clearFundingSources();
    this.newSchedule = new Schedule();
    this.maintenanceScheduleService.schedulesUpdated$.next(false);
    this.stateNavigationService.back();
  }

  public onConfirmSaveModifiedSchedule(value: string) {
    if (this.newNonAssetScheduleForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newNonAssetScheduleForm));
    } else if (!this.utilService.isDateOrderCorrect(this.newSchedule.startDate, this.newSchedule.endDate)) {
      this.notificationService.errorMsg('Dates are not valid. End Date cannot be prior to Start Date.');
    } else {
      this.fetchOverrideSchedules();
    }
  }

  public onConfirmOverrideStartDate(value: string): void {
    if (value === 'Yes') {
      this.acceptStartDateOverride = true;
      this.saveSchedule('OK');
    } else {
      this.saveSchedule('Cancel');
    }
  }

  private fundingSourceCheck(): boolean {
    let projectCenterMatch: boolean = false;
    let expenseCenterMatch: boolean = false;
    let commodityCodeMatch: boolean = false;

    if ((this.laborProjectCenterSelectedOption.id !== null && (this.laborExpenseCenterSelectedOption.id === null || this.laborCommodityCodeSelectedOption.id === null)) ||
      (this.laborExpenseCenterSelectedOption.id !== null && (this.laborProjectCenterSelectedOption.id === null || this.laborCommodityCodeSelectedOption.id === null)) ||
      (this.laborCommodityCodeSelectedOption.id !== null && (this.laborExpenseCenterSelectedOption.id === null || this.laborProjectCenterSelectedOption.id === null))) {
      this.notificationService.errorMsg('If one Labor field (Project/Expense/Commodity) is entered, all three Labor fields must be entered');
      return false;
    }

    if ((this.materialProjectCenterSelectedOption.id !== null && (this.materialExpenseCenterSelectedOption.id === null || this.materialCommodityCodeSelectedOption.id === '')) ||
      (this.materialExpenseCenterSelectedOption.id !== null && (this.materialProjectCenterSelectedOption.id === null || this.materialCommodityCodeSelectedOption.id === '')) ||
      (this.materialCommodityCodeSelectedOption.id !== '' && (this.materialExpenseCenterSelectedOption.id === null || this.materialProjectCenterSelectedOption.id === null))) {
      this.notificationService.errorMsg('If one Material field (Project/Expense/Commodity) is entered, all three Material fields must be entered');
      return false;
    }

    if (this.laborProjectCenterSelectedOption.id !== null && this.materialProjectCenterSelectedOption.id !== null) {
      if (this.laborProjectCenterSelectedOption.id.match(this.materialProjectCenterSelectedOption.id)) {
        projectCenterMatch = true;
      }
    }

    if (this.laborExpenseCenterSelectedOption.id !== null && this.materialExpenseCenterSelectedOption.id !== null) {
      if (this.laborExpenseCenterSelectedOption.id.match(this.materialExpenseCenterSelectedOption.id)) {
        expenseCenterMatch = true;
      }
    }

    if (this.laborCommodityCodeSelectedOption !== null && this.materialCommodityCodeSelectedOption !== null) {
      if (this.laborCommodityCodeSelectedOption.id.match(this.materialCommodityCodeSelectedOption.id)) {
        commodityCodeMatch = true;
      }
    }

    if (projectCenterMatch && expenseCenterMatch && commodityCodeMatch) {
      this.notificationService.errorMsg('Labor Project/Expense/Commodity and Material Project/Expense/Commodity must be different');
      return false;
    }

    return true;
  }

  public setFundingSources(){
    if (this.laborProjectCenterSelectedOption.id !== null){
      this.newSchedule.laborFunding = new RealPropertyFunding();
      this.newSchedule.laborFunding.projectFundingNodeRef = new FundingNodeRef();
      this.newSchedule.laborFunding.projectFundingNodeRef.id = this.laborProjectCenterSelectedOption.id;
      this.newSchedule.laborFunding.expenseFundingNodeRef = new FundingNodeRef();
      this.newSchedule.laborFunding.expenseFundingNodeRef.id = this.laborExpenseCenterSelectedOption.id;
      this.newSchedule.laborFunding.commodityCodeRef = new CommodityCodeRef();
      this.newSchedule.laborFunding.commodityCodeRef = this.laborCommodityCodeSelectedOption;
    }
    if (this.materialProjectCenterSelectedOption.id !== null){
      this.newSchedule.materialFunding = new RealPropertyFunding();
      this.newSchedule.materialFunding.projectFundingNodeRef = new FundingNodeRef();
      this.newSchedule.materialFunding.projectFundingNodeRef.id = this.materialProjectCenterSelectedOption.id;
      this.newSchedule.materialFunding.expenseFundingNodeRef = new FundingNodeRef();
      this.newSchedule.materialFunding.expenseFundingNodeRef.id = this.materialExpenseCenterSelectedOption.id;
      this.newSchedule.materialFunding.commodityCodeRef = new CommodityCodeRef();
      this.newSchedule.materialFunding.commodityCodeRef = this.materialCommodityCodeSelectedOption;
    }
  }

  private saveSchedule(value): void {
    if (value === 'OK') {
      if (this.fundingSourceCheck()) {
        this.setFundingSources();
        const isAssetRequired: boolean = this.isAssetSelectionRequired;
        if (isAssetRequired && !(this.newSchedule.assetRefs && this.newSchedule.assetRefs.length)) {
          this.notificationService.errorMsg('Equipment selection required');
          return;
        }
        this.copySelectedRoomsToSpaceRefs();

        this.maintenanceScheduleApiService.saveNewSchedule(this.newSchedule).pipe(
          takeUntil(this.destroy$)
        ).subscribe((response) => {
          this.notificationService.successMsg('New schedule added');
          this.saveOverrideSchedules();
          this.maintenanceScheduleService.schedulesUpdated$.next(true);
          this.maintenanceScheduleService.schedules = Array.of(response);
          this.maintenanceScheduleService.openScheduleDetail(0);
          this.stateNavigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_DETAIL);
        });
      }
    }
  }

  private copySelectedRoomsToSpaceRefs(): void {
    this.newSchedule.spaceRefs = [];
    if (!this.utilService.isArrayNullOrEmpty(this.selectedRooms)) {
      for (let i = 0; i < this.selectedRooms.length; i++) {
        const roomSummary: RoomSummary = this.selectedRooms[i];
        const spaceRef: SpaceRef = new SpaceRef();
        spaceRef.id = roomSummary.id;
        spaceRef.identifier = roomSummary.roomNumber;
        spaceRef.localName = roomSummary.roomName;
        this.newSchedule.spaceRefs.push(spaceRef);
      }
    }
  }

 /* public setStartDate(startDate?): void {
    this.utilService.setTimeToZero(startDate);
    if (this.maintenanceScheduleService.isDateValid(startDate)) {
      this.newSchedule.startDate = new Date(this.datePipe.transform(startDate, 'MM/dd/yyyy'));
    } else {
      this.newSchedule.startDate = null;
    }
  }*/

  public setEndDate(endDate?): void {
    this.utilService.setTimeToZero(endDate);
    if (this.maintenanceScheduleService.isDateValid(endDate)) {
      this.newSchedule.endDate = new Date(this.datePipe.transform(endDate, 'MM/dd/yyyy'));
    } else {
      this.newSchedule.endDate = null;
    }
  }

  private getPersonnelWrapper(personnel: Personnel): PersonnelWrapper {
    let text = `${personnel.contact.firstName} ${personnel.contact.lastName}`;
    if (personnel.laborRate) {
      text += ` - ${this.currencyPipe.transform(personnel.laborRate)}`;
    }
    return {
      ...personnel,
      text
    } as PersonnelWrapper;
  }

  public equipmentGroupSelected(assetGroup: AssetGroup): void {
    this.newSchedule.assetGroupRef = assetGroup ? new AssetGroupRef(assetGroup) : null;
  }

  public equipmentSelected(assetSummaries: AssetSummary[]): void {
    this.newSchedule.assetRefs = assetSummaries.map(assetSummary => assetSummary.assetRef);
    const roomNumbers = assetSummaries.map(assetSummaries => assetSummaries.roomNumber);
    this.setSelectedRooms(roomNumbers);
    const otherLocations = assetSummaries.map(assetSummary => assetSummary.otherLocation);
    this.setOtherLocation(otherLocations);
  }

  private setSelectedRooms(roomNumbers: string[]): void {
    if (roomNumbers && roomNumbers.length) {
      this.isRoomSelectionDisabled = true;
      this.selectedRooms = this.roomOptions.filter(roomOption => roomNumbers.includes(roomOption.roomNumber));
    } else {
      this.isRoomSelectionDisabled = false;
      this.selectedRooms = [];
    }
  }

  private setOtherLocation(otherLocations: string[]): void {
    if (otherLocations && otherLocations.length) {
      const nonNullOtherLocations = otherLocations.filter(value => !!value);
      if (nonNullOtherLocations.length) {
        this.newSchedule.otherLocation = nonNullOtherLocations.reduce((accum, currVal) => accum + ', ' + currVal);
      }
    } else {
      this.newSchedule.otherLocation = null;
    }
  }

  private resetEquipment(): void {
    this.newSchedule.assetGroupRef = null;
    this.newSchedule.assetRefs = null;
  }

  public loadProjectCenters(organizationId: string) {
    this.maintenanceScheduleApiService.getProjectFundingNodeSummaries(organizationId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.projectCenterOptions = this.utilService
        .sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node
          };
        });
    });
  }

  private loadLaborExpenseCenters(expenseId: string)  {
    this.maintenanceScheduleApiService.getExpenseFundingNodeSummaries(expenseId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.laborExpenseCenterOptions = this.utilService.sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: node.name + ' - ' + node.description
          };
        });
    });
  }

  private loadMaterialExpenseCenters(expenseId: string)  {
    this.maintenanceScheduleApiService.getExpenseFundingNodeSummaries(expenseId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.materialExpenseCenterOptions = this.utilService.sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: node.name + ' - ' + node.description
          };
        });
    });
  }

  public loadCommodityCodes(organizationId: string) {
    this.maintenanceScheduleApiService.getCommodityCodeRefs(organizationId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(result => {
      this.commodityCodeOptions = this.utilService
        .sortByName(result, 'code')
        .map(code => {
          return {
            ...code,
            optionValue: code.code + ' - ' + code.name
          };
        });
    });
  }

  public laborProjectCenterValueChanged(projectCenter: RealPropertyFundingNodeSummary) {
    if (projectCenter) {
      this.loadLaborExpenseCenters(projectCenter.id);
      this.laborProjectCenterSelectedOption.id = projectCenter.id;
      this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    } else {
      this.laborProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public laborExpenseCenterValueChanged(expenseCenter: FundingNodeRef) {
    if (expenseCenter){
      this.laborExpenseCenterSelectedOption.id = expenseCenter.id;
    } else {
      this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public laborCommodityCodeValueChanged(commodityCode: CommodityCodeRef){
    if (commodityCode) {
      this.laborCommodityCodeSelectedOption = new CommodityCodeRef(commodityCode);
    }
  }

  public materialProjectCenterValueChanged(projectCenter: RealPropertyFundingNodeSummary) {
    if (projectCenter) {
      this.loadMaterialExpenseCenters(projectCenter.id);
      this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.materialProjectCenterSelectedOption.id = projectCenter.id;
    } else {
      this.materialProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.materialCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public materialExpenseCenterValueChanged(expenseCenter: FundingNodeRef) {
    if (expenseCenter) {
      this.materialExpenseCenterSelectedOption.id = expenseCenter.id;
    } else {
      this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public materialCommodityCodeValueChanged(commodityCode: CommodityCodeRef){
    if (commodityCode) {
      this.materialCommodityCodeSelectedOption = new CommodityCodeRef(commodityCode);
    }
  }

  private saveOverrideSchedules(): void {
    if (this.acceptStartDateOverride && this.overrideSchedules && this.overrideSchedules.length) {
      const newStartDate = this.newSchedule.startDate;
      this.overrideSchedules.forEach(overrideSchedule => {
        // Before overriding, make sure that changing the startDate of the "override Schedule" does not result in having startDate > endDate
        let okToOverrideStartDate = false;
        if (overrideSchedule.endDate == null) {
          okToOverrideStartDate = true;
        } else {
          const overrideScheduleEndDate = new Date(overrideSchedule.endDate);
          if (overrideScheduleEndDate >= newStartDate) {
            okToOverrideStartDate = true;
          }
        }
        if (okToOverrideStartDate) {
          overrideSchedule.startDate = newStartDate;
          this.maintenanceScheduleService.updateScheduleDetail(overrideSchedule).subscribe();
        }
      });
    }
  }
}
