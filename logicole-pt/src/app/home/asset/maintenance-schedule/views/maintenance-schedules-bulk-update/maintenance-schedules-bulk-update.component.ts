import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '../../../../../constants';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';
import {NotificationService} from '../../../../../services/core';
import {BusinessContact} from '../../../../utilities/business-contacts/models/business-contact.model';
import {BusinessContactRef} from '../../../../utilities/business-contacts/models/business-contact-ref.model';
import {Personnel} from '../../../../utilities/business-contacts/models/personnel.model';
import {ScheduleBusinessContact} from '../../models/schedule-business-contact.model';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {UtilService} from '../../../../../services/util.service';
import {Service} from '../../../../utilities/business-contacts/models/service.model';
import {CurrencyPipe} from '@angular/common';
import {BusinessContactsService} from '../../../../utilities/business-contacts/services/business-contacts.service';
import {SkillRef} from '../../../maintenance-procedures/models/skill-ref.model';
import {RealPropertyFundingNodeSummary} from '../../../../real-property/models/real-property-funding-node-summary.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {takeUntil} from 'rxjs/operators';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';

class PersonnelWrapper extends Personnel {
  public text?: string;
}

@Component({
  selector: 'lc-maintenance-schedules-bulk-update',
  templateUrl: './maintenance-schedules-bulk-update.component.html'
})
export class MaintenanceSchedulesBulkUpdateComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();


  @ViewChild('bulkFundingSourceForm') public bulkFundingSourceForm: NgForm;
    public businessContactNotUpdatable: boolean;

  public businessContactOptions: BusinessContact[] = [];
  public businessContactRef: BusinessContactRef;
  public isLoadingBusinessContactOptions: boolean;

  public personnelOptions: Personnel[] = [];
  public personnel: Personnel;
  public isLoadingPersonnelOptions: boolean;
  public scheduleBusinessContact: ScheduleBusinessContact;
  public skillRef: SkillRef;

  public projectCenterOptions: RealPropertyFundingNodeSummary[] = [];
  public laborExpenseCenterOptions: Array<any> = [];
  public materialExpenseCenterOptions: RealPropertyFundingNodeSummary[];
  public commodityCodeOptions: Array<any> = [];

  constructor(public maintenanceScheduleBulkUpdateService: MaintenanceScheduleBulkUpdateService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public maintenanceScheduleApiService: MaintenanceScheduleApiService,
              private utilService: UtilService,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnInit() {

    this.skillRef = this.maintenanceScheduleBulkUpdateService.schedules[0].maintenanceProcedureRef.skillRef;
    const maintenanceProcedureDifferentCount = this.maintenanceScheduleBulkUpdateService.schedules.filter(schedule => {
      return schedule.maintenanceProcedureRef.skillRef.id !== this.skillRef.id;
    }).length;

    if (maintenanceProcedureDifferentCount) {
      this.businessContactNotUpdatable = true;
    } else if (this.skillRef) {
      this.isLoadingBusinessContactOptions = true;
      this.maintenanceScheduleApiService.getMaintenanceBusinessContactsBySkill(this.skillRef.id)
        .subscribe(businessContactOptions => this.loadBusinessContacts(businessContactOptions));
    }
    this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption = new CommodityCodeRef();
    if (this.maintenanceScheduleBulkUpdateService.schedules[0] && this.maintenanceScheduleBulkUpdateService.schedules[0].id) {
      this.maintenanceScheduleApiService.findScheduleById(this.maintenanceScheduleBulkUpdateService.schedules[0].id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(schedule => {
        if (schedule) {
          this.loadProjectCenters(schedule.managedByOrganizationRef.id);
          this.loadCommodityCodes(schedule.managedByOrganizationRef.id);
        }
      });
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancel(): void {
    this.maintenanceScheduleBulkUpdateService.resetFields();
    this.navigationService.back();
  }

  public onNext(): void {
    if (!this.maintenanceScheduleBulkUpdateService.fieldToUpdate) {
      this.notificationService.errorMsg('Field to update is required');
      return;
    }

    if (this.maintenanceScheduleBulkUpdateService.fieldToUpdate === this.maintenanceScheduleBulkUpdateService.BUSINESS_CONTACT_PERSONNEL_OPTION &&
      !this.maintenanceScheduleBulkUpdateService.selectedBusinessContactId) {
      this.notificationService.errorMsg('Business Name is required');
      return;
    }

    if (this.maintenanceScheduleBulkUpdateService.fieldToUpdate === this.maintenanceScheduleBulkUpdateService.FUNDING_SOURCE_OPTION) {
      if (this.bulkFundingSourceForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.bulkFundingSourceForm));
        return;
      } else {
        if (!this.fundingSourceInvalid()) {
          return;
        }
      }
    }

    if (this.maintenanceScheduleBulkUpdateService.fieldToUpdate === this.maintenanceScheduleBulkUpdateService.DELETE_MATERIAL_FUNDING_SOURCE_OPTION){
      if ((this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id !== null &&
          (this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id === null ||
           this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id === '')) ||
          (this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id !== null &&
          (this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id === null ||
           this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id === '')) ||
          (this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id !== '' &&
          (this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id === null || this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id === null))){
        this.notificationService.errorMsg('If one Material field (Project/Expense/Commodity) is entered, all three Material fields must be entered');
        return;
      }
    }

      this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_BULK_UPDATE_CONFIRMATION);
  }

  public onBusinessContactChange(businessContact: BusinessContact): void {
    this.clearPersonnel();
    if (!this.utilService.isNullOrEmpty(businessContact) && !this.utilService.isStringNullOrEmpty(businessContact.id)) {
      this.maintenanceScheduleBulkUpdateService.selectedBusinessContactId = businessContact.id;

      this.maintenanceScheduleApiService.getBusinessContactRef(businessContact.id).subscribe(businessContactRef => {
        const serviceForSkill = this.getServiceForSkill(businessContact, this.skillRef);
        const primaryContact = BusinessContactsService.getPrimaryContact(businessContact);
        this.maintenanceScheduleBulkUpdateService.scheduleBusinessContact = new ScheduleBusinessContact({
          businessContactRef: businessContactRef,
          contactName: `${primaryContact.firstName} ${primaryContact.lastName}`,
          services: serviceForSkill
        });
        this.buildPersonnelOptions(businessContact.services);
        this.personnelOptions.push(...this.getContactPersonnel(businessContact));
      });
    } else {
      this.scheduleBusinessContact = new ScheduleBusinessContact();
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

  private loadBusinessContacts(businessContactOptions): void {
    this.businessContactOptions = businessContactOptions;
    this.isLoadingBusinessContactOptions = false;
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


  private clearPersonnel(): void {
    this.maintenanceScheduleBulkUpdateService.selectedPersonnel = null;
    this.personnelOptions = [];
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
      this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption.id = projectCenter.id;
      this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    } else {
      this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public laborExpenseCenterValueChanged(expenseCenter: FundingNodeRef) {
    if (expenseCenter){
      this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption.id = expenseCenter.id;
    } else {
      this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public laborCommodityCodeValueChanged(commodityCode: CommodityCodeRef){
    if (commodityCode) {
      this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption = new CommodityCodeRef(commodityCode);
    } else {
      this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public materialProjectCenterValueChanged(projectCenter: RealPropertyFundingNodeSummary) {
    if (projectCenter) {
      this.loadMaterialExpenseCenters(projectCenter.id);
      this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id = projectCenter.id;
    } else {
      this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public materialExpenseCenterValueChanged(expenseCenter: FundingNodeRef) {
    if (expenseCenter) {
      this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id = expenseCenter.id;
    } else {
      this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public materialCommodityCodeValueChanged(commodityCode: CommodityCodeRef){
    if (commodityCode) {
      this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption = new CommodityCodeRef(commodityCode);
    } else {
      this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  private fundingSourceInvalid(): boolean {
    let projectCenterMatch: boolean = false;
    let expenseCenterMatch: boolean = false;
    let commodityCodeMatch: boolean = false;

    if ((this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption.id !== null &&
        (this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption.id === null ||
         this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption.id === null)) ||
        (this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption.id !== null &&
        (this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption.id === null ||
         this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption.id === null)) ||
        (this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption.id !== null &&
        (this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption.id === null || this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption.id === null))) {
      this.notificationService.errorMsg('If one Labor field (Project/Expense/Commodity) is entered, all three Labor fields must be entered');
      return false;
    }

    if ((this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id !== null &&
        (this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id === null ||
         this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id === '')) ||
        (this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id !== null &&
        (this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id === null ||
         this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id === '')) ||
        (this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id !== '' &&
        (this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id === null || this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id === null))){
      this.notificationService.errorMsg('If one Material field (Project/Expense/Commodity) is entered, all three Material fields must be entered');
      return false;
    }

    if (this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption.id !== null && this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id !== null) {
      if (this.maintenanceScheduleBulkUpdateService.laborProjectCenterSelectedOption.id.match(this.maintenanceScheduleBulkUpdateService.materialProjectCenterSelectedOption.id)) {
        projectCenterMatch = true;
      }
    }

    if (this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption.id !== null && this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id !== null) {
      if (this.maintenanceScheduleBulkUpdateService.laborExpenseCenterSelectedOption.id.match(this.maintenanceScheduleBulkUpdateService.materialExpenseCenterSelectedOption.id)) {
        expenseCenterMatch = true;
      }
    }

    if (this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption !== null && this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption !== null) {
      if (this.maintenanceScheduleBulkUpdateService.laborCommodityCodeSelectedOption.id.match(this.maintenanceScheduleBulkUpdateService.materialCommodityCodeSelectedOption.id)) {
        commodityCodeMatch = true;
      }
    }

    if (projectCenterMatch && expenseCenterMatch && commodityCodeMatch) {
      this.notificationService.errorMsg('Labor Project/Expense/Commodity and Material Project/Expense/Commodity must be different');
      return false;
    }

    return true;
  }

}
