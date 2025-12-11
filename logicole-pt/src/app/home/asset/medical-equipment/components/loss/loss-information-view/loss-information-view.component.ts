import {Component, Input, OnInit} from '@angular/core';
import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentLossRequest} from '../../../models/medical-equipment-loss-request.model';

@Component({
  selector: 'medical-equipment-loss-information-view',
  templateUrl: './loss-information-view.component.html',
  styles: []
})
export class LossInformationViewComponent implements OnInit {
  @Input() public organization: OrganizationRef = new OrganizationRef();
  @Input() public medicalEquipmentLossRequest: MedicalEquipmentLossRequest = new MedicalEquipmentLossRequest();

  constructor() { }

  public ngOnInit() {
  }

}
