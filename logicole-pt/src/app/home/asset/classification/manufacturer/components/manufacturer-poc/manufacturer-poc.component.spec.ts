import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ManufacturerPocComponent} from './manufacturer-poc.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {ServicesModule} from '../../../../../../services/services.module';
import {CommonComponentsModule} from '@lc-common-components';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {ManufacturerDetailsService} from '../../services/manufacturer-details.service';
import {ManufacturerDetailsServiceMock} from '../../services/manufacturer-details.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ManufacturerDetail} from '../../models/manufacturer-detail.model';
import {AssetClassificationServiceMock} from '../../../services/asset-classification.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AssetClassificationApiServiceMock} from '../../../services/asset-classification-api.service.mock';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';

describe('ManufacturerPocComponent', () => {
  let component: ManufacturerPocComponent;
  let fixture: ComponentFixture<ManufacturerPocComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        ServicesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        ManufacturerPocComponent,
      ],
      providers: [
        LoggerService,
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: AssetClassificationApiService, useClass: AssetClassificationApiServiceMock},
        {provide: ManufacturerDetailsService, useClass: ManufacturerDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
      ],
      schemas: [
        CUSTOM_ELEMENTS_SCHEMA
      ]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerPocComponent);
    component = fixture.componentInstance;
    component.manufacturerDetailsService.currentManufacturerRecord = new ManufacturerDetail();
    component.manufacturerDetailsService.currentManufacturerRecord.id = '';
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
