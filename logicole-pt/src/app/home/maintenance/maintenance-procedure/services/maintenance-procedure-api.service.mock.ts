import {Observable, of} from 'rxjs';
import {Metadata} from '../../../../models/metadata.model';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {
  CalibrationTask,
  CatalogedPart,
  GenericPart,
  MaintenanceProcedure,
  MaintenanceProcedureMiscellaneousSupply,
  MaintenanceProcedureTestEquipmentSpecialTool,
  MiscellaneousSupply,
  SpecialCharacter,
  Task,
  TestEquipmentSpecialTool
} from '@lc-maintenance-procedure-models';
import {Attachment} from '@lc-app-models';

export class MaintenanceProcedureApiServiceMock {

  private maintenanceProcedures = [
    new MaintenanceProcedure({
      procedureTitle: 'Test Title',
      procedureIdentifier: 'test123',
      versionNumber: 1,
      _metadata: new Metadata()
    } as MaintenanceProcedure)
  ];

  public createMaintenanceProcedureDraft(maintenanceProcedure: MaintenanceProcedure): Observable<MaintenanceProcedure> {
    return of(maintenanceProcedure);
  }

  public promoteMaintenanceProcedureToAgencyLevel(id: string): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public findById(id: string): Observable<MaintenanceProcedure> {
    return of(this.maintenanceProcedures[0]);
  }

  public getMaintenancePlansForMaintenanceProcedure(id: string): Observable<MaintenancePlan[]> {
    return of([]);
  }

  public saveMaintenanceProcedureHeaderInformation(maintenanceProcedure: MaintenanceProcedure): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public newMaintenanceProcedureGenericPart(id: string, quantity: number, maintenanceIntervalType: string, genericPart: GenericPart): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public deleteById(id: string): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public getMaintenanceProcedureSearchResults(searchInput: SearchInput): Observable<SearchResult<MaintenanceProcedure>> {
    return of(new SearchResult<MaintenanceProcedure>());
  }

  public getGenericParts(): Observable<GenericPart[]> {
    return of([]);
  }

  public addGenericPart(genericPart: GenericPart): Observable<GenericPart> {
    return of(new GenericPart());
  }

  public updateGenericPart(genericPart: GenericPart): Observable<GenericPart> {
    return of(new GenericPart());
  }

  public deleteGenericPart(id: string): Observable<boolean> {
    return of(true);
  }

  public getMaintenanceIntervalTypes(): Observable<string[]> {
    return of(['test']);
  }

  public getTestEquipmentSpecialTools(): Observable<TestEquipmentSpecialTool[]> {
    return of([]);
  }

  public createTestEquipmentSpecialTool(testEquipmentSpecialTool: TestEquipmentSpecialTool): Observable<TestEquipmentSpecialTool> {
    return of(new TestEquipmentSpecialTool());
  }

  public updateTestEquipmentSpecialTool(testEquipmentSpecialTool: TestEquipmentSpecialTool): Observable<TestEquipmentSpecialTool> {
    return of(new TestEquipmentSpecialTool());
  }

  public deleteTestEquipmentSpecialToolById(id: string): Observable<boolean> {
    return of(true);
  }

  public getSpecialCharacters(): Observable<SpecialCharacter[]> {
    return of([{id: 'testId', symbol: 'x', description: 'test description', unicodeCodePoint: ''}]);
  }

  public addMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public updateMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public deleteMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public createMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public addMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public updateMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public deleteMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public createMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public getCatalogedParts(): Observable<CatalogedPart[]> {
    return of([]);
  }

  public addMaintenanceProcedureCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public updateMaintenanceProcedureCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public deleteMaintenanceProcedureCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public addInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public updateInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public deleteInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public getMiscellaneousSupplies(): Observable<MiscellaneousSupply[]> {
    return of([]);
  }

  public getSiteMaintenanceProcedures(searchInput: SearchInput): Observable<SearchResult<MaintenanceProcedure>> {
    return of(new SearchResult({results: [], total: 0, limit: 0, aggregations: []}));
  }

  public getTaskTypeOptions(): Observable<string[]> {
    return of(['one']);
  }

  public cloneById(id: string): Observable<MaintenanceProcedure> {
    return of(new MaintenanceProcedure());
  }

  public getMaxUploadSize(): Observable<number> {
    return of(1);
  }

  public addAttachment(id: string, attachment: Attachment): Observable<Attachment[]> {
    return of([]);
  }

  public saveAttachment(id: string, attachment: Attachment): Observable<Attachment[]> {
    return of([]);
  }

  public removeAttachment(id: string, fileId: string): Observable<Attachment[]> {
    return of([]);
  }
}
