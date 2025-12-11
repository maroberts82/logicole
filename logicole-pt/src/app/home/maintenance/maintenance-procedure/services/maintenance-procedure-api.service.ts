import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {map} from 'rxjs/operators';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {
  CalibrationTask,
  GenericPart,
  MaintenanceProcedure,
  MaintenanceProcedureCatalogedPart,
  MaintenanceProcedureGenericPart,
  MaintenanceProcedureMiscellaneousSupply,
  MaintenanceProcedureTestEquipmentSpecialTool,
  MiscellaneousSupply,
  SpecialCharacter,
  Task,
  TestEquipmentSpecialTool
} from '@lc-maintenance-procedure-models';
import {CatalogedPart} from 'app/models/maintenance/procedure/cataloged-part.model';
import {Attachment} from '@lc-app-models';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceProcedureApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.MAINTENANCE_PROCEDURE_API, logger, http, authenticationService, loaderService);
  }

  public createMaintenanceProcedureDraft(maintenanceProcedure: MaintenanceProcedure): Observable<MaintenanceProcedure> {
    return this.post(`createMaintenanceProcedureDraft`, maintenanceProcedure);
  }

  public promoteMaintenanceProcedureToAgencyLevel(id: string): Observable<MaintenanceProcedure> {
    return this.get(`promoteMaintenanceProcedureToAgencyLevel?id=${id}`);
  }

  public findById(id: string): Observable<MaintenanceProcedure> {
    return this.get(`findById?id=${id}`);
  }

  public getMaintenancePlansForMaintenanceProcedure(id: string): Observable<MaintenancePlan[]> {
    return this.get(`getMaintenancePlansForMaintenanceProcedure?id=${id}`);
  }

  public getMaintenanceProcedureSearchResults(searchInput: SearchInput): Observable<SearchResult<MaintenanceProcedure>> {
    return this.post(`getMaintenanceProcedureSearchResults`, searchInput);
  }

  public saveMaintenanceProcedureHeaderInformation(maintenanceProcedure: MaintenanceProcedure): Observable<MaintenanceProcedure> {
    return this.post('saveMaintenanceProcedureHeaderInformation', maintenanceProcedure);
  }

  public deleteById(id: string): Observable<MaintenanceProcedure> {
    return this.get(`deleteById?id=${id}`);
  }

  public updateGeneralInformation(maintenanceProcedure: MaintenanceProcedure): Observable<MaintenanceProcedure> {
    return this.post('updateGeneralInformation', maintenanceProcedure)
      .pipe(map(maintenanceProcedure => this.mapMaintenanceProcedureToBeWorkItem(maintenanceProcedure)));
  }

  private mapMaintenanceProcedureToBeWorkItem(maintenanceProcedure: MaintenanceProcedure): MaintenanceProcedure {
    return Object.assign(new MaintenanceProcedure(), maintenanceProcedure);
  }

  public getGenericParts(): Observable<GenericPart[]> {
    return this.get('getGenericParts');
  }

  public addGenericPart(genericPart: GenericPart): Observable<GenericPart> {
    return this.post('addGenericPart', genericPart);
  }

  public updateGenericPart(genericPart: GenericPart): Observable<GenericPart> {
    return this.post('updateGenericPart', genericPart);
  }

  public deleteGenericPart(id: string): Observable<boolean> {
    return this.get(`deleteGenericPart?id=${id}`);
  }

  public newMaintenanceProcedureGenericPart(id: string, quantity: number, maintenanceIntervalType: string, genericPart: GenericPart): Observable<MaintenanceProcedure> {
    return this.post(`newMaintenanceProcedureGenericPart?id=${id}&quantity=${quantity}&maintenanceIntervalType=${maintenanceIntervalType}`, genericPart);
  }

  public getMaintenanceIntervalTypes(): Observable<string[]> {
    return this.get(`getMaintenanceIntervalTypes`);
  }

  public addMaintenanceProcedureGenericPart(id: string, maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart): Observable<MaintenanceProcedure> {
    return this.post(`addMaintenanceProcedureGenericPart?id=${id}`, maintenanceProcedureGenericPart);
  }

  public updateMaintenanceProcedureGenericPart(id: string, maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart): Observable<MaintenanceProcedure> {
    return this.post(`updateMaintenanceProcedureGenericPart?id=${id}`, maintenanceProcedureGenericPart);
  }

  public deleteMaintenanceProcedureGenericPart(id: string, maintenanceProcedureGenericPart: MaintenanceProcedureGenericPart): Observable<MaintenanceProcedure> {
    return this.post(`deleteMaintenanceProcedureGenericPart?id=${id}`, maintenanceProcedureGenericPart);
  }

  public getTestEquipmentSpecialTools(): Observable<TestEquipmentSpecialTool[]> {
    return this.get('getTestEquipmentSpecialTools');
  }

  public createTestEquipmentSpecialTool(testEquipmentSpecialTool: TestEquipmentSpecialTool): Observable<TestEquipmentSpecialTool> {
    return this.post('createTestEquipmentSpecialTool', testEquipmentSpecialTool);
  }

  public updateTestEquipmentSpecialTool(testEquipmentSpecialTool: TestEquipmentSpecialTool): Observable<TestEquipmentSpecialTool> {
    return this.post('updateTestEquipmentSpecialTool', testEquipmentSpecialTool);
  }

  public deleteTestEquipmentSpecialToolById(id: string): Observable<boolean> {
    return this.post(`deleteTestEquipmentSpecialToolById?id=${id}`, null);
  }

  public getMiscellaneousSupplies(): Observable<MiscellaneousSupply[]> {
    return this.get('getMiscellaneousSupplies');
  }

  public addMiscellaneousSupply(miscellaneousSupply: MiscellaneousSupply): Observable<MiscellaneousSupply> {
    return this.post('addMiscellaneousSupply', miscellaneousSupply);
  }

  public updateMiscellaneousSupply(miscellaneousSupply: MiscellaneousSupply): Observable<MiscellaneousSupply> {
    return this.post('updateMiscellaneousSupply', miscellaneousSupply);
  }

  public deleteMiscellaneousSupply(id: string): Observable<boolean> {
    return this.get(`deleteMiscellaneousSupply?id=${id}`, null);
  }

  public getSpecialCharacters(): Observable<SpecialCharacter[]> {
    return this.get(`getSpecialCharacters`);
  }

  public addMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return this.post(`addMaintenanceProcedureTestEquipmentSpecialTool?id=${id}`, testEquipmentSpecialTool);
  }

  public updateMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return this.post(`updateMaintenanceProcedureTestEquipmentSpecialTool?id=${id}`, testEquipmentSpecialTool);
  }

  public deleteMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return this.post(`deleteMaintenanceProcedureTestEquipmentSpecialTool?id=${id}`, testEquipmentSpecialTool);
  }

  public createMaintenanceProcedureTestEquipmentSpecialTool(id: string, testEquipmentSpecialTool: MaintenanceProcedureTestEquipmentSpecialTool): Observable<MaintenanceProcedure> {
    return this.post(`createMaintenanceProcedureTestEquipmentSpecialTool?id=${id}`, testEquipmentSpecialTool);
  }

  public addMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return this.post(`addMaintenanceProcedureMiscellaneousSupply?id=${id}`, miscellaneousSupply);
  }

  public updateMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return this.post(`updateMaintenanceProcedureMiscellaneousSupply?id=${id}`, miscellaneousSupply);
  }

  public deleteMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return this.post(`deleteMaintenanceProcedureMiscellaneousSupply?id=${id}`, miscellaneousSupply);
  }

  public createMaintenanceProcedureMiscellaneousSupply(id: string, miscellaneousSupply: MaintenanceProcedureMiscellaneousSupply): Observable<MaintenanceProcedure> {
    return this.post(`createMaintenanceProcedureMiscellaneousSupply?id=${id}`, miscellaneousSupply);
  }

  public getCatalogedParts(): Observable<CatalogedPart[]> {
    return this.get('getCatalogParts');
  }

  public deleteMaintenanceProcedureCatalogedPart(id: string, maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): Observable<MaintenanceProcedure> {
    return this.post(`deleteMaintenanceProcedureCatalogPart?id=${id}`, maintenanceProcedureCatalogedPart);
  }

  public addMaintenanceProcedureCatalogedPart(id: string, maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): Observable<MaintenanceProcedure> {
    return this.post(`addMaintenanceProcedureCatalogPart?id=${id}`, maintenanceProcedureCatalogedPart);
  }

  public updateMaintenanceProcedureCatalogedPart(id: string, maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): Observable<MaintenanceProcedure> {
    return this.post(`updateMaintenanceProcedureCatalogPart?id=${id}`, maintenanceProcedureCatalogedPart);
  }

  public updatePreventiveMaintenanceTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`updatePreventiveMaintenanceTask?id=${id}`, task);
  }

  public addPreventiveMaintenanceTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`addPreventiveMaintenanceTask?id=${id}`, task);
  }

  public deletePreventiveMaintenanceTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`deletePreventiveMaintenanceTask?id=${id}`, task);
  }

  public addInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`addInspectionTask?id=${id}`, task);
  }

  public updateInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`updateInspectionTask?id=${id}`, task);
  }

  public deleteInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`deleteInspectionTask?id=${id}`, task);
  }

  public addCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return this.post(`addCalibrationTask?id=${id}`, task);
  }

  public updateCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return this.post(`updateCalibrationTask?id=${id}`, task);
  }

  public deleteCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return this.post(`deleteCalibrationTask?id=${id}`, task);
  }

  public addScheduledPartsReplacementTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`addScheduledPartsReplacementTask?id=${id}`, task);
  }

  public updateScheduledPartsReplacementTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`updateScheduledPartsReplacementTask?id=${id}`, task);
  }

  public deleteScheduledPartsReplacementTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`deleteScheduledPartsReplacementTask?id=${id}`, task);
  }

  public addAcceptanceInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`addAcceptanceInspectionTask?id=${id}`, task);
  }

  public updateAcceptanceInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`updateAcceptanceInspectionTask?id=${id}`, task);
  }

  public deleteAcceptanceInspectionTask(id: string, task: Task): Observable<MaintenanceProcedure> {
    return this.post(`deleteAcceptanceInspectionTask?id=${id}`, task);
  }

  public addAcceptanceCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return this.post(`addAcceptanceCalibrationTask?id=${id}`, task);
  }

  public updateAcceptanceCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return this.post(`updateAcceptanceCalibrationTask?id=${id}`, task);
  }

  public deleteAcceptanceCalibrationTask(id: string, task: CalibrationTask): Observable<MaintenanceProcedure> {
    return this.post(`deleteAcceptanceCalibrationTask?id=${id}`, task);
  }

  public getSiteMaintenanceProcedures(searchInput: SearchInput): Observable<SearchResult<MaintenanceProcedure>> {
    return this.post(`getSiteMaintenanceProcedures`, searchInput);
  }

  public finalizeMaintenanceProcedureDraft(id: string): Observable<MaintenanceProcedure> {
    return this.get(`finalizeMaintenanceProcedureDraft?id=${id}`);
  }

  public getTaskTypeOptions(): Observable<string[]> {
    return this.get(`getTaskTypeOptions`);
  }

  public copyTasks(id: string, type: string, tasks: Task[]): Observable<MaintenanceProcedure> {
    return this.post(`copyTasks?id=${id}&type=${type}`, tasks);
  }

  public copyCalibrationTasks(id: string, type: string, tasks: CalibrationTask[]): Observable<MaintenanceProcedure> {
    return this.post(`copyCalibrationTasks?id=${id}&type=${type}`, tasks);
  }

  public createDraftFromId(id: string): Observable<MaintenanceProcedure> {
    return this.get(`createDraftFromId?id=${id}`);
  }

  public inactivateMaintenanceProcedure(id: string): Observable<MaintenanceProcedure> {
    return this.get(`inactivateMaintenanceProcedure?id=${id}`);
  }

  public cloneById(id: string): Observable<MaintenanceProcedure> {
    return this.get(`cloneById?id=${id}`);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get(`getMaxUploadSize`);
  }

  public addAttachment(id: string, attachment: Attachment): Observable<Attachment[]> {
    return this.post(`addAttachment?id=${id}`, attachment);
  }

  public saveAttachment(id: string, attachment: Attachment): Observable<Attachment[]> {
    return this.post(`saveAttachment?id=${id}`, attachment);
  }

  public removeAttachment(id: string, fileId: string): Observable<Attachment[]> {
    return this.get(`removeAttachment?id=${id}&fileId=${fileId}`);
  }
}
