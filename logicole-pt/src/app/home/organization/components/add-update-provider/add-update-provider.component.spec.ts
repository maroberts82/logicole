import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AddUpdateProviderComponent} from './add-update-provider.component';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {ProviderService} from '../../../../services/provider.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {ProviderServiceMock} from '../../../../services/provider.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('AddUpdateProviderComponent', () => {
  let component: AddUpdateProviderComponent;
  let fixture: ComponentFixture<AddUpdateProviderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, ToastrModule.forRoot(), CommonComponentsModule,
        BrowserAnimationsModule
      ],
      providers: [LoggerService,
        {provide: ProviderService, useClass: ProviderServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      declarations: [AddUpdateProviderComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddUpdateProviderComponent);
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
