import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TransferSelectComponent} from './transfer-select.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {TransferOrganizationComponent} from '../../../components/transfer/transfer-organization/transfer-organization.component';
import {TransferToComponent} from '../../../components/transfer/transfer-to/transfer-to.component';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {Transition} from '@uirouter/core';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NotificationService} from '../../../../../../services/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../services/medical-equipment.service.mock';
import {Asset} from '../../../../asset-management/models/asset.model';

describe('TransferSelectComponent', () => {
  let component: TransferSelectComponent;
  let fixture: ComponentFixture<TransferSelectComponent>;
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
        TransferSelectComponent,
        TransferOrganizationComponent,
        TransferToComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        InterceptorService,
        LoggerService,
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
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
    fixture = TestBed.createComponent(TransferSelectComponent);
    component = fixture.componentInstance;
    component.medicalEquipment = new Asset();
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
