import {MaintenanceProcedure} from '../models/maintenance-procedure.model';
import {Observable, of} from 'rxjs';
import {Attachment} from '@lc-app-models';
import {MaintenanceProcedureSummary} from '../models/maintenance-procedure-summary.model';
import {SearchInput} from '../../../../models/search-input.model';

export class MaintenanceProcedureServiceMock {
  public selectedMaintenanceProcedures: MaintenanceProcedure[] = [];
  public currentProcedurePosition: number = 0;
  public searchInput: SearchInput = new SearchInput();
  public editProcedure: MaintenanceProcedure = new MaintenanceProcedure();

  constructor() {
    this.selectedMaintenanceProcedures.push(new MaintenanceProcedure({nomenclatureRef: {nomenclatureText: 'Test Nomenclature'}}));
  }

  public get currentMaintenanceProcedure(): MaintenanceProcedure {
    const proc: MaintenanceProcedure = new MaintenanceProcedure();
    proc.procedureIdentifier = 'a';
    return proc;
  }

  public getMaxPostSize() {
    return of();
  }

  public getSelected() {
    return new MaintenanceProcedure();
  }

  public getMaintenanceProcedure(id: string) {
    return new MaintenanceProcedure();
  }

  public removeSelectedMaintenanceProcedure(id: string) {
    return new MaintenanceProcedure();
  }

  public viewMaintenanceProcedures() {
    return this.selectedMaintenanceProcedures;

  }

  public refreshFrequency() {
    return 1;
  }

  public saveAttachment(id: string, attachment: Attachment) {
    return new MaintenanceProcedure();
  }

  public deleteProcedure(id: string): Observable<void> {
    return of();
  }

  public removeAttachment(id: string, attachmentId: string) {
    return {};
  }

  public getSelectedMaintenanceProcedureIds(displayData: MaintenanceProcedureSummary[]) {
    const val: string[] = [];
    return val;
  }

  public populateSelectedMaintenanceProcedures(procedureIds: string[]) {

  }

  public refreshSkills() {

  }

  public setUpdatedProcedure(updatedProcedure: MaintenanceProcedure) {

  }

  public getMaintenanceProcedures() {
    return [];
  }

  public isCurrentProcedureAuthoritative(): boolean {
    return true;
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }
}
