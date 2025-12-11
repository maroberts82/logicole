import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {FeatureFlag, PermElement} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {finalize, takeUntil} from 'rxjs/operators';
import {PermElementRef} from '../../../../../models/perm-element-ref.model';
import {PermissionApiService} from '../../../../access/permission-management/services/permission-api.service';

type FeatureElement = PermElement & {isChecked: boolean};

@Component({
  selector: 'lc-feature-flag-elements',
  templateUrl: './feature-flag-elements.component.html'
})
export class FeatureFlagElementsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public featureFlag: FeatureFlag;
  @Input() public isEditable: boolean;

  @Output() public editing = new EventEmitter<boolean>();
  @Output() public selectionsChanged = new EventEmitter<PermElementRef[]>();

  @ViewChild('availableElementsTableWrapper', {static: false}) private availableElementsTableWrapper: LcDataWrapperComponent;

  public readonly LABEL: string = 'Elements';

  private allElements: FeatureElement[] = [];
  public currentElements: FeatureElement[] = [];
  public selectedElements: FeatureElement[] = [];
  public isLoadingElements: boolean = false;
  public isAllElementsSelected: boolean = false;
  public isSelectingElements: boolean = false;

  public availableElementsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableElementsTableWrapper',
    title: 'All Elements',
    dataFields: [
      {name: 'name', label: 'Element Name', sortable: true, filterable: true, exportable: false},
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
    this.loadElements();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public allDataUpdated(data: FeatureElement[]): void {
    this.allElements = data.length ? data : [];
  }

  public currentDataUpdated(data: FeatureElement[]): void {
    this.currentElements = data.length ? data : [];
  }

  public onSelect() {
    this.isSelectingElements = true;
    this.editing.emit(this.isSelectingElements);
    this.availableElementsTableWrapper.populateDataList(this.allElements);
  }

  public onCancel() {
    this.selectedElements = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.elementRefList, this.allElements);
    this.isSelectingElements = false;
    this.editing.emit(this.isSelectingElements);
  }

  public onClose() {
    this.isSelectingElements = false;
    this.editing.emit(this.isSelectingElements);
    this.emitSelected(this.selectedElements);
  }

  public trackById(index, element: FeatureElement): string {
    return element.id;
  }

  public loadElements() {
    this.isLoadingElements = true;
    this.permissionService.getElements()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingElements = false)
      )
      .subscribe((elements: Array<PermElement>) => {
        this.allElements = elements.map(element => ({...element, isChecked: false}));
        this.selectedElements = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.elementRefList, this.allElements);
        this.emitSelected(this.selectedElements);
      });
  }

  private emitSelected(elements: FeatureElement[]){
    this.selectionsChanged.emit(
      elements.map(element => new PermElementRef(element))
    );
  }

  public onCheckboxChange(isChecked: boolean, permission: FeatureElement): void {
    this.systemFeatureFlagService.onCheckboxChange(isChecked, permission, this.selectedElements, this.allElements);
  }

  public onToggleAllCheckboxes(selected: boolean): void {
    this.selectedElements = this.systemFeatureFlagService.onToggleAllCheckboxes(selected, this.allElements);
  }

}
