import {LoggerService, NotificationService} from '@lc-services/*';
import {Injectable} from '@angular/core';
import {SpaceLookupApiService} from './space-lookup-api.service';
import {Observable} from 'rxjs';
import {AttributeTypeRef} from '../space/models/attribute-type-ref.model';
import {HazardTypeRef} from '../space/models/hazard-type-ref.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {RoomNameRef} from '../space/models/room-name-ref.model';
import {SpaceCodeRef} from '../space/models/space-code-ref.model';
import {SpaceType} from '../space/models/space-type.model';
import {ZoneType} from '../space/models/zone-type.model';
import {ZoneTypeRef} from '../space/models/zone-type-ref.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceLookupService {

  private serviceName: string = 'Space Lookup Service';

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private spaceLookupApiService: SpaceLookupApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAttributeTypeById(id: string): Observable<AttributeTypeRef> {
    return this.spaceLookupApiService.getAttributeTypeById(id);
  }

  public getAttributeTypeByType(type: string): Observable<AttributeTypeRef[]> {
    return this.spaceLookupApiService.getAttributeTypeByType(type);
  }

  public getAttributeTypeList(): Observable<string[]> {
    return this.spaceLookupApiService.getAttributeTypeList();
  }

  public getAttributeTypeRefs(): Observable<AttributeTypeRef[]> {
    return this.spaceLookupApiService.getAttributeTypeRefs();
  }

  public getCleaningRequirementRefs(): Observable<CleaningRequirementRef[]> {
    return this.spaceLookupApiService.getCleaningRequirementRefs();
  }

  public getHazardTypeRefs(): Observable<HazardTypeRef[]> {
    return this.spaceLookupApiService.getHazardTypeRefs();
  }

  public getAllPhoneClass(): Observable<string[]> {
    return this.spaceLookupApiService.getAllPhoneClass();
  }

  public getRoomCodeRefs(): Observable<SpaceCodeRef[]> {
    return this.spaceLookupApiService.getRoomCodeRefs();
  }

  public getRoomNameRefs(): Observable<RoomNameRef[]> {
    return this.spaceLookupApiService.getRoomNameRefs();
  }

  public getRoomTypes(): Observable<SpaceType[]> {
    return this.spaceLookupApiService.getRoomTypes();
  }

  public getRoomTypeById(id: string): Observable<SpaceType> {
    return this.spaceLookupApiService.getRoomTypeById(id);
  }

  public getRoomTypeBySubtypeCode(subtypeCode: string): Observable<SpaceType> {
    return this.spaceLookupApiService.getRoomTypeBySubtypeCode(subtypeCode);
  }

  public getSpaceMeasurementUnits(): Observable<string[]> {
    return this.spaceLookupApiService.getSpaceMeasurementUnits();
  }

  public getAllZoneType(): Observable<ZoneType[]> {
    return this.spaceLookupApiService.getAllZoneType();
  }

  public getZoneTypeById(id: string): Observable<ZoneTypeRef> {
    return this.spaceLookupApiService.getZoneTypeById(id);
  }
}
