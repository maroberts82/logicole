import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-assemblage',
  templateUrl: './assemblage.component.html'
})

export class AssemblageComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isAssemblageEditable: boolean = true;
  public isAssemblageEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public editAssemblageInformation() {
  }

  public onCancelAssemblageEdit() {
    this.isAssemblageEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditAssemblageInformation() {
    this.isAssemblageEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveAssemblageInformation() {
    this.isAssemblageEditing = false;
  }
}
