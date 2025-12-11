import {AfterContentChecked, Component, Input, OnInit, ViewChild} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {LcDataWrapperComponent} from '@lc-common-components';

@Component({
  selector: 'lc-network',
  templateUrl: './network.component.html'
})
export class NetworkComponent {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  @ViewChild('equipNetworkDataWrapper', { static: true })
  public equipNetworkDataWrapper: LcDataWrapperComponent;
  public equipNetworkWrapperSettings: LcDataWrapperSettings = {
    id: 'networkSoftwareWrapper',
    title: 'Network Software',
    filterSettings: {
      fields: [
        'softwareTitle',
        'version',
        'installedBy',
        'dateInstalled'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'softwareTitle', label: 'Software Title'},
        {name: 'version', label: 'Version'},
        {name: 'installedBy', label: 'Installed By'},
        {name: 'dateInstalled', label: 'Date Installed'},

      ],
      sortDirection: '-',
      defaultSortField: 'softwareTitle'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: false
  };
  public networkSoftware: any[] = [];

  constructor() {
  }

  // public ngAfterContentChecked(): void {
  //   if ((!this.currentEquipmentRecord.networkSoftware || this.currentEquipmentRecord.networkSoftware.length > 0) && this.networkSoftware.length === 0) {
  //     this.networkSoftware = this.currentEquipmentRecord.networkSoftware;
  //     this.equipNetworkDataWrapper.populateDataList(this.networkSoftware);
  //   }
  // }
  //
  // public networkDataDisplayUpdated(data: any): void {
  //   this.networkSoftware = data.length ? data : [];
  // }

}
