import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TasksComponent} from './tasks.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {ServicesModule} from '../../../../../services/services.module';
import {HttpTestModule} from '@lc-test-modules';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';
import {MaintenanceProceduresApiService} from '../../services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../services/maintenance-procedures-api.service.mock';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('TasksComponent', () => {
  let component: TasksComponent;
  let fixture: ComponentFixture<TasksComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        DragDropModule,
        ServicesModule.forRoot(),
        HttpTestModule.forRoot(),
        DirectivesModule
      ],
      declarations: [TasksComponent],
      providers: [
        LoggerService,
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TasksComponent);
    component = fixture.componentInstance;
//    component.tasks = [{description: 'Item 1', isMarkedForDelete: false, isMarkedForEdit: false, id: ''} , {description: 'Item 2', isMarkedForDelete: false, isMarkedForEdit: false, id: ''}];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
