import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {HcpcsImplant} from '../../../models/hcpcs-implant.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {HcpcsImplantDetailComponent} from './hcpcs-implant-detail/hcpcs-implant-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-hcpcs-implant',
  templateUrl: './hcpcs-implant.component.html'
})
export class HcpcsImplantComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public hcpcsImplants: HcpcsImplant[];
  public showDetailPanel: boolean = false;
  public selectedHcpcsImplant: HcpcsImplant;
  public edithcpcsImplant: string = ElementConstants.CATALOG_REFERENCE_DATA_HCPCS_IMPLANT_UPDATE;

  @ViewChild('hcpcsImplantDetailComponent', {static: true})
  public hcpcsImplantDetailComponent: HcpcsImplantDetailComponent;
  @ViewChild('hcpcsImplantWrapper', {static: true})
  public hcpcsImplantWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'hcpcsImplantWrapper',
    title: 'Healthcare Common Procedure Coding System (HCPCS) Implant List',
    headerButtons: [],
    dataFields: [
      {label: 'HCPCS Code', name: 'hcpcsCode', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'hcpcsCode', label: 'HCPCS Code'}
      ],
      sortDirection: '',
      defaultSortField: 'hcpcsCode'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'hcpcsImplants',
      columns: [
        {fieldName: 'hcpcsCode', header: 'HCPCS Code'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(private notificationService: NotificationService,
              private catalogLookupService: CatalogLookupService,
              private utilService: UtilService ,
              protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadHcpcsImplants();
    if (this.permissionService.checkElements(this.edithcpcsImplant)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.hcpcsImplantDetailComponent) {
        this.hcpcsImplantDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadHcpcsImplants();
  }

  private loadHcpcsImplants() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData('hcpcsImplant',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.hcpcsImplants = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.hcpcsImplantWrapperComponent.populateDataList(this.hcpcsImplants);
  }

  public dataDisplayUpdated(data: HcpcsImplant[]) {
    this.hcpcsImplants = data.length ? data : [];
  }

  public addNewHcpcsImplant() {
    this.selectedHcpcsImplant = new HcpcsImplant();
    this.displayDetailPanel(true);
  }

  public showDetails(hcpcsImplant: HcpcsImplant) {
    this.selectedHcpcsImplant = this.utilService.deepCopy(hcpcsImplant);
    if (this.permissionService.checkElements(this.edithcpcsImplant)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewHcpcsImplant: boolean) {
    if (this.hcpcsImplantDetailComponent) {
      this.hcpcsImplantDetailComponent.setType(isNewHcpcsImplant);
      this.hcpcsImplantDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.hcpcsImplantDetailComponent) {
      this.hcpcsImplantDetailComponent.setVisibility(false);
    }
  }

  public submit(hcpcsImplant: HcpcsImplant) {
   this.upsertHcpcsImplant(hcpcsImplant);
  }

  private upsertHcpcsImplant(hcpcsImplant: HcpcsImplant) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('hcpcsImplant', JSON.parse(JSON.stringify(hcpcsImplant)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('HCPCS Implant record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('HCPCS Implant record already exists.');
        } else {
          this.notificationService.successMsg('HCPCS Implant record was saved successfully.');
        }

        if (hcpcsImplant.id) {
          this.handleUpdatedHcpcsImplant(hcpcsImplant);
        } else {
          this.handleNewHcpcsImplant();
        }
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedHcpcsImplant(hcpcsImplant: HcpcsImplant) {
    this.loadHcpcsImplants();
    this.populateDataWrapper();
    const itemCode = this.hcpcsImplants.filter(f => f.hcpcsCode === hcpcsImplant.hcpcsCode)[0] as HcpcsImplant;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewHcpcsImplant() {
    this.hideDetailPanel();
    this.loadHcpcsImplants();
  }

  public delete(hcpcsImplant: HcpcsImplant) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('hcpcsImplant', hcpcsImplant.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadHcpcsImplants();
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
