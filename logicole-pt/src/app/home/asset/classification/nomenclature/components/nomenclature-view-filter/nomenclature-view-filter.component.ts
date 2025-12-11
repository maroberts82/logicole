import {Component, OnInit} from '@angular/core';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-nomenclature-view-filter',
  templateUrl: './nomenclature-view-filter.component.html'
})
export class NomenclatureViewFilterComponent implements OnInit {

  private allValue = 0;
  private locallyManagedValue = 1;
  private centrallyManagedValue = 2;

  public viewOptions: Array<any> = [
    {
      id: 'allRecordsViewOption',
      label: 'All Records',
      value: this.allValue,
      title: 'Click to view All Nomenclature Records in the search results',
      displayed: true
    },
    {
      id: 'locallyManagedViewOption',
      label: 'Locally Managed',
      value: this.locallyManagedValue,
      title: 'Click to view Locally Managed Nomenclature Records in the search results',
      displayed: true
    },
    {
      id: 'centrallyManagedViewOption',
      label: 'Centrally Managed',
      value: this.centrallyManagedValue,
      title: 'Click to view Centrally Managed Nomenclature Records in the search results',
      displayed: true
    }
  ];

  public selectedValue: number;

  constructor(private loginService: LoginService) {
  }

  public ngOnInit(): void {
    this.selectedValue = this.viewOptions[0].value;
  }

  public buildFilters(): any {
    const filters: Array<any> = [];
    if (this.selectedValue === this.centrallyManagedValue) {
      const fieldValuesIsCentrallyManaged = [];
      const fieldValueIsCentrallyManaged = {
        'field': 'isCentrallyManaged',
        'value': 'Y',
        'dateValue': null,
        'numericValue': null,
        'operator': null
      };
      fieldValuesIsCentrallyManaged.push(fieldValueIsCentrallyManaged);
      const filterIsCentrallyManaged = {
        'operator': 'and',
        'fieldValues': fieldValuesIsCentrallyManaged
      };
      filters.push(filterIsCentrallyManaged);

    } else if (this.selectedValue === this.locallyManagedValue) {
      const fieldValuesIsCentrallyManaged = [];
      const fieldValueIsCentrallyManaged = {
        'field': 'isCentrallyManaged',
        'value': 'N',
        'dateValue': null,
        'numericValue': null,
        'operator': null
      };
      fieldValuesIsCentrallyManaged.push(fieldValueIsCentrallyManaged);
      const filterIsCentrallyManaged = {
        'operator': 'and',
        'fieldValues': fieldValuesIsCentrallyManaged
      };
      filters.push(filterIsCentrallyManaged);

    }
    return filters;
  }

  public reset(): void {
    this.selectedValue = this.viewOptions[0].value;
  }

}
