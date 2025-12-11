import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoan} from '../../../../models/medical-equipment-asset-loan.model';
import {NotificationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-equipment-loan-from',
  templateUrl: './equipment-loan-from.component.html'
})
export class EquipmentLoanFromComponent implements OnInit, OnDestroy {
  @Output()
  public organizationChange: EventEmitter<OrganizationRef> = new EventEmitter<OrganizationRef>();
  @Output()
  public customerChange: EventEmitter<OrganizationRef> = new EventEmitter<OrganizationRef>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public customerOptions$: Observable<Array<OrganizationRef>> = new Observable<Array<OrganizationRef>>();
  public organizationOptions$: Observable<Array<OrganizationRef>> = new Observable<Array<OrganizationRef>>();

  public equipmentLoanCopy: MedicalEquipmentAssetLoan;

  public collapsed: boolean = false;
  public isLoadingCustomers: boolean = false;
  public isLoadingOrganizations: boolean = false;
  public isLoanFromEditing: boolean = false;

  @ViewChild('editLoanFromInformationForm') public editLoanFromInformationForm: NgForm;
  @ViewChild('newLoanFromInformationForm') public newLoanFromInformationForm: NgForm;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.organizationOptions$ = this.getOrganizationOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public displayHeaderTitle(): string {
    let title: string = '';
    if (this.medicalEquipmentService.isMedicalEquipmentLoanNew) {
      title = 'New Loan-From Information';
    } else if (this.isLoanFromEditing) {
      title = 'Edit Loan-From Information';
    } else {
      title = 'Loan-From Information';
    }

    return title;
  }

  public onCancelLoanFromEdit() {
    this.isLoanFromEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedMELoan = this.equipmentLoanCopy;
  }

  public onCustomerChange(customer): void {
    this.customerChange.emit(customer);
    if (customer) {
      this.medicalEquipmentService.selectedMELoan.loanFromInformation.loanFromCustomerRef = customer;
    } else {
      this.medicalEquipmentService.selectedMELoan.loanFromInformation.loanFromCustomerRef = null;
    }
    this.medicalEquipmentService.checkIsOkToAddItems();
  }

  public onEditLoanFromInformation() {
    this.isLoanFromEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentLoanCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedMELoan);
  }

  public onOrganizationChange(organization: OrganizationRef): void {
    this.organizationChange.emit(organization);
    if (organization) {
      this.medicalEquipmentService.selectedMELoan.loanFromInformation.loanFromOrganizationRef = organization;
      this.customerOptions$ = this.getCustomerOptions(organization.id);
    } else {
      this.medicalEquipmentService.selectedLoanFromCustomer = null;
      this.medicalEquipmentService.selectedMELoan.loanFromInformation.loanFromOrganizationRef = null;
      this.onCustomerChange(null);
    }
    this.medicalEquipmentService.checkIsOkToAddItems();
  }

  public onSaveLoanFromInformation() {
    if (this.editLoanFromInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editLoanFromInformationForm));
    } else {
      this.medicalEquipmentService.saveMedicalEquipmentLoanFromInformation(this.medicalEquipmentService.selectedMELoan.id, this.medicalEquipmentService.selectedMELoan)
        .pipe(takeUntil(this.destroy$))
        .subscribe((loan) => {
          this.medicalEquipmentService.selectedMELoan = loan;
          this.notificationService.successMsg('Loan From information saved');
          this.isLoanFromEditing = false;
          this.medicalEquipmentService.editingAnyComponent = false;
        });
    }
  }

  private getCustomerOptions(organizationId: string): Observable<Array<OrganizationRef>> {
    this.isLoadingCustomers = true;
    return this.medicalEquipmentService.getChildOrganizationRefsById(organizationId).pipe(
      finalize(() => this.isLoadingCustomers = false)
    );
  }

  private getOrganizationOptions(): Observable<Array<OrganizationRef>> {
    this.isLoadingOrganizations = true;
    return this.medicalEquipmentService.getOrganizationRefsByCurrentUserScope().pipe(
      finalize(() => this.isLoadingOrganizations = false)
    );
  }
}
