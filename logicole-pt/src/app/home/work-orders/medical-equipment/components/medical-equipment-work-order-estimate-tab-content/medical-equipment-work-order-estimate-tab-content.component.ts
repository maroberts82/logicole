import {Component, ViewChild} from '@angular/core';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-estimate-tab-content',
  templateUrl: './medical-equipment-work-order-estimate-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderEstimateTabContentComponent extends BaseWorkOrderComponent<WorkOrder> {
  @ViewChild('requiredMaterialsDataWrapper', {static: true})
  public requiredMaterialsDataWrapper: LcDataWrapperComponent;
  public requiredMaterialsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'requiredMaterialsDataWrapper',
    title: 'Required Materials',
    dataFields: [
      {
        name: 'nonCatalogPartDescription',
        label: 'Non-Catalog Part Description',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'partCost', label: 'Part Cost', sortable: true, filterable: true, exportable: true},
      {name: 'partQuantity', label: 'Part Quantity', sortable: true, filterable: true, exportable: true},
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
      fileName: 'medical-equipment-required-materials',
      exportAsExcelCsv: true
    }
  };

  constructor(public workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }
}
