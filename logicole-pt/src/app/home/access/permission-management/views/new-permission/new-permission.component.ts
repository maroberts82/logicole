import {Component, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionElementsComponent} from '../../components/permission-elements/permission-elements.component';
import {PermissionStatesComponent} from '../../components/permission-states/permission-states.component';
import {PermissionEndpointsComponent} from '../../components/permission-endpoints/permission-endpoints.component';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionInformationComponent} from '../../components/permission-information/permission-information.component';
import {UtilService} from '../../../../../services/util.service';
import {PermissionBiReportsComponent} from '../../components/permission-bireports/permission-bi-reports.component';

@Component({
  selector: 'lc-new-permission',
  templateUrl: './new-permission.component.html',
  styleUrls: ['./new-permission.component.scss']
})
export class NewPermissionComponent {

  public permission: PermissionDetailed = new PermissionDetailed();

  @ViewChild(PermissionInformationComponent, { static: true })
  public permissionInformationComponent: PermissionInformationComponent;
  @ViewChild(PermissionElementsComponent, { static: true })
  public permissionElementsComponent: PermissionElementsComponent;
  @ViewChild(PermissionStatesComponent, { static: true })
  public permissionStatesComponent: PermissionStatesComponent;
  @ViewChild(PermissionEndpointsComponent, { static: true })
  public permissionEndpointsComponent: PermissionEndpointsComponent;
  @ViewChild(PermissionBiReportsComponent, { static: true })
  public permissionReportsComponent: PermissionBiReportsComponent;

  constructor(private logger: LoggerService, private navigationService: StateNavigationService, private notificationService: NotificationService,
              private permissionService: PermissionApiService, private utilService: UtilService) {
  }

  public goToPermissionAdmin(): void {
    this.navigationService.back();
  }

  public submit(): void {
    if (this.permissionInformationComponent.editPermissionForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.permissionInformationComponent.editPermissionForm));
    } else {
      this.permission.id = null;
      this.permission.elementRefs = this.permissionElementsComponent.getSelectedElements();
      this.permission.stateRefs = this.permissionStatesComponent.getSelectedStates();
      this.permission.endpointRefs = this.permissionEndpointsComponent.getSelectedEndpoints();
      this.permission.reportRefs = this.permissionReportsComponent.getSelectedReports();

      this.permissionService.createPermission(this.permission).subscribe(permission => {
        this.notificationService.successMsg('Permission created successfully.');
        this.navigationService.navigateToState(RouteConstants.ACCESS_PERMISSIONS);
        window.scrollTo(0, 0);
      });
    }
  }
}
