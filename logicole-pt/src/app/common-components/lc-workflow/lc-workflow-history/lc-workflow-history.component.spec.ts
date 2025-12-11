import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcWorkflowHistoryComponent} from './lc-workflow-history.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {DirectivesModule} from '../../../directives/directives.module';
import {WorkflowServiceMock} from '../../../services/workflow.service.mock';
import {WorkflowService} from '../../../services/workflow.service';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';

describe('LcWorkflowHistoryComponent', () => {
  let component: LcWorkflowHistoryComponent;
  let fixture: ComponentFixture<LcWorkflowHistoryComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [LcWorkflowHistoryComponent],
      providers: [
        LoggerService,
        {provide: WorkflowService, useClass: WorkflowServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcWorkflowHistoryComponent);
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
