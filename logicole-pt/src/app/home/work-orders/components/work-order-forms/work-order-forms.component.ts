import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {WorkOrder} from '../../models/work-order.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '../../../../services/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-work-order-forms',
  templateUrl: './work-order-forms.component.html'
})
export class WorkOrderFormsComponent implements OnInit {

  @Input()
  public workOrders: WorkOrder[];
  @Input()
  public selectedForm: string;
  @Input()
  public showWorkOrders: boolean;

  public isWithActions: boolean;
  public isWithEquipment: boolean;
  public isWithSpecifications: boolean;
  public isWithPassFail: boolean;
  public isWithEngineering: boolean;

  @ViewChild(NgForm)
  private generateReportsForm: NgForm;

  public readonly UNSCHEDULED_WORK_REQUEST = 'unscheduled-work-request';
  public readonly PREVENTATIVE_MAINTENANCE_WORK_ORDER = 'preventative-maintenance-work-order';
  public readonly NAVFAC9_WORK_REQUEST = 'navfac9-work-request';
  public readonly CUSTOMER_COMPLAINT_RECORD = 'customer-complaint-record';
  public readonly DA_FORM_4283 = 'da-form-4283';
  public showReport: boolean;
  public displayWorkOrders: WorkOrder[];
  public isLoadComplete: boolean;

  public formOptions = [
    {text: 'Customer Complaint Record', value: this.CUSTOMER_COMPLAINT_RECORD},
    {text: 'NAVFAC 9-11014/20', value: this.NAVFAC9_WORK_REQUEST},
    {text: 'Preventative Maintenance Work Order', value: this.PREVENTATIVE_MAINTENANCE_WORK_ORDER},
    {text: 'Unscheduled Work Order', value: this.UNSCHEDULED_WORK_REQUEST},
    {text: 'DA Form 4283', value: this.DA_FORM_4283}
  ];

  @ViewChild('workOrdersDataWrapper', {static: true})
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Form Generation',
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true},
      {name: 'requestDateDisplay', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'estimatedDateDisplay', label: 'Est. Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'priorityGroupRef.name', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {
        name: 'facilityRef.facilityNumber',
        label: 'Facility Number',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'classificationTypeRef.name', label: 'Classification', sortable: true, filterable: true, exportable: true},
      {name: 'workflowState.currentStep.name', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'lastAction', label: 'Last Action', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: false,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
  }

  public trackById(index: number, workOrder: WorkOrder): string {
    return workOrder.id;
  }

  public generateForms() {
    if (this.generateReportsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.generateReportsForm));
    } else {
      this.showReport = true;
    }
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public formOptionChanged(): void {
    if (this.selectedForm === this.PREVENTATIVE_MAINTENANCE_WORK_ORDER) {
      this.isWithSpecifications = true;
      this.isWithPassFail = true;
      this.isWithEngineering = true;
    } else if (this.selectedForm === this.UNSCHEDULED_WORK_REQUEST && this.workOrders && this.workOrders.length > 0) {
      for (const workOrder of this.workOrders) {
        if (workOrder.assetRefs != null && workOrder.assetRefs.length > 0) {
          this.isWithEquipment = true;
        }
      }
    }
  }
}
