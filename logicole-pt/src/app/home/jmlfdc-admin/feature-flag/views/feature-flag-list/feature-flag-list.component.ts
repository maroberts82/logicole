import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {FeatureFlag} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-feature-flag-list',
  templateUrl: './feature-flag-list.component.html'
})
export class FeatureFlagListComponent implements OnInit {

  @ViewChild('featureFlagDataWrapper', { static: true })
  private dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'featureFlagDataWrapperId',
    title: 'Feature Flags',
    titleIcon: 'fas fa-flag-checkered',
    filterSettings: {
      placeholder: 'Filter Feature Flags',
      fields: [
        'name',
        'subSystem',
        'description',
        'obsolescenceDescription',
        'release',
        'isEnabled',
        'startDate',
        'endDate'
      ]
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'description', label: 'Description'},
        {name: 'startDate', label: 'Start Date'},
        {name: 'endDate', label: 'End Date'},
        {name: 'isEnabled', label: 'Feature Status'}
      ],
      defaultSortField: 'name',
      sortDirection: ''
    },
    paginationSettings: {
      itemsPerPage: 50
    },
    showRefresh: true
  };

  public searchText: string;
  public canCreate: boolean;

  constructor(public systemFeatureFlagService: SystemFeatureFlagService,
              private permissionService: PermissionService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.FEATURE_FLAG_CREATE)){
      this.canCreate = true;
    }
    this.loadFeatureFlags();
  }

  public loadFeatureFlags() {
    this.systemFeatureFlagService.getFeatureFlags().toPromise().then((result) => {
      this.systemFeatureFlagService.featureFlagList = result;
      this.dataWrapper.populateDataList(this.systemFeatureFlagService.featureFlagList);
    });
  }

  public dataDisplayUpdated(data) {
    this.systemFeatureFlagService.featureFlagList = data;

  }

  public deleteFeatureFlag(featureFlag: FeatureFlag) {
    this.systemFeatureFlagService.deleteFeatureFlag(featureFlag).subscribe((_) => {
        this.loadFeatureFlags();
    });
  }

  public goToCreateFeatureFlag() {
    this.systemFeatureFlagService.selectedFeatureFlag = new FeatureFlag();
    this.stateNavigationService.navigateTo(RouteConstants.FEATURE_FLAG_CREATE);
  }

  public goToEditFeatureFlag(featureFlag: FeatureFlag) {
    this.systemFeatureFlagService.selectedFeatureFlag = featureFlag;
    this.stateNavigationService.navigateTo(RouteConstants.FEATURE_FLAG_EDIT);
  }

  public goBack() {
    this.stateNavigationService.navigateToState(this.systemFeatureFlagService.returnRoute, true);
  }


}

