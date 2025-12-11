import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Asset} from '../../../asset-management/models/asset.model';
import {CurrencyPipe, DecimalPipe} from '@angular/common';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {Transition} from '@uirouter/core';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {MedicalEquipmentApiService} from '../../services/medical-equipment-api.service';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';
import {MedicalEquipmentAssetLoan} from '../../models/medical-equipment-asset-loan.model';
import {takeUntil} from 'rxjs/operators';
import {MedicalEquipmentAssetLoanFromInformation} from '../../models/medical-equipment-asset-loan-from-information.model';
import {MedicalEquipmentAssetLoanToInformation} from '../../models/medical-equipment-asset-loan-to-information.model';
import {OrganizationRef} from '@lc-app-models';
import {EquipmentLoanMainComponent} from '../../components/equipment-loan/equipment-loan-main/equipment-loan-main.component';
import {MedicalEquipmentItemsOnLoan} from '../../models/medical-equipment-items-on-loan.model';

@Component({
  selector: 'lc-medical-equipment-loan-details',
  templateUrl: './medical-equipment-loan-details.components.html',
  providers: [DecimalPipe]
})
export class MedicalEquipmentLoanDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public currentPage: number = 1;
  public selectedEquipment: Asset;

  public canEditLoan: boolean = false;

  public editMELoanElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_EDIT;

  @ViewChild(EquipmentLoanMainComponent, { static: false }) public equipmentLoanMainComponent: EquipmentLoanMainComponent;

  constructor(private currencyPipe: CurrencyPipe,
              private decimalPipe: DecimalPipe,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private transition: Transition,
              public medicalEquipmentService: MedicalEquipmentService,
              public medicalEquipmentApiService: MedicalEquipmentApiService,
              public utilService: UtilService) {
    this.medicalEquipmentService.editingAnyComponent = false;
  }

  public ngOnInit() {
    if (this.transition.params()) {
      const loanId = this.transition.params().id;
      if (loanId) {
        this.loadMELoanDetails(loanId);
      } else {
        this.onInitProcessing();
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onGoBack(): void {
    this.medicalEquipmentService.isMedicalEquipmentLoanNew = false;
    this.medicalEquipmentService.equipmentItemsListEdit = [];
    this.navigationService.back();
  }

  public saveMedicalEquipmentAssetLoan() {
    const equipmentItemsList: Array<MedicalEquipmentItemsOnLoan> = this.medicalEquipmentService.equipmentItemsListEdit;
    if (this.isValid()) {
      if (this.medicalEquipmentService.selectedMELoan.loanToInformation.contractType === '') {
        delete this.medicalEquipmentService.selectedMELoan.loanToInformation.contractType;
      }
      if (this.medicalEquipmentService.selectedMELoan.loanToInformation.individualStatus === '') {
        delete this.medicalEquipmentService.selectedMELoan.loanToInformation.individualStatus;
      }
      if (this.medicalEquipmentService.selectedMELoan.loanToInformation.service === '') {
        delete this.medicalEquipmentService.selectedMELoan.loanToInformation.service;
      }

      this.medicalEquipmentService.saveMedicalEquipmentAssetLoan(this.medicalEquipmentService.selectedMELoan)
        .pipe(takeUntil(this.destroy$))
        .subscribe((loan) => {
          this.medicalEquipmentService.selectedMELoan = loan;

          if (this.medicalEquipmentService.isMedicalEquipmentLoanNew) {
            this.medicalEquipmentService.addEquipmentItemsToLoan(this.medicalEquipmentService.selectedMELoan.id, equipmentItemsList)
              .pipe(takeUntil(this.destroy$))
              .subscribe(loanWithItems => {
                this.medicalEquipmentService.selectedMELoan = loanWithItems;
                this.medicalEquipmentService.refreshEquipmentItemsOnLoanList$.next(true);
              });
          }

          this.medicalEquipmentService.editingAnyComponent = false;
          this.medicalEquipmentService.isMedicalEquipmentLoanNew = false;
          this.medicalEquipmentService.isEquipmentItemAdding = false;
          this.notificationService.successMsg('New Loan saved');
        });
    }
  }

  public scrollToTop(): void {
    window.scrollTo(0, 0);
  }

  private checkPermissions() {
    this.canEditLoan = this.permissionService.checkElements(this.editMELoanElement);
  }

  private initializeLoan() {
    if (this.medicalEquipmentService.isMedicalEquipmentLoanNew) {
      this.medicalEquipmentService.selectedMELoan = new MedicalEquipmentAssetLoan();
      this.medicalEquipmentService.selectedMELoan.loanFromInformation = new MedicalEquipmentAssetLoanFromInformation();
      this.medicalEquipmentService.selectedMELoan.loanToInformation = new MedicalEquipmentAssetLoanToInformation();
      this.medicalEquipmentService.selectedMELoan.managedByNodeRef = new OrganizationRef();
    } else {
      if (!this.medicalEquipmentService.selectedMELoan.loanFromInformation) {
        this.medicalEquipmentService.selectedMELoan.loanFromInformation = new MedicalEquipmentAssetLoanFromInformation();
      }
      if (!this.medicalEquipmentService.selectedMELoan.loanToInformation) {
        this.medicalEquipmentService.selectedMELoan.loanToInformation = new MedicalEquipmentAssetLoanToInformation();
      }
      if (!this.medicalEquipmentService.selectedMELoan.managedByNodeRef) {
        this.medicalEquipmentService.selectedMELoan.managedByNodeRef = new OrganizationRef();
      }
    }
  }

  private isGFEDataInvalid(): boolean {
    return (this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedMELoan.loanToInformation.contractorCAGE) &&
      this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedMELoan.loanToInformation.contractorDodaac) &&
      this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedMELoan.loanToInformation.contractorDuns));
  }

  private isValid(): boolean {
    let errorMessage: string = '';
    let isValid: boolean = true;

    if (!this.equipmentLoanMainComponent.equipmentLoanGeneralComponent.newGeneralInformationForm.valid) {
      errorMessage += this.utilService.getFormValidationError(this.equipmentLoanMainComponent.equipmentLoanGeneralComponent.newGeneralInformationForm, false);
      isValid = false;
      this.notificationService.errorMsg(errorMessage);
    } else {
      if (!this.equipmentLoanMainComponent.equipmentLoanFromComponent.newLoanFromInformationForm.valid) {
        errorMessage += this.utilService.getFormValidationError(this.equipmentLoanMainComponent.equipmentLoanFromComponent.newLoanFromInformationForm);
        isValid = false;
      }
      if (!this.equipmentLoanMainComponent.equipmentLoanToComponent.newLoanToInformationForm.valid) {
        errorMessage += this.utilService.getFormValidationError(this.equipmentLoanMainComponent.equipmentLoanToComponent.newLoanToInformationForm);
        isValid = false;
      } else {
        if (this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToType.toLowerCase() === this.medicalEquipmentService.GFE) {
          if (this.isGFEDataInvalid()) {
            errorMessage += 'One or more is required: CAGE Code, DUNS Number, DoDAAC';
            isValid = false;
          }
        }
      }
    }

    if (!isValid) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    }

    return isValid;
  }

  private loadMELoanDetails(loanId: string): void {
    this.medicalEquipmentService.selectedMELoan = null;
    this.medicalEquipmentApiService.getMedicalEquipmentAssetLoanRecordById(loanId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(loan => {
        this.medicalEquipmentService.selectedMELoan = loan;
        this.onInitProcessing();
      });
  }

  private onInitProcessing() {
    this.initializeLoan();
  }
}
