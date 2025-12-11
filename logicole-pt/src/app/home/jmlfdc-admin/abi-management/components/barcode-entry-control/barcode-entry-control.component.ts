import {AfterContentChecked, Component, Input} from '@angular/core';

@Component({
  selector: 'lc-barcode-entry-control',
  templateUrl: './barcode-entry-control.component.html'
})
export class BarcodeEntryControlComponent implements AfterContentChecked {
  @Input()
  public becId: string;
  @Input()
  public becLabel: string;
  @Input()
  public becPackagingModel: any;
  @Input()
  public becDropdownMode: boolean;
  public stringListSummary: string = '0 items.';
  public showPanel: boolean = false;

  constructor() {
  }

  public ngAfterContentChecked(): void {
    this.updateStringListSummary();
  }

  public onTogglePanel() {
    this.showPanel = !this.showPanel;
  }

  private updateStringListSummary() {
    if ((this.becPackagingModel !== null) && (typeof this.becPackagingModel !== 'undefined')) {
      if ((this.becPackagingModel.barcodes !== null) && (typeof this.becPackagingModel.barcodes !== 'undefined')) {
        this.stringListSummary = this.becPackagingModel.barcodes.length + ' items.';
      }
    }
  }

}
