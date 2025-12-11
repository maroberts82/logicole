import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges} from '@angular/core';
import {Organization} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {OrganizationApiService} from '../../services/organization-api.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ServiceProviderRef} from '../../../../models/service-provider-ref.model';
import {cloneDeep} from 'lodash';

export interface ServiceWrapper {
  selected: boolean;
  serviceProviderRef: ServiceProviderRef;
}

@Component({
  selector: 'lc-organization-services',
  templateUrl: './organization-services.component.html',
})
export class OrganizationServicesComponent implements OnInit, OnDestroy, OnChanges {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output() public servicesUpdate: EventEmitter<string> = new EventEmitter<string>();
  @Input() public organization: Organization;
  @Input() public editServices: boolean;
  @Input() public resetToOriginalServices: boolean;

  public isShowAllSelectedServices: boolean = false;
  private allWrappedServices: ServiceWrapper[] = [];
  public serviceFilter: string = '';
  public noServices: boolean;
  public isServiceProviderRefsFound: boolean = false;
  public isNewOrganization: boolean = false;
  private originalServices: ServiceWrapper[] = [];

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private organizationApiService: OrganizationApiService,
              private utilService: UtilService) { }

  public ngOnChanges(changes: SimpleChanges): void {
    if (!changes.organization && this.organization && changes.editServices && changes.editServices.currentValue) {
      this.resetServices(this.organization);
    }

    if (changes.organization && changes.organization.currentValue !== changes.organization.previousValue) {
      this.isNewOrganization = this.organization.id === null || this.organization.id === '';
      if (this.isNewOrganization) {
        // reset all selected services to false
        this.resetServices();
      } else {
        // displays selected services when the user selects an organization in edit mode
        this.resetServices(this.organization);
      }
    }

    if (changes.resetToOriginalServices && changes.resetToOriginalServices.currentValue) {
      this.loadSelectedServiceProviders(this.originalServices);
    }
  }

  public ngOnInit() {
    this.loadData();
  }

  private loadData() {
    this.organizationApiService.getServiceProviders()
      .pipe(takeUntil(this.destroy$))
      .subscribe(services => {
        if (!this.utilService.isArrayNullOrEmpty(this.organization.serviceProviderRefs)){
          this.isServiceProviderRefsFound = true;
        }

        this.allWrappedServices = (this.utilService.sortByName(services, 'name') as ServiceProviderRef[]).map(service => {
          return {
            selected: false,
            serviceProviderRef: service
          };
        });
        this.showAllServices();
      });
  }

  public showSelectedServices(): void {
    this.isShowAllSelectedServices = false;
  }

  public showAllServices(): void {
    this.isShowAllSelectedServices = true;
  }

  public getServices(): ServiceWrapper[] {
    let services: ServiceWrapper[];
    if (this.isShowAllSelectedServices) {
      services = this.allWrappedServices;
    } else {
      services = this.allWrappedServices.filter(serviceWrapper => serviceWrapper.selected);
    }

    if (this.serviceFilter) {
      return this.getFilteredServices(services);
    } else {
      this.noServices = services.length === 0;
      return services;
    }
  }

  private getFilteredServices(services: ServiceWrapper[]): ServiceWrapper[] {
    const filteredServices = services.filter(serviceWrapper =>
      serviceWrapper.serviceProviderRef.name.toUpperCase().includes(this.serviceFilter.toUpperCase()));
    this.noServices = filteredServices.length === 0;
    return filteredServices;
  }

  public trackByServiceId(index: number, serviceWrapper: ServiceWrapper): string {
    return serviceWrapper.serviceProviderRef.id;
  }

  public onValueChange($event: boolean) {
    this.loadSelectedServiceProviders(this.allWrappedServices);
  }

  private loadSelectedServiceProviders(wrappedService: ServiceWrapper[]) {
    this.organization.serviceProviderRefs =  wrappedService
      .filter(wrappedService => wrappedService.selected)
      .map(wrappedService => wrappedService.serviceProviderRef);
  }

  // reset selected services
  private resetServices(organization?: Organization) {
    // set all to false
    this.allWrappedServices.map(service => service.selected = false);

    // set services based on organization service providers
    if (organization) {
      organization.serviceProviderRefs.forEach(service => {
        const serviceFound = this.allWrappedServices.find(wrappedService => wrappedService.serviceProviderRef.id === service.id);
        if (serviceFound) {
          serviceFound.selected = true;
        }
      });
    }

    // In case we need to revert
    this.originalServices = cloneDeep(this.allWrappedServices);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
