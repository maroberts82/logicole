import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrMessagesComponent} from './ehr-messages.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {PermissionService} from '../../../../services/permission.service';

describe('EhrMessagesComponent', () => {
  let component: EhrMessagesComponent;
  let fixture: ComponentFixture<EhrMessagesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        EhrMessagesComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrMessagesComponent);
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
