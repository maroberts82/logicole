import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {FeatureFlag, PermEndpoint} from '@lc-app-models';
import {PermEndpointRef} from '../../../../../models/perm-endpoint-ref.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {PermissionApiService} from '../../../../access/permission-management/services/permission-api.service';
import {finalize, takeUntil} from 'rxjs/operators';

type FeatureEndpoint = PermEndpoint & {isChecked: boolean};

@Component({
  selector: 'lc-feature-flag-endpoints',
  templateUrl: './feature-flag-endpoints.component.html'
})
export class FeatureFlagEndpointsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public featureFlag: FeatureFlag;
  @Input() public isEditable: boolean;

  @Output() public editing = new EventEmitter<boolean>();
  @Output() public selectionsChanged = new EventEmitter<PermEndpointRef[]>();

  @ViewChild('availableEndpointsTableWrapper', {static: false}) private availableEndpointsTableWrapper: LcDataWrapperComponent;

  public readonly LABEL: string = 'Endpoints';

  private allEndpoints: FeatureEndpoint[] = [];
  public currentEndpoints: FeatureEndpoint[] = [];
  public selectedEndpoints: FeatureEndpoint[] = [];
  public isLoadingEndpoints: boolean = false;
  public isAllEndpointsSelected: boolean = false;
  public isSelectingEndpoints: boolean = false;

  public availableEndpointsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableEndpointsTableWrapper',
    title: 'All Endpoints',
    dataFields: [
      {name: 'name', label: 'Endpoint Name', sortable: true, filterable: true, exportable: false},
      {name: 'functionalArea', label: 'Functional Area', sortable: true, filterable: true, exportable: false}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: false
  };

  public availablePagingSelections: number[] = [10, 25, 50, 75, 100];

  constructor(public systemFeatureFlagService: SystemFeatureFlagService,
              private permissionService: PermissionApiService) { }

  public ngOnInit(): void {
    this.loadEndpoints();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public allDataUpdated(data: FeatureEndpoint[]): void {
    this.allEndpoints = data.length ? data : [];
  }

  public currentDataUpdated(data: FeatureEndpoint[]): void {
    this.currentEndpoints = data.length ? data : [];
  }

  public onSelect() {
    this.isSelectingEndpoints = true;
    this.editing.emit(this.isSelectingEndpoints);
    this.availableEndpointsTableWrapper.populateDataList(this.allEndpoints);
  }

  public onCancel() {
    this.selectedEndpoints = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.endpointRefList, this.allEndpoints);
    this.isSelectingEndpoints = false;
    this.editing.emit(this.isSelectingEndpoints);
  }

  public onClose() {
    this.isSelectingEndpoints = false;
    this.editing.emit(this.isSelectingEndpoints);
    this.emitSelected(this.selectedEndpoints);
  }

  public trackById(index, endpoint: FeatureEndpoint): string {
    return endpoint.id;
  }

  public loadEndpoints() {
    this.isLoadingEndpoints = true;
    this.permissionService.getEndpoints()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingEndpoints = false)
      )
      .subscribe((endpoints: Array<PermEndpoint>) => {
        this.allEndpoints = endpoints.map(endpoint => ({...endpoint, isChecked: false}));
        this.selectedEndpoints = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.endpointRefList, this.allEndpoints);
        this.emitSelected(this.selectedEndpoints);
      });
  }

  private emitSelected(endpoints: FeatureEndpoint[]){
    this.selectionsChanged.emit(
      endpoints.map(endpoint => new PermEndpointRef(endpoint))
    );
  }

  public onCheckboxChange(isChecked: boolean, permission: FeatureEndpoint): void {
    this.systemFeatureFlagService.onCheckboxChange(isChecked, permission, this.selectedEndpoints, this.allEndpoints);
  }

  public onToggleAllCheckboxes(selected: boolean): void {
    this.selectedEndpoints = this.systemFeatureFlagService.onToggleAllCheckboxes(selected, this.allEndpoints);
  }

}
