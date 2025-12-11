import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {RoleSelectorComponent} from './role-selector.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../../services/services.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HelpCenterInitService} from '../../help-center/help-center-init.service';
import {HelpCenterInitServiceMock} from '../../help-center/help-center-init.service.mock';

describe('RoleSelectorComponent', () => {
  let component: RoleSelectorComponent;
  let fixture: ComponentFixture<RoleSelectorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [RoleSelectorComponent],
      providers: [
        LoggerService,
        {provide: HelpCenterInitService, useClass: HelpCenterInitServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleSelectorComponent);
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
