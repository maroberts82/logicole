import {Component, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {EquipmentItemsComponent} from './equipment-items/equipment-items.component';

@Component({
  selector: 'lc-equipment-loan-items',
  templateUrl: './equipment-loan-items.component.html'
})
export class EquipmentLoanItemsComponent implements OnInit {
  @ViewChild(EquipmentItemsComponent, { static: false }) public equipmentItemsComponent: EquipmentItemsComponent;

  constructor(public medicalEquipmentService: MedicalEquipmentService) {
  }

  public ngOnInit() {
  }

}
