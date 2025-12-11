import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {AssetClassificationService} from '../../../classification/services/asset-classification.service';
import {UtilService} from '../../../../../services/util.service';
import {CustodianService} from '../../services/custodian.service';
import {LcButtonComponent} from '@lc-common-components';

@Component({
  selector: 'lc-custodian-view',
  templateUrl: './custodian-view.component.html'
})
export class CustodianViewComponent implements OnInit {
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  public custodianCollapsed: boolean = false;
  public inventoryCollapsed: boolean = false;

  @ViewChild('editButtonComponent', { static: false }) public editButtonComponent: LcButtonComponent;

  constructor(public assetClassificationService: AssetClassificationService,
              public custodianService: CustodianService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onEdit() {
    this.editChange.emit(true);
  }
}
