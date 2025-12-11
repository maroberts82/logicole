import {Component, OnInit} from '@angular/core';

@Component({
  selector: 'lc-acquisition-cost-filter',
  templateUrl: './acquisition-cost-filter.component.html'
})
export class AcquisitionCostFilterComponent implements OnInit {
  private zero: number = 0;
  private hugeNumber: number = 100000000000; // 100 billion
  private minimum: number;
  private maximum: number;
  public userSpecifiedMin: number;
  public userSpecifiedMax: number;
  public minValueValid: boolean;
  public maxValueValid: boolean;

  private allValuesOption: number = 0;
  private rangeOption: number = 1;
  private selectedValue: number;

  constructor() {
  }

  public ngOnInit(): void {
    this.selectedValue = this.allValuesOption;
    this.userSpecifiedMin = null;
    this.userSpecifiedMax = null;
  }

  public isAllValuesSelected(): boolean {
    return this.selectedValue === this.allValuesOption;
  }

  public isRangeSelected(): boolean {
    return this.selectedValue === this.rangeOption;
  }

  public selectAllValues(): void {
    this.selectedValue = this.allValuesOption;
  }

  public selectRange(): void {
    this.selectedValue = this.rangeOption;
  }

  public allowSearch(): boolean {
    return this.isAllValuesSelected() || (this.minValueValid && this.maxValueValid);
  }

  public buildFilter(): any {
    this.processValues();
    return {
      operator: 'and',
      fieldValues: [],
      fromValue: {
        field: 'acquisitionCost',
        numericValue: this.minimum,
        operator: 'GREATER_THAN_EQUALS'
      },
      toValue: {
        field: 'acquisitionCost',
        numericValue: this.maximum,
        operator: 'LESS_THAN_EQUALS'
      }
    };
  }

  private processValues(): void {
    if (this.isAllValuesSelected()) {
      this.minimum = this.zero;
      this.maximum = this.hugeNumber;
    } else {
      this.minimum = this.userSpecifiedMin;
      this.maximum = this.userSpecifiedMax;
    }
  }

  public reset(): void {
    this.ngOnInit();
  }

}
