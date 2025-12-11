import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {ServiceProvider} from '@lc-app-models';
import {RoleServiceApiService} from '../../services/role-service-api.service';

@Component({
  selector: 'role-service-roles',
  templateUrl: './role-service-roles.component.html',
  styles: []
})
export class RoleServiceRolesComponent implements OnInit {

  @Input() public serviceProvider: ServiceProvider;
  @Output() public rolesChange: EventEmitter<ServiceProvider> = new EventEmitter<ServiceProvider>();

  public newServiceProvider: boolean;
  public isShowAllSelectedRoles: boolean = false;
  private allWrappedRoles: any[] = [];
  public roleFilter: string = '';
  public editRoles: boolean = false;
  public noRoles: boolean;
  public isRoleRefsFound: boolean = false;

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private roleServiceApiService: RoleServiceApiService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.newServiceProvider = this.serviceProvider.id === null || this.serviceProvider.id === '';
    this.loadData();
  }

  private loadData() {
    this.roleServiceApiService.getRoles().subscribe(roles => {

      if (!this.utilService.isArrayNullOrEmpty(this.serviceProvider.consumer.roleRefs)){
        this.isRoleRefsFound = true;
      }

      this.allWrappedRoles = this.utilService.sortByName(roles, 'name').map(role => {
        return {
          selected: false,
          value: role
        };
      });
      this.showAllRoles();
    });
  }

  public showSelectedRoles(): void {
    this.isShowAllSelectedRoles = false;
  }

  public showAllRoles(): void {
    this.isShowAllSelectedRoles = true;
  }

  public getRoles(): any[] {
    let roles;
    if (this.isShowAllSelectedRoles) {
      roles = this.allWrappedRoles;
    } else {
      roles = this.allWrappedRoles.filter(roleWrapper => roleWrapper.selected);
    }

    if (this.roleFilter) {
      return this.getFilteredRoles(roles);
    } else {
      this.noRoles = roles.length === 0;
      return roles;
    }
  }

  private getFilteredRoles(roles): any[] {
    const filteredRoles = roles.filter(roleWrapper => roleWrapper.value.name.toUpperCase().includes(this.roleFilter.toUpperCase()));
    this.noRoles = filteredRoles.length === 0;
    return filteredRoles;
  }

  public trackByRoleId(index: number, roleWrapper: any): any {
    return roleWrapper.value.id;
  }

  public getSelectedRoles(): any[] {
    return this.allWrappedRoles.filter(wrappedRole => wrappedRole.selected)
      .map(wrappedRole => wrappedRole.value);
  }

  public editServiceRoles(): void {
    this.editRoles = true;
    if (this.isRoleRefsFound) {
      this.serviceProvider.consumer.roleRefs.forEach(role => {
        this.allWrappedRoles.find(wrappedRole => wrappedRole.value.id === role.id).selected = true;
      });
    }
  }

  public submitRoles(): void {
    this.editRoles = false;
    const serviceUpdate: ServiceProvider = this.utilService.deepCopy(this.serviceProvider);
    serviceUpdate.consumer.roleRefs = this.allWrappedRoles.filter(role => role.selected).map(editRole => editRole.value);
    this.roleServiceApiService.saveServiceProviderRoles(serviceUpdate).subscribe(service => {
      this.serviceProvider = service;
      this.rolesChange.emit(this.serviceProvider);
      this.editRoles = false;
      this.roleServiceApiService.refreshServicesRequired = true;
      this.notificationService.successMsg('Roles saved successfully.');
      this.loadData();
    }, error => {
      this.logger.error(`Error updating service roles:${JSON.stringify(error)}`);
      this.notificationService.errorMsg('An error occurred while updating the service roles.');
    });
  }

  public cancelEditRoles(): void {
    this.editRoles = false;
  }

}
