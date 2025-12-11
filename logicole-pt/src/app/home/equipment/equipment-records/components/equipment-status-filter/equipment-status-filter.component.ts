import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'lc-equipment-status-filter',
  templateUrl: './equipment-status-filter.component.html'
})
export class EquipmentStatusFilterComponent implements OnInit {
  private activeOption: string = 'Active';
  private inactiveOption: string = 'Inactive';
  private selectedValue: string;

  constructor() {
  }

  public ngOnInit(): void {
    this.selectedValue = this.activeOption;
  }

  public selectActive(): void {
    this.selectedValue = this.activeOption;
  }

  public selectInactive(): void {
    this.selectedValue = this.inactiveOption;
  }

  public isActiveSelected(): boolean {
    return this.selectedValue === this.activeOption;
  }

  public isInactiveSelected(): boolean {
    return this.selectedValue === this.inactiveOption;
  }

  public buildFilter(): any {
    const filter = {
      operator: 'or',
      fieldValues: [
        {
          field: 'deleteInd',
          value: '',
          dateValue: null,
          numericValue: null,
          operator: null
        }
      ]
    };

    if (this.isActiveSelected()) {
      filter.fieldValues[0].value = 'N';
    } else {
      filter.fieldValues[0].value = 'Y';
    }

    return filter;
  }

  public reset(): void {
    this.ngOnInit();
  }

}
