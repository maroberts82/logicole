import { Component, OnInit, ViewChild } from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import { Subject } from 'rxjs';
import {Provider} from '../../../models/provider.model';
import {ProviderService} from '../../../services/provider.service';
import { takeUntil } from 'rxjs/operators';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-provider-management',
  templateUrl: './provider-management.component.html',
  styles: []
})
export class ProviderManagementComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public providers: Array<Provider>;

  public isLoading: boolean = false;

  @ViewChild('providerDataWrapper', {static: true})
  public providerWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'providerWrapper',
    title: 'Providers',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true},
      {name: 'type', label: 'Provider Type', sortable: true, filterable: true},
      {name: 'parameters', label: 'Parameters', sortable: false, filterable: true}

    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'type', label: 'Type'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Provider Type', fieldName: 'type'},
        {header: 'Parameters', fieldName: 'parameters', dataType: 'string'}

      ],
      generateHeaders: true,
      fileName: 'providers',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };



  constructor(public providerService: ProviderService,
              private stateNavigationService: StateNavigationService) {

  }

  public ngOnInit() {
    this.getAllProviders();

  }

  private getAllProviders() {
    this.isLoading = true;
    this.providerService.getAllProviders()
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
      this.providers = data;
      this.populateDataWrapper();
      this.isLoading = false;
    }, error => {
        this.isLoading = false;
    });
  }

  public dataDisplayUpdated(data) {
    if (data && data.length > 0) {
      this.providers = data || [];
    }
  }

  public trackProviders(index: number, record: Provider) {
    return record.id;
  }



  public addNewProvider() {
    this.providerService.selectedProvider = new Provider();
    this.stateNavigationService.navigateToState(RouteConstants.PROVIDER_ADD_UPDATE);
  }

  public goToEditProvider(provider: Provider) {
    this.providerService.selectedProvider = provider;
    this.stateNavigationService.navigateToState(RouteConstants.PROVIDER_ADD_UPDATE);
  }

  public deleteProvider(provider: Provider) {
    this.providerService.deleteProvider(provider).pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.getAllProviders();
    });
  }


  private populateDataWrapper() {
    this.providerWrapperComponent.populateDataList(this.providers);
  }



}
