import {Component, Input, OnInit} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-join-number-list-picker',
  templateUrl: './join-number-list-picker.component.html'
})
export class JoinNumberListPickerComponent implements OnInit {

  @Input()
  public slpId: string;
  @Input()
  public slpLabel: string;
  @Input()
  public slpDestinationModel: any;
  @Input()
  public slpSourceModelList: Array<any>;
  @Input()
  public slpPropertyName: string;
  public leftList: Array<number> = [];
  public rightList: Array<number> = [];
  public leftSelectedItems: Array<number> = [];
  public rightSelectedItems: Array<number> = [];
  public valueToAdd: number = null;
  public valueToUpdate: number;
  public valueToDelete: string = 'need to fill this in';
  public displayMode: string = 'add';

  constructor(private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.initializeLeftList();
    this.initializeRightList();
  }

  private initializeLeftList() {
    this.leftList = [];
    if ((this.slpDestinationModel !== null) && (this.slpDestinationModel !== undefined)) {
      const sourceList = this.slpDestinationModel[this.slpPropertyName];
      if ((sourceList !== null) && (sourceList !== undefined)) {
        for (let i = 0; i < sourceList.length; i++) {
          const value = sourceList[i];
          if ((!this.listContainsNumberValue(this.leftList, value)) &&
            (!this.listContainsNumberValue(this.rightList, value)) &&
            (!this.utilService.isNullOrEmpty(value))) {
            this.leftList.push(value);
          }
        }
      }
    }
  }

  private initializeRightList() {
    this.rightList = [];
    if ((this.slpSourceModelList !== null) && (this.slpSourceModelList !== undefined)) {
      for (let i = 0; i < this.slpSourceModelList.length; i++) {
        const model = this.slpSourceModelList[i];
        const sourceList = model[this.slpPropertyName];
        if ((sourceList !== null) && (sourceList !== undefined)) {
          for (let j = 0; j < sourceList.length; j++) {
            const value = sourceList[j];
            if ((!this.listContainsNumberValue(this.leftList, value)) &&
              (!this.listContainsNumberValue(this.rightList, value)) &&
              (!this.utilService.isNullOrEmpty(value))) {
              this.rightList.push(value);
            }
          }
        }
      }
    }
  }

  public getPropertyText(record) {
    return record[this.slpPropertyName];
  }

  private listContainsNumberValue(list: Array<number>, numberValue: number): boolean {
    let listContainsNumberValue: boolean = false;
    for (let i = 0; i < list.length; i++) {
      if (list[i] === numberValue) {
        listContainsNumberValue = true;
        break;
      }
    }
    return listContainsNumberValue;
  }

  public moveSelectedRight(): void {
    for (let i = this.leftSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.leftSelectedItems[i];
      this.rightList.splice(this.rightList.length, 0, this.leftList[listIndex]);
      this.leftList.splice(Number(listIndex), 1);
    }
    this.rightList.sort((left, right) => {
      return (this.compareNumbers(left, right));
    });
    this.updateDestinationModel();
  }

  public moveSelectedLeft(): void {
    for (let i = this.rightSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.rightSelectedItems[i];
      this.leftList.splice(this.leftList.length, 0, this.rightList[listIndex]);
      this.rightList.splice(Number(listIndex), 1);
    }
    this.leftList.sort((left, right) => {
      return (this.compareNumbers(left, right));
    });
    this.updateDestinationModel();
  }

  public moveAllRight(): void {
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      this.rightList.push(value);
    }
    this.leftList = [];
    this.rightList.sort((left, right) => {
      return (this.compareNumbers(left, right));
    });
    this.updateDestinationModel();
  }

  public moveAllLeft(): void {
    for (let i = 0; i < this.rightList.length; i++) {
      const value = this.rightList[i];
      this.leftList.push(value);
    }
    this.rightList = [];
    this.leftList.sort((left, right) => {
      return (this.compareNumbers(left, right));
    });
    this.updateDestinationModel();
  }

  private updateDestinationModel(): void {
    this.slpDestinationModel[this.slpPropertyName] = [];
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      if (!this.utilService.isNullOrEmpty(value)) {
        this.slpDestinationModel[this.slpPropertyName].push(value);
      }
    }
  }

  public addValueToLeftList() {
    if (!this.utilService.isNullOrEmpty(this.valueToAdd)) {
      this.leftList.push(this.valueToAdd);
      this.valueToAdd = null;
      this.leftList.sort((left, right) => {
        return (this.compareNumbers(left, right));
      });
      this.updateDestinationModel();
    }
  }

  public editSelectedLeftListValue() {
    this.displayMode = 'edit';
    this.valueToUpdate = this.leftList[this.leftSelectedItems[0]];
  }

  public deleteSelectedLeftListValues() {
    if (this.leftSelectedItems.length > 0) {
      this.displayMode = 'delete';
      if (this.leftSelectedItems.length === 1) {
        this.valueToDelete = '\'' + this.leftList[this.leftSelectedItems[0]] + '\'';
      } else {
        this.valueToDelete = 'the items that are selected';
      }
    }
  }

  public onConfirmDelete() {
    this.moveSelectedRight();
    this.displayMode = 'add';
  }

  public onCancelDelete() {
    this.displayMode = 'add';
  }

  public onConfirmUpdate() {
    this.leftList[this.leftSelectedItems[0]] = this.valueToUpdate;
    this.displayMode = 'add';
  }

  public onCancelUpdate() {
    this.displayMode = 'add';
  }

  public compareNumbers(left: number, right: number): number {
    return (left - right);
  }
}
