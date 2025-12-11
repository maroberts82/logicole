import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageFundsAssociationManagementComponent} from './assemblage-funds-association-management.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {SidePanelService} from '../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageService} from '../../services/assemblage.service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AssemblageFundsService} from '../../services/assemblage-funds.service';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {AssemblageFundsServiceMock} from '../../services/assemblage-funds.service.mock';

describe('AssemblageFundsAssociationManagementComponent', () => {
  let component: AssemblageFundsAssociationManagementComponent;
  let fixture: ComponentFixture<AssemblageFundsAssociationManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule,CommonComponentsModule],
      declarations: [AssemblageFundsAssociationManagementComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageFundsService, useClass: AssemblageFundsServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageFundsAssociationManagementComponent);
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

