import { Injectable } from '@angular/core';
import {Observable} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {SpaceManagementLookupApiService} from './space-management-lookup-api.service';
import {CleaningRequirement} from '../reference-data/space-management-lookup/models/cleaning-requirement.model';
import {SpaceHazardType} from '../reference-data/space-management-lookup/models/space-hazard-type.model';
import {ZoneType} from '../reference-data/space-management-lookup/models/zone-type.model';
import {SpaceType} from '../reference-data/space-management-lookup/models/space-type.model';
import {AttributeType} from '../reference-data/space-management-lookup/models/attribute-type.model';
import {SpaceCode} from '../space/models/space-code.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceManagementLookupService {
  private serviceName: string = 'Space Management Lookup Service';

  public listOfSpaceCodes: SpaceCode[] = [];
  public spaceCodeOptions: Array<any> = [];
  public loadingSpaceCodes: boolean;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private spaceManagementLookupApiService: SpaceManagementLookupApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
    this.loadSpaceCodes();
  }

  public addCleaningRequirement(cleaningRequirement: CleaningRequirement): Observable<CleaningRequirement> {
    return this.spaceManagementLookupApiService.addCleaningRequirement(cleaningRequirement);
  }

  public saveCleaningRequirement(lookup: CleaningRequirement): Observable<CleaningRequirement> {
    return this.spaceManagementLookupApiService.saveCleaningType(lookup);
  }

  public deleteCleaningRequirement(cleaningRequirement: CleaningRequirement) {
    return this.spaceManagementLookupApiService.deleteCleaningRequirement(cleaningRequirement);
  }

  public getAllCleaningRequirements(): Observable<CleaningRequirement[]> {
    return this.spaceManagementLookupApiService.getAllCleaningRequirements();
  }

  public createNewRoomType(spaceType: SpaceType): Observable<SpaceType> {
    return this.spaceManagementLookupApiService.createNewRoomType(spaceType);
  }

  public deleteRoomType(spaceType: SpaceType): Observable<SpaceType> {
    return this.spaceManagementLookupApiService.deleteRoomType(spaceType);
  }

  public createNewSpaceHazardType(hazardType: SpaceHazardType): Observable<SpaceHazardType> {
    return this.spaceManagementLookupApiService.createNewSpaceHazardType(hazardType);
  }

  public saveSpaceHazardType(lookup: SpaceHazardType): Observable<SpaceHazardType> {
    return this.spaceManagementLookupApiService.saveSpaceHazardType(lookup);
  }

  public deleteSpaceHazardType(hazardType: SpaceHazardType) {
    return this.spaceManagementLookupApiService.deleteSpaceHazardType(hazardType);
  }

  public getAllSpaceHazardTypes(): Observable<SpaceHazardType[]> {
    return this.spaceManagementLookupApiService.getAllSpaceHazardTypes();
  }


  public getAllRoomTypes(): Observable<SpaceType[]> {
    return this.spaceManagementLookupApiService.getAllRoomTypes();
  }

  public saveRoomType(lookup: SpaceType): Observable<SpaceType> {
    return this.spaceManagementLookupApiService.saveRoomTypeLookup(lookup);
  }

  public createNewZoneType(zoneType: ZoneType): Observable<ZoneType> {
    return this.spaceManagementLookupApiService.createNewZoneType(zoneType);
  }

  public saveZoneType(lookup: ZoneType): Observable<ZoneType> {
    return this.spaceManagementLookupApiService.saveZoneType(lookup);
  }

  public deleteZoneType(zoneType: ZoneType) {
    return this.spaceManagementLookupApiService.deleteZoneType(zoneType);
  }

  public getAllZoneTypes(): Observable<ZoneType[]> {
    return this.spaceManagementLookupApiService.getAllZoneTypes();
  }

  public createNewAttributeType(attributeType: AttributeType): Observable<AttributeType> {
    return this.spaceManagementLookupApiService.createNewAttributeType(attributeType);
  }

  public saveAttributeType(attributeType: AttributeType): Observable<AttributeType> {
    return this.spaceManagementLookupApiService.saveAttributeType(attributeType);
  }

  public getAllAttributeType(): Observable<AttributeType[]> {
    return this.spaceManagementLookupApiService.getAllAttributeType();
  }

  public deleteAttributeType(attributeType: AttributeType) {
    return this.spaceManagementLookupApiService.deleteAttributeType(attributeType);
  }

  public getSpaceCodes(): Observable<SpaceCode[]> {
    return this.spaceManagementLookupApiService.getSpaceCodes();
  }

    public loadSpaceCodes() {
      if (this.listOfSpaceCodes.length === 0) {
         this.loadingSpaceCodes = true;
         this.getSpaceCodes().subscribe((codes: SpaceCode[]) => {
           if (codes) {
             this.listOfSpaceCodes = this.removeDuplicateSpaceCodes(codes);
             this.spaceCodeOptions = this.listOfSpaceCodes.map( code => {
               return {
                 description: code.description,
                 code: code.code
               };
             });
             this.loadingSpaceCodes = false;
           }
         });
      }
    }

    public removeDuplicateSpaceCodes(spaceCode: SpaceCode[]): SpaceCode[] {
      const returnedSpaceCode: SpaceCode[] = [];
      const existingSpaceCodes: Array<string> = [];
      for ( let i = 0; i < spaceCode.length; i++) {
        const indexedSpaceCode: string = spaceCode[i].code;
        if (existingSpaceCodes.indexOf(indexedSpaceCode) === -1) {
          existingSpaceCodes.push(indexedSpaceCode);
          returnedSpaceCode.push(spaceCode[i]);
        }
      }
      return returnedSpaceCode;
    }



}
