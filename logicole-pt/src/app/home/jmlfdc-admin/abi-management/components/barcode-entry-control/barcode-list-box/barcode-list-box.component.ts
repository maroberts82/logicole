import {Component, Input} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {AbiService} from '../../../../../abi-search/services/abi.service';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-barcode-list-box',
  templateUrl: './barcode-list-box.component.html'
})
export class BarcodeListBoxComponent {

  @Input()
  public becId: string;
  @Input()
  public becLabel: string;
  @Input()
  public becPackagingModel: any;
  @Input()
  public showDropDownMode: boolean;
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

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private abiService: AbiService,
              private utilService: UtilService) {
  }

  public onSelectionChanged(): void {
    this.barcodeString = '';
  }

  public onAddEditStringClicked(): void {
    this.parseStatusMessage = null;
    switch (this.addEditMode) {
      case 'add':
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
        break;
      case 'edit':
        if (!this.utilService.listContainsString(this.becPackagingModel.barcodes, this.barcodeString)) {
          this.becPackagingModel.barcodes[this.indexBeingEdited] = this.barcodeString;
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
    this.indexBeingEdited = this.becPackagingModel.barcodes.findIndex(barcode => barcode === this.barcodeString);
  }

  public onDeleteStringClicked(): void {
    this.confirmationPanelMode = 'delete';
    this.confirmationPanelMessage = `Are you sure you wish to delete the selected barcodes: ${this.selectedBarcodes}?`;
    this.showConfirmationPanel = true;
  }

  public onConfirmPanelYesClicked() {
    if (this.confirmationPanelMode === 'delete') {
      this.selectedBarcodes.forEach(selectedBarcode => {
        const index = this.becPackagingModel.barcodes.findIndex(barcode => barcode === selectedBarcode);
        this.becPackagingModel.barcodes.splice(index, 1);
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
    if (this.becPackagingModel.barcodes === null) {
      this.becPackagingModel.barcodes = [];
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
          if (!this.utilService.listContainsString(this.becPackagingModel.barcodes, barcodeInfo.originalString)) {
            this.becPackagingModel.barcodes.push(barcodeInfo.originalString);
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
      if (!this.utilService.listContainsString(this.becPackagingModel.barcodes, barcode)) {
        this.becPackagingModel.barcodes.push(barcode);
      }
    }

    if (!this.utilService.isNullOrUndefined(barcodeInfo.gtin14)) {
      this.becPackagingModel.gtin = barcodeInfo.gtin14;
      this.logger.debug('Setting gtin to ' + barcodeInfo.gtin14);
    }

    if ((this.becPackagingModel.enterprisePackageIdentifier === null) ||
      (this.becPackagingModel.enterprisePackageIdentifier.trim() === '')) {
      if (barcodeInfo.hasGtin14) {
        this.becPackagingModel.enterprisePackageIdentifier = barcodeInfo.gtin14;
      } else if (barcodeInfo.barcodes.length > 0) {
        this.becPackagingModel.enterprisePackageIdentifier = barcodeInfo.barcodes[0];
      }
      this.logger.debug('Set the enterprise package identifier to ' + this.becPackagingModel.enterprisePackageIdentifier);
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
