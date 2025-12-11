import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NetContentTextList} from '../../../models/net-content-text-list.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NetContentDetailComponent} from './net-content-detail/net-content-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-net-content',
  templateUrl: './net-content.component.html'
})
export class NetContentComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public netContents: NetContentTextList[];
  public showDetailPanel: boolean = false;
  public selectedNetContent: NetContentTextList;
  public editnetContent: string = ElementConstants.CATALOG_REFERENCE_DATA_NET_CONTENT_UPDATE;
  public COLLECTION_NAME: string = 'abiNetContentTextList';

  @ViewChild('netContentDetailComponent', {static: true})
  public netContentDetailComponent: NetContentDetailComponent;
  @ViewChild('netContentWrapper', {static: true})
  public netContentWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'netContentWrapper',
    title: 'Net Content',
    headerButtons: [],
    dataFields: [
      {label: 'Description', name: 'name', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Description'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'netContents',
      columns: [
        {fieldName: 'name', header: 'Description'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(private notificationService: NotificationService,
              private catalogLookupService: CatalogLookupService,
              public abiDropDownListsService: DropDownListsApiService,
              private utilService: UtilService ,
              protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadNetContents();
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.netContentDetailComponent) {
        this.netContentDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadNetContents();
    if (this.permissionService.checkElements(this.editnetContent)){
      this.showDetailPanel = false;
    }
  }

  private loadNetContents() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData(this.COLLECTION_NAME,
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.netContents = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.netContentWrapperComponent.populateDataList(this.netContents);
  }

  public dataDisplayUpdated(data: NetContentTextList[]) {
    this.netContents = data.length ? data : [];
  }

  public addNewNetContent() {
    this.selectedNetContent = new NetContentTextList();
    this.displayDetailPanel(true);
  }

  public showDetails(netContent: NetContentTextList) {
    this.selectedNetContent = this.utilService.deepCopy(netContent);
    if (this.permissionService.checkElements(this.editnetContent)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewNetContent: boolean) {
    if (this.netContentDetailComponent) {
      this.netContentDetailComponent.setType(isNewNetContent);
      this.netContentDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.netContentDetailComponent) {
      this.netContentDetailComponent.setVisibility(false);
    }
  }

  public submit(netContent: NetContentTextList) {
   this.upsertNetContent(netContent);
  }

  private upsertNetContent(netContent: NetContentTextList) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord(this.COLLECTION_NAME, JSON.parse(JSON.stringify(netContent)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Net Content record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Net Content record already exists.');
        } else {
          this.notificationService.successMsg('Net Content record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (netContent.id) {
        this.handleUpdatedNetContent(netContent);
      } else {
        this.handleNewNetContent();
      }
      this.abiDropDownListsService.reloadNetContentTextList();
    } );
  }

  private handleUpdatedNetContent(netContent: NetContentTextList) {
    this.loadNetContents();
    this.populateDataWrapper();
    const itemCode = this.netContents.filter(f => f.name === netContent.name)[0] as NetContentTextList;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewNetContent() {
    this.hideDetailPanel();
    this.loadNetContents();
  }

  public delete(netContent: NetContentTextList) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord(this.COLLECTION_NAME, netContent.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadNetContents();
        this.populateDataWrapper();
        this.hideDetailPanel();

        if (result === 0){
          this.notificationService.errorMsg('No record was deleted.');
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');

        }
      });
    subscription.add(() => {
      this.isLoading = false;
      this.abiDropDownListsService.reloadNetContentTextList();
    });
  }

}
