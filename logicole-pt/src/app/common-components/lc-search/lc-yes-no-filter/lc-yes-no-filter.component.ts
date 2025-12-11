import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';

@Component({
  selector: 'lc-yes-no-filter',
  templateUrl: './lc-yes-no-filter.component.html'
})
export class LcYesNoFilterComponent implements OnInit {
  @Input() public filterId: string;
  @Input() public filterName: string = 'YesNo';
  @Input() public configuredFieldName: string = 'yesno';
  @Input() public selectedValue: string;
  @Input() public displayAllOption: boolean = true;

  public yesOption: string = 'Yes';
  public noOption: string = 'No';
  public allOption: string = 'All';

  @Output() public statusChange = new EventEmitter();

  constructor() {
  }

  public ngOnInit(): void {

    if (!this.selectedValue){
      this.selectedValue = this.allOption;
    }

    if (this.filterId) {
      this.filterId = this.filterId + 'YesNo';
    } else {
      this.filterId = 'yesNo';
    }
  }

  public emitChange() {
    this.statusChange.emit();
  }

  public isFilterRequired(): boolean {
    return this.isYesSelected() || this.isNoSelected();
  }

  public onYesClick(): void {
    this.selectedValue = this.yesOption;
    this.emitChange();
  }

  public onNoClick(): void {
    this.selectedValue = this.noOption;
    this.emitChange();
  }

  public onAllClick(): void {
    this.selectedValue = this.allOption;
    this.emitChange();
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
    const propertyName: string = this.configuredFieldName;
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
