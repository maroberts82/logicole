import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {UpcomingInventoriesComponent } from './upcoming-inventories.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {AssemblageService} from '../../../services/assemblage.service';
import {AssemblageServiceMock} from '../../../services/assemblage.service.mock';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../../services/assemblage-api.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Transition} from '@uirouter/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AssemblageInventoryCycleService} from '../../../services/assemblage-inventory-cycle.service';
import {AssemblageInventoryCycleServiceMock} from '../../../services/assemblage-inventory-cycle.service.mock';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {AssemblageDashboardServiceMock} from '../../../services/assemblage-dashboard.service.mock';

describe('UpcomingInventoriesComponent', () => {
  let component: UpcomingInventoriesComponent;
  let fixture: ComponentFixture<UpcomingInventoriesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule, BrowserAnimationsModule],
      declarations: [UpcomingInventoriesComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageDashboardService, useClass: AssemblageDashboardServiceMock},
        {provide: AssemblageInventoryCycleService, useClass: AssemblageInventoryCycleServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: Transition, useValue: { params: function () { return {dueInTime: '30'}; }}},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UpcomingInventoriesComponent);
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
