import {Injectable} from '@angular/core';
import {AuthoritativeAssemblage} from '../models/authoritative-assemblage.model';
import {Observable, Subject} from 'rxjs';
import {AuthoritativeAssemblageStagingApiService} from './authoritative-assemblage-staging-api.service';
import {AuthoritativeAssemblageProduct} from '../models/authoritative-assemblage-product.model';
import {TextValue} from '../../../models/text-value.model';
import {AssociatedOrganization} from '../models/associated-organization.model';
import {takeUntil, tap} from 'rxjs/operators';
import {AssemblageLookupApiService} from './assemblage-lookup-api.service';
import {UtilService} from '../../../services/util.service';
import {OrganizationRef} from '@lc-app-models';

@Injectable({
  providedIn: 'root'
})
export class AuthoritativeAssemblageStagingService {

  public selectedAuthoritativeAssemblage: AuthoritativeAssemblage = new AuthoritativeAssemblage();
  public allAuthoritativeAssemblageSearchSummaries: Array<AuthoritativeAssemblage> = [];
  public displayedAssemblageSearchSummaries: Array<AuthoritativeAssemblage> = [];
  public loadingAssociatedOrganization: boolean = false;
  public associatedOrganizationOptions: TextValue[] = [];
  public associatedOrganizations: AssociatedOrganization[];
  public associatedOrganizationsLookupMap: Map<String, String> = new Map<String, String>();
  public loadingPublicUnits: boolean = false;
  public pilotUnitOrganizationRef: OrganizationRef[];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    public authoritativeAssemblageStagingApi: AuthoritativeAssemblageStagingApiService,
    private utilService: UtilService,
    private assemblageLookupApiService: AssemblageLookupApiService,
  ) { }

  public saveAuthoritativeAssemblageToStage(authoritativeAssemblage: AuthoritativeAssemblage, items: Array<AuthoritativeAssemblageProduct>): Observable<AuthoritativeAssemblage> {
    return this.authoritativeAssemblageStagingApi.saveAuthoritativeAssemblageToStage(authoritativeAssemblage, items);
  }

  public loadAssociatedOrganizationData() {
    this.loadingAssociatedOrganization = true;
    this.assemblageLookupApiService.getAssociatedOrganizationRefs()
      .pipe(tap(() => this.loadingAssociatedOrganization = false),
        takeUntil(this.destroy$))
      .subscribe((associatedOrganization: Array<AssociatedOrganization>) => {
        if (associatedOrganization) {
          this.associatedOrganizations = this.utilService.sortByName(associatedOrganization, 'code');
          this.associatedOrganizationOptions = this.associatedOrganizations.map(type => {
            return {
              text: type.code.concat(' - ').concat(type.name),
              value: type.code
            };
          });
        }
      });
  }

  public loadAssociatedOrganizationDescriptions() {
    this.assemblageLookupApiService.getAssociatedOrganizationRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe((associatedOrganizations: Array<AssociatedOrganization>) => {
        associatedOrganizations.map(type => {
          this.associatedOrganizationsLookupMap.set(type.code, type.code + ' - ' + type.name);
        });
      });
  }

  public loadPilotUnits() {
    this.loadingPublicUnits = true;
    this.assemblageLookupApiService.getOrganizationRefByAgencyAndType('Site')
      .pipe(tap(() => this.loadingPublicUnits = false),
        takeUntil(this.destroy$))
      .subscribe((publicUnitsOrganizationRefs) => {
        this.pilotUnitOrganizationRef = this.utilService.sortByName(publicUnitsOrganizationRefs, 'name')
          .map(ref => this.mapPilotUnitDisplayText(ref));
      });
  }

  public mapPilotUnitDisplayText(ref: OrganizationRef) {
    return {
      ...ref,
      displayText: `${ref.name}`
    };
  }
}
