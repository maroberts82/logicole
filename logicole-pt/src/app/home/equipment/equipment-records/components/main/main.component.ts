import {Component, Input, OnInit} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';

@Component({
  selector: 'lc-main',
  templateUrl: './main.component.html'
})
export class MainComponent implements OnInit {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  constructor() {
  }

  public ngOnInit() {
  }

}
