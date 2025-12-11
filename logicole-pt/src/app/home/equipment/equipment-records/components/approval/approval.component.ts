import {Component, Input, OnInit} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';

@Component({
  selector: 'lc-approval',
  templateUrl: './approval.component.html'
})
export class ApprovalComponent implements OnInit {

  @Input() public currentEquipmentRecord: EquipmentRecord = new EquipmentRecord();

  constructor() {
  }

  public ngOnInit() {
  }

}
