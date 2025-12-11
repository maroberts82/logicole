import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CustodianEditComponent} from './custodian-edit.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule, LcMessageBoxComponent} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CustodianService} from '../../services/custodian.service';
import {CustodianServiceMock} from '../../services/custodian.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetClassificationService} from '../../../classification/services/asset-classification.service';
import {AssetClassificationServiceMock} from '../../../classification/services/asset-classification.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CustodianApiService} from '../../services/custodian-api.service';
import {CustodianApiServiceMock} from '../../services/custodian-api.service.mock';
import {Custodian} from '../../models/custodian.model';
import {UserProfileRef} from '../../../../../models/user-profile-ref.model';
import {Note, OrganizationRef} from '@lc-app-models';
import {ECustodianType} from '../../enums/custodian-type.enum';

describe('CustodianEditComponent', () => {
  let component: CustodianEditComponent;
  let fixture: ComponentFixture<CustodianEditComponent>;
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
        CustodianEditComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: CustodianApiService, useClass: CustodianApiServiceMock},
        {provide: CustodianService, useClass: CustodianServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CustodianEditComponent);
    component = fixture.componentInstance;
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
