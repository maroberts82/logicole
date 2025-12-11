import {Injectable} from '@angular/core';
import {EnterpriseSourcingSearchApiService} from './enterprise-sourcing-search-api.service';
import {EnterpriseSourceSummary} from '../models/enterprise-source-summary.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {LoggerService} from '@lc-logger-service';
import {SearchInput} from '../../../../models/search-input.model';
import {EnterpriseSourcing} from '../../models/enterprise-sourcing.model';
import {BehaviorSubject, Observable, Subscription} from 'rxjs';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Catalog} from '../../models/catalog.model';
import {CurrentUserProfile} from '@lc-app-models';
import {CatalogSearchApiService} from '../../catalog-management/services/catalog-search-api.service';
import {LoginService} from '@lc-services/*';
import { BuyerRef } from 'app/home/order/models/buyer-ref.model';
import {CatalogOrderDeprecated} from '../../models/catalog-order-deprecated.model';

@Injectable(
  {providedIn: 'root'}
)

export class EnterpriseSourcingService {

  public allEnterpriseSourceSearchSummaries: Array<EnterpriseSourceSummary> = [];
  public displayedEnterpriseSourceSearchSummaries: Array<EnterpriseSourceSummary> = [];
  public selectedEnterpriseSourceSearchSummaries: Array<EnterpriseSourceSummary> = [];
  public selectedEnterpriseSources: Array<EnterpriseSourcing> = [];
  public selectedItem: EnterpriseSourcing = new EnterpriseSourcing();
  public editEnterpriseSourcing: EnterpriseSourcing = new EnterpriseSourcing();
  public newEnterpriseSourcing: boolean = false;
  public currentEnterpriseSourcingPosition: number = 0;
  public isEnterpriseSourcingBeingEdited: boolean;
  public refreshComponents$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public currentUserProfile: CurrentUserProfile = new CurrentUserProfile();
  public selectedCatalogRecords: Array<Catalog> = [];
  public isCatalogBeingEdited: boolean;
  // private buildCustomerCatalog: Catalog = new Catalog();
  private buildCustomerCatalog: CatalogOrderDeprecated = new CatalogOrderDeprecated();
  public commodityTypeList: Array<String> = [];
  private destroy$: Observable<any>;

  constructor(private logger: LoggerService, private enterpriseSourcingSearchApiService: EnterpriseSourcingSearchApiService,
              public loginService: LoginService, private catalogSearchApiService: CatalogSearchApiService) {}

  public getEnterpriseSourcingSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.enterpriseSourcingSearchApiService.getEnterpriseSourcingSearchResults(searchInput);
  }

  public getEnterpriseSourcingById(id: string) {
    this.enterpriseSourcingSearchApiService.getEnterpriseSourcingById(id).pipe(
      tap(result => {
        this.newEnterpriseSourcing = false;
        this.selectedItem = result;
      })
  ).subscribe();
  }

  public getEnterpriseSourcingByItemId(itemId: string) {
    return this.enterpriseSourcingSearchApiService.getEnterpriseSourcingByItemId(itemId);
  }

  public getSelectedEnterpriseSourcingsByIds(displayData: EnterpriseSourceSummary[]): string[] {
    return displayData.filter(summary => summary.selected).map(summary => summary.id);
  }

  public populateSelectedEnterpriseSourcing(enterpriseSourcingIds: string[]): Observable<EnterpriseSourcing[]> {
    this.currentEnterpriseSourcingPosition = 0;
    return this.enterpriseSourcingSearchApiService.getEnterpriseSourcingByIds(enterpriseSourcingIds).pipe(
      tap(result => {
        this.newEnterpriseSourcing = false;
        this.isCatalogBeingEdited = false;
        this.selectedEnterpriseSources = result;
      })
    );
  }

  public get currentEnterpriseSourcing(): EnterpriseSourcing {
    let proc: EnterpriseSourcing = this.selectedEnterpriseSources[this.currentEnterpriseSourcingPosition];
    if (!proc) {
      proc = new EnterpriseSourcing();
    }
    return proc;
  }

  public clearState(): void {
    this.newEnterpriseSourcing = false;
    this.isCatalogBeingEdited = false;
  }

  public getPackageUnitList() {
    return this.enterpriseSourcingSearchApiService.getPackageUnitList();
  }

  public updateEnterpriseSourcing(enterpriseSourcing: EnterpriseSourcing) {
    return this.enterpriseSourcingSearchApiService.updateEnterpriseSourcing(enterpriseSourcing);
  }

  public updateSelectedEnterpriseSourcing() {
    this.selectedEnterpriseSources[this.currentEnterpriseSourcingPosition] = this.editEnterpriseSourcing;
  }

  public sendEntireCustomerCatalog() {
    this.catalogSearchApiService.addEntireCatalog(this.selectedCatalogRecords).subscribe();
  }

  public createCustomerCatalog() {
    this.currentUserProfile = this.loginService.getCurrentUser();

    for (let i = 0; i < this.selectedEnterpriseSources.length; i++) {
      this.selectedCatalogRecords[i] = this.createNewCatalogRecord(this.selectedEnterpriseSources[i]);
    }
  }

  public createNewCatalogRecord(enterpriseSourcing: EnterpriseSourcing): Catalog {
    // this.buildCustomerCatalog = new Catalog();
    this.buildCustomerCatalog = new CatalogOrderDeprecated();

    this.buildCustomerCatalog.buyerRef = new BuyerRef();
    this.buildCustomerCatalog.buyerRef.currentNodeRef = this.currentUserProfile.profile.currentNodeRef;
    this.buildCustomerCatalog.buyerRef.managedByNodeRef = this.currentUserProfile.profile.managedByNodeRef;
    this.buildCustomerCatalog.sellerRef = enterpriseSourcing.sellerRef;
    this.buildCustomerCatalog.sellerPackageQuantity = enterpriseSourcing.packageQuantity;
    this.buildCustomerCatalog.packageUnitDescription = enterpriseSourcing.packageUnitDescription;
    this.buildCustomerCatalog.sellerPackageUnit = enterpriseSourcing.packageUnit;
    this.buildCustomerCatalog.sellerPackageUnitText = enterpriseSourcing.packageUnitText;
    this.buildCustomerCatalog.enterpriseProductIdentifier = enterpriseSourcing.enterpriseProductIdentifier;
    this.buildCustomerCatalog.price = enterpriseSourcing.price;
    this.buildCustomerCatalog.enterpriseSourcingRef.itemRef = enterpriseSourcing.itemRef;
    this.buildCustomerCatalog.enterpriseSourcingRef.gtin = enterpriseSourcing.gtin;
    this.buildCustomerCatalog.enterpriseSourcingRef.id = enterpriseSourcing.id;
    this.buildCustomerCatalog.enterpriseSourcingRef.enterpriseSourcingIdentifier = enterpriseSourcing.enterpriseSourcingIdentifier;
    this.buildCustomerCatalog.enterpriseSourcingRef.sellerProductIdentifier = enterpriseSourcing.sellerProductIdentifier;
    this.buildCustomerCatalog.itemRef = enterpriseSourcing.itemRef;
    if (enterpriseSourcing.sellerRef.sellerType === 'LOG') {
      this.buildCustomerCatalog.catalogItemIdentifier = enterpriseSourcing.sellerProductIdentifier;
    } else {
      this.buildCustomerCatalog.catalogItemIdentifier = enterpriseSourcing.enterpriseProductIdentifier;
    }

    return this.buildCustomerCatalog;
  }

  }
