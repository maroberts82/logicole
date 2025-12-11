import {Component, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-navy',
  templateUrl: './navy.component.html'
})

export class NavyComponent implements OnInit {

  public equipmentCopy: Asset;

  public ercOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isNavyEditable: boolean = true;
  public isNavyEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelNavyEdit() {
    this.isNavyEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditNavyInformation() {
    this.isNavyEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveNavyInformation() {
    this.isNavyEditing = false;
  }
}
