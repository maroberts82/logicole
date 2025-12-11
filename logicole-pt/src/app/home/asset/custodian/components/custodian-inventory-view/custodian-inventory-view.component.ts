import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {CustodianService} from '../../services/custodian.service';
import {LcButtonComponent} from '@lc-common-components';

@Component({
  selector: 'lc-custodian-inventory-view',
  templateUrl: './custodian-inventory-view.component.html',
  styleUrls: []
})
export class CustodianInventoryViewComponent implements OnInit {
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  public inventoryCollapsed: boolean = false;

  @ViewChild('editButtonComponent', { static: false }) public editButtonComponent: LcButtonComponent;

  constructor(public custodianService: CustodianService) { }

  public ngOnInit(): void {
  }

  public onEditInventory() {
    this.editChange.emit(true);
  }
}
