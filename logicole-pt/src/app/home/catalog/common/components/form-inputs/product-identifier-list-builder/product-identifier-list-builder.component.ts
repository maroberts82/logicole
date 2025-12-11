import {AfterContentChecked, ChangeDetectionStrategy, Component, EventEmitter, Input, Output} from '@angular/core';
import {ProductIdentifier} from '@lc-app-models';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-product-identifier-list-builder',
  templateUrl: './product-identifier-list-builder.component.html'
})
export class ProductIdentifierListBuilderComponent implements AfterContentChecked {

  @Input()
  public pilId: string;
  @Input()
  public label: string;
  @Input()
  public pilModel: any[];
  @Input()
  public pilDisabled: boolean;
  @Output()
  public pilModelUpdated: EventEmitter<any[]> = new EventEmitter<any[]>();
  public productIdentifierListSummary: string = '0 items.';
  public showPanel: boolean = false;
  public topRowMode: string = '';
  public valueToDelete: string = 'need to fill this in';
  public selectedListItem: any = '';
  public workingList: Array<any> = [];
  public productIdentifier: any = null;

  constructor(private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngAfterContentChecked(): void {
    this.createWorkingList();
    this.updateProductIdentifierListSummary();
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }

  public onAddButtonClicked() {
    this.topRowMode = 'add';
    this.productIdentifier = new ProductIdentifier();
  }

  public onConfirmAddButtonClicked() {
    const newObj = {
      'identifier': this.safeTrimAndUppercase(this.productIdentifier.identifier),
      'identifierType': this.safeTrimAndUppercase(this.productIdentifier.identifierType),
    };
    if (this.utilService.isStringNullOrEmpty(newObj.identifier)) {
      this.notificationService.errorMsg('An identifier must be specified.');
    } else if (this.productIdentifierIsUnique(newObj)) {
      this.workingList.push(newObj);
      this.productIdentifier = null;
      this.topRowMode = null;
      this.refreshModel();
    } else {
      this.notificationService.errorMsg('The value already exists in the list.');
    }
  }

  public onCancelAddButtonClicked() {
    this.topRowMode = null;
  }

  public onEditButtonClicked() {
    const selectedItem = this.selectedProductIdentifier;
    this.productIdentifier = new ProductIdentifier({
      'identifier': selectedItem.identifier,
      'identifierType': selectedItem.identifierType,
    });
    this.topRowMode = 'update';
  }

  public onConfirmUpdateButtonClicked() {
    this.topRowMode = null;
    const selectedItem = this.selectedProductIdentifier;
    selectedItem.identifier = this.productIdentifier.identifier;
    selectedItem.identifierType = this.productIdentifier.identifierType;
    this.productIdentifier = null;
    this.refreshModel();
  }

  public onCancelUpdateButtonClicked() {
    this.topRowMode = null;
  }

  public onDeleteButtonClicked() {
    this.valueToDelete = this.selectedProductIdentifier.identifier;
    this.topRowMode = 'delete';
  }

  public onDeleteYesButtonClicked() {
    this.topRowMode = null;
    const productIndex = this.workingList.findIndex(product => product.identifier === this.selectedListItem);
    this.workingList.splice(productIndex, 1);
    this.refreshModel();
  }

  public onDeleteNoButtonClicked() {
    this.topRowMode = null;
  }

  private updateProductIdentifierListSummary() {
    if ((this.pilModel !== null) && (typeof this.pilModel !== 'undefined')) {
      this.productIdentifierListSummary = this.pilModel.length + ' items.';
    }
  }

  private createWorkingList() {
    this.workingList = [];
    if ((this.pilModel !== null) && (typeof this.pilModel !== 'undefined')) {
      for (let i = 0; i < this.pilModel.length; i++) {
        this.workingList.push(this.pilModel[i]);
      }
    }
  }

  private refreshModel() {
    if ((this.pilModel !== null) && (typeof this.pilModel !== 'undefined')) {
      this.pilModel = [];
      for (let i = 0; i < this.workingList.length; i++) {
        const item = this.workingList[i];
        this.pilModel.push({
          'identifier': item.identifier,
          'identifierType': item.identifierType,
        });
      }
      this.updateProductIdentifierListSummary();
      this.pilModelUpdated.emit(this.pilModel);
    }
  }

  public get selectedProductIdentifier() {
    if (this.selectedListItem) {
      return this.workingList.find(product => product.identifier === this.selectedListItem);
    }
    return null;
  }

  private safeTrimAndUppercase(value: string): string {
    if (!this.utilService.isNullOrEmpty(value)) {
      value = value.trim().toUpperCase();
    }
    return value;
  }

  private productIdentifierIsUnique(newObj: any): boolean {
    let isUnique: boolean = true;
    const newIdentifier: string = newObj.identifier;
    if (this.utilService.isStringNullOrEmpty(newIdentifier)) {
      isUnique = false;
    } else {
      for (let i = 0; i < this.workingList.length; i++) {
        const item: any = this.workingList[i];
        const identifier: string = item.identifier;
        if (!this.utilService.isStringNullOrEmpty(identifier)) {
          if (identifier.toLowerCase() === newIdentifier.toLowerCase()) {
            isUnique = false;
            break;
          }
        }
      }
    }
    return isUnique;
  }
}
