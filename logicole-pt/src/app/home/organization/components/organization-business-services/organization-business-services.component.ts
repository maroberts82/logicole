import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {Organization} from '@lc-app-models';
import {UtilService} from '../../../../services/util.service';
import {OrganizationApiService} from '../../services/organization-api.service';
import {ServiceProviderRef} from '../../../../models/service-provider-ref.model';
import {LoggerService} from '@lc-logger-service';


@Component({
  selector: 'lc-organization-business-services',
  templateUrl: './organization-business-services.component.html'
})
export class OrganizationBusinessServicesComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public serviceFilter: string = '';
  public isShowAllServices: boolean = true;
  public noServices: boolean;
  public isNewOrganization: boolean = false;
  public isLoading: boolean;

  public allData: Array<ServiceProviderRef> = [];
  public displayedData: Array<ServiceProviderRef> = [];
  public originalData: Array<ServiceProviderRef> = [];

  @Input() public organization: Organization = new Organization();
  @Input() public resetToOriginalServices: boolean;
  @Input() public editBusinessServices: boolean;

  @Output() public servicesUpdate: EventEmitter<string> = new EventEmitter<string>();

  constructor(private organizationApiService: OrganizationApiService,
              private utilService: UtilService,
              private logger: LoggerService) {
  }

  public ngOnInit() {
    this.loadData();
  }

  public loadData() {
    this.isLoading = true;

    this.logger.info("loadData");

    this.originalData = this.utilService.deepCopy(this.organization.serviceProviderRefs);

    this.organization.serviceProviderRefs = this.utilService.sortByName(this.organization.serviceProviderRefs, 'name').map(data => {
      return {
        ...data
      };
    });

    this.organizationApiService.getServiceProviders()
      .pipe(takeUntil(this.destroy$), finalize(() => this.isLoading = false))
      .subscribe((serviceProviderRefs: Array<ServiceProviderRef>) => {

        this.allData = this.utilService.sortByName(serviceProviderRefs, 'name').map(data => {
          return {
            ...data,
            selected: this.determineSelection(data)
          };
        });

        this.displayedData = this.utilService.sortByName(serviceProviderRefs, 'name').map(data => {
          return {
            ...data,
            selected: this.determineSelection(data)
          };
        });

      });
  }

  public onCancel(){
    this.organization.serviceProviderRefs = this.utilService.deepCopy(this.originalData);
  }

  private determineSelection(data: ServiceProviderRef) {
    return this.organization.serviceProviderRefs.findIndex((item) => item.name === data.name) >= 0;
  }

  public trackByServiceId(index: number, serviceWrapper: ServiceProviderRef): string {
    return serviceWrapper.id;
  }

  public onShowSelected(): void {
    this.allData = this.displayedData;
    this.displayedData = this.displayedData.filter(serviceWrapper => serviceWrapper.selected);
    this.isShowAllServices = false;
  }

  public showAll(): void {
    this.displayedData = this.allData;
    this.isShowAllServices = true;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onValueChange($event: any, item: ServiceProviderRef) {
    this.organization.serviceProviderRefs = this.displayedData.filter(serviceWrapper => serviceWrapper.selected);
  }

}

