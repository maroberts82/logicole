import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-fema',
  templateUrl: './fema.component.html'
})

export class FemaComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isFEMAEditable: boolean = true;
  public isFEMAEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelFEMAEdit() {
    this.isFEMAEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditFEMAInformation() {
    this.isFEMAEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveFEMAInformation() {
    this.isFEMAEditing = false;
  }
}
