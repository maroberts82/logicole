import {Component, OnDestroy} from '@angular/core';
import {CatalogManagementApiService} from './services/catalog-management-api.service';
import {Observable, Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import { ItemCatalogImportDataApiService } from './services/item-catalog-import-data-api.service';
import { CatalogImportData } from './models/catalog-import-data.model';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-catalog-management',
  templateUrl: './catalog-management.component.html'
})
export class CatalogManagementComponent implements OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public activeTabName: string;
  public dodaac: string;
  public enterpriseItemIdentifier: string;
  public importedRecordsData: Array<CatalogImportData>
  public siteDodaac: string;
  public selectedTaskRequestId: string = null;
  public currentImportRecords: Array<CatalogImportData> = [];

  constructor(private catalogManagementApiService: CatalogManagementApiService) { }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onButtonClick(siteDodaac: string) {
    this.catalogManagementApiService.loadCatalogItems(siteDodaac)
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  public onEIIButtonClick(enterpriseItemIdentifier: string) {
    this.catalogManagementApiService.buildItemFromEnterpriseItemIdentifier(enterpriseItemIdentifier)
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  public onEquipButtonClick(dodaac: string) {
    this.catalogManagementApiService.buildItemFromEquipmentRecords(dodaac)
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  public onPublishItemRefsButtonClicked() {
    this.catalogManagementApiService.publishItemRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  public onBuildBusinessNameFromItemButtonClicked(){
    this.catalogManagementApiService.loadItemBusiness()
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  public onBuildBusinessNameFromSiteCatalogButtonClicked(){
    this.catalogManagementApiService.loadSiteBusinesses()
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  onPopulateItemBusinessRefButtonClicked() {
    this.catalogManagementApiService.populateBusinessRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  public onActiveTabChanged(currentlyActive:string){
    this.activeTabName = currentlyActive;
  }

}

