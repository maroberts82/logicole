import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-inventory',
  templateUrl: './inventory.component.html'
})
export class InventoryComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isInventoryEditable: boolean = true;
  public isInventoryEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelInventoryEdit() {
    this.isInventoryEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditInventoryInformation() {
    this.isInventoryEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveInventoryInformation() {
    this.isInventoryEditing = false;
  }
}
