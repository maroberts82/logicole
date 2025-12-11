import {Component, Input, OnInit, QueryList, ViewChildren} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {RolePermissionCollectionComponent} from '../role-permission-collection/role-permission-collection.component';
import {Permission, PermissionRef, Role} from '@lc-app-models';
import {RoleApiService} from '../../services/role-api.service';
import {PermissionCollection} from '../../models/permission-collection';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-role-assigned-permissions',
  templateUrl: './role-assigned-permissions.component.html'
})
export class RoleAssignedPermissionsComponent implements OnInit {

  @Input() public role: Role;

  private allPermissions: Array<Permission> = [];
  public permissionCollections: PermissionCollection[] = [];
  public collapsed: boolean;

  @ViewChildren(RolePermissionCollectionComponent)
  public rolePermissionCollectionComponent: QueryList<RolePermissionCollectionComponent>;

  public canAssignRolePermissions: boolean = false;

  public newRole: boolean;
  public editRole: boolean;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private roleApiService: RoleApiService) {
  }

  public ngOnInit(): void {
    this.newRole = this.role.id === null;
    this.role.isActive = this.newRole ? true : this.role.isActive;
    this.canAssignRolePermissions = this.permissionService.checkElements(ElementConstants.ROLE_MANAGEMENT_EDIT_ROLE);
    this.buildPermissionCollections();
  }

  private buildPermissionCollections() {
    this.roleApiService.getAllPermissions().subscribe(roleFunctionalAreas => {
        roleFunctionalAreas.forEach(roleFunctionalArea => {
          roleFunctionalArea.permissions.forEach(perm => {
            this.allPermissions.push(perm);
          });

          if (this.newRole) {
            this.buildNewPermissionCollection(roleFunctionalArea);
          } else if (this.editRole) {
            this.buildEditPermissionCollection(roleFunctionalArea);
          } else {
            this.buildViewPermissionCollection(roleFunctionalArea);
          }
        });
      }, () => this.notificationService.errorMsg('Error retrieving All Permissions')
    );
  }

  private buildNewPermissionCollection(roleFunctionalArea: any) {
    const perms = roleFunctionalArea.permissions.map(perm => {
      return {
        'id': perm.id,
        'name': perm.name,
        'description': perm.description,
        'functionalArea': perm.functionalArea,
        'active': perm.active,
        'isChecked': false
      };
    });
    this.permissionCollections.push(new PermissionCollection(roleFunctionalArea.functionalArea, perms));
  }

  private buildEditPermissionCollection(roleFunctionalArea: any) {
    const perms = roleFunctionalArea.permissions.map(perm => {
      return {
        'id': perm.id,
        'name': perm.name,
        'description': perm.description,
        'functionalArea': perm.functionalArea,
        'active': perm.active,
        'isChecked': this.retrieveFieldValueFromAssignedPermissions(perm.name)
      };
    });
    this.permissionCollections.push(new PermissionCollection(roleFunctionalArea.functionalArea, perms));
  }

  private buildViewPermissionCollection(roleFunctionalArea: any) {
    const perms = this.role.assignedPermissions
      .filter(assignedPerm => !!roleFunctionalArea.permissions.find(perm => perm.id === assignedPerm.id))
      .map(perm => {
        return new Permission({
          'id': perm.id,
          'name': perm.name,
          'description': perm.description,
          'functionalArea': perm.functionalArea,
          'active': perm.active,
          'isChecked': true,
          'updatedDate': perm.updateDate,
          'updatedBy': perm.updatedBy
        });
      });
    this.permissionCollections.push(new PermissionCollection(roleFunctionalArea.functionalArea, perms));
  }

  public retrievePermissionFromAllPermissions(permId: string): any {
    let returnValue = {};
    this.allPermissions.forEach((perm) => {
      if (permId === perm.id) {
        returnValue = perm;
      }
    });
    return returnValue;
  }

  public getSelectedPermissions(): Permission[] {
    const selectedPermOpts = [];
    this.permissionCollections.forEach(permCollection => {
      permCollection.allPermOpts.forEach((permOpt) => {
        if (permOpt.isChecked === true) {
          selectedPermOpts.push(permOpt);
        }
      });
    });
    return selectedPermOpts;
  }

  public toggleCollapse(): void {
    this.collapsed = !this.collapsed;
    this.rolePermissionCollectionComponent.forEach(rpcComponent => rpcComponent.collapsed = this.collapsed);
  }

  public editRolePermissions(): void {
    this.collapsed = false;
    this.editRole = true;
    this.permissionCollections = [];
    this.buildPermissionCollections();
  }

  private retrieveFieldValueFromAssignedPermissions(permName: string): boolean {
    let returnValue = false;
    this.role.assignedPermissions.forEach((perm) => {
      if (permName === perm.name) {
        returnValue = true;
      }
    });
    return returnValue;
  }

  public cancelEdit(): void {
    this.collapsed = false;
    this.editRole = false;
    this.permissionCollections = [];
    this.buildPermissionCollections();
  }

  public savePermissions(): void {
    const selectedPermissions: Permission[] = this.getSelectedPermissions();
    if (selectedPermissions.length === 0) {
      this.notificationService.errorMsg('At least one permission selection is required.');
    } else {
      this.role.assignedPermissions = [];
      selectedPermissions.forEach((perm) => {
        const assignedPermission: PermissionRef = Permission.getRef(perm.id, perm.name);
        this.role.assignedPermissions.push(assignedPermission);
      });

      this.roleApiService.saveRolePermissions(this.role).subscribe(() => {
        this.collapsed = false;
        this.roleApiService.refreshRolesRequired = true;
        this.editRole = false;
        this.permissionCollections = [];
        this.buildPermissionCollections();
        this.notificationService.successMsg('Role saved successfully.');
      });
    }
  }

}
