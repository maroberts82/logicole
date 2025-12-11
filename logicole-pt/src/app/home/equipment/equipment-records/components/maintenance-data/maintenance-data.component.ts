import {Component, Input, OnInit} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';

@Component({
  selector: 'lc-maintenance-data',
  templateUrl: './maintenance-data.component.html'
})
export class MaintenanceDataComponent implements OnInit {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  constructor() {
  }

  public ngOnInit() {
  }

}
