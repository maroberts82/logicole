import {AfterContentChecked, ChangeDetectionStrategy, Component, EventEmitter, Input, Output} from '@angular/core';
import {ProductIdentifier} from '@lc-app-models';

@Component({
  selector: 'lc-product-identifier-list',
  templateUrl: './product-identifier-list.component.html'
})
export class ProductIdentifierListComponent implements AfterContentChecked {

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

  constructor() {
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
      'identifier': this.productIdentifier.identifier,
      'identifierType': this.productIdentifier.identifierType,
    };
    this.workingList.push(newObj);
    this.productIdentifier = null;
    this.topRowMode = null;
    this.refreshModel();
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

}
