import {Component, OnInit} from '@angular/core';

@Component({
  selector: 'lc-space-vacant-filter',
  templateUrl: './space-vacant-filter.component.html'
})
export class SpaceVacantFilterComponent implements OnInit {

  public yesOption: string = 'Yes';
  public noOption: string = 'No';
  public allOption: string = 'All';
  public selectedValue: string;

  constructor() {
  }

  public ngOnInit(): void {
    this.selectedValue = this.allOption;
  }

  public isFilterRequired(): boolean {
    return this.isYesSelected() || this.isNoSelected();
  }

  public selectYes(): void {
    this.selectedValue = this.yesOption;
  }

  public selectNo(): void {
    this.selectedValue = this.noOption;
  }

  public selectAll(): void {
    this.selectedValue = this.allOption;
  }

  public isYesSelected(): boolean {
    return this.selectedValue === this.yesOption;
  }

  public isNoSelected(): boolean {
    return this.selectedValue === this.noOption;
  }

  public isAllSelected(): boolean {
    return this.selectedValue === this.allOption;
  }

  public buildFilter(): any {
    const propertyName: string = 'roomVacant';
    const propertyValues: boolean[] = [];
    if (this.isYesSelected()) {
      propertyValues.push(true);
    } else if (this.isNoSelected()) {
      propertyValues.push(false);
    }

    return {
      propName: propertyName,
      propValues: propertyValues,
      method: 'in'
    };
  }

  public reset(): void {
    this.ngOnInit();
  }

}
