import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TransferConfirmComponent} from './transfer-confirm.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {TransferOrganizationComponent} from '../../../components/transfer/transfer-organization/transfer-organization.component';
import {TransferSummaryComponent} from '../../../components/transfer/transfer-summary/transfer-summary.component';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {Asset} from '../../../../asset-management/models/asset.model';

describe('TransferConfirmComponent', () => {
  let component: TransferConfirmComponent;
  let fixture: ComponentFixture<TransferConfirmComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        TransferConfirmComponent,
        TransferOrganizationComponent,
        TransferSummaryComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        InterceptorService,
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TransferConfirmComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentList = Array.of(new Asset());
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
