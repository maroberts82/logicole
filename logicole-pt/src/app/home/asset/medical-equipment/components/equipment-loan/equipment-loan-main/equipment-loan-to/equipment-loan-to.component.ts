import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoan} from '../../../../models/medical-equipment-asset-loan.model';
import {NgForm} from '@angular/forms';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {MedicalEquipmentApiService} from '../../../../services/medical-equipment-api.service';

@Component({
  selector: 'lc-equipment-loan-to',
  templateUrl: './equipment-loan-to.component.html'
})
export class EquipmentLoanToComponent implements OnInit, OnDestroy {
  @Output()
  public organizationChange: EventEmitter<OrganizationRef> = new EventEmitter<OrganizationRef>();
  @Output()
  public customerChange: EventEmitter<OrganizationRef> = new EventEmitter<OrganizationRef>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public organizationOptions$: Observable<Array<OrganizationRef>> = new Observable<Array<OrganizationRef>>();
  public customerOptions$: Observable<Array<OrganizationRef>> = new Observable<Array<OrganizationRef>>();

  public contractTypeOptions: Array<string>;
  public equipmentLoanCopy: MedicalEquipmentAssetLoan;
  public individualStatusOptions: Array<string>;
  public serviceOptions: Array<string>;
  public states: string[] = [];

  public collapsed: boolean = false;
  public isLoadingContractTypes: boolean = false;
  public isLoadingCustomers: boolean = false;
  public isLoadingIndividualStatus: boolean = false;
  public isLoadingOrganizations: boolean = false;
  public isLoadingServices: boolean = false;
  public isLoanToEditing: boolean = false;

  @ViewChild('editLoanToInformationForm') public editLoanToInformationForm: NgForm;
  @ViewChild('newLoanToInformationForm') public newLoanToInformationForm: NgForm;

  constructor(public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.organizationOptions$ = this.getOrganizationOptions();
    this.loadMedicalEquipmentLoanToContractTypes();
    this.loadMedicalEquipmentLoanToIndividualStatuses();
    this.loadMedicalEquipmentLoanToMilitaryServices();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public displayContactCardTitle(): string {
    let title: string = '';
    if (this.medicalEquipmentService.selectedMELoan.loanToInformation &&
        this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToType.toLowerCase() === this.medicalEquipmentService.INDIVIDUAL) {
      title = 'Work Contact Information';
    } else {
      title = 'Contact Information';
    }

    return title;
  }

  public displayHeaderTitle(): string {
    let title: string = '';
    if (this.medicalEquipmentService.isMedicalEquipmentLoanNew) {
      title = 'New Loan-To Information';
    } else if (this.isLoanToEditing) {
      title = 'Edit Loan-To Information';
    } else {
      title = 'Loan-To Information';
    }

    return title;
  }

  public onCancelLoanToEdit() {
    this.isLoanToEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedMELoan = this.equipmentLoanCopy;
  }

  public onContractTypeChange(contractType): void {
    if (contractType) {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.contractType = contractType;
    } else {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.contractType = '';
    }
  }

  public onCustomerChange(customer): void {
    this.customerChange.emit(customer);

    if (customer) {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToCustomerRef = customer;
    }
  }

  public onEditLoanToInformation() {
    this.isLoanToEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentLoanCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedMELoan);
  }

  public onIndividualStatusChange(status: string) {
    if (status) {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.individualStatus = status;
    } else {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.individualStatus = '';
    }
  }

  public onOrganizationChange(organization: OrganizationRef): void {
    this.organizationChange.emit(organization);
    if (organization) {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToOrganizationRef = organization;
      this.customerOptions$ = this.getCustomerOptions(organization.id);
    } else {
      this.medicalEquipmentService.selectedLoanFromCustomer = null;
      this.onCustomerChange(null);
    }
  }

  public onServiceChange(service: string) {
    if (service) {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.service = service;
    } else {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.service = '';
    }
  }

  public onSaveLoanToInformation() {
    if (this.loanIsValid()) {
      this.medicalEquipmentService.saveMedicalEquipmentLoanToInformation(this.medicalEquipmentService.selectedMELoan.id, this.medicalEquipmentService.selectedMELoan)
        .pipe(takeUntil(this.destroy$))
        .subscribe((loan) => {
          this.medicalEquipmentService.selectedMELoan = loan;
          this.notificationService.successMsg('Loan To information saved');
          this.isLoanToEditing = false;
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

  private getMedicalEquipmentLoanToContractTypes(): Observable<string[]> {
    return this.medicalEquipmentApiService.getMedicalEquipmentLoanToContractTypes();
  }

  private getMedicalEquipmentLoanToIndividualStatuses(): Observable<string[]> {
    return this.medicalEquipmentApiService.getMedicalEquipmentLoanToIndividualStatuses();
  }

  private getMedicalEquipmentLoanToMilitaryServices(): Observable<string[]> {
    return this.medicalEquipmentApiService.getMedicalEquipmentLoanToMilitaryServices();
  }

  private getOrganizationOptions(): Observable<Array<OrganizationRef>> {
    this.isLoadingOrganizations = true;
    return this.medicalEquipmentService.getOrganizationRefsByCurrentUserScope().pipe(
      finalize(() => this.isLoadingOrganizations = false)
    );
  }

  private isGFEDataInvalid(): boolean {
    return (this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedMELoan.loanToInformation.contractorCAGE) &&
      this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedMELoan.loanToInformation.contractorDodaac) &&
      this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedMELoan.loanToInformation.contractorDuns));
  }

  private loanIsValid(): boolean {
    let isValid: boolean = true;

    if (this.editLoanToInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editLoanToInformationForm));
      isValid = false;
    } else {
      if (this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToType.toLowerCase() === this.medicalEquipmentService.GFE) {
        if (this.isGFEDataInvalid()) {
          this.notificationService.warningMsg('One or more is required: CAGE Code, DUNS Number, DoDAAC');
          isValid = false;
        }
      }
    }

    return isValid;
  }

  private loadMedicalEquipmentLoanToContractTypes() {
    this.getMedicalEquipmentLoanToContractTypes().subscribe((types: Array<string>) => {
      this.contractTypeOptions = types.sort();
    });
  }

  private loadMedicalEquipmentLoanToIndividualStatuses() {
    this.getMedicalEquipmentLoanToIndividualStatuses().subscribe((statuses: Array<string>) => {
      this.individualStatusOptions = statuses.sort();
    });
  }

  private loadMedicalEquipmentLoanToMilitaryServices() {
    this.getMedicalEquipmentLoanToMilitaryServices().subscribe((services: Array<string>) => {
      this.serviceOptions = services.sort();
    });
  }
}
