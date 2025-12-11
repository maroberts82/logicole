import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiService} from 'app/services/api.service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from 'app/services/loader.service';
import {Injectable} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {COBieImportStatus} from '../cobie/models/cobie-import-status.model';
import {Observable} from 'rxjs';
import {SearchInput} from '../../../models/search-input.model';
import {COBieFileImport} from '../cobie/models/cobie-file-import.model';
import {SearchResult} from '../../../models/search-result.model';
import {COBieFacilityImport} from '../cobie/models/cobie-facility-import.model';
import {COBieTypeImport} from '../cobie/models/cobie-type-import.model';
import {COBieComponentImport} from '../cobie/models/cobie-component-import.model';
import {COBieExportStatus} from '../cobie/models/cobie-export-status.model';
import {COBieFileExport} from '../cobie/models/cobie-file-export.model';
import {COBieSpaceImportSummary} from '../cobie/models/cobie-space-import-summary.model';
import {COBieEquipmentImport} from '../cobie/models/cobie-equipment-import.model';
import {COBieFloorImportSummary} from '../cobie/models/cobie-floor-import-summary.model';
import {COBieZoneImportSummary} from '../cobie/models/cobie-zone-import-summary.model';
import {COBieContactImportSummary} from '../cobie/models/cobie-contact-import-summary.model';
import {FacilitySystem} from '../../asset/classification/nomenclature/models/facility-system.model';
import {FacilitySubsystem} from '../../asset/classification/nomenclature/models/facility-subsystem.model';
import {AssemblyCategory} from '../../asset/classification/nomenclature/models/assembly-category.model';
import {NomenclatureDetail} from '../../asset/classification/nomenclature/models/nomenclature-detail.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {Room} from '../space/models/space.model';
import {COBieAttributeImport} from '../cobie/models/cobie-attribute-import.model';
import {COBieEquipmentImportIds} from '../cobie/models/cobie-equipment-import-ids.model';

@Injectable({
  providedIn: 'root'
})
export class COBieApiService extends ApiService {

  public serviceName: string = 'COBie Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.COBIE_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public downloadCOBieFile(fileId: string): Observable<any> {
    return this.getArrayBuffer('downloadCOBieFile?fileId=' + fileId);
  }

  public importCOBieFile(facilityId: string, importFile: Attachment): Observable<COBieImportStatus> {
    return this.post('importCOBieFile?facilityId=' + facilityId, importFile);
  }

  public exportCOBieFile(exportTemplateOnly: boolean, facilityId: string): Observable<COBieExportStatus> {
    return this.get('exportCOBieFile?exportTemplateOnly=' + exportTemplateOnly +
      '&facilityId=' + facilityId);
  }

  public getMaxCOBieImportAttachmentSize(): Observable<number> {
    return this.get('getMaxCOBieImportAttachmentSize');
  }

  public getCOBieFileImportSearchResults(searchInput: SearchInput): Observable<SearchResult<COBieFileImport>> {
    return this.post('getCOBieFileImportSearchResults', searchInput);
  }

  public getCOBieFileExportSearchResults(searchInput: SearchInput): Observable<SearchResult<COBieFileExport>> {
    return this.post('getCOBieFileExportSearchResults', searchInput);
  }

  public deleteCOBieImportFile(id: string): Observable<boolean> {
    return this.get('deleteCOBieImportFile?id=' + id);
  }

  public deleteCOBieExportFile(id: string): Observable<boolean> {
    return this.get('deleteCOBieExportFile?id=' + id);
  }

  // Contact
  public getCOBieContactImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieContactImportSummary>> {
    return this.get('getCOBieContactImportSummariesByFileImportId?fileImportId=' + fileImportId);
  }

  public processCOBieContactImports(cobieContactImportIds: Array<string>): Observable<number> {
    return this.post('processCOBieContactImports', cobieContactImportIds);
  }

  public saveCOBieContactImportSummary(cobieContactImport: COBieContactImportSummary): Observable<void> {
    return this.post('saveCOBieContactImportSummary', cobieContactImport);
  }

  public deleteCOBieContactImports(cobieContactImportIds: Array<String>): Observable<void> {
    return this.post('deleteCOBieContactImports', cobieContactImportIds);
  }

  public getBusinessContactTypes(): Observable<Array<string>> {
    return this.get('getBusinessContactTypes');
  }

  // Facility
  public getCOBieFacilityImportsByFileImportId(fileImportId: string): Observable<Array<COBieFacilityImport>> {
    return this.get('getCOBieFacilityImportsByFileImportId?fileImportId=' + fileImportId);
  }

  // Floor
  public getCOBieFloorImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieFloorImportSummary>> {
    return this.get('getCOBieFloorImportSummariesByFileImportId?fileImportId=' + fileImportId);
  }

  public processCOBieFloorImports(cobieFloorImportIds: Array<string>): Observable<number> {
    return this.post('processCOBieFloorImports', cobieFloorImportIds);
  }

  public saveCOBieFloorImportSummary(cobieFloorImport: COBieFloorImportSummary): Observable<void> {
    return this.post('saveCOBieFloorImportSummary', cobieFloorImport);
  }

  public deleteCOBieFloorImports(cobieFloorImportIds: Array<String>): Observable<void> {
    return this.post('deleteCOBieFloorImports', cobieFloorImportIds);
  }

  public findDuplicateCOBieFloorImportsByFileImportId(fileImportId: string): Observable<void> {
    return this.get('findDuplicateCOBieFloorImportsByFileImportId?fileImportId=' + fileImportId);
  }

  // Space
  public getCOBieSpaceImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieSpaceImportSummary>> {
    return this.get('getCOBieSpaceImportSummariesByFileImportId?fileImportId=' + fileImportId);
  }

  public processCOBieSpaceImports(cobieSpaceImportIds: Array<string>): Observable<number> {
    return this.post('processCOBieSpaceImports', cobieSpaceImportIds);
  }

  public saveCOBieSpaceImportSummary(cobieSpaceImport: COBieSpaceImportSummary): Observable<void> {
    return this.post('saveCOBieSpaceImportSummary', cobieSpaceImport);
  }

  public deleteCOBieSpaceImports(cobieSpaceImportIds: Array<String>): Observable<void> {
    return this.post('deleteCOBieSpaceImports', cobieSpaceImportIds);
  }

  public findDuplicateCOBieSpaceImportsByFileImportId(fileImportId: string): Observable<void> {
    return this.get('findDuplicateCOBieSpaceImportsByFileImportId?fileImportId=' + fileImportId);
  }

  // Zone
  public getCOBieZoneImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieZoneImportSummary>> {
    return this.get('getCOBieZoneImportSummariesByFileImportId?fileImportId=' + fileImportId);
  }

  public processCOBieZoneImports(cobieZoneImportIds: Array<string>): Observable<number> {
    return this.post('processCOBieZoneImports', cobieZoneImportIds);
  }

  public saveCOBieZoneImportSummary(cobieZoneImport: COBieZoneImportSummary): Observable<void> {
    return this.post('saveCOBieZoneImportSummary', cobieZoneImport);
  }

  public deleteCOBieZoneImports(cobieZoneImportIds: Array<String>): Observable<void> {
    return this.post('deleteCOBieZoneImports', cobieZoneImportIds);
  }

  public findDuplicateCOBieZoneImportsByFileImportId(fileImportId: string): Observable<void> {
    return this.get('findDuplicateCOBieZoneImportsByFileImportId?fileImportId=' + fileImportId);
  }

  // Type
  public getCOBieTypeImportsByFileImportId(fileImportId: string): Observable<Array<COBieTypeImport>> {
    return this.get('getCOBieTypeImportsByFileImportId?fileImportId=' + fileImportId);
  }

  // Component
  public getCOBieComponentImportsByFileImportId(fileImportId: string): Observable<Array<COBieComponentImport>> {
    return this.get('getCOBieComponentImportsByFileImportId?fileImportId=' + fileImportId);
  }

  // Equipment (Component + Type)
  public getCOBieEquipmentImportsByFileImportId(fileImportId: string): Observable<Array<COBieEquipmentImport>> {
    return this.get('getCOBieEquipmentImportsByFileImportId?fileImportId=' + fileImportId);
  }

  public processCOBieEquipmentImports(cobieEquipmentImportIds: Array<COBieEquipmentImportIds>): Observable<number> {
    return this.post('processCOBieEquipmentImports', cobieEquipmentImportIds);
  }

  public saveCOBieEquipmentImport(cobieEquipmentImport: COBieEquipmentImport): Observable<void> {
    return this.post('saveCOBieEquipmentImport', cobieEquipmentImport);
  }

  public deleteCOBieEquipmentImports(cobieEquipmentImportIds: Array<COBieEquipmentImportIds>): Observable<void> {
    return this.post('deleteCOBieEquipmentImports', cobieEquipmentImportIds);
  }

  public findDuplicateCOBieEquipmentImportsByFileImportId(fileImportId: string): Observable<void> {
    return this.get('findDuplicateCOBieEquipmentImportsByFileImportId?fileImportId=' + fileImportId);
  }

  public getRoomsByFacilityId(facilityId: string): Observable<Room[]> {
    return this.get('getRoomsByFacilityId?facilityId=' + facilityId);
  }

  public getAllRPEBusinessContacts(): Observable<Array<BusinessContactRef>> {
    return this.get('getAllRPEBusinessContacts');
  }

  public getBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return this.get('getBusinessContactRefs?isActive=' + isActive);
  }

  public getAllActiveFacilitySystems(): Observable<Array<FacilitySystem>> {
    return this.get('getAllActiveFacilitySystems');
  }

  public getFacilitySubsystemForFacilitySystem(facilitySystemCode: string): Observable<Array<FacilitySubsystem>> {
    return this.get('getFacilitySubsystemForFacilitySystem?facilitySystemCode=' + facilitySystemCode);
  }

  public getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode: string): Observable<Array<AssemblyCategory>> {
    return this.get('getAssemblyCategoriesForFacilitySubsystem?facilitySubsystemCode=' + facilitySubsystemCode);
  }

  public getNomenclaturesByCode(code: string): Observable<Array<NomenclatureDetail>> {
    return this.get('getNomenclaturesByCode?code=' + code);
  }

  // Attribute
  public getCOBieAttributeImportsByFileImportId(fileImportId: string): Observable<Array<COBieAttributeImport>> {
    return this.get('getCOBieAttributeImportsByFileImportId?fileImportId=' + fileImportId);
  }

  public processCOBieAttributeImports(cobieAttributeImportIds: Array<string>): Observable<number> {
    return this.post('processCOBieAttributeImports', cobieAttributeImportIds);
  }

  public saveCOBieAttributeImport(cobieAttributeImport: COBieAttributeImport): Observable<void> {
    return this.post('saveCOBieAttributeImport', cobieAttributeImport);
  }

  public deleteCOBieAttributeImports(cobieAttributeImportIds: Array<string>): Observable<void> {
    return this.post('deleteCOBieAttributeImports', cobieAttributeImportIds);
  }

  public findDuplicateCOBieAttributeImportsByFileImportId(fileImportId: string): Observable<void> {
    return this.get('findDuplicateCOBieAttributeImportsByFileImportId?fileImportId=' + fileImportId);
  }

  public getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return this.get('getRPEManufacturerNames');
  }
}

