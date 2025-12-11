import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AddUpdateConsumerComponent} from './add-update-consumer.component';
import {ProviderService} from '../../../../services/provider.service';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {OrganizationService} from '../../services/organization.service';
import {OrganizationServiceMock} from '../../services/organization.service.mock';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {ProviderServiceMock} from '../../../../services/provider.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe} from '@angular/common';
import {Transition} from '@uirouter/core';
import {ToastrModule} from 'ngx-toastr';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('AddUpdateConsumerComponent', () => {
  let component: AddUpdateConsumerComponent;
  let fixture: ComponentFixture<AddUpdateConsumerComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, ToastrModule.forRoot(), CommonComponentsModule,
        BrowserAnimationsModule
      ],
      declarations: [ AddUpdateConsumerComponent ],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: ProviderService, useClass: ProviderServiceMock},
        UtilService,
        NotificationService,
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddUpdateConsumerComponent);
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
