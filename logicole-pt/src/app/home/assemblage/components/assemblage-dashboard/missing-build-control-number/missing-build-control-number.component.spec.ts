import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {MissingBuildControlNumberComponent} from './missing-build-control-number.component';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AssemblageService} from '../../../services/assemblage.service';
import {AssemblageServiceMock} from '../../../services/assemblage.service.mock';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../../services/assemblage-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {AssemblageDashboardServiceMock} from '../../../services/assemblage-dashboard.service.mock';

describe('MissingBuildControlNumberComponent', () => {
  let component: MissingBuildControlNumberComponent;
  let fixture: ComponentFixture<MissingBuildControlNumberComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule, CommonComponentsModule],
      declarations: [MissingBuildControlNumberComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageDashboardService, useClass: AssemblageDashboardServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MissingBuildControlNumberComponent);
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
