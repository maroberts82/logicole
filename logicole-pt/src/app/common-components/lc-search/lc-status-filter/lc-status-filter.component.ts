import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';

@Component({
  selector: 'lc-status-filter',
  templateUrl: './lc-status-filter.component.html'
})
export class LcStatusFilterComponent implements OnInit {
  @Input() public filterName: string = 'Status';
  @Input() public configuredFieldName: string = 'status';

  public activeOption: string = 'Active';
  public inactiveOption: string = 'Inactive';
  public allOption: string = 'All';
  public selectedValue: string;

  @Output() public statusChange = new EventEmitter();

  constructor() {
  }

  public ngOnInit(): void {
    this.selectedValue = this.activeOption;
  }

  public emitChange() {
    this.statusChange.emit();
  }

  public isFilterRequired(): boolean {
    return this.isActiveSelected() || this.isInactiveSelected();
  }

  public selectActive(): void {
    this.selectedValue = this.activeOption;
    this.emitChange();
  }

  public selectInactive(): void {
    this.selectedValue = this.inactiveOption;
    this.emitChange();
  }

  public selectAll(): void {
    this.selectedValue = this.allOption;
    this.emitChange();
  }

  public isActiveSelected(): boolean {
    return this.selectedValue === this.activeOption;
  }

  public isInactiveSelected(): boolean {
    return this.selectedValue === this.inactiveOption;
  }

  public isAllSelected(): boolean {
    return this.selectedValue === this.allOption;
  }

  public buildFilter(): any {
    const propertyName: string = this.configuredFieldName;
    const propertyValues: boolean[] = [];
    if (this.isActiveSelected()) {
      propertyValues.push(true);
    } else if (this.isInactiveSelected()) {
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
