import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Permission, PermissionRef, Role} from '@lc-app-models';
import {RoleAssignedPermissionsComponent} from '../../components/role-assigned-permissions/role-assigned-permissions.component';
import {RoleApiService} from '../../services/role-api.service';
import {RoleInformationComponent} from '../../components/role-information/role-information.component';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-new-role',
  templateUrl: './new-role.component.html'
})
export class NewRoleComponent implements OnInit {

  public role: Role;

  @ViewChild(RoleInformationComponent, { static: true })
  public roleInformationComponent: RoleInformationComponent;
  @ViewChild(RoleAssignedPermissionsComponent, { static: true })
  public roleAssignedPermissionsComponent: RoleAssignedPermissionsComponent;

  constructor(private logger: LoggerService, private navigationService: StateNavigationService,
              private notificationService: NotificationService, private roleApiService: RoleApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.role = new Role();
    this.role.id = null;
  }

  public goToRoleManagement(): void {
    this.navigationService.back();
  }

  public save(): void {
    const selected: any[] = this.roleAssignedPermissionsComponent.getSelectedPermissions();
    if (this.roleInformationComponent.editRoleForm.invalid || !selected.length) {
      this.logger.debug('roleCreate - missing a required field');
      if (!selected.length) {
        this.notificationService.errorMsg('Please complete the required fields.');
      } else {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.roleInformationComponent.editRoleForm));
      }
    } else {
      const assignedPermissions: PermissionRef[] = [];
      selected.forEach(perm => {
        const permission: Permission = this.roleAssignedPermissionsComponent.retrievePermissionFromAllPermissions(perm.id);
        const assignedPermission: PermissionRef = Permission.getRef(permission.id, permission.name);
        assignedPermissions.push(assignedPermission);
      });

      this.role.assignedPermissions = assignedPermissions;
      this.role.id = null;

      this.createRole(this.role);
    }
  }

  private createRole(roleCreate): void {
    this.roleApiService.checkDuplicateRole(roleCreate.name).subscribe((roleExist) => {
      if (!roleExist) {
        this.roleApiService.createRole(roleCreate).subscribe(response => {
            this.notificationService.successMsg('Role created successfully.');
            this.roleApiService.refreshRolesRequired = true;
            this.goToRoleManagement();
          },
          error => {
            this.logger.error(`Error creating role:${JSON.stringify(error)}`);
            this.notificationService.errorMsg('Error creating role.');
          });
      } else {
        this.notificationService.errorMsg('Duplicate role name!');
      }
    }, error => {
      this.logger.error(`Error Checking for Duplicate Role:${JSON.stringify(error)}`);
      this.notificationService.errorMsg('Error checking for duplicate role.');
    });
  }

}

