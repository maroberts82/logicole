import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HelpContentReportComponent} from './help-content-report.component';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpCenterServiceMock} from '../help-center/help-center.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../services/services.module';
import {HttpClient, HttpClientModule} from '@angular/common/http';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HelpBuilderService} from '../help-builder/help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder/help-builder.service.mock';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../help-center/asset-manager-cache.service.mock';

describe('HelpContentReportComponent', () => {
  let component: HelpContentReportComponent;
  let fixture: ComponentFixture<HelpContentReportComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [HelpContentReportComponent],
      providers: [
        HttpClient,
        LoggerService,
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpContentReportComponent);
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
