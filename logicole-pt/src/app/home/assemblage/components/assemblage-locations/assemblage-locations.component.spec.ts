import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageLocationsComponent} from './assemblage-locations.component';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoggerService} from '@lc-logger-service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {LocationApiService} from '../../../inventory/services/location-api.service';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {AccountabilityApiService} from '../../../inventory/services/accountability-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InventoryServiceMock} from '../../../inventory/services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../../inventory/services/inventory-api.service.mock';

describe('AssemblageLocationsComponent', () => {
  let component: AssemblageLocationsComponent;
  let fixture: ComponentFixture<AssemblageLocationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule, CommonComponentsModule, HttpClientTestingModule],
      declarations: [AssemblageLocationsComponent],
      providers: [
        AccountabilityApiService, LoaderService, LocationApiService, LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageLocationsComponent);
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
