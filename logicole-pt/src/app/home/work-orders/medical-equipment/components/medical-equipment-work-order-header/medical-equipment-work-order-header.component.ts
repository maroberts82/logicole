import {Component} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '../../../../../services/core';
import {RouteConstants} from '../../../../../constants';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-header',
  templateUrl: './medical-equipment-work-order-header.component.html'
})
export class MedicalEquipmentWorkOrderHeaderComponent extends BaseWorkOrderComponent<WorkOrder> {
  public isAllowedAccessToProductDetails: boolean;
  public isAllowedAccessToNomenclatureDetails: boolean;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
    super();
    this.isAllowedAccessToNomenclatureDetails = this.permissionService.checkStates(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS.name);
    this.isAllowedAccessToProductDetails = this.permissionService.checkStates(RouteConstants.ITEM_DETAILS.name);
  }

  public onNavigateToNomenclature() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS,
      {id: this.workOrder.assetRef.nomenclatureRef.id});
  }

  public onNavigateToProduct() {
    this.notificationService.warningMsg('Not Implemented');
    // TODO - this.navigationService.navigateToStateWithDataParameters(RouteConstants.ITEM_DETAILS,
    //   {id: this.workOrder.assetRef.nomenclatureRef.id});
  }

  public onNavigateToCustomer() {
    this.notificationService.warningMsg('Not Implemented');
    // TODO - this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.BUSINESS_CONTACT_DETAILS,
    //   {id: this.workOrder.customerRef.id});
  }

}
