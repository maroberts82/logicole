import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-marine-corps',
  templateUrl: './marine-corps.component.html'
})

export class MarineCorpsComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isMarineCorpsEditable: boolean = true;
  public isMarineCorpsEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelMarineCorpsEdit() {
    this.isMarineCorpsEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditMarineCorpsInformation() {
    this.isMarineCorpsEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveMarineCorpsInformation() {
    this.isMarineCorpsEditing = false;
  }
}
