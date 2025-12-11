import {AfterContentChecked, Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {PackageUnitApiService} from '../../../../../services/package-unit-api/package-unit-api.service';
import {UtilService} from '../../../../../../../services/util.service';
import {PackagingDetail} from '../../../../../models/packaging-detail.model';

@Component({
  selector: 'lc-barcode',
  templateUrl: './barcode.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class BarcodeComponent implements OnInit, AfterContentChecked {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public packaging: PackagingDetail;
  @Input() public tooltip: string;
  @Input() public isReadOnly: boolean = false;

  public stringListSummary: string = '0 items.';
  public showPanel: boolean = false;

  constructor(private packageUnitApiService: PackageUnitApiService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
  }

  public ngAfterContentChecked(): void {
    this.updateStringListSummary();
  }

  public onTogglePanel() {
    this.showPanel = !this.showPanel;
  }

  private updateStringListSummary() {
    if ((!this.utilService.isNullOrUndefined(this.packaging)) && (!this.utilService.isNullOrUndefined(this.packaging.barcodes))) {
      this.stringListSummary = this.packaging.barcodes.length + ' items.';
    }
  }
}
