import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-accountable-equipment-maintenance',
  templateUrl: './accountable-equipment-maintenance.component.html'
})

export class AccountableEquipmentMaintenanceComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isAEMEditable: boolean = true;
  public isAEMEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelAEMEdit() {
    this.isAEMEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditAEMInformation() {
    this.isAEMEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveAEMInformation() {
    this.isAEMEditing = false;
  }
}
