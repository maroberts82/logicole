import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ModalityManagementComponent} from './modality-management.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ModalityService} from '../../services/modality.service';
import {ModalityServiceMock} from '../../services/modality.service.mock';
import {ModalityApiService} from '../../services/modality-api.service';
import {ModalityApiServiceMock} from '../../services/modality-api.service.mock';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {
  LcButtonComponent,
  LcDataWrapperComponent,
  LcLoadingIconComponent,
  LcReadonlyLabelValueComponent, LcTextInputComponent
} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {ModalityPaginationService} from '../../services/modality-pagination.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {InterceptorService} from '../../../../../services/interceptor.service';
import {InterceptorServiceMock} from '../../../../../services/interceptor.service.mock';

describe('ModalityManagementComponent', () => {
  let component: ModalityManagementComponent;
  let fixture: ComponentFixture<ModalityManagementComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        LcButtonComponent,
        LcDataWrapperComponent,
        LcReadonlyLabelValueComponent,
        LcLoadingIconComponent,
        LcTextInputComponent,
        LcSwitchComponent,
        ModalityManagementComponent
      ],
      providers: [
        LoaderService,
        LoggerService,
        ModalityPaginationService,
        SidePanelService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: InterceptorService, useClass: InterceptorServiceMock},
        {provide: ModalityApiService, useClass: ModalityApiServiceMock},
        {provide: ModalityService, useClass: ModalityServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ModalityManagementComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
