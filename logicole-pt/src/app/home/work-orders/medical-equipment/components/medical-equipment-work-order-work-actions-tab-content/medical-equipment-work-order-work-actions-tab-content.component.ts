import {Component, ViewChild} from '@angular/core';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-work-actions-tab-content',
  templateUrl: './medical-equipment-work-order-work-actions-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderWorkActionsTabContentComponent extends BaseWorkOrderComponent<WorkOrder> {
  @ViewChild('workByTechnicianDataWrapper', {static: true})
  public workByTechnicianDataWrapper: LcDataWrapperComponent;
  public workByTechnicianDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workByTechnicianDataWrapper',
    title: 'Work by Technician',
    dataFields: [
      {name: 'technician', label: 'Technician', sortable: true, filterable: true, exportable: true},
      {name: 'category', label: 'Category', sortable: true, filterable: true, exportable: true},
      {name: 'type', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'workActionCode', label: 'Work Action Code', sortable: true, filterable: true, exportable: true},
      {name: 'serviceAction', label: 'Service Action', sortable: true, filterable: true, exportable: true},
      {name: 'serviceItem', label: 'Service Item', sortable: true, filterable: true, exportable: true},
      {name: 'serviceResult', label: 'Service Result', sortable: true, filterable: true, exportable: true},
      {name: 'serviceDate', label: 'Service Date', sortable: true, filterable: true, exportable: true},
      {name: 'hours', label: 'Hours', sortable: true, filterable: true, exportable: true},
      {name: 'laborRate', label: 'Labor Rate', sortable: true, filterable: true, exportable: true},
      {name: 'laborCost', label: 'Labor Cost', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    isCollapsible: true,
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'medical-equipment-work-by-technician',
      exportAsExcelCsv: true
    }
  };

  @ViewChild('workByOtherDataWrapper', {static: true})
  public workByOtherDataWrapper: LcDataWrapperComponent;
  public workByOtherDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workByOtherDataWrapper',
    title: 'Work by Other',
    dataFields: [
      {name: 'serviceProvider', label: 'Service Provider', sortable: true, filterable: true, exportable: true},
      {name: 'contractNumber', label: 'Contract #', sortable: true, filterable: true, exportable: true},
      {name: 'siteId', label: 'Site Id', sortable: true, filterable: true, exportable: true},
      {name: 'phoneNumber', label: 'Phone #', sortable: true, filterable: true, exportable: true},
      {name: 'contractType', label: 'Contract Type', sortable: true, filterable: true, exportable: true},
      {name: 'technician', label: 'Technician', sortable: true, filterable: true, exportable: true},
      {name: 'category', label: 'Category', sortable: true, filterable: true, exportable: true},
      {name: 'workActionCode', label: 'Work Action Code', sortable: true, filterable: true, exportable: true},
      {name: 'oneTimeContract', label: 'One Time Contract', sortable: true, filterable: true, exportable: true},
      {name: 'type', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'serviceAction', label: 'Service Action', sortable: true, filterable: true, exportable: true},
      {name: 'serviceItem', label: 'Service item', sortable: true, filterable: true, exportable: true},
      {
        name: 'supportMaintenanceActivity',
        label: 'Support Maintenance Activity',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {
        name: 'supportReferenceNumber',
        label: 'Support Reference #',
        sortable: true,
        filterable: true,
        exportable: true
      },
    ],
    headerButtons: [],
    showRefresh: true,
    isCollapsible: true,
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'medical-equipment-work-by-vendor',
      exportAsExcelCsv: true
    }
  };

  constructor(public workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }
}
