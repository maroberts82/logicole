import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {WorkflowThumbnailComponent} from './workflow-thumbnail.component';
import {HttpClientModule} from '@angular/common/http';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../services/services.module';
import {NotificationService} from '@lc-services/*';
import {PxPipe} from '../help-center/px.pipe';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BpmnComponent} from '../help-center/workflow/bpmn/bpmn.component';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';

describe('WorkflowThumbnailComponent', () => {
  let component: WorkflowThumbnailComponent;
  let fixture: ComponentFixture<WorkflowThumbnailComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [WorkflowThumbnailComponent, PxPipe, BpmnComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowThumbnailComponent);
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
