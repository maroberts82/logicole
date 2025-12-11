import { Component, OnInit, Input, EventEmitter, Output } from '@angular/core';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService} from '@lc-logger-service';


@Component({
  selector: 'lc-inv-location-finder',
  templateUrl: './inv-location-finder.component.html',
  styles: []
})
export class InvLocationFinderComponent implements OnInit {

  @Input()
  public popoverPlacement: string = 'auto';
  @Output()
  public inventoryRecordFoundEmitter = new EventEmitter<any>();


  public isFindCollapsed: boolean = true;
  public expandFindTxt: string = 'Expand Find Inventory Records [+]';
  public collapseFindTxt: string = 'Collapse Find Inventory Records [-]';
  public collapseExpandFindTxt: string;


  constructor(public inventoryService: InventoryService) { }

  public ngOnInit() {
    this.collapseExpandFindTxt = this.expandFindTxt;
  }

  public updateCollapse($event){
    $event.preventDefault();
    this.isFindCollapsed = !this.isFindCollapsed;
    if (this.isFindCollapsed){
      this.collapseExpandFindTxt = this.expandFindTxt;
    } else {
      this.collapseExpandFindTxt = this.collapseFindTxt;
    }
  }


  public useRecordFound(record: InvRecord) {
    const locationIds = record.itemLocations.map(t => t.itemLocationIdentifier);
    this.inventoryRecordFoundEmitter.emit(locationIds);

  }


}
