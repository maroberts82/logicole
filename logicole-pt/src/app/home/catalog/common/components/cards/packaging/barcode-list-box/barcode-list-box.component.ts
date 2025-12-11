import {AfterContentChecked, Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import { ControlContainer, NgForm } from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {PackageUnitApiService} from '../../../../../services/package-unit-api/package-unit-api.service';
import {UtilService} from '../../../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {AbiService} from '../../../../../../abi-search/services/abi.service';
import {PackagingDetail} from '../../../../../models/packaging-detail.model';

@Component({
  selector: 'lc-barcode-list-box',
  templateUrl: './barcode-list-box.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class BarcodeListBoxComponent implements OnInit {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public packaging: PackagingDetail;
  @Input() public showDropDownMode: boolean;
  @Input() public isReadOnly: boolean = false;

  public selectedBarcodes: Array<any> = [];
  public showAddEditPanel: boolean = false;
  private addEditMode = null;
  public showConfirmationPanel = false;
  public confirmationPanelMessage: string;
  private confirmationPanelMode: string;
  private indexBeingEdited: number;
  public barcodeString: string = '';
  public parseStatusMessage = null;
  private barcodeInfo: any;

  public stringListSummary: string = '0 items.';
  public showPanel: boolean = false;

  public labels: any = {};

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private abiService: AbiService,
              private utilService: UtilService) {
    this.labels = {
      unit: 'Unit',
      quantity: 'Quantity'
    };
  }

  public ngOnInit() {
  }


  public onSelectionChanged(): void {
    this.barcodeString = '';
  }

  public onAddEditStringClicked(): void {
    this.parseStatusMessage = null;
    if (!this.utilService.isNullOrEmpty(this.barcodeString)) {
      this.barcodeString = this.barcodeString.trim().toUpperCase();
    }
    switch (this.addEditMode) {
      case 'add':
        if (this.utilService.isStringNullOrEmpty(this.barcodeString)){
          this.notificationService.errorMsg('The specified barcode could not be validated, and needs to be at least 6 characters long.');
        } else {
          this.abiService.parseBarcodeString(this.barcodeString).subscribe(response => {
              this.barcodeInfo = response;
              this.logger.debug('Parsed Barcode Info: ' + JSON.stringify(this.barcodeInfo, null, 3));
              this.updateRecordFromBarcodeInfo(this.barcodeInfo);
              this.showAddEditPanel = false;
              this.addEditMode = null;
            },
            () => {
              this.updateParseStatusMessage('The specified barcode could not be validated.');
            });
        }
        break;
      case 'edit':
        if (!this.utilService.listContainsString(this.packaging.barcodes, this.barcodeString)) {
          this.packaging.barcodes[this.indexBeingEdited] = this.barcodeString;
          this.showAddEditPanel = false;
          this.addEditMode = null;
        } else {
          this.updateParseStatusMessage('Barcode must be unique.');
        }
        break;
    }
  }

  public onAddEditCancelClicked(): void {
    this.showAddEditPanel = false;
    this.addEditMode = null;
  }

  public onAddStringClicked(): void {
    this.showAddEditPanel = true;
    this.addEditMode = 'add';
    this.barcodeString = '';
  }

  public onEditStringClicked(): void {
    this.showAddEditPanel = true;
    this.addEditMode = 'edit';
    this.barcodeString = this.selectedBarcodes[0];
    this.indexBeingEdited = this.packaging.barcodes.findIndex(barcode => barcode === this.barcodeString);
  }

  public onDeleteStringClicked(): void {
    this.confirmationPanelMode = 'delete';
    this.confirmationPanelMessage = `Are you sure you wish to delete the selected barcodes: ${this.selectedBarcodes}?`;
    this.showConfirmationPanel = true;
  }

  public onConfirmPanelYesClicked() {
    if (this.confirmationPanelMode === 'delete') {
      this.selectedBarcodes.forEach(selectedBarcode => {
        const index = this.packaging.barcodes.findIndex(barcode => barcode === selectedBarcode);
        this.packaging.barcodes.splice(index, 1);
      });
      this.selectedBarcodes = [];
    }
    this.showConfirmationPanel = false;
    this.confirmationPanelMessage = null;
    this.confirmationPanelMode = null;
  }

  public onConfirmPanelNoClicked() {
    this.showConfirmationPanel = false;
    this.confirmationPanelMessage = null;
  }

  private updateRecordFromBarcodeInfo(barcodeInfo: any): void {
    this.logger.debug('Inside updateRecordFromBarcodeInfo!!!!!!!');

    const barcodeType: string = barcodeInfo.barcodeType;
    this.updateParseStatusMessage('', false, false);
    if (this.packaging.barcodes === null) {
      this.packaging.barcodes = [];
    }
    if (this.utilService.isNullOrUndefined(barcodeInfo)) {
      if (this.utilService.isNullOrUndefined(barcodeInfo.barcodes)) {
        this.updateParseStatusMessage('An error occurred while processing the barcode information.');
        return;
      }
    }

    if (barcodeInfo.barcodes.length === 0) {
      if (!this.isHibccBarcode(barcodeType)) {
        if ((barcodeInfo.originalString !== null) && (barcodeInfo.originalString.length > 0)) {
          if (!this.utilService.listContainsString(this.packaging.barcodes, barcodeInfo.originalString)) {
            this.packaging.barcodes.push(barcodeInfo.originalString);
            return;
          }
        }
      } else {
        this.updateParseStatusMessage('No product identifier barcodes found.');
        return;
      }
    }

    for (let i = 0; i < barcodeInfo.barcodes.length; i++) {
      const barcode = barcodeInfo.barcodes[i];
      this.logger.debug('Adding barcode ' + barcode);
      if (!this.utilService.listContainsString(this.packaging.barcodes, barcode)) {
        this.packaging.barcodes.push(barcode);
      }
    }

    if (!this.utilService.isNullOrUndefined(barcodeInfo.gtin14)) {
      this.packaging.gtin = barcodeInfo.gtin14;
      this.logger.debug('Setting gtin to ' + barcodeInfo.gtin14);
    }

    if ((this.packaging.enterprisePackageIdentifier === null) ||
      (this.packaging.enterprisePackageIdentifier.trim() === '')) {
      if (barcodeInfo.hasGtin14) {
        this.packaging.enterprisePackageIdentifier = barcodeInfo.gtin14;
      } else if (barcodeInfo.barcodes.length > 0) {
        this.packaging.enterprisePackageIdentifier = barcodeInfo.barcodes[0];
      }
      this.logger.debug('Set the enterprise package identifier to ' + this.packaging.enterprisePackageIdentifier);
    }
  }

  private isHibccBarcode(barcodeType: string): boolean {
    let isHibccBarcode: boolean = false;
    if (barcodeType !== null) {
      switch (barcodeType.toUpperCase()) {
        case 'HIBCCPRIMARY':
        case 'HIBCCSECONDARY':
        case 'HIBCCCOMBINED':
          isHibccBarcode = true;
          break;
      }
    }
    return isHibccBarcode;
  }

  public showParseStatusMessage(): boolean {
    return (this.parseStatusMessage !== null);
  }

  private updateParseStatusMessage(message: string, showNotification: boolean = true, isError: boolean = true): void {
    let fullMessage: string = '';
    if (this.barcodeInfo) {
      const barcodeType: string = this.barcodeInfo.barcodeType;
      fullMessage = 'Parsed Barcode Type: ' + barcodeType;
    }
    if ((fullMessage.length > 0) && (message !== null) && (message.trim().length > 0)) {
      fullMessage += ' - ';
    }
    fullMessage += message;
    this.parseStatusMessage = fullMessage;
    if (showNotification) {
      if (isError) {
        this.notificationService.errorMsg(message);
      } else {
        this.notificationService.warningMsg(message);
      }
    }
  }
}
