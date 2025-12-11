import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { SubcustodianAssignedEquipmentComponent } from './subcustodian-assigned-equipment.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CustodianViewComponent} from '../custodian-view/custodian-view.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetClassificationService} from '../../../classification/services/asset-classification.service';
import {AssetClassificationServiceMock} from '../../../classification/services/asset-classification.service.mock';
import {CustodianService} from '../../services/custodian.service';
import {CustodianServiceMock} from '../../services/custodian.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';

describe('SubcustodianAssignedEquipmentComponent', () => {
  let component: SubcustodianAssignedEquipmentComponent;
  let fixture: ComponentFixture<SubcustodianAssignedEquipmentComponent>;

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
        SubcustodianAssignedEquipmentComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: CustodianService, useClass: CustodianServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SubcustodianAssignedEquipmentComponent);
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
