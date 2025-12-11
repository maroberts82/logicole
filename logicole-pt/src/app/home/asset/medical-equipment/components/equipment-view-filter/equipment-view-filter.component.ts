import {Component, OnInit} from '@angular/core';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-equipment-view-filter',
  templateUrl: './equipment-view-filter.component.html'
})
export class EquipmentViewFilterComponent implements OnInit {

  private allValue = 0;
  private equipmentManagementValue = 1;
  private maintenanceRequiredValue = 2;
  private assemblageManagementValue = 3;

  public viewOptions: Array<any> = [
    {
      id: 'allRecordsViewOption',
      label: 'All Records',
      value: this.allValue,
      title: 'Click to view All Equipment Records in the search results',
      displayed: true
    },
    // {
    //   id: 'equipmentManagementViewOption',
    //   label: 'Equipment Management',
    //   value: this.equipmentManagementValue,
    //   name: 'Click to view Equipment Management Equipment Records in the search results',
    //   displayed: true
    // },
    {
      id: 'maintenanceRequiredViewOption',
      label: 'Maintenance Required',
      value: this.maintenanceRequiredValue,
      title: 'Click to view Maintenance Required Equipment Records in the search results',
      displayed: true
    },
    // {
    //   id: 'assemblageManagementViewOption',
    //   label: 'Assemblage Management',
    //   value: this.assemblageManagementValue,
    //   name: 'Click to view Assemblage Management Equipment Records in the search results',
    //   displayed: true
    // }
  ];

  public selectedValue: number;

  constructor(private loginService: LoginService) {
  }

  public ngOnInit(): void {
    if (!this.isAllOptionDisplayed()) {
      // Remove the all option
      this.viewOptions.splice(0, 1);
    }
    this.selectedValue = this.viewOptions[0].value;
  }

  public buildFilters(): Array<any> {
    const filters: Array<any> = [];
    // if (this.selectedValue === this.equipmentManagementValue) {
    //   const fieldValuesAEC = [];
    //   const fieldValueAEC = {
    //     'field': 'eiAccntblCd',
    //     'value': 'Y',
    //     'dateValue': null,
    //     'numericValue': null,
    //     'operator': null
    //   };
    //   fieldValuesAEC.push(fieldValueAEC);
    //   const filterAEC = {
    //     'operator': 'and',
    //     'fieldValues': fieldValuesAEC
    //   };
    //   filters.push(filterAEC);
    //
    //   const fieldValuesWRM = [];
    //   const fieldValueWRMN = {
    //     'field': 'meWrmPeactmCd',
    //     'value': 'N',
    //     'dateValue': null,
    //     'numericValue': null,
    //     'operator': null
    //   };
    //   const fieldValueWRMB = {
    //     'field': 'meWrmPeactmCd',
    //     'value': 'B',
    //     'dateValue': null,
    //     'numericValue': null,
    //     'operator': null
    //   };
    //   fieldValuesWRM.push(fieldValueWRMN);
    //   fieldValuesWRM.push(fieldValueWRMB);
    //   const filterWRM = {
    //     'operator': 'or',
    //     'fieldValues': fieldValuesWRM
    //   };
    //   filters.push(filterWRM);
    // } else
    if (this.selectedValue === this.maintenanceRequiredValue) {
      const fieldValues = [];
      const fieldValue = {
        'field': 'isMaintenanceRequired',
        'value': 'Y',
        'dateValue': null,
        'numericValue': null,
        'operator': null
      };
      fieldValues.push(fieldValue);
      const filter = {
        'operator': 'and',
        'fieldValues': fieldValues
      };
      filters.push(filter);
    }
    // else if (this.selectedValue === this.assemblageManagementValue) {
    //   const fieldValuesAEC = [];
    //   const fieldValueAEC = {
    //     'field': 'eiAccntblCd',
    //     'value': 'Y',
    //     'dateValue': null,
    //     'numericValue': null,
    //     'operator': null
    //   };
    //   fieldValuesAEC.push(fieldValueAEC);
    //   const filterAEC = {
    //     'operator': 'and',
    //     'fieldValues': fieldValuesAEC
    //   };
    //   filters.push(filterAEC);
    //
    //   const fieldValuesWRM = [];
    //   const fieldValueWRMN = {
    //     'field': 'meWrmPeactmCd',
    //     'value': 'Y',
    //     'dateValue': null,
    //     'numericValue': null,
    //     'operator': null
    //   };
    //   const fieldValueWRMB = {
    //     'field': 'meWrmPeactmCd',
    //     'value': 'B',
    //     'dateValue': null,
    //     'numericValue': null,
    //     'operator': null
    //   };
    //   fieldValuesWRM.push(fieldValueWRMN);
    //   fieldValuesWRM.push(fieldValueWRMB);
    //   const filterWRM = {
    //     'operator': 'or',
    //     'fieldValues': fieldValuesWRM
    //   };
    //   filters.push(filterWRM);
    // }
    return filters;
  }

  private isAllOptionDisplayed(): boolean {
    return this.loginService.getCurrentUserProfileNodeRefName().toUpperCase() !== 'SITE';
  }

  public reset(): void {
    this.selectedValue = this.viewOptions[0].value;
  }

}
