import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterComponent} from './help-center.component';
import {FormsModule} from '@angular/forms';
import {ServicesModule} from '../../../services/services.module';
import {HelpCenterService} from './help-center.service';
import {HelpCenterServiceMock} from './help-center.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PxPipe} from './px.pipe';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {HelpHistoryServiceMock} from './help-history.service.mock';
import {HelpHistoryService} from './help-history.service';
import {AssetManagerCacheService} from './asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from './asset-manager-cache.service.mock';
import {HelpResourceCacheService} from './help-resource-cache.service';
import {HelpResourceCacheServiceMock} from './help-resource-cache.service.mock';
import {SpecialKeyService} from './special-key.service';
import {SpecialKeyServiceMock} from './special-key.service.mock';
import {HelpCenterInitService} from './help-center-init.service';
import {HelpCenterInitServiceMock} from './help-center-init.service.mock';

describe('HelpCenterComponent', () => {
  let component: HelpCenterComponent;
  let fixture: ComponentFixture<HelpCenterComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ServicesModule.forRoot()
      ],
      declarations: [HelpCenterComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: HelpHistoryService, useClass: HelpHistoryServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: SpecialKeyService, useClass: SpecialKeyServiceMock},
        {provide: HelpResourceCacheService, useClass: HelpResourceCacheServiceMock},
        {provide: HelpCenterInitService, useClass: HelpCenterInitServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpCenterComponent);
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
