import {Observable, of} from 'rxjs';
import {AttributeTypeRef} from '../space/models/attribute-type-ref.model';
import {HazardTypeRef} from '../space/models/hazard-type-ref.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {RoomNameRef} from '../space/models/room-name-ref.model';
import {SpaceCodeRef} from '../space/models/space-code-ref.model';
import {SpaceType} from '../space/models/space-type.model';
import {ZoneType} from '../space/models/zone-type.model';
import {ZoneTypeRef} from '../space/models/zone-type-ref.model';

export class SpaceLookupApiServiceMock {

  constructor() {
  }

  public getAttributeTypeById(id: string): Observable<AttributeTypeRef> {
    return of(new AttributeTypeRef());
  }

  public getAttributeTypeByType(type: string): Observable<AttributeTypeRef[]> {
    return of([new AttributeTypeRef()]);
  }

  public getAttributeTypeList(): Observable<string[]> {
    return of(['one', 'two', 'three']);
  }

  public getAttributeTypeRefs(): Observable<AttributeTypeRef[]> {
    return of([new AttributeTypeRef()]);
  }

  public getCleaningRequirementRefs(): Observable<CleaningRequirementRef[]> {
    return of([new CleaningRequirementRef()]);
  }

  public getHazardTypeRefs(): Observable<HazardTypeRef[]> {
    return of([new HazardTypeRef()]);
  }

  public getAllPhoneClass(): Observable<string[]> {
    return of();
  }

  public getRoomCodeRefs(): Observable<SpaceCodeRef[]> {
    return of([new SpaceCodeRef()]);
  }

  public getRoomNameRefs(): Observable<RoomNameRef[]> {
    return of([new RoomNameRef()]);
  }

  public getRoomTypes(): Observable<SpaceType[]> {
    return of([new SpaceType()]);
  }

  public getRoomTypeById(id: string): Observable<SpaceType> {
    return of(new SpaceType());
  }

  public getRoomTypeBySubtypeCode(subtypeCode: string): Observable<SpaceType> {
    return of(new SpaceType());
  }

  public getSpaceMeasurementUnits(): Observable<string[]> {
    return of();
  }

  public getAllSpaceFillPatterns(): Observable<string[]> {
    return of();
  }

  public getAllZoneType(): Observable<ZoneType[]> {
    return of([new ZoneType()]);
  }

  public getZoneTypeById(id: string): Observable<ZoneTypeRef> {
    return of(new ZoneTypeRef());
  }
}
