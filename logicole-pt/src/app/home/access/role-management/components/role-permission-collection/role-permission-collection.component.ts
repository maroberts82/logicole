import {Component, Input, OnInit} from '@angular/core';
import {PermissionCollection} from '../../models/permission-collection';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';

@Component({
  selector: 'role-permission-collection',
  templateUrl: './role-permission-collection.component.html',
  styleUrls: ['./role-permission-collection.component.scss']
})
export class RolePermissionCollectionComponent implements OnInit {

  @Input() public collection: PermissionCollection;
  @Input() public viewOnly: boolean;

  public collapsed: boolean;
  public permissionFilter: string = '';
  public isShowOnlySelectedPermissions: boolean;
  public noPermissions: boolean;

  public showCollection: boolean = false;

  constructor(private arraySortPipePipe: ArraySortPipePipe) {
  }

  public ngOnInit(): void {
    this.collection.allPermOpts = this.arraySortPipePipe.transform(this.collection.allPermOpts, 'name');
    this.showCollection = this.collection.allPermOpts.length > 0;
  }

  public showSelectedPermissions(): void {
    this.isShowOnlySelectedPermissions = true;
  }

  public showAllPermissions(): void {
    this.isShowOnlySelectedPermissions = false;
  }

  public getPermissions(): any[] {
    let permissions = this.collection.allPermOpts.filter(perm => perm.name.toLowerCase().includes(this.permissionFilter.toLowerCase()));
    if (this.isShowOnlySelectedPermissions) {
      permissions = permissions.filter(perm => perm.isChecked);
    }

    this.noPermissions = permissions.length === 0;

    return permissions;
  }

  public trackByPermissionName(index: number, perm: any): string {
    return perm.name;
  }

}
