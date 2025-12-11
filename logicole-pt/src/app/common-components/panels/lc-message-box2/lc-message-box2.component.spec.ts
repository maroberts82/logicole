import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from 'app/services/logger/logger.service';

import {LcMessageBox2Component} from './lc-message-box2.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ModalModule} from 'ngx-bootstrap/modal';
import {PopoverConfig, PopoverDirective} from 'ngx-bootstrap/popover';
import {LcButtonComponent} from '@lc-common-components';

describe('LcMessageBox2Component', () => {
  let component: LcMessageBox2Component;
  let fixture: ComponentFixture<LcMessageBox2Component>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcMessageBox2Component, LcButtonComponent, PopoverDirective],
      imports: [ModalModule.forRoot()],
      providers: [LoggerService, PopoverConfig],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcMessageBox2Component);
    component = fixture.componentInstance;
    component.configuration = {};
    component.messageBoxId = 'id-123';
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
