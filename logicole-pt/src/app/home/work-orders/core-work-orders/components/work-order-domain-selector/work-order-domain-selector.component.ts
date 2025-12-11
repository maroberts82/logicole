import {Component, Input, OnInit} from '@angular/core';
import {WorkOrderDomain} from '../../../models/work-order-domain.enum';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-work-order-domain-selector',
  templateUrl: './work-order-domain-selector.component.html'
})
export class WorkOrderDomainSelectorComponent implements OnInit {

  public domainOptions = [
    {
      id: 'realProperty',
      label: WorkOrderDomain.REAL_PROPERTY,
      value: WorkOrderDomain.REAL_PROPERTY,
      isAllowed: false,
      element: ElementConstants.WORK_ORDERS,
      route: RouteConstants.WORK_ORDER_SEARCH
    }, {
      id: 'medicalEquipment',
      label: WorkOrderDomain.MEDICAL_EQUIPMENT,
      value: WorkOrderDomain.MEDICAL_EQUIPMENT,
      isAllowed: false,
      element: ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_VIEW,
      route: RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_SEARCH
    }, {
      id: 'all',
      label: 'All',
      value: WorkOrderDomain.CORE,
      isAllowed: true,
      route: RouteConstants.WORK_ORDER_CORE_SEARCH
    }
  ];

  @Input()
  public activeFilter: string = WorkOrderDomain.CORE;
  public isSelectorNeeded: boolean = false;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    let allowedCount = 0;
    for (const domainOption of this.domainOptions) {
      if (domainOption.element) {
        domainOption.isAllowed = this.permissionService.checkElements(domainOption.element);
      } else {
        domainOption.isAllowed = true;
      }

      allowedCount += domainOption.isAllowed ? 1 : 0;
    }

    this.isSelectorNeeded = allowedCount > 2;
  }

  public onFilterClick(domain: any): void {
    if (domain === this.activeFilter) {
      return;
    }
    this.navigationService.navigateToState(domain.route);
  }
}
