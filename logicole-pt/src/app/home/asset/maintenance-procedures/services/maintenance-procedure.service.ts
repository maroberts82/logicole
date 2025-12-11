import {Injectable} from '@angular/core';
import {MaintenanceProceduresApiService} from './maintenance-procedures-api.service';
import {MaintenanceProcedure} from '../models/maintenance-procedure.model';
import {Attachment, Note} from '@lc-app-models';
import {BehaviorSubject, Observable} from 'rxjs';
import {map, tap} from 'rxjs/operators';
import {Resource} from '../models/resource.model';
import {Review} from '../models/review.model';
import {ToolMaterial} from '../models/tool-material.model';
import {MaintenanceProcedureScheduleCheck} from '../models/maintenance-procedure-schedule-check.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchResult} from '../../../../models/search-result.model';
import {MaintenanceProcedureSummary} from '../models/maintenance-procedure-summary.model';
import {LoggerService} from '@lc-logger-service';

@Injectable()
export class MaintenanceProcedureService {

  public editProcedure: MaintenanceProcedure = new MaintenanceProcedure();
  public newMaintenanceProcedure: boolean;
  public selectedMaintenanceProcedures: MaintenanceProcedure[] = [];
  public clonedProcedures: Map<string, MaintenanceProcedure> = new Map();
  public clonedProcedure: MaintenanceProcedure;
  public currentProcedurePosition: number = 0;

  public searchInput: SearchInput = new SearchInput();
  public displayData: MaintenanceProcedureSummary[] = [];
  public selectedFrequencyRefId: string;
  public selectedSkillRefId: string;
  public selectedEProcedureOccupancyTypes: string[];
  public isSectionBeingEdited: boolean;
  public nomenclatureSearchInput: string = '';
  public refreshMaintenanceProcedures$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshComponents$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshScheduleCheck$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public isManagedByNodeRPFuncEnabled: boolean;
  public procSaved: boolean;

  constructor(private maintenanceProcedureApi: MaintenanceProceduresApiService, private logger: LoggerService) {
  }

  public getProcedureCountByNomenclature(nomenclatureId: string): Observable<Number> {
    return this.maintenanceProcedureApi.getProcedureCountByNomenclature(nomenclatureId);
  }

  public getMaxPostSize() {
    return this.maintenanceProcedureApi.getMaxPostSize();
  }

  public get currentMaintenanceProcedure(): MaintenanceProcedure {
    let proc: MaintenanceProcedure = this.selectedMaintenanceProcedures[this.currentProcedurePosition];
    if (!proc) {
      proc = new MaintenanceProcedure();
    } else {
      if (typeof proc.scheduleCheck === 'undefined') {
        proc.scheduleCheck = new MaintenanceProcedureScheduleCheck();
        proc.scheduleCheck.maintenanceProcedureId = proc.id;
        this.maintenanceProcedureApi.schedulesExistForMaintenanceProcedure(proc.id).subscribe(result => {
          proc.scheduleCheck.includedInAnySchedules = result;
          this.refreshScheduleCheck$.next(true);
        });
      }
    }
    return proc;
  }

  public set currentMaintenanceProcedure(maintenanceProcedure: MaintenanceProcedure) {
    this.selectedMaintenanceProcedures[this.currentProcedurePosition] = maintenanceProcedure;
  }

  public isCurrentProcedureAuthoritative(): boolean {
    return !!this.currentMaintenanceProcedure.authoritativeSourceRef;
  }

  public selectedDetailChanged(selectedPos: number) {
    this.currentProcedurePosition = selectedPos;
    if (this.isSectionBeingEdited) {
      this.updateEditProcedure();
    }
    this.updateClonedProcedure();
    this.refreshComponents$.next(true);
  }

  public updateEditProcedure() {
    this.editProcedure = new MaintenanceProcedure(this.currentMaintenanceProcedure);
    this.selectedFrequencyRefId = this.editProcedure.frequencyRef.id;
    this.selectedSkillRefId = this.editProcedure.skillRef.id;
    this.selectedEProcedureOccupancyTypes = this.editProcedure.eProcedureOccupancyTypes;
    this.nomenclatureSearchInput = this.getCombinedOptionValue(this.editProcedure.nomenclatureRef.nomenclatureCode, this.editProcedure.nomenclatureRef.nomenclatureText);
  }

  public removeSelectedMaintenanceProcedure(id: string) {
    this.selectedMaintenanceProcedures.forEach(maintenanceSummary => {
      if (maintenanceSummary.id === id) {
        const pos: number = this.selectedMaintenanceProcedures.indexOf(maintenanceSummary);
        this.selectedMaintenanceProcedures.splice(pos, 1);
      }
    });
  }

  public saveAttachment(attachment: Attachment) {
    return this.maintenanceProcedureApi.saveAttachment(this.currentMaintenanceProcedure.id, attachment);
  }

  public removeAttachment(attachmentId: string) {
    return this.maintenanceProcedureApi.removeAttachment(this.currentMaintenanceProcedure.id, attachmentId);
  }

  public getSelectedMaintenanceProcedureIds(displayData: MaintenanceProcedureSummary[]): string[] {
    return displayData.filter(summary => summary['selected']).map(summary => summary.id);
  }

  public refreshCurrentMaintenanceProcedure() {
    this.maintenanceProcedureApi.getMaintenanceProcedureById(this.selectedMaintenanceProcedures[this.currentProcedurePosition].id).subscribe(result => {
      this.currentMaintenanceProcedure = result;
    });
  }

  public populateSelectedMaintenanceProcedures(procedureIds: string[]): Observable<MaintenanceProcedure[]> {
    this.currentProcedurePosition = 0;
    return this.maintenanceProcedureApi.getMaintenanceProcedureByIds(procedureIds).pipe(
      tap(result => {
        this.newMaintenanceProcedure = false;
        this.isSectionBeingEdited = false;
        this.selectedMaintenanceProcedures = result;
        const clonedIds: string[] = [];
        result.forEach(proc => {
          if (proc.clonedProcedureId) {
            clonedIds.push(proc.clonedProcedureId);
          }
        });
        this.populateClonedProcedures(clonedIds);
      })
    );
  }

  public populateClonedProcedures(ids: string[]) {
    this.clonedProcedures.clear();
    this.clonedProcedure = null;
    if (ids && ids.length > 0) {
      this.maintenanceProcedureApi.getMaintenanceProcedureByIds(ids).subscribe(result => {
          result.forEach(proc => {
            this.clonedProcedures.set(proc.id, proc);
          });
          this.updateClonedProcedure();
        }
      );
    }
  }

  public deleteProcedure(): Observable<void> {
    return this.maintenanceProcedureApi.setProcedureIsDeleted(this.currentMaintenanceProcedure.id).pipe(
      tap(() => {
        this.removeSelectedMaintenanceProcedure(this.currentMaintenanceProcedure.id);
        this.refreshMaintenanceProcedures$.next(true);
      })
    );
  }

  public cancelNewProcedure(): void {
    this.selectedMaintenanceProcedures.splice(0, 1);
    this.clearState();
  }

  public saveNewRpssProcedure(): Observable<MaintenanceProcedure> {
    this.editProcedure.eProcedureOccupancyTypes = this.selectedEProcedureOccupancyTypes;
    return this.maintenanceProcedureApi.saveNewRpssProcedure(this.editProcedure).pipe(
      tap(procedure => {
        this.resetFlags(procedure);
      }),
    );
  }

  public saveNewProcedure(): Observable<MaintenanceProcedure> {
    this.editProcedure.eProcedureOccupancyTypes = this.selectedEProcedureOccupancyTypes;
    return this.maintenanceProcedureApi.saveNewProcedure(this.editProcedure).pipe(
      tap(procedure => {
        this.resetFlags(procedure);
      }),
    );
  }

  private resetFlags(procedure: MaintenanceProcedure) {
    this.currentMaintenanceProcedure = procedure;
    this.newMaintenanceProcedure = false;
    this.procSaved = true;
    this.isSectionBeingEdited = false;
    this.refreshComponents$.next(true);
    this.logger.info('saveNewProcedure()');
  }

  public startNewMaintenanceProcedure(isRpss: boolean): Observable<void> {
    return this.maintenanceProcedureApi.startNewMaintenanceProcedure(isRpss).pipe(
      tap(newProcedure => {
        this.selectedMaintenanceProcedures = [newProcedure];
        this.currentMaintenanceProcedure = newProcedure;
        this.prepareEditProcedure();
      }),
      map(() => null)
    );
  }

  public startClonedMaintenanceProcedure(maintenanceProcedureId: string): Observable<void> {
    return this.maintenanceProcedureApi.cloneProcedure(maintenanceProcedureId).pipe(
      tap(clonedProcedure => {
        this.clonedProcedures.set(maintenanceProcedureId, this.currentMaintenanceProcedure);
        this.clonedProcedure = this.currentMaintenanceProcedure;
        this.selectedMaintenanceProcedures.unshift(clonedProcedure);
        this.prepareEditProcedure();
        this.nomenclatureSearchInput = this.getCombinedOptionValue(this.clonedProcedure.nomenclatureRef.nomenclatureCode, this.clonedProcedure.nomenclatureRef.nomenclatureText);
      }),
      map(() => null)
    );
  }

  private prepareEditProcedure(): void {
    this.currentProcedurePosition = 0;
    this.editProcedure = new MaintenanceProcedure(this.currentMaintenanceProcedure);
    this.editProcedure.notes = [];
    this.editProcedure.review = new Review();
    this.editProcedure.attachments = [];
    this.selectedFrequencyRefId = this.editProcedure.frequencyRef.id;
    this.selectedSkillRefId = this.editProcedure.skillRef.id;
    this.selectedEProcedureOccupancyTypes = this.editProcedure.eProcedureOccupancyTypes;
    this.newMaintenanceProcedure = true;
    this.isSectionBeingEdited = false;
    this.nomenclatureSearchInput = '';
  }

  public clearState(): void {
    this.newMaintenanceProcedure = false;
    this.isSectionBeingEdited = false;
    this.editProcedure = new MaintenanceProcedure(this.currentMaintenanceProcedure);
    this.clonedProcedure = null;

  }

  public saveNote(noteToSave: Note) {
    return this.maintenanceProcedureApi.saveNote(this.currentMaintenanceProcedure.id, noteToSave);
  }

  public removeNote(noteToRemove: Note) {
    return this.maintenanceProcedureApi.removeNote(this.currentMaintenanceProcedure.id, noteToRemove);
  }

  public saveInspection(id: string, candidate: string, notes: string) {
    return this.maintenanceProcedureApi.saveInspection(id, candidate, notes).pipe(
      tap(maintenanceProcedure => this.currentMaintenanceProcedure = maintenanceProcedure)
    );
  }

  public saveProcedureHeader(): Observable<MaintenanceProcedure> {
    this.editProcedure.eProcedureOccupancyTypes = this.selectedEProcedureOccupancyTypes;
    return this.maintenanceProcedureApi.saveProcedureHeader(this.editProcedure).pipe(
      tap(maintenanceProcedure => {
        this.currentMaintenanceProcedure = maintenanceProcedure;
        this.refreshMaintenanceProcedures$.next(true);
      })
    );
  }

  public getNomenclatureRef(nomenclatureId: string): Observable<NomenclatureRef> {
    return this.maintenanceProcedureApi.getNomenclatureRef(nomenclatureId);
  }

  public saveSafety(): Observable<MaintenanceProcedure> {
    return this.maintenanceProcedureApi.saveSafety(this.currentMaintenanceProcedure.id, this.editProcedure.safetyPrecautions).pipe(
      tap(maintenanceProcedure => this.currentMaintenanceProcedure = maintenanceProcedure)
    );
  }

  public saveResources(resources: Array<Resource>): Observable<MaintenanceProcedure> {
    return this.maintenanceProcedureApi.saveResources(this.currentMaintenanceProcedure.id, resources).pipe(
      tap(maintenanceProcedure => this.currentMaintenanceProcedure = maintenanceProcedure)
    );
  }

  public saveReview(review: Review): Observable<MaintenanceProcedure> {
    return this.maintenanceProcedureApi.saveReview(this.currentMaintenanceProcedure.id, review).pipe(
      tap(maintenanceProcedure => this.currentMaintenanceProcedure = maintenanceProcedure)
    );
  }

  public saveTasks(tasks: string[]): Observable<MaintenanceProcedure> {
    return this.maintenanceProcedureApi.saveTasks(this.currentMaintenanceProcedure.id, tasks).pipe(
      tap(maintenanceProcedure => this.currentMaintenanceProcedure = maintenanceProcedure)
    );
  }

  public saveToolsAndMaterials(toolsAndMaterials: Array<ToolMaterial>): Observable<MaintenanceProcedure> {
    return this.maintenanceProcedureApi.saveToolsAndMaterials(this.currentMaintenanceProcedure.id, toolsAndMaterials).pipe(
      tap(maintenanceProcedure => this.currentMaintenanceProcedure = maintenanceProcedure)
    );
  }

  public updateClonedProcedure(): void {
    if (this.clonedProcedures.has(this.currentMaintenanceProcedure.clonedProcedureId)) {
      this.clonedProcedure = this.clonedProcedures.get(this.currentMaintenanceProcedure.clonedProcedureId);
    } else {
      this.clonedProcedure = null;
    }
  }

  public getCombinedOptionValue(code: string, text: string): string {
    return code + '  ' + text;
  }

  public getMaintenanceProcedures(searchCriteria: SearchCriterion[]): Observable<SearchResult<MaintenanceProcedureSummary>> {
    this.searchInput.searchCriteria = searchCriteria;
    return this.maintenanceProcedureApi.getMaintenanceProcedures(this.searchInput);
  }

  public setProcedureActive(newStatus: boolean) {
    return this.maintenanceProcedureApi.setIsActive(this.currentMaintenanceProcedure.id, newStatus)
      .pipe(
        tap(() => this.refreshMaintenanceProcedures$.next(true))
      );
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.maintenanceProcedureApi.getDocumentTypes();
  }
}
