import {ChangeDetectorRef, Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {Personnel} from '../../../utilities/business-contacts/models/personnel.model';
import {QualityEvent} from '../../models/quality-event.model';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Subject} from 'rxjs';
import {CurrencyPipe} from '@angular/common';
import {ControlContainer, NgForm} from '@angular/forms';
import {WorkflowActionName} from '../../constants/workflow-action-name.enum';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {takeUntil, tap} from 'rxjs/operators';
import {Service} from '../../../utilities/business-contacts/models/service.model';
import {LoginService} from '../../../../services/core';
import {WorkOrder} from '../../models/work-order.model';
import {Comment} from '../../models/comment.model';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-work-order-new-quality-event',
  templateUrl: './work-order-new-quality-event.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class WorkOrderNewQualityEventComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public action: string;

  public readonly QUALITY_CONTROL: string = 'Quality Control';
  public readonly QUALITY_ASSURANCE: string = 'Quality Assurance';

  public QUALITY_CONTROL_PASS: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_PASS;
  public QUALITY_CONTROL_FAIL: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_FAIL;
  public QUALITY_CONTROL_NOT_PERFORMED: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_NOT_PERFORMED;
  public QUALITY_CONTROL_NOT_REQUIRED: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_NOT_REQUIRED;

  public isBusinessContactsLoading: boolean;
  public businessContactOptions: BusinessContact[];
  public isPersonnelLoading: boolean;
  public personnelOptions: Personnel[];
  public maximumEvaluationDate: Date;
  public completionDate: Date;

  constructor(public loginService: LoginService,
              private utilService: UtilService,
              public workOrdersService: WorkOrdersService,
              private workOrdersApiService: WorkOrdersApiService,
              private currencyPipe: CurrencyPipe,
              private cdr: ChangeDetectorRef) {
  }

  public ngOnInit() {
    this.prepare();
    this.cdr.detectChanges();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.prepare();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private prepare(): void {
    this.workOrder.newQualityEvent = new QualityEvent();
    this.workOrder.newComment = new Comment();
    this.workOrder.newQualityEvent.evaluationHours = 0;
    this.loadBusinessContacts();
    this.loadDateRules();
  }

  private loadDateRules(): void {
    const currentDate = new Date();
    this.maximumEvaluationDate = currentDate;
    this.completionDate = this.workOrder.completionDate;
    this.workOrder.newQualityEvent.evaluationDate = currentDate;
  }

  public loadBusinessContacts(): void {
    this.isBusinessContactsLoading = true;

    if (this.workOrder.workflowState?.currentStep?.name === this.QUALITY_CONTROL) {
      this.workOrdersApiService.getAssignedBusinessContacts(this.workOrder.id).pipe(
        tap(() => this.isBusinessContactsLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContacts => {
        this.businessContactOptions = [];
        let assignmentLeadShopContactRefId = '';
        let assignmentPersonnelPersonnelId = '';
        this.workOrder.assignments.forEach(assignment => {
          if (assignment.isLeadShop) {
            assignmentLeadShopContactRefId = assignment.businessContactRef.id;
            assignmentPersonnelPersonnelId = assignment.personnel.personnelId;
          }
        });
        if (businessContacts && businessContacts.length > 0) {
          businessContacts.forEach(businessCont => {
            if (businessCont.id === assignmentLeadShopContactRefId) {
              this.businessContactOptions.unshift(businessCont);
            } else {
              this.businessContactOptions.push(businessCont);
            }
          });
          this.businessContactOptions = this.utilService.sortByName(this.businessContactOptions, 'name');
          if (businessContacts.length === 1) {
            this.workOrder.newQualityEvent.businessContactRef = businessContacts[0];
            this.loadPersonnel(businessContacts[0], assignmentPersonnelPersonnelId);
          }
        }
      });
    } else if (this.workOrder.workflowState?.currentStep?.name === this.QUALITY_ASSURANCE) {
      this.workOrdersApiService.getManagedBusinessContactsForQualityAssurance().pipe(
        tap(() => this.isBusinessContactsLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContacts => {
        this.businessContactOptions = businessContacts;
        this.businessContactOptions = this.utilService.sortByName(this.businessContactOptions, 'name');

        if (businessContacts && businessContacts.length === 1) {
          this.workOrder.newQualityEvent.businessContactRef = businessContacts[0];
          this.loadPersonnel(businessContacts[0]);
        }
      });
    }
  }

  public loadPersonnel(businessContact: BusinessContact, defaultPersonnelId: string = 'none'): void {

    const _personnelOptions = [];
    this.personnelOptions = [];
    let foundDefaultPersonnel: boolean = false;

    if (businessContact) {
      this.isPersonnelLoading = true;

      for (const service of businessContact.services) {
        _personnelOptions.push(...this.getServicePersonnel(service));
      }
      _personnelOptions.push(...this.getContactPersonnel(businessContact));

      _personnelOptions.forEach(_personnelOption => {
        if (_personnelOption.personnelId === defaultPersonnelId) {
          this.personnelOptions.unshift(_personnelOption);
          foundDefaultPersonnel = true;
        } else {
          this.personnelOptions.push(_personnelOption);
        }
      });

      for (let i = this.personnelOptions.length - 1; i >= 0; i--) {
        if (this.personnelOptions[i].contact.isDeleted) {
          if ((this.workOrder.assignments.filter(p => p.personnel.personnelId === this.personnelOptions[i].personnelId)).length === 0) {
            this.personnelOptions.splice(i, 1);
          }
        }
      }
      if (this.personnelOptions && this.personnelOptions.length > 0) {
        if (foundDefaultPersonnel || (defaultPersonnelId === 'none' && this.personnelOptions && this.personnelOptions.length === 1)) {
          this.workOrder.newQualityEvent.personnel = this.personnelOptions[0];
        }
      }

      this.isPersonnelLoading = false;
    }
  }

  private getServicePersonnel(service: Service): Personnel[] {
    return service.personnel.map(person => {
      return {
        ...person,
        text: this.getPersonnelText(person, service)
      };
    }).filter(person => {
      if (this.workOrder.workflowState?.currentStep?.name === this.QUALITY_ASSURANCE) {
        return person.contact.isQualityAssuranceEvaluator === true;
      } else {
        return person.contact.isQualityControlInspector === true;
      }
    });
  }

  private getPersonnelText(personnel: Personnel, service: Service): string {
    const laborRate = personnel.laborRate || service.defaultLaborRate || 0;
    return `${personnel.contact.firstName} ${personnel.contact.lastName} - ${this.currencyPipe.transform(laborRate)}`;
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
    }).filter(person => {
      if (this.workOrder.workflowState?.currentStep?.name === this.QUALITY_ASSURANCE) {
        return person.contact.isQualityAssuranceEvaluator === true;
      } else {
        return person.contact.isQualityControlInspector === true;
      }
    });
  }

  public businessContactValueChanged(businessContact: BusinessContact): void {
    this.workOrder.newQualityEvent.personnel = null;
    this.personnelOptions = [];
    this.loadPersonnel(businessContact);
  }

}
