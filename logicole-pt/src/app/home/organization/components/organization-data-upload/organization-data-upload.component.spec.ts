import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { OrganizationDataUploadComponent } from './organization-data-upload.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule, DmlesSimpleTreeService} from '@lc-common-components';
import {UtilService} from '../../../../services/util.service';
import {OrganizationService} from '../../services/organization.service';
import {OrganizationServiceMock} from '../../services/organization.service.mock';
import {LoginService} from '@lc-services/*';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import { ToastrModule } from 'ngx-toastr';
import { CurrencyPipe } from '@angular/common';
import {HttpTestModule} from '@lc-test-modules';
import {LoaderService} from '../../../../services/loader.service';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('OrganizationDataUploadComponent', () => {
  let component: OrganizationDataUploadComponent;
  let fixture: ComponentFixture<OrganizationDataUploadComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ToastrModule.forRoot(), CommonComponentsModule, HttpTestModule.forRoot()],
      declarations: [ OrganizationDataUploadComponent ],
      providers: [
        LoggerService, DmlesSimpleTreeService, CurrencyPipe, LoaderService,
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
        ]
    });
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationDataUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = { rules: { 'h5': { enabled: false } } };
      runA11yTests(fixture.nativeElement, loggerService, options);
    }));
  });
});
