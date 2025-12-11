import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {Attachment, Note} from '@lc-app-models';
import {Resource} from '../models/resource.model';
import {MaintenanceProcedure} from '../models/maintenance-procedure.model';
import {Review} from '../models/review.model';
import {ToolMaterial} from '../models/tool-material.model';
import {MaintenanceProcedureRef} from '../models/maintenance-procedure-ref.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {MaintenanceProcedureSummary} from '../models/maintenance-procedure-summary.model';
import {FacilitySystemRef} from '../models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../models/assembly-category-ref.model';
import {FrequencyRef} from '../models/frequency-ref.model';
import {ProcedureType} from '../models/procedure-type.model';
import {ItemRecipient} from '../models/item-recipient.model';
import {RegulatoryComplianceAction} from '../models/regulatory-compliance-action.model';
import {RegulatoryComplianceCode} from '../models/regulatory-compliance-code.model';
import {RegulatoryComplianceSubject} from '../models/regulatory-compliance-subject.model';
import {SkillRef} from '../models/skill-ref.model';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {NomenclatureForDropdown} from '../../classification/nomenclature/models/nomenclature-for-dropdown.model';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceProceduresApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ASSET_MAINTENANCE_PROCEDURES_API, logger, http, authenticationService, loaderService);
  }

  public getProcedureCountByNomenclature(nomenclatureId: string): Observable<Number> {
    return this.get(`getProcedureCountByNomenclature?nomenclatureId=${nomenclatureId}`);
  }

  public getMaxPostSize(): Observable<number> {
    return this.get('getMaxUploadSize');
  }

  public getMaintenanceProcedures(searchInput: SearchInput): Observable<SearchResult<MaintenanceProcedureSummary>> {
    return this.post(`findMaintenanceProcedures`, searchInput);
  }

  public getMaintenanceProcedureById(id: string) {
    return this.get(`findById?id=${id}`, false);
  }

  public getMaintenanceProcedureByIds(procedureIds: string[]): Observable<MaintenanceProcedure[]> {
    return this.post(`findByIds`, procedureIds, false);
  }

  public getProcedureRefsWithSameNomenclature(maintenanceProcedureId: string): Observable<MaintenanceProcedureRef[]> {
    return this.post('getProcedureRefsWithSameNomenclature', maintenanceProcedureId);
  }

  public saveAttachment(id: string, attachment: Attachment) {
    return this.post(`saveAttachment?id=${id}`, attachment);
  }

  public removeAttachment(id: string, attachmentId: string) {
    return this.get(`removeAttachment?id=${id}&fileId=${attachmentId}`);
  }

  public saveToolsAndMaterials(id: string, toolsAndMaterials: ToolMaterial[]): Observable<MaintenanceProcedure> {
    return this.post(`saveToolsAndMaterials?id=${id}`, toolsAndMaterials);
  }

  public saveResources(id: string, resources: Resource[]) {
    return this.post(`saveResources?id=${id}`, resources);
  }

  public saveTasks(id: string, tasks: string[]): Observable<MaintenanceProcedure> {
    return this.post(`saveTasks?id=${id}`, tasks);
  }

  public saveReview(id: string, review: Review) {
    return this.post(`saveReview?id=${id}`, review);
  }

  public setProcedureIsDeleted(id: string): Observable<void> {
    return this.get(`setProcedureIsDeleted?id=${id}`);
  }

  public saveProcedureHeader(editProcedure: MaintenanceProcedure) {
    return this.post('saveProcedureHeader', editProcedure, false);
  }

  public addFrequency(frequencyRef: FrequencyRef): Observable<FrequencyRef> {
    return this.post(`addFrequency`, frequencyRef);
  }

  public updateFrequency(frequencyRef: FrequencyRef): Observable<FrequencyRef> {
    return this.post(`updateFrequency`, frequencyRef);
  }

  public deleteFrequency(frequencyRef: FrequencyRef) {
    return this.post(`deleteFrequency`, frequencyRef);
  }

  public getAllFrequencyRefs(): Observable<FrequencyRef[]> {
    return this.get(`getAllFrequencyRefs`, false);
  }

  public getProcedureTypes(): Observable<ProcedureType[]> {
    return this.get(`getProcedureTypes`);
  }

  public addSkill(skillRef: SkillRef): Observable<SkillRef> {
    return this.post(`addSkill`, skillRef);
  }

  public updateSkill(skillRef: SkillRef): Observable<SkillRef> {
    return this.post(`updateSkill`, skillRef);
  }

  public deleteSkill(skillRef: SkillRef) {
    return this.post(`deleteSkill`, skillRef.id);
  }

  public getAllSkills() {
    return this.get(`getAllSkills`, false);
  }

  public getMaintenanceProcedureSummaryById(id: string) {
    return this.get(`getMaintenanceProcedureSummaryById?id=${id}`, false);
  }

  public saveSafety(id: string, editSafety: string) {
    return this.post(`saveSafety?id=${id}`, editSafety, false);
  }

  public setIsActive(id: string, isActive: boolean) {
    return this.get(`setProcedureIsActive?id=${id}&isActive=${isActive}`);
  }

  public bulkUpdateStatus(ids: string[], isActive: boolean): Observable<BulkResponse> {
    return this.post(`bulkUpdateStatus?isActive=${isActive}`, ids, false);
  }

  public saveNote(id: string, noteToSave: Note) {
    return this.post(`saveNote?id=${id}`, noteToSave);
  }

  public removeNote(id: string, note: Note) {
    return this.post(`removeNote?id=${id}`, note);
  }

  public saveInspection(id: string, candidate: string, notes: string) {
    return this.post(`saveInspection?id=${id}&candidate=${candidate}`, notes);
  }

  public cloneProcedure(id: string): Observable<MaintenanceProcedure> {
    return this.get(`cloneProcedure?id=${id}`);
  }

  public saveNewRpssProcedure(maintenanceProcedure: any) {
    return this.post(`saveNewRpssProcedure`, maintenanceProcedure);
  }

  public saveNewProcedure(maintenanceProcedure: MaintenanceProcedure) {
    return this.post(`saveNewProcedure`, maintenanceProcedure);
  }

  public getAllItemRecipients(): Observable<ItemRecipient[]> {
    return this.get(`getItemRecipients`);
  }

  public getAllNomenclatureRefs(): Observable<NomenclatureRef[]> {
    return this.get('getAllNomenclatureRefs');
  }

  public getNomenclatureRef(nomenclatureId: string): Observable<NomenclatureRef> {
    return this.get(`getNomenclatureRef?id=${nomenclatureId}`);
  }

  public getNomenclaturesForDropdown(): Observable<NomenclatureForDropdown[]> {
    return this.get('getNomenclaturesForDropdown');
  }

  public getNomenclatures(searchInput: string) {
    return this.post(`getNomenclatures`, searchInput);
  }

  public getNomenclatureById(id: string) {
    return this.get(`getNomenclatureById?id=${id}`);
  }

  public addRegulatoryComplianceAction(regulatoryComplianceAction: RegulatoryComplianceAction): Observable<RegulatoryComplianceAction> {
    return this.post(`addRegulatoryComplianceAction`, regulatoryComplianceAction);
  }

  public updateRegulatoryComplianceAction(regulatoryComplianceAction: RegulatoryComplianceAction): Observable<RegulatoryComplianceAction> {
    return this.post(`updateRegulatoryComplianceAction`, regulatoryComplianceAction);
  }

  public deleteRegulatoryComplianceAction(regulatoryComplianceAction: RegulatoryComplianceAction) {
    return this.post(`deleteRegulatoryComplianceAction`, regulatoryComplianceAction.id);
  }

  public getRegulatoryComplianceActions(): Observable<RegulatoryComplianceAction[]> {
    return this.get(`getRegulatoryComplianceActions`);
  }

  public addRegulatoryComplianceCode(regulatoryComplianceCode: RegulatoryComplianceCode): Observable<RegulatoryComplianceCode> {
    return this.post(`addRegulatoryComplianceCode`, regulatoryComplianceCode);
  }

  public updateRegulatoryComplianceCode(regulatoryComplianceCode: RegulatoryComplianceCode): Observable<RegulatoryComplianceCode> {
    return this.post(`updateRegulatoryComplianceCode`, regulatoryComplianceCode);
  }

  public deleteRegulatoryComplianceCode(regulatoryComplianceCode: RegulatoryComplianceCode) {
    return this.post(`deleteRegulatoryComplianceCode`, regulatoryComplianceCode.id);
  }

  public getRegulatoryComplianceCodes(): Observable<RegulatoryComplianceCode[]> {
    return this.get(`getRegulatoryComplianceCodes`);
  }

  public getRegulatoryComplianceSubjects(): Observable<RegulatoryComplianceSubject[]> {
    return this.get(`getRegulatoryComplianceSubjects`);
  }

  public procedureIdentifierExists(procedureIdentifier: string): Observable<boolean> {
    return this.get(`procedureIdentifierExists?procedureIdentifier=${procedureIdentifier}`);
  }

  public schedulesExistForMaintenanceProcedure(maintenanceProcedureId: string): Observable<boolean> {
    return this.get(`schedulesExistForMaintenanceProcedure?maintenanceProcedureId=${maintenanceProcedureId}`);
  }

  public addFacilitySystem(facilitySystemRef: FacilitySystemRef): Observable<FacilitySystemRef> {
    return this.post(`addFacilitySystem`, facilitySystemRef);
  }

  public updateFacilitySystem(facilitySystemRef: FacilitySystemRef): Observable<FacilitySystemRef> {
    return this.post(`updateFacilitySystem`, facilitySystemRef);
  }

  public deleteFacilitySystem(facilitySystemRef: FacilitySystemRef) {
    return this.post(`deleteFacilitySystem`, facilitySystemRef.id);
  }


  public getAllFacilitySystems(): Observable<FacilitySystemRef[]> {
    return this.get(`getAllFacilitySystems`);
  }

  public addFacilitySubsystem(facilitySubsystemRef: FacilitySubsystemRef): Observable<FacilitySubsystemRef> {
    return this.post(`addFacilitySubsystem`, facilitySubsystemRef);
  }

  public updateFacilitySubsystem(facilitySubsystemRef: FacilitySubsystemRef): Observable<FacilitySubsystemRef> {
    return this.post(`updateFacilitySubsystem`, facilitySubsystemRef);
  }

  public deleteFacilitySubsystem(facilitySubsystemRef: FacilitySubsystemRef) {
    return this.post(`deleteFacilitySubsystem`, facilitySubsystemRef.id);
  }

  public getAllFacilitySubsystems(): Observable<FacilitySubsystemRef[]> {
    return this.get(`getAllFacilitySubsystems`);
  }

  public addAssemblyCategory(assemblyCategoryRef: AssemblyCategoryRef): Observable<AssemblyCategoryRef> {
    return this.post(`addAssemblyCategory`, assemblyCategoryRef);
  }

  public updateAssemblyCategory(assemblyCategoryRef: AssemblyCategoryRef): Observable<AssemblyCategoryRef> {
    return this.post(`updateAssemblyCategory`, assemblyCategoryRef);
  }

  public deleteAssemblyCategory(assemblyCategoryRef: AssemblyCategoryRef) {
    return this.post(`deleteAssemblyCategory`, assemblyCategoryRef.id);
  }

  public getAllAssemblyCategories(): Observable<AssemblyCategoryRef[]> {
    return this.get(`getAllAssemblyCategories`);
  }

  public getEProcedureOccupancyTypes(): Observable<string[]> {
    return this.get(`getEProcedureOccupancyTypes`);
  }

  public startNewMaintenanceProcedure(isRpss: boolean): Observable<MaintenanceProcedure> {
    return this.get(`startNewMaintenanceProcedure?isRpss=${isRpss}`);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }

  public isManagedByNodeRPFuncEnabled(): Observable<boolean> {
    return this.get('isManagedByNodeRPFuncEnabled');
  }
}
