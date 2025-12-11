import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {MedicalEquipmentSoftware} from '../../models/medical-equipment-software.model';
import {UtilService} from '../../../../../services/util.service';
import {OperatingSystemRef} from '../../models/operating-system-ref.model';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {SoftwareCompanyRef} from '../../models/software-company-ref.model';
import {SoftwareNomenclatureRef} from '../../models/software-nomenclature-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {mapOrgRefIdAndName} from '../../../../real-property/common/real-property-utils';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-equipment-software-info',
  templateUrl: './equipment-software-info.component.html',
  styleUrls: []
})
export class EquipmentSoftwareInfoComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public newSoftware: boolean = false;

  @ViewChild('editGeneralInformationForm') public editGeneralInformationForm: NgForm;

  public isSoftwareInfoEditing: boolean = false;
  public collapsed: boolean = false;
  public editEquipmentSoftware: MedicalEquipmentSoftware;

  public operationSystemOptions: OperatingSystemRef[] = null;
  public isLoadingOperatingSystems: boolean = false;
  public softwareTypeOptions: string[] = null;
  public isLoadingSoftwareTypes: boolean = false;
  public softwareCompanyOptions: SoftwareCompanyRef[] = null;
  public isLoadingSoftwareCompanies: boolean = false;
  public softwareNomenclatureOptions: SoftwareNomenclatureRef[] = null;
  public isLoadingSoftwareNomenclature: boolean = false;
  public customers: OrganizationRef[] = [];
  public isCustomerLoading: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              private utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    if (this.newSoftware) {
      this.loadOperatingSystems();
      this.loadSoftwareTypes();
      this.loadSoftwareNomenclatures();
      this.loadSoftwareCompanies();
      this.loadEquipmentCustomers();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEditSoftwareInfo(): void {
    this.isSoftwareInfoEditing = true;
    this.medicalEquipmentService.editingAnySoftwareComponent = true;
    this.editEquipmentSoftware = this.utilService.deepCopy(this.medicalEquipmentService.selectedSoftware);
    this.loadOperatingSystems();
    this.loadSoftwareTypes();
  }

  public onSaveSoftwareInformation(): void {
    if (this.editGeneralInformationForm.valid) {
      this.medicalEquipmentService.saveEquipmentSoftware(this.medicalEquipmentService.selectedSoftware)
        .pipe(takeUntil(this.destroy$))
        .subscribe(equipmentSoftware => {
          this.medicalEquipmentService.setSelectedEquipmentSoftware(equipmentSoftware);
          this.isSoftwareInfoEditing = false;
          this.medicalEquipmentService.editingAnySoftwareComponent = false;
          this.notificationService.successMsg('Equipment Software Information saved');
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editGeneralInformationForm));
    }
  }

  public onCancelSoftwareEdit(): void {
    this.medicalEquipmentService.selectedSoftware = this.editEquipmentSoftware;
    this.isSoftwareInfoEditing = false;
    this.medicalEquipmentService.editingAnySoftwareComponent = false;
  }

  public loadOperatingSystems(): void {
    if (!this.operationSystemOptions) {
      this.isLoadingOperatingSystems = true;
      this.medicalEquipmentService.getOperatingSystems()
        .pipe(tap(() => this.isLoadingOperatingSystems = false),
          takeUntil(this.destroy$))
        .subscribe(operatingSystems => {
          this.operationSystemOptions = operatingSystems;
        });
    }
  }

  public loadSoftwareTypes(): void {
    if (!this.softwareTypeOptions) {
      this.isLoadingSoftwareTypes = true;
      this.medicalEquipmentService.getSoftwareTypes()
        .pipe(tap(() => this.isLoadingSoftwareTypes = false),
          takeUntil(this.destroy$))
        .subscribe(types => {
          this.softwareTypeOptions = types;
        });
    }
  }

  public loadSoftwareCompanies(): void {
    if (!this.softwareCompanyOptions) {
      this.isLoadingSoftwareCompanies = true;
      this.medicalEquipmentService.getSoftwareCompanies()
        .pipe(tap(() => this.isLoadingSoftwareCompanies = false),
          takeUntil(this.destroy$))
        .subscribe(companies => {
          this.softwareCompanyOptions = companies;
        });
    }
  }

  public loadSoftwareNomenclatures(): void {
    if (!this.softwareNomenclatureOptions) {
      this.isLoadingSoftwareNomenclature = true;
      this.medicalEquipmentService.getSoftwareNomenclatures()
        .pipe(tap(() => this.isLoadingSoftwareNomenclature = false),
          takeUntil(this.destroy$))
        .subscribe(nomenclatures => {
          this.softwareNomenclatureOptions = nomenclatures;
        });
    }
  }

  public loadEquipmentCustomers(): void {
    this.isCustomerLoading = true;
    this.medicalEquipmentService.getEquipmentCustomers()
      .pipe(tap(() => this.isCustomerLoading = false),
        takeUntil(this.destroy$))
      .subscribe(customers => {
        this.customers = customers;
        this.customers.forEach(customer => {
          customer.orgIdAndName = mapOrgRefIdAndName(customer);
        });
      });
  }

  public onOperatingSystemChange(operatingSystemRef: OperatingSystemRef) {
    this.medicalEquipmentService.selectedSoftware.operatingSystemRef =
      (operatingSystemRef) ? this.utilService.deepCopy(operatingSystemRef) : new OperatingSystemRef();
  }

  public onSoftwareCompanyChange(softwareCompanyRef: SoftwareCompanyRef) {
    this.medicalEquipmentService.selectedSoftware.softwareCompanyRef =
      (softwareCompanyRef) ? this.utilService.deepCopy(softwareCompanyRef) : new OperatingSystemRef();
  }

  public onSoftwareNomenclatureChange(softwareNomenclatureRef: SoftwareNomenclatureRef) {
    this.medicalEquipmentService.selectedSoftware.softwareNomenclatureRef =
      (softwareNomenclatureRef) ? this.utilService.deepCopy(softwareNomenclatureRef) : new SoftwareNomenclatureRef();
  }

  public onCustomerChange(customerRef: OrganizationRef) {
    this.medicalEquipmentService.selectedSoftware.ownedByNodeRef =
      (customerRef) ? this.utilService.deepCopy(customerRef) : new OrganizationRef();
  }
}
