import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil, tap} from 'rxjs/operators';
import {SoftwareLicense} from '../../models/software-license.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {LicenseRegistry} from '../../models/license-registry.model';
import {AssetRef} from '../../../asset-management/models/asset-ref.model';
import {LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';
import {NgForm} from '@angular/forms';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';

@Component({
  selector: 'lc-equipment-software-license',
  templateUrl: './equipment-software-license.component.html',
  styleUrls: []
})
export class EquipmentSoftwareLicenseComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public newSoftware: boolean = false;

  @ViewChild('softwareLicenseForm') public softwareLicenseForm: NgForm;

  public isEditingSoftwareLicense: boolean = false;
  public collapsed: boolean = false;
  public editIndex: number = null;
  public canEdit: boolean = false;

  public mediumTypeOptions: string[] = null;
  public isLoadingMediumTypes: boolean = false;

  public softwareLicenseEdit: SoftwareLicense = null;

  public licensesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'licensesDataWrapperSettings',
    title: 'Software Licenses',
    paginationSettings: {itemsPerPage: 10},
    showRefresh: false,
    showExport: false,
    isInnerObject: true,
    dataFields: [
      {name: 'medium', label: 'Medium', sortable: true, filterable: false, exportable: true},
      {name: 'controlNumber', label: 'Control Number', sortable: true, filterable: false, exportable: true},
      {name: 'location', label: 'Location', sortable: true, filterable: false, exportable: true},
      {name: 'licenseNumber', label: 'License Number', sortable: true, filterable: false, exportable: true},
      {name: 'acquisitionDate', label: 'Acquisition Date', sortable: true, filterable: false, exportable: true},
      {name: 'expirationDate', label: 'Expiration Date', sortable: true, filterable: false, exportable: true},
      {name: 'totalQuantity', label: 'Total Quantity', sortable: true, filterable: false, exportable: true},
      {name: 'quantityAvailable', label: 'Available Quantity', sortable: true, filterable: false, exportable: true},
      {name: 'cost', label: 'Cost', sortable: true, filterable: false, exportable: true}

    ],
    headerButtons: [],
    sortSettings: {
      sortFields: [
        {name: 'medium', label: 'Medium'},
        {name: 'controlNumber', label: 'Control Number'},
        {name: 'location', label: 'Location'},
        {name: 'licenseNumber', label: 'License Number'},
        {name: 'acquisitionDate', label: 'Acquisition Date'},
        {name: 'expirationDate', label: 'Expiration Date'},
        {name: 'totalQuantity', label: 'Total Quantity'},
        {name: 'quantityAvailable', label: 'Available Quantity'},
        {name: 'cost', label: 'Cost'},
      ],
      sortDirection: '-',
      defaultSortField: 'acquisitionDate'
    },
  };

  private newLicenseButton: LcHeaderButton = {
    actionId: 'newLicense', text: 'New', icon: 'fa-plus'
  };

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    this.loadMediumTypes();
    this.checkPermission();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private checkPermission(): void {
    if (this.permissionService.checkElements(ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_EDIT)) {
      this.canEdit = true;
      this.licensesDataWrapperSettings.headerButtons.push(this.newLicenseButton);
    }
  }

  public onAddSoftwareLicense(): void {
    const selectedSoftwareLicense: SoftwareLicense = new SoftwareLicense();
    selectedSoftwareLicense.newLicense = true;
    selectedSoftwareLicense.acquisitionDate = new Date();
    selectedSoftwareLicense.expirationDate = new Date();
    selectedSoftwareLicense.registryList = [];
    this.medicalEquipmentService.selectedSoftware.licenses.unshift(selectedSoftwareLicense);
    this.isEditingSoftwareLicense = true;
    this.medicalEquipmentService.editingAnySoftwareComponent = true;
  }

  public onCancelSoftwareLicense(index: number): void {
    if (!this.newSoftware) {
      if (this.softwareLicenseEdit) {
        this.medicalEquipmentService.selectedSoftware.licenses[index] = this.softwareLicenseEdit;
        this.softwareLicenseEdit = null;
        this.editIndex = null;
      } else {
        this.medicalEquipmentService.selectedSoftware.licenses =
          this.medicalEquipmentService.selectedSoftware.licenses.filter(license => license.newLicense !== true);
      }
      this.isEditingSoftwareLicense = false;
      this.medicalEquipmentService.editingAnySoftwareComponent = false;
      this.toggleButtons(false);
    } else {
      this.medicalEquipmentService.selectedSoftware.licenses.splice(index, 1);
    }
  }

  public saveSoftwareLicense(): void {
    if (this.softwareLicenseForm.valid) {
      this.medicalEquipmentService.saveEquipmentSoftwareLicense(this.medicalEquipmentService.selectedSoftware)
        .pipe(takeUntil(this.destroy$))
        .subscribe(equipmentSoftware => {
          this.medicalEquipmentService.setSelectedEquipmentSoftware(equipmentSoftware);
          this.isEditingSoftwareLicense = false;
          this.medicalEquipmentService.editingAnySoftwareComponent = false;
          this.toggleButtons(false);
          this.editIndex = null;
          this.notificationService.successMsg('Equipment Software License saved');
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.softwareLicenseForm));
    }
  }

  public onEditLicense(license: SoftwareLicense, index: number): void {
    this.editIndex = index;
    this.softwareLicenseEdit = this.utilService.deepCopy(license);
    if (!this.utilService.isArrayNullOrEmpty(license.registryList)) {
      for (const registry of license.registryList) {
        if (registry.assetRef) {
          registry.ecn = registry.assetRef.identifier;
        }
      }
    }
    this.isEditingSoftwareLicense = true;
    this.medicalEquipmentService.editingAnySoftwareComponent = true;
    this.toggleButtons(true);
  }

  public onRemoveLicense(license: SoftwareLicense): void {
    this.isEditingSoftwareLicense = true;
    license.markedForDelete = true;
    this.toggleButtons(true);
  }

  public onCancelRemove(license: SoftwareLicense): void {
    this.isEditingSoftwareLicense = false;
    license.markedForDelete = false;
    this.toggleButtons(false);
  }

  public onConfirmRemove(): void {
    this.medicalEquipmentService.selectedSoftware.licenses =
      this.medicalEquipmentService.selectedSoftware.licenses.filter(license => license.markedForDelete !== true);
    if (!this.newSoftware) {
      this.saveSoftwareLicense();
    }
  }

  public loadMediumTypes(): void {
    if (!this.mediumTypeOptions) {
      this.isLoadingMediumTypes = true;
      this.medicalEquipmentService.getMediumTypes()
        .pipe(tap(() => this.isLoadingMediumTypes = false),
          takeUntil(this.destroy$))
        .subscribe(mediumTypes => {
          this.mediumTypeOptions = mediumTypes;
        });
    }
  }

  public onAddRegistry(license: SoftwareLicense): void {
    if (this.utilService.isArrayNullOrEmpty(license.registryList)) {
      license.registryList = [];
    }
    license.registryList.push(new LicenseRegistry());
  }

  public onRemoveRegistry(license: SoftwareLicense, index: number): void {
    license.registryList.splice(index, 1);
  }

  public getMedicalEquipmentByECN(registry: LicenseRegistry) {
    registry.assetRef = null;
    registry.searching = true;
    registry.searchFailed = null;
    registry.searchSuccess = null;
    this.medicalEquipmentService.getMedicalEquipmentByECN(registry.ecn, this.medicalEquipmentService.selectedSoftware.ownedByNodeRef.id)
      .pipe(tap(() => registry.searching = false),
        takeUntil(this.destroy$))
      .subscribe(record => {
        if (record) {
          registry.assetRef = new AssetRef();
          registry.assetRef.id = record.id;
          registry.assetRef.identifier = record.identifier;
          registry.assetRef.nomenclatureRef = record.nomenclatureRef;
          registry.assetRef.facilityRef = record.locationInformation.facilityRef;
          registry.searchSuccess = 'Medical Equipment Record Found';
        } else {
          registry.searchFailed = 'No Medical Equipment Record Found';
        }
      });
  }

  public onDataDisplayUpdated(data: SoftwareLicense[]) {
    if (data) {
      this.medicalEquipmentService.selectedSoftware.licenses = data.length ? data : [];
    }
  }

  public onHeaderButtonClicked() {
    this.onAddSoftwareLicense();
    if (!this.newSoftware) {
      this.toggleButtons(true);
    }
  }

  public toggleButtons(toggle: boolean) {
    if (toggle) {
      this.licensesDataWrapperSettings.headerButtons = [];
    } else {
      this.licensesDataWrapperSettings.headerButtons.push(this.newLicenseButton);
    }
  }

  public viewMedicalEquipment(assetId: string) {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS,
      {'id': assetId}, true);
  }
}
