import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcMessageBoxControlComponent} from './lc-message-box-control.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {FormsModule} from '@angular/forms';

describe('LcMessageBoxControlComponent', () => {
  let component: LcMessageBoxControlComponent;
  let fixture: ComponentFixture<LcMessageBoxControlComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        LcMessageBoxControlComponent,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcMessageBoxControlComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.messageBoxId = '';
    component.configuration = {};
    component.textAreaInputId = '';
    component.textAreaName = '';
    component.textAreaLabel = '';
    component.model = '';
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
