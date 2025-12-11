import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {UtilService} from '../../../../../../services/util.service';
import {Observable, Subject} from 'rxjs';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {takeUntil, tap} from 'rxjs/operators';
import {MEConditionEntry} from '../../../models/me-condition-entry.model';
import {AccountingStatus} from '../../../models/accounting-status.model';
import {MEEquipmentType} from '../../../models/me-equipment-type.model';
import {Ownership} from '../../../models/ownership.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {AssetRef} from '../../../../asset-management/models/asset-ref.model';
import {isBefore} from 'ngx-bootstrap/chronos';

@Component({
  selector: 'lc-general',
  templateUrl: './general.component.html'
})

export class GeneralComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isGeneralEditing: boolean = false;
  public isLoadingAccountingStatus: boolean = false;
  public isLoadingConditions: boolean = false;
  public isLoadingMEEquipmentTypes: boolean = false;
  public isLoadingOwnership: boolean = false;
  public isLoadingSystemECNList: boolean = false;
  public isSystemTypeComponent: boolean = false;

  public accountingStatus: AccountingStatus[] = [];
  public accountingStatusOptions: TextValue[] = [];
  public commodityTypes: any[] = [];
  public conditionOptions: Array<TextValue>;
  public conditions: MEConditionEntry[] = [];
  public equipmentCopy: Asset;
  public meEquipmentTypes: MEEquipmentType[] = [];
  public meEquipmentTypesOptions: TextValue[] = [];
  public ownership: Ownership[] = [];
  public ownershipOptions: TextValue[] = [];
  public systemECNOptions: TextValue[] = [];
  public systemECNs: AssetRef[] = [];

  public minEquipmentReturnDate: Date = this.utilService.getFutureDate(0, 0, 1);

  @ViewChild('editGeneralInformationForm') public editGeneralInformationForm: NgForm;

  constructor(public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadSystemECNList();

    if (this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system.systemType.toLocaleLowerCase() === 'component') {
      this.isSystemTypeComponent = true;
    } else {
      this.isSystemTypeComponent = false;
    }

    this.loadAccountingStatus();
    this.loadMEEquipmentTypes();
    this.loadOwnership();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAccountingStatusChange(data: TextValue) {
    if (data) {
      this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation.accountingStatus = data.text;
      this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation.accountingStatusDate = new Date();
    }
  }

  public onCancelGeneralEdit() {
    this.isGeneralEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditGeneralInformation() {
    this.isGeneralEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onEquipmentTypeChange(data: TextValue) {
    if (data) {
      this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system.systemType = data.text;
      if (this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system.systemType.toLocaleLowerCase() === 'component') {
        this.isSystemTypeComponent = true;
        this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system.systemControlNumber = null;
        this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system.systemEquipmentControlNumber = null;
      } else {
        this.isSystemTypeComponent = false;
      }
    }
  }

  public onOwnershipChange(data: TextValue) {
    if (data) {
      this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation.ownershipType = data.value;
    }
  }

  public onEquipmentReturnDateChange(date: Date) {
    if (date && isBefore(date, this.minEquipmentReturnDate, 'date')) {
      this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation.returnDate = this.minEquipmentReturnDate;
    }
  }

  public onSaveGeneralInformation(): void {
    if (this.editGeneralInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editGeneralInformationForm));
    } else {
      this.medicalEquipmentService.saveGeneralInformation(this.medicalEquipmentService.selectedEquipment.id, this.medicalEquipmentService.selectedEquipment)
          .pipe(takeUntil(this.destroy$))
          .subscribe((asset) => {
            this.medicalEquipmentService.selectedEquipment = asset;
            this.notificationService.successMsg('General information saved');
            this.isGeneralEditing = false;
            this.medicalEquipmentService.editingAnyComponent = false;
          });
    }
  }

  public onSystemEquipmentControlNumberChange(selectedSystem: TextValue) {
    if (selectedSystem) {
      this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system.systemEquipmentControlNumber = selectedSystem.value;
    }
  }

  private getAccountingStatus(): Observable<Array<AccountingStatus>> {
    return this.medicalEquipmentApiService.getAccountingStatus();
  }

  private getMEConditions(): Observable<Array<MEConditionEntry>> {
    return this.medicalEquipmentApiService.getMEConditions();
  }

  private getMEEquipmentTypes(): Observable<Array<MEEquipmentType>> {
    return this.medicalEquipmentApiService.getMEEquipmentTypes();
  }

  private getOwnership(): Observable<Array<Ownership>> {
    return this.medicalEquipmentApiService.getOwnership();
  }

  private loadAccountingStatus() {
    this.isLoadingAccountingStatus = true;
    this.getAccountingStatus().pipe(
      tap(() => this.isLoadingAccountingStatus = false),
      takeUntil(this.destroy$)).
      subscribe(statuses => {
        this.accountingStatus = this.utilService.sortByName(statuses, 'text');
        this.accountingStatusOptions = this.accountingStatus.map(status => {
          return {
            text: status.text,
            value: status.text
          };
        });
      });
  }

  private loadConditions() {
    this.isLoadingConditions = true;
    this.getMEConditions().pipe(
      tap(() => this.isLoadingConditions = false),
      takeUntil(this.destroy$)).
      subscribe(conditions => {
        this.conditions = this.utilService.sortByName(conditions, 'code');
        this.conditionOptions = this.conditions.map(condition => {
          return {
            text: `${condition.code} - ${condition.text}`,
            value: `${condition.code} - ${condition.text}`
          };
        });
      });
  }

  private loadMEEquipmentTypes() {
    this.isLoadingMEEquipmentTypes = true;
    this.getMEEquipmentTypes().pipe(
      tap(() => this.isLoadingMEEquipmentTypes = false),
      takeUntil(this.destroy$)).
      subscribe(types => {
        this.meEquipmentTypes = this.utilService.sortByName(types, 'text');
        this.meEquipmentTypesOptions = this.meEquipmentTypes.map(type => {
          return {
            text: type.text,
            value: type.text
          };
        });
      });
  }

  private loadOwnership() {
    this.isLoadingOwnership = true;
    this.getOwnership().pipe(
      tap(() => this.isLoadingOwnership = false),
      takeUntil(this.destroy$)).
      subscribe(ownership => {
        this.ownership = this.utilService.sortByName(ownership, 'text');
        this.ownershipOptions = this.ownership.map(item => {
          return {
            text: item.text,
            value: item.text
          };
        });
      });
  }

  private loadSystemECNList() {
    this.isLoadingSystemECNList = true;
    this.medicalEquipmentService.getSystemECNList().pipe(
      tap(() => this.isLoadingSystemECNList = false),
      takeUntil(this.destroy$)).subscribe(types => {
      this.systemECNs = this.utilService.sortByName(types, 'identifier');
      this.systemECNOptions = this.systemECNs.map(ecn => {
        return {
          text: 'ECN: ' + ecn.identifier + ' - Nomenclature: ' + ecn.nomenclatureRef.nomenclatureText,
          value: ecn.identifier
        };
      });
    });
  }
}
