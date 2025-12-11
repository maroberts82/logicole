import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {MaintenanceProcedureDetailComponent} from './maintenance-procedure-detail.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommonComponentsModule} from '@lc-common-components';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {TasksComponent} from '../../components/tasks/tasks.component';
import {SafetyPrecautionsComponent} from '../../components/safety-precautions/safety-precautions.component';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';
import {HttpTestModule} from '@lc-test-modules';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {FormsModule} from '@angular/forms';
import {ToolsAndMaterialsComponent} from '../../components/tools-and-materials/tools-and-materials.component';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {Transition} from '@uirouter/angular';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('MaintenanceProcedureDetailComponent', () => {
  let component: MaintenanceProcedureDetailComponent;
  let fixture: ComponentFixture<MaintenanceProcedureDetailComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        DragDropModule,
        FormsModule,
        DirectivesModule,
        BrowserAnimationsModule
      ],
      declarations: [
        MaintenanceProcedureDetailComponent,
        TasksComponent,
        ToolsAndMaterialsComponent,
        SafetyPrecautionsComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceProcedureDetailComponent);
    component = fixture.componentInstance;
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
