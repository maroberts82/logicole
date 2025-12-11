import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterContentComponent} from './help-center-content.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../../services/services.module';
import {HelpCenterService} from '../help-center.service';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {NotificationService} from '@lc-services/*';
import {PxPipe} from '../px.pipe';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpHistoryServiceMock} from '../help-history.service.mock';
import {HelpHistoryService} from '../help-history.service';

describe('HelpCenterContentComponent', () => {
  let component: HelpCenterContentComponent;
  let fixture: ComponentFixture<HelpCenterContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [HelpCenterContentComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: HelpHistoryService, useClass: HelpHistoryServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpCenterContentComponent);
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
