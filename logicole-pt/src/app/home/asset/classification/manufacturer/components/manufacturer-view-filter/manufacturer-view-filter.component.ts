import {Component, OnInit} from '@angular/core';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-manufacturer-view-filter',
  templateUrl: './manufacturer-view-filter.component.html'
})
export class ManufacturerViewFilterComponent implements OnInit {

  private allValue = 0;
  private InECRI = 1;
  private centrallyManagedValue = 2;

  public viewOptions: Array<any> = [
    {
      id: 'allRecordsViewOption',
      label: 'All Records',
      value: this.allValue,
      title: 'Click to view All Manufacturer Records in the search results',
      displayed: true
    },
    {
      id: 'activeInEcriOption',
      label: 'In ECRI',
      value: this.InECRI,
      title: 'Click to view In Active ECRI Records in the search results',
      displayed: true
    },
    {
      id: 'centrallyManagedViewOption',
      label: 'Centrally Managed',
      value: this.centrallyManagedValue,
      title: 'Click to view Centrally Managed Manufacturer Records in the search results',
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

    } else if (this.selectedValue === this.InECRI) {
      const fieldValuesIsActiveInEcri = [];
      const fieldValueIsActiveInEcri = {
        'field': 'isActiveInEcri',
        'value': 'N',
        'dateValue': null,
        'numericValue': null,
        'operator': null
      };
      fieldValuesIsActiveInEcri.push(fieldValueIsActiveInEcri);
      const filterIsInECRI = {
        'operator': 'and',
        'fieldValues': fieldValuesIsActiveInEcri
      };
      filters.push(filterIsInECRI);

    }
    return filters;
  }

  public reset(): void {
    this.selectedValue = this.viewOptions[0].value;
  }

}
