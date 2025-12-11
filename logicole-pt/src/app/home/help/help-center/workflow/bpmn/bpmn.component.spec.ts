import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {BpmnComponent} from './bpmn.component';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../../../services/services.module';
import {HelpCenterService} from '../../help-center.service';
import {HelpCenterServiceMock} from '../../help-center.service.mock';
import {NotificationService} from '@lc-services/*';
import {PxPipe} from '../../px.pipe';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {WorkflowService} from '../workflow.service';
import {WorkflowServiceMock} from '../workflow.service.mock';

describe('BpmnComponent', () => {
  let component: BpmnComponent;
  let fixture: ComponentFixture<BpmnComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [BpmnComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: WorkflowService, useClass: WorkflowServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BpmnComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
