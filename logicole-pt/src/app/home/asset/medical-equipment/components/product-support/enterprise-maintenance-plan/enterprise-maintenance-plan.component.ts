import {Component, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-enterprise-maintenance-plan',
  templateUrl: './enterprise-maintenance-plan.component.html',
})

export class EnterpriseMaintenancePlanComponent implements OnInit {

  public equipmentCopy: Asset;

  public pocOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLoadingPocs: boolean = false;
  public isEMPEditable: boolean = true;
  public isEMPEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelEMPEdit() {
    this.isEMPEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditEMPInformation() {
    this.isEMPEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onItemManagerChange(id: String) {
  }

  public onProvisioningManagerChange(id: String) {
  }

  public onSaveEMPInformation() {
    this.isEMPEditing = false;
  }
}
