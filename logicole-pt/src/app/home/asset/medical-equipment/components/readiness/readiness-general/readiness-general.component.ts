import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-readiness-general',
  templateUrl: './readiness-general.component.html'
})

export class ReadinessGeneralComponent implements OnInit {

  public equipmentCopy: Asset;

  public ercOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isGeneralEditing: boolean = false;
  public isLoadingERCs: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public editGeneralInformation() {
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

  public onERCChange(id: String) {
  }

  public onSaveGeneralInformation() {
    this.isGeneralEditing = false;
  }
}
