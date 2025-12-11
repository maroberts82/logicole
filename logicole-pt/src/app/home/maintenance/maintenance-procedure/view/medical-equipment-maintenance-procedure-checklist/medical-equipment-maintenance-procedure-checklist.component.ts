import {Component, OnInit} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../../components/base-maintenance-procedure/base-maintenance-procedure.component';
import {Observable, of, Subject} from 'rxjs';
import {CalibrationTask, CatalogedPart, GenericPartRef, MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {Transition} from '@uirouter/core';
import {RouteConstants} from '@lc-constants/*';
import {catchError, takeUntil, tap} from 'rxjs/operators';
import {LcDataWrapperSettings} from '@lc-common-components';

class DisplayCatalogedPart extends CatalogedPart {
  public numberAndDescription: string;

  constructor(part: CatalogedPart) {
    super(part);
    this.numberAndDescription = `${part.manufacturerCatalogNumber} - ${part.description}`;
  }
}

class DisplayGenericPart extends GenericPartRef {
  public numberAndDescription: string;

  constructor(part: GenericPartRef) {
    super(part);
    this.numberAndDescription = `${part.number} - ${part.description}`;
  }
}

@Component({
  selector: 'lc-medical-equipment-maintenance-procedure-checklist',
  templateUrl: './medical-equipment-maintenance-procedure-checklist.component.html'
})
export class MedicalEquipmentMaintenanceProcedureChecklistComponent extends BaseMaintenanceProcedureComponent implements OnInit {
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public pageTitle: string = 'Maintenance Procedure Checklist';

  public maintenanceProcedure$: Observable<MaintenanceProcedure>;

  public catalogedPartsWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogedPartsWrapper',
    title: 'Cataloged Parts',
    dataFields: [
      {name: 'catalogedPart.numberAndDescription', label: 'Number and Description'},
      {name: 'catalogedPart.manufacturer', label: 'Manufacturer'},
      {name: 'quantity', label: 'Quantity'}
    ],
    isInnerObject: true
  };
  public genericPartsWrapperSettings: LcDataWrapperSettings = {
    id: 'genericPartsWrapper',
    title: 'Generic Parts',
    dataFields: [
      {name: 'genericPartRef.numberAndDescription', label: 'Number and Description'},
      {name: 'genericPartRef.manufacturer', label: 'Manufacturer'},
      {name: 'quantity', label: 'Quantity'}
    ],
    isInnerObject: true
  };
  public testEquipmentSpecialToolsWrapperSettings: LcDataWrapperSettings = {
    id: 'testEquipmentSpecialToolsWrapper',
    title: 'Test Equipment/Special Tools',
    dataFields: [
      {name: 'testEquipmentSpecialToolRef.description', label: 'Description'}
    ],
    isInnerObject: true
  };
  public miscellaneousSuppliesWrapperSettings: LcDataWrapperSettings = {
    id: 'miscellaneousSuppliesWrapper',
    title: 'Miscellaneous Supplies',
    dataFields: [
      {name: 'miscellaneousSupplyRef.description', label: 'Description'}
    ],
    isInnerObject: true
  };
  public tasksWrapperSettings: LcDataWrapperSettings = {
    id: 'tasksWrapper',
    title: 'Tasks',
    dataFields: [
      {name: 'statement', label: 'Task Statement'},
      {name: 'result', label: 'Result'}
    ],
    isInnerObject: true
  };
  public calibrationTasksWrapperSettings: LcDataWrapperSettings = {
    id: 'calibrationTasksWrapper',
    title: 'Calibration Tasks',
    dataFields: [
      {name: 'statement', label: 'Task Statement'},
      {name: 'acceptableValuesText', label: 'Acceptable Values'},
      {name: 'set', label: 'Set'},
      {name: 'indicated', label: 'Indicated'},
      {name: 'measured', label: 'Measured'},
      {name: 'result', label: 'Result'}
    ],
    isInnerObject: true
  };

  public calibrationTasks: CalibrationTask[] = [];
  public acceptanceCalibrationTasks: CalibrationTask[] = [];

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              private notificationService: NotificationService) {
    super();
  }

  private static breakoutAndAddCalibrationTask(task: CalibrationTask, arrayToAddTo: CalibrationTask[]): void {
    const calibrationTask = new CalibrationTask(task);
    for (let i = 0; i < task.testPoint; i++) {
      arrayToAddTo.push(calibrationTask);
    }
  }


  public ngOnInit(): void {
    if (this.transition.params() && this.transition.params().id) {
      this.loadMaintenanceProcedure(this.transition.params().id);
    } else {
      this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES);
    }
  }

  private loadMaintenanceProcedure(id: string): void {
    this.maintenanceProcedure$ = this.maintenanceProcedureApiService.findById(id).pipe(
      takeUntil(this.destroy$),
      catchError(error => this.processLoadError(error)),
      tap(maintenanceProcedure => this.mapExtraPartFields(maintenanceProcedure)),
      tap(maintenanceProcedure => this.initCalibrationTasks(maintenanceProcedure)),
      tap(maintenanceProcedure => this.initAcceptanceCalibrationTasks(maintenanceProcedure))
    );
  }

  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_PROCEDURES);
    return of(null);
  }

  public onBack(): void {
    this.navigationService.back();
  }

  private initCalibrationTasks(maintenanceProcedure: MaintenanceProcedure): void {
    this.calibrationTasks = [];
    maintenanceProcedure.calibrationTasks.forEach(task => MedicalEquipmentMaintenanceProcedureChecklistComponent.breakoutAndAddCalibrationTask(task, this.calibrationTasks));
  }

  private initAcceptanceCalibrationTasks(maintenanceProcedure: MaintenanceProcedure): void {
    this.acceptanceCalibrationTasks = [];
    maintenanceProcedure.acceptanceCalibrationTasks.forEach(task => MedicalEquipmentMaintenanceProcedureChecklistComponent.breakoutAndAddCalibrationTask(task, this.acceptanceCalibrationTasks));
  }

  private mapExtraPartFields(maintenanceProcedure: MaintenanceProcedure): void {
    maintenanceProcedure.catalogedParts.map(catalogedPart => catalogedPart.catalogedPart = new DisplayCatalogedPart(catalogedPart.catalogedPart));
    maintenanceProcedure.genericParts.map(genericPart => genericPart.genericPartRef = new DisplayGenericPart(genericPart.genericPartRef));
  }
}
