import {AfterContentChecked, Component, Input, OnInit, ViewChild} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {LcDataWrapperComponent} from '@lc-common-components';

@Component({
  selector: 'lc-software',
  templateUrl: './software.component.html'
})
export class SoftwareComponent {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  @ViewChild('equipSoftwareDataWrapper', { static: true })
  public equipSoftwareDataWrapper: LcDataWrapperComponent;
  public equipSoftwareWrapperSettings: LcDataWrapperSettings = {
    id: 'networkSoftwareWrapper',
    title: 'Software',
    filterSettings: {
      fields: [
        'controlNum',
        'nomenclature',
        'company',
        'type',
        'operatingSystem'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'controlNum', label: 'Control Number'},
        {name: 'nomenclature', label: 'Nomenclature'},
        {name: 'company', label: 'Company'},
        {name: 'type', label: 'Type'},
        {name: 'operatingSystem', label: 'Operating System'},

      ],
      sortDirection: '-',
      defaultSortField: 'controlNum'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: false
  };
  public software: any[] = [];

  constructor() {
  }
  //
  // public ngAfterContentChecked(): void {
  //   if ((!this.currentEquipmentRecord.software || this.currentEquipmentRecord.software.length > 0) && this.software.length === 0) {
  //     this.software = this.currentEquipmentRecord.software;
  //     this.equipSoftwareDataWrapper.populateDataList(this.software);
  //   }
  // }
  //
  // public softwareDataDisplayUpdated(data: any): void {
  //   this.software = data.length ? data : [];
  // }

}
