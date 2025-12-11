import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {OrgSelectorComponent} from './org-selector.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../../services/services.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpCenterInitService} from '../../help-center/help-center-init.service';
import {HelpCenterInitServiceMock} from '../../help-center/help-center-init.service.mock';

describe('OrgSelectorComponent', () => {
  let component: OrgSelectorComponent;
  let fixture: ComponentFixture<OrgSelectorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [OrgSelectorComponent],
      providers: [
        LoggerService,
        {provide: HelpCenterInitService, useClass: HelpCenterInitServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrgSelectorComponent);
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
