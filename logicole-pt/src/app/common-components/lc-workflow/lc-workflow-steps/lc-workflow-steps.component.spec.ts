import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {WorkflowServiceMock} from '../../../services/workflow.service.mock';
import {WorkflowService} from '../../../services/workflow.service';
import {DirectivesModule} from '../../../directives/directives.module';
import {WorkflowState} from '../models/workflow-state.model';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {LcWorkflowStepsComponent} from './lc-workflow-steps.component';

describe('LcWorkflowStepsComponent', () => {
  let component: LcWorkflowStepsComponent;
  let fixture: ComponentFixture<LcWorkflowStepsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [LcWorkflowStepsComponent],
      providers: [
        LoggerService,
        {provide: WorkflowService, useClass: WorkflowServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcWorkflowStepsComponent);
    component = fixture.componentInstance;
    component.workflowItem = {
      getWorkflowState(): WorkflowState {
        return new WorkflowState();
      }
    };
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
