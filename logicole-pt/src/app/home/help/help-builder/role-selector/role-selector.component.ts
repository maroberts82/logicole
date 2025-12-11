import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Role} from '@lc-app-models';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {HelpAsset} from '../../models/help-asset.model';
import {HelpCenterInitService} from '../../help-center/help-center-init.service';

@Component({
  selector: 'lc-role-selector',
  templateUrl: './role-selector.component.html',
  styleUrls: ['./role-selector.component.scss']
})
export class RoleSelectorComponent implements OnInit, OnDestroy {

  @Input()
  public editable: boolean = true;

  @Output()
  public selectionChange: EventEmitter<Array<Role>> = new EventEmitter<Array<Role>>();

  @ViewChild('roleListWrapper', {static: true})
  public roleListWrapperComponent: LcDataWrapperComponent;

  @ViewChild('selectedRoleListWrapper', {static: true})
  public selectedListWrapperComponent: LcDataWrapperComponent;

  private allRolesList: Array<Role> = [];
  public _roleList: Array<Role> = [];
  public _selectedRoles: Array<Role> = [];
  public selectedAvailableRole: Role;
  public selectedIncludedRole: Role;
  public trackContent: any;
  public _helpAsset: HelpAsset;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public roleListWrapperSettings: LcDataWrapperSettings = {
    id: 'all-roles',
    title: 'Roles',
    filterSettings: {
      fields: [
        'name',
        'functionalArea'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'functionalArea', label: 'Functional Area'}
      ],
      sortDirection: '-',
      defaultSortField: 'functionalArea'
    },
    showExport: false,
    showRefresh: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  public selectedListWrapperSettings: LcDataWrapperSettings = {
    id: 'selected-roles',
    title: 'Applies to',
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'functionalArea', label: 'Functional Area'}
      ],
      sortDirection: '-',
      defaultSortField: 'functionalArea'
    },
    showExport: false,
    showRefresh: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };


  constructor(public helpCenterInitService: HelpCenterInitService) { }

  public ngOnInit() {
    this.helpCenterInitService.getAllRoles().pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.allRolesList = (data) ? data : [];
      this.roleList = this.allRolesList;
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpAsset(helpAsset: HelpAsset) {
    this._helpAsset = helpAsset;
    this.refreshSelectedList();
  }

  @Input()
  set roleList(list: Array<Role>) {
    this._roleList = list;
    this.refreshSelectedList();
    if (this.roleListWrapperComponent) {
      this.roleListWrapperComponent.populateDataList(this._roleList);
    }
  }

  private refreshSelectedList() {
    this._selectedRoles = [];
    if (this.allRolesList) {
      for (let i = 0; i < this.allRolesList.length; i++) {
        if (this.isHelpContentRestrictedToRoleId(this.allRolesList[i].id)) {
          this._selectedRoles.push(this.allRolesList[i]);
        }
      }
    }
    if (this.selectedListWrapperComponent) {
      this.selectedListWrapperComponent.populateDataList(this._selectedRoles);
    }
  }

  private isHelpContentRestrictedToRoleId(id: string) {
    if (this._helpAsset && this._helpAsset.appliesToRoleIds) {
      for (let i = 0; i < this._helpAsset.appliesToRoleIds.length; i++) {
        if (this._helpAsset.appliesToRoleIds[i] === id) {
          return true;
        }
      }
    }
    return false;
  }


  public onAddToIncludedClicked() {
    this._selectedRoles.push(this.selectedAvailableRole);
    this.selectedAvailableRole = null;
    this.selectionChange.emit(this._selectedRoles);
  }

  public onRemoveFromIncludedClicked() {
    if (this.selectedIncludedRole) {
      for (let i = 0; i < this._selectedRoles.length; i++) {
        if (this._selectedRoles[i].id === this.selectedIncludedRole.id) {
          this._selectedRoles.splice(i, 1);
          this.selectedIncludedRole = null;
          this.selectionChange.emit(this._selectedRoles);
          return;
        }
      }
    }
  }

  public isAvailable(role: Role): boolean {
    for (let i = 0; i < this._selectedRoles.length; i++) {
      if (this._selectedRoles[i].id === role.id) {
        return false;
      }
    }
    return true;
  }

  public onSelectedRoleClicked(role: Role) {
    if (this.selectedIncludedRole && role && (role.id === this.selectedIncludedRole.id)) {
      // Clicking on the selected role un-selects it.
      this.selectedIncludedRole = null;
    } else {
      this.selectedIncludedRole = role;
    }
  }

  public onAvailableRoleClicked(role: Role) {
    const availForSelection = this.isAvailable(role);

    if (!role) {
      this.selectedAvailableRole = null;
    } else if (this.selectedAvailableRole && availForSelection && (role.id === this.selectedAvailableRole.id)) {
      // Clicking on the selected role un-selects it.
      this.selectedAvailableRole = null;
    } else if (availForSelection) {
      this.selectedAvailableRole = role;
    }
  }

  public onRoleListDisplayUpdated(data: any) {
    this._roleList = (data) ? data : [];
  }

  public onSelectedListDisplayUpdated(data: any) {
    this._selectedRoles = (data) ? data : [];
  }

}
