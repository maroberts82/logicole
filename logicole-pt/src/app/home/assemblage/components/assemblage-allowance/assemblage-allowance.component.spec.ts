import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageAllowanceComponent} from './assemblage-allowance.component';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AssemblageAllowanceService} from '../../services/assemblage-allowance.service';
import {AssemblageAllowanceApiService} from '../../services/assemblage-allowance-api.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageAllowanceApiServiceMock} from '../../services/assemblage-allowance-api.service.mock';
import {AssemblageAllowanceServiceMock} from '../../services/assemblage-allowance.service.mock';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';

describe('AssemblageAllowanceComponent', () => {
  let component: AssemblageAllowanceComponent;
  let fixture: ComponentFixture<AssemblageAllowanceComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AssemblageAllowanceComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageAllowanceApiService, useClass: AssemblageAllowanceApiServiceMock},
        {provide: AssemblageAllowanceService, useClass: AssemblageAllowanceServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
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
    fixture = TestBed.createComponent(AssemblageAllowanceComponent);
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
