import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {EnterpriseProductIdentifierType} from '../../../models/enterprise-product-identifier-type.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {EnterpriseProductIdentifierTypeDetailComponent} from './enterprise-product-identifier-type-detail/enterprise-product-identifier-type-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-enterprise-product-identifier-type',
  templateUrl: './enterprise-product-identifier-type.component.html'
})
export class EnterpriseProductIdentifierTypeComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public enterpriseProductIdentifierTypes: any[];
  public showDetailPanel: boolean = false;
  public selectedEnterpriseProductIdentifierType: any;
  public editEPIType: string = ElementConstants.CATALOG_REFERENCE_DATA_EPI_TYPE_UPDATE;

  @ViewChild('enterpriseProductIdentifierTypeDetailComponent', {static: true})
  public enterpriseProductIdentifierTypeDetailComponent: EnterpriseProductIdentifierTypeDetailComponent;
  @ViewChild('enterpriseProductIdentifierTypeWrapper', {static: true})
  public enterpriseProductIdentifierTypeWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'enterpriseProductIdentifierTypeWrapper',
    title: 'Enterprise Product Identifier Type',
    headerButtons: [],
    dataFields: [
      {label: 'Allow Delete', name: 'allowDeleteText', sortable: true, filterable: true, exportable: true},
      {label: 'EnterpriseProductIdentifierType', name: 'enterpriseProductIdentifierType', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'allowDeleteText', label: 'Allow Delete'},
        {name: 'enterpriseProductIdentifierType', label: 'EnterpriseProductIdentifierType'}
      ],
      sortDirection: '',
      defaultSortField: 'enterpriseProductIdentifierType'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'enterpriseProductIdentifierTypes',
      columns: [
        {fieldName: 'allowDeleteText', header: 'Allow Delete', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes'},
        {fieldName: 'enterpriseProductIdentifierType', header: 'EnterpriseProductIdentifierType'},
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
              private utilService: UtilService, protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadEnterpriseProductIdentifierTypes();
    if (this.permissionService.checkElements(this.editEPIType)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.enterpriseProductIdentifierTypeDetailComponent) {
        this.enterpriseProductIdentifierTypeDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadEnterpriseProductIdentifierTypes();
  }

  private loadEnterpriseProductIdentifierTypes() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData('enterpriseProductIdentifierType',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.enterpriseProductIdentifierTypes = result;
        for (let i = 0; i < this.enterpriseProductIdentifierTypes.length; i++) {
          this.enterpriseProductIdentifierTypes[i].allowDeleteText = this.enterpriseProductIdentifierTypes[i].allowDelete ? 'Yes' : 'No';
        }
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.enterpriseProductIdentifierTypeWrapperComponent.populateDataList(this.enterpriseProductIdentifierTypes);
  }

  public dataDisplayUpdated(data: EnterpriseProductIdentifierType[]) {
    this.enterpriseProductIdentifierTypes = data.length ? data : [];
  }

  public addNewEnterpriseProductIdentifierType() {
    this.selectedEnterpriseProductIdentifierType = new EnterpriseProductIdentifierType();
    this.selectedEnterpriseProductIdentifierType.allowDelete = true;
    this.displayDetailPanel(true);
  }

  public showDetails(enterpriseProductIdentifierType: EnterpriseProductIdentifierType) {
    this.selectedEnterpriseProductIdentifierType = this.utilService.deepCopy(enterpriseProductIdentifierType);
    if (this.permissionService.checkElements(this.editEPIType)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewEnterpriseProductIdentifierType: boolean) {
    if (this.enterpriseProductIdentifierTypeDetailComponent) {
      this.enterpriseProductIdentifierTypeDetailComponent.setType(isNewEnterpriseProductIdentifierType);
      this.enterpriseProductIdentifierTypeDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.enterpriseProductIdentifierTypeDetailComponent) {
      this.enterpriseProductIdentifierTypeDetailComponent.setVisibility(false);
    }
  }

  public submit(enterpriseProductIdentifierType: EnterpriseProductIdentifierType) {
   this.upsertEnterpriseProductIdentifierType(enterpriseProductIdentifierType);
  }

  private upsertEnterpriseProductIdentifierType(enterpriseProductIdentifierType: EnterpriseProductIdentifierType) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('enterpriseProductIdentifierType', JSON.parse(JSON.stringify(enterpriseProductIdentifierType)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Enterprise Product Identifier Type record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Enterprise Product Identifier Type record already exists.');
        } else {
          this.notificationService.successMsg('Enterprise Product Identifier Type record was saved successfully.');
        }

        if (enterpriseProductIdentifierType.id) {
          this.handleUpdatedEnterpriseProductIdentifierType(enterpriseProductIdentifierType);
        } else {
          this.handleNewEnterpriseProductIdentifierType();
        }
        this.abiDropDownListsService.reloadEnterpriseProductIdentifierTypeList();
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedEnterpriseProductIdentifierType(enterpriseProductIdentifierType: EnterpriseProductIdentifierType) {
    this.loadEnterpriseProductIdentifierTypes();
    this.populateDataWrapper();
    const itemCode = this.enterpriseProductIdentifierTypes.filter(f => f.allowDelete === enterpriseProductIdentifierType.allowDelete
      && f.enterpriseProductIdentifierType === enterpriseProductIdentifierType.enterpriseProductIdentifierType)[0] as EnterpriseProductIdentifierType;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewEnterpriseProductIdentifierType() {
    this.hideDetailPanel();
    this.loadEnterpriseProductIdentifierTypes();
  }

  public delete(enterpriseProductIdentifierType: EnterpriseProductIdentifierType) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('enterpriseProductIdentifierType', enterpriseProductIdentifierType.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadEnterpriseProductIdentifierTypes();
        this.populateDataWrapper();
        this.hideDetailPanel();

        if (result === 0){
          this.notificationService.errorMsg('No record was deleted.');
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');
        }
      });
    subscription.add(() => this.isLoading = false);
    this.abiDropDownListsService.reloadEnterpriseProductIdentifierTypeList();
  }

}
