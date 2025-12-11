import {AfterContentChecked, Component, Input, OnInit, ViewChild} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {LcDataWrapperComponent} from '@lc-common-components';

@Component({
  selector: 'lc-components',
  templateUrl: './components.component.html'
})
export class ComponentsComponent {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  @ViewChild('equipComponentWrapper', { static: true })
  public equipComponentWrapper: LcDataWrapperComponent;
  public componentWrapperSettings: LcDataWrapperSettings = {
    id: 'componentsWrapper',
    title: 'Components',
    filterSettings: {
      fields: [
        'cMeEcnID',
        'cItemID',
        'cDeviceText',
        'cOrgName',
        'cMeMfgSerialID',
        'nameplateModel',
        'cManufMdlComnID',
        'cTotalAcqCost'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'cMeEcnID', label: 'Equipment Control Number'},
        {name: 'cItemID', label: 'Item ID'},
        {name: 'cDeviceText', label: 'Nomenclature'},
        {name: 'cOrgName', label: 'Manufacturer'},
        {name: 'cMeMfgSerialID', label: 'Manufacturer Serial Number'},
        {name: 'nameplateModel', label: 'Nameplate Model'},
        {name: 'cManufMdlComnID', label: 'Common Model'},
        {name: 'cTotalAcqCost', label: 'Acquisition Cost'}
      ],
      sortDirection: '-',
      defaultSortField: 'cMeEcnID'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: false
  };
  public components: any[] = [];

  constructor() {
  }

  // public ngAfterContentChecked(): void {
  //   if ((!this.currentEquipmentRecord.components || this.currentEquipmentRecord.components.length > 0) && this.components.length === 0) {
  //     this.components = this.currentEquipmentRecord.components;
  //     this.equipComponentWrapper.populateDataList(this.components);
  //   }
  // }
  //
  // public componentDataDisplayUpdated(data: any): void {
  //   this.components = data.length ? data : [];
  // }

}
