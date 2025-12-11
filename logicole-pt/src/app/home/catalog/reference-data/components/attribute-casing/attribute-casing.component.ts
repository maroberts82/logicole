import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AttributeCasing} from '../../../models/attribute-casing.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AttributeCasingDetailComponent} from './attribute-casing-detail/attribute-casing-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-attribute-casing',
  templateUrl: './attribute-casing.component.html'
})
export class AttributeCasingComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public attributeCasings: AttributeCasing[];
  public showDetailPanel: boolean = false;
  public selectedAttributeCasing: AttributeCasing;
  public readonly WORD_SUBSTITUTION: string = 'wordSubstitution';
  public editAttributeCasing: string = ElementConstants.CATALOG_REFERENCE_DATA_ATTRIBUTE_CASING_UPDATE;

  @ViewChild('attributeCasingDetailComponent', {static: true})
  public attributeCasingDetailComponent: AttributeCasingDetailComponent;
  @ViewChild('attributeCasingWrapper', {static: true})
  public attributeCasingWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'attributeCasingWrapper',
    title: 'Attribute Casing',
    headerButtons: [],
    dataFields: [
      {label: 'SearchWord', name: 'searchWord', sortable: true, filterable: true, exportable: true},
      {label: 'ReplacementWord', name: 'replacementWord', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'searchWord', label: 'SearchWord'},
        {name: 'replacementWord', label: 'ReplacementWord'}
      ],
      sortDirection: '',
      defaultSortField: 'searchWord'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'attributeCasings',
      columns: [
        {fieldName: 'searchWord', header: 'SearchWord'},
        {fieldName: 'replacementWord', header: 'ReplacementWord'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(private notificationService: NotificationService,
              private catalogLookupService: CatalogLookupService,
              private utilService: UtilService, protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadAttributeCasings();
    if (this.permissionService.checkElements(this.editAttributeCasing)){
      this.showDetailPanel = false;
    }

  }


  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.attributeCasingDetailComponent) {
        this.attributeCasingDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadAttributeCasings();
  }

  private loadAttributeCasings() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData(this.WORD_SUBSTITUTION,
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.attributeCasings = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.attributeCasingWrapperComponent.populateDataList(this.attributeCasings);
  }

  public dataDisplayUpdated(data: AttributeCasing[]) {
    this.attributeCasings = data.length ? data : [];
  }

  public addNewAttributeCasing() {
    this.selectedAttributeCasing = new AttributeCasing();
    this.displayDetailPanel(true);
  }

  public showDetails(attributeCasing: AttributeCasing) {
    this.selectedAttributeCasing = this.utilService.deepCopy(attributeCasing);
    if (this.permissionService.checkElements(this.editAttributeCasing)){
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewAttributeCasing: boolean) {
    if (this.attributeCasingDetailComponent) {
      this.attributeCasingDetailComponent.setType(isNewAttributeCasing);
      this.attributeCasingDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.attributeCasingDetailComponent) {
      this.attributeCasingDetailComponent.setVisibility(false);
    }
  }

  public submit(attributeCasing: AttributeCasing) {
   this.upsertAttributeCasing(attributeCasing);
  }

  private upsertAttributeCasing(attributeCasing: AttributeCasing) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord(this.WORD_SUBSTITUTION, JSON.parse(JSON.stringify(attributeCasing)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Attribute Casing record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Attribute Casing record already exists.');
        } else {
          this.notificationService.successMsg('Attribute Casing record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (attributeCasing.id) {
        this.handleUpdatedAttributeCasing(attributeCasing);
      } else {
        this.handleNewAttributeCasing();
      }
    } );
  }

  private handleUpdatedAttributeCasing(attributeCasing: AttributeCasing) {
    this.loadAttributeCasings();
    this.populateDataWrapper();
    const itemCode = this.attributeCasings.filter(f => f.replacementWord === attributeCasing.replacementWord
      && f.searchWord === attributeCasing.searchWord)[0] as AttributeCasing;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewAttributeCasing() {
    this.hideDetailPanel();
    this.loadAttributeCasings();
  }

  public delete(attributeCasing: AttributeCasing) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord(this.WORD_SUBSTITUTION, attributeCasing.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadAttributeCasings();
        this.populateDataWrapper();
        this.hideDetailPanel();

        if (result === 0){
          this.notificationService.errorMsg('No record was deleted.');
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');
        }
      });
    subscription.add(() => this.isLoading = false);
  }

}
