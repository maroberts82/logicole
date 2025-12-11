import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {ContentConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ServiceProvider} from '@lc-app-models';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {RoleServiceManagementService} from '../../services/role-service-management.service';

@Component({
  selector: 'role-service-management',
  templateUrl: './role-service-management.component.html',
  styles: []
})
export class RoleServiceManagementComponent implements OnInit, AfterContentChecked {

  @ViewChild('serviceWrapper', { static: true })
  public serviceWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'serviceWrapper',
    title: 'Services',
    filterSettings: {
      fields: [
        'name',
        'isEnabled',
        'numberRolesFormatted'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'numberRolesFormatted', label: 'Number of Roles'},
        {name: 'isEnabled', label: 'Enabled'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  public rowData: ServiceProvider[] = [];

  constructor(private logger: LoggerService, private navigationService: StateNavigationService,
              private roleServiceApiService: RoleServiceApiService,
              private roleServiceManagementService: RoleServiceManagementService) { }

  public ngOnInit(): void {
    this.loadServices();
  }

  public ngAfterContentChecked(): void {
    if (this.roleServiceApiService.refreshServicesRequired) {
      this.loadServices();
      this.roleServiceApiService.refreshServicesRequired = false;
    }
  }

  private loadServices(): void {
    this.roleServiceApiService.getAllServiceProviders().subscribe(services => {
      this.rowData = services;
      this.serviceWrapperComponent.populateDataList(this.rowData);
    });
  }

  public goToNewService(): void {
    this.navigationService.navigateToState(RouteConstants.ACCESS_NEW_ROLE_SERVICE);
  }

  public goToRowDetails(service): void {
    this.roleServiceManagementService.selectedService = service;
    this.navigationService.navigateToState(RouteConstants.ACCESS_ROLE_SERVICE_DETAILS);
  }

  public servicesDataDisplayUpdated(data: any): void {
    this.rowData = data.length ? data : [];
  }

  public trackServices(index: number, service: ServiceProvider) {
    return service.id;
  }

}
