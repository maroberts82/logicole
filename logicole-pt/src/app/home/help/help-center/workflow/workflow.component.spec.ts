import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {WorkflowComponent} from './workflow.component';
import {FormsModule} from '@angular/forms';
import {PxPipe} from '../px.pipe';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {WorkflowService} from './workflow.service';
import {WorkflowServiceMock} from './workflow.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpResourceCacheServiceMock} from '../help-resource-cache.service.mock';

describe('BpmnElement', () => {
  let component: WorkflowComponent;
  let fixture: ComponentFixture<WorkflowComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
      ],
      declarations: [WorkflowComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: HelpResourceCacheService, useClass: HelpResourceCacheServiceMock},
        {provide: WorkflowService, useClass: WorkflowServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
