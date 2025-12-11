import {Observable, of} from 'rxjs';
import {RoleRef, ServiceProvider} from '@lc-app-models';

export class RoleServiceApiServiceMock {

  constructor() {
  }

  public getAllServiceProviders(): Observable<ServiceProvider[]> {
    return of();
  }

  public getServiceProviderById(id: string): Observable<ServiceProvider> {
    return of();
  }

  public getRoles(): Observable<RoleRef[]> {
    return of();
  }

  public checkDuplicateServiceProvider(name: string, id: string): Observable<boolean> {
    return of();
  }

  public saveServiceProvider(serviceProvider: ServiceProvider): Observable<ServiceProvider> {
    return of();
  }

  public saveServiceProviderRoles(serviceProvider: ServiceProvider): Observable<ServiceProvider> {
    return of();
  }
}
