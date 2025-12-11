import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ServiceProvider, ServiceRoles} from '@lc-app-models';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {RoleServiceInformationComponent} from '../../components/role-service-information/role-service-information.component';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'new-role-service',
  templateUrl: './new-role-service.component.html',
  styles: []
})
export class NewRoleServiceComponent implements OnInit {

  @ViewChild(RoleServiceInformationComponent, { static: true })
  public roleServiceInformationComponent: RoleServiceInformationComponent;

  public serviceProvider: ServiceProvider;

  constructor(private logger: LoggerService, private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private roleServiceApiService: RoleServiceApiService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.serviceProvider = new ServiceProvider();
    this.serviceProvider.id = null;
  }

  public goToRoleServiceManagement(): void {
    this.navigationService.back();
  }

  public save(): void {
    if (this.roleServiceInformationComponent.newServiceProviderForm.invalid) {
      this.logger.debug('serviceProviderCreate - missing a required field');
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.roleServiceInformationComponent.newServiceProviderForm));
    } else {
      this.serviceProvider.id = null;
      this.serviceProvider.consumer = new ServiceRoles();
      this.createServiceProvider();
    }
  }

  public createServiceProvider(): void {
    this.roleServiceApiService.checkDuplicateServiceProvider(this.serviceProvider.name,
        this.serviceProvider.id).subscribe(isFound => {
      if (!isFound) {
        this.roleServiceApiService.saveServiceProvider(this.serviceProvider).subscribe(service => {
          this.notificationService.successMsg('Service Provider successfully created.');
          this.roleServiceApiService.refreshServicesRequired = true;
          this.goToRoleServiceManagement();
        }, error => {
          this.logger.error(`Error creating service provider:${JSON.stringify(error)}`);
          this.notificationService.errorMsg('An error occurred while creating the service provider.');
        });
      } else {
        this.notificationService.errorMsg('Duplicate service provider name.',
          'Error creating service provider');
      }
    }, error => {
      this.logger.error(`Error checking for duplicate service provider:${JSON.stringify(error)}`);
      this.notificationService.errorMsg('Error checking for duplicate service provider.');
    });
  }

}
