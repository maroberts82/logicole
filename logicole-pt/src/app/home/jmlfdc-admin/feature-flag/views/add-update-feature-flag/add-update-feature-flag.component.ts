import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {Organization, OrganizationRef, PermissionRef, RoleRef} from '@lc-app-models';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {PermElementRef} from '../../../../../models/perm-element-ref.model';
import {PermEndpointRef} from '../../../../../models/perm-endpoint-ref.model';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-add-update-feature-flag',
  templateUrl: './add-update-feature-flag.component.html'
})
export class AddUpdateFeatureFlagComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private readonly INCLUDED: string = 'INCLUDED';
  private readonly EXCLUDED: string = 'EXCLUDED';

  @ViewChild('featureFlagFormControl', {static: true}) private featureFlagFormControl: NgForm;

  public isEditable: boolean;

  public showFeatureNotDefinedMessage: boolean = true;

  public selectedRoleRefs: RoleRef[] = [];
  public selectedPermissionRefs: PermissionRef[] = [];
  public selectedElementRefs: PermElementRef[] = [];
  public selectedStateRefs: PermElementRef[] = [];
  public selectedEndpointRefs: PermEndpointRef[] = [];
  public showOrgSelector: boolean = false;

  private organizationSelection: string;

  public title: string;

  public preSelectionIds: string[] = [];
  public bsDateRange: Date[] = [];

  constructor(public systemFeatureFlagService: SystemFeatureFlagService,
              public stateNavigationService: StateNavigationService,
              public simpleTreeService: DmlesSimpleTreeService<Organization>,
              private organizationService: OrganizationService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) {

  }

  public ngOnInit() {

    if (this.permissionService.checkElements(ElementConstants.FEATURE_FLAG_EDIT)){
      this.isEditable = true;
    }

    if (this.systemFeatureFlagService.selectedFeatureFlag.startDate && this.systemFeatureFlagService.selectedFeatureFlag.endDate) {
      this.bsDateRange = [
        new Date(this.systemFeatureFlagService.selectedFeatureFlag.startDate),
        new Date(this.systemFeatureFlagService.selectedFeatureFlag.endDate)
      ];
    } else {
      this.bsDateRange = null;
    }

    this.simpleTreeService.itemsSelected
      .pipe(takeUntil(this.destroy$))
      .subscribe((data) => {
        this.addOrganizationsToFeatureFlag(data);
      });
  }

  public goToReturnRoute() {
    this.systemFeatureFlagService.selectedFeatureFlag = null;
    this.systemFeatureFlagService.clearFeatureFlagCache();
    return this.stateNavigationService.navigateToState(RouteConstants.FEATURE_FLAG_VIEW, true);
  }

  public isValid() {
    if (this.featureFlagFormControl) {
      return this.featureFlagFormControl.valid && this.isFeatureDefined();
    } else {
      return false;
    }
  }

  private isFeatureDefined(): boolean {
    return (
      this.selectedRoleRefs.length > 0 || this.selectedPermissionRefs.length > 0 ||
      this.selectedElementRefs.length > 0 || this.selectedStateRefs.length > 0 || this.selectedEndpointRefs.length > 0
    );
  }

  public onSubmit(returnToList?: boolean) {
    if (!this.isFeatureDefined()) {
      this.notificationService.errorMsg('At least one Role, Permission, Element, State or Endpoint must be selected under Feature Definition.');
    }

    if (this.bsDateRange && this.bsDateRange.length > 1) {
      this.systemFeatureFlagService.selectedFeatureFlag.startDate = this.bsDateRange[0];
      this.systemFeatureFlagService.selectedFeatureFlag.endDate = this.bsDateRange[1];
    } else {
      this.systemFeatureFlagService.selectedFeatureFlag.startDate = null;
      this.systemFeatureFlagService.selectedFeatureFlag.endDate = null;
    }

    this.systemFeatureFlagService.selectedFeatureFlag.roleRefList = [];
    if (this.selectedRoleRefs?.length || 0 > 0) {
      this.systemFeatureFlagService.selectedFeatureFlag.roleRefList = this.selectedRoleRefs;
    }

    this.systemFeatureFlagService.selectedFeatureFlag.permissionRefList = [];
    if (this.selectedPermissionRefs?.length || 0 > 0) {
      this.systemFeatureFlagService.selectedFeatureFlag.permissionRefList = this.selectedPermissionRefs;
    }

    this.systemFeatureFlagService.selectedFeatureFlag.elementRefList = [];
    if (this.selectedElementRefs?.length || 0 > 0) {
      this.systemFeatureFlagService.selectedFeatureFlag.elementRefList = this.selectedElementRefs;
    }

    this.systemFeatureFlagService.selectedFeatureFlag.stateRefList = [];
    if (this.selectedStateRefs?.length || 0 > 0) {
      this.systemFeatureFlagService.selectedFeatureFlag.stateRefList = this.selectedStateRefs;
    }

    this.systemFeatureFlagService.selectedFeatureFlag.endpointRefList = [];
    if (this.selectedEndpointRefs?.length || 0 > 0) {
      this.systemFeatureFlagService.selectedFeatureFlag.endpointRefList = this.selectedEndpointRefs;
    }

    if (this.isValid()) {
      if (this.systemFeatureFlagService.selectedFeatureFlag.id === null) {
        this.systemFeatureFlagService.createFeatureFlag(this.systemFeatureFlagService.selectedFeatureFlag)
          .pipe(takeUntil(this.destroy$))
          .subscribe(_ => {
            this.notificationService.successMsg('Feature Flag created successfully');
            if (returnToList) {
              this.goToReturnRoute();
            }
          });
      } else {
        this.systemFeatureFlagService.updateFeatureFlag(this.systemFeatureFlagService.selectedFeatureFlag)
          .pipe(takeUntil(this.destroy$))
          .subscribe(_ => {
            this.notificationService.successMsg('Feature Flag updated successfully');
            if (returnToList) {
              this.goToReturnRoute();
            }
          });
      }
    }
  }

  private showSelectExcludedOrganizations() {
    this.organizationSelection = this.EXCLUDED;
    this.showOrgSelector = true;
  }

  private showSelectIncludedOrganizations() {
    this.organizationSelection = this.INCLUDED;
    this.showOrgSelector = true;
  }

  public hideOrgSelector() {
    this.showOrgSelector = false;
  }

  private addOrganizationsToFeatureFlag(data) {
    this.organizationService.getOrganizationRefsByIdList(data)
      .pipe(takeUntil(this.destroy$))
      .subscribe((orgRefs) => {
        if (this.organizationSelection === this.EXCLUDED) {
          orgRefs.forEach(orgRef => {
            if (this.isOrganizationRefFound(orgRef, true) < 0) {
              this.systemFeatureFlagService.selectedFeatureFlag.excludeOrganizations.push(orgRef);
            }
          });
        } else {
          orgRefs.forEach(orgRef => {
            if (this.isOrganizationRefFound(orgRef, false) < 0) {
              this.systemFeatureFlagService.selectedFeatureFlag.includeOrganizations.push(orgRef);
            }
          });
        }
      });
  }

  public onSelectOrganizations(title) {
    this.title = title;
    if (title === 'Excluded Organizations') {
      this.showSelectExcludedOrganizations();
    } else {
      this.showSelectIncludedOrganizations();
    }
  }

  public removeOrganizationRefFromFeatureFlag(data) {
    if (data) {
      if (this.utilService.isStringFound('Excluded', data.title)) {
        const foundIndex = this.isOrganizationRefFound(data.value, true);
        if (foundIndex > -1) {
          this.systemFeatureFlagService.selectedFeatureFlag.excludeOrganizations.splice(foundIndex, 1);
        }

      } else {
        const foundIndex = this.isOrganizationRefFound(data.value, false);
        if (foundIndex > -1) {
          this.systemFeatureFlagService.selectedFeatureFlag.includeOrganizations.splice(foundIndex, 1);
        }
      }
    }
  }

  private isOrganizationRefFound(organizationRef: OrganizationRef, excluded: boolean) {
    if (excluded) {
      return this.systemFeatureFlagService.selectedFeatureFlag.excludeOrganizations.indexOf(organizationRef);
    } else {
      return this.systemFeatureFlagService.selectedFeatureFlag.includeOrganizations.indexOf(organizationRef);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onIsEditing($event: boolean) {
    this.isEditable = !$event;
  }

  public onSelectionsChanged(refCollection: string, refs: any[]) {
    switch (refCollection) {
      case 'roles':
        this.selectedRoleRefs = refs;
        break;
      case 'permissions':
        this.selectedPermissionRefs = refs;
        break;
      case 'elements':
        this.selectedElementRefs = refs;
        break;
      case 'states':
        this.selectedStateRefs = refs;
        break;
      case 'endpoints':
        this.selectedEndpointRefs = refs;
        break;
    }
    this.showFeatureNotDefinedMessage = !this.isFeatureDefined();
  }
}
