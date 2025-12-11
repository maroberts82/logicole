import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-dual-listbox',
  templateUrl: './lc-dual-listbox.component.html'
})
export class LcDualListboxComponent implements OnInit {

  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public leftListLabel: string;
  @Input() public rightListLabel: string;
  @Input() public hideLabel: boolean;
  // If selected items on the left are no longer are valid they will not appear, you can set this to true to allow them to still appear in the left list.
  @Input() public includeInvalidItemsInSelectedList: boolean = false;
  @Input() public showPanel: boolean = false;
  @Input() public isDisabled: boolean;
  @Input() public leftList: Array<any> = [];
  @Input() public rightList: Array<any> = [];
  @Input() public optionsAsValueAndText: boolean = false;
  @Output() public valueChange = new EventEmitter<any>();

  public selectedLeftItems: Array<string> = [];
  public selectedRightItems: Array<string> = [];

  public leftListForDisplay: Array<any> = [];
  public rightListForDisplay: Array<any> = [];

  public stringListSummary: String = '';

  // public showPanel: boolean = false;

  constructor(private logger: LoggerService) {
  }

  public ngOnInit(): void {
    // If we have the data great. This will initialize it.
    this.initializeData(this.leftList, this.rightList);
    // this.showPanel = this.showPanelOnLoad;
  }

  // If we don't have the data at first this will be called from the parent component when the rest call returns
  public initializeData(leftList: Array<any>, rightList: Array<any>) {
    this.leftList = leftList;
    this.rightList = rightList;
    this.initializeLeftList();
    this.initializeRightList();
    this.removeDuplicatesFromRightList();
  }

  public getStringListSummary() {
    this.stringListSummary = (this.leftListForDisplay ? this.leftListForDisplay.length : '0') + ' item(s)';
  }

  public initializeLeftList() {
    const leftListTemp: Array<any> = [];
    if (this.leftList && this.rightList) {
      this.leftList.map(item => {
        if (!this.includeInvalidItemsInSelectedList) {
          const sourceItem = this.findSourceFor(item);
          if (sourceItem) {
            leftListTemp.push(sourceItem);
          } else {
            this.logger.warn('lc-dual-listbox component - Left list contains items not found in Right list!');
          }
        } else {
          leftListTemp.push(item);
        }
      });
    }
    this.leftListForDisplay = leftListTemp;
    this.getStringListSummary();
  }

  public initializeRightList() {
    let rightListTemp: Array<any> = [];
    if (this.rightList) {
      rightListTemp = this.rightList.map(item => {
        return item;
      });
    }
    this.rightListForDisplay = rightListTemp;
  }

  public findSourceFor(leftListItem): any {
    if (this.rightList) {
      // if (this.optionsAsValueAndText) {
      return this.rightList.find(item => item.value === leftListItem.value);
      // } else {
      //   console.log(leftListItem);
      //   console.log(this.rightList);
      //   const item = this.rightList.find(item => item === leftListItem);
      //   console.log(item);
      //   return item;
      // }
    }
  }

  public removeDuplicatesFromRightList(): void {
    for (const item of this.leftList) {
      this.removeInRightList(item);
    }
  }

  public removeInRightList(leftListItem: any): void {
    let index: number;
    // if (this.optionsAsValueAndText) {
    index = this.rightListForDisplay.findIndex(item => item.value === leftListItem.value);
    // } else {
    //   index = this.rightListForDisplay.findIndex(item => item === leftListItem);
    // }
    if (index !== -1) {
      this.rightListForDisplay.splice(index, 1);
    }
  }

  public moveSelectedToRightList(): void {
    for (let i = this.selectedLeftItems.length - 1; i >= 0; i--) {
      const listIndex = Number(this.selectedLeftItems[i]);
      this.rightListForDisplay.push(this.leftListForDisplay[listIndex]);
      this.leftListForDisplay.splice(listIndex, 1);
    }
    this.selectedLeftItems = [];
    this.sort(this.rightListForDisplay);
    this.updateDestinationModel();
  }

  public moveSelectedToLeftList(): void {
    for (let i = this.selectedRightItems.length - 1; i >= 0; i--) {
      const listIndex = Number(this.selectedRightItems[i]);
      this.leftListForDisplay.push(this.rightListForDisplay[listIndex]);
      this.rightListForDisplay.splice(listIndex, 1);
    }
    this.selectedRightItems = [];
    this.sort(this.leftListForDisplay);
    this.updateDestinationModel();
  }

  public moveAllToRightList(): void {
    this.leftListForDisplay.map(item => {
      this.rightListForDisplay.push(item);
    });
    this.leftListForDisplay = [];
    this.sort(this.rightListForDisplay);
    this.updateDestinationModel();
  }

  public moveAllToLeftList(): void {
    this.rightListForDisplay.map(item => {
      this.leftListForDisplay.push(item);
    });
    this.rightListForDisplay = [];
    this.sort(this.leftListForDisplay);
    this.updateDestinationModel();
  }

  public sort(arr: Array<any>) {
    return arr.sort((left, right) => {
      if (this.optionsAsValueAndText) {
        return (left.value.localeCompare(right.value));
      } else {
        return (left.text.localeCompare(right.text));
      }
    });
  }

  public getListBoxText(item: any): string {
    if (this.optionsAsValueAndText) {
      return item.value + ' - ' + item.text;
    } else {
      return item.text;
    }
  }

  private updateDestinationModel(): void {
    this.getStringListSummary();
    this.valueChange.emit(this.leftListForDisplay);
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }
}
  export class DualListItem {
  constructor(
    public value: string,
    public text: string
  ){}
}
