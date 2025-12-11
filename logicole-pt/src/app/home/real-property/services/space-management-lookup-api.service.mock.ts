import {Observable, of} from 'rxjs';
import {CleaningRequirement} from '../reference-data/space-management-lookup/models/cleaning-requirement.model';
import {SpaceHazardType} from '../reference-data/space-management-lookup/models/space-hazard-type.model';
import {SpaceType} from '../reference-data/space-management-lookup/models/space-type.model';
import {ZoneType} from '../reference-data/space-management-lookup/models/zone-type.model';
import {AttributeType} from '../reference-data/space-management-lookup/models/attribute-type.model';
import {SpaceCode} from '../space/models/space-code.model';

export class SpaceManagementLookupApiServiceMock {

  constructor() {
  }

  public getAllCleaningRequirements(): Observable<Array<CleaningRequirement>> {
    return of([new CleaningRequirement()]);
  }

  public saveCleaningType(lookup: CleaningRequirement): Observable<CleaningRequirement> {
    return of(new CleaningRequirement());
  }

  public getAllSpaceHazardTypes(): Observable<Array<SpaceHazardType>> {
    return of([new SpaceHazardType()]);
  }

  public saveSpaceHazardType(lookup: SpaceHazardType): Observable<SpaceHazardType> {
    return of(new SpaceHazardType());
  }

  public getAllRoomTypes(): Observable<Array<SpaceType>> {
    return of([new SpaceType()]);
  }

  public saveSpaceType(lookup: SpaceType): Observable<SpaceType> {
    return of(new SpaceType());
  }

  public getAllZoneTypes(): Observable<Array<ZoneType>> {
    return of([new ZoneType()]);
  }

  public saveZoneType(lookup: ZoneType): Observable<ZoneType> {
    return of(new ZoneType());
  }

  public getAllAttributeType(): Observable<Array<AttributeType>> {
    return of([new AttributeType()]);
  }

  public saveAttributeType(attributeType: AttributeType): Observable<AttributeType> {
    return of(new AttributeType());
  }

  public getSpaceCodes(): Observable<Array<SpaceCode>> {
    return of([new SpaceCode()]);
  }
}
