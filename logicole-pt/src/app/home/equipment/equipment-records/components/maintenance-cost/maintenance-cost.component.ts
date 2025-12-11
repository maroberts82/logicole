import {Component, Input, OnInit} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';

@Component({
  selector: 'lc-maintenance-cost',
  templateUrl: './maintenance-cost.component.html'
})
export class MaintenanceCostComponent {

  @Input() public currentEquipmentRecord: EquipmentRecord;
  public transposedData: Array<any> = [];

  constructor() {
  }

  private initializeTransposedData(inputData: Array<any>) {
    let j = 0;
    inputData.forEach(fieldArray => {
      const fieldLength = Object.keys(fieldArray).length;
      for (let i = 0; i < fieldLength; i++) {
        // for each column in the original data we will create a row in the transposed data
        this.transposedData[j++] = [];
      }
      // so now we should have an array of N objects where N = the number of columns in the original data
    });
    // add 2 more for Organizational and Contract section rows
    this.transposedData[j++] = [];
    this.transposedData[j++] = [];
  }

  private transpose(inputData: Array<any>) {

    // no matter what order the maintenance history array comes in - put it in the proper order
    inputData.sort(this.dynamicSort('fiscalYearDate'));

    let date0: number = 0;
    let date1: number = 0;

    if (inputData[0]) {
      date0 = parseInt(inputData[0].fiscalYearDate.substr(3, 4), 10);
    }
    if (inputData[1]) {
      date1 = parseInt(inputData[1].fiscalYearDate.substr(3, 4), 10);
    }

    if (date0 < date1) {
      inputData = inputData.reverse();
    }

    inputData.forEach((fieldArray, outerIndex) => {
      let index = 0;
      const fieldNames = Object.keys(fieldArray);
      fieldNames.forEach((field) => {
        this.transposedData[index++][outerIndex] = fieldArray[field];
        if (field === 'unscheduledWorkOrders') {
          this.transposedData[index++][outerIndex] = '-';
        }
        if (field === 'totalOrganizationCost') {
          this.transposedData[index++][outerIndex] = '-';
        }
      });
    });
  }

  // general comparator function that can be used to sort any array of objects on a specified property (i.e. field)
  private dynamicSort(property: string) {
    let sortOrder = 1;
    if (property[0] === '-') {
      sortOrder = -1;
      property = property.substr(1);
    }
    return (a, b) => {
      const result = (a[property] < b[property]) ? -1 : (a[property] > b[property]) ? 1 : 0;
      return result * sortOrder;
    };
  }

}
