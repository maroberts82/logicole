import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-join-product-identifier-list-picker',
  templateUrl: './join-product-identifier-list-picker.component.html'
})
export class JoinProductIdentifierListPickerComponent implements OnInit {

  @Input()
  public pilpId: string;
  @Input()
  public pilpLabel: string;
  @Input()
  public pilpDestinationModel: any;
  @Input()
  public pilpSourceModelList: any[];
  @Input()
  public pilpPropertyName: string;
  public leftList: Array<any> = [];
  public rightList: Array<any> = [];
  public leftSelectedItems: Array<string> = [];
  public rightSelectedItems: Array<string> = [];
  public valueToAdd: string;
  public valueToDelete: string = 'need to fill this in';
  public displayMode: string = null;
  public productIdentifier: any = null;

  constructor() {
  }

  public ngOnInit(): void {
    this.initializeLeftList();
    this.initializeRightList();
  }

  private initializeLeftList() {
    this.leftList = [];
    if (!this.isObjectNotNullOrUndefined(this.pilpDestinationModel)) {
      const sourceList = this.pilpDestinationModel[this.pilpPropertyName];
      if (!this.isObjectNotNullOrUndefined(sourceList)) {
        for (let i = 0; i < sourceList.length; i++) {
          const value = sourceList[i];
          if ((!this.listContainsStringValue(this.leftList, value)) &&
            (!this.listContainsStringValue(this.rightList, value)) &&
            (!this.isObjectNotNullOrUndefined(value))) {
            this.leftList.push(value);
          }
        }
      }
    }
  }

  private initializeRightList() {
    this.rightList = [];
    if (!this.isObjectNotNullOrUndefined(this.pilpSourceModelList)) {
      for (let i = 0; i < this.pilpSourceModelList.length; i++) {
        const model = this.pilpSourceModelList[i];
        const sourceList = model[this.pilpPropertyName];
        if (!this.isObjectNotNullOrUndefined(sourceList)) {
          for (let j = 0; j < sourceList.length; j++) {
            const value = sourceList[j];
            if ((!this.listContainsStringValue(this.leftList, value)) &&
              (!this.listContainsStringValue(this.rightList, value)) &&
              (!this.isObjectNotNullOrUndefined(value))) {
              this.rightList.push(value);
            }
          }
        }
      }
    }
  }

  public getPropertyText(record) {
    return record[this.pilpPropertyName];
  }

  private listContainsStringValue(list: Array<string>, stringValue: string): boolean {
    let listContainsStringValue: boolean = false;
    for (let i = 0; i < list.length; i++) {
      if (list[i] === stringValue) {
        listContainsStringValue = true;
        break;
      }
    }
    return listContainsStringValue;
  }

  public moveSelectedRight(): void {
    for (let i = this.leftSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.leftSelectedItems[i];
      this.rightList.splice(this.rightList.length, 0, this.leftList[listIndex]);
      this.leftList.splice(Number(listIndex), 1);
    }
    this.sort(this.rightList);
    this.updateDestinationModel();
  }

  public moveSelectedLeft(): void {
    for (let i = this.rightSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.rightSelectedItems[i];
      this.leftList.splice(this.leftList.length, 0, this.rightList[listIndex]);
      this.rightList.splice(Number(listIndex), 1);
    }
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  public moveAllRight(): void {
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      this.rightList.push(value);
    }
    this.leftList = [];
    this.sort(this.rightList);
    this.updateDestinationModel();
  }

  public moveAllLeft(): void {
    for (let i = 0; i < this.rightList.length; i++) {
      const value = this.rightList[i];
      this.leftList.push(value);
    }
    this.rightList = [];
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  private sort(listObject: Array<any>) {
    listObject.sort((left, right) => {
      return (left.identifier.localeCompare(right.identifier));
    });
  }

  private updateDestinationModel(): void {
    this.pilpDestinationModel[this.pilpPropertyName] = [];
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      if (!this.isObjectNotNullOrUndefined(value)) {
        this.pilpDestinationModel[this.pilpPropertyName].push(value);
      }
    }
  }

  private isObjectNotNullOrUndefined(value: any): boolean {
    let isObjectNotNullOrUndefined: boolean = false;
    if ((value === null) || (value === undefined) || (value === 'undefined')) {
      isObjectNotNullOrUndefined = true;
    }
    return isObjectNotNullOrUndefined;
  }

  public addValueToLeftList() {
    this.displayMode = 'add';
    this.productIdentifier = {
      'identifier': '',
      'identifierType': ''
    };
  }

  public editSelectedLeftListValue() {
    this.displayMode = 'update';
    const selectedItem = this.leftList[this.leftSelectedItems[0]];
    this.productIdentifier = {
      'identifier': selectedItem.identifier,
      'identifierType': selectedItem.identifierType,
    };
  }

  public deleteSelectedLeftListValues() {
    if (this.leftSelectedItems.length > 0) {
      this.displayMode = 'delete';
      if (this.leftSelectedItems.length === 1) {
        this.valueToDelete = '\'' + this.leftList[this.leftSelectedItems[0]].identifier + '\'';
      } else {
        this.valueToDelete = 'the items that are selected';
      }
    }
  }

  public onConfirmAddButtonClicked() {
    const newObject = {
      'identifier': this.productIdentifier.identifier,
      'identifierType': this.productIdentifier.identifierType,
    };
    this.leftList.push(newObject);
    this.productIdentifier = null;
    this.displayMode = null;
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  public onCancelAddButtonClicked() {
    this.displayMode = null;
  }

  public onConfirmUpdateButtonClicked() {
    this.displayMode = null;
    const selectedItem = this.leftList[this.leftSelectedItems[0]];
    selectedItem.identifier = this.productIdentifier.identifier;
    selectedItem.identifierType = this.productIdentifier.identifierType;
    this.productIdentifier = null;
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  public onCancelUpdateButtonClicked() {
    this.displayMode = null;
  }

  public onDeleteYesButtonClicked() {
    this.displayMode = null;
    for (let index = this.leftSelectedItems.length - 1; index >= 0; index--) {
      const rowToDelete = Number(this.leftSelectedItems[index]);
      this.leftList.splice(rowToDelete, 1);
    }
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  public onDeleteNoButtonClicked() {
    this.displayMode = null;
  }

  public getListBoxText(piObject) {
    return piObject.identifier + ' (' + piObject.identifierType + ')';
  }
}
