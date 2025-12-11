import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageInventoryCycleComponent} from './assemblage-inventory-cycle.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {LoggerService} from '@lc-logger-service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {WindowService} from '../../../../services/window.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageInventoryCycleService} from '../../services/assemblage-inventory-cycle.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {AssemblageInventoryCycleServiceMock} from '../../services/assemblage-inventory-cycle.service.mock';

describe('AssemblageInventoryCycleComponent', () => {
  let component: AssemblageInventoryCycleComponent;
  let fixture: ComponentFixture<AssemblageInventoryCycleComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule],
      declarations: [AssemblageInventoryCycleComponent],
      providers: [
        LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageInventoryCycleService, useClass: AssemblageInventoryCycleServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageInventoryCycleComponent);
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
