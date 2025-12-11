import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {OrganizationBusinessServicesComponent} from './organization-business-services.component';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {BusinessServiceDefinitionService} from '../../business-services/services/business-service-definition.service';
import {BusinessServiceDefinitionServiceMock} from '../../business-services/services/business-service-definition.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {Organization} from '@lc-app-models';
import {OrganizationApiService} from '../../services/organization-api.service';
import {OrganizationApiServiceMock} from '../../services/organization-api.service.mock';

describe('OrganizationBusinessServicesComponent', () => {
  let component: OrganizationBusinessServicesComponent;
  let fixture: ComponentFixture<OrganizationBusinessServicesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [OrganizationBusinessServicesComponent],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: BusinessServiceDefinitionService, useClass: BusinessServiceDefinitionServiceMock}
      ],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationBusinessServicesComponent);
    component = fixture.componentInstance;
    component.organization = new Organization();
    fixture.detectChanges();

  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
