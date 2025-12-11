import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs';
import {RoleRef, ServiceProvider} from '@lc-app-models';
import {tap} from 'rxjs/operators';

@Injectable()
export class RoleServiceApiService extends ApiService {

  private serviceName: string = 'Role Service API Service';

  public refreshServicesRequired: boolean = false;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ORG_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllServiceProviders(): Observable<ServiceProvider[]> {
    return this.get('getServiceProviders').pipe(
      tap(serviceProviders => {
        serviceProviders.forEach(serviceProvider => {
          serviceProvider.numberRolesFormatted = serviceProvider.consumer.roleRefs ? serviceProvider.consumer.roleRefs.length : 0;
        });
      })
    );
  }

  public getServiceProviderById(id: string): Observable<ServiceProvider> {
    return this.get('getServiceProviderById?id=' + id);
  }

  public getRoles(): Observable<RoleRef[]> {
    return this.get('getAllRolesAsRoleRef');
  }

  public checkDuplicateServiceProvider(name: string, id: string): Observable<boolean> {
    return this.get('checkDuplicateServiceProvider?name=' + name + '&id=' + id);
  }

  public saveServiceProvider(serviceProvider: ServiceProvider): Observable<ServiceProvider> {
    return this.post('saveProviderConsumer', serviceProvider);
  }

  public saveServiceProviderRoles(serviceProvider: ServiceProvider): Observable<ServiceProvider> {
    return this.post('saveServiceProviderRoles', serviceProvider);
  }

}

