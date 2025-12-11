import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TypeSpecificationsComponent} from './type-specifications.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../../services/asset-management-bulk-update.service.mock';
import {AssetService} from '../../../../services/asset.service';
import {AssetServiceMock} from '../../../../services/asset.service.mock';
import {AssetApiService} from '../../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../../services/asset-api.service.mock';
import {FileManagerService} from '../../../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../../../services/file-manager.service.mock';
import {NomenclatureDetailsService} from '../../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {NotificationService, StateNavigationService} from '../../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../../accessibility';

describe('TypeSpecificationsComponent', () => {
  let component: TypeSpecificationsComponent;
  let fixture: ComponentFixture<TypeSpecificationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        TypeSpecificationsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));


  beforeEach(() => {
    fixture = TestBed.createComponent(TypeSpecificationsComponent);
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
