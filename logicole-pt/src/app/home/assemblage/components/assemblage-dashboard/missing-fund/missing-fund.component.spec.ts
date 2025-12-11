import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {MissingFundComponent} from './missing-fund.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {MissingBuildControlNumberComponent} from '../missing-build-control-number/missing-build-control-number.component';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../../services/assemblage-api.service.mock';
import {AssemblageService} from '../../../services/assemblage.service';
import {AssemblageServiceMock} from '../../../services/assemblage.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {AssemblageFundsService} from '../../../services/assemblage-funds.service';
import {AssemblageFundsServiceMock} from '../../../services/assemblage-funds.service.mock';
import {AssemblageDashboardServiceMock} from '../../../services/assemblage-dashboard.service.mock';

describe('MissingFundComponent', () => {
  let component: MissingFundComponent;
  let fixture: ComponentFixture<MissingFundComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [MissingBuildControlNumberComponent ],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageDashboardService, useClass: AssemblageDashboardServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageFundsService, useClass: AssemblageFundsServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MissingFundComponent);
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
