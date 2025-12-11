import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {BusinessIntelligenceApiService} from '../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../services/business-intelligence-api.service.mock';
import {BiComponent} from './bi.component';
import {BusinessIntelligenceService} from '../../../services/business-intelligence.service';
import {BusinessIntelligenceServiceMock} from '../../../services/business-intelligence.service.mock';
import {NotificationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';

describe('BiComponent', () => {
  let component: BiComponent;
  let fixture: ComponentFixture<BiComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        BiComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BiComponent);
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
