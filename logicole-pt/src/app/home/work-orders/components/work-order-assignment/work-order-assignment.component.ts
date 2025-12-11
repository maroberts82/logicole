import {ChangeDetectorRef, Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {SkillRef} from '../../../asset/maintenance-procedures/models/skill-ref.model';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {Personnel} from '../../../utilities/business-contacts/models/personnel.model';
import {Assignment} from '../../models/assignment.model';
import {NgForm} from '@angular/forms';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Service} from '../../../utilities/business-contacts/models/service.model';
import {Subject} from 'rxjs';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '../../../../services/core';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';
import {Contact} from "@lc-app-models";

@Component({
  selector: 'lc-work-order-assignment',
  templateUrl: './work-order-assignment.component.html'
})
export class WorkOrderAssignmentComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public assignment: Assignment;
  @Input()
  public isEdit: boolean;
  @Input()
  public isClone: boolean;
  @Output()
  public update: EventEmitter<string> = new EventEmitter<string>();
  @Output()
  public cancel: EventEmitter<Assignment> = new EventEmitter<Assignment>();

  public originalAssignment: Assignment;
  public skillOptions: SkillRef[];
  public isBusinessContactsLoading: boolean;
  public businessContactOptions: BusinessContact[];
  public isPersonnelLoading: boolean;
  public personnelOptions: Personnel[];
  public personnel: Personnel[];
  public isAssignmentReasonsLoading: boolean;
  public assignmentReasonOptions: string[];
  public isLeadShop: boolean = false;
  public retainThisPersonnelEvenIfDeleted: string;
  public retainThisContactEvenIfDeleted: string;

  @ViewChild('assignmentForm')
  public assignmentForm: NgForm;

  constructor(private currencyPipe: CurrencyPipe,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: WorkOrdersService,
              private cdr: ChangeDetectorRef) {
  }

  public ngOnInit() {
    this.loadBusinessContacts();
    this.loadAssignmentReasons();
    this.cdr.detectChanges();
    if (this.assignment.assignmentId) {
      this.assignment = this.utilService.deepCopy(this.assignment);
      if (this.assignment.personnel) {
        this.assignment.personnel['text'] = this.getPersonnelText(this.assignment.personnel, null);
      }
      this.originalAssignment = this.utilService.deepCopy(this.assignment);
      this.isLeadShop = this.assignment.isLeadShop;
      this.loadBusinessContacts();
    } else {
      if (this.isClone) {
        this.loadBusinessContacts();
      } else {
        this.assignment.skillRef = null;
        this.assignment.businessContactRef = null;
        this.assignment.personnel = null;
      }
      const assignments: Assignment[] = this.workOrder.assignments.filter(workOrderAssignment => workOrderAssignment.isLeadShop);
      if (assignments.length === 0) {
        this.assignment.isLeadShop = true;
        this.isLeadShop = true;
      }
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder || (changes.assignment && !changes.assignment.firstChange)) {
      this.loadAssignmentReasons();
      this.originalAssignment = this.utilService.deepCopy(this.assignment);
      this.loadBusinessContacts();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadAssignmentReasons(): void {
    this.isAssignmentReasonsLoading = true;
    this.workOrderService.getAssignmentReasonOptions().pipe(
      finalize(() => this.isAssignmentReasonsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(assignmentReasons => this.assignmentReasonOptions = assignmentReasons);
  }

  public loadBusinessContacts(): void {
      this.isBusinessContactsLoading = true;
      this.workOrderService.getBusinessContacts().pipe(
        finalize(() => this.isBusinessContactsLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContacts => {
        this.businessContactOptions = businessContacts;

        if (this.assignment && this.assignment.businessContactRef) {
          const businessContact = this.businessContactOptions.find(contact => contact.id === this.assignment.businessContactRef.id);
          this.skillOptions = [];
          businessContact.services.forEach(service => this.skillOptions.push(service.skillRef));
          this.loadPersonnel(businessContact);
        }
      });
  }

  public loadPersonnel(businessContact: BusinessContact): void {
    if (businessContact) {
      this.personnelOptions = [];
      this.assignBusinessContactRef(businessContact);
      this.isPersonnelLoading = true;
      this.retainThisPersonnelEvenIfDeleted = this.assignment.personnel ? this.assignment.personnel.personnelId : null;
      this.retainThisContactEvenIfDeleted = this.assignment.personnel?.contact ? this.assignment.personnel.contact.contactId : null;

      businessContact.services.forEach(service => {
        this.personnel = service.personnel.filter(personnel => personnel.contact
          && (!personnel.contact.isDeleted || personnel.personnelId === this.retainThisPersonnelEvenIfDeleted))
          .map(person => {
            return {
              ...person,
              text: this.getPersonnelText(person, service)
            };
          });
        this.personnelOptions.push(...this.personnel);
      });
      this.personnelOptions.push(...this.getContactPersonnel(businessContact))
      this.isPersonnelLoading = false;

      if (this.assignment && this.assignment.personnel) {
        const serviceForSkill = businessContact.services.find(service => service.skillRef.id === this.assignment.skillRef.id);
        this.assignment.personnel['text'] = this.getPersonnelText(this.assignment.personnel, serviceForSkill);
      }
    }
  }

  private getContactPersonnel(businessContact: BusinessContact): Personnel[] {
    return businessContact.contacts.filter(r => !r.isDeleted || r.contactId === this.retainThisContactEvenIfDeleted).map(contact => {
      const newPersonnel = new Personnel();
      newPersonnel.contact = contact;
      newPersonnel.address = businessContact.address;
      return {
        ...newPersonnel,
        text: `${contact.firstName} ${contact.lastName}`
      };
    })
  }

  private assignBusinessContactRef(businessContact: BusinessContact): void {
    this.workOrderService.getBusinessContactRef(businessContact.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(businessContactRef => this.assignment.businessContactRef = businessContactRef);
  }

  private getPersonnelText(personnel: Personnel, service: Service): string {
    if (personnel.personnelId === ''){
      return `${personnel.contact.firstName} ${personnel.contact.lastName}`;
    } else {
      const laborRate = personnel.laborRate || (service && service.defaultLaborRate) || 0;
      return `${personnel.contact.firstName} ${personnel.contact.lastName} - ${this.currencyPipe.transform(laborRate)}`;
    }
  }

  public businessContactValueChanged(businessContact: BusinessContact): void {
    this.assignment.personnel = null;
    this.personnelOptions = [];
    this.assignment.skillRef = null;
    this.skillOptions = businessContact?.services?.map(service => service.skillRef) || [];
    if (businessContact) {
      this.loadPersonnel(businessContact);
    }
  }

  public onCancelEditAssignment(): void {
    if (this.originalAssignment) {
      this.assignment = this.originalAssignment;
    }
    this.cancel.next();
  }

  public onSaveAssignment(): void {
    if (this.assignmentForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assignmentForm));
      return;
    } else {
      let saveMethod;
      this.assignment.isLeadShop = this.isLeadShop;
      if (this.assignment.skillRef === null){
        this.assignment.skillRef = new SkillRef();
      }
      if (this.assignment.personnel === null){
        this.assignment.personnel = new Personnel();
        this.assignment.personnel.contact = new Contact();
      }
      if (this.assignment.assignmentId) {
        saveMethod = this.workOrderService.saveAssignment(this.workOrder.id, this.assignment);
      } else {
        saveMethod = this.workOrderService.addAssignment(this.workOrder.id, this.assignment);
      }
      saveMethod.pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder = workOrder;
        this.update.emit(this.assignment.assignmentId);
        this.notificationService.successMsg('Assignment saved successfully');
        this.workOrderService.refreshCostAssignment$.next(true);
      });
    }
  }
}
