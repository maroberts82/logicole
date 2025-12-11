import {Component, Input, OnChanges, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {RoleRef, ServiceProvider} from '@lc-app-models';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'role-service-information',
  templateUrl: './role-service-information.component.html',
  styles: []
})
export class RoleServiceInformationComponent implements OnInit, OnChanges {
  @Input() public serviceProvider: ServiceProvider;

  @ViewChild('newServiceProviderForm') public newServiceProviderForm: NgForm;

  public roleRefs: RoleRef[];
  public editServiceProviderInfo: boolean = false;
  public serviceProviderJson: string = '';
  public showJson: boolean = false;
  public newServiceProvider: boolean;
  public enabledSwitchLabel: string = 'Enabled';
  public originalName: string = '';

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private roleServiceApiService: RoleServiceApiService, private utilService: UtilService) { }

  public ngOnInit() {
    this.newServiceProvider = this.serviceProvider.id === null || this.serviceProvider.id === '';
    this.originalName = this.serviceProvider.name;
  }

  public ngOnChanges() {
    this.serviceProviderJson = JSON.stringify(this.serviceProvider, null, 4);
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public editServiceProviderInformation(): void {
    this.editServiceProviderInfo = true;
  }

  public submitServiceProviderInformation(): void {
    if (this.newServiceProviderForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newServiceProviderForm));
    } else {
      this.roleServiceApiService.checkDuplicateServiceProvider(this.serviceProvider.name,
          this.serviceProvider.id).subscribe(isFound => {
        if (!isFound) {
          this.roleServiceApiService.saveServiceProvider(this.serviceProvider).subscribe(service => {
            this.serviceProvider = service;
            this.originalName = this.serviceProvider.name;
            this.editServiceProviderInfo = false;
            this.roleServiceApiService.refreshServicesRequired = true;
            this.notificationService.successMsg('Service Provider Information successfully updated.');
          }, error => {
            this.logger.error(`Error updating service provider information:${JSON.stringify(error)}`);
            this.notificationService.errorMsg('An error occurred while updating the service provider information.');
          });
        } else {
          this.serviceProvider.name = this.originalName;
          this.notificationService.errorMsg('Duplicate service provider name.',
            'Error creating service provider');
        }
      }, error => {
        this.serviceProvider.name = this.originalName;
        this.logger.error(`Error checking for duplicate service provider:${JSON.stringify(error)}`);
        this.notificationService.errorMsg('Error checking for duplicate service provider.');
      });
    }
  }

  public cancelEditServiceProviderInfo(): void {
    this.editServiceProviderInfo = false;
  }

}
