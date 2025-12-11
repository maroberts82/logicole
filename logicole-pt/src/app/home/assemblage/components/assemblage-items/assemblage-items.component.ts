import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {AssemblageService} from '../../services/assemblage.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Subject} from 'rxjs';
import {Assemblage} from '../../models/assemblage.model';
import {TextValue} from '../../../../models/text-value.model';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-assemblage-items',
  templateUrl: './assemblage-items.component.html'
})
export class AssemblageItemsComponent implements OnInit, OnChanges, OnDestroy {

  public allowEdit: boolean = false;
  public isEditing: boolean = false;
  public isItemDetailsTabActive: boolean = true;
  public isRelationshipTabActive: boolean = false;
  public areResultsLoading: boolean = false;
  public isItemLoading: boolean = false;
  public assemblageItem: AssemblageItem;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public isNew: boolean = false;
  @Input() public isAllowance: boolean = false;
  @Input() public itemsPerPage: number = 10;
  @Input() public searchInput: string;
  @Input() public assemblage: Assemblage = new Assemblage();
  @Input() public assemblageItems: AssemblageItem[];

  @Input() public commingledCodeOptions: TextValue[] = [];
  @Input() public criticalCodeOptions: TextValue[] = [];
  @Input() public deferredCodeOptions: TextValue[] = [];

  @Output() public selectedItem = new EventEmitter<AssemblageItem>();

  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 9999999999;

  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;

  @ViewChild('assemblageItemForm') public assemblageItemForm: NgForm;
  @ViewChild('assemblageItemsWrapper')
  public assemblageItemsWrapperComponent: LcDataWrapperComponent;
  public assemblageItemsWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageItemsWrapper',
    title: 'Assemblage Item Selection',
    showRefresh: false,
    dataFields: [
      {name: 'catalogRef.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'itemRef.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'itemRef.shortItemDescription', label: 'Description', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Customer Item Identifier',
          fieldName: 'catalogRef.catalogItemIdentifier'
        },
        {
          header: 'Enterprise Product Identifier',
          fieldName: 'itemRef.enterpriseProductIdentifier'
        },
        {
          header: 'Description',
          fieldName: 'itemRef.shortItemDescription'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblageItems',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public assemblageItemsPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private loginService: LoginService,
              private permissionService: PermissionService,
              private assemblageApiService: AssemblageApiService,
              public assemblageService: AssemblageService) {
  }

  public ngOnInit() {

    this.allowEdit = this.permissionService.checkElements(this.editElement);

    if (this.isNew) {
      this.getItemsByEnterpriseProductIdOrDescription(this.assemblage.customerNodeRef.id);
    } else if (this.isAllowance) {
      this.getItemsForAllowance();
    } else {
      this.getItemsByAssemblageId();
    }
  }

  public ngOnChanges() {
    if (this.isNew) {
      this.getItemsByEnterpriseProductIdOrDescription(this.assemblage.customerNodeRef.id);
      this.assemblageItem = null;
    } else if (this.isAllowance) {
      this.getItemsForAllowance();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public switchTab(tab: string) {
    if (tab === 'Item Details') {
      this.setItemDetailsTabActive();
    } else if (tab === 'Relationships') {
      this.setRelationshipTabActive();
    }
  }

  private setItemDetailsTabActive() {
    this.isItemDetailsTabActive = true;
    this.isRelationshipTabActive = false;
  }

  private setRelationshipTabActive() {
    this.isItemDetailsTabActive = false;
    this.isRelationshipTabActive = true;
  }

  private getItemsForAllowance() {
    if (this.loginService.getCurrentUser().profile.nodeTypeRef.name === 'Customer') {
      this.getItemsByEnterpriseProductIdOrDescription(this.loginService.getCurrentUser().profile.currentNodeRef.id);
    } else {
      this.getAncestryRecordsByCustomerItemIdentifierOrDescription(this.loginService.getCurrentUser().profile.currentNodeRef.id);
    }
    this.setDefaultPagination();
  }

  private setDefaultPagination() {
    this.assemblageItemsWrapperSettings.paginationSettings.itemsPerPage = this.itemsPerPage;

    if (this.assemblageItemsWrapperComponent) {
      this.assemblageItemsWrapperComponent.itemsPerPage = this.itemsPerPage;
    }
  }

  public getItemsByAssemblageId(): void {

    this.areResultsLoading = true;
    this.assemblageService.allAssemblageItemSearchSummaries = [];

    this.assemblageApiService.getItemsByAssemblageId(this.assemblage.id)
      .pipe(
        finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public getItemsByEnterpriseProductIdOrDescription(currentNodeRefId: string): void {

    this.areResultsLoading = true;
    this.assemblageService.allAssemblageItemSearchSummaries = [];

    this.assemblageApiService.getItemsByEnterpriseProductIdOrDescription(currentNodeRefId, this.searchInput)
      .pipe(
        finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public getAncestryRecordsByCustomerItemIdentifierOrDescription(currentNodeRefId: string): void {

    this.areResultsLoading = true;
    this.assemblageService.allAssemblageItemSearchSummaries = [];

    this.assemblageApiService.getAncestryRecordsByCustomerItemIdentifierOrDescription(currentNodeRefId, this.searchInput)
      .pipe(
        finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public processSearchResponse(response) {
    const assemblageItems = response;
    for (let i = 0; i < assemblageItems.length; i++) {
      this.assemblageService.allAssemblageItemSearchSummaries[i] = new AssemblageItem(assemblageItems[i]);
    }
    if (this.assemblageItemsWrapperComponent) {
      this.assemblageItemsWrapperComponent.populateDataList(this.assemblageService.allAssemblageItemSearchSummaries);
    }
  }

  public nextAssemblageItem() {
    const index = this.assemblageService.allAssemblageItemSearchSummaries.findIndex(i => i.id === this.assemblageItem.id);
    if (this.assemblageService.allAssemblageItemSearchSummaries[index + 1]) {
      this.assemblageItem = this.assemblageService.allAssemblageItemSearchSummaries[index + 1];
      this.loadLatestItem();
      this.assemblageItemsWrapperComponent.currentPageNumber = Math.ceil((index + 2) / this.assemblageItemsWrapperComponent.itemsPerPage);
    }
  }

  public previousAssemblageItem() {
    const index = this.assemblageService.allAssemblageItemSearchSummaries.findIndex(i => i.id === this.assemblageItem.id);
    if (this.assemblageService.allAssemblageItemSearchSummaries[index - 1]) {
      this.assemblageItem = this.assemblageService.allAssemblageItemSearchSummaries[index - 1];
      this.loadLatestItem();
      this.assemblageItemsWrapperComponent.currentPageNumber = Math.ceil((index - 2) / this.assemblageItemsWrapperComponent.itemsPerPage);
    }
  }

  public firstAssemblageItem() {
    this.assemblageItem = this.assemblageService.allAssemblageItemSearchSummaries[0];
    this.loadLatestItem();
    this.assemblageItemsWrapperComponent.currentPageNumber = 1;
  }

  public lastAssemblageItem() {
    this.assemblageItem = this.assemblageService.allAssemblageItemSearchSummaries[this.assemblageService.allAssemblageItemSearchSummaries.length - 1];
    this.loadLatestItem();
    this.assemblageItemsWrapperComponent.currentPageNumber = Math.ceil((this.assemblageService.allAssemblageItemSearchSummaries.length) / this.assemblageItemsWrapperComponent.itemsPerPage);
  }

  public assemblageItemSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAssemblageItemSearchSummaries = data.length ? data : [];
  }

  public assemblageItemSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayedAssemblageItemSearchSummaries = data.length ? data : [];
  }

  public rowSelected(r: AssemblageItem) {
    if (!this.isAllowance) {
      this.assemblageItem = r;

      if (!this.isNew) {
        this.loadLatestItem();
        this.setItemDetailsTabActive();
      }
    } else {
      this.selectedItem.emit(r);
    }
  }

  public loadLatestItem() {
    this.isItemLoading = true;
    this.assemblageApiService.getAssemblageItemById(this.assemblageItem.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.assemblageItem = new AssemblageItem(response);
          this.setAdditionalItemFields();
          this.isItemLoading = false;
        }
      );
  }

  public setAdditionalItemFields() {
    this.setPrimeSubFields();
    this.assemblageService.setEndSupportField(this.assemblageItem);
  }

  public setPrimeSubFields() {
    if (this.assemblageItem.primeItemRef && this.assemblageItem.primeItemRef.id) {
      this.assemblageItem.primeSubType = 'Substitute';
    } else {
      this.assemblageApiService.getCurrentSubItems(this.assemblageItem.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
          if (response.length > 0) {
            this.assemblageItem.primeSubType = 'Prime';
          }
        });
    }
  }

  public trackActiveSectionSummary(index: number, assemblageItem: AssemblageItem) {
    return assemblageItem.id;
  }

  public setEditing(isEditing: boolean) {
    this.isEditing = isEditing;
  }

  public updateItem(isUpdated: boolean) {
    if (isUpdated) {
      this.loadLatestItem();
    }
  }
}
