import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Organization} from '@lc-app-models';
import {Subject} from 'rxjs';
import {HelpCenterService} from '../../help-center/help-center.service';
import {takeUntil} from 'rxjs/operators';
import {HelpAsset} from '../../models/help-asset.model';
import {HelpCenterInitService} from '../../help-center/help-center-init.service';

@Component({
  selector: 'lc-org-selector',
  templateUrl: './org-selector.component.html',
  styleUrls: ['./org-selector.component.scss']
})
export class OrgSelectorComponent implements OnInit, OnDestroy {

  @Input()
  public editable: boolean;

  @Output()
  public selectionChange: EventEmitter<Array<Organization>> = new EventEmitter<Array<Organization>>();

  @ViewChild('orgListWrapper', {static: true})
  public orgListWrapperComponent: LcDataWrapperComponent;

  @ViewChild('selectedOrgListWrapper', {static: true})
  public selectedListWrapperComponent: LcDataWrapperComponent;

  private allOrgsList: Array<Organization> = [];
  public _orgList: Array<Organization> = [];
  public _selectedOrgs: Array<Organization> = [];
  public selectedAvailableOrg: Organization;
  public selectedIncludedOrg: Organization;
  public trackContent: any;
  public _helpAsset: HelpAsset;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public orgListWrapperSettings: LcDataWrapperSettings = {
    id: 'all-orgs',
    title: 'Organizations',
    filterSettings: {
      fields: ['name'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'}
      ],
      sortDirection: '-',
      defaultSortField: 'name'
    },
    showExport: false,
    showRefresh: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  public selectedListWrapperSettings: LcDataWrapperSettings = {
    id: 'selected-orgs',
    title: 'Applies to',
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'}
      ],
      sortDirection: '-',
      defaultSortField: 'name'
    },
    showExport: false,
    showRefresh: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };


  constructor(public helpCenterInitService: HelpCenterInitService) { }

  public ngOnInit() {
    this.helpCenterInitService.getEligibleOrganizations().pipe(takeUntil(this.destroy$)).subscribe((data) => {
      const list = [];
      if (data) {
        for (let i = 0; i < data.length; i++) {
          list.push(data[i].data);
        }
      }
      this.allOrgsList = list;
      this.orgList = list;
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
  set orgList(list: Array<Organization>) {
    this._orgList = (list) ? list : [];
    this.refreshSelectedList();
    if (this.orgListWrapperComponent) {
      this.orgListWrapperComponent.populateDataList(this._orgList);
    }
  }

  private refreshSelectedList() {
    this._selectedOrgs = [];
    if (this.allOrgsList) {
      for (let i = 0; i < this.allOrgsList.length; i++) {
        if (this.isHelpContentRestrictedToOrgId(this.allOrgsList[i].id)) {
          this._selectedOrgs.push(this.allOrgsList[i]);
        }
      }
    }
    if (this.selectedListWrapperComponent) {
      this.selectedListWrapperComponent.populateDataList(this._selectedOrgs);
    }
  }

  private isHelpContentRestrictedToOrgId(id: string) {
    if (this._helpAsset && this._helpAsset.appliesToOrgIds) {
      for (let i = 0; i < this._helpAsset.appliesToOrgIds.length; i++) {
        if (this._helpAsset.appliesToOrgIds[i] === id) {
          return true;
        }
      }
    }
    return false;
  }

  public onAddToIncludedClicked() {
    this._selectedOrgs.push(this.selectedAvailableOrg);
    this.selectedAvailableOrg = null;
    this.selectionChange.emit(this._selectedOrgs);
  }

  public onRemoveFromIncludedClicked() {
    if (this.selectedIncludedOrg) {
      for (let i = 0; i < this._selectedOrgs.length; i++) {
        if (this._selectedOrgs[i].id === this.selectedIncludedOrg.id) {
          this._selectedOrgs.splice(i, 1);
          this.selectedIncludedOrg = null;
          this.selectionChange.emit(this._selectedOrgs);
          return;
        }
      }
    }
  }

  public isAvailable(org: Organization): boolean {
    for (let i = 0; i < this._selectedOrgs.length; i++) {
      if (this._selectedOrgs[i].id === org.id) {
        return false;
      }
    }
    return true;
  }

  public onSelectedOrgClicked(org: Organization) {
    if (this.selectedIncludedOrg && org && (org.id === this.selectedIncludedOrg.id)) {
      // Clicking on the selected org un-selects it.
      this.selectedIncludedOrg = null;
    } else {
      this.selectedIncludedOrg = org;
    }
  }

  public onAvailableOrgClicked(org: Organization) {
    const availForSelection = this.isAvailable(org);

    if (!org) {
      this.selectedAvailableOrg = null;
    } else if (this.selectedAvailableOrg && availForSelection && (org.id === this.selectedAvailableOrg.id)) {
      // Clicking on the selected org un-selects it.
      this.selectedAvailableOrg = null;
    } else if (availForSelection) {
      this.selectedAvailableOrg = org;
    }
  }

  public onOrgListDisplayUpdated(data: any) {
    this._orgList = (data) ? data : [];
  }

  public onSelectedListDisplayUpdated(data: any) {
    this._selectedOrgs = (data) ? data : [];
  }

}
