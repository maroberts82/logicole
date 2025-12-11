import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Asset} from '../../../asset-management/models/asset.model';
import {Schedule} from '../../models/schedule.model';
import {MaintenanceProcedureRef} from '../../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {ScheduleBusinessContact} from '../../models/schedule-business-contact.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {Recurrence} from '../../../../../models/recurrence/recurrence.model';
import {AssetRef} from '../../../asset-management/models/asset-ref.model';
import {SkillRef} from '../../../maintenance-procedures/models/skill-ref.model';
import {Personnel} from '../../../../utilities/business-contacts/models/personnel.model';
import {BusinessContact} from '../../../../utilities/business-contacts/models/business-contact.model';
import {BusinessContactsService} from '../../../../utilities/business-contacts/services/business-contacts.service';
import {Service} from '../../../../utilities/business-contacts/models/service.model';
import {AssetGroup} from '../../../asset-management/models/asset-group.model';
import {AssetGroupRef} from '../../models/asset-group-ref.model';
import {RealPropertyFundingNodeSummary} from '../../../../real-property/models/real-property-funding-node-summary.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {RealPropertyFunding} from '../../../../real-property/models/real-property-funding.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {ButtonTypeEnum, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {RecurrenceType} from '../../../../../models/recurrence/recurrence-type.model';

class PersonnelWrapper extends Personnel {
  public text?: string;
}

@Component({
  selector: 'lc-new-schedule',
  templateUrl: './new-schedule.component.html',
  styleUrls: []
})
export class NewScheduleComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public asset: Asset = new Asset();
  // assetGroup and assets[] are used together
  @Input() public assetGroup: AssetGroup;
  @Input() public assets: Asset[];
  @Input() public isOpen: boolean;
  @Input() public isSecondaryTable: boolean;
  @Output() public closeEmit = new EventEmitter<boolean>();
  @ViewChild('newScheduleForm') public newScheduleForm: NgForm;

  public overrideSchedules: Schedule[] = new Array<Schedule>();
  @ViewChild('overrideStartDateMessageBox', {static: true})
  public overrideStartDateMessageBox: LcMessageBoxComponent;
  public overrideStartDateMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public newSchedule: Schedule = new Schedule();

  public procedureOptions: MaintenanceProcedureRef[] = [];
  public isLoadingProcedureOptions: boolean;

  public businessContactOptions: ScheduleBusinessContact[] = [];
  public isLoadingBusinessContactOptions: boolean;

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

  public personnelOptions: Personnel[] = [];


  public minDate: Date;
  public maxDate: Date;
  private originalNewStartDate: Date;
  private acceptStartDateOverride: boolean;
  public overrideStartDateMessage: string;
  private overrideStartDateOverride: boolean = false;

  constructor(private currencyPipe: CurrencyPipe,
              private maintenanceScheduleApiService: MaintenanceScheduleApiService,
              private utilService: UtilService,
              private datePipe: DatePipe,
              private notificationService: NotificationService,
              private maintenanceScheduleService: MaintenanceScheduleService) {
  }

  public ngOnInit() {
    this.newSchedule = new Schedule();
    this.setScheduleQAQCMethod();
    this.setScheduleSiteAndFacility();
    this.loadProcedures();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setScheduleQAQCMethod(): void {
    let qaInspectionMethod = '', qcInspectionMethod = '';
    if (this.assetGroup) {
      qaInspectionMethod = this.assetGroup.qaInspectionMethod;
      qcInspectionMethod = this.assetGroup.qcInspectionMethod;
    } else {
      if ( this.asset.additionalInformation ) {
        qaInspectionMethod = this.asset.additionalInformation.qaInspectionMethod;
        qcInspectionMethod = this.asset.additionalInformation.qcInspectionMethod;
      }
    }

    if ( qaInspectionMethod === 'Automatic') {
      this.newSchedule.isQualityAssuranceRequired = true;
    }
    if ( qcInspectionMethod === 'Automatic') {
      this.newSchedule.isQualityControlRequired = true;
    }
  }

  private setScheduleSiteAndFacility(): void {
    if (this.assetGroup) {
      this.newSchedule.siteRef = this.assetGroup.installationSiteRef;
      this.newSchedule.facilityRef = this.assetGroup.facilityRef;
    } else {
      this.newSchedule.siteRef = this.asset.locationInformation.installationSiteRef;
      this.newSchedule.facilityRef = this.asset.locationInformation.facilityRef;
    }
    this.loadFundingSources();
  }

  private loadFundingSources() {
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
    if (this.newSchedule.facilityRef && this.newSchedule.facilityRef.id) {
      this.maintenanceScheduleApiService.getFacilityById(this.newSchedule.facilityRef.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(facility => {
        if (facility) {
          this.loadProjectCenters(facility.managedByNodeRef.id);
          this.loadCommodityCodes(facility.managedByNodeRef.id);
        }
      });
    }
  }

  private loadProcedures() {
    this.isLoadingProcedureOptions = true;
    const nomenclatureRef = this.asset && this.asset.nomenclatureRef || this.assetGroup && this.assetGroup.nomenclatureRef;
    if (nomenclatureRef) {
      this.maintenanceScheduleApiService.getProcedureRefsWithSameNomenclature(nomenclatureRef.id)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            this.isLoadingProcedureOptions = false;
          })
        ).subscribe((procedureRefs: MaintenanceProcedureRef[]) => {
        this.procedureOptions = this.utilService.sortByName(procedureRefs, 'procedureIdentifier');
      });
    } else {
      this.notificationService.errorMsg('Equipment is missing a nomenclature');
    }
  }

  public onProcedureChange($event: MaintenanceProcedureRef) {
    this.loadBusinessContacts($event);
    this.setRecurrence($event);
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

  private clearBusinessContacts(): void {
    this.businessContactOptions = [];
    this.newSchedule.scheduleBusinessContact = new ScheduleBusinessContact();
  }

  public onBusinessContactChange(businessContact: BusinessContact) {
    this.clearPersonnel();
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

  public onCancel() {
    this.newSchedule = new Schedule();
    this.setScheduleSiteAndFacility();
    this.isOpen = false;
    this.closeEmit.emit(false);
  }

  public onConfirmSaveModifiedSchedule(value: string) {
    if (this.newScheduleForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newScheduleForm));
    } else if (!this.utilService.isDateOrderCorrect(this.newSchedule.startDate, this.newSchedule.endDate)) {
      this.notificationService.errorMsg('Dates are not valid. End Date cannot be prior to Start Date.');
    } else {
      this.fetchOverrideSchedules();
    }
  }

  private saveSchedule(value: string): void {
    if (value === 'OK'){
    if (this.fundingSourceCheck()) {
      this.setFundingSources();
      this.newSchedule.assetRefs = this.getAssetRefs();
      this.newSchedule.assetGroupRef = this.getAssetGroupRef();
      this.maintenanceScheduleApiService.saveNewSchedule(this.newSchedule).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.isOpen = false;
        this.saveOverrideSchedules();
        this.newSchedule = new Schedule();
        this.setScheduleSiteAndFacility();
        this.closeEmit.emit(false);
        this.notificationService.successMsg('New schedule added');
        this.maintenanceScheduleService.loadSchedules(this.asset || this.assetGroup);
      });
    }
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
      (this.materialCommodityCodeSelectedOption.id !== '' && (this.materialExpenseCenterSelectedOption.id === null || this.materialProjectCenterSelectedOption.id === null))){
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

  private getAssetRefs(): AssetRef[] {
    let assetRefs;
    if (this.assetGroup) {
      assetRefs = this.assets.map(asset => this.getAssetRef(asset));
    } else {
      assetRefs = [this.getAssetRef(this.asset)];
    }
    return assetRefs;
  }

  private getAssetRef(asset: Asset): AssetRef {
    const assetRef: AssetRef = new AssetRef();
    assetRef.id = asset.id;
    assetRef.identifier = asset.identifier;
    assetRef.nomenclatureRef = asset.nomenclatureRef;
    assetRef.facilityRef = asset.locationInformation.facilityRef;
    assetRef.riskFactor = asset.additionalInformation.riskFactor;
    return assetRef;
  }

  private getAssetGroupRef(): AssetGroupRef {
    let assetGroupRef: AssetGroupRef;
    if (this.assetGroup) {
      assetGroupRef = new AssetGroupRef();
      assetGroupRef.id = this.assetGroup.id;
      assetGroupRef.assetGroupName = this.assetGroup.assetGroupName;
    } else {
      assetGroupRef = null;
    }
    return assetGroupRef;
  }

  public setStartDate(startDate?): void {
    this.utilService.setTimeToZero(startDate);
    if (this.maintenanceScheduleService.isDateValid(startDate)) {
      this.newSchedule.startDate = new Date(this.datePipe.transform(startDate, 'MM/dd/yyyy'));
    } else {
      this.newSchedule.startDate = null;
    }
  }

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

  public onConfirmOverrideStartDate(action: ButtonTypeEnum): void {
    switch (action) {
      case ButtonTypeEnum.Yes: {
        this.acceptStartDateOverride = true;
        this.saveSchedule('OK');
        break;
      }
      case ButtonTypeEnum.No:
      default:
        this.saveSchedule('Cancel');
        break;
     }
  }

  private isRecurrenceMonthlyOrEveryYear(schedule: Schedule): boolean {
    return schedule.recurrence.recurrenceType === RecurrenceType.MONTHLY
      || (schedule.recurrence.recurrenceType === RecurrenceType.ANNUALLY && schedule.recurrence.recurEvery === 1);
  }

  private fetchOverrideSchedules(): void {
    this.overrideSchedules = new Array<Schedule>();
    this.overrideStartDateOverride = false;
    this.newSchedule.assetRefs = this.getAssetRefs();
    if (this.isRecurrenceMonthlyOrEveryYear(this.newSchedule)) {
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
