import {Component, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {Asset} from '../../../../asset-management/models/asset.model';
import {MESoftware} from '../../../models/me-software.model';
import {MedicalEquipmentSoftware} from '../../../models/medical-equipment-software.model';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {OrganizationRef} from '@lc-app-models';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-software',
  templateUrl: './software.component.html'
})

export class SoftwareComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public equipmentCopy: Asset;
  public softwareListEdit: Array<MESoftware> = [];
  public deleteSoftwareList: Array<string> = [];

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isSoftwareEditable: boolean = true;
  public isSoftwareEditing: boolean = false;
  public isSoftwareNew: boolean = false;

  public loadingSoftware: boolean = false;
  public softwareList: Array<MedicalEquipmentSoftware> = [];

  @ViewChild('editSoftwareForm') public editSoftwareForm: NgForm;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    if (this.medicalEquipmentService.selectedEquipment) {
      this.loadMedicalEquipmentSoftware();
    }

    this.utilService.subscribeToRefresh(this.destroy$,
      this.medicalEquipmentService.refreshSoftwareList,
      this.loadMedicalEquipmentSoftware.bind(this));
  }

  public loadMedicalEquipmentSoftware(): void {
    this.loadingSoftware = true;
    this.medicalEquipmentService.getMedicalEquipmentSoftwareByAssetId(this.medicalEquipmentService.selectedEquipment.id)
      .pipe(tap(() => this.loadingSoftware = false),
        takeUntil(this.destroy$))
      .subscribe(softwareRecords => {
        for (const software of softwareRecords) {
          software.ownedByNodeRef = new OrganizationRef(software.ownedByNodeRef);
        }
        this.softwareList = softwareRecords;
      });
  }

  public viewSoftwareDetails(software: MedicalEquipmentSoftware): void {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_DETAILS,
      {
        'id': software.id
      });
  }

  public onCancelSoftwareEdit() {
    this.isSoftwareEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditSoftwareInformation() {
    this.isSoftwareEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onNewSoftwareClicked() {
    const newSoftware: MESoftware = new MESoftware();

    delete newSoftware.isMarkedForDelete;
    this.isSoftwareNew = true;
    this.isSoftwareEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    newSoftware.licenseInformation = '';
    newSoftware.title = '';
    newSoftware.version = '';
    newSoftware.installedBy = '';
    newSoftware.installedDate = null;
    this.softwareListEdit.push(newSoftware);
  }

  public onSaveSoftwareInformation() {
    this.isSoftwareEditing = false;
  }

  public onRemoveSoftware(index: number) {
    if (!this.utilService.isNullOrEmpty(this.softwareListEdit[index])) {
      this.softwareListEdit.splice(index, 1);
    }
  }
}
