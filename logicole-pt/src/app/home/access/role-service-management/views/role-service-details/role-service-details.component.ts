import {Component, OnInit} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {ServiceProvider} from '@lc-app-models';
import {RoleServiceManagementService} from '../../services/role-service-management.service';

@Component({
  selector: 'role-service-details',
  templateUrl: './role-service-details.component.html',
  styles: []
})
export class RoleServiceDetailsComponent implements OnInit {

  public serviceProvider: ServiceProvider;

  constructor(private logger: LoggerService, private navigationService: StateNavigationService,
              private roleServiceManagementService: RoleServiceManagementService) { }

  public ngOnInit() {
    this.serviceProvider = this.roleServiceManagementService.selectedService;
    if (this.serviceProvider === null) {
      this.goToRoleServiceManagement();
    }
  }

  public goToRoleServiceManagement(): void {
    this.navigationService.navigateToState(RouteConstants.ACCESS_ROLE_SERVICE_MANAGEMENT);
  }

}
