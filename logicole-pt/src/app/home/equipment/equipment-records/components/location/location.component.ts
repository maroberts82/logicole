import {Component, Input, OnInit} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';

@Component({
  selector: 'lc-location',
  templateUrl: './location.component.html'
})
export class LocationComponent implements OnInit {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  constructor() {
  }

  public ngOnInit() {
  }

}
