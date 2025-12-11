import {TestBed} from '@angular/core/testing';

import {MedicalEquipmentMaintenanceProcedureChecklistComponent} from './medical-equipment-maintenance-procedure-checklist.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {CalibrationTask, MaintenanceProcedure, Task} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {Metadata} from '../../../../../models/metadata.model';
import {OrganizationRef} from '@lc-app-models';
import {Transition} from '@uirouter/core';
import {of} from 'rxjs';

class MedicalEquipmentMaintenanceProcedureChecklistPageObject extends BasePageObject<MedicalEquipmentMaintenanceProcedureChecklistComponent> {
  public readonly INSPECTION_TAB: string = 'inspectionTabTab';
  public readonly PREVENTIVE_MAINTENANCE_TAB: string = 'pmTabTab';
  public readonly CALIBRATION_TAB: string = 'calibrationTabTab';
  public readonly SPR_TAB: string = 'sprTabTab';
  public readonly ACCEPTANCE_TAB: string = 'acceptanceTabTab';
}

describe('MedicalEquipmentMaintenanceProcedureChecklistComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentMaintenanceProcedureChecklistComponent>;
  let pageObject: MedicalEquipmentMaintenanceProcedureChecklistPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;
  let maintenanceProcedure: MaintenanceProcedure;

  describeComponentTests(MedicalEquipmentMaintenanceProcedureChecklistComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    pageObject = new MedicalEquipmentMaintenanceProcedureChecklistPageObject();
    test.checkElements.and.returnValue(true);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);

    maintenanceProcedure = new MaintenanceProcedure();
    maintenanceProcedure.id = 'testid';
    maintenanceProcedure.procedureTitle = 'Test Title';
    maintenanceProcedure.procedureIdentifier = 'TestID';
    maintenanceProcedure._metadata = new Metadata();
    maintenanceProcedure._metadata.modifiedDate = new Date();
    maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    maintenanceProcedure.managedByNodeRef.id = 'id1';
    maintenanceProcedure.inspectionTasks = [new Task()];
    maintenanceProcedure.preventiveMaintenanceTasks = [new Task()];
    maintenanceProcedure.calibrationTasks = [new CalibrationTask()];
    maintenanceProcedure.scheduledPartsReplacementTasks = [new Task()];
    maintenanceProcedure.acceptanceInspectionTasks = [new Task()];
    maintenanceProcedure.acceptanceCalibrationTasks = [new CalibrationTask()];

    const transition: Transition = TestBed.inject(Transition);
    spyOn(transition, 'params').and.returnValue({'id': maintenanceProcedure.id});
    spyOn(maintenanceProcedureApiService, 'findById').withArgs(maintenanceProcedure.id).and.returnValue(of(maintenanceProcedure));

    test.initializeComponent();
  });

  it('should display Inspection tab when tasks are present', () => {
    expect(pageObject.getTab(pageObject.INSPECTION_TAB)).toBeTruthy();
  });

  it('should NOT display Inspection tab when no tasks are present', () => {
    maintenanceProcedure.inspectionTasks = [];
    test.reloadComponent();
    expect(pageObject.getTab(pageObject.INSPECTION_TAB)).toBeFalsy();
  });

  it('should display Preventive Maintenance tab when tasks are present', () => {
    expect(pageObject.getTab(pageObject.PREVENTIVE_MAINTENANCE_TAB)).toBeTruthy();
  });

  it('should NOT display Preventive Maintenance tab when no tasks are present', () => {
    maintenanceProcedure.preventiveMaintenanceTasks = [];
    test.reloadComponent();
    expect(pageObject.getTab(pageObject.PREVENTIVE_MAINTENANCE_TAB)).toBeFalsy();
  });

  it('should display Calibration tab when tasks are present', () => {
    expect(pageObject.getTab(pageObject.CALIBRATION_TAB)).toBeTruthy();
  });

  it('should NOT display Calibration tab when no tasks are present', () => {
    maintenanceProcedure.calibrationTasks = [];
    test.reloadComponent();
    expect(pageObject.getTab(pageObject.CALIBRATION_TAB)).toBeFalsy();
  });

  it('should display SPR tab when tasks are present', () => {
    expect(pageObject.getTab(pageObject.SPR_TAB)).toBeTruthy();
  });

  it('should NOT display SPR tab when no tasks are present', () => {
    maintenanceProcedure.scheduledPartsReplacementTasks = [];
    test.reloadComponent();
    expect(pageObject.getTab(pageObject.SPR_TAB)).toBeFalsy();
  });

  it('should display Acceptance tab when tasks are present', () => {
    expect(pageObject.getTab(pageObject.ACCEPTANCE_TAB)).toBeTruthy();
  });

  it('should NOT display Acceptance tab when no tasks are present', () => {
    maintenanceProcedure.acceptanceInspectionTasks = [];
    maintenanceProcedure.acceptanceCalibrationTasks = [];
    test.reloadComponent();
    expect(pageObject.getTab(pageObject.ACCEPTANCE_TAB)).toBeFalsy();
  });
});
