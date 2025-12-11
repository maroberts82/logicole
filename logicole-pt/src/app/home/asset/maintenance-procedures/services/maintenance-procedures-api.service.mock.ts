import {Observable, of} from 'rxjs';
import {MaintenanceProcedureSummary} from '../models/maintenance-procedure-summary.model';
import {MaintenanceProcedure} from '../models/maintenance-procedure.model';
import {FacilitySystemRef} from '../models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../models/assembly-category-ref.model';
import {ProcedureType} from '../models/procedure-type.model';
import {ItemRecipient} from '../models/item-recipient.model';
import {RegulatoryComplianceAction} from '../models/regulatory-compliance-action.model';
import {RegulatoryComplianceCode} from '../models/regulatory-compliance-code.model';
import {RegulatoryComplianceSubject} from '../models/regulatory-compliance-subject.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {NomenclatureForDropdown} from '../../classification/nomenclature/models/nomenclature-for-dropdown.model';

export class MaintenanceProceduresApiServiceMock {

  constructor() {
  }

  public getMaintenanceProcedures(searchInput: string, matchOption: string): Observable<MaintenanceProcedureSummary[]> {

    const array: MaintenanceProcedureSummary[] = [];
    const m1: MaintenanceProcedureSummary = new MaintenanceProcedureSummary();
    m1.id = '1';
    m1.procedureIdentifier = 'proc-1';
    m1.nomenclatureRef.nomenclatureCode = 'nom code 1';
    m1.nomenclatureRef.nomenclatureText = 'nom text 1';
    m1.frequencyRef.id = '1';
    m1.frequencyRef.name = 'freq 1';
    m1.skillRef.id = '1';
    m1.skillRef.name = 'spec shop 1';
    m1.skillRef.code = 'sp1';
    m1.facilitySystemRef.id = '1';
    m1.facilitySystemRef.code = 'fac 1';
    m1.facilitySubsystemRef.id = '1';
    m1.facilitySubsystemRef.code = 'facSub 1';
    m1.facilitySubsystemRef.description = 'facSub 1';
    m1.assemblyCategoryRef.id = '1';
    m1.assemblyCategoryRef.code = 'ac 1';
    m1.assemblyCategoryRef.description = 'ac 1';
    m1.isActive = true;
    array.push(m1);

    const m2: MaintenanceProcedureSummary = new MaintenanceProcedureSummary();
    m2.id = '2';
    m2.procedureIdentifier = 'proc-2';
    m2.nomenclatureRef.id = 'nom 2';
    m2.nomenclatureRef.nomenclatureCode = 'nom code 2';
    m2.nomenclatureRef.nomenclatureText = 'nom text 2';
    m2.frequencyRef.id = '2';
    m2.frequencyRef.name = 'freq 2';
    m2.skillRef.id = '2';
    m2.skillRef.name = 'spec shop 2';
    m2.skillRef.code = 'sp2';
    m2.facilitySystemRef.id = '2';
    m2.facilitySystemRef.code = 'fac 2';
    m2.facilitySubsystemRef.id = '2';
    m2.facilitySubsystemRef.code = 'facSub 2';
    m2.facilitySubsystemRef.description = 'facSub 2';
    m2.assemblyCategoryRef.id = '2';
    m2.assemblyCategoryRef.code = 'ac 2';
    m2.assemblyCategoryRef.description = 'ac 2';
    m2.isActive = true;
    array.push(m2);

    const m3: MaintenanceProcedureSummary = new MaintenanceProcedureSummary();
    m3.id = '3';
    m3.procedureIdentifier = 'proc-3';
    m3.nomenclatureRef.nomenclatureCode = 'nom code 3';
    m3.nomenclatureRef.nomenclatureText = 'nom text 3';
    m3.frequencyRef.id = '3';
    m3.frequencyRef.name = 'freq 3';
    m3.skillRef.id = '3';
    m3.skillRef.name = 'spec shop 3';
    m3.skillRef.code = 'sp3';
    m3.facilitySystemRef.id = '3';
    m3.facilitySystemRef.code = 'fac 3';
    m3.facilitySubsystemRef.id = '3';
    m3.facilitySubsystemRef.code = 'facSub 3';
    m3.facilitySubsystemRef.description = 'facSub 3';
    m3.assemblyCategoryRef.id = '3';
    m3.assemblyCategoryRef.code = 'ac 3';
    m3.assemblyCategoryRef.description = 'ac 3';
    m3.isActive = true;
    array.push(m3);
    return of(array);
  }

  public getMaxPostSize() {
    return of([]);
  }

  public getMaintenanceProcedureById(id: string) {
    return of();
  }

  public getMaintenanceProcedureByIds(procedureIds: string[]) {
    return of([]);
  }

  public saveTasks(id: string, tasks: string[]): Observable<MaintenanceProcedure> {
    return of();
  }

  public deleteProcedure(id: string): Observable<void> {
    return of();
  }

  public saveProcedureHeader(editProcedure: MaintenanceProcedure) {
    return editProcedure;
  }

  public getAllFrequencyRefs(): Observable<any> {
    return of();
  }

  public getAllItemRecipients(): Observable<ItemRecipient[]> {
    return of();
  }

  public getProcedureTypes(): Observable<ProcedureType[]> {
    return of();
  }

  public addRegulatoryComplianceAction(regulatoryComplianceAction: RegulatoryComplianceAction): Observable<RegulatoryComplianceAction> {
    return of();
  }

  public updateRegulatoryComplianceAction(regulatoryComplianceAction: RegulatoryComplianceAction): Observable<RegulatoryComplianceAction> {
    return of();
  }

  public deleteRegulatoryComplianceAction(regulatoryComplianceAction: RegulatoryComplianceAction) {
    return of();
  }

  public getRegulatoryComplianceActions(): Observable<RegulatoryComplianceAction[]> {
    return of();
  }

  public addRegulatoryComplianceCode(regulatoryComplianceCode: RegulatoryComplianceCode): Observable<RegulatoryComplianceCode> {
    return of();
  }

  public updateRegulatoryComplianceCode(regulatoryComplianceCode: RegulatoryComplianceCode): Observable<RegulatoryComplianceCode> {
    return of();
  }

  public deleteRegulatoryComplianceCode(regulatoryComplianceCode: RegulatoryComplianceCode) {
    return of();
  }

  public getRegulatoryComplianceCodes(): Observable<RegulatoryComplianceCode[]> {
    return of();
  }

  public getRegulatoryComplianceSubjects(): Observable<RegulatoryComplianceSubject[]> {
    return of();
  }

  public getAllSkills(): Observable<any> {
    return of();
  }

  public getAllFacilitySystems(): Observable<FacilitySystemRef[]> {
    return of();
  }

  public getAllFacilitySubsystems(): Observable<FacilitySubsystemRef[]> {
    return of();
  }

  public getAllAssemblyCategories(): Observable<AssemblyCategoryRef[]> {
    return of();
  }

  public getEProcedureOccupancyTypes(): Observable<string[]> {
    return of();
  }

  public procedureIdentifierExists(): Observable<boolean> {
    return of();
  }

  public saveInspection(): Observable<MaintenanceProcedure> {
    return of();
  }

  public getAllNomenclatureRefs(): Observable<NomenclatureRef[]> {
    return of();
  }

  public getNomenclaturesForDropdown(): Observable<NomenclatureForDropdown[]> {
    return of([]);
  }

  public getNomenclatureById(id: string) {
    return of();
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }

  public isManagedByNodeRPFuncEnabled(): Observable<boolean> {
    return of();
  }
}
