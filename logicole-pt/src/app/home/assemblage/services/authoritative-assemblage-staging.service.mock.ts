import {Observable, of} from 'rxjs';
import {AuthoritativeAssemblage} from '../models/authoritative-assemblage.model';

export class AuthoritativeAssemblageStagingServiceMock {
  public selectedAuthoritativeAssemblage: AuthoritativeAssemblage;

  constructor() {
    this.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage({
      id: '123',
      type: 'Standard',
      description: 'description',
      identifier: '1234',
      increment: '1',
      buildControlNumber: '123',
      stockNumber: '123',
      subAssemblage: '0',
      associatedOrganization: 'DF'
    } as AuthoritativeAssemblage);
  }

  public addAuthoritativeAssemblageToStage(): Observable<AuthoritativeAssemblage> {
    return of (new AuthoritativeAssemblage);
  }

  public loadAssociatedOrganizationDescriptions() {
  }
}
