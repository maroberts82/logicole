import {Component, EventEmitter, Input, Output} from '@angular/core';
import {RoleCollection} from '../../../../../models/role-collection';

@Component({
  selector: 'lc-role-collection',
  templateUrl: './role-collection.component.html'
})
export class RoleCollectionComponent {

  @Input() public collection: RoleCollection;
  @Input() public viewOnly: boolean;
  @Input() public isAssignableRoles: boolean;

  @Output() public roleWithAssignableRolesIsSelected: EventEmitter<boolean> = new EventEmitter();

  public roleFilter: string = '';
  public isShowOnlySelectedRoles: boolean;
  public noRoles: boolean;
  public allRolesSelected: boolean = false;

  constructor() {
  }

  public showSelectedRoles(): void {
    this.isShowOnlySelectedRoles = true;
  }

  public showAllRoles(): void {
    this.isShowOnlySelectedRoles = false;
  }

  public getRoles(collectionRoles: any[]): any[] {
    let roles = collectionRoles.filter(role => role.name.toLowerCase().includes(this.roleFilter.toLowerCase()));
    if (this.isShowOnlySelectedRoles) {
      roles = roles.filter(role => role.allowed);
    }
    this.noRoles = roles.length === 0;
    return roles;
  }

  public trackByRoleName(index: number, role: any): string {
    return role.name;
  }

  public selectDeselectAllCollectionRoles(): void {
    const collectionRoles = this.getRoles(this.collection.allOpts);
    if (this.allRolesSelected) {
      for (const role of collectionRoles) {
        role.allowed = true;
        role.allowedText = 'checkbox is checked';
      }
    } else {
      for (const role of collectionRoles) {
        role.allowed = false;
        role.allowedText = 'checkbox is not checked';
      }
    }
  }

  public determineIfRoleWithAssignableRolesAssigned(): void {
    this.roleWithAssignableRolesIsSelected.emit(true);
  }
}
