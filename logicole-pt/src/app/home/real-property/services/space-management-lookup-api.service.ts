import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {ApiService} from '../../../services/api.service';
import {CleaningRequirement} from '../reference-data/space-management-lookup/models/cleaning-requirement.model';
import {SpaceHazardType} from '../reference-data/space-management-lookup/models/space-hazard-type.model';
import {ZoneType} from '../reference-data/space-management-lookup/models/zone-type.model';
import {SpaceType} from '../reference-data/space-management-lookup/models/space-type.model';
import {AttributeType} from '../reference-data/space-management-lookup/models/attribute-type.model';
import {SpaceCode} from '../space/models/space-code.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceManagementLookupApiService extends ApiService {
  private serviceName: String = 'Space Management Lookup API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SPACE_LOOKUP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public addCleaningRequirement(cleaningRequirement: CleaningRequirement): Observable<CleaningRequirement> {
    return this.post('createNewCleaningRequirement', cleaningRequirement);
  }

  public saveCleaningType(lookup: CleaningRequirement): Observable<CleaningRequirement> {
    return this.post('saveCleaningRequirement', lookup);
  }

  public deleteCleaningRequirement(lookup: CleaningRequirement) {
    return this.get(`deleteCleaningRequirement?id=${lookup.id}`);
  }

  public getAllCleaningRequirements(): Observable<CleaningRequirement[]> {
    return this.get('getAllCleaningRequirement');
  }

  public createNewRoomType(spaceType: SpaceType): Observable<SpaceType> {
    return this.post('createNewRoomType', spaceType);
  }

  public saveRoomTypeLookup(lookup: SpaceType): Observable<SpaceType> {
    return this.post('saveRoomType', lookup);
  }

  public deleteRoomType(spaceType: SpaceType) {
    return this.get(`deleteRoomType?id=${spaceType.id}`);
  }

  public getAllRoomTypes(): Observable<SpaceType[]> {
    return this.get('getAllRoomType');
  }

  public createNewSpaceHazardType(hazardType: SpaceHazardType): Observable<SpaceHazardType> {
    return this.post('createNewHazardType', hazardType);
  }

  public saveSpaceHazardType(lookup: SpaceHazardType): Observable<SpaceHazardType> {
    return this.post('saveHazardType', lookup);
  }

  public deleteSpaceHazardType(hazardType: SpaceHazardType) {
    return this.get(`deleteHazardType?id=${hazardType.id}`);
  }

  public getAllSpaceHazardTypes(): Observable<SpaceHazardType[]> {
    return this.get('getAllHazardType');
  }


  public createNewZoneType(zoneType: ZoneType): Observable<ZoneType> {
    return this.post('createNewZoneType', zoneType);
  }


  public getAllZoneTypes(): Observable<ZoneType[]> {
    return this.get('getAllZoneType');
  }

  public saveZoneType(lookup: ZoneType): Observable<ZoneType> {
    return this.post('saveZoneType', lookup);
  }

  public deleteZoneType(zoneType: ZoneType) {
    return this.get(`deleteZoneType?id=${zoneType.id}`);
  }

  public getAllAttributeType(): Observable<AttributeType[]> {
    return this.get('getAllAttributeType');
  }

  public createNewAttributeType(attributeType: AttributeType): Observable<AttributeType> {
    return this.post('createNewAttributeType', attributeType);
  }

  public saveAttributeType(attributeType: AttributeType): Observable<AttributeType> {
    return this.post('saveAttributeType', attributeType);
  }

  public  deleteAttributeType(attributeType: AttributeType) {
    return this.get(`deleteAttributeType?id=${attributeType.id}`);
  }

  public getSpaceCodes(): Observable<SpaceCode[]> {
    return this.get('getSpaceCodes');
  }

}
