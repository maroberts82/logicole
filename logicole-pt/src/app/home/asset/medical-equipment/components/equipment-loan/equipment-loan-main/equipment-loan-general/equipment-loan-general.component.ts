import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Observable, Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {MedicalEquipmentApiService} from '../../../../services/medical-equipment-api.service';
import {MedicalEquipmentAssetLoan} from '../../../../models/medical-equipment-asset-loan.model';
import {MedicalEquipmentAssetLoanFromInformation} from '../../../../models/medical-equipment-asset-loan-from-information.model';
import {MedicalEquipmentAssetLoanToInformation} from '../../../../models/medical-equipment-asset-loan-to-information.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LcMessageBoxComponent} from '@lc-common-components';
import {EquipmentItemsComponent} from '../../equipment-loan-items/equipment-items/equipment-items.component';

@Component({
  selector: 'lc-equipment-loan-general',
  templateUrl: './equipment-loan-general.component.html'
})
export class EquipmentLoanGeneralComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loanToTypeOptions: Array<string>;
  public piiWarningMessageBoxText: string = '';


  public collapsed: boolean = false;
  public isGeneralEditing: boolean = false;
  public isLoadingLoanToTypes: boolean = false;

  @ViewChild(EquipmentItemsComponent) public equipmentItemsComponent: EquipmentItemsComponent;
  @ViewChild('newGeneralInformationForm') public newGeneralInformationForm: NgForm;
  @ViewChild('piiWarningMessageBox') public piiWarningMessageBox: LcMessageBoxComponent;

  public piiWarningMessageBoxConfig: MessageBoxConfiguration = {
    showCloseButton: true,
    parentCloseModal: true
  };

  constructor(public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadMedicalEquipmentLoanToTypes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public displayHeaderTitle(): string {
    let title: string = '';
    if (this.medicalEquipmentService.isMedicalEquipmentLoanNew) {
      title = 'New General Information';
    } else if (this.isGeneralEditing) {
      title = 'Edit General Information';
    } else {
      title = 'General Information';
    }

    return title;
  }

  public onClosePIIWarningMessageBox() {
    this.piiWarningMessageBox.hideDialog();
  }

  public onLoanToTypeChange(loanType: string) {
    this.medicalEquipmentService.selectedMELoan = new MedicalEquipmentAssetLoan();
    this.medicalEquipmentService.selectedMELoan.loanFromInformation = new MedicalEquipmentAssetLoanFromInformation();
    this.medicalEquipmentService.selectedMELoan.loanToInformation = new MedicalEquipmentAssetLoanToInformation();
    this.medicalEquipmentService.selectedMELoan.managedByNodeRef = new OrganizationRef();
    this.medicalEquipmentService.selectedLoanFromCustomer = null;
    this.medicalEquipmentService.selectedLoanFromOrganization = null;

    if (loanType) {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToType = loanType;
      if (loanType.toLowerCase() === this.medicalEquipmentService.INDIVIDUAL) {
        this.showPIIWarningMessageBox();
      }
    } else {
      this.medicalEquipmentService.selectedMELoan.loanToInformation.loanToType = '';
    }
  }

  private getMedicalEquipmentLoanToTypes(): Observable<string[]> {
    return this.medicalEquipmentApiService.getMedicalEquipmentLoanToTypes();
  }

  private loadMedicalEquipmentLoanToTypes() {
    this.getMedicalEquipmentLoanToTypes().subscribe((loanToTypes: Array<string>) => {
      this.loanToTypeOptions = loanToTypes.sort();
    });
  }

  private showPIIWarningMessageBox() {
    this.piiWarningMessageBoxText = 'The LogiCole System is not designed or intended to contain ' +
      'Protected Health Information (PHI) or Personally Identifiable Information (PII). PHI and PII are health information and individually ' +
      'identifiable information. Disclosure of an individual\'s identity and health care information may result in violation of the ' +
      'Health Insurance Portability and Accountability Act of 1996 (HIPAA). Use of LogiCole application to record PHI or PII is strictly prohibited.';
    this.piiWarningMessageBox.showDialog();
  }
}
