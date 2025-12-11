import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import { AssemblageMassUpdateComponent } from './assemblage-mass-update.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {InventoryApiServiceMock} from '../../../inventory/services/inventory-api.service.mock';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {LocationApiService} from '../../../inventory/services/location-api.service';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../services/loader.service';
import {FormsModule} from '@angular/forms';

describe('AssemblageMassUpdateComponent', () => {
  let component: AssemblageMassUpdateComponent;
  let fixture: ComponentFixture<AssemblageMassUpdateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpClientTestingModule],
      declarations: [AssemblageMassUpdateComponent],
      providers: [
        DmlesDatePipe, LoaderService, LocationApiService, LoggerService, SidePanelService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageMassUpdateComponent);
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
