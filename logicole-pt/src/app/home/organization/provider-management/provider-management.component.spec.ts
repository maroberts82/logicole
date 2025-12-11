import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProviderManagementComponent} from './provider-management.component';
import {LoggerService} from '@lc-logger-service';
import {ProviderService} from '../../../services/provider.service';
import {ProviderServiceMock} from '../../../services/provider.service.mock';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ProviderManagementComponent', () => {
  let component: ProviderManagementComponent;
  let fixture: ComponentFixture<ProviderManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule, BrowserAnimationsModule
      ],
      declarations: [ProviderManagementComponent],
      providers: [LoggerService,
        {provide: ProviderService, useClass: ProviderServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProviderManagementComponent);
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
