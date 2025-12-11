import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Configuration, ConfigurationCollection} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {SystemConfigurationApiService} from '../../../../../services/system-configuration-api.service';


@Component({
  selector: 'lc-server-configurations',
  templateUrl: './server-configurations.component.html',
})
export class ServerConfigurationsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public configurationData: Array<Configuration> = [];

  @ViewChild('serverConfigurationWrapper', {static: true})
  public serverConfigurationWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'configurationWrapper',
    title: 'Server Configurations',
    isInnerObject: false,
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'name'
    },
    dataFields: [
      {name: 'name', label: 'Name', filterable: true, sortable: true},
      {name: 'value', label: 'Value', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 100
    }
  };

  public isLoading: boolean;

  constructor(
    private apiService: SystemConfigurationApiService
  ) {}

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData(): void {
    this.isLoading = true;
    this.apiService.getServerConfigurations().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe((response: ConfigurationCollection) => {
      if (response.fileConfigurationList) {
        this.serverConfigurationWrapper.populateDataList(response.fileConfigurationList);
      } else {
        this.serverConfigurationWrapper.populateDataList([]);
      }
    });
  }

}
