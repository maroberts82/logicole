import {Component, OnInit} from '@angular/core';

@Component({
  selector: 'lc-space-size-filter',
  templateUrl: './space-size-filter.component.html'
})
export class SpaceSizeFilterComponent implements OnInit {
  private zero: number = 0;
  private hugeNumber: number = 100000000000; // 100 billion
  public minimum: number;
  public maximum: number;
  public userSpecifiedMin: number;
  public userSpecifiedMax: number;
  public minValueValid: boolean;
  public maxValueValid: boolean;

  public allValuesOption: number = 0;
  public rangeOption: number = 1;
  public selectedValue: number;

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
    const propertyName: string = 'roomSize';
    const propertyValues: number[] = [];
    if (this.isRangeSelected()) {
      propertyValues.push(this.minimum);
      propertyValues.push(this.maximum);
    }

    return {
      propName: propertyName,
      propValues: propertyValues,
      method: 'between'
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
