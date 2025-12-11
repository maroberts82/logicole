import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {MissingInventoryCycleComponent} from './missing-inventory-cycle.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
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
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {AssemblageInventoryCycleService} from '../../../services/assemblage-inventory-cycle.service';
import {AssemblageInventoryCycleServiceMock} from '../../../services/assemblage-inventory-cycle.service.mock';
import {FormsModule} from '@angular/forms';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {AssemblageDashboardServiceMock} from '../../../services/assemblage-dashboard.service.mock';

describe('MissingInventoryCycleComponent', () => {
  let component: MissingInventoryCycleComponent;
  let fixture: ComponentFixture<MissingInventoryCycleComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule, CommonComponentsModule, FormsModule],
      declarations: [MissingInventoryCycleComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageDashboardService, useClass: AssemblageDashboardServiceMock},
        {provide: AssemblageInventoryCycleService, useClass: AssemblageInventoryCycleServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass:PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MissingInventoryCycleComponent);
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

