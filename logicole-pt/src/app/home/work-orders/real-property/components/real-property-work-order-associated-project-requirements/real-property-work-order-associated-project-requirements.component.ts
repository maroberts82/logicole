import {Component, OnInit} from '@angular/core';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';
import {Requirement} from '../../../../real-property/requirements/models/requirement.model';
import {ElementConstants, RouteConstants} from '../../../../../constants';
import {PermissionService} from '../../../../../services/permission.service';
import {ProjectRef} from '../../../../real-property/project/models/project-ref.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {takeUntil} from 'rxjs/operators';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';

@Component({
  selector: 'lc-real-property-work-order-associated-project-requirements',
  templateUrl: './real-property-work-order-associated-project-requirements.component.html'
})
export class RealPropertyWorkOrderAssociatedProjectRequirementsComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {
  public projectCollapsed: boolean;
  public requirementCollapsed: boolean;
  public associatedRequirement: Requirement;
  public hasViewSelectedProjectPermission: boolean;
  public hasViewSelectedRequirementPermission: boolean;

  constructor(private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private workOrdersApiService: WorkOrdersApiService) {
    super();
  }

  public ngOnInit() {
    this.updatePermissions();
    this.loadAssociatedRequirement();
  }

  private updatePermissions(): void {
    this.hasViewSelectedProjectPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_VIEW);
    this.hasViewSelectedRequirementPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);
  }

  public onOpenProject(project: ProjectRef): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {id: project.id});
  }

  public onOpenRequirement(requirement: Requirement): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {id: requirement.id});
  }

  private loadAssociatedRequirement(): void {
    this.associatedRequirement = null;
    this.workOrdersApiService.getRequirementFromWorkOrderId(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requirement => this.associatedRequirement = requirement);
  }
}
