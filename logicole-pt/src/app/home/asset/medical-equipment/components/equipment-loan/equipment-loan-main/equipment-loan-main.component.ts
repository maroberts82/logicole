import {Component, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {EquipmentLoanGeneralComponent} from './equipment-loan-general/equipment-loan-general.component';
import {EquipmentLoanFromComponent} from './equipment-loan-from/equipment-loan-from.component';
import {EquipmentLoanToComponent} from './equipment-loan-to/equipment-loan-to.component';

@Component({
  selector: 'lc-equipment-loan-main',
  templateUrl: './equipment-loan-main.component.html'
})
export class EquipmentLoanMainComponent implements OnInit {
  @ViewChild(EquipmentLoanGeneralComponent, { static: false }) public equipmentLoanGeneralComponent: EquipmentLoanGeneralComponent;
  @ViewChild(EquipmentLoanFromComponent, { static: false }) public equipmentLoanFromComponent: EquipmentLoanFromComponent;
  @ViewChild(EquipmentLoanToComponent, {static: false}) public equipmentLoanToComponent: EquipmentLoanToComponent;

  constructor(public medicalEquipmentService: MedicalEquipmentService) { }

  public ngOnInit() {
  }

}
