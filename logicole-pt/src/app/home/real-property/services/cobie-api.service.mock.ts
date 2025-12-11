import {Attachment} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {COBieImportStatus} from '../cobie/models/cobie-import-status.model';
import {SearchInput} from '../../../models/search-input.model';
import {SearchResult} from '../../../models/search-result.model';
import {COBieFileImport} from '../cobie/models/cobie-file-import.model';
import {COBieFacilityImport} from '../cobie/models/cobie-facility-import.model';
import {COBieTypeImport} from '../cobie/models/cobie-type-import.model';
import {COBieComponentImport} from '../cobie/models/cobie-component-import.model';
import {COBieSpaceImportSummary} from '../cobie/models/cobie-space-import-summary.model';
import {COBieEquipmentImport} from '../cobie/models/cobie-equipment-import.model';
import {COBieFloorImportSummary} from '../cobie/models/cobie-floor-import-summary.model';
import {COBieZoneImportSummary} from '../cobie/models/cobie-zone-import-summary.model';
import {COBieContactImportSummary} from '../cobie/models/cobie-contact-import-summary.model';
import {COBieExportStatus} from '../cobie/models/cobie-export-status.model';
import {COBieFileExport} from '../cobie/models/cobie-file-export.model';
import {FacilitySystem} from '../../asset/classification/nomenclature/models/facility-system.model';
import {FacilitySubsystem} from '../../asset/classification/nomenclature/models/facility-subsystem.model';
import {AssemblyCategory} from '../../asset/classification/nomenclature/models/assembly-category.model';
import {NomenclatureDetail} from '../../asset/classification/nomenclature/models/nomenclature-detail.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {Room} from '../space/models/space.model';
import {COBieAttributeImport} from '../cobie/models/cobie-attribute-import.model';

export class COBieApiServiceMock {

  constructor() {
  }

  public downloadCOBieFile(fileId: string): Observable<any> {
    return of();
  }

  public importCOBieFile(facilityId: string, importFile: Attachment): Observable<COBieImportStatus> {
    return of(new COBieImportStatus());
  }

  public exportCOBieFile(exportTemplateOnly: boolean, facilityId: string): Observable<COBieExportStatus> {
    return of(new COBieExportStatus());
  }

  public getMaxCOBieImportAttachmentSize(): Observable<number> {
    return of(1);
  }

  public getCOBieFileImportSearchResults(searchInput: SearchInput): Observable<SearchResult<COBieFileImport>> {
    return of(new SearchResult());
  }

  public getCOBieFileExportSearchResults(searchInput: SearchInput): Observable<SearchResult<COBieFileExport>> {
    return of(new SearchResult());
  }

  public deleteCOBieImportFile(fileId: string): Observable<boolean> {
    return of(true);
  }

  public deleteCOBieExportFile(fileId: string): Observable<boolean> {
    return of(true);
  }

  // Contact
  public getCOBieContactImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieContactImportSummary>> {
    return of([]);
  }

  public processCOBieContactImportSummaries(cobieContactImports: Array<COBieContactImportSummary>): Observable<number> {
    return of(1);
  }

  public saveCOBieContactImportSummary(cobieContactImport: COBieContactImportSummary): Observable<void> {
    return;
  }

  public deleteCOBieContactImports(cobieContactImportIds: Array<String>): Observable<void> {
    return;
  }

  public getBusinessContactTypes(): Observable<Array<string>> {
    return of([]);
  }

  // Facility
  public getCOBieFacilityImportsByFileImportId(fileImportId: string): Observable<Array<COBieFacilityImport>> {
    return of([]);
  }

  // Floor
  public getCOBieFloorImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieFloorImportSummary>> {
    return of([]);
  }

  public processCOBieFloorImportSummaries(cobieFloorImports: Array<COBieFloorImportSummary>): Observable<number> {
    return of(1);
  }

  public saveCOBieFloorImportSummary(cobieFloorImport: COBieFloorImportSummary): Observable<void> {
    return;
  }

  public deleteCOBieFloorImports(cobieFloorImportIds: Array<String>): Observable<void> {
    return;
  }

  public findDuplicateCOBieFloorImportsByFileImportId(fileImportId: string): Observable<void> {
    return;
  }

  // Space
  public getCOBieSpaceImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieSpaceImportSummary>> {
    return of([]);
  }

  public processCOBieSpaceImportSummaries(cobieSpaceImports: Array<COBieSpaceImportSummary>): Observable<number> {
    return of(1);
  }

  public saveCOBieSpaceImportSummary(cobieSpaceImport: COBieSpaceImportSummary): Observable<void> {
    return;
  }

  public deleteCOBieSpaceImports(cobieSpaceImportIds: Array<String>): Observable<void> {
    return;
  }

  public findDuplicateCOBieSpaceImportsByFileImportId(fileImportId: string): Observable<void> {
    return;
  }

  // Zone
  public getCOBieZoneImportSummariesByFileImportId(fileImportId: string): Observable<Array<COBieZoneImportSummary>> {
    return of([]);
  }

  public processCOBieZoneImportSummaries(cobieZoneImports: Array<COBieZoneImportSummary>): Observable<number> {
    return of(1);
  }

  public saveCOBieZoneImportSummary(cobieZoneImport: COBieZoneImportSummary): Observable<void> {
    return;
  }

  public deleteCOBieZoneImports(cobieZoneImportIds: Array<String>): Observable<void> {
    return;
  }

  public findDuplicateCOBieZoneImportsByFileImportId(fileImportId: string): Observable<void> {
    return;
  }

  // Type
  public getCOBieTypeImportsByFileImportId(fileImportId: string): Observable<Array<COBieTypeImport>> {
    return of([]);
  }

  // Component
  public getCOBieComponentImportsByFileImportId(fileImportId: string): Observable<Array<COBieComponentImport>> {
    return of([]);
  }

  // Equipment (Component + Type)
  public getCOBieEquipmentImportsByFileImportId(fileImportId: string): Observable<Array<COBieEquipmentImport>> {
    return of([]);
  }

  public processCOBieEquipmentImports(cobieEquipmentImports: Array<COBieEquipmentImport>): Observable<number> {
    return of(1);
  }

  public saveCOBieEquipmentImport(cobieEquipmentImport: COBieEquipmentImport): Observable<void> {
    return;
  }

  public deleteCOBieEquipmentImports(cobieEquipmentImports: Array<COBieEquipmentImport>): Observable<void> {
    return;
  }

  public findDuplicateCOBieEquipmentImportsByFileImportId(fileImportId: string): Observable<void> {
    return;
  }

  public getRoomsByFacilityId(facilityId: string): Observable<Room[]> {
    return of([]);
  }

  public getAllRPEBusinessContacts(): Observable<Array<BusinessContactRef>> {
    return of([]);
  }

  public getBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return of([]);
  }

  public getAllActiveFacilitySystems(): Observable<Array<FacilitySystem>> {
    return of([]);
  }

  public getFacilitySubsystemForFacilitySystem(facilitySystemCode: string): Observable<Array<FacilitySubsystem>> {
    return of([]);
  }

  public getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode: string): Observable<Array<AssemblyCategory>> {
    return of([]);
  }

  public getNomenclaturesByCode(code: string): Observable<Array<NomenclatureDetail>> {
    return of([]);
  }

  // Attribute
  public getCOBieAttributeImportByFileImportId(fileImportId: string): Observable<Array<COBieAttributeImport>> {
    return of([]);
  }

  public processCOBieAttributeImports(cobieAttributeImports: Array<COBieAttributeImport>): Observable<number> {
    return of(1);
  }

  public saveCOBieAttributeImport(cobieAttributeImport: COBieAttributeImport): Observable<void> {
    return;
  }

  public deleteCOBieAttributeImports(cobieAttributeImports: Array<COBieAttributeImport>): Observable<void> {
    return;
  }

  public findDuplicateCOBieAttributeImportsByFileImportId(fileImportId: string): Observable<void> {
    return;
  }

  public getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return of([]);
  }
}
