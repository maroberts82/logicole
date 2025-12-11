import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AssetDataManagementComponent} from './asset-data-management.component';
import {CommonComponentsModule} from '@lc-common-components';
import {AssetAuthoritativeDataService} from '../services/asset-authoritative-data.service';
import {AuthenticationService, LoggerService, NotificationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../services/util.service';
import {AssetAuthoritativeDataServiceMock} from '../services/asset-authoritative-data.service.mock';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../services/file-manager.service.mock';
import {AuthenticationServiceMock} from '../../../services/core/authentication.service.mock';
import {AssetDataManagementService} from './services/asset-data-management.service';
import {AssetDataManagementServiceMock} from './services/asset-data-management.service.mock';

describe('AssetDataManagementComponent', () => {
  let component: AssetDataManagementComponent;
  let fixture: ComponentFixture<AssetDataManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        AssetDataManagementComponent
      ],
      providers: [
        LoggerService,
        {provide: AssetAuthoritativeDataService, useClass: AssetAuthoritativeDataServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AssetDataManagementService, useClass: AssetDataManagementServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetDataManagementComponent);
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
