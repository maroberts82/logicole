import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcWorkflowActionsComponent} from './lc-workflow-actions.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {DirectivesModule} from '../../../directives/directives.module';
import {WorkflowService} from '../../../services/workflow.service';
import {WorkflowServiceMock} from '../../../services/workflow.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {UtilService} from '../../../services/util.service';
import {NotificationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';

describe('WorkflowActionsComponent', () => {
  let component: LcWorkflowActionsComponent;
  let fixture: ComponentFixture<LcWorkflowActionsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [LcWorkflowActionsComponent],
      providers: [
        LoggerService,
        {provide: WorkflowService, useClass: WorkflowServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcWorkflowActionsComponent);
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
