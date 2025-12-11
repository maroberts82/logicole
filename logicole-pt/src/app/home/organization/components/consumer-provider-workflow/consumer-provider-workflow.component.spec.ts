import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ConsumerProviderWorkflowComponent} from './consumer-provider-workflow.component';
import {LoggerService} from '@lc-logger-service';
import {ProviderService} from '../../../../services/provider.service';
import {ProviderServiceMock} from '../../../../services/provider.service.mock';
import {OrganizationService} from '../../services/organization.service';
import {OrganizationServiceMock} from '../../services/organization.service.mock';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {HttpTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from '../../../../services/util.service';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import { CurrencyPipe } from '@angular/common';


describe('ConsumerProviderWorkflowComponent', () => {
  let component: ConsumerProviderWorkflowComponent<any>;
  let fixture: ComponentFixture<ConsumerProviderWorkflowComponent<any>>;
  let loggerService: LoggerService

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HttpTestModule,
        CommonComponentsModule.forRoot(),ToastrModule.forRoot(), FormsModule],
      declarations: [ ConsumerProviderWorkflowComponent ],
      providers: [LoggerService, CurrencyPipe,
        NotificationService, UtilService,
        {provide: ProviderService, useClass: ProviderServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}

      ],
    });
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ConsumerProviderWorkflowComponent);
    component = fixture.componentInstance;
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
