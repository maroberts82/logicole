import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {FeatureFlag, PermState} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {finalize, takeUntil} from 'rxjs/operators';
import {PermissionApiService} from '../../../../access/permission-management/services/permission-api.service';
import {PermStateRef} from '../../../../../models/perm-state-ref.model';

type FeatureState = PermState & {isChecked: boolean};

@Component({
  selector: 'lc-feature-flag-states',
  templateUrl: './feature-flag-states.component.html'
})
export class FeatureFlagStatesComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public featureFlag: FeatureFlag;
  @Input() public isEditable: boolean;

  @Output() public editing = new EventEmitter<boolean>();
  @Output() public selectionsChanged = new EventEmitter<PermStateRef[]>();

  @ViewChild('availableStatesTableWrapper', {static: false}) private availableStatesTableWrapper: LcDataWrapperComponent;

  public readonly LABEL: string = 'States';

  private allStates: FeatureState[] = [];
  public currentStates: FeatureState[] = [];
  public selectedStates: FeatureState[] = [];
  public isLoadingStates: boolean = false;
  public isAllStatesSelected: boolean = false;
  public isSelectingStates: boolean = false;

  public availableStatesTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableStatesTableWrapper',
    title: 'All States',
    dataFields: [
      {name: 'name', label: 'Role Name', sortable: true, filterable: true, exportable: false},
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

  constructor(private systemFeatureFlagService: SystemFeatureFlagService,
              private permissionService: PermissionApiService) { }

  public ngOnInit(): void {
    this.loadStates();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadStates() {
    this.isLoadingStates = true;
    this.permissionService.getStates()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingStates = false)
      )
      .subscribe((states: Array<PermState>) => {
        this.allStates = states.map(state => ({...state, isChecked: false}));
        this.selectedStates = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.stateRefList, this.allStates);
        this.emitSelected(this.selectedStates);
      });
  }

  private emitSelected(states: FeatureState[]){
    this.selectionsChanged.emit(
      states.map(state => new PermStateRef(state))
    );
  }

  public allDataUpdated(data: FeatureState[]): void {
    this.allStates = data.length ? data : [];
  }

  public currentDataUpdated(data: FeatureState[]): void {
    this.currentStates = data.length ? data : [];
  }

  public trackById(index, state: FeatureState): string {
    return state.id;
  }

  public onSelect() {
    this.isSelectingStates = true;
    this.editing.emit(this.isSelectingStates);
    this.availableStatesTableWrapper.populateDataList(this.allStates);
  }

  public onCancel() {
    this.selectedStates = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.stateRefList, this.allStates);
    this.isSelectingStates = false;
    this.editing.emit(this.isSelectingStates);
  }

  public onClose() {
    this.isSelectingStates = false;
    this.editing.emit(this.isSelectingStates);
    this.emitSelected(this.selectedStates);
  }

  public onToggleAllCheckboxes(selected: boolean): void {
    this.selectedStates = this.systemFeatureFlagService.onToggleAllCheckboxes(selected, this.allStates);
  }

  public onCheckboxChange(isChecked: boolean, state: FeatureState): void {
    this.systemFeatureFlagService.onCheckboxChange(isChecked, state, this.selectedStates, this.allStates);
  }
}
