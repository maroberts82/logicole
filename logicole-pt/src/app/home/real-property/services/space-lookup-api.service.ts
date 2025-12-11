import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiService} from '../../../services/api.service';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AttributeTypeRef} from '../space/models/attribute-type-ref.model';
import {HazardTypeRef} from '../space/models/hazard-type-ref.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {SpaceCodeRef} from '../space/models/space-code-ref.model';
import {RoomNameRef} from '../space/models/room-name-ref.model';
import {SpaceType} from '../space/models/space-type.model';
import {ZoneType} from '../space/models/zone-type.model';
import {ZoneTypeRef} from '../space/models/zone-type-ref.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceLookupApiService extends ApiService {

  private serviceName: string = 'SpaceLookupApiService';

  constructor(private datePipe: DmlesDatePipe,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SPACE_LOOKUP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAttributeTypeById(id: string): Observable<AttributeTypeRef> {
    return this.get('getAttributeTypeById?id=' + id);
  }

  public getAttributeTypeByType(type: string): Observable<AttributeTypeRef[]> {
    return this.get('getAttributeTypeByType?type=' + type);
  }

  public getAttributeTypeList(): Observable<string[]> {
    return this.get('getAttributeTypeList');
  }

  public getAttributeTypeRefs(): Observable<AttributeTypeRef[]> {
    return this.get('getAllAttributeType');
  }

  public getCleaningRequirementRefs(): Observable<CleaningRequirementRef[]> {
    return this.get('getAllCleaningRequirement');
  }

  public getHazardTypeRefs(): Observable<HazardTypeRef[]> {
    return this.get('getAllHazardType');
  }

  public getAllPhoneClass(): Observable<string[]> {
    return this.get('getAllPhoneClass');
  }

  public getRoomCodeRefs(): Observable<SpaceCodeRef[]> {
    return this.get('getAllRoomCode');
  }

  public getRoomNameRefs(): Observable<RoomNameRef[]> {
    return this.get('getAllRoomName');
  }

  public getRoomTypes(): Observable<SpaceType[]> {
    return this.get('getAllRoomType');
  }

  public getRoomTypeById(id: string): Observable<SpaceType> {
    return this.get('getRoomTypeById?id=' + id);
  }

  public getRoomTypeBySubtypeCode(subtypeCode: string): Observable<SpaceType> {
    return this.get('getRoomTypeBySubtypeCode?subtypeCode=' + subtypeCode);
  }

  public getSpaceMeasurementUnits(): Observable<string[]> {
    return this.get('getAllSpaceMeasurementUnits');
  }

  public getAllSpaceFillPatterns(): Observable<string[]> {
    return this.get('getAllSpaceFillPatterns');
  }

  public getAllZoneType(): Observable<ZoneType[]> {
    return this.get('getAllZoneType');
  }

  public getZoneTypeById(id: string): Observable<ZoneTypeRef> {
    return this.get('getZoneTypeById?id=' + id);
  }
}
