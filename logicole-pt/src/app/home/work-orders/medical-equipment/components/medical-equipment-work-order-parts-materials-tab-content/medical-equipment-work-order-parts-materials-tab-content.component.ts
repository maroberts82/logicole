import {Component, ViewChild} from '@angular/core';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-parts-materials-tab-content',
  templateUrl: './medical-equipment-work-order-parts-materials-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent extends BaseWorkOrderComponent<WorkOrder> {
  @ViewChild('catalogedPartsDataWrapper', {static: true})
  public catalogedPartsDataWrapper: LcDataWrapperComponent;
  public catalogedPartsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogedPartsDataWrapper',
    title: 'Cataloged Parts',
    dataFields: [
      {name: 'partsManufacturer', label: 'Parts Manufacturer', sortable: true, filterable: true, exportable: true},
      {
        name: 'manufacturerPartNumber',
        label: 'Manufacturer Part #',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'partDescription', label: 'Part Description', sortable: true, filterable: true, exportable: true},
      {name: 'exchangeIndicator', label: 'Exchange Indicator', sortable: true, filterable: true, exportable: true},
      {name: 'quantityRequired', label: 'Quantity Required', sortable: true, filterable: true, exportable: true},
      {name: 'quantityReserved', label: 'Quantity Reserved', sortable: true, filterable: true, exportable: true},
      {name: 'quantityUsed', label: 'Quantity Used', sortable: true, filterable: true, exportable: true},
      {name: 'partCost', label: 'Part Cost', sortable: true, filterable: true, exportable: true},
      {name: 'extendedCost', label: 'Extended Cost', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    isCollapsible: true,
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'medical-equipment-cataloged-parts',
      exportAsExcelCsv: true
    }
  };

  @ViewChild('nonCatalogedPartsDataWrapper', {static: true})
  public nonCatalogedPartsDataWrapper: LcDataWrapperComponent;
  public nonCatalogedPartsDataWrapperSettings: LcDataWrapperSettings = {
    id: ' nonCatalogedPartsDataWrapper',
    title: 'Non-Cataloged Parts',
    dataFields: [
      {
        name: 'partDescription',
        label: 'Non-Cataloged Part Description',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'providedBy', label: 'Provided By', sortable: true, filterable: true, exportable: true},
      {name: 'quantityUsed', label: 'Quantity Used', sortable: true, filterable: true, exportable: true},
      {name: 'partCost', label: 'Part Cost', sortable: true, filterable: true, exportable: true},
      {name: 'extendedCost', label: 'Extended Cost', sortable: true, filterable: true, exportable: true},
      {name: 'date', label: 'Date', sortable: true, filterable: true, exportable: true},
      {name: 'technicianAssigned', label: 'Technician Assigned', sortable: true, filterable: true, exportable: true},
      {name: 'userId', label: 'User Id', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    isCollapsible: true,
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'medical-equipment-non-cataloged-parts',
      exportAsExcelCsv: true
    }
  };


  constructor(public workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }
}
