import {Component, OnDestroy, OnInit} from '@angular/core';
import {Configuration, ConfigurationCollection} from '@lc-app-models';
import {SystemConfigurationApiService} from '../../../../services/system-configuration-api.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-system-configurations',
  templateUrl: './system-configurations.component.html',
})
export class SystemConfigurationsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public configurationCollection: ConfigurationCollection;
  public isLoading: boolean;

  constructor(
    private apiService: SystemConfigurationApiService
  ) {
  }

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData(): void {
    this.isLoading = true;
    this.apiService.getMicroServiceConfigurations().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe((response: ConfigurationCollection) => {
      this.configurationCollection = response;
    });
  }

  public configurationUpdated(configuration: Configuration) {
    this.loadData();
  }

}
