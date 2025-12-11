import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderComponent} from './help-builder.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../services/services.module';
import {HelpBuilderService} from './help-builder.service';
import {HelpBuilderServiceMock} from './help-builder.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpCenterServiceMock} from '../help-center/help-center.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../help-center/asset-manager-cache.service.mock';

describe('HelpBuilderComponent', () => {
  let component: HelpBuilderComponent;
  let fixture: ComponentFixture<HelpBuilderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [HelpBuilderComponent],
      providers: [
        LoggerService,
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpBuilderComponent);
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
