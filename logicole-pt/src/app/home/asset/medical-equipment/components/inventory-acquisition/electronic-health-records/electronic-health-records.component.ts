import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-electronic-health-records',
  templateUrl: './electronic-health-records.component.html'
})
export class ElectronicHealthRecordsComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isEHREditable: boolean = true;
  public isEHREditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
  }

  public onCancelEHREdit() {
    this.isEHREditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditEHRInformation() {
    this.isEHREditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveEHRInformation() {
    this.isEHREditing = false;
  }
}
