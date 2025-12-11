import {Component, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-cyber-general',
  templateUrl: './cyber-general.component.html'
})
export class CyberGeneralComponent implements OnInit {

  public equipmentCopy: Asset;

  public operatingSystemOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLoadingOperatingSystems: boolean = false;
  public isGeneralEditable: boolean = true;
  public isGeneralEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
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

  public onOperatingSystemChange(id: String) {
  }

  public onSaveGeneralInformation() {
    this.isGeneralEditing = false;
  }
}
